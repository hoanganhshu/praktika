"""Create a short 128px boundary/source-preservation refinement run."""

from __future__ import annotations

import argparse
from pathlib import Path

import yaml


ROOT = Path(__file__).resolve().parent


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--source-config", type=Path, required=True)
    parser.add_argument("--resume", type=Path, required=True)
    parser.add_argument("--name", default="leo_v6_128_boundary_refine")
    parser.add_argument("--end-epoch", type=int, default=18)
    args = parser.parse_args()

    source_config = args.source_config.resolve()
    resume = args.resume.resolve()
    if not source_config.is_file() or not resume.is_file():
        raise FileNotFoundError("Source config and resume checkpoint must exist")
    cfg = yaml.safe_load(source_config.read_text(encoding="utf-8"))
    if int(cfg.get("image_size", 0)) != 128:
        raise ValueError("Boundary refinement requires an existing 128px run")

    run_dir = (ROOT / "character_runs" / args.name).resolve()
    if (run_dir / "checkpoints").exists():
        raise FileExistsError(f"Refusing to overwrite checkpoints: {run_dir}")
    run_dir.mkdir(parents=True, exist_ok=True)

    weights = dict(cfg.get("loss_weights", {}))
    weights.update({
        "boundary_identity": 80.0,
        "source_preservation": 8.0,
        "learned_mask_preservation": 2.0,
        # Preserve the already learned audio response; this pass is for the
        # pasted-square perimeter and stable upper/lateral anatomy.
        "sync": 0.10,
        "audio_contrastive": 0.01,
    })
    cfg.update({
        "checkpoint_dir": str(run_dir / "checkpoints"),
        "output_dir": str(run_dir / "outputs"),
        # Reuse the already verified 128 SyncNet and precomputed embeddings.
        "stage1_epochs": int(args.end_epoch),
        "stage1_lr_g": 2.0e-5,
        "stage1_lr_scheduler": "cosine",
        "resume_reset_optimizer": True,
        "resume_seed_is_comparable": False,
        "regenerate_feather_on_resume": True,
        "freeze_visual_backbone": True,
        "decoder_trainable_modules": [
            "mask_head", "source_detail", "output_fusion", "out_conv",
        ],
        "boundary_loss_width": 20,
        "loss_weights": weights,
        "sync_weight_schedule": {1: 0.10},
        "audio_contrastive_weight_schedule": {1: 0.01},
        "best_model_sync_weight": 1.0,
        "best_model_boundary_weight": 12.0,
        "best_model_nose_source_weight": 0.5,
        "best_model_detail_weight": 0.5,
        "best_model_quality_guard": False,
    })
    config_path = run_dir / "config.yaml"
    config_path.write_text(
        yaml.safe_dump(cfg, sort_keys=False, allow_unicode=True),
        encoding="utf-8",
    )
    print(config_path)
    print(
        f'python .\\train_stage1.py --config "{config_path}" '
        f'--resume "{resume}"'
    )


if __name__ == "__main__":
    main()
