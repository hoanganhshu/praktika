"""
export_tflite.py — Export pipeline: PyTorch → ONNX → TFLite with MAE validation.

Evidence level:
  ✅ CONFIRMED: TFLite lipsync model input [1,3,224,224] float32, output [1,3,224,224] float32
  🧪 EXPERIMENTAL: onnx2tf conversion settings, quantization config

Pipeline (correct direction):
  PyTorch → ONNX → onnx2tf → TensorFlow SavedModel → TFLite (FP32)
                                                     → TFLite (INT8, optional)

Note: Do NOT use tf2onnx here — that goes the WRONG direction (TF→ONNX).
"""
from __future__ import annotations

import argparse
import json
import shutil
import sys
import subprocess
from pathlib import Path

import numpy as np
import torch
import yaml

ROOT = Path(__file__).resolve().parent
sys.path.insert(0, str(ROOT))


def load_config(path: Path) -> dict:
    with open(path, "r", encoding="utf-8") as f:
        return yaml.safe_load(f)


def count_parameters(model: torch.nn.Module) -> int:
    return sum(p.numel() for p in model.parameters())


def load_generator(cfg: dict, device: torch.device, checkpoint: Path):
    from model_generator import LinaGenerator
    G = LinaGenerator(cfg).to(device)
    if not checkpoint.is_file():
        raise FileNotFoundError(f"Checkpoint not found: {checkpoint}")
    state = torch.load(checkpoint, map_location=device, weights_only=False)
    key = "generator_state_dict" if "generator_state_dict" in state else "model_state"
    if key not in state:
        raise KeyError(f"Unsupported checkpoint format: {checkpoint}")
    G.load_state_dict(state[key], strict=True)
    print(f"[Export] Loaded checkpoint: {checkpoint}")
    G.eval()
    return G


def make_dummy_inputs(cfg: dict, device: torch.device):
    """Create a fixed dummy input for shape/MAE validation."""
    masked = torch.rand(1, 3, cfg["image_size"], cfg["image_size"], device=device) * 255.0
    audio  = torch.rand(1, cfg["num_audio_frames"], cfg["audio_embed_dim"], device=device)
    return masked, audio


def export_onnx(G, dummy_masked, dummy_audio, export_dir: Path) -> Path:
    """Step 1: Export PyTorch model to ONNX."""
    onnx_path = export_dir / "lina_generator.onnx"
    print(f"[Export] Step 1: PyTorch -> ONNX -> {onnx_path}")

    torch.onnx.export(
        G,
        (dummy_masked, dummy_audio),
        str(onnx_path),
        export_params=True,
        opset_version=17,
        do_constant_folding=True,
        input_names=["masked_image", "audio_context"],
        output_names=["generated_image"],
        # Android/Tama inference always uses batch=1. Fixed shapes also avoid
        # accidental dynamic Resize tensors during ONNX -> TFLite conversion.
        dynamic_axes=None,
    )
    size_mb = onnx_path.stat().st_size / 1e6
    print(f"[Export] ONNX saved: {size_mb:.2f} MB")
    return onnx_path


def validate_onnx(G, onnx_path: Path, dummy_masked, dummy_audio, threshold: float) -> np.ndarray:
    """Step 2: Validate ONNX output vs PyTorch; return PyTorch reference output."""
    try:
        import onnxruntime as ort
    except ImportError:
        print("[Export] onnxruntime not installed. Run: pip install onnxruntime-gpu")
        return None

    with torch.no_grad():
        ref_out = G(dummy_masked, dummy_audio).cpu().numpy()

    sess = ort.InferenceSession(str(onnx_path), providers=["CPUExecutionProvider"])
    onnx_out = sess.run(
        None,
        {
            "masked_image":  dummy_masked.cpu().numpy(),
            "audio_context": dummy_audio.cpu().numpy(),
        },
    )[0]

    mae = float(np.mean(np.abs(ref_out - onnx_out)))
    max_err = float(np.max(np.abs(ref_out - onnx_out)))
    print(f"[Export] ONNX validation — MAE: {mae:.6f}, MaxErr: {max_err:.6f}")
    if mae > threshold:
        print(f"[Export] WARNING: MAE {mae:.6f} exceeds threshold {threshold}. Check model.")
    else:
        print(f"[Export] ONNX MAE within threshold.")
    return ref_out


