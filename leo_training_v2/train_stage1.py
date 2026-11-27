"""
train_stage1.py - Stage 1 Training: Reconstruction + Perceptual + Temporal Loss (No GAN).

Stage 1 establishes accurate lip shape, color consistency, and coarse phonetic synchronization
without adversarial discriminator dynamics.
"""

import argparse
from pathlib import Path
from typing import Dict, Any, Optional
import torch
from torch.utils.data import DataLoader
from tqdm import tqdm
import yaml

from dataset import LinaDataset
from model_generator import LinaGenerator
from model_syncnet import SyncNetModule
from losses import LinaLossManager
from validate import run_validation


def scheduled_weight(epoch: int, default: float, schedule: Optional[Dict[Any, Any]]) -> float:
    """Linearly interpolate a loss weight between configured epoch anchors."""
    if not schedule:
        return float(default)
    points = sorted((int(key), float(value)) for key, value in schedule.items())
    if epoch <= points[0][0]:
        return points[0][1]
    for (left_epoch, left_value), (right_epoch, right_value) in zip(points, points[1:]):
        if epoch <= right_epoch:
            span = max(1, right_epoch - left_epoch)
            ratio = (epoch - left_epoch) / span
            return left_value + ratio * (right_value - left_value)
    return points[-1][1]


def validation_score(metrics: Dict[str, float], cfg: Dict[str, Any]) -> float:
    """Score image quality, sync, crop boundary and detail on one stable scale."""
    mouth = float(metrics["val_l1_mouth"])
    if bool(cfg.get("normalize_pixel_losses", False)):
        mouth /= 255.0
    audio_response = 0.5 * (
        float(metrics.get("val_audio_zero_delta", 0.0))
        + float(metrics.get("val_audio_reverse_delta", 0.0))
    ) / 255.0
    return (
        mouth
        + float(cfg.get("best_model_sync_weight", 5.0)) * float(metrics.get("val_sync_loss", 0.0))
        + float(cfg.get("best_model_boundary_weight", 2.0)) * float(metrics.get("val_boundary_identity", 0.0))
        + float(cfg.get("best_model_detail_weight", 0.5)) * float(metrics.get("val_detail", 0.0))
        + float(cfg.get("best_model_nose_source_weight", 0.0))
        * float(metrics.get("val_nose_source_l1", 0.0)) / 255.0
        - float(cfg.get("best_model_audio_response_weight", 0.0)) * audio_response
    )


def passes_quality_guard(
    metrics: Dict[str, float], seed: Optional[Dict[str, float]], cfg: Dict[str, Any]
) -> bool:
    """Prevent a sync-only improvement from replacing a sharper seed model."""
    if not bool(cfg.get("best_model_quality_guard", False)) or seed is None:
        return True
    return (
        float(metrics["val_psnr_mouth"])
        >= float(seed["val_psnr_mouth"]) - float(cfg.get("max_psnr_drop_db", 0.5))
        and float(metrics["val_ssim_mouth"])
        >= float(seed["val_ssim_mouth"]) - float(cfg.get("max_ssim_drop", 0.005))
        and float(metrics.get("val_boundary_identity", 0.0))
        <= float(seed.get("val_boundary_identity", 0.0)) + float(cfg.get("max_boundary_increase", 0.0002))
        and float(metrics.get("val_detail", 0.0))
        <= float(seed.get("val_detail", 0.0)) + float(cfg.get("max_detail_increase", 0.0003))
        and float(metrics.get("val_nose_source_l1", 0.0))
        <= float(seed.get("val_nose_source_l1", float("inf")))
        + float(cfg.get("max_nose_source_increase", 0.0))
    )


