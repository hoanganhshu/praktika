"""Pair every speaking target with a same-clip neutral-mouth source crop.

The APK runtime consumes a complete current idle-video crop (no mouth mask).
This tool prepares the analogous training schema without altering pixels:
``source_crop_path`` is a real closed-mouth crop and ``crop_path`` remains the
audio-aligned speaking target.  Pair selection compares appearance outside a
tight lip rectangle so head pose, jaw, beard and lighting remain matched.
"""

from __future__ import annotations

import argparse
import json
from pathlib import Path

import cv2
import numpy as np
import pandas as pd


MOUTH_RECT = (45, 28, 179, 116)
DESC_SIZE = 56


def descriptor(path: Path) -> np.ndarray:
    image = cv2.imread(str(path), cv2.IMREAD_COLOR)
    if image is None:
        raise FileNotFoundError(path)
    image = cv2.resize(image, (DESC_SIZE, DESC_SIZE), interpolation=cv2.INTER_AREA)
    image = cv2.cvtColor(image, cv2.COLOR_BGR2LAB).astype(np.float32)
    x0, y0, x1, y1 = MOUTH_RECT
    sx, sy = DESC_SIZE / 224.0, DESC_SIZE / 224.0
    image[int(y0*sy):int(np.ceil(y1*sy)), int(x0*sx):int(np.ceil(x1*sx))] = 0
    return image


def make_panel(source: np.ndarray, target: np.ndarray, title: str) -> np.ndarray:
    diff = cv2.absdiff(source, target)
    diff = np.clip(diff.astype(np.float32) * 3.0, 0, 255).astype(np.uint8)
    panel = np.concatenate([source, target, diff], axis=1)
    cv2.rectangle(panel, (0, 0), (panel.shape[1], 28), (0, 0, 0), -1)
    cv2.putText(panel, title, (6, 20), cv2.FONT_HERSHEY_SIMPLEX, 0.48,
                (255, 255, 255), 1, cv2.LINE_AA)
    cv2.putText(panel, "NEUTRAL SOURCE", (8, 218), cv2.FONT_HERSHEY_SIMPLEX,
                0.42, (0, 255, 255), 1, cv2.LINE_AA)
    cv2.putText(panel, "SPEAKING TARGET", (232, 218), cv2.FONT_HERSHEY_SIMPLEX,
                0.42, (0, 255, 255), 1, cv2.LINE_AA)
    cv2.putText(panel, "DIFF x3", (456, 218), cv2.FONT_HERSHEY_SIMPLEX,
                0.42, (0, 255, 255), 1, cv2.LINE_AA)
    return panel


