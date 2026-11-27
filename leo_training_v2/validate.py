"""
validate.py - Validation script for Lina lip-sync model.

Computes:
- Full-frame L1 error
- Lower-face/mouth PSNR
- Structural Similarity Index (SSIM)
Saves:
- Side-by-side comparison images (Target | Masked Input | Generated | Error Diff)
- Rendered MP4 video of consecutive frames to evaluate temporal consistency and flicker.
"""

import argparse
from pathlib import Path
from typing import Dict, Any, Optional, Tuple, Union
import cv2
import numpy as np
import torch
import torch.nn.functional as F
from torch.utils.data import DataLoader
from tqdm import tqdm
import yaml

from dataset import LinaDataset
from model_generator import LinaGenerator
from model_discriminator import extract_mouth_crop
from model_syncnet import SyncNetModule
from losses import BoundaryIdentityLoss, DetailPreservationLoss


def compute_psnr(pred: torch.Tensor, target: torch.Tensor, max_val: float = 255.0) -> float:
    """Calculates Peak Signal-to-Noise Ratio (PSNR)."""
    mse = F.mse_loss(pred, target).item()
    if mse <= 1e-10:
        return 100.0
    return float(10.0 * np.log10((max_val ** 2) / mse))


def _gaussian_window(size: int = 11, sigma: float = 1.5) -> torch.Tensor:
    coords = torch.arange(size, dtype=torch.float32) - (size // 2)
    g = torch.exp(-(coords ** 2) / (2 * sigma ** 2))
    g = g / g.sum()
    window_2d = g.unsqueeze(1) * g.unsqueeze(0)
    return window_2d.unsqueeze(0).unsqueeze(0)


def compute_ssim(
    pred: torch.Tensor,
    target: torch.Tensor,
    window_size: int = 11,
    max_val: float = 255.0,
) -> float:
    """
    Computes SSIM on RGB images [B, 3, H, W] in [0, 255].
    """
    channel = pred.size(1)
    window = _gaussian_window(window_size).repeat(channel, 1, 1, 1).to(pred.device)

    mu1 = F.conv2d(pred, window, padding=window_size // 2, groups=channel)
    mu2 = F.conv2d(target, window, padding=window_size // 2, groups=channel)

    mu1_sq = mu1.pow(2)
    mu2_sq = mu2.pow(2)
    mu1_mu2 = mu1 * mu2

    sigma1_sq = F.conv2d(pred * pred, window, padding=window_size // 2, groups=channel) - mu1_sq
    sigma2_sq = F.conv2d(target * target, window, padding=window_size // 2, groups=channel) - mu2_sq
    sigma12 = F.conv2d(pred * target, window, padding=window_size // 2, groups=channel) - mu1_mu2

    c1 = (0.01 * max_val) ** 2
    c2 = (0.03 * max_val) ** 2

    ssim_map = ((2 * mu1_mu2 + c1) * (2 * sigma12 + c2)) / ((mu1_sq + mu2_sq + c1) * (sigma1_sq + sigma2_sq + c2))
    return float(ssim_map.mean().item())


@torch.no_grad()
def run_validation(
    generator: LinaGenerator,
    val_loader: DataLoader,
    config: Dict[str, Any],
    output_dir: Path,
    epoch: int = 0,
    device: torch.device = torch.device("cpu"),
    num_sample_images: int = 8,
    render_video: bool = True,
    syncnet: Optional[SyncNetModule] = None,
) -> Dict[str, float]:
    """
    Runs full evaluation on validation set.
    """
    generator.eval()
    output_dir = Path(output_dir)
    samples_dir = output_dir / f"epoch_{epoch:03d}_samples"
    samples_dir.mkdir(parents=True, exist_ok=True)

    total_l1_full = 0.0
    total_l1_mouth = 0.0
    total_psnr_mouth = 0.0
    total_ssim_mouth = 0.0
    total_frames = 0
    total_sync_loss = 0.0
    total_sync_sequences = 0
    total_boundary_identity = 0.0
    total_detail = 0.0
    total_nose_source_l1 = 0.0
    boundary_metric = BoundaryIdentityLoss(config).to(device)
    detail_metric = DetailPreservationLoss().to(device)

    saved_images = 0
    video_frames: list = []
    audio_zero_delta = None
    audio_reverse_delta = None
    fps = float(config.get("fps", 24.0))

    print(f"\n[Validation] Evaluating Epoch {epoch}...")
    for batch in tqdm(val_loader, desc="Validating"):
        target = batch["target_image"].to(device)
        masked = batch["masked_image"].to(device)
        audio = batch["audio_context"].to(device)
        temporal_batch = target.dim() == 5
        if temporal_batch:
            B, T = target.shape[:2]
            target_seq = target
            audio_seq = audio
            target = target.reshape(B * T, *target.shape[2:])
            masked = masked.reshape(B * T, *masked.shape[2:])
            audio = audio.reshape(B * T, *audio.shape[2:])
        else:
            B = target.shape[0]
            T = 1
            target_seq = None
            audio_seq = None

        pred = generator(masked, audio)
        boundary_value = boundary_metric(pred, masked)
        detail_value = detail_metric(pred, target)
        nose_x0 = int(config.get("nose_preserve_x0", 44))
        nose_x1 = int(config.get("nose_preserve_x1", 180))
        nose_y0 = int(config.get("nose_preserve_y0", 20))
        nose_y1 = int(config.get("nose_preserve_y1", 84))
        nose_source_l1 = F.l1_loss(
            pred[:, :, nose_y0:nose_y1, nose_x0:nose_x1],
            masked[:, :, nose_y0:nose_y1, nose_x0:nose_x1],
        )
        pred = torch.clamp(pred, 0.0, 255.0)
        pred_seq = pred.reshape(B, T, *pred.shape[1:]) if temporal_batch else None

        if syncnet is not None and pred_seq is not None:
            mouths = extract_mouth_crop(
                pred_seq.reshape(B * T, *pred_seq.shape[2:]), config, crop_size=64
            ).reshape(B, T, 3, 64, 64)
            center_audio = audio_seq[:, T // 2]
            sync_loss = syncnet.compute_sync_loss(mouths, center_audio)
            total_sync_loss += float(sync_loss.item()) * B
            total_sync_sequences += B

        # One-batch audio-dependency audit. Healthy lip-sync models must change
        # their mouth when audio is removed or reversed.
        if audio_zero_delta is None:
            pred_zero = generator(masked, torch.zeros_like(audio)).clamp(0.0, 255.0)
            pred_reverse = generator(masked, torch.flip(audio, dims=[1])).clamp(0.0, 255.0)
            pred_m_audit = extract_mouth_crop(pred, config, crop_size=64)
            audio_zero_delta = F.l1_loss(
                pred_m_audit, extract_mouth_crop(pred_zero, config, crop_size=64)
            ).item()
            audio_reverse_delta = F.l1_loss(
                pred_m_audit, extract_mouth_crop(pred_reverse, config, crop_size=64)
            ).item()

        # Full image L1
        l1_f = F.l1_loss(pred, target).item()

        # Mouth region metrics
        pred_m = extract_mouth_crop(pred, config, crop_size=64)
        target_m = extract_mouth_crop(target, config, crop_size=64)

        l1_m = F.l1_loss(pred_m, target_m).item()
        psnr_m = compute_psnr(pred_m, target_m)
        ssim_m = compute_ssim(pred_m, target_m)

        frame_count = B * T
        total_l1_full += l1_f * frame_count
        total_l1_mouth += l1_m * frame_count
        total_psnr_mouth += psnr_m * frame_count
        total_ssim_mouth += ssim_m * frame_count
        total_frames += frame_count
        total_boundary_identity += float(boundary_value.item()) * frame_count
        total_detail += float(detail_value.item()) * frame_count
        total_nose_source_l1 += float(nose_source_l1.item()) * frame_count

        # Save sample panels
        if saved_images < num_sample_images:
            for b in range(min(frame_count, num_sample_images - saved_images)):
                t_np = target[b].permute(1, 2, 0).cpu().numpy().astype(np.uint8)
                m_np = masked[b].permute(1, 2, 0).cpu().numpy().astype(np.uint8)
                p_np = pred[b].permute(1, 2, 0).cpu().numpy().astype(np.uint8)
                diff = np.abs(p_np.astype(np.float32) - t_np.astype(np.float32)) * 3.0
                diff_np = np.clip(diff, 0, 255).astype(np.uint8)

                # Panel: Target | Masked Input | Generated | Diff
                panel_rgb = np.concatenate([t_np, m_np, p_np, diff_np], axis=1)
                panel_bgr = cv2.cvtColor(panel_rgb, cv2.COLOR_RGB2BGR)

                save_path = samples_dir / f"sample_{saved_images:02d}.png"
                cv2.imwrite(str(save_path), panel_bgr)
                saved_images += 1

        # Collect consecutive frames for video rendering
        if render_video and len(video_frames) < 120:
            for b in range(frame_count):
                if len(video_frames) < 120:
                    t_np = target[b].permute(1, 2, 0).cpu().numpy().astype(np.uint8)
                    p_np = pred[b].permute(1, 2, 0).cpu().numpy().astype(np.uint8)
                    comparison = np.concatenate([t_np, p_np], axis=1)
                    video_frames.append(cv2.cvtColor(comparison, cv2.COLOR_RGB2BGR))

    # Render video if collected
    if render_video and len(video_frames) > 0:
        # These frames may span multiple validation clips and no source audio
        # is muxed here.  Name the artifact explicitly so it cannot be mistaken
        # for an A/V-sync evaluation video.
        video_path = output_dir / f"epoch_{epoch:03d}_visual_only_silent.mp4"
        h, w = video_frames[0].shape[:2]
        fourcc = cv2.VideoWriter_fourcc(*"mp4v")
        writer = cv2.VideoWriter(str(video_path), fourcc, fps, (w, h))
        for vf in video_frames:
            writer.write(vf)
        writer.release()
        print(
            f"[Validation] Saved visual-only silent sample to: {video_path} "
            "(not valid for judging audio/lip synchronization)"
        )

    metrics = {
        "val_l1_full": total_l1_full / max(1, total_frames),
        "val_l1_mouth": total_l1_mouth / max(1, total_frames),
        "val_psnr_mouth": total_psnr_mouth / max(1, total_frames),
        "val_ssim_mouth": total_ssim_mouth / max(1, total_frames),
        "val_boundary_identity": total_boundary_identity / max(1, total_frames),
        "val_detail": total_detail / max(1, total_frames),
        "val_nose_source_l1": total_nose_source_l1 / max(1, total_frames),
        "val_audio_zero_delta": float(audio_zero_delta or 0.0),
        "val_audio_reverse_delta": float(audio_reverse_delta or 0.0),
        "val_sync_loss": (
            total_sync_loss / total_sync_sequences
            if total_sync_sequences > 0 else 0.0
        ),
    }

    print(
        f"[Validation Summary Epoch {epoch}] "
        f"L1 Full: {metrics['val_l1_full']:.3f} | "
        f"L1 Mouth: {metrics['val_l1_mouth']:.3f} | "
        f"Mouth PSNR: {metrics['val_psnr_mouth']:.2f} dB | "
        f"Mouth SSIM: {metrics['val_ssim_mouth']:.4f}"
    )

    return metrics


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description="Validate Lina lip-sync model")
    parser.add_argument("--checkpoint", type=str, required=True, help="Path to generator checkpoint (.pt)")
    parser.add_argument("--config", type=str, default="C:/Users/ACER/AndroidStudioProjects/Praktika/lina_training/config.yaml")
    parser.add_argument("--batch_size", type=int, default=4)
    args = parser.parse_args()

    with open(args.config, "r", encoding="utf-8") as f:
        cfg = yaml.safe_load(f)

    device = torch.device("cuda" if torch.cuda.is_available() else "cpu")
    generator = LinaGenerator(cfg).to(device)

    ckpt = torch.load(args.checkpoint, map_location=device)
    # Stage 1 stores the generator under ``generator_state_dict`` while
    # Stage 2 stores it under ``model_state``.  Accept both formats so the
    # same validation entry point can evaluate either training stage.
    state = ckpt.get(
        "generator_state_dict",
        ckpt.get("model_state", ckpt.get("state_dict", ckpt)),
    )
    generator.load_state_dict(state, strict=False)

    dataset_root = Path(cfg["dataset_root"])
    val_csv = Path(cfg.get("generator_csv_dir", dataset_root)) / "validation.csv"
    val_dataset = LinaDataset(val_csv, dataset_root, config=cfg, mode="validation")
    val_loader = DataLoader(val_dataset, batch_size=args.batch_size, shuffle=False, num_workers=0)

    out_dir = Path(cfg["output_dir"]) / "eval"
    run_validation(generator, val_loader, cfg, out_dir, epoch=0, device=device)
