from __future__ import annotations

import csv
import argparse
import json
import math
import re
import subprocess
import zipfile
from collections import deque
from concurrent.futures import ThreadPoolExecutor, as_completed
from pathlib import Path

import cv2
import numpy as np


ROOT = Path(r"C:\Users\ACER\AndroidStudioProjects\Praktika\lina_training\dataset_new_pending_review")
SOURCES = [
    ("new", Path(r"C:\Users\ACER\Downloads\avatar_series_new_171clips_by_video.zip")),
    ("old", Path(r"C:\Users\ACER\Downloads\avatar_series_old_200clips.zip")),
]
SR = 24_000
FPS = 24.0
SILENCE_DB = -42.0
MIN_KEEP_SECONDS = 0.20


def safe_id(series: str, index: int, original: str) -> str:
    match = re.search(r"(?:^|/)Video(\d{3})(?:/|$)", original.replace("\\", "/"), re.I)
    if match:
        return f"{series}_v{int(match.group(1)):03d}_{index:04d}"
    return f"{series}_{index:04d}"


def extract_sources() -> list[dict]:
    rows = []
    source_dir = ROOT / "source"
    source_dir.mkdir(parents=True, exist_ok=True)
    for series, zip_path in SOURCES:
        with zipfile.ZipFile(zip_path) as archive:
            videos = [item for item in archive.infolist() if not item.is_dir() and item.filename.lower().endswith(".mp4")]
            for index, info in enumerate(videos, start=1):
                clip_id = safe_id(series, index, info.filename)
                local = source_dir / f"{clip_id}.mp4"
                if not local.exists() or local.stat().st_size != info.file_size:
                    with archive.open(info) as src, local.open("wb") as dst:
                        while chunk := src.read(1024 * 1024):
                            dst.write(chunk)
                rows.append(
                    {
                        "clip_id": clip_id,
                        "series": series,
                        "zip_path": str(zip_path),
                        "original_zip_path": info.filename,
                        "transcript_filename": Path(info.filename).stem,
                        "source_path": str(local),
                    }
                )
    return rows


def decode_audio(path: Path) -> np.ndarray:
    result = subprocess.run(
        [
            "ffmpeg", "-v", "error", "-i", str(path), "-vn", "-ac", "1", "-ar", str(SR),
            "-f", "f32le", "pipe:1",
        ],
        check=True,
        capture_output=True,
    )
    return np.frombuffer(result.stdout, dtype="<f4")


def runs(mask: np.ndarray) -> list[tuple[int, int]]:
    padded = np.pad(mask.astype(np.int8), (1, 1))
    changes = np.flatnonzero(np.diff(padded))
    return list(zip(changes[::2], changes[1::2]))


def audit_audio(path: Path) -> dict:
    audio = decode_audio(path)
    frame_samples = int(SR * 0.02)
    usable = len(audio) // frame_samples * frame_samples
    blocks = audio[:usable].reshape(-1, frame_samples)
    rms = np.sqrt(np.mean(blocks * blocks, axis=1) + 1e-12)
    db = 20.0 * np.log10(rms + 1e-12)
    active_raw = db > SILENCE_DB
    # Bridge very short gaps and reject isolated one-frame noise.
    active = np.convolve(active_raw.astype(np.int16), np.ones(5, dtype=np.int16), mode="same") >= 2
    if np.any(active):
        first = int(np.flatnonzero(active)[0])
        last = int(np.flatnonzero(active)[-1]) + 1
        trim_start = max(0.0, first * 0.02 - MIN_KEEP_SECONDS)
        trim_end = min(len(audio) / SR, last * 0.02 + MIN_KEEP_SECONDS)
    else:
        trim_start = 0.0
        trim_end = len(audio) / SR
    silent_runs = [(a * 0.02, b * 0.02) for a, b in runs(~active) if (b - a) * 0.02 >= 0.5]
    internal = [(a, b) for a, b in silent_runs if a > trim_start + 0.25 and b < trim_end - 0.25]
    peak = float(np.max(np.abs(audio))) if audio.size else 0.0
    total_rms = float(np.sqrt(np.mean(audio * audio) + 1e-12)) if audio.size else 0.0
    return {
        "audio_seconds": len(audio) / SR,
        "audio_peak_dbfs": 20.0 * math.log10(max(peak, 1e-12)),
        "audio_rms_dbfs": 20.0 * math.log10(max(total_rms, 1e-12)),
        "leading_silence_seconds": trim_start,
        "trailing_silence_seconds": len(audio) / SR - trim_end,
        "logical_trim_start": trim_start,
        "logical_trim_end": trim_end,
        "logical_duration": trim_end - trim_start,
        "internal_silence_runs": internal,
        "audio_no_activity": not bool(np.any(active)),
    }


