"""Retrain Stella 128 from scratch with native mouth-loss coordinates."""

from __future__ import annotations

import argparse
import subprocess
import sys
from pathlib import Path

import yaml


ROOT = Path(__file__).resolve().parent
SOURCE_RUN = ROOT / "character_runs" / "stella_128_full15"
TARGET_RUN = ROOT / "character_runs" / "stella_128_corrected"


def build_config() -> Path:
    cfg = yaml.safe_load((SOURCE_RUN / "config.yaml").read_text(encoding="utf-8"))
    cfg.update(
        {
            "output_dir": str(TARGET_RUN / "outputs"),
            "checkpoint_dir": str(TARGET_RUN / "checkpoints"),
            "syncnet_checkpoint": str(
                TARGET_RUN / "checkpoints" / "syncnet" / "syncnet_best.pt"
            ),
            "stage2_init_checkpoint": str(
                TARGET_RUN / "checkpoints" / "stage1" / "stage1_best.pt"
            ),
            "mouth_crop_coordinate_space": "native",
            "stage1_epochs": 15,
            "resume_start_epoch": 1,
            "freeze_visual_backbone": False,
            "decoder_trainable_modules": [],
            "exclude_source_detail_from_lips": False,
            "exclude_skip_detail_from_lips": False,
            "best_model_audio_response_weight": 0.35,
        }
    )
    TARGET_RUN.mkdir(parents=True, exist_ok=True)
    path = TARGET_RUN / "config.yaml"
    path.write_text(
        yaml.safe_dump(cfg, sort_keys=False, allow_unicode=True),
        encoding="utf-8",
    )
    return path


def run(command: list[str], dry_run: bool) -> None:
    print("[Stella 128 corrected]", subprocess.list2cmdline(command), flush=True)
    if not dry_run:
        subprocess.run(command, cwd=ROOT, check=True)


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--dry-run", action="store_true")
    args = parser.parse_args()
    config = build_config()

    # The old SyncNet was trained with the same incorrectly shifted mouth
    # crop, so it must also be rebuilt before generator training.
    run(
        [sys.executable, "train_syncnet.py", "--config", str(config), "--epochs", "10"],
        args.dry_run,
    )
    run(
        [sys.executable, "train_stage1.py", "--config", str(config)],
        args.dry_run,
    )
    run(
        [
            sys.executable,
            "export_tflite.py",
            "--config",
            str(config),
            "--checkpoint",
            str(TARGET_RUN / "checkpoints" / "stage1" / "stage1_best.pt"),
            "--output-dir",
            str(TARGET_RUN / "export_best"),
        ],
        args.dry_run,
    )


if __name__ == "__main__":
    main()
