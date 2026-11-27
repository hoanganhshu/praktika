from __future__ import annotations

import csv
import json
import sys
from concurrent.futures import ThreadPoolExecutor, as_completed
from pathlib import Path

import cv2
import mediapipe as mp
import numpy as np
from mediapipe.tasks import python
from mediapipe.tasks.python import vision


PROJECT = Path(r"C:\Users\ACER\AndroidStudioProjects\Praktika")
ROOT = PROJECT / "lina_training" / "dataset_avatar_v2_clean"
MODEL = PROJECT / "models" / "face_landmarker.task"
BOX = (34.0, 18.0, 190.0, 124.0)
STRIDE = 6
LIP_INDICES = [
    0, 13, 14, 17, 37, 39, 40, 61, 78, 80, 81, 82, 84, 87, 88, 91,
    146, 178, 181, 185, 191, 267, 269, 270, 291, 308, 310, 311, 312,
    314, 317, 318, 321, 324, 375, 402, 405, 409, 415,
]


def make_landmarker() -> vision.FaceLandmarker:
    return vision.FaceLandmarker.create_from_options(
        vision.FaceLandmarkerOptions(
            base_options=python.BaseOptions(model_asset_path=str(MODEL)),
            running_mode=vision.RunningMode.VIDEO,
            num_faces=1,
            min_face_detection_confidence=0.25,
            min_face_presence_confidence=0.25,
            min_tracking_confidence=0.25,
        )
    )


def read_rows(clip_id: str) -> list[dict]:
    with (ROOT / "manifests" / f"{clip_id}.csv").open(encoding="utf-8", newline="") as file:
        return list(csv.DictReader(file))


def audit_clip(clip: dict) -> dict:
    clip_id = clip["clip_id"]
    rows = read_rows(clip_id)
    source = Path(clip["source"])
    start_source_frame = int(rows[0]["source_frame_index"])
    cap = cv2.VideoCapture(str(source))
    cap.set(cv2.CAP_PROP_POS_FRAMES, start_source_frame)
    detected = 0
    attempted = 0
    outside = 0
    bounds = []
    min_margin = float("inf")
    with make_landmarker() as landmarker:
        for local_index, row in enumerate(rows):
            ok, frame = cap.read()
            if not ok:
                break
            if local_index % STRIDE != 0 and local_index != len(rows) - 1:
                continue
            attempted += 1
            rgb = cv2.cvtColor(frame, cv2.COLOR_BGR2RGB)
            result = landmarker.detect_for_video(
                mp.Image(image_format=mp.ImageFormat.SRGB, data=rgb),
                int(round(local_index * 1000 / 24.0)),
            )
            if not result.face_landmarks:
                continue
            detected += 1
            landmarks = result.face_landmarks[0]
            height, width = frame.shape[:2]
            crop_x = float(row["x"])
            crop_y = float(row["y"])
            crop_size = float(row["size"])
            xs = [(landmarks[index].x * width - crop_x) * 224.0 / crop_size for index in LIP_INDICES]
            ys = [(landmarks[index].y * height - crop_y) * 224.0 / crop_size for index in LIP_INDICES]
            x0, y0, x1, y1 = min(xs), min(ys), max(xs), max(ys)
            bounds.append((x0, y0, x1, y1, local_index))
            margin = min(x0 - BOX[0], y0 - BOX[1], BOX[2] - x1, BOX[3] - y1)
            min_margin = min(min_margin, margin)
            outside += int(margin < 0)
    cap.release()
    if not bounds:
        envelope = None
    else:
        envelope = {
            "x0": min(item[0] for item in bounds),
            "y0": min(item[1] for item in bounds),
            "x1": max(item[2] for item in bounds),
            "y1": max(item[3] for item in bounds),
        }
    return {
        "clip_id": clip_id,
        "attempted": attempted,
        "detected": detected,
        "detection_rate": detected / max(1, attempted),
        "outside_samples": outside,
        "min_margin_px": min_margin if bounds else None,
        "lip_envelope": envelope,
    }


def main() -> None:
    clips = json.loads((ROOT / "clips.json").read_text(encoding="utf-8"))
    results = []
    with ThreadPoolExecutor(max_workers=4) as executor:
        futures = [executor.submit(audit_clip, clip) for clip in clips]
        for number, future in enumerate(as_completed(futures), start=1):
            results.append(future.result())
            if number % 25 == 0:
                print(f"audited {number}/{len(clips)}", flush=True)
    results.sort(key=lambda item: item["clip_id"])

    valid = [item for item in results if item["lip_envelope"] is not None]
    summary = {
        "box": {"x0": BOX[0], "y0": BOX[1], "x1": BOX[2], "y1": BOX[3]},
        "clips": len(results),
        "sample_stride_frames": STRIDE,
        "sampled_frames": sum(item["attempted"] for item in results),
        "detected_frames": sum(item["detected"] for item in results),
        "clips_with_any_lip_outside": sum(item["outside_samples"] > 0 for item in valid),
        "outside_samples": sum(item["outside_samples"] for item in valid),
        "worst_margin_px": min(item["min_margin_px"] for item in valid),
        "global_lip_envelope": {
            "x0": min(item["lip_envelope"]["x0"] for item in valid),
            "y0": min(item["lip_envelope"]["y0"] for item in valid),
            "x1": max(item["lip_envelope"]["x1"] for item in valid),
            "y1": max(item["lip_envelope"]["y1"] for item in valid),
        },
    }
    (ROOT / "mouth_box_audit.json").write_text(
        json.dumps({"summary": summary, "clips": results}, ensure_ascii=False, indent=2),
        encoding="utf-8",
    )

    worst = sorted(valid, key=lambda item: item["min_margin_px"])[:24]
    cards = []
    for item in worst:
        rows = read_rows(item["clip_id"])
        frame_index = len(rows) // 2
        image = cv2.imread(str(ROOT / rows[frame_index]["crop_path"]))
        cv2.rectangle(image, (int(BOX[0]), int(BOX[1])), (int(BOX[2]), int(BOX[3])), (0, 255, 0), 2)
        cv2.putText(image, item["clip_id"], (3, 216), cv2.FONT_HERSHEY_SIMPLEX, 0.31, (0, 255, 255), 1, cv2.LINE_AA)
        cards.append(image)
    sheet = np.vstack([np.hstack(cards[index:index + 6]) for index in range(0, 24, 6)])
    cv2.imwrite(str(ROOT / "mouth_box_worst_contact_sheet.png"), sheet, [cv2.IMWRITE_PNG_COMPRESSION, 4])
    print(json.dumps(summary, ensure_ascii=False, indent=2))


if __name__ == "__main__":
    main()
