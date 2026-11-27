from __future__ import annotations

import csv
import json
import wave
from collections import defaultdict
from pathlib import Path

import cv2
import numpy as np


ROOT = Path(r"C:\Users\ACER\AndroidStudioProjects\Praktika\lina_training\dataset_avatar_v2_clean")
PENDING = Path(r"C:\Users\ACER\AndroidStudioProjects\Praktika\lina_training\dataset_new_pending_review")


def read_csv(path: Path) -> list[dict]:
    with path.open(encoding="utf-8-sig", newline="") as file:
        return list(csv.DictReader(file))


def main() -> None:
    all_rows = read_csv(ROOT / "all_frames.csv")
    splits = {name: read_csv(ROOT / f"{name}.csv") for name in ("train", "validation", "test")}
    clips = json.loads((ROOT / "clips.json").read_text(encoding="utf-8"))
    issues = []

    keys = [(row["video_id"], int(row["frame_index"])) for row in all_rows]
    if len(keys) != len(set(keys)):
        issues.append("duplicate_frame_keys")
    paths = [row["crop_path"] for row in all_rows]
    if len(paths) != len(set(paths)):
        issues.append("duplicate_crop_paths")

    split_groups = {name: {row["group_id"] for row in rows} for name, rows in splits.items()}
    split_clips = {name: {row["video_id"] for row in rows} for name, rows in splits.items()}
    for left in splits:
        for right in splits:
            if left < right and split_groups[left] & split_groups[right]:
                issues.append(f"group_leakage:{left}:{right}")
            if left < right and split_clips[left] & split_clips[right]:
                issues.append(f"clip_leakage:{left}:{right}")
    holdout_groups = {"new_Video039", "new_Video040"}
    if holdout_groups & set().union(*split_groups.values()):
        issues.append("holdout_group_leakage")

    unreadable = []
    wrong_shape = []
    actual_blur = []
    actual_brightness = []
    samples = []
    sample_step = max(1, len(all_rows) // 24)
    for index, row in enumerate(all_rows):
        path = ROOT / row["crop_path"]
        image = cv2.imread(str(path), cv2.IMREAD_COLOR)
        if image is None:
            unreadable.append(row["crop_path"])
            continue
        if image.shape != (224, 224, 3):
            wrong_shape.append((row["crop_path"], list(image.shape)))
        gray = cv2.cvtColor(image, cv2.COLOR_BGR2GRAY)
        actual_blur.append(float(cv2.Laplacian(gray, cv2.CV_64F).var()))
        actual_brightness.append(float(gray.mean()))
        if index % sample_step == 0 and len(samples) < 24:
            preview = image.copy()
            cv2.putText(preview, row["video_id"], (4, 216), cv2.FONT_HERSHEY_SIMPLEX, 0.32, (0, 255, 255), 1, cv2.LINE_AA)
            samples.append(preview)
        if (index + 1) % 10000 == 0:
            print(f"validated images {index + 1}/{len(all_rows)}", flush=True)

    if samples:
        while len(samples) < 24:
            samples.append(np.zeros_like(samples[0]))
        sheet = np.vstack([np.hstack(samples[i:i + 6]) for i in range(0, 24, 6)])
        cv2.imwrite(str(ROOT / "crop_contact_sheet.png"), sheet, [cv2.IMWRITE_PNG_COMPRESSION, 4])

    videos = {row["video_id"] for row in all_rows}
    bad_audio = []
    av_duration_mismatch = []
    frame_counts = defaultdict(int)
    for row in all_rows:
        frame_counts[row["video_id"]] += 1
    for video_id in sorted(videos):
        path = ROOT / "audio_24k_mono" / f"{video_id}.wav"
        if not path.is_file():
            bad_audio.append((video_id, "missing"))
            continue
        with wave.open(str(path), "rb") as wav:
            fmt = (wav.getnchannels(), wav.getsampwidth(), wav.getframerate())
            duration = wav.getnframes() / wav.getframerate()
        if fmt != (1, 2, 24000):
            bad_audio.append((video_id, fmt))
        expected = frame_counts[video_id] / 24.0
        if abs(duration - expected) > 1 / 24000:
            av_duration_mismatch.append((video_id, duration, expected))

    manifest_files = {path.stem for path in (ROOT / "manifests").glob("*.csv")}
    box_files = {path.stem for path in (ROOT / "boxes").glob("*.json")}
    audio_files = {path.stem for path in (ROOT / "audio_24k_mono").glob("*.wav")}
    frame_dirs = {path.name for path in (ROOT / "frames_224").iterdir() if path.is_dir()}
    for label, found in (("manifest", manifest_files), ("box", box_files), ("audio", audio_files), ("frame_dir", frame_dirs)):
        if found != videos:
            issues.append(f"{label}_set_mismatch")

    pending_audit = json.loads((PENDING / "audit_manifest.json").read_text(encoding="utf-8"))
    flagged_ids = {row["clip_id"] for row in pending_audit["clips"] if row["frame_review_status"] != "ok"}
    separated_ids = {path.stem for path in (PENDING / "flagged_29_videos").glob("*.mp4")}
    if flagged_ids != separated_ids:
        issues.append("flagged_folder_mismatch")

    by_clip = defaultdict(list)
    for row in all_rows:
        by_clip[row["video_id"]].append(int(row["frame_index"]))
    discontinuous = [
        video_id for video_id, indices in by_clip.items()
        if sorted(indices) != list(range(len(indices)))
    ]
    if discontinuous:
        issues.append("discontinuous_frame_indices")

    summary = {
        "status": "PASS" if not issues and not unreadable and not wrong_shape and not bad_audio and not av_duration_mismatch else "REVIEW",
        "clips": len(videos),
        "frames": len(all_rows),
        "split_clips": {name: len(items) for name, items in split_clips.items()},
        "split_groups": {name: len(items) for name, items in split_groups.items()},
        "flagged_videos_separated": len(separated_ids),
        "holdout_files": len(list((ROOT / "holdout_never_train_val_test").glob("*.mp4"))),
        "issues": issues,
        "unreadable_images": len(unreadable),
        "wrong_shape_images": len(wrong_shape),
        "bad_audio": bad_audio,
        "av_duration_mismatch": av_duration_mismatch,
        "blur": {
            "min": min(actual_blur),
            "p1": float(np.percentile(actual_blur, 1)),
            "median": float(np.median(actual_blur)),
        },
        "brightness": {
            "min": min(actual_brightness),
            "max": max(actual_brightness),
            "median": float(np.median(actual_brightness)),
        },
        "crop_contact_sheet": str(ROOT / "crop_contact_sheet.png"),
    }
    (ROOT / "dataset_validation.json").write_text(json.dumps(summary, ensure_ascii=False, indent=2), encoding="utf-8")
    print(json.dumps(summary, ensure_ascii=False, indent=2))


if __name__ == "__main__":
    main()
