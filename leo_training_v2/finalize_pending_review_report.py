from __future__ import annotations

import csv
import json
from pathlib import Path

import numpy as np


ROOT = Path(r"C:\Users\ACER\AndroidStudioProjects\Praktika\lina_training\dataset_new_pending_review")
manifest_path = ROOT / "audit_manifest.json"
payload = json.loads(manifest_path.read_text(encoding="utf-8"))
rows = payload["clips"]
metrics = ["head_shift_max_px", "upper_adjacent_diff_max", "brightness_range"]
limits = {}
for metric in metrics:
    array = np.asarray([row[metric] for row in rows], dtype=np.float64)
    median = float(np.median(array))
    mad = float(np.median(np.abs(array - median)))
    multiplier = 6.0 if metric == "brightness_range" else 4.0
    limits[metric] = median + multiplier * max(mad, 0.05)

for row in rows:
    reasons = [metric for metric in metrics if row[metric] > limits[metric]]
    hard_reasons = []
    if row["video_frames_decoded"] != 240 or row["video_frames_expected"] != 240:
        hard_reasons.append("invalid_frame_count")
    if row["audio_no_activity"]:
        hard_reasons.append("no_audio_activity")
    if row["logical_duration"] < 2.0:
        hard_reasons.append("too_little_active_audio")
    if hard_reasons:
        row["frame_review_status"] = "reject"
        row["frame_review_reasons"] = hard_reasons + reasons
    elif reasons:
        row["frame_review_status"] = "review"
        row["frame_review_reasons"] = reasons
    else:
        row["frame_review_status"] = "ok"
        row["frame_review_reasons"] = []

payload["review_limits"] = limits
manifest_path.write_text(json.dumps(payload, ensure_ascii=False, indent=2), encoding="utf-8")

review_rows = [row for row in rows if row["frame_review_status"] == "review"]
reject_rows = [row for row in rows if row["frame_review_status"] == "reject"]
summary = {
    "clips": len(rows),
    "ok": sum(row["frame_review_status"] == "ok" for row in rows),
    "review": len(review_rows),
    "reject": len(reject_rows),
    "leading_trim_count": sum(row["leading_silence_seconds"] > 0.25 for row in rows),
    "trailing_trim_count": sum(row["trailing_silence_seconds"] > 0.25 for row in rows),
    "raw_total_seconds": sum(row["audio_seconds"] for row in rows),
    "logical_total_seconds": sum(row["logical_duration"] for row in rows),
    "review_clip_ids": [row["clip_id"] for row in review_rows],
    "reject_clip_ids": [row["clip_id"] for row in reject_rows],
}
(ROOT / "audit_result.json").write_text(json.dumps(summary, ensure_ascii=False, indent=2), encoding="utf-8")

csv_fields = [
    "clip_id", "series", "original_zip_path", "source_path", "frame_review_status", "frame_review_reasons",
    "logical_trim_start", "logical_trim_end", "logical_duration", "leading_silence_seconds", "trailing_silence_seconds",
    "head_shift_max_px", "upper_adjacent_diff_max", "brightness_range", "flagged_preview",
]
with (ROOT / "audit_summary.csv").open("w", encoding="utf-8-sig", newline="") as file:
    writer = csv.DictWriter(file, fieldnames=csv_fields, extrasaction="ignore")
    writer.writeheader()
    writer.writerows(rows)

lines = [
    "# REVIEW BEFORE TRAIN/VALID/TEST SPLIT",
    "",
    f"- Total clips: {len(rows)}",
    f"- Automatically OK: {summary['ok']}",
    f"- Needs human approval: {summary['review']}",
    f"- Hard reject: {summary['reject']}",
    f"- Raw duration: {summary['raw_total_seconds'] / 60:.2f} minutes",
    f"- Duration after logical leading/trailing silence trim: {summary['logical_total_seconds'] / 60:.2f} minutes",
    "",
    "Logical trimming is stored as trim_start/trim_end and does not re-encode the MP4 files.",
    "Internal pauses are retained because they are part of natural speech timing.",
    "",
    "## Clips requiring review",
    "",
]
for row in review_rows:
    lines.append(f"- `{row['clip_id']}` — {', '.join(row['frame_review_reasons'])} — `{row['original_zip_path']}`")
(ROOT / "REVIEW_BEFORE_SPLIT.md").write_text("\n".join(lines) + "\n", encoding="utf-8")
print(json.dumps(summary, ensure_ascii=False, indent=2))
