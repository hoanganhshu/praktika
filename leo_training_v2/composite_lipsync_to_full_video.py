"""Paste a generated Lina crop exactly like Praktika's Android compositor.

The generator output already contains its baked-in perimeter preservation.
The Android app scales and draws the complete rectangular bitmap once; adding
another alpha mask here double-blends the mouth and creates a visible soft box.
"""

from __future__ import annotations

import argparse
import subprocess
from pathlib import Path

import cv2
import pandas as pd
import yaml

def mux(silent: Path, audio: Path, output: Path) -> None:
    subprocess.run(
        [
            "ffmpeg", "-loglevel", "error", "-y", "-i", str(silent), "-i", str(audio),
            "-c:v", "libx264", "-pix_fmt", "yuv420p", "-c:a", "aac", "-shortest", str(output),
        ],
        check=True,
    )


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--generated", type=Path, required=True)
    parser.add_argument("--audio", type=Path, required=True)
    parser.add_argument("--output", type=Path, required=True)
    parser.add_argument(
        "--config", type=Path,
        default=Path(__file__).resolve().parent / "config_avatar_v2.yaml",
    )
    parser.add_argument("--source-split", choices=("train", "validation", "test"), default="validation")
    parser.add_argument("--source-video-id", type=str, default=None)
    args = parser.parse_args()

    root = Path(__file__).resolve().parent
    cfg = yaml.safe_load(args.config.read_text(encoding="utf-8"))
    dataset_root = Path(cfg["dataset_root"])
    split_df = pd.read_csv(dataset_root / f"{args.source_split}.csv")
    if args.source_video_id is None:
        video_id = str(split_df.iloc[0]["video_id"])
    else:
        video_id = args.source_video_id
    split_rows = split_df[split_df["video_id"].astype(str) == video_id].sort_values("frame_index")
    if split_rows.empty:
        raise RuntimeError(f"No {args.source_split} frames found for {video_id}")
    expected_audio = dataset_root / str(split_rows.iloc[0]["audio_path"])
    if args.source_split == "test" and Path(args.audio).resolve() != expected_audio.resolve():
        raise ValueError(f"Test video must use its paired held-out audio: {expected_audio}")
    # The cleaned v2 CSV already contains the exact source-frame index and
    # tracked square for every generated crop.  Using it avoids a second,
    # potentially different face detector during compositing.
    rows = split_rows.reset_index(drop=True)
    configured_source_root = cfg.get("source_video_dir")
    source_candidates = []
    if configured_source_root:
        source_candidates.append(Path(configured_source_root) / f"{video_id}.mp4")
    source_candidates.extend([
        dataset_root.parent / "dataset_new_pending_review" / "source" / f"{video_id}.mp4",
        dataset_root / "source" / f"{video_id}.mp4",
    ])
    source_path = next((path for path in source_candidates if path.exists()), None)
    if source_path is None:
        raise FileNotFoundError(
            f"Cannot locate source video {video_id}. Checked: {source_candidates}"
        )
    source = cv2.VideoCapture(str(source_path))
    generated = cv2.VideoCapture(str(args.generated))
    fps = float(cfg["fps"])
    width = int(source.get(cv2.CAP_PROP_FRAME_WIDTH))
    height = int(source.get(cv2.CAP_PROP_FRAME_HEIGHT))
    args.output.parent.mkdir(parents=True, exist_ok=True)
    silent = args.output.with_name(f"{args.output.stem}.silent.mp4")
    writer = cv2.VideoWriter(str(silent), cv2.VideoWriter_fourcc(*"mp4v"), fps, (width, height))
    frame_index = 0
    try:
        while True:
            ok_generated, generated_crop = generated.read()
            if not ok_generated:
                break

            source_index = min(frame_index, len(rows) - 1)
            row = rows.iloc[source_index]
            exact_source_index = int(row.get("source_frame_index", source_index))
            source.set(cv2.CAP_PROP_POS_FRAMES, exact_source_index)
            ok_source, frame = source.read()
            if not ok_source:
                raise RuntimeError(
                    f"Cannot read source frame {exact_source_index}: {source_path}"
                )
            x, y, size = int(row["x"]), int(row["y"]), int(row["size"])
            x0, y0 = max(0, x), max(0, y)
            x1, y1 = min(width, x + size), min(height, y + size)
            if x1 <= x0 or y1 <= y0:
                writer.write(frame)
                frame_index += 1
                continue

            focus_enabled = bool(cfg.get("focus_crop_enabled", False))
            focus_x = int(cfg.get("focus_crop_x0", 0)) if focus_enabled else 0
            focus_y = int(cfg.get("focus_crop_y0", 0)) if focus_enabled else 0
            focus_size = int(cfg.get("focus_crop_size", 224)) if focus_enabled else 224
            focus_scale = float(size) / 224.0
            patch_x = x + int(round(focus_x * focus_scale))
            patch_y = y + int(round(focus_y * focus_scale))
            patch_size = max(1, int(round(focus_size * focus_scale)))
            px0, py0 = max(0, patch_x), max(0, patch_y)
            px1, py1 = min(width, patch_x + patch_size), min(height, patch_y + patch_size)
            if px1 <= px0 or py1 <= py0:
                writer.write(frame)
                frame_index += 1
                continue

            generated_resized = cv2.resize(generated_crop, (patch_size, patch_size), interpolation=cv2.INTER_LINEAR)
            crop_x0, crop_y0 = px0 - patch_x, py0 - patch_y
            crop_x1, crop_y1 = crop_x0 + (px1 - px0), crop_y0 + (py1 - py0)
            # APK ImageUtils: scale -> translate -> drawBitmap. No second mask.
            frame[py0:py1, px0:px1] = generated_resized[
                crop_y0:crop_y1, crop_x0:crop_x1
            ]
            writer.write(frame)
            frame_index += 1
    finally:
        source.release()
        generated.release()
        writer.release()

    mux(silent, args.audio, args.output)
    silent.unlink(missing_ok=True)
    print(args.output)


if __name__ == "__main__":
    main()