def export_tflite_via_onnx2tf(
    onnx_path: Path,
    export_dir: Path,
    cfg: dict,
) -> Path | None:
    """Step 3: ONNX → TFLite via onnx2tf (correct direction)."""
    tflite_dir = export_dir / "tflite_fp32"
    tflite_dir.mkdir(parents=True, exist_ok=True)
    tflite_path = tflite_dir / "lina_generator_fp32.tflite"

    # Check onnx2tf installed
    onnx2tf_exe = shutil.which("onnx2tf")
    if not onnx2tf_exe:
        print("[Export] onnx2tf not installed.")
        print("[Export] Install with: pip install onnx2tf sng4onnx onnxsim")
        print("[Export] Then re-run this script.")
        return None

    print(f"[Export] Step 3: ONNX -> TFLite (FP32) via onnx2tf")
    cmd = [
        onnx2tf_exe,
        "-i", str(onnx_path),
        "-o", str(tflite_dir),
        # Keep the public interface identical to the Tama model and Android
        # engine: image NCHW [1,3,224,224], audio [1,16,512].
        "-k", "masked_image", "audio_context",
        "--non_verbose",
    ]
    result = subprocess.run(cmd, capture_output=True, text=True)
    if result.returncode != 0:
        print(f"[Export] onnx2tf failed:\n{result.stderr}")
        return None

    # Find the generated .tflite file. onnx2tf keeps the requested NCHW input
    # signatures but exposes its native TensorFlow output as NHWC. Wrap the
    # SavedModel with one final transpose so the Android-visible contract is
    # exactly the same as Tama: output [1,3,224,224].
    fp32_files = list(tflite_dir.glob("*float32*.tflite")) or list(tflite_dir.glob("*.tflite"))
    if not fp32_files:
        print("[Export] No .tflite file found after onnx2tf conversion.")
        return None

    import tensorflow as tf

    base_model = tf.saved_model.load(str(tflite_dir))
    base_fn = base_model.signatures["serving_default"]

    class NCHWOutputWrapper(tf.Module):
        @tf.function(input_signature=[
            tf.TensorSpec(
                [1, 3, int(cfg["image_size"]), int(cfg["image_size"])],
                tf.float32,
                name="image_crop",
            ),
            tf.TensorSpec([1, 16, 512], tf.float32, name="audio_features"),
        ])
        def __call__(self, image_crop, audio_features):
            result = base_fn(masked_image=image_crop, audio_context=audio_features)
            nhwc = next(iter(result.values()))
            return tf.identity(
                tf.transpose(nhwc, [0, 3, 1, 2]), name="generated_crop"
            )

    wrapper = NCHWOutputWrapper()
    concrete = wrapper.__call__.get_concrete_function()
    converter = tf.lite.TFLiteConverter.from_concrete_functions([concrete], wrapper)
    converter.optimizations = []
    # The exporter is shared by every character/checkpoint; do not bake a
    # historical Lina epoch into the artifact name.
    tflite_path = tflite_dir / "lina_lipsync_fp32_nchw.tflite"
    tflite_path.write_bytes(converter.convert())
    size_mb = tflite_path.stat().st_size / 1e6
    print(f"[Export] TFLite saved: {tflite_path.name} ({size_mb:.2f} MB)")
    return tflite_path


