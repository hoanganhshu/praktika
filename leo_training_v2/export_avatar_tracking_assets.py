"""Export the fixed-size, interpolated lower-face boxes used by Android."""

from __future__ import annotations

import argparse
import csv
from pathlib import Path

import cv2
import numpy as np

from stable_box_tracking import (
    detect_lower_face,
    interpolate_missing,
    make_landmarker,
    smooth_centers,
)


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--video", type=Path, required=True)
    parser.add_argument("--model", type=Path, required=True)
    parser.add_argument("--output", type=Path, required=True)
    parser.add_argument("--crop-scale", type=float, default=0.85)
    args = parser.parse_args()

    capture = cv2.VideoCapture(str(args.video))
    fps = capture.get(cv2.CAP_PROP_FPS) or 24.0
    detections = []
    frame_index = 0
    with make_landmarker(args.model) as landmarker:
        while True:
            ok, frame = capture.read()
            if not ok:
                break
            timestamp_ms = int(round(frame_index * 1000.0 / fps))
            detections.append(detect_lower_face(landmarker, frame, timestamp_ms))
            frame_index += 1
    capture.release()

    interpolated = interpolate_missing(detections)
    if not interpolated:
        raise RuntimeError("No face detected in source video")
    tracked = smooth_centers(interpolated)
    crop_size = int(round(float(np.median([item.side for item in tracked])) * args.crop_scale))
    args.output.parent.mkdir(parents=True, exist_ok=True)
    with args.output.open("w", newline="", encoding="utf-8") as handle:
        writer = csv.writer(handle)
        writer.writerow(["center_x", "center_y"])
        writer.writerows((round(item.cx), round(item.cy)) for item in tracked)
    print(f"frames={len(tracked)} fps={fps:.3f} crop_size={crop_size} output={args.output}")


if __name__ == "__main__":
    main()
