"""
train_stage2.py — Stage 2 training: Generator + MouthPatchGAN adversarial training.

Evidence level:
  ✅ CONFIRMED: audio encoder input/output shapes, image size 224, audio window 16x512
  🔧 RECONSTRUCTED: generator architecture approximation
  🧪 EXPERIMENTAL: GAN setup, loss weights, LR schedule — NOT from Tama original

Key fixes vs previous guide:
  - Generator step: D is FROZEN via requires_grad_(False); generated output is NOT detached
  - Discriminator step: generated output IS detached; D is unfrozen
  - PatchGAN is unconditional on mouth crop only (no target conditioning)
"""
from __future__ import annotations

import argparse
import sys
import time
from pathlib import Path

import torch
import torch.nn as nn
import torch.optim as optim
import yaml
from torch.utils.data import DataLoader
from tqdm import tqdm

ROOT = Path(__file__).resolve().parent
sys.path.insert(0, str(ROOT))

from dataset import LinaDataset
from losses import TotalLoss
from model_discriminator import MouthPatchGAN, extract_mouth_crop
from model_generator import LinaGenerator
from validate import run_validation


def load_config(path: Path) -> dict:
    with open(path, "r", encoding="utf-8") as f:
        return yaml.safe_load(f)


def build_dirs(cfg: dict) -> tuple[Path, Path]:
    ckpt_dir = Path(cfg["checkpoint_dir"]) / "stage2"
    out_dir = Path(cfg["output_dir"]) / "stage2"
    ckpt_dir.mkdir(parents=True, exist_ok=True)
    out_dir.mkdir(parents=True, exist_ok=True)
    return ckpt_dir, out_dir


def load_stage1_checkpoint(G: LinaGenerator, cfg: dict, device: torch.device) -> int:
    """Load the configured Stage 1 generator checkpoint.

    ``stage2_init_checkpoint`` is intentionally explicit so an automatically
    selected ``stage1_best.pt`` cannot silently replace a visually reviewed
    checkpoint. The old best/latest lookup remains only as a compatibility
    fallback for configs that do not define the setting.
    """
    s1_dir = Path(cfg["checkpoint_dir"]) / "stage1"
    configured = cfg.get("stage2_init_checkpoint")
    if configured:
        selected = Path(configured)
        if not selected.is_absolute():
            selected = s1_dir / selected
        if not selected.is_file():
            raise FileNotFoundError(
                f"Configured Stage 2 initialization checkpoint is missing: {selected}"
            )
    else:
        best = s1_dir / "stage1_best.pt"
        candidates = [best] if best.exists() else sorted(s1_dir.glob("stage1_epoch_*.pt"))
        if not candidates:
            raise FileNotFoundError(
                f"No Stage 1 checkpoint found in {s1_dir}. "
                "Run train_stage1.py first."
            )
        selected = candidates[-1]

    state = torch.load(selected, map_location=device)
    if "generator_state_dict" not in state:
        raise KeyError(
            f"Stage 1 checkpoint has no generator_state_dict: {selected}"
        )
    G.load_state_dict(state["generator_state_dict"], strict=False)
    print(f"[Stage2] Loaded G from Stage 1: {selected}")
    return 0  # start from epoch 0 in stage 2


