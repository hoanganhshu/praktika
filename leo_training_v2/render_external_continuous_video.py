"""Run a Lina checkpoint on an arbitrary continuous 24 FPS source video.

The face crop, source frame and inverse-composite box always come from the
same frame.  This is the runtime path used for app-style evaluation; paired
neutral training rows must never be replayed as a video sequence.
"""

from __future__ import annotations

import argparse
import statistics
import subprocess
import sys
import time
from pathlib import Path

import cv2
import numpy as np
import yaml

PROJECT = Path(__file__).resolve().parents[1]

from stable_box_tracking import (  # noqa: E402
    crop_with_padding,
    detect_lower_face,
    interpolate_missing,
    make_landmarker,
    smooth_centers,
)
from render_checkpoint_comparison import (  # noqa: E402
    audio_features,
    audio_context,
    generate_frames,
    load_generator,
)


def make_mouth_composite_alpha(image_size: int, cfg: dict) -> np.ndarray:
    """Return a soft alpha matte for applying a generated crop to a source crop.

    The generator predicts a complete square, but only the speaking area is
    allowed to alter an external video.  Directly replacing the square also
    replaces static chin/cheek texture, making a lightly imperfect generator
    look like the jaw has moved.  The bounds intentionally come from the
    training mouth-supervision crop so inference retains the same local mouth
    coordinate system as training.
    """
    scale = image_size / 224.0
    # New-character configs store these coordinates in their native model
    # space (e.g. 23,14,105,66 for 128px).  Only scale the legacy defaults;
    # scaling an already-native 128px box again shifts and shrinks the mouth
    # matte, producing an obviously misplaced composite.
    # Loss supervision and runtime compositing need not share the same box.
    # The tight loss crop focuses learning, while the composite must include
    # both generated lip corners. Stella 128's old x=23..105 matte cut through
    # the right corner even though the raw model output moved correctly.
    x0 = int(cfg.get("composite_mouth_x0", cfg.get("mouth_crop_x0", round(40 * scale))))
    y0 = int(cfg.get("composite_mouth_y0", cfg.get("mouth_crop_y0", round(24 * scale))))
    x1 = int(cfg.get("composite_mouth_x1", cfg.get("mouth_crop_x1", round(184 * scale))))
    y1 = int(cfg.get("composite_mouth_y1", cfg.get("mouth_crop_y1", round(115 * scale))))
    x0, y0 = max(0, x0), max(0, y0)
    x1, y1 = min(image_size - 1, x1), min(image_size - 1, y1)
    if x1 <= x0 or y1 <= y0:
        raise ValueError("Invalid mouth composite bounds")

    core = np.zeros((image_size, image_size), dtype=np.uint8)
    # The configured mouth crop is a rectangle and the lip corners reach
    # almost its full width.  An inscribed ellipse collapses vertically near
    # x0/x1, cutting through those corners and mixing the old and generated
    # mouth in the same frame.  Preserve the complete supervised rectangle;
    # the cosine ramp below softens only its exterior boundary.
    cv2.rectangle(core, (x0, y0), (x1, y1), color=1, thickness=-1)

    # A distance ramp prevents either a visible rectangular edge or an abrupt
    # transition from generated lip texture to the original face texture.
    feather = max(1, int(round(float(cfg.get("mouth_composite_feather", 14)) * scale)))
    outside = (core == 0).astype(np.uint8)
    distance = cv2.distanceTransform(outside, cv2.DIST_L2, 5)
    alpha = 0.5 * (1.0 + np.cos(np.pi * np.clip(distance / feather, 0.0, 1.0)))
    alpha[distance >= feather] = 0.0
    alpha[core == 1] = 1.0
    return alpha.astype(np.float32)


def composite_generated_mouth(
    source_crop: np.ndarray, generated_crop: np.ndarray, cfg: dict
) -> np.ndarray:
    """Blend generated mouth detail while preserving the source jaw and cheeks."""
    alpha = make_mouth_composite_alpha(source_crop.shape[0], cfg)[..., None]
    return np.clip(
        generated_crop.astype(np.float32) * alpha
        + source_crop.astype(np.float32) * (1.0 - alpha),
        0,
        255,
    ).astype(np.uint8)


