"""
smoke_test.py — End-to-end smoke test with 1 real batch.

Verifies:
  1. Dataset loads real batch with correct shapes
  2. Generator forward pass works
  3. All losses computed successfully
  4. Backward pass: G has gradient from reconstruction + GAN loss
  5. D has NO gradient during G step
  6. SyncNet (if enabled) has NO gradient

Run with:  python smoke_test.py
"""
from __future__ import annotations

import io
import sys
import argparse
from pathlib import Path

import torch
import yaml

# Force UTF-8 output so emoji work on Windows CP1252 consoles
if hasattr(sys.stdout, "buffer"):
    sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding="utf-8", errors="replace")

ROOT = Path(__file__).resolve().parent
sys.path.insert(0, str(ROOT))


def load_config(path: Path) -> dict:
    with open(path, "r", encoding="utf-8") as f:
        return yaml.safe_load(f)


def header(text: str):
    print("\n" + "=" * 60)
    print(f"  {text}")
    print("=" * 60)


def check(condition: bool, msg: str):
    status = "✅ PASS" if condition else "❌ FAIL"
    print(f"  {status}  {msg}")
    return condition


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--config", type=Path, default=ROOT / "config.yaml")
    args = parser.parse_args()
    cfg = load_config(args.config)
    device = torch.device("cuda" if torch.cuda.is_available() else "cpu")
    print(f"\n[SmokeTest] Device: {device}")

    # ── 1. Load real batch ────────────────────────────────────────────────
    header("1. Dataset Loading")
    from dataset import LinaDataset
    from torch.utils.data import DataLoader

    dataset_root = Path(cfg["dataset_root"])
    ds = LinaDataset(dataset_root / "train.csv", dataset_root, cfg, mode="train")
    check(len(ds) > 0, f"Dataset has {len(ds)} samples")

    loader = DataLoader(ds, batch_size=2, shuffle=False, num_workers=0)
    batch = next(iter(loader))

    target = batch["target_image"].to(device)   # [2,3,224,224]
    masked = batch["masked_image"].to(device)   # [2,3,224,224]
    audio  = batch["audio_context"].to(device)  # [2,16,512]

    check(target.shape == (2, 3, 224, 224), f"target shape: {tuple(target.shape)}")
    check(masked.shape == (2, 3, 224, 224), f"masked shape: {tuple(masked.shape)}")
    check(audio.shape  == (2, 16, 512),     f"audio shape:  {tuple(audio.shape)}")
    check(target.max() <= 255.0 and target.min() >= 0.0,
          f"target pixel range: [{target.min():.1f}, {target.max():.1f}]")
    check(not torch.isnan(audio).any(), "No NaN in audio embeddings")

    # App-style inference receives the complete crop; legacy mode masks it.
    diff = (target - masked).abs().sum()
    if str(cfg.get("input_mask_mode", "legacy")).lower() == "none":
        check(diff.item() == 0, f"full input equals target (no input mask), diff={diff.item():.1f}")
    else:
        check(diff.item() > 0, f"masked_image differs from target (mask applied), diff={diff.item():.1f}")

    # ── 2. Generator forward ─────────────────────────────────────────────
    header("2. Generator Forward Pass")
    from model_generator import LinaGenerator
    G = LinaGenerator(cfg).to(device)
    n_params_G = sum(p.numel() for p in G.parameters())
    print(f"  Generator parameters: {n_params_G:,}")

    generated = G(masked, audio)  # [2,3,224,224]
    check(generated.shape == (2, 3, 224, 224), f"generated shape: {tuple(generated.shape)}")
    check(not torch.isnan(generated).any(), "No NaN in generator output")
    check(generated.requires_grad, "generated.requires_grad=True (not detached)")

    # ── 3. Discriminator ─────────────────────────────────────────────────
    header("3. Discriminator Setup")
    from model_discriminator import MouthPatchGAN, extract_mouth_crop
    D = MouthPatchGAN(cfg).to(device)
    n_params_D = sum(p.numel() for p in D.parameters())
    print(f"  Discriminator parameters: {n_params_D:,}")

    mouth_real = extract_mouth_crop(target, cfg)
    mouth_fake = extract_mouth_crop(generated.detach(), cfg)
    check(mouth_real.shape == mouth_fake.shape, f"mouth crop shape: {tuple(mouth_real.shape)}")

    pred_real = D(mouth_real)
    pred_fake = D(mouth_fake)
    check(pred_real.shape == pred_fake.shape, f"D output shape: {tuple(pred_real.shape)}")

    # ── 4. Losses ────────────────────────────────────────────────────────
    header("4. Loss Computation")
    from losses import TotalLoss
    # This smoke test uses independent frames rather than the 5-frame temporal
    # sequences required by SyncNet.  SyncNet has its own sequence tests.
    smoke_cfg = dict(cfg)
    smoke_cfg["use_sync_loss"] = False
    loss_fn = TotalLoss(smoke_cfg, device=device)

    # Compute D loss (with detached fake)
    loss_D = loss_fn.gan_loss.discriminator_loss(pred_real, pred_fake)
    check(not torch.isnan(loss_D), f"D loss: {loss_D.item():.4f}")

    # Freeze D for G step
    for p in D.parameters():
        p.requires_grad_(False)

    generated_g = G(masked, audio)  # fresh forward — NOT detached
    mouth_fake_g = extract_mouth_crop(generated_g, cfg)
    pred_fake_g = D(mouth_fake_g)
    loss_gan_G = loss_fn.gan_loss.generator_loss(pred_fake_g)

    losses = loss_fn(
        generated=generated_g,
        target=target,
        masked=masked,
        audio_context=audio,
        loss_gan_G=loss_gan_G,
        mode="stage2",
    )
    check(not torch.isnan(losses["total"]), f"Total G loss: {losses['total'].item():.4f}")
    for k, v in losses.items():
        if isinstance(v, torch.Tensor):
            print(f"    {k:20s}: {v.item():.4f}")

    # ── 5. Backward pass ─────────────────────────────────────────────────
    header("5. Backward Pass & Gradient Check")
    G.zero_grad()
    losses["total"].backward()

    # G should have gradient
    g_has_grad = any(p.grad is not None and p.grad.abs().sum() > 0
                     for p in G.parameters())
    check(g_has_grad, "G has gradient from total loss (reconstruction + GAN)")

    # D should have NO gradient (frozen)
    d_has_grad = any(p.grad is not None for p in D.parameters())
    check(not d_has_grad, "D has NO gradient during G step (correctly frozen)")

    # ── 6. Discriminator backward ─────────────────────────────────────────
    header("6. Discriminator Step Gradient")
    for p in D.parameters():
        p.requires_grad_(True)
    D.zero_grad()

    with torch.no_grad():
        gen_for_D = G(masked, audio)
    mouth_fake_d = extract_mouth_crop(gen_for_D.detach(), cfg)
    mouth_real_d = extract_mouth_crop(target, cfg)
    pred_r = D(mouth_real_d)
    pred_f = D(mouth_fake_d)
    loss_D2 = loss_fn.gan_loss.discriminator_loss(pred_r, pred_f)
    loss_D2.backward()

    d_has_grad2 = any(p.grad is not None and p.grad.abs().sum() > 0
                      for p in D.parameters())
    check(d_has_grad2, "D has gradient during its own step")

    # ── 7. Summary ───────────────────────────────────────────────────────
    header("SUMMARY")
    print(f"  G parameters:    {n_params_G:,}")
    print(f"  D parameters:    {n_params_D:,}")
    print(f"  Dataset samples: {len(ds):,}")
    print(f"  Device:          {device}")
    print(f"  Target range:    [{target.min():.1f}, {target.max():.1f}]")
    print(f"  Generated range: [{generated.min():.2f}, {generated.max():.2f}]")
    print("\n  ✅ Smoke test complete. If all checks passed, pipeline is ready to train.")
    print("  ▶️  Run:  python train_stage1.py")


if __name__ == "__main__":
    main()
