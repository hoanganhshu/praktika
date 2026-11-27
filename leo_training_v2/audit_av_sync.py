"""Audit coarse audio/video offset using mouth opening and speech energy.

This is a dataset screening tool, not a replacement for a trained SyncNet.  It
uses the MediaPipe-derived outer-mouth height already stored by the cleaning
pipeline and compares it with short-time RMS speech energy over candidate
offsets.  High-confidence, non-zero peaks are useful for finding grossly
misaligned source clips; low-correlation clips are reported as uncertain.
"""

from __future__ import annotations

import argparse
import json
from pathlib import Path

import numpy as np
import pandas as pd
import soundfile as sf
import yaml


def zscore(values: np.ndarray) -> np.ndarray:
    values = np.asarray(values, dtype=np.float64)
    std = float(values.std())
    return (values - values.mean()) / max(std, 1e-8)


def rms_at_times(audio: np.ndarray, sr: int, times: np.ndarray, radius_ms: float = 35.0) -> np.ndarray:
    radius = max(1, int(round(sr * radius_ms / 1000.0)))
    squared = np.square(audio.astype(np.float64, copy=False))
    prefix = np.concatenate(([0.0], np.cumsum(squared)))
    centers = np.rint(times * sr).astype(np.int64)
    starts = np.clip(centers - radius, 0, len(audio))
    ends = np.clip(centers + radius, 0, len(audio))
    counts = np.maximum(1, ends - starts)
    return np.sqrt(np.maximum(0.0, (prefix[ends] - prefix[starts]) / counts))


def correlation(a: np.ndarray, b: np.ndarray) -> float:
    if len(a) < 20 or float(np.std(a)) < 1e-8 or float(np.std(b)) < 1e-8:
        return 0.0
    return float(np.mean(zscore(a) * zscore(b)))


def audit_video(rows: pd.DataFrame, root: Path, fps: float, max_lag: int) -> dict:
    rows = rows.sort_values("frame_index")
    audio_path = root / str(rows.iloc[0]["audio_path"])
    audio, sr = sf.read(str(audio_path), dtype="float32")
    if audio.ndim > 1:
        audio = audio.mean(axis=1)

    if "timestamp_sec" in rows.columns:
        times = rows["timestamp_sec"].to_numpy(np.float64)
    else:
        times = rows["frame_index"].to_numpy(np.float64) / fps

    # Normalize outer-mouth height by width to reduce scale/crop variation.
    height = rows["mouth_max_y"].to_numpy(np.float64) - rows["mouth_min_y"].to_numpy(np.float64)
    width = rows["mouth_max_x"].to_numpy(np.float64) - rows["mouth_min_x"].to_numpy(np.float64)
    opening = height / np.maximum(width, 1.0)

    scores: dict[int, float] = {}
    for lag in range(-max_lag, max_lag + 1):
        energy = np.log1p(100.0 * rms_at_times(audio, sr, times + lag / fps))
        scores[lag] = correlation(opening, energy)

    ranked = sorted(scores.items(), key=lambda item: item[1], reverse=True)
    best_lag, best_corr = ranked[0]
    zero_corr = scores[0]
    second_corr = ranked[1][1]
    confidence = best_corr - second_corr
    reliable = best_corr >= 0.15
    if not reliable:
        status = "uncertain_low_correlation"
    elif abs(best_lag) >= 3 and best_corr - zero_corr >= 0.03:
        status = "review_offset"
    else:
        status = "ok_near_zero"

    return {
        "video_id": str(rows.iloc[0]["video_id"]),
        "frames": int(len(rows)),
        "best_lag_frames": int(best_lag),
        "best_lag_ms": float(best_lag / fps * 1000.0),
        "best_correlation": float(best_corr),
        "zero_lag_correlation": float(zero_corr),
        "peak_margin": float(confidence),
        "status": status,
        "audio_path": str(audio_path),
    }


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--config", type=Path, default=Path("config_audiofix.yaml"))
    parser.add_argument("--max-lag", type=int, default=12)
    args = parser.parse_args()

    cfg = yaml.safe_load(args.config.read_text(encoding="utf-8"))
    root = Path(cfg["dataset_root"])
    fps = float(cfg.get("fps", 24.0))
    audit_path = root / "mouth_audit" / "frame_audit_source_active.csv"
    df = pd.read_csv(audit_path)
    df = df[(df["quality_ok"] == 1) & df["mouth_min_x"].notna()].copy()

    results = [audit_video(group, root, fps, args.max_lag) for _, group in df.groupby("video_id")]
    report = pd.DataFrame(results).sort_values(
        ["status", "best_correlation"], ascending=[True, False]
    )
    output_dir = Path(cfg["output_dir"]) / "av_sync_audit"
    output_dir.mkdir(parents=True, exist_ok=True)
    csv_path = output_dir / "av_sync_offset_report.csv"
    report.to_csv(csv_path, index=False)

    summary = {
        "videos": int(len(report)),
        "status_counts": {str(k): int(v) for k, v in report["status"].value_counts().items()},
        "median_best_lag_frames_reliable": float(
            report.loc[report["best_correlation"] >= 0.15, "best_lag_frames"].median()
        ),
        "note": "Coarse screening only; review_offset clips require visual confirmation.",
    }
    json_path = output_dir / "summary.json"
    json_path.write_text(json.dumps(summary, indent=2), encoding="utf-8")
    print(json.dumps(summary, indent=2))
    print(csv_path.resolve())


if __name__ == "__main__":
    main()
