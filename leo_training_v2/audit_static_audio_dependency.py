"""Audit whether a Lina generator actually follows audio with a fixed portrait.

This is a read-only diagnostic.  It compares correct, silent, reversed-context
and time-shifted audio while keeping the exact same masked source image.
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


def load_model(path: Path, cfg: dict, device: torch.device) -> LinaGenerator:
    model = LinaGenerator(cfg).to(device).eval()
    checkpoint = torch.load(path, map_location=device, weights_only=False)
    state = checkpoint.get(
        "generator_state_dict",
        checkpoint.get("model_state", checkpoint.get("state_dict", checkpoint)),
    )
    model.load_state_dict(state)
    return model


def mean_abs(a: torch.Tensor, b: torch.Tensor) -> torch.Tensor:
    return (a - b).abs().flatten(1).mean(dim=1)


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--config", type=Path, required=True)
    parser.add_argument("--checkpoint", type=Path, action="append", required=True)
    parser.add_argument("--max-samples", type=int, default=320)
    parser.add_argument("--batch-size", type=int, default=16)
    parser.add_argument("--shift-frames", type=int, default=8)
    args = parser.parse_args()

    cfg = yaml.safe_load(args.config.read_text(encoding="utf-8"))
    root = Path(cfg["dataset_root"])
    dataset = LinaDataset(root / "validation.csv", root, config=cfg, mode="validation")
    device = torch.device("cuda" if torch.cuda.is_available() else "cpu")

    maxima = dataset.df.groupby("video_id")["frame_index"].max().to_dict()
    eligible = [
        i
        for i, row in dataset.df.iterrows()
        if args.shift_frames <= int(row["frame_index"])
        <= int(maxima[str(row["video_id"])]) - args.shift_frames - 1
    ]
    count = min(args.max_samples, len(eligible))
    chosen = np.asarray(eligible)[np.linspace(0, len(eligible) - 1, count, dtype=np.int64)]

    reference = dataset._load_static_reference()
    source = reference["masked_image"]
    reference_full = reference["target_image"]
    blend = torch.from_numpy(dataset.mask_2d).float().unsqueeze(0)
    x0, y0 = int(cfg["mouth_crop_x0"]), int(cfg["mouth_crop_y0"])
    x1, y1 = int(cfg["mouth_crop_x1"]), int(cfg["mouth_crop_y1"])

    results = []
    for checkpoint_path in args.checkpoint:
        model = load_model(checkpoint_path, cfg, device)
        values = {key: [] for key in (
            "correct_l1", "silent_l1", "reverse_l1", "shifted_l1",
            "correct_vs_silent", "correct_vs_reverse", "correct_vs_shifted",
        )}
        previous_correct = None
        output_motion = []
        target_motion = []

        with torch.inference_mode():
            for start in range(0, count, args.batch_size):
                row_ids = chosen[start : start + args.batch_size]
                items = [dataset._load_single_frame(int(i)) for i in row_ids]
                masked = source.unsqueeze(0).repeat(len(items), 1, 1, 1).to(device)
                target_real = torch.stack([item["target_image"] for item in items])
                target = target_real * blend + reference_full * (1.0 - blend)
                target = target.to(device)
                audio = torch.stack([item["audio_context"] for item in items]).to(device)
                shifted = torch.from_numpy(np.stack([
                    dataset._load_audio_context(
                        str(item["video_id"]),
                        int(item["frame_index"]) + args.shift_frames,
                        str(dataset.df.iloc[int(row_id)]["audio_path"]),
                    )
                    for item, row_id in zip(items, row_ids)
                ])).float().to(device)

                correct = model(masked, audio).clamp(0, 255)[:, :, y0:y1, x0:x1]
                silent = model(masked, torch.zeros_like(audio)).clamp(0, 255)[:, :, y0:y1, x0:x1]
                reverse = model(masked, torch.flip(audio, dims=[1])).clamp(0, 255)[:, :, y0:y1, x0:x1]
                shifted_out = model(masked, shifted).clamp(0, 255)[:, :, y0:y1, x0:x1]
                target_mouth = target[:, :, y0:y1, x0:x1]

                for key, tensor in (
                    ("correct_l1", mean_abs(correct, target_mouth)),
                    ("silent_l1", mean_abs(silent, target_mouth)),
                    ("reverse_l1", mean_abs(reverse, target_mouth)),
                    ("shifted_l1", mean_abs(shifted_out, target_mouth)),
                    ("correct_vs_silent", mean_abs(correct, silent)),
                    ("correct_vs_reverse", mean_abs(correct, reverse)),
                    ("correct_vs_shifted", mean_abs(correct, shifted_out)),
                ):
                    values[key].extend(tensor.cpu().tolist())

                correct_cpu = correct.cpu()
                target_cpu = target_mouth.cpu()
                if previous_correct is not None:
                    output_motion.append(float((correct_cpu[0] - previous_correct).abs().mean()))
                for index in range(1, len(correct_cpu)):
                    output_motion.append(float((correct_cpu[index] - correct_cpu[index - 1]).abs().mean()))
                    target_motion.append(float((target_cpu[index] - target_cpu[index - 1]).abs().mean()))
                previous_correct = correct_cpu[-1]

        summary = {key: float(np.mean(value)) for key, value in values.items()}
        summary.update({
            "checkpoint": str(checkpoint_path.resolve()),
            "samples": count,
            "output_frame_motion": float(np.mean(output_motion)),
            "target_frame_motion": float(np.mean(target_motion)),
            "correct_beats_silent": summary["correct_l1"] < summary["silent_l1"],
            "correct_beats_shifted": summary["correct_l1"] < summary["shifted_l1"],
        })
        results.append(summary)

    output = Path(cfg["output_dir"]) / "static_audio_dependency_audit.json"
    output.write_text(json.dumps(results, indent=2), encoding="utf-8")
    print(json.dumps(results, indent=2))
    print(output.resolve())


if __name__ == "__main__":
    main()
