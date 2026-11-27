"""
losses.py - Training loss functions for Lina lip-sync training.

Status & Evidence:
-------------------
EXPERIMENTAL LOSSES & WEIGHTS:
- ReconstructionLoss: Full-image L1 + extra weighted L1 on mouth region.
- PerceptualLoss: Multi-scale feature loss from frozen VGG-16.
- TemporalConsistencyLoss: Consecutive frame motion difference MSE.
- SyncLoss: Audio-visual cosine similarity via SyncNet (disabled by default until SyncNet is trained).
- GANLoss: Least Squares GAN (LSGAN) loss for PatchGAN discriminator.
"""

from pathlib import Path
from typing import Dict, Any, Optional
import torch
import torch.nn as nn
import torch.nn.functional as F
import torchvision.models as models

from model_discriminator import extract_mouth_crop
from model_syncnet import SyncNetModule


class SourcePreservationLoss(nn.Module):
    """Preserve the input crop everywhere except the editable lip band.

    Tama reconstructs a full crop, but its native-resolution source-detail
    branch keeps stable anatomy (especially the underside of the nose) from
    the current source frame. This is a training constraint only; it does not
    add a post-processing alpha mask at runtime.
    """

    def __init__(self, config: Optional[Dict[str, Any]] = None):
        super().__init__()
        cfg = config or {}
        size = int(cfg.get("image_size", 224))
        x0 = int(cfg.get("audio_edit_x0", 44))
        x1 = int(cfg.get("audio_edit_x1", 180))
        y0 = int(cfg.get("audio_edit_y0", 84))
        y1 = int(cfg.get("audio_edit_y1", 146))
        editable = torch.zeros((size, size), dtype=torch.float32)
        editable[max(0, y0):min(size, y1), max(0, x0):min(size, x1)] = 1.0
        self.register_buffer("outside", (1.0 - editable).view(1, 1, size, size))

    def forward(self, pred: torch.Tensor, source: torch.Tensor) -> torch.Tensor:
        outside = self.outside.to(dtype=pred.dtype)
        error = (pred - source).abs() / 255.0
        return (error * outside).sum() / (outside.sum() * pred.shape[0] * pred.shape[1]).clamp_min(1.0)


class AudioSpatialIsolationLoss(SourcePreservationLoss):
    """Audio may alter lips, never stable anatomy outside the editable band."""

    def forward(self, pred: torch.Tensor, alternate_audio_pred: torch.Tensor) -> torch.Tensor:
        outside = self.outside.to(dtype=pred.dtype)
        delta = (pred - alternate_audio_pred).abs() / 255.0
        return (delta * outside).sum() / (outside.sum() * pred.shape[0] * pred.shape[1]).clamp_min(1.0)


class LearnedMaskPreservationLoss(SourcePreservationLoss):
    """Keep the recovered source-detail gate open outside the lip band."""

    def forward(self, learned_mask: torch.Tensor) -> torch.Tensor:
        outside = self.outside.to(dtype=learned_mask.dtype)
        return (((1.0 - learned_mask).square()) * outside).sum() / outside.sum().clamp_min(1.0) / learned_mask.shape[0]


class ReconstructionLoss(nn.Module):
    """
    Combines full-frame L1 loss with higher-weighted lower-face/mouth L1 loss.
    """

    def __init__(self, config: Optional[Dict[str, Any]] = None):
        super().__init__()
        self.config = config or {}
        self.normalize_pixel_losses = bool(self.config.get("normalize_pixel_losses", False))

    def forward(
        self,
        pred: torch.Tensor,
        target: torch.Tensor,
    ) -> Dict[str, torch.Tensor]:
        """
        Args:
            pred: [B, 3, 224, 224] in [0, 255].
            target: [B, 3, 224, 224] in [0, 255].

        Returns:
            Dict containing 'l1_full' and 'l1_mouth'.
        """
        scale = 1.0 / 255.0 if self.normalize_pixel_losses else 1.0
        l1_full = F.l1_loss(pred, target) * scale

        # Extract mouth crops for focused supervision
        pred_mouth = extract_mouth_crop(pred, self.config, crop_size=64)
        target_mouth = extract_mouth_crop(target, self.config, crop_size=64)
        l1_mouth = F.l1_loss(pred_mouth, target_mouth) * scale

        return {
            "l1_full": l1_full,
            "l1_mouth": l1_mouth,
        }