def symmetrize_generated_lips(
    generated_crop: np.ndarray, cfg: dict, strength: float
) -> np.ndarray:
    """Remove persistent left/right lip bias without altering nose or jaw.

    This is an inference diagnostic/fallback for front-facing synthetic
    avatars.  It is deliberately opt-in because natural profile footage may
    contain legitimate asymmetric articulation.
    """
    if strength <= 0:
        return generated_crop
    strength = float(np.clip(strength, 0.0, 1.0))
    size = generated_crop.shape[0]
    scale = size / 224.0
    x0 = int(cfg["mouth_crop_x0"]) if "mouth_crop_x0" in cfg else int(round(40 * scale))
    y0 = int(cfg["mouth_crop_y0"]) if "mouth_crop_y0" in cfg else int(round(24 * scale))
    x1 = int(cfg["mouth_crop_x1"]) if "mouth_crop_x1" in cfg else int(round(184 * scale))
    y1 = int(cfg["mouth_crop_y1"]) if "mouth_crop_y1" in cfg else int(round(115 * scale))

    # The actual lips occupy the lower ~65% of the supervised mouth crop.
    # Keep the upper part (nose/philtrum) untouched.
    lip_y0 = int(round(y0 + 0.35 * (y1 - y0)))
    lip_y1 = min(size - 1, int(round(y1 + 0.06 * (y1 - y0))))
    core = np.zeros((size, size), np.float32)
    cv2.rectangle(core, (max(0, x0), max(0, lip_y0)),
                  (min(size - 1, x1), lip_y1), 1.0, -1)
    feather = max(1, int(round(4 * scale)))
    matte = cv2.GaussianBlur(core, (0, 0), feather)[..., None]

    mirrored = cv2.flip(generated_crop, 1).astype(np.float32)
    original = generated_crop.astype(np.float32)
    symmetric = 0.5 * (original + mirrored)
    amount = matte * strength
    return np.clip(original * (1.0 - amount) + symmetric * amount, 0, 255).astype(np.uint8)


