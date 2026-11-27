"""Measure the best audio offset for a generated 224x224 talking-face video."""

from __future__ import annotations

import argparse
import json
from pathlib import Path

import cv2
import numpy as np
import torch
import torch.nn.functional as F
import yaml

from model_discriminator import extract_mouth_crop
from model_syncnet import SyncNetModule
from render_checkpoint_comparison import audio_context, audio_features


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--config", type=Path, required=True)
    parser.add_argument("--checkpoint", type=Path, required=True)
    parser.add_argument("--video", type=Path, required=True)
    parser.add_argument("--audio", type=Path, required=True)
    args = parser.parse_args()
    cfg = yaml.safe_load(args.config.read_text(encoding="utf-8"))
    features, _ = audio_features(args.audio, cfg)
    capture = cv2.VideoCapture(str(args.video))
    frames = []
    while True:
        ok, bgr = capture.read()
        if not ok:
            break
        rgb = cv2.cvtColor(bgr, cv2.COLOR_BGR2RGB)
        frames.append(torch.from_numpy(rgb.transpose(2, 0, 1).copy()).float())
    capture.release()
    if len(frames) < 5:
        raise ValueError("Video must contain at least five frames")

    model = SyncNetModule(args.checkpoint, num_frames=5).cpu().eval()
    lags = list(range(-12, 13))
    totals = {lag: [] for lag in lags}
    with torch.inference_mode():
        for center in range(2, len(frames) - 2, 4):
            sequence = torch.stack(frames[center - 2 : center + 3]).unsqueeze(0)
            b, t = sequence.shape[:2]
            mouths = extract_mouth_crop(sequence.reshape(b * t, 3, 224, 224), cfg, 64)
            visual = model.visual_branch(mouths.reshape(1, 5, 3, 64, 64))
            for lag in lags:
                context = audio_context(features, max(0, center + lag), cfg)
                audio = torch.from_numpy(context).float().unsqueeze(0)
                score = F.cosine_similarity(model.audio_branch(audio), visual, dim=-1)
                totals[lag].append(float(score))
    means = {str(lag): float(np.mean(values)) for lag, values in totals.items()}
    best = max(lags, key=lambda lag: means[str(lag)])
    result = {
        "video": str(args.video.resolve()),
        "evaluated_sequences": len(totals[0]),
        "best_lag_frames": best,
        "best_lag_ms": best / float(cfg.get("fps", 24.0)) * 1000.0,
        "zero_score": means["0"],
        "mean_scores_by_lag": means,
    }
    output = args.video.with_name(args.video.stem + "_sync_eval.json")
    output.write_text(json.dumps(result, indent=2), encoding="utf-8")
    print(json.dumps(result, indent=2))


if __name__ == "__main__":
    main()
