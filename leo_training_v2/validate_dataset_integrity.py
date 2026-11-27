"""Exhaustive integrity checks for the cleaned Lina dataset."""

from __future__ import annotations

import argparse
import json
from pathlib import Path

import cv2
import numpy as np
import pandas as pd
import soundfile as sf
import yaml

ROOT = Path(__file__).resolve().parent


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--config", type=Path, default=ROOT / "config.yaml")
    parser.add_argument("--skip-decode", action="store_true")
    args = parser.parse_args()
    cfg = yaml.safe_load(args.config.read_text(encoding="utf-8"))
    root = Path(cfg["dataset_root"])
    emb_root = Path(cfg["audio_embeddings_dir"])
    fps = float(cfg.get("fps", 24.0))
    errors: list[str] = []
    warnings: list[str] = []
    split_ids: dict[str, set[str]] = {}
    all_frames = []

    for split in ("train", "validation", "test"):
        path = root / f"{split}.csv"
        df = pd.read_csv(path, low_memory=False)
        df["video_id"] = df["video_id"].astype(str)
        split_ids[split] = set(df["video_id"])
        duplicated = df.duplicated(["video_id", "frame_index"]).sum()
        if duplicated:
            errors.append(f"{split}: {duplicated} duplicate video/frame rows")
        if "timestamp_sec" in df:
            timestamp_error = np.abs(df["timestamp_sec"] - df["frame_index"] / fps)
            if float(timestamp_error.max()) > 0.001:
                errors.append(f"{split}: timestamp mismatch max={timestamp_error.max():.6f}s")
        df["split_source"] = split
        all_frames.append(df)

    for left, right in (("train", "validation"), ("train", "test"), ("validation", "test")):
        overlap = split_ids[left] & split_ids[right]
        if overlap:
            errors.append(f"video leakage {left}/{right}: {sorted(overlap)}")

    frames = pd.concat(all_frames, ignore_index=True)
    ok = (frames["quality_ok"] == 1) & (
        frames["excluded_reason"].isna() | (frames["excluded_reason"] == "")
    )
    accepted = frames[ok].copy()
    unique_crops = accepted["crop_path"].drop_duplicates()
    missing_crops, invalid_images, wrong_shapes = [], [], []
    for relative in unique_crops:
        path = root / str(relative)
        if not path.exists():
            missing_crops.append(str(relative))
            continue
        if not args.skip_decode:
            image = cv2.imread(str(path), cv2.IMREAD_COLOR)
            if image is None:
                invalid_images.append(str(relative))
            elif image.shape[:2] != (224, 224):
                wrong_shapes.append(f"{relative}:{image.shape}")
    if missing_crops:
        errors.append(f"missing crops: {len(missing_crops)}")
    if invalid_images:
        errors.append(f"undecodable crops: {len(invalid_images)}")
    if wrong_shapes:
        errors.append(f"wrong crop shapes: {len(wrong_shapes)}")

    audio_errors = []
    embedding_errors = []
    for video_id, group in accepted.groupby("video_id"):
        audio_path = root / str(group.iloc[0]["audio_path"])
        if not audio_path.exists():
            audio_errors.append(f"{video_id}: missing audio")
        else:
            info = sf.info(str(audio_path))
            if info.samplerate != int(cfg.get("sample_rate", 24000)) or info.channels != 1:
                audio_errors.append(
                    f"{video_id}: audio is {info.samplerate}Hz/{info.channels}ch"
                )
        npy = emb_root / f"{video_id}.npy"
        meta = emb_root / f"{video_id}_metadata.json"
        if not npy.exists() or not meta.exists():
            embedding_errors.append(f"{video_id}: missing embedding or metadata")
            continue
        matrix = np.load(npy, mmap_mode="r")
        metadata = json.loads(meta.read_text(encoding="utf-8"))
        if matrix.ndim != 2 or matrix.shape[1] != 512:
            embedding_errors.append(f"{video_id}: embedding shape {matrix.shape}")
        if int(metadata.get("hop_samples", -1)) != int(cfg.get("audio_hop_samples", 960)):
            embedding_errors.append(f"{video_id}: wrong hop")
        if str(metadata.get("window_type", "start")) != str(cfg.get("audio_window_type", "start")):
            embedding_errors.append(f"{video_id}: wrong window type")
        if str(metadata.get("padding_mode", "")) != "zero":
            embedding_errors.append(f"{video_id}: padding is not zero")
        if int(metadata.get("initial_padding_samples", -1)) != int(
            cfg.get("audio_initial_padding_samples", 14400)
        ):
            embedding_errors.append(f"{video_id}: wrong initial audio padding")
        if int(metadata.get("tail_hops", 0)) < 15:
            embedding_errors.append(f"{video_id}: missing 15 trailing silence hops")
        if str(metadata.get("alignment_version", "")) != "praktika25_apk_prime600_forward_v2":
            embedding_errors.append(f"{video_id}: wrong alignment version")
        if not np.isfinite(matrix).all():
            embedding_errors.append(f"{video_id}: NaN/Inf embedding")
    if audio_errors:
        errors.extend(audio_errors)
    if embedding_errors:
        errors.extend(embedding_errors)

    audit_report = Path(
        cfg.get(
            "av_sync_audit_report",
            Path(cfg["output_dir"]) / "av_sync_audit" / "av_sync_offset_report.csv",
        )
    )
    review_ids: list[str] = []
    if audit_report.exists():
        audit = pd.read_csv(audit_report)
        active_ids = set(accepted["video_id"].astype(str))
        review_ids = sorted(
            set(audit.loc[audit["status"] == "review_offset", "video_id"].astype(str)) & active_ids
        )
        if review_ids:
            warnings.append(f"{len(review_ids)} active videos flagged for AV offset review")

    result = {
        "passed": not errors,
        "rows_total": int(len(frames)),
        "rows_accepted": int(len(accepted)),
        "videos": int(accepted["video_id"].nunique()),
        "split_videos": {key: len(value) for key, value in split_ids.items()},
        "decoded_images": 0 if args.skip_decode else int(len(unique_crops)),
        "errors": errors,
        "warnings": warnings,
        "review_offset_video_ids": review_ids,
    }
    output = Path(cfg["output_dir"]) / "dataset_integrity_report.json"
    output.parent.mkdir(parents=True, exist_ok=True)
    output.write_text(json.dumps(result, indent=2), encoding="utf-8")
    print(json.dumps(result, indent=2))
    print(output.resolve())
    raise SystemExit(0 if not errors else 1)


if __name__ == "__main__":
    main()