def inspect_tflite_graph(tflite_path: Path) -> dict:
    """Inspect the FlatBuffer without loading TensorFlow.

    A compact model is rejected if conversion decomposes grouped convolutions
    into slices/multiplications. Android only gets the speed seen in the
    reference APK when these remain native DEPTHWISE_CONV_2D operators.
    """
    import tflite
    from collections import Counter

    data = tflite_path.read_bytes()
    model = tflite.Model.GetRootAsModel(data, 0)
    graph = model.Subgraphs(0)
    reverse_ops = {
        getattr(tflite.BuiltinOperator, name): name
        for name in dir(tflite.BuiltinOperator)
        if name.isupper() and isinstance(getattr(tflite.BuiltinOperator, name), int)
    }
    names = []
    for index in range(graph.OperatorsLength()):
        operator = graph.Operators(index)
        code = model.OperatorCodes(operator.OpcodeIndex()).BuiltinCode()
        names.append(reverse_ops.get(code, f"OP_{code}"))
    counts = Counter(names)
    return {
        "bytes": len(data),
        "size_mb": len(data) / 1e6,
        "operator_count": graph.OperatorsLength(),
        "operator_types": dict(sorted(counts.items())),
        "depthwise_ops": counts.get("DEPTHWISE_CONV_2D", 0),
    }


def validate_tflite(
    tflite_path: Path,
    dummy_masked: torch.Tensor,
    dummy_audio: torch.Tensor,
    ref_out: np.ndarray,
    threshold: float,
    cfg: dict,
):
    """Step 4: Validate TFLite output vs PyTorch reference."""
    try:
        import tensorflow as tf
    except ImportError:
        print("[Export] tensorflow not installed — skipping TFLite validation.")
        return

    interp = tf.lite.Interpreter(model_path=str(tflite_path))
    interp.allocate_tensors()
    inp_details = interp.get_input_details()
    out_details = interp.get_output_details()

    image_size = int(cfg["image_size"])
    expected_inputs = {(1, 3, image_size, image_size), (1, 16, 512)}
    actual_inputs = {tuple(int(v) for v in det["shape"]) for det in inp_details}
    if actual_inputs != expected_inputs:
        raise ValueError(
            f"TFLite public input shapes are wrong: {actual_inputs}; "
            f"expected {expected_inputs}"
        )
    output_shape = tuple(int(v) for v in out_details[0]["shape"])
    if output_shape != (1, 3, image_size, image_size):
        raise ValueError(
            f"TFLite public output shape is wrong: {output_shape}; "
            f"expected (1, 3, {image_size}, {image_size})"
        )

    # Set inputs (order may vary — match by public name)
    for det in inp_details:
        name = det["name"]
        if "masked" in name or "image" in name.lower():
            interp.set_tensor(det["index"], dummy_masked.cpu().numpy())
        elif "audio" in name:
            interp.set_tensor(det["index"], dummy_audio.cpu().numpy())
        else:
            raise ValueError(f"Unknown TFLite input: {name} {det['shape']}")

    interp.invoke()
    tflite_out = interp.get_tensor(out_details[0]["index"])

    mae = float(np.mean(np.abs(ref_out - tflite_out)))
    max_err = float(np.max(np.abs(ref_out - tflite_out)))
    print(f"[Export] TFLite validation — MAE: {mae:.6f}, MaxErr: {max_err:.6f}")
    if mae > threshold:
        raise RuntimeError(
            f"TFLite MAE {mae:.6f} exceeds threshold {threshold}; artifact rejected"
        )

    # The reference runtime draws the complete square with no external alpha.
    # Therefore the model's outermost pixel ring must be identical to the
    # source crop. This catches an exported model that would reveal a box even
    # when the training loss looked acceptable.
    source = dummy_masked.cpu().numpy()
    image_size = int(cfg["image_size"])
    edge = np.zeros((image_size, image_size), dtype=bool)
    edge[[0, -1], :] = True
    edge[:, [0, -1]] = True
    edge_mae = float(np.mean(np.abs(tflite_out[:, :, edge] - source[:, :, edge])))
    edge_threshold = float(cfg.get("export_edge_mae_threshold", 0.05))
    print(f"[Export] Outer-edge identity MAE: {edge_mae:.6f}")
    if edge_mae > edge_threshold:
        raise RuntimeError(
            f"Outer-edge MAE {edge_mae:.6f} exceeds {edge_threshold}; "
            "runtime would expose the pasted crop"
        )

    graph = inspect_tflite_graph(tflite_path)
    print(f"[Export] TFLite graph: {graph}")
    if cfg.get("generator_variant") == "tama_compact_v1":
        expected_depthwise = int(cfg.get("generator_expected_depthwise_ops", 26))
        if graph["depthwise_ops"] != expected_depthwise:
            raise RuntimeError(
                f"Expected {expected_depthwise} native DEPTHWISE_CONV_2D ops, "
                f"got {graph['depthwise_ops']}; conversion is not APK-compatible"
            )
        max_mb = float(cfg.get("generator_max_fp32_mb", 10.0))
        if graph["size_mb"] > max_mb:
            raise RuntimeError(
                f"Compact TFLite is {graph['size_mb']:.2f} MB > {max_mb:.2f} MB"
            )
    print("[Export] TFLite numerical, edge and mobile-graph checks passed.")


