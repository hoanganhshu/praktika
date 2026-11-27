"""Per-frame audit for an externally composited avatar render."""

from __future__ import annotations

import argparse
import csv
import json
import statistics
from pathlib import Path

import cv2
import numpy as np
import soundfile as sf

from stable_box_tracking import detect_lower_face, interpolate_missing, make_landmarker, smooth_centers


def frames(path: Path) -> tuple[list[np.ndarray], float]:
    capture = cv2.VideoCapture(str(path))
    fps = float(capture.get(cv2.CAP_PROP_FPS))
    result = []
    while True:
        ok, frame = capture.read()
        if not ok:
            break
        result.append(frame)
    capture.release()
    return result, fps


def strip_jump(image: np.ndarray, x: int, y: int, side: int) -> float:
    height, width = image.shape[:2]
    x0, y0 = max(1, x), max(1, y)
    x1, y1 = min(width - 1, x + side), min(height - 1, y + side)
    values = [
        np.abs(image[y0:y1, x0].astype(np.float32) - image[y0:y1, x0 - 1]).mean(),
        np.abs(image[y0:y1, x1 - 1].astype(np.float32) - image[y0:y1, x1]).mean(),
        np.abs(image[y0, x0:x1].astype(np.float32) - image[y0 - 1, x0:x1]).mean(),
        np.abs(image[y1 - 1, x0:x1].astype(np.float32) - image[y1, x0:x1]).mean(),
    ]
    return float(np.mean(values))


