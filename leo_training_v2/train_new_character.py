"""One-command clean-dataset -> SyncNet -> generator -> TFLite pipeline."""

from __future__ import annotations

import argparse
import csv
import json
import re
import subprocess
import sys
from pathlib import Path

import cv2
import yaml


ROOT = Path(__file__).resolve().parent
REQUIRED_COLUMNS = {
    "video_id", "frame_index", "crop_path", "audio_path", "quality_ok",
    "excluded_reason", "split", "source_crop_path",
}


def safe_name(value: str) -> str:
    result = re.sub(r"[^A-Za-z0-9_-]+", "_", value.strip()).strip("_")
    if not result:
        raise ValueError("Character name must contain a letter or number")
    return result.lower()


def run(command: list[str], dry_run: bool) -> None:
    print("\n[Pipeline] " + subprocess.list2cmdline(command), flush=True)
    if not dry_run:
        subprocess.run(command, cwd=ROOT, check=True)


def validate_dataset(dataset_root: Path, pairs_dir: Path) -> dict:
    problems: list[str] = []
    stats: dict[str, dict[str, int]] = {}
    for split in ("train", "validation", "test"):
        csv_path = pairs_dir / f"{split}.csv"
        if not csv_path.is_file():
            problems.append(f"missing CSV: {csv_path}")
            continue
        with csv_path.open("r", encoding="utf-8-sig", newline="") as handle:
            reader = csv.DictReader(handle)
            missing = REQUIRED_COLUMNS - set(reader.fieldnames or [])
            if missing:
                problems.append(f"{csv_path.name}: missing columns {sorted(missing)}")
                continue
            rows = list(reader)
        stats[split] = {"rows": len(rows), "videos": len({r["video_id"] for r in rows})}
        if not rows:
            problems.append(f"{csv_path.name}: no rows")
            continue
        sample_step = max(1, len(rows) // 200)
        for index, row in enumerate(rows):
            for column in ("crop_path", "source_crop_path"):
                image_path = dataset_root / row[column]
                if not image_path.is_file():
                    problems.append(f"missing image: {image_path}")
                    break
                if index % sample_step == 0:
                    image = cv2.imread(str(image_path), cv2.IMREAD_COLOR)
                    if image is None or image.shape[:2] != (224, 224):
                        problems.append(f"invalid 224x224 image: {image_path}")
                        break
            audio_path = dataset_root / row["audio_path"]
            if not audio_path.is_file():
                problems.append(f"missing audio: {audio_path}")
            if problems:
                break
    if problems:
        raise RuntimeError("Dataset validation failed:\n- " + "\n- ".join(problems[:30]))
    if stats["train"]["videos"] < 2 or stats["validation"]["videos"] < 1:
        raise RuntimeError(f"Dataset split is too small: {stats}")
    return stats


def make_config(args: argparse.Namespace, run_dir: Path) -> Path:
    with args.base_config.open("r", encoding="utf-8") as handle:
        cfg = yaml.safe_load(handle)
    checkpoints = run_dir / "checkpoints"
    dataset_summary_path = args.dataset_root / "dataset_summary.json"
    dataset_summary = (
        json.loads(dataset_summary_path.read_text(encoding="utf-8"))
        if dataset_summary_path.is_file() else {}
    )
    cfg.update({
        "dataset_root": str(args.dataset_root),
        "generator_csv_dir": str(args.pairs_dir),
        "checkpoint_dir": str(checkpoints),
        "output_dir": str(run_dir / "outputs"),
        "audio_embeddings_dir": str(run_dir / "audio_embeddings"),
        "syncnet_checkpoint": str(checkpoints / "syncnet" / "syncnet_best.pt"),
        "syncnet_epochs": args.syncnet_epochs,
        "stage1_epochs": args.epochs,
        "image_size": args.image_size,
        "stage1_lr_g": 1.0e-4,
        # The reference 224px graph is an ~8.1 MB mobile network with 26
        # DEPTHWISE_CONV_2D operators. Never silently fall back to the legacy
        # 34.6 MB generator for a new character.
        "generator_variant": "tama_compact_v1",
        "generator_max_fp32_mb": 10.0,
        "generator_expected_depthwise_ops": 26,
        # The SDK pastes the entire generated rectangle. Reject an export if
        # its outer pixel ring is not effectively identical to the source.
        "export_edge_mae_threshold": 0.05,
        "freeze_visual_backbone": False,
        "decoder_trainable_modules": [],
        "train_high_frequency_refiner_only": False,
        "resume_reset_optimizer": args.init_checkpoint is not None,
        # ``--init-checkpoint`` is a transfer initialization, not a paused
        # run.  Reset the new profile's epoch/loss schedule and do not compare
        # its 128px validation score with the source 224px score.
        "resume_start_epoch": 1 if args.init_checkpoint is not None else None,
        "resume_seed_is_comparable": args.init_checkpoint is None,
        "regenerate_feather_on_resume": args.init_checkpoint is not None,
        "best_model_quality_guard": False,
        "use_sync_loss": True,
        "sync_weight_schedule": {1: 0.0, 3: 0.02, 5: 0.05, 8: 0.10},
        "audio_contrastive_weight_schedule": {1: 0.0, 4: 0.005, 8: 0.01},
        # Tama preserves source texture through its native-resolution detail
        # branch; the legacy post-decoder refiner is not part of that graph.
        "use_high_frequency_refiner": False,
        "high_frequency_residual_scale": 0.0,
        # These values in the Lina config are identity/source specific. Do not
        # silently reuse a Lina frame or Lina's calibrated source blur.
        "inference_source_blur_sigma": 0.0,
        # Keep external/app inference geometrically identical to the dataset.
        "inference_crop_scale": float(dataset_summary.get("crop_scale", 1.0)),
        "static_source_probability": 0.0,
        # `None`, not an empty string: LinaDataset treats any non-None value
        # as an actual legacy static-reference request.
        "static_reference_video_id": None,
        "static_reference_frame_index": None,
        "static_reference_image_path": None,
        "validation_static_source": False,
        "silence_anchor_probability": 0.0,
        "silence_audio_context_path": "",
        "stage2_init_checkpoint": str(checkpoints / "stage1" / "stage1_best.pt"),
        "stage2_epochs": 0,
    })
    if args.image_size == 128:
        scale = 128.0 / 224.0
        cfg.update({
            "mask_perimeter_feather_pixels": 9,
            "boundary_loss_width": 14,
            "mouth_crop_x0": round(40 * scale),
            "mouth_crop_y0": round(24 * scale),
            "mouth_crop_x1": round(184 * scale),
            "mouth_crop_y1": round(115 * scale),
            "audio_edit_x0": round(44 * scale),
            "audio_edit_y0": round(84 * scale),
            "audio_edit_x1": round(180 * scale),
            "audio_edit_y1": round(146 * scale),
        })
    run_dir.mkdir(parents=True, exist_ok=True)
    config_path = run_dir / "config.yaml"
    with config_path.open("w", encoding="utf-8") as handle:
        yaml.safe_dump(cfg, handle, sort_keys=False, allow_unicode=True)
    return config_path


def main() -> None:
    parser = argparse.ArgumentParser(description="Train a new Tama-style character once")
    parser.add_argument("--name", required=True)
    parser.add_argument("--dataset-root", type=Path, required=True)
    parser.add_argument(
        "--pairs-dir", type=Path, default=None,
        help=("Existing neutral-source pairs. If omitted, the pipeline audits "
              "closed-mouth silent frames and builds character-local pairs automatically."),
    )
    parser.add_argument("--base-config", type=Path, default=ROOT / "config_avatar_v2.yaml")
    parser.add_argument("--epochs", type=int, default=13)
    parser.add_argument("--syncnet-epochs", type=int, default=10)
    parser.add_argument("--image-size", type=int, choices=(128, 224), default=224)
    parser.add_argument(
        "--init-checkpoint", type=Path, default=None,
        help="Optional compact 224 checkpoint used to initialize a 128 fine-tune.",
    )
    parser.add_argument("--run-root", type=Path, default=ROOT / "character_runs")
    parser.add_argument("--dry-run", action="store_true")
    args = parser.parse_args()
    args.dataset_root = args.dataset_root.resolve()
    if args.pairs_dir is not None:
        args.pairs_dir = args.pairs_dir.resolve()
    args.base_config = args.base_config.resolve()
    if args.init_checkpoint is not None:
        args.init_checkpoint = args.init_checkpoint.resolve()
        if not args.init_checkpoint.is_file():
            raise FileNotFoundError(f"Missing init checkpoint: {args.init_checkpoint}")

    run_dir = (args.run_root / safe_name(args.name)).resolve()
    if (run_dir / "checkpoints").exists():
        raise FileExistsError(
            f"Checkpoints already exist in {run_dir}. Choose another --name so identities are never mixed."
        )
    if args.pairs_dir is None:
        # Neutral frames are identity-specific. Generate them inside this run so
        # Stella can never accidentally reuse Leo's source crops or audit file.
        audit_json = run_dir / "neutral_mouth_audit.json"
        args.pairs_dir = run_dir / "dataset_neutral_pairs"
        face_model = ROOT.parent / "models" / "face_landmarker.task"
        if not face_model.is_file():
            raise FileNotFoundError(f"Missing face landmarker: {face_model}")
        run([
            sys.executable, "audit_silence_closed_mouth.py",
            "--dataset-root", str(args.dataset_root),
            "--model", str(face_model),
            "--output", str(audit_json),
        ], args.dry_run)
        run([
            sys.executable, "build_neutral_source_pairs.py",
            "--dataset-root", str(args.dataset_root),
            "--audit-csv", str(audit_json.with_suffix(".csv")),
            "--output-dir", str(args.pairs_dir),
            "--pair-mode", "nearest",
        ], args.dry_run)

    stats = (
        {"status": "DRY_RUN; dataset validation deferred"}
        if args.dry_run and not args.pairs_dir.is_dir()
        else validate_dataset(args.dataset_root, args.pairs_dir)
    )
    config_path = make_config(args, run_dir)
    (run_dir / "dataset_check.json").write_text(
        json.dumps({"status": "PASS", "splits": stats}, indent=2), encoding="utf-8"
    )
    print(f"[Pipeline] Dataset PASS: {stats}")

    py = sys.executable
    run([py, "precompute_audio.py", "--config", str(config_path)], args.dry_run)
    run([py, "train_syncnet.py", "--config", str(config_path),
         "--epochs", str(args.syncnet_epochs)], args.dry_run)
    stage1_command = [py, "train_stage1.py", "--config", str(config_path)]
    if args.init_checkpoint is not None:
        stage1_command += ["--resume", str(args.init_checkpoint)]
    run(stage1_command, args.dry_run)
    best = run_dir / "checkpoints" / "stage1" / "stage1_best.pt"
    export_dir = run_dir / "export_best"
    run([py, "export_tflite.py", "--config", str(config_path),
         "--checkpoint", str(best), "--output-dir", str(export_dir)], args.dry_run)

    result = {
        "status": "DRY_RUN" if args.dry_run else "COMPLETE",
        "config": str(config_path),
        "best_checkpoint": str(best),
        "tflite_dir": str(export_dir / "tflite_fp32"),
        "stage2_run": False,
    }
    (run_dir / "pipeline_result.json").write_text(json.dumps(result, indent=2), encoding="utf-8")
    print("\n" + json.dumps(result, indent=2))


if __name__ == "__main__":
    main()