def resume_stage2(
    G: LinaGenerator,
    D: MouthPatchGAN,
    opt_G: optim.Optimizer,
    opt_D: optim.Optimizer,
    ckpt_dir: Path,
    device: torch.device,
) -> int:
    """Resume from the newest complete G/D Stage 2 checkpoint pair."""
    g_epochs = {
        int(path.stem.removeprefix("G_epoch")): path
        for path in ckpt_dir.glob("G_epoch*.pt")
        if path.stem.removeprefix("G_epoch").isdigit()
    }
    d_epochs = {
        int(path.stem.removeprefix("D_epoch")): path
        for path in ckpt_dir.glob("D_epoch*.pt")
        if path.stem.removeprefix("D_epoch").isdigit()
    }
    complete = sorted(set(g_epochs) & set(d_epochs))
    if not complete:
        raise FileNotFoundError(f"No complete Stage 2 G/D checkpoint pair found in {ckpt_dir}")

    epoch = complete[-1]
    g_state = torch.load(g_epochs[epoch], map_location=device)
    d_state = torch.load(d_epochs[epoch], map_location=device)
    G.load_state_dict(g_state["model_state"])
    D.load_state_dict(d_state["model_state"])

    # Epochs created before resume support do not contain optimizer states.
    # They remain valid; only AdamW momentum restarts once in that case.
    if "optimizer_state" in g_state:
        opt_G.load_state_dict(g_state["optimizer_state"])
    if "optimizer_state" in d_state:
        opt_D.load_state_dict(d_state["optimizer_state"])
    print(f"[Stage2] Resumed complete G/D pair from epoch {epoch:03d}")
    return epoch


