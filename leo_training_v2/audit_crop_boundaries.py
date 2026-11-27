"""Audit mouth/nose/chin containment in final 224px training crops."""

from __future__ import annotations

import argparse
import json
from pathlib import Path

import cv2
import mediapipe as mp
import numpy as np
import pandas as pd
from mediapipe.tasks import python
from mediapipe.tasks.python import vision


MOUTH = [61, 146, 91, 181, 84, 17, 314, 405, 321, 375, 291,
         308, 324, 318, 402, 317, 14, 87, 178, 88, 95, 78, 191,
         80, 81, 82, 13, 312, 311, 310, 415]


def make_sheet(records: list[tuple[str, np.ndarray]], output: Path, cols: int = 8) -> None:
    cell, label_h = 224, 28
    rows = int(np.ceil(len(records) / cols))
    sheet = np.full((rows * (cell + label_h), cols * cell, 3), 24, np.uint8)
    for i, (label, image) in enumerate(records):
        row, col = divmod(i, cols)
        x, y = col * cell, row * (cell + label_h)
        sheet[y:y + cell, x:x + cell] = image
        cv2.putText(sheet, label, (x + 3, y + cell + 18),
                    cv2.FONT_HERSHEY_SIMPLEX, 0.38, (255, 255, 255), 1, cv2.LINE_AA)
    output.parent.mkdir(parents=True, exist_ok=True)
    cv2.imwrite(str(output), sheet)


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--dataset-root", type=Path, required=True)
    parser.add_argument("--model", type=Path, required=True)
    parser.add_argument("--stride", type=int, default=12)
    parser.add_argument("--output-dir", type=Path, required=True)
    args = parser.parse_args()

    parts = [pd.read_csv(args.dataset_root / f"{split}.csv", low_memory=False)
             for split in ("train", "validation", "test")]
    rows = pd.concat(parts, ignore_index=True)
    rows = rows[rows["frame_index"].astype(int) % args.stride == 0].copy()
    options = vision.FaceLandmarkerOptions(
        base_options=python.BaseOptions(model_asset_path=str(args.model.resolve())),
        running_mode=vision.RunningMode.IMAGE,
        num_faces=1,
        min_face_detection_confidence=0.25,
        min_face_presence_confidence=0.25,
    )
    records = []
    images: dict[int, np.ndarray] = {}
    with vision.FaceLandmarker.create_from_options(options) as detector:
        for index, row in rows.iterrows():
            image = cv2.imread(str(args.dataset_root / str(row["crop_path"])))
            if image is None:
                records.append({"index": index, "detected": False})
                continue
            result = detector.detect(mp.Image(
                image_format=mp.ImageFormat.SRGB,
                data=cv2.cvtColor(image, cv2.COLOR_BGR2RGB),
            ))
            if not result.face_landmarks:
                records.append({"index": index, "detected": False})
                continue
            points = result.face_landmarks[0]
            xs = np.asarray([points[i].x * 224.0 for i in MOUTH])
            ys = np.asarray([points[i].y * 224.0 for i in MOUTH])
            item = {
                "index": index, "video_id": str(row["video_id"]),
                "frame_index": int(row["frame_index"]), "detected": True,
                "mouth_left_margin": float(xs.min()),
                "mouth_right_margin": float(224.0 - xs.max()),
                "mouth_top_margin": float(ys.min()),
                "mouth_bottom_margin": float(224.0 - ys.max()),
                "nose_top_margin": float(points[2].y * 224.0),
                "chin_bottom_margin": float(224.0 - points[152].y * 224.0),
            }
            item["minimum_margin"] = min(
                item["mouth_left_margin"], item["mouth_right_margin"],
                item["nose_top_margin"], item["chin_bottom_margin"],
            )
            records.append(item)
            images[index] = image

    frame = pd.DataFrame(records)
    valid = frame[frame["detected"] == True].copy()  # noqa: E712
    args.output_dir.mkdir(parents=True, exist_ok=True)
    frame.to_csv(args.output_dir / "sampled_boundaries.csv", index=False)
    worst = valid.nsmallest(48, "minimum_margin")
    sheet = []
    for row in worst.itertuples(index=False):
        image = images[int(row.index)].copy()
        label = f"{row.video_id} f{row.frame_index} m{row.minimum_margin:.1f}"
        sheet.append((label, image))
    make_sheet(sheet, args.output_dir / "worst_48_boundaries.png")
    representatives = []
    all_rows = pd.concat(parts, ignore_index=True)
    for video_id, group in all_rows.groupby("video_id", sort=True):
        row = group.iloc[len(group) // 2]
        image = cv2.imread(str(args.dataset_root / str(row["crop_path"])))
        if image is not None:
            representatives.append((f"{video_id} f{int(row['frame_index'])}", image))
    make_sheet(representatives, args.output_dir / "all_224_videos_representative.png")
    summary = {
        "sampled_frames": int(len(frame)),
        "detected_frames": int(len(valid)),
        "detection_failures": int((frame["detected"] == False).sum()),  # noqa: E712
        "videos_checked": int(valid["video_id"].nunique()),
        "minimum_margin_px": float(valid["minimum_margin"].min()),
        "p01_margin_px": float(valid["minimum_margin"].quantile(0.01)),
        "frames_below_4px": int((valid["minimum_margin"] < 4.0).sum()),
        "frames_below_8px": int((valid["minimum_margin"] < 8.0).sum()),
        "minimum_chin_margin_px": float(valid["chin_bottom_margin"].min()),
        "minimum_nose_margin_px": float(valid["nose_top_margin"].min()),
        "minimum_mouth_side_margin_px": float(np.minimum(
            valid["mouth_left_margin"], valid["mouth_right_margin"]
        ).min()),
    }
    (args.output_dir / "summary.json").write_text(json.dumps(summary, indent=2), encoding="utf-8")
    print(json.dumps(summary, indent=2))


if __name__ == "__main__":
    main()