def gradient(gray: np.ndarray) -> np.ndarray:
    small = cv2.resize(gray, None, fx=0.5, fy=0.5, interpolation=cv2.INTER_AREA)
    gx = cv2.Sobel(small, cv2.CV_32F, 1, 0, ksize=3)
    gy = cv2.Sobel(small, cv2.CV_32F, 0, 1, ksize=3)
    return cv2.magnitude(gx, gy)


def audit_video(path: Path) -> tuple[dict, list[tuple[float, int, np.ndarray]]]:
    capture = cv2.VideoCapture(str(path))
    expected_frames = int(round(capture.get(cv2.CAP_PROP_FRAME_COUNT)))
    width = int(round(capture.get(cv2.CAP_PROP_FRAME_WIDTH)))
    height = int(round(capture.get(cv2.CAP_PROP_FRAME_HEIGHT)))
    fps = float(capture.get(cv2.CAP_PROP_FPS))
    # Stable upper-face region excludes the mouth; mouth region is tracked separately.
    upper_box = (int(0.32 * width), int(0.07 * height), int(0.69 * width), int(0.46 * height))
    mouth_box = (int(0.40 * width), int(0.39 * height), int(0.61 * width), int(0.66 * height))
    reference_grad = None
    previous_upper = None
    shifts = []
    responses = []
    adjacent_upper = []
    adjacent_mouth = []
    brightness = []
    worst: list[tuple[float, int, np.ndarray]] = []
    frame_index = 0
    while True:
        ok, frame = capture.read()
        if not ok:
            break
        gray = cv2.cvtColor(frame, cv2.COLOR_BGR2GRAY)
        x1, y1, x2, y2 = upper_box
        upper = gray[y1:y2, x1:x2]
        grad = gradient(upper)
        if reference_grad is None:
            reference_grad = grad.copy()
        shift, response = cv2.phaseCorrelate(reference_grad, grad)
        shift_magnitude = float(math.hypot(shift[0] * 2.0, shift[1] * 2.0))
        shifts.append(shift_magnitude)
        responses.append(float(response))
        brightness.append(float(np.mean(gray)))
        if previous_upper is not None:
            upper_diff = float(np.mean(cv2.absdiff(upper, previous_upper)))
            mx1, my1, mx2, my2 = mouth_box
            mouth = gray[my1:my2, mx1:mx2]
            prev_mouth = previous_gray[my1:my2, mx1:mx2]
            mouth_diff = float(np.mean(cv2.absdiff(mouth, prev_mouth)))
            adjacent_upper.append(upper_diff)
            adjacent_mouth.append(mouth_diff)
            anomaly_score = shift_magnitude + max(0.0, upper_diff - 1.0) * 3.0 + max(0.0, 0.15 - response) * 20.0
            if len(worst) < 4 or anomaly_score > worst[0][0]:
                worst.append((anomaly_score, frame_index, frame.copy()))
                worst.sort(key=lambda item: item[0])
                if len(worst) > 4:
                    worst.pop(0)
        previous_upper = upper.copy()
        previous_gray = gray
        frame_index += 1
    capture.release()
    shifts_arr = np.asarray(shifts, dtype=np.float32)
    response_arr = np.asarray(responses, dtype=np.float32)
    upper_arr = np.asarray(adjacent_upper, dtype=np.float32)
    mouth_arr = np.asarray(adjacent_mouth, dtype=np.float32)
    brightness_arr = np.asarray(brightness, dtype=np.float32)
    result = {
        "video_frames_expected": expected_frames,
        "video_frames_decoded": frame_index,
        "width": width,
        "height": height,
        "fps": fps,
        "head_shift_p95_px": float(np.percentile(shifts_arr, 95)) if shifts_arr.size else None,
        "head_shift_max_px": float(np.max(shifts_arr)) if shifts_arr.size else None,
        "phase_response_p05": float(np.percentile(response_arr, 5)) if response_arr.size else None,
        "upper_adjacent_diff_p99": float(np.percentile(upper_arr, 99)) if upper_arr.size else None,
        "upper_adjacent_diff_max": float(np.max(upper_arr)) if upper_arr.size else None,
        "mouth_adjacent_diff_p99": float(np.percentile(mouth_arr, 99)) if mouth_arr.size else None,
        "brightness_min": float(np.min(brightness_arr)) if brightness_arr.size else None,
        "brightness_max": float(np.max(brightness_arr)) if brightness_arr.size else None,
        "brightness_range": float(np.ptp(brightness_arr)) if brightness_arr.size else None,
    }
    return result, sorted(worst, reverse=True)