def train_stage1(
    config_path: Path = Path("C:/Users/ACER/AndroidStudioProjects/Praktika/lina_training/config.yaml"),
    resume_path: Optional[Path] = None,
    debug_steps: Optional[int] = None,
):
    with open(config_path, "r", encoding="utf-8") as f:
        cfg = yaml.safe_load(f)

    device = torch.device("cuda" if torch.cuda.is_available() else "cpu")
    print(f"[Stage 1] Training on device: {device}")

    # Paths
    dataset_root = Path(cfg["dataset_root"])
    generator_csv_dir = Path(cfg.get("generator_csv_dir", dataset_root))
    train_csv = generator_csv_dir / "train.csv"
    val_csv = generator_csv_dir / "validation.csv"
    output_dir = Path(cfg["output_dir"]) / "stage1"
    checkpoint_dir = Path(cfg["checkpoint_dir"]) / "stage1"
    output_dir.mkdir(parents=True, exist_ok=True)
    checkpoint_dir.mkdir(parents=True, exist_ok=True)

    # Hyperparameters
    epochs = int(cfg.get("stage1_epochs", 80))
    batch_size = int(cfg.get("stage1_batch_size", 4))
    lr_g = float(cfg.get("stage1_lr_g", 0.0002))
    num_workers = int(cfg.get("stage1_num_workers", 2))
    amp_enabled = device.type == "cuda" and bool(cfg.get("use_amp", True))

    # Datasets and Loaders
    train_dataset = LinaDataset(train_csv, dataset_root, config=cfg, mode="train", temporal=True)
    val_dataset = LinaDataset(
        val_csv,
        dataset_root,
        config=cfg,
        mode="validation",
        temporal=bool(cfg.get("use_sync_loss", False)),
    )

    train_loader = DataLoader(
        train_dataset,
        batch_size=batch_size,
        shuffle=True,
        num_workers=num_workers,
        pin_memory=(device.type == "cuda"),
        persistent_workers=(num_workers > 0),
    )
    val_loader = DataLoader(
        val_dataset,
        batch_size=batch_size,
        shuffle=False,
        num_workers=0,
    )

    # Generator model
    generator = LinaGenerator(cfg).to(device)
    refiner_only = bool(cfg.get("train_high_frequency_refiner_only", False))
    if refiner_only:
        if not getattr(generator, "use_high_frequency_refiner", False):
            raise ValueError("train_high_frequency_refiner_only requires use_high_frequency_refiner")
        for parameter in generator.parameters():
            parameter.requires_grad_(False)
        for parameter in generator.high_frequency_refiner.parameters():
            parameter.requires_grad_(True)
        print("[Stage 1] High-frequency refinement: only the 224px residual head is trainable")
    freeze_visual = bool(cfg.get("freeze_visual_backbone", False))
    if freeze_visual and not refiner_only:
        for parameter in generator.encoder.parameters():
            parameter.requires_grad_(False)
        for parameter in generator.decoder.parameters():
            parameter.requires_grad_(False)
        decoder_modules = list(cfg.get("decoder_trainable_modules", []))
        for module_name in decoder_modules:
            module = getattr(generator.decoder, str(module_name), None)
            if module is None:
                raise ValueError(f"Unknown decoder_trainable_modules entry: {module_name}")
            for parameter in module.parameters():
                parameter.requires_grad_(True)
        if decoder_modules:
            print(
                "[Stage 1] Partial-decoder refinement: encoder frozen; "
                f"trainable decoder modules={decoder_modules}"
            )
        else:
            print("[Stage 1] Audio-only refinement: encoder and decoder are frozen")

    # Frozen pretrained SyncNet supplies the audio/visual synchronization loss.
    syncnet = None
    if cfg.get("use_sync_loss", False):
        syncnet_checkpoint = cfg.get("syncnet_checkpoint")
        if not syncnet_checkpoint or not Path(syncnet_checkpoint).is_file():
            raise FileNotFoundError(
                f"use_sync_loss=True requires a valid syncnet_checkpoint, got: {syncnet_checkpoint}"
            )
        syncnet = SyncNetModule(
            checkpoint_path=syncnet_checkpoint,
            num_frames=int(cfg.get("syncnet_visual_frames", 5)),
        ).to(device)
        if int(cfg.get("temporal_sequence_len", 0)) != syncnet.num_frames:
            raise ValueError(
                "temporal_sequence_len must equal syncnet_visual_frames when sync loss is enabled"
            )

    # Loss Manager
    loss_manager = LinaLossManager(cfg, stage=1, syncnet=syncnet, device=device)

    # Optimizer & Scheduler
    trainable_parameters = [p for p in generator.parameters() if p.requires_grad]
    if not trainable_parameters:
        raise RuntimeError("No trainable generator parameters")
    trainable_count = sum(p.numel() for p in trainable_parameters)
    total_count = sum(p.numel() for p in generator.parameters())
    print(f"[Stage 1] Trainable generator parameters: {trainable_count:,}/{total_count:,}")
    optimizer = torch.optim.AdamW(trainable_parameters, lr=lr_g, betas=(0.5, 0.999), weight_decay=1e-4)
    scheduler = torch.optim.lr_scheduler.CosineAnnealingLR(optimizer, T_max=epochs, eta_min=1e-6)
    scaler = torch.amp.GradScaler("cuda", enabled=amp_enabled)

    start_epoch = 1
    best_val_loss = float("inf")
    seed_val_metrics: Optional[Dict[str, float]] = None

    if resume_path and Path(resume_path).exists():
        print(f"[Stage 1] Resuming checkpoint from: {resume_path}")
        ckpt = torch.load(resume_path, map_location=device)
        generator_state = dict(ckpt["generator_state_dict"])
        # This is a resolution-specific constant, not a learned parameter.
        # Regenerate it from the 128 config when fine-tuning a 224 checkpoint.
        checkpoint_feather = generator_state.get("feather_mask")
        current_feather = generator.state_dict().get("feather_mask")
        if (
            checkpoint_feather is not None
            and current_feather is not None
            and (
                checkpoint_feather.shape != current_feather.shape
                or bool(cfg.get("regenerate_feather_on_resume", False))
            )
        ):
            print(
                "[Stage 1] Regenerating resolution-specific feather mask: "
                f"{tuple(checkpoint_feather.shape)} -> {tuple(current_feather.shape)}"
            )
            generator_state.pop("feather_mask")
        incompatible = generator.load_state_dict(generator_state, strict=False)
        unexpected = list(incompatible.unexpected_keys)
        missing = list(incompatible.missing_keys)
        if unexpected:
            raise RuntimeError(f"Unexpected checkpoint keys: {unexpected}")
        allowed_missing = [
            key for key in missing
            if key.startswith("high_frequency_refiner.") or key == "feather_mask"
        ]
        if len(allowed_missing) != len(missing):
            raise RuntimeError(f"Unsupported missing checkpoint keys: {missing}")
        if allowed_missing:
            print("[Stage 1] Initialized new high-frequency residual head from zero")
        reset_optimizer = bool(cfg.get("resume_reset_optimizer", False))
        if reset_optimizer:
            print(
                "[Stage 1] Refinement mode: optimizer/scheduler/scaler reset; "
                f"new lr={lr_g:.2e}"
            )
        else:
            optimizer.load_state_dict(ckpt["optimizer_state_dict"])
            scheduler.load_state_dict(ckpt["scheduler_state_dict"])
            if "scaler_state_dict" in ckpt:
                scaler.load_state_dict(ckpt["scaler_state_dict"])
        # A checkpoint can mean either a genuine interrupted run or a
        # resolution-transfer initialization.  In the latter case its epoch
        # number belongs to the source profile (for example 224px) and must
        # not consume epochs from the new 128px schedule.
        configured_start_epoch = cfg.get("resume_start_epoch")
        start_epoch = (
            int(configured_start_epoch)
            if configured_start_epoch is not None
            else ckpt["epoch"] + 1
        )
        if start_epoch < 1 or start_epoch > epochs:
            raise ValueError(
                f"Invalid resume_start_epoch={start_epoch} for stage1_epochs={epochs}"
            )
        seed_is_comparable = bool(cfg.get("resume_seed_is_comparable", True))
        seed_val_metrics = dict(ckpt["val_metrics"]) if seed_is_comparable else None
        if bool(cfg.get("rescore_resume_checkpoint", False)):
            print("[Stage 1] Re-scoring resume checkpoint with refinement metrics...")
            seed_val_metrics = run_validation(
                generator=generator,
                val_loader=val_loader,
                config=cfg,
                output_dir=output_dir,
                epoch=int(ckpt["epoch"]),
                device=device,
                render_video=False,
                syncnet=syncnet,
            )
            ckpt["val_metrics"] = seed_val_metrics
        # Re-score the seed checkpoint with the current refinement weights.
        # This prevents the first new epoch from replacing a visually better
        # seed merely because an older run used a different score formula.
        best_val_loss = (
            validation_score(ckpt["val_metrics"], cfg)
            if seed_is_comparable else float("inf")
        )
        # When refinement writes to a fresh checkpoint directory, preserve the
        # resume checkpoint as the initial best model.  Otherwise Stage 2 may
        # have no stage1_best.pt if none of the refinement epochs beats it.
        best_path = checkpoint_dir / "stage1_best.pt"
        if seed_is_comparable and not best_path.exists():
            seed_checkpoint = dict(ckpt)
            seed_checkpoint["generator_state_dict"] = generator.state_dict()
            seed_checkpoint["optimizer_state_dict"] = optimizer.state_dict()
            seed_checkpoint["scheduler_state_dict"] = scheduler.state_dict()
            seed_checkpoint["scaler_state_dict"] = scaler.state_dict()
            torch.save(seed_checkpoint, str(best_path))
            print(f"[Stage 1] Seeded refinement best model from: {resume_path}")
        elif not seed_is_comparable:
            print(
                "[Stage 1] Resume seed excluded from best-model ranking; "
                "only checkpoints validated under the current profile may win"
            )

    # Training Loop
    for epoch in range(start_epoch, epochs + 1):
        base_weights = cfg.get("loss_weights", {})
        effective_sync_weight = scheduled_weight(
            epoch,
            float(base_weights.get("sync", 0.0)),
            cfg.get("sync_weight_schedule"),
        )
        effective_audio_weight = scheduled_weight(
            epoch,
            float(base_weights.get("audio_contrastive", 0.0)),
            cfg.get("audio_contrastive_weight_schedule"),
        )
        loss_manager.weights["sync"] = effective_sync_weight
        loss_manager.weights["audio_contrastive"] = effective_audio_weight
        print(
            f"[Stage 1] Epoch {epoch} effective weights: "
            f"sync={effective_sync_weight:.3f}, "
            f"audio_contrastive={effective_audio_weight:.3f}"
        )
        generator.train()
        if refiner_only:
            generator.encoder.eval()
            generator.decoder.eval()
            generator.audio_proj.eval()
        if freeze_visual:
            # requires_grad=False does not stop BatchNorm running-stat updates.
            # Eval mode keeps all running statistics stable. Selected decoder
            # convolution weights can still receive gradients in eval mode.
            generator.encoder.eval()
            generator.decoder.eval()
        running_losses = {
            "total_g": 0.0, "l1_full": 0.0, "l1_mouth": 0.0,
            "boundary_identity": 0.0, "detail": 0.0, "perceptual": 0.0,
        }
        step_count = 0

        pbar = tqdm(train_loader, desc=f"Stage 1 Epoch {epoch}/{epochs}")
        for batch in pbar:
            target = batch["target_image"].to(device)
            masked = batch["masked_image"].to(device)
            audio = batch["audio_context"].to(device)

            B, T = target.shape[:2]
            target_flat = target.reshape(B * T, *target.shape[2:])
            masked_flat = masked.reshape(B * T, *masked.shape[2:])
            audio_flat = audio.reshape(B * T, *audio.shape[2:])

            optimizer.zero_grad(set_to_none=True)

            with torch.autocast(device_type=device.type, dtype=torch.float16, enabled=amp_enabled):
                pred, learned_mask = generator.forward_with_mask(masked_flat, audio_flat)
                pred_seq = pred.reshape(B, T, *pred.shape[1:])
                # The trained temporal SyncNet supersedes this older ranking
                # loss. Only pay for a second generator pass when its weight is
                # explicitly non-zero.
                wrong_audio_pred = None
                audio_rank_weight = float(loss_manager.weights.get("audio_contrastive", 0.0))
                audio_isolation_weight = float(loss_manager.weights.get("audio_isolation", 0.0))
                if audio_rank_weight > 0 or audio_isolation_weight > 0:
                    shift = max(1, audio_flat.shape[0] // 2)
                    wrong_audio = torch.roll(audio_flat, shifts=shift, dims=0)
                    wrong_audio_pred = generator(masked_flat, wrong_audio)

                losses = loss_manager.compute_generator_losses(
                    pred_image=pred,
                    target_image=target_flat,
                    audio_context=audio_flat,
                    source_image=masked_flat,
                    pred_seq=pred_seq,
                    target_seq=target,
                    audio_seq=audio,
                    wrong_audio_pred=wrong_audio_pred,
                    learned_mask=learned_mask,
                )

            total_loss = losses["total_g"]
            scaler.scale(total_loss).backward()
            scaler.unscale_(optimizer)
            torch.nn.utils.clip_grad_norm_(generator.parameters(), max_norm=5.0)
            scaler.step(optimizer)
            scaler.update()

            # Logging
            for k in running_losses:
                if k in losses:
                    running_losses[k] += losses[k].item()
            step_count += 1

            pbar.set_postfix({
                "tot": f"{running_losses['total_g'] / step_count:.2f}",
                "l1_m": f"{running_losses['l1_mouth'] / step_count:.2f}",
                "vgg": f"{running_losses['perceptual'] / step_count:.2f}",
                "edge": f"{running_losses['boundary_identity'] / step_count:.3f}",
                "detail": f"{running_losses['detail'] / step_count:.3f}",
            })

            if debug_steps is not None and step_count >= debug_steps:
                print(f"[Debug] Reached {debug_steps} steps. Stopping epoch early.")
                break

        scheduler.step()

        # Validation at epoch end
        val_metrics = run_validation(
            generator=generator,
            val_loader=val_loader,
            config=cfg,
            output_dir=output_dir,
            epoch=epoch,
            device=device,
            render_video=(epoch % 5 == 0 or epoch == epochs),
            syncnet=syncnet,
        )

        val_score = validation_score(val_metrics, cfg)
        quality_guard_passed = passes_quality_guard(val_metrics, seed_val_metrics, cfg)

        # Checkpoint saving
        checkpoint_data = {
            "epoch": epoch,
            "generator_state_dict": generator.state_dict(),
            "optimizer_state_dict": optimizer.state_dict(),
            "scheduler_state_dict": scheduler.state_dict(),
            "scaler_state_dict": scaler.state_dict(),
            "val_metrics": val_metrics,
            "effective_loss_weights": dict(loss_manager.weights),
            "best_val_loss": min(best_val_loss, val_score),
            "best_val_score": min(best_val_loss, val_score),
            "quality_guard_passed": quality_guard_passed,
            "config": cfg,
        }

        ckpt_path = checkpoint_dir / f"stage1_epoch_{epoch:03d}.pt"
        torch.save(checkpoint_data, str(ckpt_path))

        if val_score < best_val_loss and quality_guard_passed:
            best_val_loss = val_score
            best_path = checkpoint_dir / "stage1_best.pt"
            torch.save(checkpoint_data, str(best_path))
            print(
                f"[Stage 1] New best model saved to: {best_path} "
                f"(combined score: {val_score:.3f}, "
                f"L1 mouth: {val_metrics['val_l1_mouth']:.3f} "
                f"sync: {val_metrics.get('val_sync_loss', 0.0):.3f})"
            )
        elif not quality_guard_passed:
            print(
                "[Stage 1] Quality guard rejected this epoch; "
                "stage1_best.pt remains the epoch-5 seed"
            )

    print("[Stage 1] Training complete!")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description="Train Lina Lip-Sync Stage 1")
    parser.add_argument("--config", type=str, default="C:/Users/ACER/AndroidStudioProjects/Praktika/lina_training/config.yaml")
    parser.add_argument("--resume", type=str, default=None)
    parser.add_argument("--debug_steps", type=int, default=None, help="Run only N steps per epoch for quick testing")
    args = parser.parse_args()

    train_stage1(
        config_path=Path(args.config),
        resume_path=Path(args.resume) if args.resume else None,
        debug_steps=args.debug_steps,
    )