class VGGPerceptualLoss(nn.Module):
    """
    Frozen VGG-16 perceptual feature loss.
    """

    def __init__(self):
        super().__init__()
        try:
            weights = models.VGG16_Weights.DEFAULT
            vgg = models.vgg16(weights=weights).features
        except Exception as exc:
            raise RuntimeError(
                "Pretrained VGG-16 weights are required for perceptual loss; "
                "refusing to train with random VGG weights. Download/cache the "
                "torchvision weights or set perceptual weight to 0."
            ) from exc

        self.slice1 = nn.Sequential()
        self.slice2 = nn.Sequential()
        self.slice3 = nn.Sequential()

        for x in range(4):  # relu1_2
            self.slice1.add_module(str(x), vgg[x])
        for x in range(4, 9):  # relu2_2
            self.slice2.add_module(str(x), vgg[x])
        for x in range(9, 16):  # relu3_3
            self.slice3.add_module(str(x), vgg[x])

        for param in self.parameters():
            param.requires_grad = False
        self.eval()

        # ImageNet normalization constants
        self.register_buffer("mean", torch.tensor([0.485, 0.456, 0.406]).view(1, 3, 1, 1))
        self.register_buffer("std", torch.tensor([0.229, 0.224, 0.225]).view(1, 3, 1, 1))

    def forward(self, pred: torch.Tensor, target: torch.Tensor) -> torch.Tensor:
        # Normalize from [0, 255] to [0, 1] then standardize
        pred_01 = pred / 255.0 if pred.max() > 1.5 else pred
        target_01 = target / 255.0 if target.max() > 1.5 else target

        pred_norm = (pred_01 - self.mean) / self.std
        target_norm = (target_01 - self.mean) / self.std

        h_pred = self.slice1(pred_norm)
        h_target = self.slice1(target_norm)
        loss = F.l1_loss(h_pred, h_target)

        h_pred = self.slice2(h_pred)
        h_target = self.slice2(h_target)
        loss += F.l1_loss(h_pred, h_target)

        h_pred = self.slice3(h_pred)
        h_target = self.slice3(h_target)
        loss += F.l1_loss(h_pred, h_target)

        return loss


class TemporalConsistencyLoss(nn.Module):
    """
    Enforces temporal smoothness across consecutive video frames.
    Computes MSE on frame-to-frame inter-frame differences.
    """

    def __init__(self, config: Optional[Dict[str, Any]] = None):
        super().__init__()
        self.config = config or {}
        self.normalize_pixel_losses = bool(self.config.get("normalize_pixel_losses", False))

    def forward(self, pred_seq: torch.Tensor, target_seq: torch.Tensor) -> torch.Tensor:
        """
        Args:
            pred_seq: [B, T, 3, H, W]
            target_seq: [B, T, 3, H, W]
        """
        if pred_seq.dim() != 5 or pred_seq.shape[1] < 2:
            return torch.tensor(0.0, device=pred_seq.device)

        b, t = pred_seq.shape[:2]
        pred_mouth = extract_mouth_crop(
            pred_seq.reshape(b * t, *pred_seq.shape[2:]),
            self.config,
            crop_size=64,
        ).reshape(b, t, 3, 64, 64)
        target_mouth = extract_mouth_crop(
            target_seq.reshape(b * t, *target_seq.shape[2:]),
            self.config,
            crop_size=64,
        ).reshape(b, t, 3, 64, 64)

        scale = 1.0 / 255.0 if self.normalize_pixel_losses else 1.0
        pred_diff = (pred_mouth[:, 1:] - pred_mouth[:, :-1]) * scale
        target_diff = (target_mouth[:, 1:] - target_mouth[:, :-1]) * scale
        return F.mse_loss(pred_diff, target_diff)


class BoundaryIdentityLoss(nn.Module):
    """Keep the generated crop perimeter identical to the runtime input crop.

    Tama pastes the complete generated square directly into the source frame.
    Consequently the model, rather than an external alpha mask, must make the
    outer ring continuous with the source image.  The cosine ramp gives the
    strongest supervision at the edge without freezing the beard/chin region.
    """

    def __init__(self, config: Optional[Dict[str, Any]] = None):
        super().__init__()
        cfg = config or {}
        self.config = cfg
        size = int(cfg.get("image_size", 224))
        width = max(1, int(cfg.get("boundary_loss_width", 24)))
        yy, xx = torch.meshgrid(torch.arange(size), torch.arange(size), indexing="ij")
        distance = torch.minimum(torch.minimum(xx, yy), torch.minimum(size - 1 - xx, size - 1 - yy)).float()
        ramp = 0.5 * (1.0 + torch.cos(torch.pi * torch.clamp(distance / float(width), 0.0, 1.0)))
        ramp[distance >= width] = 0.0
        self.register_buffer("weight", ramp.view(1, 1, size, size))

    def forward(self, pred: torch.Tensor, source: torch.Tensor) -> torch.Tensor:
        weight = self.weight.to(dtype=pred.dtype)
        error = (pred - source).abs() / 255.0
        return (error * weight).sum() / (weight.sum() * pred.shape[1] * pred.shape[0]).clamp_min(1.0)


