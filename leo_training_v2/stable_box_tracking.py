"""Stable lower-face boxes shared by dataset preparation and inference.

The visible crop must not follow the lips or chin: those landmarks move with
speech and make the model see the nose in a different local coordinate on
every mouth pose.  We only use the old mouth/chin formula once to determine a
robust clip-level offset.  Per-frame motion then comes exclusively from the
cheeks and nose, matching Praktika's fixed-size interpolated box behaviour.
"""

from __future__ import annotations

import math
from dataclasses import dataclass
from pathlib import Path

import cv2
import mediapipe as mp
import numpy as np
from mediapipe.tasks import python
from mediapipe.tasks.python import vision


LEFT_CHEEK = 234
RIGHT_CHEEK = 454
FACE_TOP = 10
CHIN = 152
NOSE_TIP = 1
UPPER_LIP = 13
LOWER_LIP = 14


@dataclass
class Detection:
    cx: float
    cy: float
    side: float
    detected: bool
    anchor_x: float
    anchor_y: float


def make_landmarker(model_path: Path) -> vision.FaceLandmarker:
    return vision.FaceLandmarker.create_from_options(
        vision.FaceLandmarkerOptions(
            base_options=python.BaseOptions(model_asset_path=str(model_path)),
            running_mode=vision.RunningMode.VIDEO,
            num_faces=1,
            min_face_detection_confidence=0.25,
            min_face_presence_confidence=0.25,
            min_tracking_confidence=0.25,
            output_face_blendshapes=False,
            output_facial_transformation_matrixes=False,
        )
    )


def detect_lower_face(
    landmarker: vision.FaceLandmarker, frame_bgr: np.ndarray, timestamp_ms: int
) -> Detection | None:
    height, width = frame_bgr.shape[:2]
    rgb = cv2.cvtColor(frame_bgr, cv2.COLOR_BGR2RGB)
    result = landmarker.detect_for_video(
        mp.Image(image_format=mp.ImageFormat.SRGB, data=rgb), timestamp_ms
    )
    if not result.face_landmarks:
        return None
    landmarks = result.face_landmarks[0]

    def point(index: int) -> tuple[float, float]:
        return landmarks[index].x * width, landmarks[index].y * height

    left_x, left_y = point(LEFT_CHEEK)
    right_x, right_y = point(RIGHT_CHEEK)
    top_x, top_y = point(FACE_TOP)
    chin_x, chin_y = point(CHIN)
    upper_x, upper_y = point(UPPER_LIP)
    lower_x, lower_y = point(LOWER_LIP)
    nose_x, nose_y = point(NOSE_TIP)

    face_width = math.hypot(right_x - left_x, right_y - left_y)
    face_height = math.hypot(chin_x - top_x, chin_y - top_y)
    mouth_x = (upper_x + lower_x) * 0.5
    mouth_y = (upper_y + lower_y) * 0.5

    # This is only the nominal framing used to find one median offset per clip.
    # It is never used as the per-frame tracking centre.
    nominal_cx = (left_x + right_x) * 0.5 * 0.35 + mouth_x * 0.65
    nominal_cy = mouth_y + 0.42 * (chin_y - mouth_y)
    side = max(face_width * 0.72, face_height * 0.62)

    # Cheek midpoint is stable horizontally; nose tip is stable vertically.
    anchor_x = (left_x + right_x) * 0.5
    anchor_y = nose_y
    return Detection(nominal_cx, nominal_cy, side, True, anchor_x, anchor_y)


def interpolate_missing(values: list[Detection | None]) -> list[Detection] | None:
    valid = [index for index, value in enumerate(values) if value is not None]
    if not valid:
        return None
    result = values[:]

    def clone(value: Detection, detected: bool) -> Detection:
        return Detection(
            value.cx, value.cy, value.side, detected, value.anchor_x, value.anchor_y
        )

    first, last = valid[0], valid[-1]
    for index in range(first):
        result[index] = clone(result[first], False)  # type: ignore[arg-type]
    for index in range(last + 1, len(result)):
        result[index] = clone(result[last], False)  # type: ignore[arg-type]
    for start, end in zip(valid, valid[1:]):
        left = result[start]
        right = result[end]
        assert left is not None and right is not None
        for index in range(start + 1, end):
            ratio = (index - start) / (end - start)
            result[index] = Detection(
                left.cx + (right.cx - left.cx) * ratio,
                left.cy + (right.cy - left.cy) * ratio,
                left.side + (right.side - left.side) * ratio,
                False,
                left.anchor_x + (right.anchor_x - left.anchor_x) * ratio,
                left.anchor_y + (right.anchor_y - left.anchor_y) * ratio,
            )
    return [value for value in result if value is not None]


def smooth_centers(values: list[Detection]) -> list[Detection]:
    """Produce fixed-framing boxes whose motion excludes lips and chin."""
    offset_x = float(np.median([value.cx - value.anchor_x for value in values]))
    offset_y = float(np.median([value.cy - value.anchor_y for value in values]))
    xs = np.asarray([value.anchor_x + offset_x for value in values], np.float32)
    ys = np.asarray([value.anchor_y + offset_y for value in values], np.float32)

    # Remove landmark jitter while retaining genuine small head movement.
    for coordinates in (xs, ys):
        padded = np.pad(coordinates, (2, 2), mode="edge")
        coordinates[:] = [np.median(padded[i : i + 5]) for i in range(len(coordinates))]
        for index in range(1, len(coordinates)):
            coordinates[index] = 0.45 * coordinates[index] + 0.55 * coordinates[index - 1]

    median_side = float(np.median([value.side for value in values]))
    return [
        Detection(
            float(xs[index]), float(ys[index]), median_side, value.detected,
            value.anchor_x, value.anchor_y,
        )
        for index, value in enumerate(values)
    ]


def crop_with_padding(
    frame: np.ndarray, cx: float, cy: float, side: int
) -> tuple[np.ndarray, int, int]:
    half = side // 2
    x = int(round(cx)) - half
    y = int(round(cy)) - half
    height, width = frame.shape[:2]
    left, top = max(0, -x), max(0, -y)
    right, bottom = max(0, x + side - width), max(0, y + side - height)
    if left or top or right or bottom:
        frame = cv2.copyMakeBorder(
            frame, top, bottom, left, right, cv2.BORDER_REFLECT_101
        )
        x += left
        y += top
    return frame[y : y + side, x : x + side], x - left, y - top
