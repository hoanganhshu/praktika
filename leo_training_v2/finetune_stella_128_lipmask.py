"""Refine Stella 128 after preventing source-detail leakage into the lips."""

from __future__ import annotations

import argparse
import subprocess
import sys
from pathlib import Path

import yaml


ROOT = Path(__file__).resolve().parent
SOURCE_RUN = ROOT / "character_runs" / "stella_128_full15"
REFINE_RUN = ROOT / "character_runs" / "stella_128_lipmask_refine"
SOURCE_CHECKPOINT = SOURCE_RUN / "checkpoints" / "stage1" / "stage1_epoch_015.pt"


def build_config() -> Path:
    source_config = SOURCE_RUN / "config.yaml"
    if not source_config.is_file() or not SOURCE_CHECKPOINT.is_file():
        raise FileNotFoundError("Missing completed Stella 128 run or epoch-15 checkpoint")
    cfg = yaml.safe_load(source_config.read_text(encoding="utf-8"))
    cfg.update(
        {
            "checkpoint_dir": str(REFINE_RUN / "checkpoints"),
            "output_dir": str(REFINE_RUN / "outputs"),
            # Epoch 16..20 are five new refinement epochs after epoch 15.
            "stage1_epochs": 20,
            "resume_start_epoch": 16,
            "resume_reset_optimizer": True,
            "resume_seed_is_comparable": False,
            "stage1_lr_g": 2.0e-5,
            "freeze_visual_backbone": True,
            "decoder_trainable_modules": [
                "mask_head",
                "source_detail",
                "up5",
                "output_fusion",
                "out_conv",
            ],
            # Measured Stella 128 lip envelope is x=24..102, y=33..56.
            # Include a safe margin while retaining source detail on nose/jaw.
            "exclude_source_detail_from_lips": True,
            "source_detail_lip_x0": 21,
            "source_detail_lip_y0": 29,
            "source_detail_lip_x1": 107,
            "source_detail_lip_y1": 69,
            "source_detail_lip_feather": 3,
            # Prefer checkpoints that are both synchronized and demonstrably
            # responsive to audio instead of selecting a nearly static mouth.
            "best_model_audio_response_weight": 0.35,
            "sync_weight_schedule": {16: 0.10, 18: 0.13, 20: 0.15},
            "audio_contrastive_weight_schedule": {16: 0.01, 18: 0.02, 20: 0.03},
            "stage2_init_checkpoint": str(
                REFINE_RUN / "checkpoints" / "stage1" / "stage1_best.pt"
            ),
        }
    )
    REFINE_RUN.mkdir(parents=True, exist_ok=True)
    config_path = REFINE_RUN / "config.yaml"
    config_path.write_text(
        yaml.safe_dump(cfg, sort_keys=False, allow_unicode=True), encoding="utf-8"
    )
    return config_path


def run(command: list[str], dry_run: bool) -> None:
    print("[Stella 128 lip-mask] " + subprocess.list2cmdline(command), flush=True)
    if not dry_run:
        subprocess.run(command, cwd=ROOT, check=True)


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--dry-run", action="store_true")
    args = parser.parse_args()
    cfg = build_config()
    py = sys.executable
    run(
        [
            py,
            "train_stage1.py",
            "--config",
            str(cfg),
            "--resume",
            str(SOURCE_CHECKPOINT),
        ],
        args.dry_run,
    )
    best = REFINE_RUN / "checkpoints" / "stage1" / "stage1_best.pt"
    run(
        [
            py,
            "export_tflite.py",
            "--config",
            str(cfg),
            "--checkpoint",
            str(best),
            "--output-dir",
            str(REFINE_RUN / "export_best"),
        ],
        args.dry_run,
    )


if __name__ == "__main__":
    main()
