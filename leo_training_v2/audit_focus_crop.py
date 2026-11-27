"""Audit every accepted frame after applying the configured mouth-focused crop."""

from __future__ import annotations

import argparse
import json
from pathlib import Path

import cv2
import numpy as np
import pandas as pd
import yaml

from mask_utils import apply_focus_crop, transform_box_to_focus


ROOT = Path(__file__).resolve().parent


def make_sheet(records: list[tuple[str, np.ndarray]], path: Path, cols: int = 8) -> None:
    thumb_w, thumb_h, label_h = 224, 224, 26
    rows = int(np.ceil(len(records) / cols))
    sheet = np.full((rows * (thumb_h + label_h), cols * thumb_w, 3), 28, np.uint8)
    for index, (label, image) in enumerate(records):
        row, col = divmod(index, cols)
        y, x = row * (thumb_h + label_h), col * thumb_w
        sheet[y:y + thumb_h, x:x + thumb_w] = image
        cv2.putText(sheet, label[:31], (x + 4, y + thumb_h + 18),
                    cv2.FONT_HERSHEY_SIMPLEX, 0.45, (255, 255, 255), 1, cv2.LINE_AA)
    path.parent.mkdir(parents=True, exist_ok=True)
    cv2.imwrite(str(path), sheet)


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--config", type=Path, default=ROOT / "config.yaml")
    args = parser.parse_args()
    cfg = yaml.safe_load(args.config.read_text(encoding="utf-8"))
    dataset_root = Path(cfg["dataset_root"])
    output = Path(cfg["output_dir"]) / "focus_crop_audit"
    output.mkdir(parents=True, exist_ok=True)

    audit = pd.read_csv(dataset_root / "mouth_audit" / "frame_audit_source_active.csv")
    audit["video_id"] = audit["video_id"].astype(str)
    accepted = audit[(audit["quality_ok"] == 1) &
                     (audit["excluded_reason"].isna() | (audit["excluded_reason"] == ""))].copy()

    tx0, ty0, tx1, ty1 = transform_box_to_focus(
        accepted["mouth_min_x"], accepted["mouth_min_y"],
        accepted["mouth_max_x"], accepted["mouth_max_y"], cfg, 224,
    )
    accepted["focus_mouth_min_x"] = tx0
    accepted["focus_mouth_min_y"] = ty0
    accepted["focus_mouth_max_x"] = tx1
    accepted["focus_mouth_max_y"] = ty1
    accepted["focus_edge_margin"] = np.minimum.reduce([
        tx0.to_numpy(), ty0.to_numpy(), 224.0 - tx1.to_numpy(), 224.0 - ty1.to_numpy()
    ])
    mx0, my0 = float(cfg["mask_x0"]), float(cfg["mask_y0"])
    mx1, my1 = float(cfg["mask_x1"]), float(cfg["mask_y1"])
    accepted["inside_focus"] = (tx0 >= 0) & (ty0 >= 0) & (tx1 <= 224) & (ty1 <= 224)
    accepted["inside_mask"] = (tx0 >= mx0) & (ty0 >= my0) & (tx1 <= mx1) & (ty1 <= my1)

    decode_errors: list[str] = []
    focused_blur: list[float] = []
    focused_brightness: list[float] = []
    representatives: list[tuple[str, np.ndarray]] = []
    rep_indices = set(accepted.groupby("video_id", sort=True).head(1).index)
    edge_indices = set(accepted.nsmallest(40, "focus_edge_margin").index)
    eligible_edge_indices = set(
        accepted[accepted["inside_mask"]].nsmallest(40, "focus_edge_margin").index
    )
    edge_records: list[tuple[str, np.ndarray]] = []
    eligible_edge_records: list[tuple[str, np.ndarray]] = []

    for index, row in accepted.iterrows():
        path = dataset_root / str(row["crop_path"])
        image = cv2.imread(str(path), cv2.IMREAD_COLOR)
        if image is None:
            decode_errors.append(str(path))
            focused_blur.append(float("nan"))
            focused_brightness.append(float("nan"))
            continue
        if image.shape[:2] != (224, 224):
            image = cv2.resize(image, (224, 224), interpolation=cv2.INTER_LINEAR)
        focused = apply_focus_crop(image, cfg, 224)
        gray = cv2.cvtColor(focused, cv2.COLOR_BGR2GRAY)
        focused_blur.append(float(cv2.Laplacian(gray, cv2.CV_64F).var()))
        focused_brightness.append(float(gray.mean()))
        label = f"{row['video_id']} f{int(row['frame_index'])}"
        if index in rep_indices:
            representatives.append((label, focused))
        if index in edge_indices:
            edge_records.append((label, focused))
        if index in eligible_edge_indices:
            eligible_edge_records.append((label, focused))

    accepted["focus_blur_score"] = focused_blur
    accepted["focus_brightness"] = focused_brightness
    accepted.to_csv(output / "frame_focus_audit.csv", index=False)
    make_sheet(representatives, output / "all_videos_representative.png", cols=8)
    make_sheet(edge_records, output / "worst_mouth_edge_margin.png", cols=8)
    make_sheet(eligible_edge_records, output / "worst_training_eligible_margin.png", cols=8)

    summary = {
        "frames_checked": int(len(accepted)),
        "videos_checked": int(accepted["video_id"].nunique()),
        "decode_errors": len(decode_errors),
        "mouth_outside_focus": int((~accepted["inside_focus"]).sum()),
        "mouth_outside_training_mask": int((~accepted["inside_mask"]).sum()),
        "frames_training_eligible": int(accepted["inside_mask"].sum()),
        "videos_with_mouth_outside_mask": sorted(
            accepted.loc[~accepted["inside_mask"], "video_id"].unique().tolist()
        ),
        "minimum_mouth_edge_margin_px": float(accepted["focus_edge_margin"].min()),
        "focus_blur": {
            "min": float(accepted["focus_blur_score"].min()),
            "p01": float(accepted["focus_blur_score"].quantile(0.01)),
            "median": float(accepted["focus_blur_score"].median()),
        },
        "focus_brightness": {
            "min": float(accepted["focus_brightness"].min()),
            "max": float(accepted["focus_brightness"].max()),
        },
        "crop": {
            "x0": int(cfg["focus_crop_x0"]), "y0": int(cfg["focus_crop_y0"]),
            "size": int(cfg["focus_crop_size"]), "output_size": 224,
        },
        "mask": {"x0": mx0, "y0": my0, "x1": mx1, "y1": my1},
    }
    (output / "summary.json").write_text(json.dumps(summary, indent=2), encoding="utf-8")
    print(json.dumps(summary, indent=2))


if __name__ == "__main__":
    main()
