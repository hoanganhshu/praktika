"""Train Lina's audio-visual SyncNet before generator training."""

from __future__ import annotations

import argparse
import json
from pathlib import Path

import torch
import torch.nn.functional as F
from torch.utils.data import DataLoader
import yaml

from model_syncnet import SyncNetModule
from syncnet_dataset import LinaSyncDataset

ROOT = Path(__file__).resolve().parent


def pair_scores(model: SyncNetModule, mouths: torch.Tensor, audio: torch.Tensor) -> torch.Tensor:
    a, v = model(mouths, audio)
    return F.cosine_similarity(a, v, dim=-1)


@torch.no_grad()
def validate(model: SyncNetModule, loader: DataLoader, device: torch.device) -> dict:
    model.eval()
    pos_scores, neg_scores = [], []
    offset_correct: dict[int, list[torch.Tensor]] = {}
    for batch in loader:
        mouths = batch["mouth_sequence"].to(device, non_blocking=True)
        positive = batch["audio_positive"].to(device, non_blocking=True)
        negative = batch["audio_negative"].to(device, non_blocking=True)
        pos = pair_scores(model, mouths, positive).cpu()
        neg = pair_scores(model, mouths, negative).cpu()
        pos_scores.append(pos)
        neg_scores.append(neg)
        for offset, correct in zip(batch["negative_offset"].tolist(), (pos > neg)):
            offset_correct.setdefault(int(offset), []).append(correct.float())
    pos = torch.cat(pos_scores)
    neg = torch.cat(neg_scores)
    pair_accuracy = ((pos > neg).float().mean()).item()
    classification_accuracy = torch.cat([(pos > 0).float(), (neg < 0).float()]).mean().item()
    metrics = {
        "val_pair_accuracy": pair_accuracy,
        "val_classification_accuracy": classification_accuracy,
        "val_positive_cosine": pos.mean().item(),
        "val_negative_cosine": neg.mean().item(),
        "val_cosine_margin": (pos - neg).mean().item(),
    }
    for offset, values in sorted(offset_correct.items()):
        metrics[f"val_pair_accuracy_offset_{offset:+d}"] = torch.stack(values).mean().item()
    offset_accuracies = [
        value for key, value in metrics.items() if key.startswith("val_pair_accuracy_offset_")
    ]
    metrics["val_worst_offset_accuracy"] = min(offset_accuracies) if offset_accuracies else pair_accuracy
    return metrics


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--config", type=Path, default=ROOT / "config.yaml")
    parser.add_argument("--epochs", type=int, default=None)
    parser.add_argument("--debug-steps", type=int, default=None)
    args = parser.parse_args()
    cfg = yaml.safe_load(args.config.read_text(encoding="utf-8"))
    torch.manual_seed(int(cfg.get("seed", 1337)))
    device = torch.device("cuda" if torch.cuda.is_available() else "cpu")
    root = Path(cfg["dataset_root"])
    checkpoint_dir = Path(cfg["checkpoint_dir"]) / "syncnet"
    checkpoint_dir.mkdir(parents=True, exist_ok=True)

    train_ds = LinaSyncDataset(root / "train.csv", cfg, training=True)
    val_ds = LinaSyncDataset(root / "validation.csv", cfg, training=False)
    batch_size = int(cfg.get("syncnet_batch_size", 16))
    workers = int(cfg.get("syncnet_num_workers", 2))
    train_loader = DataLoader(train_ds, batch_size=batch_size, shuffle=True, num_workers=workers,
                              pin_memory=device.type == "cuda", drop_last=True)
    val_loader = DataLoader(val_ds, batch_size=batch_size, shuffle=False, num_workers=workers,
                            pin_memory=device.type == "cuda")
    model = SyncNetModule(
        num_frames=int(cfg.get("syncnet_visual_frames", 5)), freeze_on_init=False
    ).to(device)
    optimizer = torch.optim.AdamW(model.parameters(), lr=float(cfg.get("syncnet_lr", 2e-4)), weight_decay=1e-4)
    epochs = args.epochs or int(cfg.get("syncnet_epochs", 15))
    best_accuracy = 0.0
    history = []
    print(f"[SyncNet] device={device} train={len(train_ds)} val={len(val_ds)} excluded_audit={train_ds.excluded_video_count}")

    for epoch in range(1, epochs + 1):
        model.train()
        total_loss = total_pair_acc = 0.0
        steps = 0
        for batch in train_loader:
            mouths = batch["mouth_sequence"].to(device, non_blocking=True)
            positive = batch["audio_positive"].to(device, non_blocking=True)
            negative = batch["audio_negative"].to(device, non_blocking=True)
            optimizer.zero_grad(set_to_none=True)
            pos = pair_scores(model, mouths, positive)
            neg_temporal = pair_scores(model, mouths, negative)
            neg_other = pair_scores(model, mouths, torch.roll(positive, shifts=1, dims=0))
            logits = torch.cat([pos, neg_temporal, neg_other]) * 10.0
            labels = torch.cat([torch.ones_like(pos), torch.zeros_like(neg_temporal), torch.zeros_like(neg_other)])
            loss = F.binary_cross_entropy_with_logits(logits, labels)
            loss.backward()
            torch.nn.utils.clip_grad_norm_(model.parameters(), 5.0)
            optimizer.step()
            total_loss += loss.item()
            total_pair_acc += (pos.detach() > neg_temporal.detach()).float().mean().item()
            steps += 1
            if args.debug_steps and steps >= args.debug_steps:
                break

        metrics = validate(model, val_loader, device)
        metrics.update({
            "epoch": epoch,
            "train_loss": total_loss / max(1, steps),
            "train_pair_accuracy": total_pair_acc / max(1, steps),
        })
        history.append(metrics)
        print(json.dumps(metrics))
        state = {
            "epoch": epoch,
            "state_dict": model.state_dict(),
            "optimizer_state_dict": optimizer.state_dict(),
            "metrics": metrics,
            "config": cfg,
        }
        torch.save(state, checkpoint_dir / f"syncnet_epoch_{epoch:03d}.pt")
        # Prefer a model that works at every tested early/late offset instead
        # of one whose average hides a weak direction or distance.
        selection_accuracy = metrics["val_worst_offset_accuracy"] + 0.1 * metrics["val_pair_accuracy"]
        if selection_accuracy > best_accuracy:
            best_accuracy = selection_accuracy
            torch.save(state, checkpoint_dir / "syncnet_best.pt")
        (checkpoint_dir / "history.json").write_text(json.dumps(history, indent=2), encoding="utf-8")


if __name__ == "__main__":
    main()
