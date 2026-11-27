"""Fine-tune Stella 128 after removing source-mouth encoder shortcuts."""

from __future__ import annotations

import argparse
import subprocess
import sys
from pathlib import Path

import yaml


ROOT = Path(__file__).resolve().parent
SOURCE_RUN = ROOT / "character_runs" / "stella_128_full15"
TARGET_RUN = ROOT / "character_runs" / "stella_128_skipmask_refine"
SOURCE_CHECKPOINT = SOURCE_RUN / "checkpoints" / "stage1" / "stage1_epoch_015.pt"


def build_config() -> Path:
    cfg = yaml.safe_load((SOURCE_RUN / "config.yaml").read_text(encoding="utf-8"))
    cfg.update(
        {
            "output_dir": str(TARGET_RUN / "outputs"),
            "checkpoint_dir": str(TARGET_RUN / "checkpoints"),
            "stage1_epochs": 22,
            "resume_start_epoch": 16,
            "resume_reset_optimizer": True,
            "resume_seed_is_comparable": False,
            "stage1_lr_g": 2.0e-5,
            "freeze_visual_backbone": True,
            "decoder_trainable_modules": [
                "mask_head",
                "source_detail",
                "up1",
                "up2",
                "up3",
                "up4",
                "up5",
                "output_fusion",
                "out_conv",
            ],
            "exclude_source_detail_from_lips": True,
            "exclude_skip_detail_from_lips": True,
            "skip_lip_exclusion_levels": 3,
            "source_detail_lip_x0": 21,
            "source_detail_lip_y0": 29,
            "source_detail_lip_x1": 107,
            "source_detail_lip_y1": 69,
            "source_detail_lip_feather": 3,
            "best_model_audio_response_weight": 0.35,
            "sync_weight_schedule": {16: 0.08, 18: 0.11, 20: 0.13, 22: 0.15},
            "audio_contrastive_weight_schedule": {
                16: 0.01,
                18: 0.015,
                20: 0.02,
                22: 0.025,
            },
            "stage2_init_checkpoint": str(
                TARGET_RUN / "checkpoints" / "stage1" / "stage1_best.pt"
            ),
        }
    )
    TARGET_RUN.mkdir(parents=True, exist_ok=True)
    path = TARGET_RUN / "config.yaml"
    path.write_text(yaml.safe_dump(cfg, sort_keys=False, allow_unicode=True), encoding="utf-8")
    return path


def run(command: list[str], dry_run: bool) -> None:
    print("[Stella 128 skip-mask]", subprocess.list2cmdline(command), flush=True)
    if not dry_run:
        subprocess.run(command, cwd=ROOT, check=True)


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--dry-run", action="store_true")
    args = parser.parse_args()
    if not SOURCE_CHECKPOINT.exists():
        raise FileNotFoundError(SOURCE_CHECKPOINT)
    config = build_config()
    run(
        [
            sys.executable,
            "train_stage1.py",
            "--config",
            str(config),
            "--resume",
            str(SOURCE_CHECKPOINT),
        ],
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
