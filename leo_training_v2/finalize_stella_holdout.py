"""Correctly reserve Stella clips 299/300 after dataset construction."""
from __future__ import annotations

import csv
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parent / "dataset_stella_v2_clean"
HOLDOUTS = {"stella_0299", "stella_0300"}


def rewrite_csv(path: Path) -> int:
    with path.open(encoding="utf-8", newline="") as handle:
        reader = csv.DictReader(handle)
        fields = reader.fieldnames or []
        rows = [row for row in reader if row["video_id"] not in HOLDOUTS]
    with path.open("w", encoding="utf-8", newline="") as handle:
        writer = csv.DictWriter(handle, fieldnames=fields)
        writer.writeheader()
        writer.writerows(rows)
    return len(rows)


def main() -> None:
    counts = {name: rewrite_csv(ROOT / name) for name in (
        "all_frames.csv", "train.csv", "validation.csv", "test.csv", "excluded.csv"
    )}
    clips = json.loads((ROOT / "clips.json").read_text(encoding="utf-8"))
    clips = [clip for clip in clips if clip["clip_id"] not in HOLDOUTS]
    (ROOT / "clips.json").write_text(json.dumps(clips, ensure_ascii=False, indent=2), encoding="utf-8")
    summary = json.loads((ROOT / "dataset_summary.json").read_text(encoding="utf-8"))
    summary["holdout_groups"] = sorted(HOLDOUTS)
    summary["holdout_clips"] = len(HOLDOUTS)
    summary["clips_by_split"] = {
        split: len({clip["clip_id"] for clip in clips if clip["split"] == split})
        for split in ("train", "validation", "test")
    }
    summary["frames_by_split"] = {
        split: sum(1 for row in csv.DictReader((ROOT / f"{split}.csv").open(encoding="utf-8")))
        for split in ("train", "validation", "test")
    }
    summary["total_output_frames"] = counts["all_frames.csv"]
    (ROOT / "dataset_summary.json").write_text(json.dumps(summary, ensure_ascii=False, indent=2), encoding="utf-8")
    print(json.dumps({"holdouts": sorted(HOLDOUTS), "rows": counts}, indent=2))


if __name__ == "__main__":
    main()
