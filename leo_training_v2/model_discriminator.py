"""
model_discriminator.py - PatchGAN Discriminator operating on mouth crops.

Status & Evidence:
-------------------
EXPERIMENTAL:
- Unconditional mouth-region PatchGAN discriminator.
- Operates on cropped mouth region [B, 3, 64, 64].
- Discriminated patches evaluate sharpness and realism of lip textures and teeth.
- Uses spectral normalization on convolution layers for training stability.
"""

from typing import Dict, Any, Optional
import torch
import torch.nn as nn
import torch.nn.functional as F

try:
    from torch.nn.utils.parametrizations import spectral_norm
except ImportError:
    from torch.nn.utils import spectral_norm


def extract_mouth_crop(
    image: torch.Tensor,
    config: Optional[Dict[str, Any]] = None,
    crop_size: int = 64,
) -> torch.Tensor:
    """
    Extracts the lower-face/mouth crop from a batch of images [B, 3, 224, 224].

    Args:
        image: [B, 3, H, W] float32 image tensor.
        config: Optional configuration dictionary with center and extent ratios.
        crop_size: Output spatial resolution (default 64x64).

    Returns:
        torch.Tensor shape [B, 3, crop_size, crop_size].
    """
    cfg = config or {}
    _, _, H, W = image.shape
    # New-character configs store explicit mouth coordinates in the model's
    # native pixel space.  The old implementation scaled those native 128px
    # values by 128/224 a second time.  For Stella that converted x=23..105
    # into x=13..60, so every mouth-related loss supervised almost exclusively
    # the left half of the face.  Keep legacy 224-space defaults compatible,
    # but never rescale explicitly native coordinates.
    coordinate_space = str(cfg.get("mouth_crop_coordinate_space", "auto")).lower()
    has_explicit_box = all(
        key in cfg
        for key in ("mouth_crop_x0", "mouth_crop_y0", "mouth_crop_x1", "mouth_crop_y1")
    )
    configured_size = int(cfg.get("image_size", 224))
    use_native = coordinate_space == "native" or (
        coordinate_space == "auto"
        and has_explicit_box
        and configured_size == H
        and configured_size == W
    )
    if coordinate_space not in {"auto", "native", "reference_224"}:
        raise ValueError(f"Unknown mouth_crop_coordinate_space={coordinate_space!r}")
    scale_x = 1.0 if use_native else W / 224.0
    scale_y = 1.0 if use_native else H / 224.0
    # The generation mask needs extra context for seamless compositing.  Loss,
    # SyncNet and PatchGAN must inspect the tighter lip box instead of learning
    # mostly static nose, beard and chin pixels.
    xmin = max(0, int(round(float(cfg.get("mouth_crop_x0", cfg.get("mask_x0", 40))) * scale_x)))
    xmax = min(W, int(round(float(cfg.get("mouth_crop_x1", cfg.get("mask_x1", 184))) * scale_x)))
    ymin = max(0, int(round(float(cfg.get("mouth_crop_y0", cfg.get("mask_y0", 34))) * scale_y)))
    ymax = min(H, int(round(float(cfg.get("mouth_crop_y1", cfg.get("mask_y1", 126))) * scale_y)))

    cropped = image[:, :, ymin:ymax, xmin:xmax]
    if cropped.shape[-2] != crop_size or cropped.shape[-1] != crop_size:
        cropped = F.interpolate(
            cropped,
            size=(crop_size, crop_size),
            mode="bilinear",
            align_corners=False,
        )
    return cropped


class MouthPatchGAN(nn.Module):
    """
    Unconditional PatchGAN discriminator operating on mouth crops.

    Architecture:
        - 4 Conv layers with Spectral Normalization and LeakyReLU activations.
        - Output: single-channel patch map indicating real/fake realism per patch.
    """

    def __init__(self, cfg_or_base_channels=64, in_channels: int = 3):
        super().__init__()
        # Accept either a config dict or a plain int for base_channels
        if isinstance(cfg_or_base_channels, dict):
            c = int(cfg_or_base_channels.get("discriminator_base_channels", 64))
        else:
            c = int(cfg_or_base_channels)

        self.net = nn.Sequential(
            # Layer 1: 64x64 -> 32x32
            spectral_norm(nn.Conv2d(in_channels, c, kernel_size=4, stride=2, padding=1)),
            nn.LeakyReLU(0.2, inplace=True),

            # Layer 2: 32x32 -> 16x16
            spectral_norm(nn.Conv2d(c, c * 2, kernel_size=4, stride=2, padding=1)),
            nn.BatchNorm2d(c * 2),
            nn.LeakyReLU(0.2, inplace=True),

            # Layer 3: 16x16 -> 8x8
            spectral_norm(nn.Conv2d(c * 2, c * 4, kernel_size=4, stride=2, padding=1)),
            nn.BatchNorm2d(c * 4),
            nn.LeakyReLU(0.2, inplace=True),

            # Layer 4: 8x8 -> 7x7
            spectral_norm(nn.Conv2d(c * 4, c * 8, kernel_size=4, stride=1, padding=1)),
            nn.BatchNorm2d(c * 8),
            nn.LeakyReLU(0.2, inplace=True),

            # Output layer: 7x7 -> 6x6 patch map
            spectral_norm(nn.Conv2d(c * 8, 1, kernel_size=4, stride=1, padding=1)),
        )

    def forward(self, mouth_crop: torch.Tensor) -> torch.Tensor:
        """
        Forward pass.
        Args:
            mouth_crop: [B, 3, 64, 64] float32.
        Returns:
            patch_scores: [B, 1, H_out, W_out] logits.
        """
        # Normalize 0..255 to [-1, 1] if needed
        if mouth_crop.max() > 1.5:
            x = (mouth_crop / 127.5) - 1.0
        else:
            x = (mouth_crop * 2.0) - 1.0
        return self.net(x)
