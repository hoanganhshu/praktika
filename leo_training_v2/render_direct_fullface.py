"""Render Lina directly into moving source frames without an intermediate MP4.

This is a diagnostic for the Android composition path: model tensor -> bilinear
resize -> complete rectangular paste.  The temporary full-frame stream is FFV1
lossless, so the final H.264 file is encoded only once.
"""

from __future__ import annotations

import argparse
import subprocess
from pathlib import Path

import cv2
import pandas as pd
import yaml

from render_checkpoint_comparison import (
    audio_features,
    generate_frames,
    load_generator,
    source_frames,
)


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--config", type=Path, required=True)
    parser.add_argument("--checkpoint", type=Path, required=True)
    parser.add_argument("--audio", type=Path, required=True)
    parser.add_argument("--split", choices=("train", "validation", "test"), required=True)
    parser.add_argument("--video-id", required=True)
    parser.add_argument("--output", type=Path, required=True)
    args = parser.parse_args()

    cfg = yaml.safe_load(args.config.read_text(encoding="utf-8"))
    dataset_root = Path(cfg["dataset_root"])
    csv_root = Path(cfg.get("generator_csv_dir", dataset_root))
    rows = pd.read_csv(csv_root / f"{args.split}.csv")
    rows = rows[rows["video_id"].astype(str) == args.video_id].sort_values("frame_index")
    if rows.empty:
        raise RuntimeError(f"No rows for {args.video_id} in {args.split}")

    source_candidates = [
        dataset_root.parent / "dataset_new_pending_review" / "source" / f"{args.video_id}.mp4",
        dataset_root / "source" / f"{args.video_id}.mp4",
    ]
    source_path = next((p for p in source_candidates if p.exists()), None)
    if source_path is None:
        raise FileNotFoundError(source_candidates)

    features, _ = audio_features(args.audio, cfg)
    crop_inputs = source_frames(cfg, args.split, args.video_id, None)
    model = load_generator(args.checkpoint, cfg)
    generated = generate_frames(model, crop_inputs, features, len(rows), cfg)

    clean_rows = pd.read_csv(dataset_root / f"{args.split}.csv")
    clean_rows = clean_rows[clean_rows["video_id"].astype(str) == args.video_id]
    box_lookup = clean_rows.set_index("frame_index")[["x", "y", "size"]].to_dict("index")

    capture = cv2.VideoCapture(str(source_path))
    width = int(capture.get(cv2.CAP_PROP_FRAME_WIDTH))
    height = int(capture.get(cv2.CAP_PROP_FRAME_HEIGHT))
    fps = float(cfg["fps"])
    args.output.parent.mkdir(parents=True, exist_ok=True)
    lossless = args.output.with_suffix(".lossless.avi")
    writer = cv2.VideoWriter(
        str(lossless), cv2.VideoWriter_fourcc(*"FFV1"), fps, (width, height)
    )
    if not writer.isOpened():
        raise RuntimeError("Cannot open FFV1 lossless writer")

    try:
        for generated_crop, (_, row) in zip(generated, rows.iterrows()):
            # The generated crop was conditioned on source_crop_path.  Use
            # that exact neutral source frame as the canvas as well; pasting
            # it into the target speaking frame mixes two poses/boxes and
            # creates the large sliding rectangle seen in earlier reviews.
            source_index = int(row.get("source_frame_index_neutral", row.get("source_frame_index", row["frame_index"])))
            capture.set(cv2.CAP_PROP_POS_FRAMES, source_index)
            ok, frame = capture.read()
            if not ok:
                raise RuntimeError(f"Cannot read source frame {source_index}")
            # x/y/size in the paired CSV belong to the target frame. Resolve
            # the box of the actual neutral source frame from the clean CSV.
            box = box_lookup.get(source_index)
            if box is None:
                raise RuntimeError(f"No crop box for source frame {source_index}")
            x, y, size = int(box["x"]), int(box["y"]), int(box["size"])
            resized = cv2.resize(
                generated_crop, (size, size), interpolation=cv2.INTER_LINEAR
            )
            x0, y0 = max(0, x), max(0, y)
            x1, y1 = min(width, x + size), min(height, y + size)
            if x1 > x0 and y1 > y0:
                sx0, sy0 = x0 - x, y0 - y
                frame[y0:y1, x0:x1] = resized[
                    sy0:sy0 + (y1 - y0), sx0:sx0 + (x1 - x0)
                ]
            writer.write(frame)
    finally:
        capture.release()
        writer.release()

    subprocess.run([
        "ffmpeg", "-loglevel", "error", "-y", "-i", str(lossless),
        "-i", str(args.audio), "-c:v", "libx264", "-crf", "16",
        "-preset", "slow", "-pix_fmt", "yuv420p", "-c:a", "aac",
        "-shortest", str(args.output),
    ], check=True)
    lossless.unlink(missing_ok=True)
    print(args.output.resolve())


if __name__ == "__main__":
    main()
