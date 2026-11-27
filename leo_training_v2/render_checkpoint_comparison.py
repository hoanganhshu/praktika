"""Render the same speech with two Lina generator checkpoints for visual comparison."""

from __future__ import annotations

import argparse
import subprocess
from pathlib import Path

import cv2
import numpy as np
import pandas as pd
import soundfile as sf
import torch
import yaml

from mask_utils import apply_focus_crop, apply_mask, create_lower_face_mask
from model_generator import LinaGenerator
from precompute_audio import AudioEncoderTFLite, extract_audio_window
from audio_alignment import context_indices_for_frame


def audio_features(audio_path: Path, cfg: dict) -> tuple[np.ndarray, float]:
    sample_rate = int(cfg["sample_rate"])
    hop = int(cfg["audio_hop_samples"])
    initial_padding = int(cfg.get("audio_initial_padding_samples", 14400))
    window = int(cfg["audio_window_samples"])
    window_type = str(cfg.get("audio_window_type", "start"))
    audio, sr = sf.read(str(audio_path), dtype="float32")
    if audio.ndim > 1:
        audio = audio.mean(axis=1)
    if sr != sample_rate:
        raise ValueError(f"Expected {sample_rate} Hz audio, received {sr} Hz")

    encoder = AudioEncoderTFLite(cfg["audio_encoder_path"])
    total_hops = max(1, int(np.ceil(len(audio) / hop))) + 15
    features = np.empty((total_hops, 512), dtype=np.float32)
    for index in range(total_hops):
        chunk = extract_audio_window(
            audio, index * hop - initial_padding, window, window_type=window_type
        )
        features[index] = encoder.encode_window(chunk)
    return features, len(audio) / sample_rate


def audio_context(features: np.ndarray, frame_index: int, cfg: dict) -> np.ndarray:
    sample_rate = int(cfg["sample_rate"])
    hop = int(cfg["audio_hop_samples"])
    fps = float(cfg["fps"])
    indices = context_indices_for_frame(
        frame_index,
        fps=fps,
        sample_rate=sample_rate,
        hop_samples=hop,
        num_audio_frames=int(cfg.get("num_audio_frames", 16)),
        mode=str(cfg.get("audio_context_mode", "forward")),
        max_index=len(features) - 1,
    )
    return features[indices]


def source_frames(
    cfg: dict, split: str = "validation", video_id: str | None = None,
    static_frame_index: int | None = None,
) -> list[np.ndarray]:
    root = Path(cfg["dataset_root"])
    csv_root = Path(cfg.get("generator_csv_dir", root))
    df = pd.read_csv(csv_root / f"{split}.csv")
    if video_id is None:
        video_id = str(df.iloc[0]["video_id"])
    rows = df[df["video_id"].astype(str) == str(video_id)].sort_values("frame_index")
    if rows.empty:
        raise RuntimeError(f"No {split} rows found for video {video_id}")
    if static_frame_index is not None:
        rows = rows[rows["frame_index"].astype(int) == int(static_frame_index)].head(1)
        if rows.empty:
            raise RuntimeError(f"Frame {static_frame_index} not found for {video_id}")
    else:
        expected = np.arange(int(rows.iloc[0]["frame_index"]), int(rows.iloc[-1]["frame_index"]) + 1)
        actual = rows["frame_index"].astype(int).to_numpy()
        if not np.array_equal(actual, expected):
            raise RuntimeError(f"Source frames for {video_id} are not contiguous; cannot preserve audio timing")
    frames: list[np.ndarray] = []
    # Generator training may use a pose-matched neutral source crop rather
    # than the speaking target crop.  Inference must use the same column;
    # otherwise the renderer tests a different input distribution from the
    # one used to train the checkpoint.
    source_column = "source_crop_path" if "source_crop_path" in rows.columns else "crop_path"
    for rel_path in rows[source_column]:
        frame = cv2.imread(str(root / str(rel_path)), cv2.IMREAD_COLOR)
        if frame is not None:
            frame = cv2.resize(frame, (224, 224), interpolation=cv2.INTER_LINEAR)
            frames.append(apply_focus_crop(frame, cfg, output_size=224))
    if not frames:
        raise RuntimeError("No validation source frames could be loaded")
    return frames


def load_generator(checkpoint: Path, cfg: dict) -> LinaGenerator:
    model = LinaGenerator(cfg).cpu().eval()
    state = torch.load(checkpoint, map_location="cpu", weights_only=False)
    # Stage 1 checkpoints use ``generator_state_dict`` while the older
    # Stage 2 renderer checkpoints used ``model_state``.  Accept both so this
    # script can render a fresh Stage 1 checkpoint without rewriting it.
    model_state = state.get("generator_state_dict", state.get("model_state"))
    if model_state is None:
        raise KeyError("Checkpoint contains neither generator_state_dict nor model_state")
    model.load_state_dict(model_state, strict=False)
    return model


@torch.inference_mode()
def generate_frames(
    model: LinaGenerator,
    frames: list[np.ndarray],
    features: np.ndarray,
    total_frames: int,
    cfg: dict,
    batch_size: int = 8,
) -> list[np.ndarray]:
    blend_mask = create_lower_face_mask(224, cfg)
    hard_mask = (blend_mask >= 0.999).astype(np.float32)
    use_full_input = str(cfg.get("input_mask_mode", "legacy")).lower() == "none"
    output: list[np.ndarray] = []
    for start in range(0, total_frames, batch_size):
        end = min(total_frames, start + batch_size)
        images = []
        contexts = []
        for frame_index in range(start, end):
            bgr = frames[min(frame_index, len(frames) - 1)]
            rgb = cv2.cvtColor(bgr, cv2.COLOR_BGR2RGB).astype(np.float32)
            masked = (
                rgb.copy()
                if use_full_input
                else apply_mask(rgb, hard_mask, fill_mode=cfg.get("mask_fill_mode", "zero"))
            )
            images.append(masked.transpose(2, 0, 1))
            contexts.append(audio_context(features, frame_index, cfg))
        image_tensor = torch.from_numpy(np.stack(images)).float()
        audio_tensor = torch.from_numpy(np.stack(contexts)).float()
        generated = model(image_tensor, audio_tensor).clamp(0, 255).byte().numpy()
        for item in generated:
            rgb = item.transpose(1, 2, 0)
            output.append(cv2.cvtColor(rgb, cv2.COLOR_RGB2BGR))
    return output