def median_mad(values: list[float]) -> tuple[float, float]:
    array = np.asarray(values, dtype=np.float64)
    median = float(np.median(array))
    mad = float(np.median(np.abs(array - median)))
    return median, mad


def main() -> None:
    global ROOT, SOURCES
    parser = argparse.ArgumentParser(
        description="Extract and audit avatar-video archives before dataset splitting"
    )
    parser.add_argument(
        "--output-root", type=Path, default=ROOT,
        help="isolated pending-review directory for this character",
    )
    parser.add_argument(
        "--source", action="append", nargs=2, metavar=("SERIES", "ZIP"),
        help="series label and ZIP path; repeat for multiple source archives",
    )
    args = parser.parse_args()
    ROOT = args.output_root.resolve()
    if args.source:
        SOURCES = [(series, Path(zip_path).resolve()) for series, zip_path in args.source]
    for series, zip_path in SOURCES:
        if not zip_path.is_file():
            raise FileNotFoundError(f"Source ZIP for {series} not found: {zip_path}")
    ROOT.mkdir(parents=True, exist_ok=True)
    rows = extract_sources()
    worst_frames = {}

    def audit_one(row: dict) -> tuple[dict, list[tuple[float, int, np.ndarray]]]:
        path = Path(row["source_path"])
        row.update(audit_audio(path))
        video_metrics, worst = audit_video(path)
        row.update(video_metrics)
        return row, worst

    completed = 0
    with ThreadPoolExecutor(max_workers=6) as executor:
        futures = [executor.submit(audit_one, row) for row in rows]
        for future in as_completed(futures):
            row, worst = future.result()
            worst_frames[row["clip_id"]] = worst
            completed += 1
            if completed % 25 == 0:
                print(f"audited {completed}/{len(rows)}", flush=True)

    # Full-frame registration is only a coarse diagnostic. It must not reject
    # a locked-avatar clip because the eyelids or hair animate; actual
    # inclusion is checked later from the tracked lower-face crop.
    metric_rules = {
        "head_shift_max_px": (50.0, 220.0),
        "upper_adjacent_diff_max": (15.0, 30.0),
        "brightness_range": (10.0, 20.0),
    }
    robust = {}
    for metric in metric_rules:
        robust[metric] = median_mad([float(row[metric]) for row in rows if row[metric] is not None])

    flagged = []
    for row in rows:
        reasons = []
        severity = "ok"
        if row["video_frames_decoded"] != row["video_frames_expected"] or row["video_frames_decoded"] != 240:
            reasons.append("frame_count")
            severity = "reject"
        if row["audio_no_activity"]:
            reasons.append("no_audio_activity")
            severity = "reject"
        for metric, (warning_absolute, reject_absolute) in metric_rules.items():
            value = float(row[metric])
            median, mad = robust[metric]
            warning_robust = median + 8.0 * max(mad, 0.05)
            if value >= reject_absolute:
                reasons.append(f"{metric}_severe")
                severity = "reject"
            elif value >= warning_absolute or value >= warning_robust:
                reasons.append(f"{metric}_outlier")
                if severity == "ok":
                    severity = "review"
        if row["phase_response_p05"] is not None and row["phase_response_p05"] < 0.08:
            reasons.append("unstable_upper_face_registration")
            if severity == "ok":
                severity = "review"
        if row["logical_duration"] < 2.0:
            reasons.append("too_little_speech")
            severity = "reject"
        row["frame_review_status"] = severity
        row["frame_review_reasons"] = reasons
        if severity != "ok":
            flagged.append(row)

    preview_dir = ROOT / "flagged_previews"
    preview_dir.mkdir(exist_ok=True)
    for row in flagged:
        frames = worst_frames[row["clip_id"]]
        if not frames:
            continue
        thumbs = []
        for score, frame_index, frame in sorted(frames, key=lambda item: item[1]):
            thumb = cv2.resize(frame, (576, 384), interpolation=cv2.INTER_AREA)
            cv2.putText(thumb, f"frame {frame_index} score {score:.2f}", (12, 28), cv2.FONT_HERSHEY_SIMPLEX, 0.65, (0, 0, 255), 2)
            thumbs.append(thumb)
        sheet = np.hstack(thumbs)
        preview_path = preview_dir / f"{row['clip_id']}.jpg"
        cv2.imwrite(str(preview_path), sheet, [cv2.IMWRITE_JPEG_QUALITY, 92])
        row["flagged_preview"] = str(preview_path)

    manifest = ROOT / "audit_manifest.json"
    manifest.write_text(json.dumps({"robust_metrics": robust, "clips": rows}, ensure_ascii=False, indent=2), encoding="utf-8")
    csv_path = ROOT / "audit_summary.csv"
    fields = [
        "clip_id", "series", "original_zip_path", "source_path", "frame_review_status", "frame_review_reasons",
        "logical_trim_start", "logical_trim_end", "logical_duration", "leading_silence_seconds", "trailing_silence_seconds",
        "internal_silence_runs", "audio_peak_dbfs", "audio_rms_dbfs", "video_frames_decoded", "head_shift_max_px",
        "upper_adjacent_diff_max", "brightness_range", "flagged_preview",
    ]
    with csv_path.open("w", encoding="utf-8-sig", newline="") as file:
        writer = csv.DictWriter(file, fieldnames=fields, extrasaction="ignore")
        writer.writeheader()
        for row in rows:
            writer.writerow(row)
    summary = {
        "clips": len(rows),
        "ok": sum(row["frame_review_status"] == "ok" for row in rows),
        "review": sum(row["frame_review_status"] == "review" for row in rows),
        "reject": sum(row["frame_review_status"] == "reject" for row in rows),
        "clips_with_leading_silence_over_0_25s": sum(row["leading_silence_seconds"] > 0.25 for row in rows),
        "clips_with_trailing_silence_over_0_25s": sum(row["trailing_silence_seconds"] > 0.25 for row in rows),
        "clips_with_internal_silence_over_0_5s": sum(bool(row["internal_silence_runs"]) for row in rows),
        "logical_total_seconds": sum(row["logical_duration"] for row in rows),
        "manifest": str(manifest),
        "csv": str(csv_path),
        "flagged_previews": str(preview_dir),
    }
    (ROOT / "audit_result.json").write_text(json.dumps(summary, ensure_ascii=False, indent=2), encoding="utf-8")
    print(json.dumps(summary, ensure_ascii=False, indent=2))


if __name__ == "__main__":
    main()
