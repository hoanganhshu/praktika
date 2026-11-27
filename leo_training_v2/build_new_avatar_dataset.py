from __future__ import annotations

import csv
import argparse
import hashlib
import json
import math
import os
import shutil
import statistics
import subprocess
import sys
from concurrent.futures import ThreadPoolExecutor, as_completed
from pathlib import Path

import cv2
import numpy as np


PROJECT = Path(r"C:\Users\ACER\AndroidStudioProjects\Praktika")
TRAINING = PROJECT / "lina_training"
PENDING = TRAINING / "dataset_new_pending_review"
OUTPUT = TRAINING / "dataset_avatar_v2_clean"
MODEL = PROJECT / "models" / "face_landmarker.task"
from stable_box_tracking import (  # noqa: E402
    crop_with_padding,
    detect_lower_face,
    interpolate_missing,
    make_landmarker,
    smooth_centers,
)


FPS = 24.0
TARGET_SIZE = 224
LANDMARK_STRIDE = 6
HOLDOUT_GROUPS = {"new_Video039", "new_Video040"}
CROP_SCALE = 1.0
MIN_BLUR_SCORE = 12.0


def group_for(row: dict) -> str:
    if row["series"] == "new":
        parts = row["original_zip_path"].replace("\\", "/").split("/")
        return f"new_{parts[0]}"
    number = int(row["clip_id"].split("_")[-1])
    return f"old_Video{((number - 1) // 4) + 1:03d}"


def split_for(group_id: str) -> str:
    bucket = int(hashlib.sha256(group_id.encode("utf-8")).hexdigest()[:8], 16) % 10
    if bucket == 0:
        return "test"
    if bucket == 1:
        return "validation"
    return "train"


def link_or_copy(source: Path, destination: Path) -> None:
    destination.parent.mkdir(parents=True, exist_ok=True)
    if destination.exists():
        return
    try:
        os.link(source, destination)
    except OSError:
        shutil.copy2(source, destination)


def extract_trimmed_audio(source: Path, destination: Path, start_sec: float, end_sec: float) -> None:
    destination.parent.mkdir(parents=True, exist_ok=True)
    subprocess.run(
        [
            "ffmpeg", "-hide_banner", "-loglevel", "error", "-y",
            "-ss", f"{start_sec:.9f}", "-to", f"{end_sec:.9f}", "-i", str(source),
            "-vn", "-ac", "1", "-ar", "24000", "-c:a", "pcm_s16le", str(destination),
        ],
        check=True,
    )


