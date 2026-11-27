"""
model_generator.py - LinaGenerator neural network architecture.

Status & Evidence:
-------------------
CONFIRMED FROM TFLITE (lipsync_model_tama_207e80img224fp32.tflite):
- Input 0: [1, 3, 224, 224] float32 in range [0, 255], RGB format, NCHW layout.
- Input 1: [1, 16, 512] float32 audio context embeddings.
- Output: [1, 3, 224, 224] float32 in range [0, 255].
- Internal normalization: divides input image by 255.0 internally.
- Audio projection: Linear 512->16 per timestep -> Conv1D temporal -> Reshape [B, 256, 4, 4].
- Downsampling progression: 224 -> 112 -> 56 -> 28 -> 14 -> 7 -> 4.
- Bottleneck audio-visual concatenation: [B, 512, 4, 4].
- Upsampling decoder: 4 -> 7 -> 14 -> 28 -> 56 -> 112 -> 224 with skip connections.
- A learned mask is predicted from the 56x56 decoder feature, resized to
  224x224, and applied to the original full-resolution crop.
- The masked 224x224 source passes through a lightweight full-resolution
  detail branch and is concatenated into the last decoder block.
- Baked-in feathering mask: constant buffer ensuring smooth perimeter blending.

RECONSTRUCTED APPROXIMATION:
- Exact internal layer block topology (MobileNet depthwise-separable convs + residual blocks).
- Attention gating head combination with soft boundary feathering.
"""

from typing import Tuple, Dict, Any, Optional
import torch
import torch.nn as nn
import torch.nn.functional as F
from mask_utils import create_lower_face_mask


class DepthwiseSeparableConv(nn.Module):
    """Mobile depthwise separable 2D convolution with BatchNorm and ReLU."""

    def __init__(self, in_channels: int, out_channels: int, stride: int = 1):
        super().__init__()
        self.dw = nn.Conv2d(
            in_channels,
            in_channels,
            kernel_size=3,
            stride=stride,
            padding=1,
            groups=in_channels,
            bias=False,
        )
        self.pw = nn.Conv2d(in_channels, out_channels, kernel_size=1, bias=False)
        self.bn = nn.BatchNorm2d(out_channels)
        self.act = nn.ReLU(inplace=True)

    def forward(self, x: torch.Tensor) -> torch.Tensor:
        return self.act(self.bn(self.pw(self.dw(x))))


class ResidualBlock(nn.Module):
    """Residual convolutional block with BatchNorm."""

    def __init__(self, channels: int):
        super().__init__()
        self.conv1 = nn.Conv2d(channels, channels, kernel_size=3, padding=1, bias=False)
        self.bn1 = nn.BatchNorm2d(channels)
        self.conv2 = nn.Conv2d(channels, channels, kernel_size=3, padding=1, bias=False)
        self.bn2 = nn.BatchNorm2d(channels)
        self.act = nn.ReLU(inplace=True)

    def forward(self, x: torch.Tensor) -> torch.Tensor:
        res = self.act(self.bn1(self.conv1(x)))
        res = self.bn2(self.conv2(res))
        return self.act(x + res)


class AudioProjection(nn.Module):
    """
    Audio branch projection module.
    CONFIRMED FROM TFLITE:
    Projects [B, 16, 512] -> [B, 256, 4, 4] audio spatial feature map.
    """

    def __init__(self, in_features: int = 512, inner_dim: int = 16, out_channels: int = 256):
        super().__init__()
        self.fc = nn.Linear(in_features, inner_dim)
        self.bn = nn.BatchNorm1d(inner_dim)
        self.relu = nn.ReLU(inplace=True)
        self.tcn = nn.Conv1d(inner_dim, out_channels, kernel_size=3, padding=1)
        self.out_channels = out_channels

    def forward(self, audio: torch.Tensor) -> torch.Tensor:
        # audio: [B, 16, 512]
        B, T, D = audio.shape
        # Step 1: FC per timestep [B, 16, 16]
        h = self.fc(audio)
        # Step 2: Permute for BatchNorm1d: (B, C, L) = [B, 16, 16]
        h = h.permute(0, 2, 1)
        h = self.relu(self.bn(h))
        # Step 3: Temporal Conv1D: [B, 256, 16]
        h = self.tcn(h)
        if T != 16:
            raise ValueError(f"AudioProjection requires exactly 16 time steps, received {T}")
        # Preserve all 16 ordered time steps. The previous implementation averaged
        # this axis and repeated one vector, making reversed/shifted audio almost
        # indistinguishable. 16 temporal positions map directly to the 4x4 fusion map.
        h = h.contiguous().reshape(B, self.out_channels, 4, 4)
        return h


