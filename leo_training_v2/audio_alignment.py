"""Single source of truth for video-frame to audio-embedding alignment."""

from __future__ import annotations

import numpy as np


def embedding_index_for_frame(
    frame_index: int,
    *,
    fps: float,
    sample_rate: int,
    hop_samples: int,
) -> int:
    """Return the audio embedding active at the video-frame timestamp.

    The APK advances the encoder in fixed hops. Mapping therefore uses floor,
    not round-to-nearest; otherwise 24 FPS material can switch to the next
    25 Hz embedding up to 20 ms too early.
    """
    if fps <= 0 or sample_rate <= 0 or hop_samples <= 0:
        raise ValueError("fps, sample_rate and hop_samples must all be positive")
    return int(np.floor((int(frame_index) / float(fps) * int(sample_rate)) / int(hop_samples)))


def context_offsets(num_audio_frames: int, mode: str) -> np.ndarray:
    """Return ordered embedding offsets for one generator input context."""
    count = int(num_audio_frames)
    if count <= 0:
        raise ValueError("num_audio_frames must be positive")
    if mode == "forward":
        return np.arange(0, count, dtype=np.int64)
    if mode == "centered":
        if count % 2:
            raise ValueError("centered audio context requires an even num_audio_frames")
        return np.arange(-(count // 2), count // 2, dtype=np.int64)
    raise ValueError(f"Unsupported audio_context_mode: {mode}")


def context_indices_for_frame(
    frame_index: int,
    *,
    fps: float,
    sample_rate: int,
    hop_samples: int,
    num_audio_frames: int,
    mode: str,
    max_index: int | None = None,
) -> np.ndarray:
    """Return embedding indices for a frame, optionally edge-clipped."""
    base = embedding_index_for_frame(
        frame_index,
        fps=fps,
        sample_rate=sample_rate,
        hop_samples=hop_samples,
    )
    indices = base + context_offsets(num_audio_frames, mode)
    if max_index is not None:
        indices = np.clip(indices, 0, int(max_index))
    return indices

