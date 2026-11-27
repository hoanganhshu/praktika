"""
model_syncnet.py - Audio-Visual Synchronization Network (SyncNet).

Status & Evidence:
-------------------
EXPERIMENTAL / OPTIONAL:
- A lightweight SyncNet module computing cosine similarity between audio context and mouth visual motion.
- Default state: DISABLED in config (use_sync_loss: false) because no pretrained checkpoint is available.
- When enabled, SyncNet is ALWAYS FROZEN during generator training.
- Documentation provides instructions on how to train SyncNet independently before enabling sync loss.
"""

from pathlib import Path
from typing import Optional, Tuple, Dict, Any, Union
import torch
import torch.nn as nn
import torch.nn.functional as F


class AudioSyncBranch(nn.Module):
    """Encodes [B, 16, 512] audio context into a 256-dim sync representation."""

    def __init__(self, in_features: int = 512, out_features: int = 256):
        super().__init__()
        self.net = nn.Sequential(
            nn.Linear(in_features, 256),
            nn.ReLU(inplace=True),
            nn.Linear(256, 128),
            nn.ReLU(inplace=True),
        )
        self.conv1d = nn.Sequential(
            nn.Conv1d(128, 256, kernel_size=3, padding=1),
            nn.BatchNorm1d(256),
            nn.ReLU(inplace=True),
            nn.Conv1d(256, 128, kernel_size=3, padding=1),
            nn.BatchNorm1d(128),
            nn.ReLU(inplace=True),
        )
        # Flatten instead of temporal average pooling.  Average pooling made
        # the representation almost invariant to an early/late audio shift.
        self.proj = nn.Linear(128 * 16, out_features)

    def forward(self, audio: torch.Tensor) -> torch.Tensor:
        # audio: [B, 16, 512]
        B, T, D = audio.shape
        h = self.net(audio)  # [B, 16, 128]
        h = h.permute(0, 2, 1)  # [B, 128, 16]
        h = self.conv1d(h)  # [B, 128, 16]
        out = self.proj(h.flatten(1))  # [B, 256]
        return F.normalize(out, p=2, dim=-1)


class VisualSyncBranch(nn.Module):
    """Encodes five ordered mouth crops into a 256-dim representation."""

    def __init__(self, num_frames: int = 5, out_features: int = 256):
        super().__init__()
        self.num_frames = int(num_frames)
        self.net = nn.Sequential(
            nn.Conv2d(3 * self.num_frames, 64, kernel_size=4, stride=2, padding=1),  # 32x32
            nn.BatchNorm2d(64),
            nn.ReLU(inplace=True),

            nn.Conv2d(64, 128, kernel_size=4, stride=2, padding=1),  # 16x16
            nn.BatchNorm2d(128),
            nn.ReLU(inplace=True),

            nn.Conv2d(128, 256, kernel_size=4, stride=2, padding=1),  # 8x8
            nn.BatchNorm2d(256),
            nn.ReLU(inplace=True),

            nn.Conv2d(256, 512, kernel_size=4, stride=2, padding=1),  # 4x4
            nn.BatchNorm2d(512),
            nn.ReLU(inplace=True),

            nn.AdaptiveAvgPool2d((1, 1)),
        )
        self.proj = nn.Linear(512, out_features)

    def forward(self, mouth_crop: torch.Tensor) -> torch.Tensor:
        # [B,5,3,64,64] or pre-stacked [B,15,64,64]
        if mouth_crop.dim() == 5:
            b, t, c, h, w = mouth_crop.shape
            if t != self.num_frames or c != 3:
                raise ValueError(f"Expected [B,{self.num_frames},3,H,W], got {tuple(mouth_crop.shape)}")
            mouth_crop = mouth_crop.reshape(b, t * c, h, w)
        elif mouth_crop.dim() == 4 and mouth_crop.shape[1] == 3:
            # Backwards-compatible diagnostic path. Generator training uses a
            # real five-frame sequence; repeating is only for single-frame
            # callers and legacy tests.
            mouth_crop = mouth_crop.repeat(1, self.num_frames, 1, 1)
        if mouth_crop.max() > 1.5:
            x = mouth_crop / 255.0
        else:
            x = mouth_crop
        feat = self.net(x).view(x.shape[0], -1)
        out = self.proj(feat)
        return F.normalize(out, p=2, dim=-1)


class SyncNetModule(nn.Module):
    """
    Audio-Visual SyncNet Module.

    Calculates cosine similarity between audio context and mouth visual representation.
    Must remain frozen when used as a loss function for the generator.
    """

    def __init__(
        self,
        checkpoint_path: Optional[Union[str, Path]] = None,
        out_features: int = 256,
        num_frames: int = 5,
        freeze_on_init: bool = True,
    ):
        super().__init__()
        self.audio_branch = AudioSyncBranch(in_features=512, out_features=out_features)
        self.num_frames = int(num_frames)
        self.visual_branch = VisualSyncBranch(num_frames=self.num_frames, out_features=out_features)

        if checkpoint_path is not None and Path(checkpoint_path).exists():
            ckpt = torch.load(checkpoint_path, map_location="cpu", weights_only=False)
            state_dict = ckpt.get("state_dict", ckpt)
            self.load_state_dict(state_dict)
            print(f"[SyncNet] Loaded pretrained checkpoint from {checkpoint_path}")

        if freeze_on_init:
            self.freeze()

    def freeze(self):
        """Freezes all parameters and sets eval mode."""
        self.eval()
        for param in self.parameters():
            param.requires_grad = False

    def forward(
        self,
        mouth_crop: torch.Tensor,
        audio_context: torch.Tensor,
    ) -> Tuple[torch.Tensor, torch.Tensor]:
        """
        Returns normalized (audio_embedding, visual_embedding).
        """
        a_emb = self.audio_branch(audio_context)
        v_emb = self.visual_branch(mouth_crop)
        return a_emb, v_emb

    def compute_sync_loss(
        self,
        mouth_crop: torch.Tensor,
        audio_context: torch.Tensor,
    ) -> torch.Tensor:
        """
        Computes cosine distance sync loss: 1.0 - cosine_similarity.
        """
        a_emb, v_emb = self.forward(mouth_crop, audio_context)
        cos_sim = F.cosine_similarity(a_emb, v_emb, dim=-1)
        return torch.clamp(1.0 - cos_sim, min=0.0).mean()
