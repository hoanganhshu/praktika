"""
dataset.py - PyTorch Dataset for Lina lip-sync training.

Status & Evidence:
-------------------
CONFIRMED FROM TFLITE:
- Input image: [3, 224, 224] float32 in range [0, 255], RGB format, NCHW layout.
- Audio context: [16, 512] float32, effective APK convention [k, ..., k+15].
- Audio encoder hop is 960 samples at 24 kHz (40 ms, 25 embeddings/s).
- The APK primes audio with 14,400 zero samples (600 ms).
  A 24 FPS frame maps to k=floor(frame_index * 25 / 24).

CONFIRMED FROM CSV SCHEMA:
- Columns: video_id, frame_index, timestamp_sec, crop_path, x, y, size, detected,
           blur_score, brightness, split, audio_path, quality_ok, excluded_reason
- Filter: quality_ok == 1 and excluded_reason is empty/null
- Video-level split: train, validation, test

EXPERIMENTAL:
- Lower-face elliptical feather mask to ensure generator never sees ground-truth mouth.
"""

from pathlib import Path
import json
from typing import Dict, Any, Optional, List, Union
import cv2
import numpy as np
import pandas as pd
import soundfile as sf
import torch
from torch.utils.data import Dataset
import yaml

from mask_utils import create_lower_face_mask, apply_focus_crop, apply_mask, transform_box_to_focus
from precompute_audio import AudioEncoderTFLite, extract_audio_window
from audio_alignment import context_indices_for_frame


