"""Five-frame visual/audio pairs for training the Lina SyncNet."""

from __future__ import annotations

import json
import random
from pathlib import Path
from typing import Any, Dict, Union

import cv2
import numpy as np
import pandas as pd
import torch
import torch.nn.functional as F
from torch.utils.data import Dataset
import yaml

from audio_alignment import context_indices_for_frame
from mask_utils import apply_focus_crop


class LinaSyncDataset(Dataset):
    def __init__(
        self,
        csv_path: Union[str, Path],
        config: Union[Dict[str, Any], str, Path],
        training: bool = True,
    ) -> None:
        if isinstance(config, (str, Path)):
            self.cfg = yaml.safe_load(Path(config).read_text(encoding="utf-8"))
        else:
            self.cfg = config
        self.root = Path(self.cfg["dataset_root"])
        self.embeddings_dir = Path(self.cfg["audio_embeddings_dir"])
        self.training = bool(training)
        self.fps = float(self.cfg.get("fps", 24.0))
        self.sample_rate = int(self.cfg.get("sample_rate", 24000))
        self.hop = int(self.cfg.get("audio_hop_samples", 960))
        self.initial_padding = int(
            self.cfg.get("audio_initial_padding_samples", 14400)
        )
        self.context_mode = str(self.cfg.get("audio_context_mode", "forward"))
        self.window_type = str(self.cfg.get("audio_window_type", "start"))
        self.num_visual_frames = int(self.cfg.get("syncnet_visual_frames", 5))
        self.half_visual = self.num_visual_frames // 2
        self.neg_min = int(self.cfg.get("syncnet_negative_min_frames", 3))
        self.neg_max = int(self.cfg.get("syncnet_negative_max_frames", 12))
        configured_offsets = self.cfg.get("syncnet_negative_offsets", [-12, -8, -5, -3, 3, 5, 8, 12])
        self.negative_offsets = [int(value) for value in configured_offsets if int(value) != 0]
        if not self.negative_offsets:
            raise ValueError("syncnet_negative_offsets must contain at least one non-zero offset")
        self._embedding_cache: Dict[str, np.ndarray] = {}

        df = pd.read_csv(csv_path, low_memory=False)
        ok = (df["quality_ok"] == 1) & (df["excluded_reason"].isna() | (df["excluded_reason"] == ""))
        df = df[ok].copy()
        df["video_id"] = df["video_id"].astype(str)

        # Coarse AV audit is conservative: suspect clips remain on disk but do
        # not teach SyncNet a potentially wrong temporal relationship.
        if self.cfg.get("syncnet_exclude_audit_offsets", True):
            report_path = Path(
                self.cfg.get(
                    "av_sync_audit_report",
                    Path(self.cfg["output_dir"]) / "av_sync_audit" / "av_sync_offset_report.csv",
                )
            )
            if report_path.exists():
                report = pd.read_csv(report_path)
                excluded = set(report.loc[report["status"] == "review_offset", "video_id"].astype(str))
                df = df[~df["video_id"].isin(excluded)]
                self.excluded_video_count = len(excluded)
            else:
                self.excluded_video_count = 0
        else:
            self.excluded_video_count = 0

        self.rows = df.reset_index(drop=True)
        self.samples: list[list[int]] = []
        for _, group in self.rows.groupby("video_id", sort=False):
            group = group.sort_values("frame_index")
            indices = group.index.to_list()
            frames = group["frame_index"].astype(int).to_list()
            frame_min, frame_max = min(frames), max(frames)
            min_offset, max_offset = min(self.negative_offsets), max(self.negative_offsets)
            width = self.num_visual_frames
            for start in range(0, len(indices) - width + 1):
                chunk_frames = frames[start : start + width]
                center_frame = chunk_frames[self.half_visual]
                has_all_negative_offsets = (
                    center_frame + min_offset >= frame_min
                    and center_frame + max_offset <= frame_max
                )
                if (
                    has_all_negative_offsets
                    and all(b == a + 1 for a, b in zip(chunk_frames, chunk_frames[1:]))
                ):
                    self.samples.append(indices[start : start + width])
        if not self.samples:
            raise ValueError(f"No SyncNet sequences found in {csv_path}")

    def __len__(self) -> int:
        return len(self.samples)

    def _audio_context(self, video_id: str, frame_index: int) -> torch.Tensor:
        if video_id not in self._embedding_cache:
            npy = self.embeddings_dir / f"{video_id}.npy"
            meta = self.embeddings_dir / f"{video_id}_metadata.json"
            if not npy.exists() or not meta.exists():
                raise FileNotFoundError(f"Missing cached audio embedding for {video_id}")
            metadata = json.loads(meta.read_text(encoding="utf-8"))
            if (
                int(metadata.get("hop_samples", -1)) != self.hop
                or str(metadata.get("window_type", "start")) != self.window_type
                or str(metadata.get("padding_mode", "")) != "zero"
                or int(metadata.get("initial_padding_samples", -1))
                != self.initial_padding
                or int(metadata.get("tail_hops", 0)) < 15
                or str(metadata.get("alignment_version", ""))
                != "praktika25_apk_prime600_forward_v2"
            ):
                raise ValueError(f"Incompatible APK audio alignment for {video_id}")
            self._embedding_cache[video_id] = np.load(npy, mmap_mode="r")
        matrix = self._embedding_cache[video_id]
        indices = context_indices_for_frame(
            frame_index,
            fps=self.fps,
            sample_rate=self.sample_rate,
            hop_samples=self.hop,
            num_audio_frames=16,
            mode=self.context_mode,
            max_index=len(matrix) - 1,
        )
        return torch.from_numpy(np.asarray(matrix[indices]).copy()).float()

    def _mouth_sequence(self, indices: list[int]) -> torch.Tensor:
        images = []
        x0 = int(self.cfg.get("mouth_crop_x0", self.cfg.get("mask_x0", 40)))
        y0 = int(self.cfg.get("mouth_crop_y0", self.cfg.get("mask_y0", 34)))
        x1 = int(self.cfg.get("mouth_crop_x1", self.cfg.get("mask_x1", 184)))
        y1 = int(self.cfg.get("mouth_crop_y1", self.cfg.get("mask_y1", 126)))
        for row_index in indices:
            row = self.rows.loc[row_index]
            image = cv2.imread(str(self.root / str(row["crop_path"])), cv2.IMREAD_COLOR)
            if image is None:
                raise FileNotFoundError(self.root / str(row["crop_path"]))
            if image.shape[:2] != (224, 224):
                image = cv2.resize(image, (224, 224), interpolation=cv2.INTER_LINEAR)
            # SyncNet must see the same coordinate system as the generator.
            # With focus_crop_enabled, mask_x*/mask_y* refer to the focused
            # 224x224 image, not to the original face crop.
            image = apply_focus_crop(image, self.cfg, output_size=224)
            image = cv2.cvtColor(image, cv2.COLOR_BGR2RGB)
            crop = image[y0:y1, x0:x1]
            tensor = torch.from_numpy(crop.transpose(2, 0, 1).copy()).float()
            images.append(F.interpolate(tensor[None], (64, 64), mode="bilinear", align_corners=False)[0])
        return torch.stack(images)

    def __getitem__(self, item: int) -> Dict[str, torch.Tensor]:
        indices = self.samples[item]
        center_row = self.rows.loc[indices[self.half_visual]]
        video_id = str(center_row["video_id"])
        frame_index = int(center_row["frame_index"])
        if self.training:
            negative_offset = random.choice(self.negative_offsets)
        else:
            negative_offset = self.negative_offsets[item % len(self.negative_offsets)]
        negative_frame = max(0, frame_index + negative_offset)
        return {
            "mouth_sequence": self._mouth_sequence(indices),
            "audio_positive": self._audio_context(video_id, frame_index),
            "audio_negative": self._audio_context(video_id, negative_frame),
            "video_id": video_id,
            "frame_index": frame_index,
            "negative_offset": negative_offset,
        }
