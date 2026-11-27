"""
precompute_audio.py - Precomputes and caches audio embeddings for Lina lip-sync training.

Status & Evidence:
-------------------
CONFIRMED FROM TFLITE:
- Input shape: [1, 4800] float32 (200ms window at 24000 Hz)
- Output shape: [1, 512] float32 embedding
- Preprocessing internal to TFLite: resample 24k->16k, pre-emphasis, STFT, Mel filterbank, log-dB, CNN
- PCM S16 audio read via soundfile as float32 in [-1.0, 1.0] without rescaling

CONFIRMED FROM THE APK RUNTIME:
- The encoder advances by 960 samples (40 ms, 25 embeddings/s).
- Each 4,800-sample encoder window starts at its anchor.
- The runtime primes the stream with 14,400 zero samples (600 ms).
- The effective offline lip context is forward ``[k:k+16]``. The runtime gets
  this by priming 15 hops, waiting for 31 features, then reading the latest 16.
- Missing samples at the end are silence, not a repeated edge sample.
"""

import argparse
import json
from pathlib import Path
from typing import Dict, Any, Optional, Tuple, List, Union
import numpy as np
import pandas as pd
import soundfile as sf
import tensorflow as tf
from tqdm import tqdm
import yaml


class AudioEncoderTFLite:
    """Wrapper around the real audio_encoder_fp32.tflite model."""

    def __init__(self, model_path: Optional[Union[str, Path]] = None):
        if model_path is None:
            model_path = Path("C:/Users/ACER/AndroidStudioProjects/Praktika/.apk_analysis/audio_encoder_fp32.tflite")
        self.model_path = Path(model_path)
        if not self.model_path.exists():
            raise FileNotFoundError(f"Audio encoder TFLite not found at: {self.model_path}")

        self.interpreter = tf.lite.Interpreter(model_path=str(self.model_path))
        self.interpreter.allocate_tensors()
        self.input_details = self.interpreter.get_input_details()
        self.output_details = self.interpreter.get_output_details()
        self.input_index = self.input_details[0]["index"]
        self.output_index = self.output_details[0]["index"]

    def encode_window(self, window_4800: np.ndarray) -> np.ndarray:
        """
        Runs inference on a single 4800-sample window.

        Args:
            window_4800: np.ndarray shape (4800,) float32 in [-1.0, 1.0].

        Returns:
            np.ndarray shape (512,) float32 embedding.
        """
        inp = window_4800.reshape(1, 4800).astype(np.float32)
        self.interpreter.set_tensor(self.input_index, inp)
        self.interpreter.invoke()
        out = self.interpreter.get_tensor(self.output_index)
        return out[0].copy()

    def encode_windows_batch(self, windows: np.ndarray) -> np.ndarray:
        """Runs inference sequentially on an array of shape (N, 4800)."""
        N = windows.shape[0]
        out = np.zeros((N, 512), dtype=np.float32)
        for i in range(N):
            out[i] = self.encode_window(windows[i])
        return out


def extract_audio_window(
    audio: np.ndarray,
    anchor_sample: int,
    window_size: int = 4800,
    window_type: str = "start",
) -> np.ndarray:
    """
    Extract a fixed audio window anchored either at its center or its start.
    """
    if window_type == "start":
        start = anchor_sample
    elif window_type == "centered":
        start = anchor_sample - window_size // 2
    else:
        raise ValueError(f"Unsupported audio_window_type: {window_type}")
    end = start + window_size

    audio_len = len(audio)
    if audio_len == 0:
        return np.zeros(window_size, dtype=np.float32)
    if start >= 0 and end <= audio_len:
        return audio[start:end].copy()

    # APK AudioProcessor pads unavailable input with silence. Edge replication
    # creates a false sustained phoneme at utterance boundaries.
    result = np.zeros(window_size, dtype=np.float32)
    src_start = max(0, start)
    src_end = min(audio_len, end)
    if src_end > src_start:
        dst_start = src_start - start
        result[dst_start : dst_start + (src_end - src_start)] = audio[src_start:src_end]
    return result


def compute_audio_embeddings_for_video(
    audio_path: Path,
    encoder: AudioEncoderTFLite,
    sample_rate: int = 24000,
    window_samples: int = 4800,
    hop_samples: int = 960,
    initial_padding_samples: int = 14400,
    window_type: str = "start",
) -> Tuple[np.ndarray, Dict[str, Any]]:
    """
    Computes one 512-D embedding per encoder hop for a single audio file.
    """
    audio, sr = sf.read(str(audio_path), dtype="float32")
    if audio.ndim > 1:
        audio = audio.mean(axis=1)  # stereo to mono
    if sr != sample_rate:
        raise ValueError(
            f"Expected {sample_rate} Hz audio for {audio_path}, received {sr} Hz"
        )

    if initial_padding_samples < 0:
        raise ValueError("initial_padding_samples must be non-negative")

    # Embedding index zero is produced while the APK audio stream is still in
    # its 600 ms zero-prime.  Keeping the index in this padded time domain is
    # important: video frame f consumes [f, ..., f+15], exactly like runtime.
    # Therefore anchor zero corresponds to -initial_padding_samples in the
    # unpadded WAV, rather than to WAV sample zero.
    #
    # Retain 15 trailing silence embeddings so the final video frames can
    # still consume a complete forward context [k, ..., k+15].
    tail_hops = 15
    total_hops = max(1, int(np.ceil(len(audio) / hop_samples))) + tail_hops
    embeddings = np.zeros((total_hops, 512), dtype=np.float32)
    for f in range(total_hops):
        anchor_sample = f * hop_samples - initial_padding_samples
        win = extract_audio_window(
            audio, anchor_sample, window_samples, window_type=window_type
        )
        embeddings[f] = encoder.encode_window(win)

    metadata = {
        "audio_path": str(audio_path),
        "total_hops": total_hops,
        "hop_samples": hop_samples,
        "sample_rate": sample_rate,
        "window_samples": window_samples,
        "window_type": window_type,
        "padding_mode": "zero",
        "initial_padding_samples": initial_padding_samples,
        "tail_hops": tail_hops,
        "alignment_version": "praktika25_apk_prime600_forward_v2",
        "audio_duration_sec": float(len(audio) / sample_rate),
        "embedding_shape": list(embeddings.shape),
    }
    return embeddings, metadata