def report_model_stats(G, onnx_path: Path, tflite_path: Path | None):
    """Report parameter count, file sizes."""
    n_params = count_parameters(G)
    fp32_size_mb = onnx_path.stat().st_size / 1e6

    print("\n" + "="*50)
    print("[Export] MODEL STATISTICS")
    print(f"  Parameters:      {n_params:,}")
    print(f"  ONNX size:       {fp32_size_mb:.2f} MB (FP32)")
    if tflite_path and tflite_path.exists():
        tflite_mb = tflite_path.stat().st_size / 1e6
        print(f"  TFLite FP32:     {tflite_mb:.2f} MB")
    print("  NOTE: Tama original is ~8.1 MB FP32. Compare after training.")
    print("="*50 + "\n")

    stats = {
        "parameters": n_params,
        "onnx_fp32_mb": round(fp32_size_mb, 2),
    }
    if tflite_path and tflite_path.exists():
        stats["tflite_fp32_mb"] = round(tflite_path.stat().st_size / 1e6, 2)
    return stats


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--config", type=Path, required=True)
    parser.add_argument("--checkpoint", type=Path, required=True)
    parser.add_argument("--output-dir", type=Path, required=True)
    args = parser.parse_args()

    cfg_path = args.config
    cfg = load_config(cfg_path)
    device = torch.device("cpu")  # Export on CPU for reproducibility

    export_dir = args.output_dir
    export_dir.mkdir(parents=True, exist_ok=True)
    threshold = cfg.get("export_validate_mae_threshold", 0.01)

    G = load_generator(cfg, device, args.checkpoint)
    dummy_masked, dummy_audio = make_dummy_inputs(cfg, device)

    # Step 1: PyTorch → ONNX
    onnx_path = export_onnx(G, dummy_masked, dummy_audio, export_dir)

    # Step 2: Validate ONNX
    ref_out = validate_onnx(G, onnx_path, dummy_masked, dummy_audio, threshold)

    # Step 3: ONNX → TFLite via onnx2tf
    tflite_path = export_tflite_via_onnx2tf(onnx_path, export_dir, cfg)

    # Step 4: Validate TFLite
    if tflite_path and ref_out is not None:
        validate_tflite(tflite_path, dummy_masked, dummy_audio, ref_out, threshold, cfg)

    # Report stats
    stats = report_model_stats(G, onnx_path, tflite_path)
    if tflite_path:
        stats["tflite_graph"] = inspect_tflite_graph(tflite_path)

    # Save report
    report_path = export_dir / "export_report.json"
    with open(report_path, "w") as f:
        json.dump(stats, f, indent=2)
    print(f"[Export] Report saved to {report_path}")


if __name__ == "__main__":
    main()