class LinaEncoder(nn.Module):
    """
    Image encoder module.
    CONFIRMED PROGRESSION:
    Input [B, 3, 224, 224] -> /255 -> 224->112->56->28->14->7->4px.
    Produces bottleneck [B, 256, 4, 4] and skip connections.
    """

    def __init__(self, base_channels: int = 64):
        super().__init__()
        self.enc0 = nn.Sequential(
            nn.Conv2d(3, 32, kernel_size=3, stride=2, padding=1, bias=False),  # 224->112
            nn.BatchNorm2d(32),
            nn.ReLU(inplace=True),
            ResidualBlock(32),
        )
        self.enc1 = nn.Sequential(
            DepthwiseSeparableConv(32, 64, stride=2),  # 112->56
            ResidualBlock(64),
        )
        self.enc2 = nn.Sequential(
            DepthwiseSeparableConv(64, 128, stride=2),  # 56->28
            ResidualBlock(128),
        )
        self.enc3 = nn.Sequential(
            DepthwiseSeparableConv(128, 256, stride=2),  # 28->14
            ResidualBlock(256),
        )
        self.enc4 = nn.Sequential(
            DepthwiseSeparableConv(256, 256, stride=2),  # 14->7
            ResidualBlock(256),
        )
        self.bn_layer = nn.Sequential(
            DepthwiseSeparableConv(256, 256, stride=2),  # 7->4
            ResidualBlock(256),
        )

    def forward(self, x: torch.Tensor) -> Tuple[torch.Tensor, Tuple[torch.Tensor, ...]]:
        # Input in [0, 255] -> normalized to [0, 1]
        x_norm = x / 255.0
        s0 = self.enc0(x_norm)    # [B, 32, 112, 112]
        s1 = self.enc1(s0)        # [B, 64, 56, 56]
        s2 = self.enc2(s1)        # [B, 128, 28, 28]
        s3 = self.enc3(s2)        # [B, 256, 14, 14]
        s4 = self.enc4(s3)        # [B, 256, 7, 7]
        bn = self.bn_layer(s4)    # [B, 256, 4, 4]
        return bn, (s0, s1, s2, s3, s4)


