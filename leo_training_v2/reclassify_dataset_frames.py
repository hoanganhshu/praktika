"""Rebuild split CSVs after changing only frame-quality policy."""

from __future__ import annotations

import argparse
import json
from pathlib import Path

import pandas as pd


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--dataset-root", type=Path, required=True)
    parser.add_argument("--min-blur-score", type=float, default=0.0)
    parser.add_argument("--min-brightness", type=float, default=20.0)
    parser.add_argument("--max-brightness", type=float, default=235.0)
    args = parser.parse_args()

    path = args.dataset_root / "all_frames.csv"
    frame = pd.read_csv(path, low_memory=False)
    accepted = (
        (frame["blur_score"].astype(float) >= args.min_blur_score)
        & (frame["brightness"].astype(float) >= args.min_brightness)
        & (frame["brightness"].astype(float) <= args.max_brightness)
    )
    frame["quality_ok"] = accepted.astype(int)
    frame["excluded_reason"] = accepted.map({True: "", False: "frame_quality"})
    frame.to_csv(path, index=False)
    for split in ("train", "validation", "test"):
        frame[(frame["split"] == split) & accepted].to_csv(
            args.dataset_root / f"{split}.csv", index=False
        )
    frame[~accepted].to_csv(args.dataset_root / "excluded.csv", index=False)

    summary_path = args.dataset_root / "dataset_summary.json"
    summary = json.loads(summary_path.read_text(encoding="utf-8"))
    summary["frames_by_split"] = {
        split: int(((frame["split"] == split) & accepted).sum())
        for split in ("train", "validation", "test")
    }
    summary["quality_rejected_frames"] = int((~accepted).sum())
    summary["minimum_blur_score"] = float(args.min_blur_score)
    summary_path.write_text(json.dumps(summary, ensure_ascii=False, indent=2), encoding="utf-8")
    print(json.dumps({
        "total_frames": int(len(frame)),
        "accepted_frames": int(accepted.sum()),
        "rejected_frames": int((~accepted).sum()),
        "frames_by_split": summary["frames_by_split"],
    }, indent=2))


if __name__ == "__main__":
    main()
