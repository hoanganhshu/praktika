"""Compare legacy rectangular and lip-focused compositing on a full frame."""

from __future__ import annotations

import argparse
import json
import subprocess
from pathlib import Path

import cv2
import numpy as np
import pandas as pd
import yaml

from mask_utils import create_lower_face_mask


def feathered_ellipse(size: int, x0: int, y0: int, x1: int, y1: int, feather: float) -> np.ndarray:
    hard = np.zeros((size, size), dtype=np.float32)
    center = ((x0 + x1) // 2, (y0 + y1) // 2)
    axes = (max(1, (x1 - x0) // 2), max(1, (y1 - y0) // 2))
    cv2.ellipse(hard, center, axes, 0, 0, 360, 1.0, -1)
    if feather <= 0:
        return hard
    outside = (hard < 0.5).astype(np.uint8)
    distance = cv2.distanceTransform(outside, cv2.DIST_L2, 5)
    ramp = 0.5 * (1.0 + np.cos(np.pi * np.clip(distance / feather, 0.0, 1.0)))
    ramp[distance >= feather] = 0.0
    return np.where(hard >= 0.5, 1.0, ramp).astype(np.float32)


def blend_patch(
    frame: np.ndarray,
    generated: np.ndarray,
    alpha_224: np.ndarray,
    x: int,
    y: int,
    size: int,
    color_match: bool = False,
) -> np.ndarray:
    result = frame.copy()
    h, w = result.shape[:2]
    resized = cv2.resize(generated, (size, size), interpolation=cv2.INTER_LINEAR)
    alpha = cv2.resize(alpha_224, (size, size), interpolation=cv2.INTER_LINEAR)
    x0, y0, x1, y1 = max(0, x), max(0, y), min(w, x + size), min(h, y + size)
    sx0, sy0 = x0 - x, y0 - y
    sx1, sy1 = sx0 + (x1 - x0), sy0 + (y1 - y0)
    foreground = resized[sy0:sy1, sx0:sx1].astype(np.float32)
    a = alpha[sy0:sy1, sx0:sx1, None].astype(np.float32)
    background = result[y0:y1, x0:x1].astype(np.float32)
    if color_match:
        # Match skin tone on the soft transition ring.  A robust median shift
        # removes the dark/bright halo without flattening lip detail.
        ring = (a[:, :, 0] > 0.08) & (a[:, :, 0] < 0.92)
        if int(ring.sum()) >= 32:
            shift = np.median(background[ring] - foreground[ring], axis=0)
            shift = np.clip(shift, -24.0, 24.0)
            foreground = np.clip(foreground + shift.reshape(1, 1, 3), 0, 255)
    result[y0:y1, x0:x1] = np.clip(foreground * a + background * (1.0 - a), 0, 255).astype(np.uint8)
    return result


def paste_patch_like_app(
    frame: np.ndarray,
    generated: np.ndarray,
    x: int,
    y: int,
    size: int,
) -> np.ndarray:
    """Match lite-avatar-sdk ImageUtils.kt exactly: scale then draw the full crop.

    The SDK does not apply an external alpha mask here. Seam protection is
    already part of the lip-sync model output, so applying the perimeter mask
    again would double-blend and soften the boundary.
    """
    result = frame.copy()
    h, w = result.shape[:2]
    resized = cv2.resize(generated, (size, size), interpolation=cv2.INTER_LINEAR)
    x0, y0, x1, y1 = max(0, x), max(0, y), min(w, x + size), min(h, y + size)
    if x1 <= x0 or y1 <= y0:
        return result
    sx0, sy0 = x0 - x, y0 - y
    sx1, sy1 = sx0 + (x1 - x0), sy0 + (y1 - y0)
    result[y0:y1, x0:x1] = resized[sy0:sy1, sx0:sx1]
    return result


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--config", type=Path, required=True)
    parser.add_argument("--generated", type=Path, required=True)
    parser.add_argument("--audio", type=Path, required=True)
    parser.add_argument("--video-id", default="old_0199")
    parser.add_argument("--frame-index", type=int, default=50)
    parser.add_argument("--output", type=Path, required=True)
    args = parser.parse_args()

    cfg = yaml.safe_load(args.config.read_text(encoding="utf-8"))
    root = Path(cfg["dataset_root"])
    rows = []
    for split in ("train", "validation", "test"):
        table = pd.read_csv(root / f"{split}.csv")
        match = table[(table["video_id"].astype(str) == args.video_id) & (table["frame_index"] == args.frame_index)]
        if not match.empty:
            rows.append(match.iloc[0])
    if not rows:
        raise RuntimeError(f"Frame {args.video_id}/{args.frame_index} not found")
    row = rows[0]

    clips = json.loads((root / "clips.json").read_text(encoding="utf-8"))
    clip = next(item for item in clips if str(item.get("clip_id")) == args.video_id)
    source_path = Path(clip["source"])
    capture = cv2.VideoCapture(str(source_path))
    capture.set(cv2.CAP_PROP_POS_FRAMES, int(row["source_frame_index"]))
    ok, full_frame = capture.read()
    capture.release()
    if not ok:
        raise RuntimeError(f"Cannot read source frame from {source_path}")

    x, y, crop_size = int(row["x"]), int(row["y"]), int(row["size"])
    legacy_alpha = create_lower_face_mask(224, cfg)
    fixed_alpha = feathered_ellipse(224, 42, 40, 182, 108, 18.0)

    generated = cv2.VideoCapture(str(args.generated))
    fps = float(cfg.get("fps", 24.0))
    height, width = full_frame.shape[:2]
    args.output.parent.mkdir(parents=True, exist_ok=True)
    silent = args.output.with_name(args.output.stem + ".silent.mp4")
    writer = cv2.VideoWriter(str(silent), cv2.VideoWriter_fourcc(*"mp4v"), fps, (width * 2, height))
    try:
        while True:
            ok, generated_crop = generated.read()
            if not ok:
                break
            legacy = paste_patch_like_app(full_frame, generated_crop, x, y, crop_size)
            fixed = blend_patch(
                full_frame, generated_crop, fixed_alpha, x, y, crop_size,
                color_match=True,
            )
            cv2.putText(legacy, "APP EXACT: DIRECT BOX", (30, 55), cv2.FONT_HERSHEY_SIMPLEX, 1.2, (0, 255, 255), 3, cv2.LINE_AA)
            cv2.putText(fixed, "EXPERIMENTAL LIP MASK", (30, 55), cv2.FONT_HERSHEY_SIMPLEX, 1.2, (0, 255, 0), 3, cv2.LINE_AA)
            writer.write(np.concatenate([legacy, fixed], axis=1))
    finally:
        generated.release()
        writer.release()

    subprocess.run([
        "ffmpeg", "-loglevel", "error", "-y", "-i", str(silent), "-i", str(args.audio),
        "-c:v", "libx264", "-pix_fmt", "yuv420p", "-c:a", "aac", "-shortest", str(args.output),
    ], check=True)
    silent.unlink(missing_ok=True)
    print(args.output.resolve())


if __name__ == "__main__":
    main()