def process_clip(row: dict) -> dict:
    source = Path(row["source_path"])
    clip_id = row["clip_id"]
    start_frame = max(0, int(math.floor(float(row["logical_trim_start"]) * FPS)))
    end_frame = min(240, int(math.ceil(float(row["logical_trim_end"]) * FPS)))
    if end_frame - start_frame < 48:
        return {"clip_id": clip_id, "status": "reject", "reason": "less_than_2_seconds_after_trim"}

    cap = cv2.VideoCapture(str(source))
    cap.set(cv2.CAP_PROP_POS_FRAMES, start_frame)
    detections = []
    sampled_attempts = 0
    sampled_successes = 0
    with make_landmarker(MODEL) as landmarker:
        for local_index in range(end_frame - start_frame):
            ok, frame = cap.read()
            if not ok:
                break
            should_detect = local_index % LANDMARK_STRIDE == 0 or local_index == end_frame - start_frame - 1
            if should_detect:
                sampled_attempts += 1
                detection = detect_lower_face(landmarker, frame, int(round(local_index * 1000.0 / FPS)))
                sampled_successes += int(detection is not None)
                detections.append(detection)
            else:
                detections.append(None)
    cap.release()
    if len(detections) != end_frame - start_frame:
        return {"clip_id": clip_id, "status": "reject", "reason": "decode_short_read"}
    filled = interpolate_missing(detections)
    detection_rate = sampled_successes / max(1, sampled_attempts)
    if filled is None or detection_rate < 0.98:
        return {
            "clip_id": clip_id,
            "status": "reject",
            "reason": "face_detection_below_98pct",
            "detection_rate": detection_rate,
        }
    filled = smooth_centers(filled)
    detected_median_side = int(round(statistics.median(item.side for item in filled)))
    # Keep the same tracked centre but allow a character-specific tighter
    # square. Stella is framed farther away than Leo, so a 0.85 scale makes
    # the lips occupy more of the fixed 224px input without changing the
    # model tensor shape or introducing a second interpolation pass.
    median_side = int(round(detected_median_side * CROP_SCALE))
    median_side = max(64, min(median_side, 768))

    frame_dir = OUTPUT / "frames_224" / clip_id
    frame_dir.mkdir(parents=True, exist_ok=True)
    cap = cv2.VideoCapture(str(source))
    cap.set(cv2.CAP_PROP_POS_FRAMES, start_frame)
    frame_rows = []
    boxes = []
    for local_index, box in enumerate(filled):
        ok, frame = cap.read()
        if not ok:
            cap.release()
            return {"clip_id": clip_id, "status": "reject", "reason": "second_decode_short_read"}
        crop, x, y = crop_with_padding(frame, box.cx, box.cy, median_side)
        # Android Bitmap.createScaledBitmap(..., filter=true) in the Praktika
        # runtime is bilinear. Dataset crops must use the same interpolation as
        # inference, otherwise the model learns a different pixel distribution.
        resized = cv2.resize(crop, (TARGET_SIZE, TARGET_SIZE), interpolation=cv2.INTER_LINEAR)
        gray = cv2.cvtColor(resized, cv2.COLOR_BGR2GRAY)
        blur = float(cv2.Laplacian(gray, cv2.CV_64F).var())
        brightness = float(gray.mean())
        # Synthetic avatars can have intentionally smooth skin and lips. Blur
        # remains in the manifest for audit, but callers may set the threshold
        # to zero so valid temporal frames are not removed merely for having a
        # low Laplacian variance.
        quality_ok = blur >= MIN_BLUR_SCORE and 20.0 <= brightness <= 235.0
        rel = Path("frames_224") / clip_id / f"{local_index:06d}.png"
        cv2.imwrite(str(OUTPUT / rel), resized, [cv2.IMWRITE_PNG_COMPRESSION, 4])
        frame_rows.append(
            {
                "video_id": clip_id,
                "group_id": row["group_id"],
                "frame_index": local_index,
                "source_frame_index": start_frame + local_index,
                "timestamp_sec": f"{local_index / FPS:.6f}",
                "source_timestamp_sec": f"{(start_frame + local_index) / FPS:.6f}",
                "crop_path": rel.as_posix(),
                "x": x,
                "y": y,
                "size": median_side,
                "detected": int(detections[local_index] is not None),
                "blur_score": f"{blur:.3f}",
                "brightness": f"{brightness:.3f}",
                "split": row["split"],
                "audio_path": f"audio_24k_mono/{clip_id}.wav",
                "quality_ok": "1" if quality_ok else "0",
                "excluded_reason": "" if quality_ok else "frame_quality",
            }
        )
        boxes.append({"xmin": x, "ymin": y, "xmax": x + median_side, "ymax": y + median_side})
    cap.release()

    aligned_start = start_frame / FPS
    aligned_end = end_frame / FPS
    extract_trimmed_audio(source, OUTPUT / "audio_24k_mono" / f"{clip_id}.wav", aligned_start, aligned_end)
    manifest_dir = OUTPUT / "manifests"
    boxes_dir = OUTPUT / "boxes"
    manifest_dir.mkdir(parents=True, exist_ok=True)
    boxes_dir.mkdir(parents=True, exist_ok=True)
    with (manifest_dir / f"{clip_id}.csv").open("w", encoding="utf-8", newline="") as file:
        writer = csv.DictWriter(file, fieldnames=list(frame_rows[0]))
        writer.writeheader()
        writer.writerows(frame_rows)
    (boxes_dir / f"{clip_id}.json").write_text(json.dumps(boxes), encoding="utf-8")
    return {
        "clip_id": clip_id,
        "status": "keep",
        "group_id": row["group_id"],
        "split": row["split"],
        "source": str(source),
        "original_zip_path": row["original_zip_path"],
        "transcript": row["transcript_filename"],
        "start_frame": start_frame,
        "end_frame_exclusive": end_frame,
        "frames": len(frame_rows),
        "duration": len(frame_rows) / FPS,
        "detection_rate": detection_rate,
        "median_crop_size": median_side,
        "detected_median_crop_size": detected_median_side,
        "crop_scale": CROP_SCALE,
        "quality_frames": sum(item["quality_ok"] == "1" for item in frame_rows),
    }


