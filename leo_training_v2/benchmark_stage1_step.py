"""Run one real optimized Stage-1 step without saving a checkpoint."""

from __future__ import annotations

import argparse
import time
from pathlib import Path

import torch
from torch.utils.data import DataLoader
import yaml

from dataset import LinaDataset
from losses import LinaLossManager
from model_generator import LinaGenerator
from model_syncnet import SyncNetModule


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--config", type=Path, default=Path("config_syncfix.yaml"))
    args = parser.parse_args()
    cfg = yaml.safe_load(args.config.read_text(encoding="utf-8"))
    device = torch.device("cuda" if torch.cuda.is_available() else "cpu")
    root = Path(cfg["dataset_root"])
    dataset = LinaDataset(root / "train.csv", root, cfg, mode="train", temporal=True)
    loader = DataLoader(dataset, batch_size=int(cfg["stage1_batch_size"]), shuffle=True, num_workers=0)
    batch = next(iter(loader))
    target = batch["target_image"].to(device)
    masked = batch["masked_image"].to(device)
    audio = batch["audio_context"].to(device)
    b, t = target.shape[:2]
    target_flat = target.reshape(b * t, *target.shape[2:])
    masked_flat = masked.reshape(b * t, *masked.shape[2:])
    audio_flat = audio.reshape(b * t, *audio.shape[2:])
    generator = LinaGenerator(cfg).to(device).train()
    syncnet = SyncNetModule(
        cfg["syncnet_checkpoint"], num_frames=int(cfg.get("syncnet_visual_frames", 5))
    ).to(device)
    losses = LinaLossManager(cfg, stage=1, syncnet=syncnet, device=device)
    optimizer = torch.optim.AdamW(generator.parameters(), lr=float(cfg["stage1_lr_g"]))
    amp = device.type == "cuda" and bool(cfg.get("use_amp", True))
    scaler = torch.amp.GradScaler("cuda", enabled=amp)
    if device.type == "cuda":
        torch.cuda.synchronize()
    started = time.perf_counter()
    optimizer.zero_grad(set_to_none=True)
    with torch.autocast(device_type=device.type, dtype=torch.float16, enabled=amp):
        pred = generator(masked_flat, audio_flat)
        pred_seq = pred.reshape(b, t, *pred.shape[1:])
        result = losses.compute_generator_losses(
            pred_image=pred,
            target_image=target_flat,
            audio_context=audio_flat,
            pred_seq=pred_seq,
            target_seq=target,
            audio_seq=audio,
            wrong_audio_pred=None,
        )
    scaler.scale(result["total_g"]).backward()
    scaler.unscale_(optimizer)
    torch.nn.utils.clip_grad_norm_(generator.parameters(), 5.0)
    scaler.step(optimizer)
    scaler.update()
    if device.type == "cuda":
        torch.cuda.synchronize()
    seconds = time.perf_counter() - started
    steps = (len(dataset) + int(cfg["stage1_batch_size"]) - 1) // int(cfg["stage1_batch_size"])
    print(f"device={device} sequences={len(dataset)} steps_per_epoch={steps}")
    print(f"measured_step_seconds={seconds:.3f}")
    print(f"naive_epoch_minutes={steps * seconds / 60.0:.1f}")
    print({key: float(value.detach()) for key, value in result.items()})


if __name__ == "__main__":
    main()