class DetailPreservationLoss(nn.Module):
    """Match edges and explicitly penalize missing target sharpness.

    A symmetric L1 gradient loss can reduce its value by softening an already
    weak edge. ``deficit`` only activates where the prediction's gradient or
    Laplacian magnitude is below the target, so blur is never rewarded.
    """

    def __init__(self, config: Optional[Dict[str, Any]] = None):
        super().__init__()
        cfg = config or {}
        self.config = cfg
        self.match_weight = float(cfg.get("detail_match_weight", 1.0))
        self.deficit_weight = float(cfg.get("detail_deficit_weight", 0.0))
        self.mouth_focus_weight = float(cfg.get("detail_mouth_focus_weight", 0.0))
        sobel_x = torch.tensor([[-1., 0., 1.], [-2., 0., 2.], [-1., 0., 1.]]) / 8.0
        sobel_y = sobel_x.t()
        laplace = torch.tensor([[0., 1., 0.], [1., -4., 1.], [0., 1., 0.]]) / 4.0
        self.register_buffer("sobel_x", sobel_x.view(1, 1, 3, 3))
        self.register_buffer("sobel_y", sobel_y.view(1, 1, 3, 3))
        self.register_buffer("laplace", laplace.view(1, 1, 3, 3))

    @staticmethod
    def _filter(image: torch.Tensor, kernel: torch.Tensor) -> torch.Tensor:
        channels = image.shape[1]
        return F.conv2d(image, kernel.expand(channels, 1, 3, 3), padding=1, groups=channels)

    def _detail_terms(self, pred: torch.Tensor, target: torch.Tensor) -> torch.Tensor:
        px = self._filter(pred, self.sobel_x)
        py = self._filter(pred, self.sobel_y)
        tx = self._filter(target, self.sobel_x)
        ty = self._filter(target, self.sobel_y)
        pl = self._filter(pred, self.laplace)
        tl = self._filter(target, self.laplace)

        match = F.l1_loss(px, tx) + F.l1_loss(py, ty) + F.l1_loss(pl, tl)
        pred_magnitude = torch.sqrt(px.square() + py.square() + 1e-8)
        target_magnitude = torch.sqrt(tx.square() + ty.square() + 1e-8)
        gradient_deficit = F.relu(target_magnitude - pred_magnitude).mean()
        laplace_deficit = F.relu(tl.abs() - pl.abs()).mean()
        return (
            self.match_weight * match
            + self.deficit_weight * (gradient_deficit + laplace_deficit)
        )

    def forward(self, pred: torch.Tensor, target: torch.Tensor) -> torch.Tensor:
        pred_01 = pred / 255.0
        target_01 = target / 255.0
        loss = self._detail_terms(pred_01, target_01)
        if self.mouth_focus_weight > 0:
            pred_mouth = extract_mouth_crop(pred_01, self.config, crop_size=64)
            target_mouth = extract_mouth_crop(target_01, self.config, crop_size=64)
            loss = loss + self.mouth_focus_weight * self._detail_terms(
                pred_mouth, target_mouth
            )
        return loss


class AudioContrastiveLoss(nn.Module):
    """Require matched audio to reconstruct the mouth better than mismatched audio."""

    def __init__(self, margin: float = 1.0):
        super().__init__()
        self.margin = float(margin)

    def forward(
        self,
        correct_pred: torch.Tensor,
        wrong_audio_pred: torch.Tensor,
        target: torch.Tensor,
        config: Dict[str, Any],
    ) -> torch.Tensor:
        correct_mouth = extract_mouth_crop(correct_pred, config, crop_size=64)
        wrong_mouth = extract_mouth_crop(wrong_audio_pred, config, crop_size=64)
        target_mouth = extract_mouth_crop(target, config, crop_size=64)
        scale = 1.0 / 255.0 if bool(config.get("normalize_pixel_losses", False)) else 1.0
        correct_error = (correct_mouth - target_mouth).abs().flatten(1).mean(1) * scale
        wrong_error = (wrong_mouth - target_mouth).abs().flatten(1).mean(1) * scale
        return F.relu(self.margin + correct_error - wrong_error).mean()


