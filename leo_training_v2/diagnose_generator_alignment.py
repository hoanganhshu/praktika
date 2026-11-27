"""Measure which audio-context offset best reconstructs held-out mouth frames.

This diagnostic is intentionally independent of the generated-video SyncNet score:
it feeds validation images to the generator, shifts only their audio context, and
compares the predicted mouth directly with the ground-truth mouth from that frame.
"""

from __future__ import annotations

import argparse
import json
from pathlib import Path

import numpy as np
import torch
import yaml

from dataset import LinaDataset
from model_generator import LinaGenerator


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--config", type=Path, required=True)
    parser.add_argument("--checkpoint", type=Path, required=True)
    parser.add_argument("--max-samples", type=int, default=160)
    parser.add_argument("--batch-size", type=int, default=16)
    args = parser.parse_args()

    cfg = yaml.safe_load(args.config.read_text(encoding="utf-8"))
    root = Path(cfg["dataset_root"])
    dataset = LinaDataset(root / "validation.csv", root, config=cfg, mode="validation")
    device = torch.device("cuda" if torch.cuda.is_available() else "cpu")

    model = LinaGenerator(cfg).to(device).eval()
    checkpoint = torch.load(args.checkpoint, map_location=device, weights_only=False)
    state = checkpoint.get(
        "generator_state_dict",
        checkpoint.get("model_state", checkpoint.get("state_dict", checkpoint)),
    )
    model.load_state_dict(state)

    # Stay away from video/audio boundaries so clipping cannot favor any lag.
    by_video_max = dataset.df.groupby("video_id")["frame_index"].max().to_dict()
    eligible = [
        i for i, row in dataset.df.iterrows()
        if 14 <= int(row["frame_index"]) <= int(by_video_max[str(row["video_id"])]) - 29
    ]
    count = min(args.max_samples, len(eligible))
    chosen = np.asarray(eligible)[np.linspace(0, len(eligible) - 1, count, dtype=np.int64)]
    lags = list(range(-12, 13))
    totals = {lag: [] for lag in lags}
    sensitivity = [[] for _ in range(int(cfg.get("num_audio_frames", 16)))]
    x0, y0 = int(cfg["mask_x0"]), int(cfg["mask_y0"])
    x1, y1 = int(cfg["mask_x1"]), int(cfg["mask_y1"])

    with torch.inference_mode():
        for start in range(0, count, args.batch_size):
            batch_indices = chosen[start : start + args.batch_size]
            items = [dataset._load_single_frame(int(i)) for i in batch_indices]
            masked = torch.stack([item["masked_image"] for item in items]).to(device)
            target = torch.stack([item["target_image"] for item in items]).to(device)
            target_mouth = target[:, :, y0:y1, x0:x1]

            base_contexts = torch.stack([item["audio_context"] for item in items]).to(device)
            base_pred = model(masked, base_contexts)
            base_mouth = base_pred[:, :, y0:y1, x0:x1]

            # Which of the 16 input positions actually controls the generated mouth?
            replacement = base_contexts.mean(dim=1, keepdim=True)
            for pos in range(base_contexts.shape[1]):
                ablated = base_contexts.clone()
                ablated[:, pos : pos + 1] = replacement
                changed = model(masked, ablated)[:, :, y0:y1, x0:x1]
                delta = (changed - base_mouth).abs().flatten(1).mean(dim=1)
                sensitivity[pos].extend(delta.cpu().tolist())

            for lag in lags:
                contexts = torch.from_numpy(np.stack([
                    dataset._load_audio_context(
                        str(item["video_id"]),
                        int(item["frame_index"]) + lag,
                        str(dataset.df.iloc[int(row_index)]["audio_path"]),
                    )
                    for item, row_index in zip(items, batch_indices)
                ])).float().to(device)
                pred = model(masked, contexts)[:, :, y0:y1, x0:x1]
                error = (pred - target_mouth).abs().flatten(1).mean(dim=1)
                totals[lag].extend(error.cpu().tolist())

    mean_l1 = {str(lag): float(np.mean(values)) for lag, values in totals.items()}
    best_lag = min(lags, key=lambda lag: mean_l1[str(lag)])
    mean_sensitivity = [float(np.mean(values)) for values in sensitivity]
    result = {
        "checkpoint": str(args.checkpoint.resolve()),
        "samples": count,
        "best_validation_lag_frames": best_lag,
        "best_validation_lag_ms": best_lag / float(cfg["fps"]) * 1000.0,
        "zero_lag_mouth_l1": mean_l1["0"],
        "mouth_l1_by_lag": mean_l1,
        "audio_position_sensitivity": mean_sensitivity,
        "most_influential_audio_position": int(np.argmax(mean_sensitivity)),
    }
    output = Path(cfg["output_dir"]) / "generator_alignment_diagnostic.json"
    output.write_text(json.dumps(result, indent=2), encoding="utf-8")
    print(json.dumps(result, indent=2))
    print(output.resolve())


if __name__ == "__main__":
    main()
