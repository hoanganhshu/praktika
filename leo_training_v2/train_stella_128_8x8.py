"""Train the corrected Stella 128 profile with an 8x8 visual bottleneck."""

from __future__ import annotations

import argparse
import subprocess
import sys
from pathlib import Path

import yaml


ROOT = Path(__file__).resolve().parent
SOURCE_RUN = ROOT / "character_runs" / "stella_128_corrected"
TARGET_RUN = ROOT / "character_runs" / "stella_128_8x8"
SYNCNET = SOURCE_RUN / "checkpoints" / "syncnet" / "syncnet_best.pt"


def build_config() -> Path:
    if not SYNCNET.exists():
        raise FileNotFoundError(f"Corrected SyncNet is missing: {SYNCNET}")
    cfg = yaml.safe_load((SOURCE_RUN / "config.yaml").read_text(encoding="utf-8"))
    cfg.update(
        {
            "output_dir": str(TARGET_RUN / "outputs"),
            "checkpoint_dir": str(TARGET_RUN / "checkpoints"),
            "syncnet_checkpoint": str(SYNCNET),
            "stage2_init_checkpoint": str(
                TARGET_RUN / "checkpoints" / "stage1" / "stage1_best.pt"
            ),
            "compact_128_preserve_8x8": True,
            "mouth_crop_coordinate_space": "native",
            "stage1_epochs": 15,
            "resume_start_epoch": 1,
            "freeze_visual_backbone": False,
            "decoder_trainable_modules": [],
            "exclude_source_detail_from_lips": True,
            "exclude_skip_detail_from_lips": True,
            "skip_lip_exclusion_levels": 3,
            "source_detail_lip_x0": 21,
            "source_detail_lip_y0": 29,
            "source_detail_lip_x1": 107,
            "source_detail_lip_y1": 69,
            "source_detail_lip_feather": 3,
            "best_model_audio_response_weight": 0.35,
        }
    )
    TARGET_RUN.mkdir(parents=True, exist_ok=True)
    path = TARGET_RUN / "config.yaml"
    path.write_text(
        yaml.safe_dump(cfg, sort_keys=False, allow_unicode=True), encoding="utf-8"
    )
    return path


def run(command: list[str], dry_run: bool) -> None:
    print("[Stella 128 8x8]", subprocess.list2cmdline(command), flush=True)
    if not dry_run:
        subprocess.run(command, cwd=ROOT, check=True)


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--dry-run", action="store_true")
    args = parser.parse_args()
    config = build_config()
    run([sys.executable, "train_stage1.py", "--config", str(config)], args.dry_run)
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