def contact_sheet(items: list[dict], root: Path, output: Path, count: int = 40) -> None:
    panels = []
    for item in items[:count]:
        source = cv2.imread(str(root / item["source_crop_path"]))
        target = cv2.imread(str(root / item["crop_path"]))
        if source is None or target is None:
            continue
        source = cv2.resize(source, (224, 224), interpolation=cv2.INTER_LINEAR)
        target = cv2.resize(target, (224, 224), interpolation=cv2.INTER_LINEAR)
        title = (f'{item["video_id"]} t={item["frame_index"]} '
                 f's={item["source_frame_index_neutral"]} score={item["neutral_pair_score"]:.2f}')
        panels.append(make_panel(source, target, title))
    if not panels:
        return
    width = panels[0].shape[1]
    rows = []
    for index in range(0, len(panels), 2):
        row = panels[index:index+2]
        if len(row) == 1:
            row.append(np.zeros_like(row[0]))
        rows.append(np.concatenate(row, axis=1))
    output.parent.mkdir(parents=True, exist_ok=True)
    cv2.imwrite(str(output), np.concatenate(rows, axis=0))


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--dataset-root", type=Path, required=True)
    parser.add_argument("--audit-csv", type=Path, required=True)
    parser.add_argument("--output-dir", type=Path, required=True)
    parser.add_argument("--max-openness", type=float, default=0.05)
    parser.add_argument("--max-dbfs", type=float, default=-40.0)
    parser.add_argument(
        "--temporal-penalty-per-second", type=float, default=0.75,
        help="LAB-score penalty per second between source and target frame",
    )
    parser.add_argument(
        "--pair-mode", choices=("appearance", "nearest"), default="appearance",
        help=("Use nearest for stable-box/head-static datasets: select the "
              "closest verified closed-mouth frame without decoding every image"),
    )
    args = parser.parse_args()

    root = args.dataset_root
    all_rows = pd.concat([
        pd.read_csv(root / f"{split}.csv", low_memory=False)
        for split in ("train", "validation", "test")
    ], ignore_index=True)
    all_rows["video_id"] = all_rows["video_id"].astype(str)
    accepted = all_rows[
        (all_rows["quality_ok"] == 1)
        & (all_rows["excluded_reason"].isna() | (all_rows["excluded_reason"] == ""))
    ].copy()
    audit = pd.read_csv(args.audit_csv)
    audit["video_id"] = audit["video_id"].astype(str)
    neutral = audit[
        (audit["lip_openness"] < args.max_openness)
        & (audit["dbfs"] < args.max_dbfs)
    ].copy()

    key_to_row = {
        (str(row.video_id), int(row.frame_index)): row
        for row in accepted.itertuples(index=False)
    }
    candidates: dict[str, list[dict]] = {}
    for row in neutral.itertuples(index=False):
        data_row = key_to_row.get((str(row.video_id), int(row.frame_index)))
        if data_row is None:
            continue
        path = root / str(data_row.crop_path)
        candidate = {
            "frame_index": int(row.frame_index),
            "crop_path": str(data_row.crop_path),
            "openness": float(row.lip_openness),
        }
        if args.pair_mode == "appearance":
            candidate["descriptor"] = descriptor(path)
        candidates.setdefault(str(row.video_id), []).append(candidate)

    paired_parts = []
    missing_clips = []
    review_items = []
    for video_id, group in accepted.groupby("video_id", sort=False):
        pool = candidates.get(str(video_id), [])
        if not pool:
            missing_clips.append(str(video_id))
            continue
        cand_frames = np.asarray([item["frame_index"] for item in pool])
        cand_desc = (
            np.stack([item["descriptor"] for item in pool])
            if args.pair_mode == "appearance" else None
        )
        part = group.copy()
        source_paths, source_frames, source_open, scores = [], [], [], []
        for row in part.itertuples(index=False):
            temporal_seconds = np.abs(cand_frames - int(row.frame_index)) / 24.0
            if args.pair_mode == "appearance":
                target_desc = descriptor(root / str(row.crop_path))
                appearance = np.mean(
                    np.abs(cand_desc - target_desc[None]), axis=(1, 2, 3)
                )
                combined = appearance + args.temporal_penalty_per_second * temporal_seconds
            else:
                appearance = temporal_seconds
                combined = temporal_seconds
            best = int(np.argmin(combined))
            selected = pool[best]
            source_paths.append(selected["crop_path"])
            source_frames.append(selected["frame_index"])
            source_open.append(selected["openness"])
            scores.append(float(appearance[best]))
        part["source_crop_path"] = source_paths
        part["source_frame_index_neutral"] = source_frames
        part["source_lip_openness"] = source_open
        part["neutral_pair_score"] = scores
        paired_parts.append(part)
        review_items.extend(part.to_dict("records"))

    paired = pd.concat(paired_parts, ignore_index=True) if paired_parts else pd.DataFrame()
    args.output_dir.mkdir(parents=True, exist_ok=True)
    paired.to_csv(args.output_dir / "all_paired.csv", index=False)
    for split in ("train", "validation", "test"):
        paired[paired["split"] == split].to_csv(args.output_dir / f"{split}.csv", index=False)

    ranked = sorted(review_items, key=lambda item: item["neutral_pair_score"])
    contact_sheet(ranked, root, args.output_dir / "best_pairs.png")
    contact_sheet(list(reversed(ranked)), root, args.output_dir / "worst_pairs.png")
    summary = {
        "input_rows": int(len(accepted)),
        "paired_rows": int(len(paired)),
        "input_clips": int(accepted["video_id"].nunique()),
        "paired_clips": int(paired["video_id"].nunique()) if len(paired) else 0,
        "missing_neutral_clips": missing_clips,
        "neutral_candidates": int(sum(len(value) for value in candidates.values())),
        "score_quantiles": {
            str(q): float(paired["neutral_pair_score"].quantile(q))
            for q in (0.5, 0.9, 0.95, 0.99)
        } if len(paired) else {},
        "criteria": {
            "max_lip_openness": args.max_openness,
            "max_dbfs": args.max_dbfs,
            "mouth_rect_excluded_from_pair_score": MOUTH_RECT,
            "temporal_penalty_per_second": args.temporal_penalty_per_second,
            "pair_mode": args.pair_mode,
        },
    }
    (args.output_dir / "summary.json").write_text(
        json.dumps(summary, indent=2), encoding="utf-8"
    )
    print(json.dumps(summary, indent=2))


if __name__ == "__main__":
    main()