class LinaDecoder(nn.Module):
    """
    Decoder module with skip connections and attention gating.
    CONFIRMED PROGRESSION:
    Bottleneck concat [B, 512, 4, 4] -> upsamples 4->7->14->28->56->112->224.
    """

    def __init__(self, base_channels: int = 64):
        super().__init__()
        # Recovered from the Tama graph: the learned mask is predicted from the
        # audio-conditioned decoder feature at 56x56, not from the bottleneck.
        self.mask_head = nn.Sequential(
            nn.Conv2d(32, 16, kernel_size=3, padding=1),
            nn.ReLU(inplace=True),
            nn.Conv2d(16, 1, kernel_size=1),
            nn.Sigmoid(),
        )

        # Tama keeps a source-detail path at the native 224x224 resolution.
        # This prevents beard, skin and lip-edge texture from being destroyed
        # by the 224->112 encoder downsample.
        self.source_detail = nn.Sequential(
            nn.Conv2d(3, 6, kernel_size=1),
            nn.ReLU(inplace=True),
            nn.Conv2d(6, 6, kernel_size=3, padding=1, groups=6),
            nn.ReLU(inplace=True),
            nn.Conv2d(6, 8, kernel_size=1),
            nn.ReLU(inplace=True),
        )

        # Upsampling stages
        self.up0 = nn.Sequential(
            nn.Conv2d(512, 256, kernel_size=3, padding=1, bias=False),
            nn.BatchNorm2d(256),
            nn.ReLU(inplace=True),
            ResidualBlock(256),
        )
        self.up1 = nn.Sequential(
            nn.Conv2d(256 + 256, 256, kernel_size=3, padding=1, bias=False),  # skip s4
            nn.BatchNorm2d(256),
            nn.ReLU(inplace=True),
        )
        self.up2 = nn.Sequential(
            nn.Conv2d(256 + 256, 128, kernel_size=3, padding=1, bias=False),  # skip s3
            nn.BatchNorm2d(128),
            nn.ReLU(inplace=True),
        )
        self.up3 = nn.Sequential(
            nn.Conv2d(128 + 128, 64, kernel_size=3, padding=1, bias=False),   # skip s2
            nn.BatchNorm2d(64),
            nn.ReLU(inplace=True),
        )
        self.up4 = nn.Sequential(
            nn.Conv2d(64 + 64, 32, kernel_size=3, padding=1, bias=False),     # skip s1
            nn.BatchNorm2d(32),
            nn.ReLU(inplace=True),
        )
        self.up5 = nn.Sequential(
            nn.Conv2d(32 + 32, 32, kernel_size=3, padding=1, bias=False),     # skip s0
            nn.BatchNorm2d(32),
            nn.ReLU(inplace=True),
        )
        # Decoder 32 channels + native-resolution source detail 8 channels.
        self.output_fusion = nn.Sequential(
            DepthwiseSeparableConv(40, 16),
            ResidualBlock(16),
            DepthwiseSeparableConv(16, 8),
        )
        self.out_conv = nn.Sequential(
            nn.Conv2d(8, 3, kernel_size=1),
            nn.Sigmoid(),
        )

    @staticmethod
    def _upsample_cat(x: torch.Tensor, skip: torch.Tensor) -> torch.Tensor:
        x_up = F.interpolate(x, size=skip.shape[2:], mode="bilinear", align_corners=False)
        return torch.cat([x_up, skip], dim=1)

    def forward(
        self,
        bn: torch.Tensor,
        audio_feat: torch.Tensor,
        skips: Tuple[torch.Tensor, ...],
        source_01: torch.Tensor,
    ) -> Tuple[torch.Tensor, torch.Tensor]:
        s0, s1, s2, s3, s4 = skips
        fused = torch.cat([bn, audio_feat], dim=1)  # [B, 512, 4, 4]

        x = self.up0(fused)
        x = self.up1(self._upsample_cat(x, s4))
        x = self.up2(self._upsample_cat(x, s3))
        x = self.up3(self._upsample_cat(x, s2))
        x = self.up4(self._upsample_cat(x, s1))

        # At this point x is [B,32,56,56], matching Tama's mask-head tap.
        mask_low = self.mask_head(x)
        learned_mask = F.interpolate(
            mask_low, size=source_01.shape[2:], mode="bilinear", align_corners=False
        )
        source_detail = self.source_detail(source_01 * learned_mask)

        x = self.up5(self._upsample_cat(x, s0))

        x_224 = F.interpolate(x, size=(224, 224), mode="bilinear", align_corners=False)
        x_224 = self.output_fusion(torch.cat([x_224, source_detail], dim=1))
        raw_rgb = self.out_conv(x_224)  # [B, 3, 224, 224] in [0, 1]

        return raw_rgb, learned_mask


class CompactMobileResidual(nn.Module):
    """Two depthwise-separable layers with a residual connection.

    The reference 224px TFLite graph contains 26 genuine
    ``DEPTHWISE_CONV_2D`` operators.  Keeping these as native grouped
    convolutions is important both for the parameter budget and for the
    Android GPU delegate.
    """

    def __init__(self, channels: int):
        super().__init__()
        self.block = nn.Sequential(
            DepthwiseSeparableConv(channels, channels),
            DepthwiseSeparableConv(channels, channels),
        )

    def forward(self, x: torch.Tensor) -> torch.Tensor:
        return F.relu(x + self.block(x), inplace=True)


