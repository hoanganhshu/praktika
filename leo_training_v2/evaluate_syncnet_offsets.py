"""Verify that a trained SyncNet scores zero-offset audio above shifted audio."""

from __future__ import annotations

import argparse
import json
from pathlib import Path

import numpy as np
import torch
import torch.nn.functional as F
import yaml

from model_syncnet import SyncNetModule
from syncnet_dataset import LinaSyncDataset


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--config", type=Path, default=Path("config_audiofix.yaml"))
    parser.add_argument("--checkpoint", type=Path, required=True)
    parser.add_argument("--max-samples", type=int, default=600)
    parser.add_argument("--batch-size", type=int, default=64)
    args = parser.parse_args()
    cfg = yaml.safe_load(args.config.read_text(encoding="utf-8"))
    root = Path(cfg["dataset_root"])
    dataset = LinaSyncDataset(root / "validation.csv", cfg, training=False)
    device = torch.device("cuda" if torch.cuda.is_available() else "cpu")
    model = SyncNetModule(
        args.checkpoint,
        num_frames=int(cfg.get("syncnet_visual_frames", 5)),
    ).to(device)
    model.eval()

    count = min(args.max_samples, len(dataset))
    sample_indices = np.linspace(0, len(dataset) - 1, count, dtype=np.int64)
    lags = list(range(-12, 13))
    scores = {lag: [] for lag in lags}
    zero_wins = []
    with torch.inference_mode():
        for start in range(0, count, args.batch_size):
            chunk = sample_indices[start : start + args.batch_size]
            items = [dataset[int(index)] for index in chunk]
            mouths = torch.stack([item["mouth_sequence"] for item in items]).to(device)
            visual = model.visual_branch(mouths)
            batch_scores = []
            for lag in lags:
                audio = torch.stack([
                    dataset._audio_context(item["video_id"], int(item["frame_index"]) + lag)
                    for item in items
                ]).to(device)
                audio_embedding = model.audio_branch(audio)
                value = F.cosine_similarity(audio_embedding, visual, dim=-1).cpu()
                scores[lag].extend(value.tolist())
                batch_scores.append(value)
            stacked = torch.stack(batch_scores, dim=1)
            zero_wins.extend((stacked.argmax(dim=1) == lags.index(0)).float().tolist())

    mean_scores = {str(lag): float(np.mean(values)) for lag, values in scores.items()}
    best_lag = max(lags, key=lambda lag: mean_scores[str(lag)])
    nonzero_best = max(mean_scores[str(lag)] for lag in lags if lag != 0)
    result = {
        "checkpoint": str(args.checkpoint.resolve()),
        "samples": count,
        "best_mean_lag_frames": best_lag,
        "zero_score": mean_scores["0"],
        "best_nonzero_score": nonzero_best,
        "zero_margin": mean_scores["0"] - nonzero_best,
        "per_sample_zero_argmax_rate": float(np.mean(zero_wins)),
        "mean_scores_by_lag": mean_scores,
        "passed": best_lag == 0 and mean_scores["0"] > nonzero_best,
    }
    output = Path(cfg["output_dir"]) / "syncnet_offset_evaluation.json"
    output.write_text(json.dumps(result, indent=2), encoding="utf-8")
    print(json.dumps(result, indent=2))
    print(output.resolve())
    raise SystemExit(0 if result["passed"] else 1)


if __name__ == "__main__":
    main()