def region(x: int, y: int, side: int, rect: tuple[int, int, int, int]) -> tuple[slice, slice]:
    x0, y0, x1, y1 = rect
    return (
        slice(y + round(y0 / 224 * side), y + round(y1 / 224 * side)),
        slice(x + round(x0 / 224 * side), x + round(x1 / 224 * side)),
    )


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--source", type=Path, required=True)
    parser.add_argument("--render", type=Path, required=True)
    parser.add_argument("--audio", type=Path, required=True)
    parser.add_argument("--face-model", type=Path, required=True)
    parser.add_argument("--output-dir", type=Path, required=True)
    parser.add_argument(
        "--fixed-box", type=str, default=None, metavar="X,Y,SIDE",
        help="Use the calibrated stable-head crop instead of face tracking",
    )
    args = parser.parse_args()

    source, fps = frames(args.source)
    output, output_fps = frames(args.render)
    count = min(len(source), len(output))
    if abs(fps - output_fps) > 0.01:
        raise ValueError("FPS mismatch")
    source, output = source[:count], output[:count]

    if args.fixed_box:
        values = [int(value.strip()) for value in args.fixed_box.split(",")]
        if len(values) != 3 or values[2] <= 0:
            raise ValueError("--fixed-box must be X,Y,SIDE with SIDE > 0")
        fixed_x, fixed_y, side = values
        boxes = None
    else:
        detections = []
        with make_landmarker(args.face_model) as detector:
            for index, frame in enumerate(source):
                detections.append(detect_lower_face(detector, frame, round(index * 1000 / fps)))
        boxes = interpolate_missing(detections)
        if boxes is None:
            raise RuntimeError("Face tracking failed")
        boxes = smooth_centers(boxes)
        side = round(statistics.median(item.side for item in boxes))

    audio, sample_rate = sf.read(args.audio, dtype="float32")
    if audio.ndim > 1:
        audio = audio.mean(axis=1)
    rows = []
    previous_residual = None
    audio_energy = []
    for index, (original, rendered) in enumerate(zip(source, output)):
        if boxes is None:
            x, y = fixed_x, fixed_y
        else:
            box = boxes[index]
            x = round(box.cx) - side // 2
            y = round(box.cy) - side // 2
        crop_slice = (slice(y, y + side), slice(x, x + side))
        mouth_slice = region(x, y, side, (44, 84, 180, 146))
        nose_slice = region(x, y, side, (44, 20, 180, 84))
        residual = rendered.astype(np.float32) - original.astype(np.float32)
        mouth_gray = cv2.cvtColor(rendered[mouth_slice], cv2.COLOR_BGR2GRAY)
        source_mouth_gray = cv2.cvtColor(original[mouth_slice], cv2.COLOR_BGR2GRAY)
        mouth_sharp = float(cv2.Laplacian(mouth_gray, cv2.CV_64F).var())
        source_sharp = float(cv2.Laplacian(source_mouth_gray, cv2.CV_64F).var())
        temporal = 0.0 if previous_residual is None else float(
            np.abs(residual[crop_slice] - previous_residual[crop_slice]).mean()
        )
        previous_residual = residual
        center = round(index / fps * sample_rate)
        radius = round(0.02 * sample_rate)
        segment = audio[max(0, center - radius):min(len(audio), center + radius)]
        energy = float(np.sqrt(np.mean(segment * segment) + 1e-12)) if len(segment) else 0.0
        audio_energy.append(energy)
        rows.append({
            "frame": index,
            "time_sec": index / fps,
            "mouth_change": float(np.abs(residual[mouth_slice]).mean()),
            "nose_change": float(np.abs(residual[nose_slice]).mean()),
            "mouth_sharpness": mouth_sharp,
            "source_mouth_sharpness": source_sharp,
            "sharpness_ratio": mouth_sharp / max(source_sharp, 1e-6),
            "seam_excess": strip_jump(rendered, x, y, side) - strip_jump(original, x, y, side),
            "temporal_residual_change": temporal,
            "audio_rms": energy,
        })

    # Rank every frame by robust z-scores; low sharpness is bad, other metrics high are bad.
    keys = ("nose_change", "seam_excess", "temporal_residual_change")
    for row in rows:
        score = 0.0
        for key in keys:
            values = np.asarray([item[key] for item in rows], np.float32)
            median = float(np.median(values))
            mad = float(np.median(np.abs(values - median))) + 1e-6
            score += max(0.0, (row[key] - median) / (1.4826 * mad))
        score += max(0.0, (0.75 - row["sharpness_ratio"]) / 0.15)
        row["artifact_score"] = score

    args.output_dir.mkdir(parents=True, exist_ok=True)
    with (args.output_dir / "per_frame.csv").open("w", newline="", encoding="utf-8") as file:
        writer = csv.DictWriter(file, fieldnames=list(rows[0]))
        writer.writeheader()
        writer.writerows(rows)

    worst = sorted(rows, key=lambda item: item["artifact_score"], reverse=True)[:12]
    panels = []
    for item in worst:
        index = int(item["frame"])
        diff = cv2.absdiff(source[index], output[index])
        panel = np.hstack([source[index], output[index], np.clip(diff * 4, 0, 255)])
        panel = cv2.resize(panel, (960, 181), interpolation=cv2.INTER_AREA)
        cv2.putText(panel, f"frame {index}  t={item['time_sec']:.3f}s  score={item['artifact_score']:.2f}",
                    (8, 20), cv2.FONT_HERSHEY_SIMPLEX, .5, (0, 255, 255), 1, cv2.LINE_AA)
        panels.append(panel)
    cv2.imwrite(str(args.output_dir / "worst_frames.png"), np.vstack(panels))

    summary = {
        "frames_checked": count,
        "fps": fps,
        "worst_frames": [int(item["frame"]) for item in worst],
        "metrics": {
            key: {
                "mean": float(np.mean([row[key] for row in rows])),
                "p95": float(np.percentile([row[key] for row in rows], 95)),
                "max": float(np.max([row[key] for row in rows])),
            }
            for key in ("mouth_change", "nose_change", "sharpness_ratio", "seam_excess", "temporal_residual_change")
        },
    }
    (args.output_dir / "summary.json").write_text(json.dumps(summary, indent=2), encoding="utf-8")
    print(json.dumps(summary, indent=2))


if __name__ == "__main__":
    main()