class TamaCompactEncoder(nn.Module):
    """Compact image encoder reconstructed from the reference graph profile.

    Channel widths are chosen to keep the FP32 model near Tama's 8.10 MB
    artifact while preserving its confirmed spatial progression.
    """

    def __init__(
        self, image_size: int = 224, config: Optional[Dict[str, Any]] = None
    ):
        super().__init__()
        if image_size not in (128, 224):
            raise ValueError("Tama compact generator supports image_size 128 or 224")
        cfg = config or {}
        self.preserve_8x8 = bool(
            image_size == 128 and cfg.get("compact_128_preserve_8x8", False)
        )
        self.enc0 = nn.Sequential(
            nn.Conv2d(3, 24, 3, stride=2, padding=1, bias=False),
            nn.BatchNorm2d(24), nn.ReLU(inplace=True),
        )
        self.enc1 = nn.Sequential(
            DepthwiseSeparableConv(24, 48, stride=2), CompactMobileResidual(48),
        )
        self.enc2 = nn.Sequential(
            DepthwiseSeparableConv(48, 80, stride=2), CompactMobileResidual(80),
        )
        self.enc3 = nn.Sequential(
            DepthwiseSeparableConv(80, 112, stride=2), CompactMobileResidual(112),
        )
        # Legacy 128 used another stride-2 here and collapsed 8x8 to 4x4.
        # A Stella mouth then occupied only two or three horizontal feature
        # cells, allowing one lip corner to collapse into the source shortcut.
        # The opt-in 128 profile keeps this stage at 8x8. 224 remains exactly
        # unchanged for checkpoint/runtime compatibility.
        enc4_stride = 1 if self.preserve_8x8 else 2
        self.enc4 = nn.Sequential(
            DepthwiseSeparableConv(112, 144, stride=enc4_stride),
            CompactMobileResidual(144),
        )
        # 224 reaches 7x7 and needs one final stride-2 step to reach the 4x4
        # audio bottleneck. 128 already reaches 4x4 after enc4, so preserving
        # that resolution is the reference-style low-resolution branch.
        bottleneck_stride = 2 if image_size == 224 else 1
        self.bn_layer = nn.Sequential(
            DepthwiseSeparableConv(144, 192, stride=bottleneck_stride),
            CompactMobileResidual(192),
        )

    def forward(self, x: torch.Tensor) -> Tuple[torch.Tensor, Tuple[torch.Tensor, ...]]:
        x = x / 255.0
        s0 = self.enc0(x)
        s1 = self.enc1(s0)
        s2 = self.enc2(s1)
        s3 = self.enc3(s2)
        s4 = self.enc4(s3)
        bn = self.bn_layer(s4)
        return bn, (s0, s1, s2, s3, s4)


