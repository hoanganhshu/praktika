"""Render legacy vs raw-decoder lip-only compositing on a full static frame."""

from __future__ import annotations

import argparse
import json
import subprocess
from pathlib import Path

import cv2
import numpy as np
import pandas as pd
import torch
import yaml

from compare_full_face_compositing import blend_patch, feathered_ellipse
from mask_utils import apply_mask, create_lower_face_mask
from render_checkpoint_comparison import audio_context, audio_features, load_generator


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--config", type=Path, required=True)
    parser.add_argument("--checkpoint", type=Path, required=True)
    parser.add_argument("--audio", type=Path, required=True)
    parser.add_argument("--video-id", default="old_0199")
    parser.add_argument("--frame-index", type=int, default=50)
    parser.add_argument("--output", type=Path, required=True)
    args = parser.parse_args()

    cfg = yaml.safe_load(args.config.read_text(encoding="utf-8"))
    root = Path(cfg["dataset_root"])
    table = pd.concat([pd.read_csv(root / f"{split}.csv") for split in ("train", "validation", "test")])
    match = table[(table["video_id"].astype(str) == args.video_id) & (table["frame_index"] == args.frame_index)]
    if match.empty:
        raise RuntimeError(f"Frame {args.video_id}/{args.frame_index} not found")
    row = match.iloc[0]

    crop_bgr = cv2.imread(str(root / str(row["crop_path"])), cv2.IMREAD_COLOR)
    crop_bgr = cv2.resize(crop_bgr, (224, 224), interpolation=cv2.INTER_LINEAR)
    crop_rgb = cv2.cvtColor(crop_bgr, cv2.COLOR_BGR2RGB).astype(np.float32)
    legacy_alpha = create_lower_face_mask(224, cfg)
    hard_mask = (legacy_alpha >= 0.999).astype(np.float32)
    masked_rgb = apply_mask(crop_rgb, hard_mask, fill_mode=cfg.get("mask_fill_mode", "zero"))

    clips = json.loads((root / "clips.json").read_text(encoding="utf-8"))
    clip = next(item for item in clips if str(item.get("clip_id")) == args.video_id)
    source = cv2.VideoCapture(str(clip["source"]))
    source.set(cv2.CAP_PROP_POS_FRAMES, int(row["source_frame_index"]))
    ok, full_frame = source.read()
    source.release()
    if not ok:
        raise RuntimeError(f"Cannot read {clip['source']}")

    features, duration = audio_features(args.audio, cfg)
    fps = float(cfg["fps"])
    frame_count = int(np.ceil(duration * fps))
    model = load_generator(args.checkpoint, cfg)
    # The raw decoder contains untrained dark pixels outside the actual lips.
    # Keep the opaque core on the lips and use a short soft transition so those
    # pixels never enter the final face composite.
    fixed_alpha = feathered_ellipse(224, 64, 52, 160, 100, 10.0)
    x, y, crop_size = int(row["x"]), int(row["y"]), int(row["size"])

    height, width = full_frame.shape[:2]
    args.output.parent.mkdir(parents=True, exist_ok=True)
    silent = args.output.with_name(args.output.stem + ".silent.mp4")
    writer = cv2.VideoWriter(str(silent), cv2.VideoWriter_fourcc(*"mp4v"), fps, (width * 2, height))
    try:
        for start in range(0, frame_count, 8):
            end = min(frame_count, start + 8)
            images = np.repeat(masked_rgb.transpose(2, 0, 1)[None], end - start, axis=0)
            contexts = np.stack([audio_context(features, index, cfg) for index in range(start, end)])
            image_tensor = torch.from_numpy(images).float()
            audio_tensor = torch.from_numpy(contexts).float()
            with torch.inference_mode():
                legacy_batch = model(image_tensor, audio_tensor).clamp(0, 255).byte().numpy()
                raw_batch, _ = model.decode_raw(image_tensor, audio_tensor)
                raw_batch = raw_batch.clamp(0, 255).byte().numpy()

            for legacy_rgb, raw_rgb in zip(legacy_batch, raw_batch):
                legacy_bgr = cv2.cvtColor(legacy_rgb.transpose(1, 2, 0), cv2.COLOR_RGB2BGR)
                raw_bgr = cv2.cvtColor(raw_rgb.transpose(1, 2, 0), cv2.COLOR_RGB2BGR)
                legacy_full = blend_patch(full_frame, legacy_bgr, legacy_alpha, x, y, crop_size)
                fixed_full = blend_patch(
                    full_frame, raw_bgr, fixed_alpha, x, y, crop_size,
                    color_match=True,
                )
                cv2.putText(legacy_full, "CURRENT", (30, 55), cv2.FONT_HERSHEY_SIMPLEX, 1.2, (0, 255, 255), 3, cv2.LINE_AA)
                cv2.putText(fixed_full, "RAW LIP-ONLY FIX", (30, 55), cv2.FONT_HERSHEY_SIMPLEX, 1.2, (0, 255, 0), 3, cv2.LINE_AA)
                writer.write(np.concatenate([legacy_full, fixed_full], axis=1))
    finally:
        writer.release()

    subprocess.run([
        "ffmpeg", "-loglevel", "error", "-y", "-i", str(silent), "-i", str(args.audio),
        "-c:v", "libx264", "-pix_fmt", "yuv420p", "-c:a", "aac", "-shortest", str(args.output),
    ], check=True)
    silent.unlink(missing_ok=True)
    print(args.output.resolve())


if __name__ == "__main__":
    main()