def write_silent(path: Path, frames: list[np.ndarray], fps: float) -> None:
    writer = cv2.VideoWriter(str(path), cv2.VideoWriter_fourcc(*"mp4v"), fps, (224, 224))
    try:
        for frame in frames:
            writer.write(frame)
    finally:
        writer.release()


def mux(silent: Path, audio: Path, output: Path) -> None:
    subprocess.run(
        [
            "ffmpeg", "-loglevel", "error", "-y", "-i", str(silent), "-i", str(audio),
            "-c:v", "libx264", "-pix_fmt", "yuv420p", "-c:a", "aac", "-shortest", str(output),
        ],
        check=True,
    )


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--audio", type=Path, required=True)
    parser.add_argument("--config", type=Path, default=None)
    parser.add_argument("--checkpoint5", type=Path, default=None)
    parser.add_argument("--checkpoint10", type=Path, default=None)
    parser.add_argument("--checkpoint", type=Path, default=None)
    parser.add_argument("--label", type=str, default="checkpoint")
    parser.add_argument("--source-split", choices=("train", "validation", "test"), default="validation")
    parser.add_argument("--source-video-id", type=str, default=None)
    parser.add_argument("--static-frame-index", type=int, default=None,
                        help="Repeat this single frame as the visual input for every generated frame")
    parser.add_argument("--allow-new-audio", action="store_true",
                        help="Use newly synthesized audio with a test-split reference image")
    parser.add_argument("--output-dir", type=Path, required=True)
    args = parser.parse_args()

    root = Path(__file__).resolve().parent
    config_path = args.config or (root / "config.yaml")
    cfg = yaml.safe_load(config_path.read_text(encoding="utf-8"))
    args.output_dir.mkdir(parents=True, exist_ok=True)
    features, duration = audio_features(args.audio, cfg)
    fps = float(cfg["fps"])
    total_frames = int(np.ceil(duration * fps))
    source = source_frames(cfg, args.source_split, args.source_video_id, args.static_frame_index)
    if args.static_frame_index is not None:
        cv2.imwrite(str(args.output_dir / "static_input_224.png"), source[0])

    if args.source_split == "test":
        test_df = pd.read_csv(Path(cfg["dataset_root"]) / "test.csv")
        if args.source_video_id is None:
            raise ValueError("--source-video-id is required when using the held-out test split")
        selected = test_df[test_df["video_id"].astype(str) == args.source_video_id]
        expected_audio = Path(cfg["dataset_root"]) / str(selected.iloc[0]["audio_path"])
        if not args.allow_new_audio and Path(args.audio).resolve() != expected_audio.resolve():
            raise ValueError(
                f"For test video {args.source_video_id}, audio must be its held-out paired file: {expected_audio}"
            )

    rendered: dict[str, list[np.ndarray]] = {}
    if args.checkpoint is not None:
        checkpoints = [(args.label, args.checkpoint)]
    elif args.checkpoint5 is not None:
        checkpoints = [("epoch005", args.checkpoint5)]
    else:
        raise ValueError("Provide --checkpoint or --checkpoint5")
    if args.checkpoint10 is not None:
        checkpoints.append(("epoch010", args.checkpoint10))
    for label, checkpoint in checkpoints:
        print(f"Rendering {label}: {checkpoint}", flush=True)
        model = load_generator(checkpoint, cfg)
        frames = generate_frames(model, source, features, total_frames, cfg)
        silent = args.output_dir / f"lina_{label}.silent.mp4"
        final = args.output_dir / f"lina_{label}.mp4"
        write_silent(silent, frames, fps)
        mux(silent, args.audio, final)
        silent.unlink(missing_ok=True)
        rendered[label] = frames
        print(final, flush=True)

    if args.checkpoint10 is None or "epoch005" not in rendered:
        return

    comparison: list[np.ndarray] = []
    for left, right in zip(rendered["epoch005"], rendered["epoch010"]):
        panel = np.concatenate([left, right], axis=1)
        cv2.putText(panel, "Epoch 5", (8, 22), cv2.FONT_HERSHEY_SIMPLEX, 0.6, (0, 255, 255), 2, cv2.LINE_AA)
        cv2.putText(panel, "Epoch 10", (232, 22), cv2.FONT_HERSHEY_SIMPLEX, 0.6, (0, 255, 255), 2, cv2.LINE_AA)
        comparison.append(panel)
    silent_comparison = args.output_dir / "lina_epoch005_vs_epoch010.silent.mp4"
    writer = cv2.VideoWriter(str(silent_comparison), cv2.VideoWriter_fourcc(*"mp4v"), fps, (448, 224))
    try:
        for panel in comparison:
            writer.write(panel)
    finally:
        writer.release()
    mux(silent_comparison, args.audio, args.output_dir / "lina_epoch005_vs_epoch010.mp4")
    silent_comparison.unlink(missing_ok=True)


if __name__ == "__main__":
    main()