def precompute_dataset_audio(
    config_path: Path = Path("C:/Users/ACER/AndroidStudioProjects/Praktika/lina_training/config.yaml"),
    limit: Optional[int] = None,
    overwrite: bool = False,
):
    """Iterates through all CSVs and precomputes audio embeddings."""
    with open(config_path, "r", encoding="utf-8") as f:
        cfg = yaml.safe_load(f)

    dataset_root = Path(cfg["dataset_root"])
    encoder_path = Path(cfg["audio_encoder_path"])
    out_dir = Path(cfg.get("audio_embeddings_dir", "C:/Users/ACER/AndroidStudioProjects/Praktika/lina_training/audio_embeddings"))
    out_dir.mkdir(parents=True, exist_ok=True)

    fps = float(cfg.get("fps", 24.0))
    sample_rate = int(cfg.get("sample_rate", 24000))
    window_samples = int(cfg.get("audio_window_samples", 4800))
    hop_samples = int(cfg.get("audio_hop_samples", 960))
    initial_padding_samples = int(cfg.get("audio_initial_padding_samples", 14400))
    num_audio_frames = int(cfg.get("num_audio_frames", 16))
    window_type = str(cfg.get("audio_window_type", "start"))

    encoder = AudioEncoderTFLite(encoder_path)

    # Stage 1 silence anchors must be produced by the same encoder/config as
    # the dataset cache.  Create this artifact here so a fresh versioned cache
    # directory is immediately complete and cannot accidentally reuse an old
    # experiment's silence tensor.
    silence_embedding = encoder.encode_window(
        np.zeros(window_samples, dtype=np.float32)
    )
    silence_context = np.repeat(
        silence_embedding[None, :], num_audio_frames, axis=0
    )
    np.save(str(out_dir / "true_silence_context.npy"), silence_context)

    # Collect all video records from train.csv, validation.csv, test.csv
    csv_names = ["train.csv", "validation.csv", "test.csv"]
    video_records: Dict[str, Dict[str, Any]] = {}

    for cname in csv_names:
        cpath = dataset_root / cname
        if not cpath.exists():
            continue
        df = pd.read_csv(cpath)
        for _, row in df.iterrows():
            vid = str(row["video_id"])
            fidx = int(row["frame_index"])
            apath = dataset_root / str(row["audio_path"])
            if vid not in video_records:
                video_records[vid] = {
                    "max_frame": fidx,
                    "audio_path": apath,
                }
            else:
                if fidx > video_records[vid]["max_frame"]:
                    video_records[vid]["max_frame"] = fidx

    vids = sorted(list(video_records.keys()))
    if limit is not None:
        vids = vids[:limit]

    print(f"Precomputing audio embeddings for {len(vids)} videos...")
    for vid in tqdm(vids, desc="Videos"):
        out_npy = out_dir / f"{vid}.npy"
        out_meta = out_dir / f"{vid}_metadata.json"

        if out_npy.exists() and out_meta.exists() and not overwrite:
            try:
                cached_meta = json.loads(out_meta.read_text(encoding="utf-8"))
                cache_is_current = (
                    int(cached_meta.get("sample_rate", -1)) == sample_rate
                    and int(cached_meta.get("hop_samples", -1)) == hop_samples
                    and int(cached_meta.get("window_samples", -1)) == window_samples
                    and str(cached_meta.get("window_type", "")) == window_type
                    and str(cached_meta.get("padding_mode", "")) == "zero"
                    and int(cached_meta.get("initial_padding_samples", -1))
                    == initial_padding_samples
                    and int(cached_meta.get("tail_hops", 0)) >= 15
                    and str(cached_meta.get("alignment_version", ""))
                    == "praktika25_apk_prime600_forward_v2"
                )
            except (OSError, ValueError, TypeError):
                cache_is_current = False
            if cache_is_current:
                continue

        rec = video_records[vid]
        audio_path = rec["audio_path"]

        if not audio_path.exists():
            print(f"Warning: Audio file missing for {vid}: {audio_path}")
            continue

        embeddings, metadata = compute_audio_embeddings_for_video(
            audio_path=audio_path,
            encoder=encoder,
            sample_rate=sample_rate,
            window_samples=window_samples,
            hop_samples=hop_samples,
            initial_padding_samples=initial_padding_samples,
            window_type=window_type,
        )

        np.save(str(out_npy), embeddings)
        with open(out_meta, "w", encoding="utf-8") as f:
            json.dump(metadata, f, indent=2)

    print(f"All audio precomputation completed! Saved to {out_dir}")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description="Precompute audio embeddings")
    parser.add_argument("--config", type=str, default="C:/Users/ACER/AndroidStudioProjects/Praktika/lina_training/config.yaml")
    parser.add_argument("--limit", type=int, default=None, help="Process first N videos for testing")
    parser.add_argument("--overwrite", action="store_true")
    args = parser.parse_args()

    precompute_dataset_audio(Path(args.config), limit=args.limit, overwrite=args.overwrite)