class TamaCompactDecoder(nn.Module):
    """Tama-style compact decoder with native-resolution source detail.

    The five decoder residuals contribute ten depthwise operations. Together
    with the encoder's fifteen and the source-detail depthwise operation this
    produces the 26-depthwise profile observed in the reference TFLite graph.
    """

    def __init__(self, image_size: int = 224, config: Optional[Dict[str, Any]] = None):
        super().__init__()
        self.image_size = image_size
        cfg = config or {}
        self.exclude_source_detail_from_lips = bool(
            cfg.get("exclude_source_detail_from_lips", False)
        )
        # High-resolution encoder skips otherwise provide a second, stronger
        # route for the source mouth to bypass the audio bottleneck.  At 128px
        # that shortcut is especially visible: one half of the old smile can
        # survive while the decoder generates the other half.  Mask only the
        # three spatially detailed skips (64/32/16 for a 128px input); the
        # coarse pose/identity skips remain untouched.
        self.exclude_skip_detail_from_lips = bool(
            cfg.get("exclude_skip_detail_from_lips", False)
        )
        self.skip_lip_exclusion_levels = max(
            0, min(3, int(cfg.get("skip_lip_exclusion_levels", 3)))
        )
        self.mask_head = nn.Sequential(
            nn.Conv2d(48, 16, 3, padding=1), nn.ReLU(inplace=True),
            nn.Conv2d(16, 1, 1), nn.Sigmoid(),
        )
        self.source_detail = nn.Sequential(
            nn.Conv2d(3, 8, 1), nn.ReLU(inplace=True),
            nn.Conv2d(8, 8, 3, padding=1, groups=8), nn.ReLU(inplace=True),
            nn.Conv2d(8, 8, 1), nn.ReLU(inplace=True),
        )
        self.up0 = nn.Sequential(
            nn.Conv2d(384, 192, 3, padding=1, bias=False),
            nn.BatchNorm2d(192), nn.ReLU(inplace=True),
        )
        self.up1 = self._stage(192 + 144, 144)
        self.up2 = self._stage(144 + 112, 112)
        self.up3 = self._stage(112 + 80, 80)
        self.up4 = self._stage(80 + 48, 48)
        self.up5 = self._stage(48 + 24, 32)
        self.output_fusion = nn.Sequential(
            nn.Conv2d(32 + 8, 24, 3, padding=1, bias=False),
            nn.BatchNorm2d(24), nn.ReLU(inplace=True),
        )
        self.out_conv = nn.Sequential(nn.Conv2d(24, 3, 1), nn.Sigmoid())

        # The full-resolution detail path is allowed to restore skin/nose/
        # cheek texture, but it must never copy the old closed mouth into the
        # audio-generated lip region.  This non-persistent buffer changes no
        # checkpoint keys and can therefore refine an existing model safely.
        lip_exclusion = torch.zeros((1, 1, image_size, image_size), dtype=torch.float32)
        if self.exclude_source_detail_from_lips:
            x0 = max(0, int(cfg.get("source_detail_lip_x0", cfg.get("mouth_crop_x0", 0))))
            y0 = max(0, int(cfg.get("source_detail_lip_y0", cfg.get("audio_edit_y0", 0))))
            x1 = min(image_size, int(cfg.get("source_detail_lip_x1", cfg.get("mouth_crop_x1", image_size))))
            y1 = min(image_size, int(cfg.get("source_detail_lip_y1", cfg.get("audio_edit_y1", image_size))))
            if x1 <= x0 or y1 <= y0:
                raise ValueError("Invalid source-detail lip exclusion bounds")
            lip_exclusion[:, :, y0:y1, x0:x1] = 1.0
            feather = max(0, int(cfg.get("source_detail_lip_feather", 3)))
            if feather > 0:
                kernel = 2 * feather + 1
                lip_exclusion = F.avg_pool2d(
                    lip_exclusion, kernel_size=kernel, stride=1, padding=feather
                )
        self.register_buffer("lip_exclusion", lip_exclusion, persistent=False)

    def _remove_lip_detail_from_skips(
        self, skips: Tuple[torch.Tensor, ...]
    ) -> Tuple[torch.Tensor, ...]:
        if not self.exclude_skip_detail_from_lips:
            return skips
        filtered = []
        for level, skip in enumerate(skips):
            if level < self.skip_lip_exclusion_levels:
                exclusion = F.interpolate(
                    self.lip_exclusion,
                    size=skip.shape[2:],
                    mode="bilinear",
                    align_corners=False,
                ).to(device=skip.device, dtype=skip.dtype)
                skip = skip * (1.0 - exclusion)
            filtered.append(skip)
        return tuple(filtered)

    @staticmethod
    def _stage(in_channels: int, out_channels: int) -> nn.Sequential:
        return nn.Sequential(
            nn.Conv2d(in_channels, out_channels, 3, padding=1, bias=False),
            nn.BatchNorm2d(out_channels), nn.ReLU(inplace=True),
            CompactMobileResidual(out_channels),
        )

    @staticmethod
    def _upsample_cat(x: torch.Tensor, skip: torch.Tensor) -> torch.Tensor:
        x = F.interpolate(x, size=skip.shape[2:], mode="bilinear", align_corners=False)
        return torch.cat([x, skip], dim=1)

    def forward(
        self,
        bn: torch.Tensor,
        audio_feat: torch.Tensor,
        skips: Tuple[torch.Tensor, ...],
        source_01: torch.Tensor,
    ) -> Tuple[torch.Tensor, torch.Tensor]:
        s0, s1, s2, s3, s4 = self._remove_lip_detail_from_skips(skips)
        if audio_feat.shape[2:] != bn.shape[2:]:
            audio_feat = F.interpolate(
                audio_feat, size=bn.shape[2:], mode="bilinear", align_corners=False
            )
        x = self.up0(torch.cat([bn, audio_feat], dim=1))
        x = self.up1(self._upsample_cat(x, s4))
        x = self.up2(self._upsample_cat(x, s3))
        x = self.up3(self._upsample_cat(x, s2))
        x = self.up4(self._upsample_cat(x, s1))
        learned_mask = F.interpolate(
            self.mask_head(x), size=source_01.shape[2:],
            mode="bilinear", align_corners=False,
        )
        detail_gate = learned_mask
        if self.exclude_source_detail_from_lips:
            detail_gate = detail_gate * (1.0 - self.lip_exclusion.to(detail_gate.dtype))
        source_detail = self.source_detail(source_01 * detail_gate)
        x = self.up5(self._upsample_cat(x, s0))
        x = F.interpolate(
            x,
            size=(self.image_size, self.image_size),
            mode="bilinear",
            align_corners=False,
        )
        x = self.output_fusion(torch.cat([x, source_detail], dim=1))
        return self.out_conv(x), learned_mask


