"""Prepare and train the Stella avatar with the production 224px profile first.

The two model sizes are deliberately separate stages.  A compact 128px model
is never trained until the accepted 224px checkpoint exists, preventing a
low-resolution run from becoming the accidental production baseline.
"""

from __future__ import annotations

import argparse
import subprocess
import sys
from pathlib import Path


ROOT = Path(__file__).resolve().parent
SOURCE_ROOT = Path(
    r"C:\Users\ACER\Downloads\DriverHocLieuSV_2024-5-8\DriverHocLieuSV_2024-5-8\dataTrainAiCharacter\Character Stella"
)
SOURCE_ZIP = SOURCE_ROOT / "avatar-videos-female2-300-series-300videos.zip"
PENDING_ROOT = ROOT / "dataset_stella_v2_pending_review"
DATASET_ROOT = ROOT / "dataset_stella_v2_clean"
RUN_224 = ROOT / "character_runs" / "stella_224"
# Keep the previous 3-epoch transfer run for audit.  This run starts its own
# 15-epoch 128px schedule from the 224px weights.
RUN_128 = ROOT / "character_runs" / "stella_128_full15"
HOLDOUTS = ("stella_0299", "stella_0300")


def run(*command: str) -> None:
    print("\n[Stella] " + subprocess.list2cmdline(list(command)), flush=True)
    subprocess.run(list(command), cwd=ROOT, check=True)


def prepare() -> None:
    if not SOURCE_ZIP.is_file():
        raise FileNotFoundError(f"Missing Stella source archive: {SOURCE_ZIP}")
    run(
        sys.executable, "prepare_new_avatar_pending_review.py",
        "--output-root", str(PENDING_ROOT),
        "--source", "stella", str(SOURCE_ZIP),
    )
    command = [
        sys.executable, "build_new_avatar_dataset.py",
        "--pending-root", str(PENDING_ROOT),
        "--output-root", str(DATASET_ROOT),
        "--generic-groups",
        # Stella is framed farther away than Leo; this makes the lower face
        # occupy the same useful part of the fixed 224x224 tensor.
        "--crop-scale", "0.85",
        # Do not remove individual smooth synthetic-avatar frames.  Removing
        # them would create holes in a clip and break frame/audio alignment.
        "--min-blur-score", "0",
    ]
    for clip in HOLDOUTS:
        command.extend(("--holdout-clip", clip))
    # Both were visually checked: head position is stable and the coarse
    # full-frame metric was triggered by natural eye/mouth changes.
    command.extend(("--accept-flagged-clip", "stella_0106"))
    command.extend(("--accept-flagged-clip", "stella_0229"))
    run(*command)


def train_224() -> None:
    if not (DATASET_ROOT / "dataset_summary.json").is_file():
        raise FileNotFoundError("Run --stage prepare successfully before training Stella 224px")
    run(
        sys.executable, "train_new_character.py",
        "--name", RUN_224.name,
        "--dataset-root", str(DATASET_ROOT),
        "--image-size", "224",
        "--epochs", "13",
        "--syncnet-epochs", "10",
    )


def train_128() -> None:
    checkpoint = RUN_224 / "checkpoints" / "stage1" / "stage1_best.pt"
    if not checkpoint.is_file():
        raise FileNotFoundError("Train/accept the Stella 224px checkpoint before starting 128px")
    run(
        sys.executable, "train_new_character.py",
        "--name", RUN_128.name,
        "--dataset-root", str(DATASET_ROOT),
        "--image-size", "128",
        "--init-checkpoint", str(checkpoint),
        "--epochs", "15",
        "--syncnet-epochs", "10",
    )


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument(
        "--stage",
        choices=("prepare", "train-224", "train-128", "all-224"),
        default="prepare",
        help="Defaults to data preparation only; all-224 prepares then trains the 224px model.",
    )
    args = parser.parse_args()
    if args.stage in ("prepare", "all-224"):
        prepare()
    if args.stage in ("train-224", "all-224"):
        train_224()
    if args.stage == "train-128":
        train_128()


if __name__ == "__main__":
    main()