def main() -> None:
    global PENDING, OUTPUT, HOLDOUT_GROUPS, CROP_SCALE, MIN_BLUR_SCORE
    parser = argparse.ArgumentParser(
        description="Build a clean 224px avatar dataset from an audited pending directory"
    )
    parser.add_argument("--pending-root", type=Path, default=PENDING)
    parser.add_argument("--output-root", type=Path, default=OUTPUT)
    parser.add_argument(
        "--holdout-clip", action="append", default=None,
        help="clip ID reserved outside train/validation/test; repeat as needed",
    )
    parser.add_argument(
        "--accept-flagged-clip", action="append", default=[],
        help=("Include a manually reviewed clip even if the coarse whole-frame "
              "audit flagged it. The override IDs are retained in dataset_summary.json."),
    )
    parser.add_argument(
        "--generic-groups", action="store_true",
        help="group each clip by its own ID for one-clip-per-video datasets",
    )
    parser.add_argument(
        "--crop-scale", type=float, default=1.0,
        help="Scale the tracked square around its stable centre before resizing to 224 (for example 0.85).",
    )
    parser.add_argument(
        "--min-blur-score", type=float, default=12.0,
        help="Diagnostic Laplacian threshold; use 0 for smooth synthetic avatars to preserve every aligned frame.",
    )
    args = parser.parse_args()
    PENDING = args.pending_root.resolve()
    OUTPUT = args.output_root.resolve()
    if not 0.65 <= args.crop_scale <= 1.25:
        raise ValueError("--crop-scale must be between 0.65 and 1.25")
    CROP_SCALE = float(args.crop_scale)
    MIN_BLUR_SCORE = max(0.0, float(args.min_blur_score))
    if args.holdout_clip is not None:
        HOLDOUT_GROUPS = set(args.holdout_clip)
    audit = json.loads((PENDING / "audit_manifest.json").read_text(encoding="utf-8"))
    rows = audit["clips"]
    flagged_dir = PENDING / "flagged_videos"
    holdout_dir = OUTPUT / "holdout_never_train_val_test"
    # Reports are written even when visual review accepts every flagged clip.
    flagged_dir.mkdir(parents=True, exist_ok=True)
    holdout_dir.mkdir(parents=True, exist_ok=True)
    manual_accepts = set(args.accept_flagged_clip)
    unknown_accepts = manual_accepts - {str(row["clip_id"]) for row in rows}
    if unknown_accepts:
        raise ValueError(f"Unknown --accept-flagged-clip IDs: {sorted(unknown_accepts)}")
    clean_rows = []
    for row in rows:
        source = Path(row["source_path"])
        row["group_id"] = row["clip_id"] if args.generic_groups else group_for(row)
        manually_accepted = row["clip_id"] in manual_accepts
        if row["frame_review_status"] != "ok" and not manually_accepted:
            link_or_copy(source, flagged_dir / f"{row['clip_id']}.mp4")
            continue
        if manually_accepted:
            row = dict(row)
            row["manual_review"] = "accepted_after_visual_review"
        if row["group_id"] in HOLDOUT_GROUPS:
            link_or_copy(source, holdout_dir / f"{row['clip_id']}.mp4")
            continue
        row["split"] = split_for(row["group_id"])
        clean_rows.append(row)

    OUTPUT.mkdir(parents=True, exist_ok=True)
    (flagged_dir / "README.json").write_text(
        json.dumps(
            [
                {
                    "clip_id": row["clip_id"],
                    "original_zip_path": row["original_zip_path"],
                    "reasons": row["frame_review_reasons"],
                }
                for row in rows if row["frame_review_status"] != "ok"
            ],
            ensure_ascii=False,
            indent=2,
        ),
        encoding="utf-8",
    )
    (holdout_dir / "README.json").write_text(
        json.dumps(
            {
                "groups": sorted(HOLDOUT_GROUPS),
                "purpose": "Never included in train, validation, or test; reserved for final manual verification.",
                "clips": [row["clip_id"] for row in rows if row["group_id"] in HOLDOUT_GROUPS and row["frame_review_status"] == "ok"],
            },
            ensure_ascii=False,
            indent=2,
        ),
        encoding="utf-8",
    )

    results = []
    with ThreadPoolExecutor(max_workers=4) as executor:
        futures = [executor.submit(process_clip, row) for row in clean_rows]
        for count, future in enumerate(as_completed(futures), start=1):
            result = future.result()
            results.append(result)
            if count % 10 == 0:
                print(f"processed {count}/{len(clean_rows)}", flush=True)

    kept = [item for item in results if item["status"] == "keep"]
    rejected = [item for item in results if item["status"] != "keep"]
    all_frame_rows = []
    for item in kept:
        with (OUTPUT / "manifests" / f"{item['clip_id']}.csv").open(encoding="utf-8") as file:
            all_frame_rows.extend(csv.DictReader(file))
    fieldnames = list(all_frame_rows[0])
    for filename, selected in [
        ("all_frames.csv", all_frame_rows),
        ("train.csv", [row for row in all_frame_rows if row["split"] == "train" and row["quality_ok"] == "1"]),
        ("validation.csv", [row for row in all_frame_rows if row["split"] == "validation" and row["quality_ok"] == "1"]),
        ("test.csv", [row for row in all_frame_rows if row["split"] == "test" and row["quality_ok"] == "1"]),
        ("excluded.csv", [row for row in all_frame_rows if row["quality_ok"] != "1"]),
    ]:
        with (OUTPUT / filename).open("w", encoding="utf-8", newline="") as file:
            writer = csv.DictWriter(file, fieldnames=fieldnames)
            writer.writeheader()
            writer.writerows(selected)

    groups_by_split = {
        split: sorted({item["group_id"] for item in kept if item["split"] == split})
        for split in ("train", "validation", "test")
    }
    clips_by_split = {
        split: sum(item["split"] == split for item in kept)
        for split in ("train", "validation", "test")
    }
    frames_by_split = {
        split: sum(int(row["quality_ok"]) for row in all_frame_rows if row["split"] == split)
        for split in ("train", "validation", "test")
    }
    summary = {
        "input_clips": len(rows),
        "flagged_clips_separated": sum(
            row["frame_review_status"] != "ok" and row["clip_id"] not in manual_accepts
            for row in rows
        ),
        "manual_review_accepted_clips": sorted(manual_accepts),
        "holdout_groups": sorted(HOLDOUT_GROUPS),
        "holdout_clips": sum(row["group_id"] in HOLDOUT_GROUPS and row["frame_review_status"] == "ok" for row in rows),
        "processed_clean_clips": len(clean_rows),
        "kept_clips": len(kept),
        "processing_rejects": rejected,
        "groups_by_split": groups_by_split,
        "clips_by_split": clips_by_split,
        "frames_by_split": frames_by_split,
        "total_output_frames": len(all_frame_rows),
        "quality_rejected_frames": sum(row["quality_ok"] != "1" for row in all_frame_rows),
        "crop": "v4 stable upper-face anchored lower-face square; fixed scaled median size, bilinear 224x224 PNG",
        "crop_scale": CROP_SCALE,
        "minimum_blur_score": MIN_BLUR_SCORE,
        "audio": "frame-aligned leading/trailing trim, PCM S16 mono 24000 Hz",
    }
    (OUTPUT / "dataset_summary.json").write_text(json.dumps(summary, ensure_ascii=False, indent=2), encoding="utf-8")
    (OUTPUT / "clips.json").write_text(json.dumps(kept, ensure_ascii=False, indent=2), encoding="utf-8")
    print(json.dumps(summary, ensure_ascii=False, indent=2))


if __name__ == "__main__":
    main()