def train_one_epoch(
    G: LinaGenerator,
    D_mouth: MouthPatchGAN,
    D_full: MouthPatchGAN,
    loader: DataLoader,
    opt_G: optim.Optimizer,
    opt_D_mouth: optim.Optimizer,
    opt_D_full: optim.Optimizer,
    loss_fn: TotalLoss,
    device: torch.device,
    cfg: dict,
    epoch: int,
) -> dict:
    G.train()
    D_mouth.train()
    D_full.train()
    if bool(cfg.get("stage2_freeze_visual_backbone", False)):
        G.encoder.eval()
        G.decoder.eval()

    log = {
        "loss_G": 0.0, "loss_D_mouth": 0.0, "loss_D_full": 0.0,
        "loss_recon": 0.0, "loss_gan_mouth": 0.0, "loss_gan_full": 0.0,
    }
    n_batches = 0

    for batch in tqdm(loader, desc=f"Stage2 Epoch {epoch}", leave=False):
        target = batch["target_image"].to(device)       # [B,3,224,224] float32 0..255
        masked = batch["masked_image"].to(device)       # [B,3,224,224] float32 0..255
        audio  = batch["audio_context"].to(device)      # [B,16,512]
        B, T = target.shape[:2]
        target_seq = target
        audio_seq = audio
        target = target.reshape(B * T, *target.shape[2:])
        masked = masked.reshape(B * T, *masked.shape[2:])
        audio = audio.reshape(B * T, *audio.shape[2:])

        # ── Discriminator step ──────────────────────────────────────────────
        # Unfreeze D for its own update
        for p in D_mouth.parameters():
            p.requires_grad_(True)
        for p in D_full.parameters():
            p.requires_grad_(True)

        with torch.no_grad():
            generated_for_D = G(masked, audio)          # [B,3,224,224], detach via no_grad

        mouth_real = extract_mouth_crop(target, cfg)    # [B,3,64,64]
        mouth_fake = extract_mouth_crop(generated_for_D.detach(), cfg)

        pred_real = D_mouth(mouth_real)
        pred_fake = D_mouth(mouth_fake)
        pred_real_full = D_full(target)
        pred_fake_full = D_full(generated_for_D.detach())

        loss_D_mouth = loss_fn.gan_loss.discriminator_loss(pred_real, pred_fake)
        loss_D_full = loss_fn.gan_loss.discriminator_loss(pred_real_full, pred_fake_full)

        opt_D_mouth.zero_grad(set_to_none=True)
        loss_D_mouth.backward()
        opt_D_mouth.step()
        opt_D_full.zero_grad(set_to_none=True)
        loss_D_full.backward()
        opt_D_full.step()

        # ── Generator step ──────────────────────────────────────────────────
        # Freeze D so its parameters don't get gradients during G update
        for p in D_mouth.parameters():
            p.requires_grad_(False)
        for p in D_full.parameters():
            p.requires_grad_(False)

        generated = G(masked, audio)                    # [B,3,224,224] — NOT detached
        generated_seq = generated.reshape(B, T, *generated.shape[1:])
        audio_contrastive_weight = float(
            cfg.get("loss_weights_stage2", {}).get("audio_contrastive", 0.0)
        )
        wrong_audio_pred = None
        if audio_contrastive_weight > 0:
            shift = max(1, audio.shape[0] // 2)
            wrong_audio_pred = G(masked, torch.roll(audio, shifts=shift, dims=0))

        # Compute GAN loss for G: G wants D to classify generated as real
        mouth_fake_for_G = extract_mouth_crop(generated, cfg)
        pred_fake_mouth_for_G = D_mouth(mouth_fake_for_G)
        pred_fake_full_for_G = D_full(generated)
        loss_gan_mouth = loss_fn.gan_loss.generator_loss(pred_fake_mouth_for_G)
        loss_gan_full = loss_fn.gan_loss.generator_loss(pred_fake_full_for_G)

        # Compute reconstruction + perceptual + temporal losses
        losses = loss_fn(
            generated=generated,
            target=target,
            masked=masked,
            audio_context=audio,
            # Dual GAN terms are added explicitly below with separate weights.
            loss_gan_G=None,
            mode="stage2",
            pred_seq=generated_seq,
            target_seq=target_seq,
            audio_seq=audio_seq,
            wrong_audio_pred=wrong_audio_pred,
        )
        gan_mouth_weight = float(cfg.get("stage2_gan_mouth_weight", 0.01))
        gan_full_weight = float(cfg.get("stage2_gan_full_weight", 0.005))
        losses["total"] = (
            losses["total"]
            + gan_mouth_weight * loss_gan_mouth
            + gan_full_weight * loss_gan_full
        )

        opt_G.zero_grad()
        losses["total"].backward()
        opt_G.step()

        log["loss_G"]     += losses["total"].item()
        log["loss_D_mouth"] += loss_D_mouth.item()
        log["loss_D_full"] += loss_D_full.item()
        log["loss_recon"] += losses.get("recon", torch.tensor(0.0)).item()
        log["loss_gan_mouth"] += loss_gan_mouth.item()
        log["loss_gan_full"] += loss_gan_full.item()
        n_batches += 1

    return {k: v / max(n_batches, 1) for k, v in log.items()}


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--config", type=Path, default=ROOT / "config.yaml")
    parser.add_argument("--resume", action="store_true", help="Continue from newest complete Stage 2 G/D pair")
    args = parser.parse_args()
    cfg_path = args.config
    cfg = load_config(cfg_path)
    device = torch.device("cuda" if torch.cuda.is_available() else "cpu")
    print(f"[Stage2] Device: {device}")

    ckpt_dir, out_dir = build_dirs(cfg)

    dataset_root = Path(cfg["dataset_root"])
    generator_csv_dir = Path(cfg.get("generator_csv_dir", dataset_root))
    train_ds = LinaDataset(generator_csv_dir / "train.csv", dataset_root, cfg, mode="train", temporal=True)
    val_ds = LinaDataset(
        generator_csv_dir / "validation.csv",
        dataset_root,
        cfg,
        mode="validation",
        temporal=bool(cfg.get("use_sync_loss", False)),
    )

    train_loader = DataLoader(
        train_ds,
        batch_size=cfg["stage2_batch_size"],
        shuffle=True,
        num_workers=2,
        pin_memory=device.type == "cuda",
        drop_last=True,
    )

    G = LinaGenerator(cfg).to(device)
    D_mouth = MouthPatchGAN(cfg).to(device)
    full_cfg = dict(cfg)
    full_cfg["discriminator_base_channels"] = int(cfg.get("full_discriminator_base_channels", 32))
    D_full = MouthPatchGAN(full_cfg).to(device)
    loss_fn = TotalLoss(cfg, device=device)

    if bool(cfg.get("stage2_freeze_visual_backbone", False)):
        # Detail-only Stage 2 starts by freezing the complete generator,
        # including audio_proj. Re-enable only the explicitly reviewed native
        # resolution/detail heads so lip timing and geometry cannot drift.
        for parameter in G.parameters():
            parameter.requires_grad_(False)
        trainable_modules = list(cfg.get(
            "stage2_decoder_trainable_modules",
            ["source_detail", "output_fusion", "out_conv"],
        ))
        for module_name in trainable_modules:
            module = getattr(G.decoder, str(module_name), None)
            if module is None:
                raise ValueError(f"Unknown stage2_decoder_trainable_modules entry: {module_name}")
            for parameter in module.parameters():
                parameter.requires_grad_(True)
        print(
            "[Stage2] Detail-only generator refinement; frozen audio/geometry; "
            f"trainable decoder modules={trainable_modules}"
        )

    lr_g = cfg["stage2_lr_g"]
    lr_d = cfg["stage2_lr_d"]
    trainable_G = [p for p in G.parameters() if p.requires_grad]
    print(
        f"[Stage2] Trainable G parameters: {sum(p.numel() for p in trainable_G):,}/"
        f"{sum(p.numel() for p in G.parameters()):,}"
    )
    opt_G = optim.AdamW(trainable_G, lr=lr_g, betas=(0.5, 0.999))
    opt_D_mouth = optim.AdamW(D_mouth.parameters(), lr=lr_d, betas=(0.5, 0.999))
    opt_D_full = optim.AdamW(D_full.parameters(), lr=lr_d, betas=(0.5, 0.999))

    if args.resume:
        raise NotImplementedError("Dual-discriminator Stage 2 starts fresh from the reviewed Stage 1 checkpoint")
    else:
        load_stage1_checkpoint(G, cfg, device)
        start_epoch = 0

    epochs = cfg["stage2_epochs"]
    if start_epoch >= epochs:
        print(f"[Stage2] Already complete: epoch {start_epoch}/{epochs}")
        return
    for epoch in range(start_epoch + 1, epochs + 1):
        t0 = time.time()
        log = train_one_epoch(
            G, D_mouth, D_full, train_loader, opt_G, opt_D_mouth, opt_D_full,
            loss_fn, device, cfg, epoch,
        )
        elapsed = time.time() - t0

        print(
            f"[Stage2] Epoch {epoch:03d}/{epochs} | "
            f"G={log['loss_G']:.4f} Dm={log['loss_D_mouth']:.4f} "
            f"Df={log['loss_D_full']:.4f} recon={log['loss_recon']:.4f} "
            f"Gm={log['loss_gan_mouth']:.4f} Gf={log['loss_gan_full']:.4f} | "
            f"{elapsed:.1f}s"
        )

        # Save checkpoints
        torch.save({"model_state": G.state_dict(), "optimizer_state": opt_G.state_dict(), "epoch": epoch},
                   ckpt_dir / f"G_epoch{epoch:03d}.pt")
        torch.save({"model_state": D_mouth.state_dict(), "optimizer_state": opt_D_mouth.state_dict(), "epoch": epoch},
                   ckpt_dir / f"D_mouth_epoch{epoch:03d}.pt")
        torch.save({"model_state": D_full.state_dict(), "optimizer_state": opt_D_full.state_dict(), "epoch": epoch},
                   ckpt_dir / f"D_full_epoch{epoch:03d}.pt")

        # This experiment runs one epoch at a time; always validate before review.
        if True:
            val_loader = DataLoader(val_ds, batch_size=cfg["stage2_batch_size"], shuffle=False, num_workers=0)
            run_validation(
                G,
                val_loader,
                cfg,
                out_dir,
                epoch=epoch,
                device=device,
                syncnet=loss_fn._mgr_s2.syncnet,
            )


if __name__ == "__main__":
    main()