class LinaDataset(Dataset):
    """
    Lina lip-sync dataset loader.

    Args:
        csv_path: Path to train.csv, validation.csv, or test.csv.
        dataset_root: Root directory of dataset.
        config: Dict or path to config.yaml.
        mode: 'train', 'validation', or 'test'.
        temporal: If True, returns sequences of `temporal_sequence_len` consecutive frames.
    """

    def __init__(
        self,
        csv_path: Union[str, Path],
        dataset_root: Union[str, Path],
        config: Optional[Union[Dict[str, Any], str, Path]] = None,
        mode: str = "train",
        temporal: bool = False,
    ):
        super().__init__()
        self.csv_path = Path(csv_path)
        self.dataset_root = Path(dataset_root)
        self.mode = mode
        self.temporal = temporal

        # Load config
        if config is None:
            self.config = {}
        elif isinstance(config, (str, Path)):
            with open(config, "r", encoding="utf-8") as f:
                self.config = yaml.safe_load(f)
        else:
            self.config = config

        self.image_size = int(self.config.get("image_size", 224))
        self.fps = float(self.config.get("fps", 24.0))
        self.sample_rate = int(self.config.get("sample_rate", 24000))
        self.window_samples = int(self.config.get("audio_window_samples", 4800))
        self.audio_hop_samples = int(self.config.get("audio_hop_samples", 960))
        self.audio_initial_padding_samples = int(
            self.config.get("audio_initial_padding_samples", 14400)
        )
        self.audio_window_type = str(self.config.get("audio_window_type", "start"))
        self.audio_context_mode = str(self.config.get("audio_context_mode", "forward"))
        self.num_audio_frames = int(self.config.get("num_audio_frames", 16))
        self.seq_len = int(self.config.get("temporal_sequence_len", 3))
        self.seq_stride = max(1, int(self.config.get("temporal_sequence_stride", 1)))
        self.static_source_probability = float(
            self.config.get("static_source_probability", 0.0)
        )
        if not 0.0 <= self.static_source_probability <= 1.0:
            raise ValueError("static_source_probability must be between 0 and 1")
        self.fill_mode = str(self.config.get("mask_fill_mode", "zero"))

        embeddings_dir = self.config.get(
            "audio_embeddings_dir",
            self.dataset_root.parent / "lina_training" / "audio_embeddings",
        )
        self.embeddings_dir = Path(embeddings_dir)

        # Pre-generate static mask [H, W] float32 in [0, 1]
        self.mask_2d = create_lower_face_mask(image_size=self.image_size, config=self.config)

        # Load and filter CSV
        df = pd.read_csv(self.csv_path)
        mouth_cols = {"mouth_min_x", "mouth_min_y", "mouth_max_x", "mouth_max_y"}
        if self.config.get("enforce_mouth_inside_mask", True) and not mouth_cols.issubset(df.columns):
            audit_path = self.dataset_root / "mouth_audit" / "frame_audit_source_active.csv"
            if not audit_path.exists():
                raise FileNotFoundError(
                    f"Mouth containment is enabled but landmark audit is missing: {audit_path}"
                )
            audit = pd.read_csv(
                audit_path,
                usecols=["video_id", "frame_index", *sorted(mouth_cols)],
            )
            audit["video_id"] = audit["video_id"].astype(str)
            df["video_id"] = df["video_id"].astype(str)
            df = df.merge(audit, on=["video_id", "frame_index"], how="left", validate="one_to_one")
        # Filter condition: quality_ok == 1 and (excluded_reason is null or empty)
        mask_ok = (df["quality_ok"] == 1) & (df["excluded_reason"].isna() | (df["excluded_reason"] == ""))
        self.av_sync_excluded_video_count = 0
        if self.config.get("exclude_av_sync_offsets", False):
            report_path = Path(
                self.config.get(
                    "av_sync_audit_report",
                    Path(self.config.get("output_dir", self.dataset_root))
                    / "av_sync_audit"
                    / "av_sync_offset_report.csv",
                )
            )
            if not report_path.exists():
                raise FileNotFoundError(
                    f"AV-sync exclusion is enabled but report is missing: {report_path}"
                )
            report = pd.read_csv(report_path)
            excluded_ids = set(
                report.loc[report["status"] == "review_offset", "video_id"].astype(str)
            )
            mask_ok &= ~df["video_id"].astype(str).isin(excluded_ids)
            self.av_sync_excluded_video_count = len(excluded_ids)
        if self.config.get("enforce_mouth_inside_mask", True) and mouth_cols.issubset(df.columns):
            x0 = float(self.config.get("mask_x0", 40))
            y0 = float(self.config.get("mask_y0", 34))
            x1 = float(self.config.get("mask_x1", 184))
            y1 = float(self.config.get("mask_y1", 126))
            mouth_min_x, mouth_min_y, mouth_max_x, mouth_max_y = transform_box_to_focus(
                df["mouth_min_x"], df["mouth_min_y"],
                df["mouth_max_x"], df["mouth_max_y"],
                self.config, output_size=self.image_size,
            )
            mouth_inside = (
                (mouth_min_x >= x0) & (mouth_min_y >= y0)
                & (mouth_max_x <= x1) & (mouth_max_y <= y1)
            )
            mask_ok &= mouth_inside
        self.df = df[mask_ok].reset_index(drop=True)

        if len(self.df) == 0:
            raise ValueError(f"No valid frames found in {self.csv_path} after filtering.")

        # Optional legacy fixed portrait. The Tama-equivalent moving-frame
        # configuration keeps static_source_probability at zero, so generator
        # input comes from the exact current video frame and follows its pose,
        # jaw and tracked face box.
        self.static_reference_row_idx: Optional[int] = None
        if self.mode == "train" and self.config.get("static_reference_video_id") is not None:
            reference_video = str(self.config["static_reference_video_id"])
            reference_frame = int(self.config["static_reference_frame_index"])
            matches = self.df.index[
                (self.df["video_id"].astype(str) == reference_video)
                & (self.df["frame_index"].astype(int) == reference_frame)
            ].tolist()
            if len(matches) != 1:
                raise ValueError(
                    "Configured static reference must resolve to exactly one valid "
                    f"training row, received {len(matches)} for "
                    f"{reference_video} frame {reference_frame}"
                )
            self.static_reference_row_idx = int(matches[0])

        self.static_reference_image_path: Optional[Path] = None
        if self.config.get("static_reference_video_id") is not None:
            configured_path = self.config.get("static_reference_image_path")
            if configured_path:
                reference_path = Path(configured_path)
            else:
                reference_path = (
                    self.dataset_root
                    / "frames_224"
                    / str(self.config["static_reference_video_id"])
                    / f"{int(self.config['static_reference_frame_index']):06d}.png"
                )
            if not reference_path.is_file():
                raise FileNotFoundError(f"Static reference image not found: {reference_path}")
            self.static_reference_image_path = reference_path

        self.silence_anchor_probability = float(
            self.config.get("silence_anchor_probability", 0.0)
        )
        self.silence_audio_context: Optional[torch.Tensor] = None
        silence_context_path = self.config.get("silence_audio_context_path")
        if self.silence_anchor_probability > 0.0:
            if not silence_context_path:
                raise ValueError(
                    "silence_anchor_probability > 0 requires silence_audio_context_path"
                )
            silence_array = np.load(str(silence_context_path)).astype(np.float32)
            expected = (self.num_audio_frames, 512)
            if silence_array.shape != expected:
                raise ValueError(
                    f"Silence context must have shape {expected}, received {silence_array.shape}"
                )
            self.silence_audio_context = torch.from_numpy(silence_array).float()

        # Group valid frames by video_id
        self.video_to_frames: Dict[str, List[int]] = {}
        for idx, row in self.df.iterrows():
            vid = str(row["video_id"])
            if vid not in self.video_to_frames:
                self.video_to_frames[vid] = []
            self.video_to_frames[vid].append(idx)

        # Build sample index list
        if self.temporal:
            self.samples = []
            for vid, indices in self.video_to_frames.items():
                if len(indices) >= self.seq_len:
                    # A stride equal to the sequence length keeps every frame
                    # while avoiding five almost-identical overlapping windows.
                    for i in range(0, len(indices) - self.seq_len + 1, self.seq_stride):
                        candidate = indices[i : i + self.seq_len]
                        frame_ids = self.df.iloc[candidate]["frame_index"].astype(int).tolist()
                        if all(b == a + 1 for a, b in zip(frame_ids, frame_ids[1:])):
                            self.samples.append(candidate)
        else:
            self.samples = list(range(len(self.df)))

        # Cache for audio embeddings (.npy) and on-the-fly encoder
        self._cached_embeddings: Dict[str, np.ndarray] = {}
        self._cached_audio_data: Dict[str, np.ndarray] = {}
        self._audio_encoder: Optional[AudioEncoderTFLite] = None

    def __len__(self) -> int:
        return len(self.samples)

    def _get_encoder(self) -> AudioEncoderTFLite:
        """Lazy initialization of TFLite audio encoder for on-the-fly inference."""
        if self._audio_encoder is None:
            enc_path = self.config.get("audio_encoder_path")
            self._audio_encoder = AudioEncoderTFLite(enc_path)
        return self._audio_encoder

    def _load_audio_context(self, video_id: str, frame_idx: int, audio_rel_path: str) -> np.ndarray:
        """
        Loads 16 audio embeddings using the configured temporal convention.
        The APK-equivalent offline convention is forward [k, ..., k+15].
        ``k`` is derived from the video timestamp at 25 audio features/second.
        Uses precomputed .npy cache if available, otherwise computes on-the-fly.

        Returns:
            np.ndarray shape (16, 512) float32.
        """
        # 1. Check if precomputed .npy file exists
        npy_path = self.embeddings_dir / f"{video_id}.npy"
        meta_path = self.embeddings_dir / f"{video_id}_metadata.json"
        compatible_cache = False
        if npy_path.exists() and meta_path.exists():
            try:
                with open(meta_path, "r", encoding="utf-8") as f:
                    meta = json.load(f)
                compatible_cache = (
                    int(meta.get("hop_samples", -1)) == self.audio_hop_samples
                    and int(meta.get("sample_rate", -1)) == self.sample_rate
                    and int(meta.get("window_samples", -1)) == self.window_samples
                    and str(meta.get("window_type", "start")) == self.audio_window_type
                    and str(meta.get("padding_mode", "")) == "zero"
                    and int(meta.get("initial_padding_samples", -1))
                    == self.audio_initial_padding_samples
                    and int(meta.get("tail_hops", 0)) >= self.num_audio_frames - 1
                    and str(meta.get("alignment_version", ""))
                    == "praktika25_apk_prime600_forward_v2"
                )
            except (OSError, ValueError, TypeError):
                compatible_cache = False
        if compatible_cache:
            if video_id not in self._cached_embeddings:
                self._cached_embeddings[video_id] = np.load(str(npy_path))
            emb_matrix = self._cached_embeddings[video_id]
            max_idx = emb_matrix.shape[0] - 1

            indices = context_indices_for_frame(
                frame_idx,
                fps=self.fps,
                sample_rate=self.sample_rate,
                hop_samples=self.audio_hop_samples,
                num_audio_frames=self.num_audio_frames,
                mode=self.audio_context_mode,
                max_index=max_idx,
            )
            return emb_matrix[indices].astype(np.float32)

        # 2. Fallback: on-the-fly computation from raw audio
        audio_abs_path = self.dataset_root / audio_rel_path
        if video_id not in self._cached_audio_data:
            audio, _ = sf.read(str(audio_abs_path), dtype="float32")
            if audio.ndim > 1:
                audio = audio.mean(axis=1)
            self._cached_audio_data[video_id] = audio
        audio = self._cached_audio_data[video_id]

        encoder = self._get_encoder()
        indices = context_indices_for_frame(
            frame_idx,
            fps=self.fps,
            sample_rate=self.sample_rate,
            hop_samples=self.audio_hop_samples,
            num_audio_frames=self.num_audio_frames,
            mode=self.audio_context_mode,
        )
        context = np.zeros((self.num_audio_frames, 512), dtype=np.float32)

        for i, embedding_index in enumerate(indices):
            anchor_sample = (
                int(embedding_index) * self.audio_hop_samples
                - self.audio_initial_padding_samples
            )
            win = extract_audio_window(
                audio,
                anchor_sample,
                self.window_samples,
                window_type=self.audio_window_type,
            )
            context[i] = encoder.encode_window(win)

        return context

    def _load_single_frame(self, row_idx: int) -> Dict[str, Any]:
        """Loads and processes a single frame row."""
        row = self.df.iloc[row_idx]
        vid = str(row["video_id"])
        fidx = int(row["frame_index"])
        crop_rel = str(row["crop_path"])
        source_crop_rel = str(row.get("source_crop_path", crop_rel))
        audio_rel = str(row["audio_path"])

        # Load RGB image
        img_abs = self.dataset_root / crop_rel
        img_bgr = cv2.imread(str(img_abs), cv2.IMREAD_COLOR)
        if img_bgr is None:
            raise FileNotFoundError(f"Target frame crop not found: {img_abs}")

        source_abs = self.dataset_root / source_crop_rel
        source_bgr = cv2.imread(str(source_abs), cv2.IMREAD_COLOR)
        if source_bgr is None:
            raise FileNotFoundError(f"Neutral source crop not found: {source_abs}")

        if img_bgr.shape[0] != self.image_size or img_bgr.shape[1] != self.image_size:
            img_bgr = cv2.resize(
                img_bgr,
                (self.image_size, self.image_size),
                interpolation=cv2.INTER_LINEAR,
            )
        if source_bgr.shape[0] != self.image_size or source_bgr.shape[1] != self.image_size:
            source_bgr = cv2.resize(
                source_bgr,
                (self.image_size, self.image_size),
                interpolation=cv2.INTER_LINEAR,
            )

        img_bgr = apply_focus_crop(img_bgr, self.config, output_size=self.image_size)
        source_bgr = apply_focus_crop(source_bgr, self.config, output_size=self.image_size)

        img_rgb = cv2.cvtColor(img_bgr, cv2.COLOR_BGR2RGB).astype(np.float32)
        source_rgb = cv2.cvtColor(source_bgr, cv2.COLOR_BGR2RGB).astype(np.float32)

        # The Praktika/Tama graph receives the complete RGB crop.  Legacy Lina
        # experiments blanked a rectangle around the mouth, which forced the
        # decoder to repaint skin and created a visible square seam.
        if str(self.config.get("input_mask_mode", "legacy")).lower() == "none":
            masked_rgb = source_rgb.copy()
        else:
            input_mask = (self.mask_2d >= 0.999).astype(np.float32) if self.config.get("input_mask_hard", True) else self.mask_2d
            masked_rgb = apply_mask(source_rgb, input_mask, fill_mode=self.fill_mode)

        # Convert to PyTorch tensors [3, 224, 224] in range [0, 255]
        target_tensor = torch.from_numpy(img_rgb.transpose(2, 0, 1)).float()
        masked_tensor = torch.from_numpy(masked_rgb.transpose(2, 0, 1)).float()

        # Load audio context [16, 512]
        audio_ctx = self._load_audio_context(vid, fidx, audio_rel)
        audio_tensor = torch.from_numpy(audio_ctx).float()

        return {
            "target_image": target_tensor,
            "masked_image": masked_tensor,
            "audio_context": audio_tensor,
            "video_id": vid,
            "frame_index": fidx,
            "source_crop_path": source_crop_rel,
            "source_frame_index_neutral": int(row.get("source_frame_index_neutral", fidx)),
        }

    def _load_static_reference(self) -> Dict[str, torch.Tensor]:
        """Load the same fixed portrait for training, validation and inference."""
        if self.static_reference_image_path is None:
            raise RuntimeError("Static reference image is not configured")
        img_bgr = cv2.imread(str(self.static_reference_image_path), cv2.IMREAD_COLOR)
        if img_bgr is None:
            raise FileNotFoundError(self.static_reference_image_path)
        if img_bgr.shape[:2] != (self.image_size, self.image_size):
            img_bgr = cv2.resize(img_bgr, (self.image_size, self.image_size), interpolation=cv2.INTER_LINEAR)
        img_bgr = apply_focus_crop(img_bgr, self.config, output_size=self.image_size)
        img_rgb = cv2.cvtColor(img_bgr, cv2.COLOR_BGR2RGB).astype(np.float32)
        if str(self.config.get("input_mask_mode", "legacy")).lower() == "none":
            masked_rgb = img_rgb.copy()
        else:
            input_mask = (
                (self.mask_2d >= 0.999).astype(np.float32)
                if self.config.get("input_mask_hard", True)
                else self.mask_2d
            )
            masked_rgb = apply_mask(img_rgb, input_mask, fill_mode=self.fill_mode)
        return {
            "target_image": torch.from_numpy(img_rgb.transpose(2, 0, 1)).float(),
            "masked_image": torch.from_numpy(masked_rgb.transpose(2, 0, 1)).float(),
        }

    def __getitem__(self, idx: int) -> Dict[str, Any]:
        if not self.temporal:
            return self._load_single_frame(self.samples[idx])

        # Temporal sequence mode
        row_indices = self.samples[idx]
        seq_frames = [self._load_single_frame(r) for r in row_indices]

        masked_images = [f["masked_image"] for f in seq_frames]
        target_images = [f["target_image"] for f in seq_frames]
        static_source_augmented = False
        use_static_source = (
            self.mode == "train"
            and self.static_source_probability > 0.0
            and np.random.random() < self.static_source_probability
        ) or (
            self.mode == "validation"
            and bool(self.config.get("validation_static_source", False))
        )
        if use_static_source:
            # The fixed portrait is SOURCE ONLY.  The supervision target must be
            # the real speaking frame paired with this audio.  An older version
            # mixed the target with the static portrait outside a mask; that
            # taught a synthetic hard transition and directly caused the visible
            # square when the app pasted the complete model output rectangle.
            if self.mode == "train" and self.static_reference_row_idx is not None:
                reference_frame = self._load_single_frame(self.static_reference_row_idx)
            else:
                reference_frame = self._load_static_reference()
            reference = reference_frame["masked_image"]
            masked_images = [reference.clone() for _ in seq_frames]
            static_source_augmented = True

        audio_contexts = [f["audio_context"] for f in seq_frames]
        silence_anchor = False
        if (
            self.mode == "train"
            and self.silence_anchor_probability > 0.0
            and np.random.random() < self.silence_anchor_probability
        ):
            # The source videos contain many low-energy frames whose generated
            # lips remain open. Add an unambiguous training anchor: true encoder
            # silence must reconstruct the audited closed-mouth neutral portrait.
            if self.silence_audio_context is None:
                raise RuntimeError("Silence anchor context was not loaded")
            if not static_source_augmented:
                reference_frame = self._load_static_reference()
                reference = reference_frame["masked_image"]
            reference_full = reference_frame["target_image"]
            masked_images = [reference.clone() for _ in seq_frames]
            target_images = [reference_full.clone() for _ in seq_frames]
            audio_contexts = [self.silence_audio_context.clone() for _ in seq_frames]
            silence_anchor = True

        return {
            "target_image": torch.stack(target_images, dim=0),  # [T, 3, 224, 224]
            "masked_image": torch.stack(masked_images, dim=0),  # [T, 3, 224, 224]
            "audio_context": torch.stack(audio_contexts, dim=0),  # [T, 16, 512]
            "video_id": seq_frames[0]["video_id"],
            "frame_index": [f["frame_index"] for f in seq_frames],
            "static_source_augmented": static_source_augmented,
            "silence_anchor": silence_anchor,
            "static_reference_frame_index": (
                int(reference_frame.get("frame_index", self.config.get("static_reference_frame_index", -1)))
                if static_source_augmented else -1
            ),
        }