class LinaGenerator(nn.Module):
    """
    Complete Lina Lip-Sync Generator.

    Input:
        masked_image: [B, 3, 224, 224] float32 in range [0, 255] (NCHW)
        audio_context: [B, 16, 512] float32 embeddings
    Output:
        generated_image: [B, 3, 224, 224] float32 in range [0, 255]
    """

    def __init__(self, config: Optional[Dict[str, Any]] = None):
        super().__init__()
        cfg = config or {}
        base_c = int(cfg.get("generator_base_channels", 64))
        self.image_size = int(cfg.get("image_size", 224))

        self.generator_variant = str(cfg.get("generator_variant", "legacy_v1"))
        if self.generator_variant == "tama_compact_v1":
            self.audio_proj = AudioProjection(
                in_features=512, inner_dim=16, out_channels=192
            )
            self.encoder = TamaCompactEncoder(self.image_size, cfg)
            self.decoder = TamaCompactDecoder(self.image_size, cfg)
        elif self.generator_variant == "legacy_v1":
            self.audio_proj = AudioProjection(in_features=512, inner_dim=16, out_channels=256)
            self.encoder = LinaEncoder(base_channels=base_c)
            self.decoder = LinaDecoder(base_channels=base_c)
        else:
            raise ValueError(f"Unknown generator_variant: {self.generator_variant}")
        self.use_high_frequency_refiner = bool(cfg.get("use_high_frequency_refiner", False))
        self.mask_encoder_lips = bool(cfg.get("mask_encoder_lips", False))
        self.high_frequency_residual_scale = float(
            cfg.get("high_frequency_residual_scale", 0.10)
        )
        if self.use_high_frequency_refiner:
            refine_c = int(cfg.get("high_frequency_refiner_channels", 32))
            self.high_frequency_refiner = nn.Sequential(
                # RGB output + source high-pass + generated high-pass. Feeding
                # only high-pass source information avoids copying the old
                # closed-mouth colour/shape into a speaking frame.
                nn.Conv2d(9, refine_c, kernel_size=3, padding=1),
                nn.ReLU(inplace=True),
                nn.Conv2d(refine_c, refine_c, kernel_size=3, padding=1),
                nn.ReLU(inplace=True),
                nn.Conv2d(refine_c, 3, kernel_size=3, padding=1),
                nn.Tanh(),
            )
            # Start as an exact identity over the reviewed checkpoint. The new
            # branch initially predicts zero and can only learn a small 224px
            # residual rather than replacing the established lip geometry.
            nn.init.zeros_(self.high_frequency_refiner[-2].weight)
            nn.init.zeros_(self.high_frequency_refiner[-2].bias)

        # Fixed output blend mask.  In app-style mode this is the exact TFLite
        # crop-perimeter ramp: decoder output owns the crop interior and the
        # original image is retained only across the outer 14-pixel feather.
        blend_mask = create_lower_face_mask(self.image_size, cfg)
        self.register_buffer(
            "feather_mask",
            torch.from_numpy(blend_mask).view(1, 1, self.image_size, self.image_size),
        )

    def _visual_encoder_input(self, source: torch.Tensor) -> torch.Tensor:
        """Hide the old lip pixels from every encoder and skip pathway.

        The original crop is still passed separately to the decoder's source
        detail path and final perimeter blend.  Therefore skin, pose and crop
        boundaries are preserved without allowing the encoder bottleneck to
        solve training by copying one side of the source mouth.
        """
        if not self.mask_encoder_lips or self.generator_variant != "tama_compact_v1":
            return source
        lip_mask = self.decoder.lip_exclusion.to(
            device=source.device, dtype=source.dtype
        )
        return source * (1.0 - lip_mask)

    @staticmethod
    def _create_feather_mask(size: int = 224, levels: int = 15) -> torch.Tensor:
        """Creates perimeter feathering buffer [1, 1, size, size]."""
        mask = torch.zeros((1, 1, size, size), dtype=torch.float32)
        c = size // 2
        for y in range(size):
            for x in range(size):
                d = max(abs(y - c), abs(x - c))
                inner = c - levels
                if d <= inner:
                    mask[0, 0, y, x] = 1.0
                elif d <= c:
                    mask[0, 0, y, x] = float(c - d) / float(levels)
        return mask

    def forward(
        self,
        masked_image: torch.Tensor,
        audio_context: torch.Tensor,
    ) -> torch.Tensor:
        """
        Forward pass.

        Args:
            masked_image: [B, 3, 224, 224] float32 in range [0, 255].
            audio_context: [B, 16, 512] float32.

        Returns:
            blended_image: [B, 3, 224, 224] float32 in range [0, 255].
        """
        output, _ = self.forward_with_mask(masked_image, audio_context)
        return output

    def forward_with_mask(
        self,
        masked_image: torch.Tensor,
        audio_context: torch.Tensor,
    ) -> tuple[torch.Tensor, torch.Tensor]:
        """Run inference and expose Tama's internal source-detail mask.

        The public ``forward`` remains output-only for checkpoint/runtime
        compatibility. Stage-1 training uses this method to supervise the
        recovered 56px mask: source texture must be retained around the nose
        and cheeks while audio is free to change only the lip area.
        """
        encoder_input = self._visual_encoder_input(masked_image)
        bn, skips = self.encoder(encoder_input)
        audio_feat = self.audio_proj(audio_context)
        input_01 = masked_image / 255.0
        raw_rgb_01, attn = self.decoder(bn, audio_feat, skips, input_01)

        # Blend generated mouth with input frame
        # Use the fixed continuous feather for compositing.  Multiplying the
        # first feather pixel by learned attention reintroduced a discontinuity
        # at the hard-core boundary and made the generated rectangle visible.
        blend_mask = self.feather_mask.to(attn.dtype)

        output_01 = raw_rgb_01 * blend_mask + input_01 * (1.0 - blend_mask)
        if self.use_high_frequency_refiner:
            source_high = input_01 - F.avg_pool2d(
                input_01, kernel_size=5, stride=1, padding=2
            )
            generated_high = output_01 - F.avg_pool2d(
                output_01, kernel_size=5, stride=1, padding=2
            )
            residual = self.high_frequency_refiner(
                torch.cat([output_01, source_high, generated_high], dim=1)
            )
            # Enforce a locally zero-mean correction. The refiner may restore
            # edges and texture, but cannot move the mouth or repaint a broad
            # low-frequency colour region.
            residual = residual - F.avg_pool2d(
                residual, kernel_size=5, stride=1, padding=2
            )
            # Never change the crop's outermost pixels. This keeps direct
            # Tama-style rectangular compositing seamless.
            output_01 = torch.clamp(
                output_01
                + self.high_frequency_residual_scale * residual * blend_mask,
                0.0,
                1.0,
            )
        return output_01 * 255.0, attn

    def decode_raw(
        self,
        masked_image: torch.Tensor,
        audio_context: torch.Tensor,
    ) -> tuple[torch.Tensor, torch.Tensor]:
        """Return decoder RGB before the legacy rectangular compositing step.

        This is intended for lip-only inference compositing.  Training and the
        normal ``forward`` path remain unchanged for checkpoint compatibility.
        """
        encoder_input = self._visual_encoder_input(masked_image)
        bn, skips = self.encoder(encoder_input)
        audio_feat = self.audio_proj(audio_context)
        input_01 = masked_image / 255.0
        raw_rgb_01, attention = self.decoder(bn, audio_feat, skips, input_01)
        return raw_rgb_01 * 255.0, attention
