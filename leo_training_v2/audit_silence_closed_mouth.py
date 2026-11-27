"""Measure whether low-energy dataset frames actually show closed lips."""

from __future__ import annotations

import argparse
import json
from concurrent.futures import ThreadPoolExecutor, as_completed
from pathlib import Path

import cv2
import mediapipe as mp
import numpy as np
import pandas as pd
import soundfile as sf
from mediapipe.tasks import python
from mediapipe.tasks.python import vision


def landmarker(model: Path) -> vision.FaceLandmarker:
    return vision.FaceLandmarker.create_from_options(vision.FaceLandmarkerOptions(
        base_options=python.BaseOptions(model_asset_path=str(model)),
        running_mode=vision.RunningMode.VIDEO,
        num_faces=1,
        min_face_detection_confidence=0.25,
        min_face_presence_confidence=0.25,
        min_tracking_confidence=0.25,
    ))


def audit_clip(clip: dict, root: Path, model: Path, stride: int) -> list[dict]:
    video_id = str(clip["clip_id"])
    rows = pd.read_csv(root / "manifests" / f"{video_id}.csv").sort_values("frame_index")
    audio, sr = sf.read(root / str(rows.iloc[0]["audio_path"]), dtype="float32")
    if audio.ndim > 1:
        audio = audio.mean(axis=1)
    capture = cv2.VideoCapture(str(clip["source"]))
    capture.set(cv2.CAP_PROP_POS_FRAMES, int(rows.iloc[0]["source_frame_index"]))
    output = []
    with landmarker(model) as detector:
        for local_index, row in enumerate(rows.itertuples(index=False)):
            ok, frame = capture.read()
            if not ok:
                break
            if local_index % stride:
                continue
            result = detector.detect_for_video(
                mp.Image(image_format=mp.ImageFormat.SRGB, data=cv2.cvtColor(frame, cv2.COLOR_BGR2RGB)),
                int(round(local_index * 1000.0 / 24.0)),
            )
            if not result.face_landmarks:
                continue
            points = result.face_landmarks[0]
            lip_gap = np.hypot(points[13].x - points[14].x, points[13].y - points[14].y)
            lip_width = np.hypot(points[61].x - points[291].x, points[61].y - points[291].y)
            openness = float(lip_gap / max(lip_width, 1e-8))
            center = int(round(int(row.frame_index) / 24.0 * sr))
            radius = int(round(0.02 * sr))
            segment = audio[max(0, center - radius):min(len(audio), center + radius)]
            rms = float(np.sqrt(np.mean(segment * segment) + 1e-12)) if len(segment) else 0.0
            output.append({
                "video_id": video_id,
                "frame_index": int(row.frame_index),
                "dbfs": float(20.0 * np.log10(rms + 1e-12)),
                "lip_openness": openness,
            })
    capture.release()
    return output


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--dataset-root", type=Path, required=True)
    parser.add_argument("--model", type=Path, required=True)
    parser.add_argument("--stride", type=int, default=6)
    parser.add_argument("--workers", type=int, default=4)
    parser.add_argument("--output", type=Path, required=True)
    args = parser.parse_args()
    clips = json.loads((args.dataset_root / "clips.json").read_text(encoding="utf-8"))
    rows = []
    with ThreadPoolExecutor(max_workers=args.workers) as pool:
        futures = [pool.submit(audit_clip, clip, args.dataset_root, args.model, args.stride) for clip in clips]
        for number, future in enumerate(as_completed(futures), 1):
            rows.extend(future.result())
            if number % 25 == 0:
                print(f"audited {number}/{len(clips)}", flush=True)
    frame = pd.DataFrame(rows)
    silent = frame[frame["dbfs"] < -40.0]
    active = frame[frame["dbfs"] >= -40.0]
    summary = {
        "sampled_frames": int(len(frame)),
        "silent_frames": int(len(silent)),
        "silent_fraction": float(len(silent) / max(1, len(frame))),
        "silent_openness_quantiles": {str(q): float(silent["lip_openness"].quantile(q)) for q in (0.1, 0.25, 0.5, 0.75, 0.9)},
        "active_openness_quantiles": {str(q): float(active["lip_openness"].quantile(q)) for q in (0.1, 0.25, 0.5, 0.75, 0.9)},
        "silent_closed_below_0.05": int((silent["lip_openness"] < 0.05).sum()),
        "silent_closed_fraction_below_0.05": float((silent["lip_openness"] < 0.05).mean()),
    }
    args.output.parent.mkdir(parents=True, exist_ok=True)
    frame.to_csv(args.output.with_suffix(".csv"), index=False)
    args.output.write_text(json.dumps(summary, indent=2), encoding="utf-8")
    print(json.dumps(summary, indent=2))


if __name__ == "__main__":
    main()