class LSGANLoss(nn.Module):
    """
    Least Squares GAN loss.
    D loss = 0.5 * [(D(real) - 1)^2 + D(fake)^2]
    G loss = (D(fake) - 1)^2
    """

    def __init__(self):
        super().__init__()

    def discriminator_loss(self, d_real: torch.Tensor, d_fake: torch.Tensor) -> torch.Tensor:
        loss_real = torch.mean((d_real - 1.0) ** 2)
        loss_fake = torch.mean(d_fake ** 2)
        return 0.5 * (loss_real + loss_fake)

    def generator_loss(self, d_fake: torch.Tensor) -> torch.Tensor:
        return torch.mean((d_fake - 1.0) ** 2)


class LinaLossManager:
    """
    Orchestrates all loss calculations according to stage and configuration weights.
    """

    def __init__(
        self,
        config: Dict[str, Any],
        stage: int = 1,
        syncnet: Optional[SyncNetModule] = None,
        device: torch.device = torch.device("cpu"),
    ):
        self.config = config
        self.stage = stage
        self.device = device
        self.use_sync_loss = bool(config.get("use_sync_loss", False))

        # Keep a private copy so per-epoch curricula can adjust effective
        # weights without mutating the configuration saved in checkpoints.
        self.weights = dict(config.get("loss_weights" if stage == 1 else "loss_weights_stage2", {}))

        self.rec_loss = ReconstructionLoss(config).to(device)
        self.perceptual_loss = VGGPerceptualLoss().to(device)
        self.temporal_loss = TemporalConsistencyLoss(config).to(device)
        self.boundary_loss = BoundaryIdentityLoss(config).to(device)
        self.source_preservation_loss = SourcePreservationLoss(config).to(device)
        self.audio_isolation_loss = AudioSpatialIsolationLoss(config).to(device)
        self.learned_mask_preservation_loss = LearnedMaskPreservationLoss(config).to(device)
        self.detail_loss = DetailPreservationLoss(config).to(device)
        self.audio_contrastive_loss = AudioContrastiveLoss(
            margin=float(config.get("audio_contrastive_margin", 1.0))
        ).to(device)
        self.gan_loss = LSGANLoss().to(device)

        self.syncnet = syncnet
        if self.use_sync_loss and self.syncnet is None:
            raise ValueError("use_sync_loss=True requires a trained, frozen SyncNet")

    def compute_generator_losses(
        self,
        pred_image: torch.Tensor,
        target_image: torch.Tensor,
        audio_context: torch.Tensor,
        source_image: Optional[torch.Tensor] = None,
        d_fake_logits: Optional[torch.Tensor] = None,
        pred_seq: Optional[torch.Tensor] = None,
        target_seq: Optional[torch.Tensor] = None,
        audio_seq: Optional[torch.Tensor] = None,
        wrong_audio_pred: Optional[torch.Tensor] = None,
        learned_mask: Optional[torch.Tensor] = None,
    ) -> Dict[str, torch.Tensor]:
        """Computes all generator loss terms and weighted total loss."""
        losses = {}

        # 1. Reconstruction loss
        rec = self.rec_loss(pred_image, target_image)
        w_l1 = float(self.weights.get("l1", 10.0))
        w_mouth = float(self.weights.get("l1_mouth", 20.0))
        losses["l1_full"] = rec["l1_full"]
        losses["l1_mouth"] = rec["l1_mouth"]
        total_loss = w_l1 * rec["l1_full"] + w_mouth * rec["l1_mouth"]

        # Preserve only the outer crop ring. The full beard/chin interior is
        # still generated and remains free to move with speech and head pose.
        w_boundary = float(self.weights.get("boundary_identity", 0.0))
        if w_boundary > 0:
            if source_image is None:
                raise ValueError("boundary_identity loss requires source_image")
            loss_boundary = self.boundary_loss(pred_image, source_image)
            losses["boundary_identity"] = loss_boundary
            total_loss += w_boundary * loss_boundary
        else:
            losses["boundary_identity"] = torch.tensor(0.0, device=pred_image.device)

        # L1/VGG alone favor averaged textures. Explicit spatial derivatives
        # retain high-frequency beard, skin and lip edges across the full crop.
        w_detail = float(self.weights.get("detail", 0.0))
        if w_detail > 0:
            loss_detail = self.detail_loss(pred_image, target_image)
            losses["detail"] = loss_detail
            total_loss += w_detail * loss_detail
        else:
            losses["detail"] = torch.tensor(0.0, device=pred_image.device)

        # 2. Perceptual loss
        w_vgg = float(self.weights.get("perceptual", 1.0))
        if w_vgg > 0:
            # Reconstruction, temporal and sync losses still see every frame.
            # Perceptual features are expensive and adjacent frames are nearly
            # identical, so evaluate the center frame of each real sequence.
            if pred_seq is not None and target_seq is not None:
                center = pred_seq.shape[1] // 2
                perceptual_pred = pred_seq[:, center]
                perceptual_target = target_seq[:, center]
            else:
                perceptual_pred = pred_image
                perceptual_target = target_image
            loss_vgg = self.perceptual_loss(perceptual_pred, perceptual_target)
            losses["perceptual"] = loss_vgg
            total_loss += w_vgg * loss_vgg

        # 3. Temporal consistency loss
        w_temp = float(self.weights.get("temporal", 1.0))
        if w_temp > 0 and pred_seq is not None and target_seq is not None:
            loss_temp = self.temporal_loss(pred_seq, target_seq)
            losses["temporal"] = loss_temp
            total_loss += w_temp * loss_temp

        # 4. Sync loss (optional, requires trained SyncNet)
        w_sync = float(self.weights.get("sync", 0.0))
        if self.use_sync_loss and w_sync > 0 and self.syncnet is not None:
            if pred_seq is None or pred_seq.shape[1] != self.syncnet.num_frames:
                raise ValueError(
                    f"Sync loss requires pred_seq [B,{self.syncnet.num_frames},3,H,W]"
                )
            b, t = pred_seq.shape[:2]
            mouths = extract_mouth_crop(
                pred_seq.reshape(b * t, *pred_seq.shape[2:]), self.config, crop_size=64
            ).reshape(b, t, 3, 64, 64)
            if audio_seq is None:
                audio_seq = audio_context.reshape(b, t, *audio_context.shape[1:])
            center_audio = audio_seq[:, t // 2]
            loss_sync = self.syncnet.compute_sync_loss(mouths, center_audio)
            losses["sync"] = loss_sync
            total_loss += w_sync * loss_sync
        else:
            losses["sync"] = torch.tensor(0.0, device=pred_image.device)

        # 5. Audio contrastive ranking. A mismatched audio context must produce a
        # mouth farther from this frame's target than the correctly matched audio.
        w_audio = float(self.weights.get("audio_contrastive", 0.0))
        if w_audio > 0 and wrong_audio_pred is not None:
            loss_audio = self.audio_contrastive_loss(
                pred_image, wrong_audio_pred, target_image, self.config
            )
            losses["audio_contrastive"] = loss_audio
            total_loss += w_audio * loss_audio
        else:
            losses["audio_contrastive"] = torch.tensor(0.0, device=pred_image.device)

        # Preserve nose, cheeks and upper face from the current source frame.
        # This makes the reconstructed source-detail branch behave like Tama's
        # learned spatial gate rather than letting audio repaint the whole crop.
        w_source = float(self.weights.get("source_preservation", 0.0))
        if w_source > 0:
            if source_image is None:
                raise ValueError("source_preservation loss requires source_image")
            loss_source = self.source_preservation_loss(pred_image, source_image)
            losses["source_preservation"] = loss_source
            total_loss += w_source * loss_source
        else:
            losses["source_preservation"] = torch.tensor(0.0, device=pred_image.device)

        # Contrastive audio is already computed for mouth sync. Reuse it to
        # prohibit its effect above/beside the lips without a third forward pass.
        w_isolation = float(self.weights.get("audio_isolation", 0.0))
        if w_isolation > 0 and wrong_audio_pred is not None:
            loss_isolation = self.audio_isolation_loss(pred_image, wrong_audio_pred)
            losses["audio_isolation"] = loss_isolation
            total_loss += w_isolation * loss_isolation
        else:
            losses["audio_isolation"] = torch.tensor(0.0, device=pred_image.device)

        w_mask = float(self.weights.get("learned_mask_preservation", 0.0))
        if w_mask > 0:
            if learned_mask is None:
                raise ValueError("learned_mask_preservation requires learned_mask")
            loss_mask = self.learned_mask_preservation_loss(learned_mask)
            losses["learned_mask_preservation"] = loss_mask
            total_loss += w_mask * loss_mask
        else:
            losses["learned_mask_preservation"] = torch.tensor(0.0, device=pred_image.device)

        # 6. GAN loss (Stage 2)
        w_gan = float(self.weights.get("gan", 0.0))
        if self.stage == 2 and w_gan > 0 and d_fake_logits is not None:
            loss_gan_g = self.gan_loss.generator_loss(d_fake_logits)
            losses["gan_g"] = loss_gan_g
            total_loss += w_gan * loss_gan_g

        losses["total_g"] = total_loss
        return losses

    def compute_discriminator_loss(
        self,
        d_real_logits: torch.Tensor,
        d_fake_logits: torch.Tensor,
    ) -> torch.Tensor:
        """Computes LSGAN discriminator loss."""
        return self.gan_loss.discriminator_loss(d_real_logits, d_fake_logits)


# ---------------------------------------------------------------------------
# TotalLoss — convenience wrapper matching smoke_test / train_stage*.py API
# ---------------------------------------------------------------------------

class TotalLoss(nn.Module):
    """
    Convenience wrapper around LinaLossManager.

    Usage:
        loss_fn = TotalLoss(cfg, device=device)
        losses  = loss_fn(generated, target, masked, audio_context,
                          loss_gan_G=gan_loss_tensor, mode="stage2")

    🧪 EXPERIMENTAL — weights in config.yaml under loss_weights / loss_weights_stage2.
    """

    def __init__(self, cfg: Dict[str, Any], device: torch.device = torch.device("cpu")):
        super().__init__()
        self.cfg = cfg
        self.device = device
        syncnet = None
        if cfg.get("use_sync_loss", False):
            checkpoint = cfg.get("syncnet_checkpoint")
            if not checkpoint or not Path(checkpoint).exists():
                raise FileNotFoundError(
                    f"A trained syncnet_checkpoint is required, received: {checkpoint}"
                )
            syncnet = SyncNetModule(
                checkpoint_path=checkpoint,
                num_frames=int(cfg.get("syncnet_visual_frames", 5)),
            ).to(device)
        self._mgr_s1 = LinaLossManager(cfg, stage=1, syncnet=syncnet, device=device)
        self._mgr_s2 = LinaLossManager(cfg, stage=2, syncnet=syncnet, device=device)
        # Expose gan_loss so train_stage2.py can call loss_fn.gan_loss.discriminator_loss(...)
        self.gan_loss = self._mgr_s1.gan_loss

    def forward(
        self,
        generated: torch.Tensor,
        target: torch.Tensor,
        masked: torch.Tensor,
        audio_context: torch.Tensor,
        loss_gan_G: Optional[torch.Tensor] = None,
        mode: str = "stage1",
        pred_seq: Optional[torch.Tensor] = None,
        target_seq: Optional[torch.Tensor] = None,
        audio_seq: Optional[torch.Tensor] = None,
        wrong_audio_pred: Optional[torch.Tensor] = None,
        learned_mask: Optional[torch.Tensor] = None,
    ) -> Dict[str, torch.Tensor]:
        mgr = self._mgr_s1 if mode == "stage1" else self._mgr_s2

        raw = mgr.compute_generator_losses(
            pred_image=generated,
            target_image=target,
            audio_context=audio_context,
            source_image=masked,
            d_fake_logits=loss_gan_G,
            pred_seq=pred_seq,
            target_seq=target_seq,
            audio_seq=audio_seq,
            wrong_audio_pred=wrong_audio_pred,
            learned_mask=learned_mask,
        )

        out = dict(raw)
        if "total_g" in out:
            out["total"] = out.pop("total_g")

        # Add pre-computed GAN loss to total if not already counted inside manager
        if loss_gan_G is not None and mode == "stage2" and "gan_g" not in out:
            w_gan = float(self.cfg.get("loss_weights_stage2", {}).get("gan", 0.1))
            out["gan_g"] = loss_gan_G
            out["total"] = out.get("total", torch.tensor(0.0, device=generated.device)) + w_gan * loss_gan_G

        if "total" not in out:
            tensors = [v for v in out.values() if isinstance(v, torch.Tensor) and v.requires_grad]
            out["total"] = sum(tensors) if tensors else torch.tensor(0.0, device=generated.device)

        out["recon"] = out.get("l1_full", torch.tensor(0.0, device=generated.device))
        return out