def generate_frames_tflite(
    model_path: Path,
    frames: list[np.ndarray],
    features: np.ndarray,
    total_frames: int,
    cfg: dict,
) -> tuple[list[np.ndarray], list[float]]:
    """Run the exported fixed-batch NCHW TFLite lip model."""
    import tensorflow as tf

    interpreter = tf.lite.Interpreter(model_path=str(model_path), num_threads=4)
    interpreter.allocate_tensors()
    inputs = interpreter.get_input_details()
    outputs = interpreter.get_output_details()
    image_size = int(cfg["image_size"])
    image_shape = (1, 3, image_size, image_size)
    image_input = next(x for x in inputs if tuple(x["shape"]) == image_shape)
    audio_input = next(x for x in inputs if tuple(x["shape"]) == (1, 16, 512))
    if tuple(outputs[0]["shape"]) != image_shape:
        raise ValueError(f"Unexpected TFLite output shape: {outputs[0]['shape']}")

    generated_frames: list[np.ndarray] = []
    timings_ms: list[float] = []
    for frame_index in range(total_frames):
        bgr = frames[min(frame_index, len(frames) - 1)]
        rgb = cv2.cvtColor(bgr, cv2.COLOR_BGR2RGB).astype(np.float32)
        image_nchw = np.ascontiguousarray(rgb.transpose(2, 0, 1)[None])
        context = np.ascontiguousarray(audio_context(features, frame_index, cfg)[None])
        interpreter.set_tensor(image_input["index"], image_nchw)
        interpreter.set_tensor(audio_input["index"], context)
        started = time.perf_counter()
        interpreter.invoke()
        timings_ms.append((time.perf_counter() - started) * 1000.0)
        result = interpreter.get_tensor(outputs[0]["index"])[0]
        result = np.clip(result, 0.0, 255.0).astype(np.uint8).transpose(1, 2, 0)
        generated_frames.append(cv2.cvtColor(result, cv2.COLOR_RGB2BGR))
    return generated_frames, timings_ms


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--config", type=Path, required=True)
    model_group = parser.add_mutually_exclusive_group(required=True)
    model_group.add_argument("--checkpoint", type=Path)
    model_group.add_argument("--tflite", type=Path)
    parser.add_argument(
        "--residual-scale", type=float, default=None,
        help="Override high-frequency residual strength for checkpoint calibration",
    )
    parser.add_argument(
        "--source-blur-sigma", type=float, default=None,
        help="Apply the same calibrated Gaussian softness to crop, background and composite",
    )
    parser.add_argument("--input", type=Path, required=True)
    parser.add_argument(
        "--audio-input", type=Path, default=None,
        help="Optional media file supplying audio; defaults to --input",
    )
    parser.add_argument("--output", type=Path, required=True)
    parser.add_argument(
        "--composite-mode",
        choices=("mouth", "full"),
        default="mouth",
        help=("mouth preserves source jaw/cheeks and blends only the generated "
              "speaking area; full reproduces the legacy whole-square paste."),
    )
    parser.add_argument(
        "--mouth-symmetry-strength",
        type=float,
        default=0.0,
        help="Optional 0..1 front-facing lip symmetry correction; disabled by default.",
    )
    parser.add_argument(
        "--composite-box",
        type=str,
        default=None,
        metavar="X0,Y0,X1,Y1",
        help="Override only the inference mouth matte; does not alter training/loss coordinates.",
    )
    parser.add_argument(
        "--fixed-box", type=str, default=None, metavar="X,Y,SIDE",
        help=("Use a calibrated fixed square instead of running face tracking "
              "on every frame; intended for a stable-head silence source."),
    )
    args = parser.parse_args()

    cfg = yaml.safe_load(args.config.read_text(encoding="utf-8"))
    if args.composite_box:
        values = [int(value.strip()) for value in args.composite_box.split(",")]
        if len(values) != 4 or values[2] <= values[0] or values[3] <= values[1]:
            raise ValueError("--composite-box must be X0,Y0,X1,Y1")
        for key, value in zip(
            ("composite_mouth_x0", "composite_mouth_y0", "composite_mouth_x1", "composite_mouth_y1"),
            values,
        ):
            cfg[key] = value
        print(f"[Composite] override box={values}")
    fps = float(cfg["fps"])
    cap = cv2.VideoCapture(str(args.input))
    source_fps = float(cap.get(cv2.CAP_PROP_FPS))
    width = int(cap.get(cv2.CAP_PROP_FRAME_WIDTH))
    height = int(cap.get(cv2.CAP_PROP_FRAME_HEIGHT))
    count = int(cap.get(cv2.CAP_PROP_FRAME_COUNT))
    if abs(source_fps - fps) > 0.01:
        raise ValueError(f"Expected {fps} FPS, received {source_fps}")

    frames = []
    for _ in range(count):
        ok, frame = cap.read()
        if not ok:
            break
        frames.append(frame)
    cap.release()

    fixed_placements = None
    if args.fixed_box:
        values = [int(value.strip()) for value in args.fixed_box.split(",")]
        if len(values) != 3 or values[2] <= 0:
            raise ValueError("--fixed-box must be X,Y,SIDE with SIDE > 0")
        fixed_x, fixed_y, side = values
        fixed_placements = [(fixed_x, fixed_y, side)] * len(frames)
        boxes = None
        print(f"[Crop] calibrated fixed box x={fixed_x} y={fixed_y} side={side}")
    else:
        model_path = PROJECT / "models" / "face_landmarker.task"
        detections = []
        with make_landmarker(model_path) as landmarker:
            for index, frame in enumerate(frames):
                detections.append(
                    detect_lower_face(landmarker, frame, int(round(index * 1000.0 / fps)))
                )
        boxes = interpolate_missing(detections)
        if boxes is None or len(boxes) != len(frames):
            raise RuntimeError("Face tracking failed")
        boxes = smooth_centers(boxes)
        detected_side = int(round(statistics.median(item.side for item in boxes)))
        crop_scale = float(cfg.get("inference_crop_scale", 1.0))
        side = max(64, int(round(detected_side * crop_scale)))
        print(f"[Crop] detected_side={detected_side} scale={crop_scale:.4f} final_side={side}")

    blur_sigma = (
        float(args.source_blur_sigma)
        if args.source_blur_sigma is not None
        else float(cfg.get("inference_source_blur_sigma", 0.0))
    )
    if blur_sigma > 0:
        frames = [
            cv2.GaussianBlur(
                frame, (0, 0), sigmaX=blur_sigma, sigmaY=blur_sigma,
                borderType=cv2.BORDER_REFLECT,
            )
            for frame in frames
        ]
        print(f"[Source] Gaussian blur sigma={blur_sigma}")

    crops = []
    placements = []
    placements_source = fixed_placements or [
        (round(box.cx) - side // 2, round(box.cy) - side // 2, side)
        for box in boxes
    ]
    for frame, (fixed_x, fixed_y, fixed_side) in zip(frames, placements_source):
        crop, x, y = crop_with_padding(
            frame, fixed_x + fixed_side / 2.0, fixed_y + fixed_side / 2.0, fixed_side
        )
        # Exact Android runtime convention: filtered bilinear resize into and
        # out of the selected 128px/224px model profile.
        image_size = int(cfg["image_size"])
        crops.append(
            cv2.resize(crop, (image_size, image_size), interpolation=cv2.INTER_LINEAR)
        )
        placements.append((x, y, fixed_side))

    args.output.parent.mkdir(parents=True, exist_ok=True)
    audio = args.output.with_suffix(".source_audio_24k.wav")
    audio_input = args.audio_input if args.audio_input is not None else args.input
    subprocess.run([
        "ffmpeg", "-loglevel", "error", "-y", "-i", str(audio_input),
        "-vn", "-ac", "1", "-ar", "24000", "-c:a", "pcm_s16le", str(audio),
    ], check=True)
    features, duration = audio_features(audio, cfg)
    total = min(len(frames), int(round(duration * fps)))
    if args.tflite is not None:
        generated, timings_ms = generate_frames_tflite(
            args.tflite, crops, features, total, cfg
        )
        print(
            f"[TFLite] frames={len(timings_ms)} "
            f"mean={statistics.mean(timings_ms):.2f}ms "
            f"median={statistics.median(timings_ms):.2f}ms "
            f"p95={float(np.percentile(timings_ms, 95)):.2f}ms"
        )
    else:
        generator = load_generator(args.checkpoint, cfg)
        if args.residual_scale is not None:
            if not getattr(generator, "use_high_frequency_refiner", False):
                raise ValueError("--residual-scale requires a checkpoint with the texture refiner")
            generator.high_frequency_residual_scale = float(args.residual_scale)
            print(f"[PyTorch] high_frequency_residual_scale={args.residual_scale}")
        generated = generate_frames(generator, crops, features, total, cfg)

    if args.mouth_symmetry_strength > 0:
        generated = [
            symmetrize_generated_lips(frame, cfg, args.mouth_symmetry_strength)
            for frame in generated
        ]

    lossless = args.output.with_suffix(".lossless.avi")
    writer = cv2.VideoWriter(
        str(lossless), cv2.VideoWriter_fourcc(*"FFV1"), fps, (width, height)
    )
    if not writer.isOpened():
        raise RuntimeError("Cannot open lossless output")
    for frame, model_crop, (x, y, size) in zip(frames, generated, placements):
        source_crop, _, _ = crop_with_padding(frame, x + size / 2.0, y + size / 2.0, size)
        generated_patch = cv2.resize(model_crop, (size, size), interpolation=cv2.INTER_LINEAR)
        if args.composite_mode == "mouth":
            patch = composite_generated_mouth(source_crop, generated_patch, cfg)
        else:
            patch = generated_patch
        x0, y0 = max(0, x), max(0, y)
        x1, y1 = min(width, x + size), min(height, y + size)
        if x1 > x0 and y1 > y0:
            sx0, sy0 = x0 - x, y0 - y
            frame[y0:y1, x0:x1] = patch[sy0:sy0 + y1 - y0, sx0:sx0 + x1 - x0]
        writer.write(frame)
    writer.release()

    subprocess.run([
        "ffmpeg", "-loglevel", "error", "-y", "-i", str(lossless), "-i", str(audio),
        "-c:v", "libx264", "-crf", "16", "-preset", "slow", "-pix_fmt", "yuv420p",
        "-c:a", "aac", "-shortest", str(args.output),
    ], check=True)
    lossless.unlink(missing_ok=True)
    print(args.output.resolve())


if __name__ == "__main__":
    main()
