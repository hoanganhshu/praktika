"""
mask_utils.py - Mouth and lower-face mask generation and application utilities.

Status & Evidence:
-------------------
EXPERIMENTAL MASK — lower-face ellipse approximation. Not extracted from TFLite model.
Must be validated against actual model behavior.

In the mobile TFLite lipsync model, an internal feathering mask blends the generated mouth
back into the original face frame. During training, the generator MUST NEVER see the ground
truth mouth area; hence, a soft lower-face mask zeros out or fills the mouth/chin region.
"""

from pathlib import Path
from typing import Optional, Union, Dict, Any
import cv2
import numpy as np
import torch


def apply_focus_crop(
    image: np.ndarray,
    config: Optional[Dict[str, Any]] = None,
    output_size: int = 224,
) -> np.ndarray:
    """Crop the configured mouth-focused square and resize it for the model."""
    cfg = config or {}
    if not bool(cfg.get("focus_crop_enabled", False)):
        if image.shape[:2] != (output_size, output_size):
            return cv2.resize(image, (output_size, output_size), interpolation=cv2.INTER_LINEAR)
        return image

    x0 = int(cfg.get("focus_crop_x0", 36))
    y0 = int(cfg.get("focus_crop_y0", 18))
    size = int(cfg.get("focus_crop_size", 152))
    if x0 < 0 or y0 < 0 or size <= 0 or x0 + size > image.shape[1] or y0 + size > image.shape[0]:
        raise ValueError(
            f"Invalid focus crop x={x0}, y={y0}, size={size} for image {image.shape[:2]}"
        )
    focused = image[y0:y0 + size, x0:x0 + size]
    return cv2.resize(focused, (output_size, output_size), interpolation=cv2.INTER_LINEAR)


def transform_box_to_focus(
    x0: np.ndarray,
    y0: np.ndarray,
    x1: np.ndarray,
    y1: np.ndarray,
    config: Optional[Dict[str, Any]] = None,
    output_size: int = 224,
) -> tuple[np.ndarray, np.ndarray, np.ndarray, np.ndarray]:
    """Map boxes from the original 224 face crop into the focused model crop."""
    cfg = config or {}
    if not bool(cfg.get("focus_crop_enabled", False)):
        return x0, y0, x1, y1
    crop_x = float(cfg.get("focus_crop_x0", 36))
    crop_y = float(cfg.get("focus_crop_y0", 18))
    scale = float(output_size) / float(cfg.get("focus_crop_size", 152))
    return (
        (x0 - crop_x) * scale,
        (y0 - crop_y) * scale,
        (x1 - crop_x) * scale,
        (y1 - crop_y) * scale,
    )


def create_lower_face_mask(
    image_size: int = 224,
    config: Optional[Dict[str, Any]] = None,
) -> np.ndarray:
    """
    Creates a fixed mouth-region mask with an optional feather outside its hard core.

    Args:
        image_size: Height/width of the square crop (default 224).
        config: Optional dictionary containing mask parameters:
            - mask_center_y_ratio (default 0.65)
            - mask_center_x_ratio (default 0.50)
            - mask_height_ratio (default 0.38)
            - mask_width_ratio (default 0.55)
            - mask_feather_sigma (default 12)

    Returns:
        np.ndarray [image_size, image_size] float32 in range [0.0, 1.0].
        0.0 = keep original pixel (unmasked).
        1.0 = fully masked region (generator must predict this region).
    """
    cfg = config or {}
    cy_ratio = float(cfg.get("mask_center_y_ratio", 0.65))
    cx_ratio = float(cfg.get("mask_center_x_ratio", 0.50))
    h_ratio = float(cfg.get("mask_height_ratio", 0.38))
    w_ratio = float(cfg.get("mask_width_ratio", 0.55))
    sigma = float(cfg.get("mask_feather_sigma", 12))
    shape = str(cfg.get("mask_shape", "ellipse")).lower()

    # Exact 224px Praktika/Tama inference mask recovered from the TFLite
    # graph: the decoder owns the whole crop and only the outer 14 pixels are
    # linearly feathered back to the original image.  Center-row values are
    # 0, 1/14, 2/14, ..., 13/14, 1, 1, ... and the complementary mask is used
    # for the original input.
    if shape == "perimeter":
        feather_pixels = max(1, int(cfg.get("mask_perimeter_feather_pixels", 14)))
        yy, xx = np.mgrid[0:image_size, 0:image_size]
        edge_distance = np.minimum.reduce(
            [xx, yy, image_size - 1 - xx, image_size - 1 - yy]
        ).astype(np.float32)
        return np.clip(edge_distance / float(feather_pixels), 0.0, 1.0).astype(np.float32)

    center_y = int(round(cy_ratio * image_size))
    center_x = int(round(cx_ratio * image_size))
    axis_y = int(round((h_ratio * image_size) / 2.0))
    axis_x = int(round((w_ratio * image_size) / 2.0))

    scale = image_size / 224.0
    x0 = int(round(float(cfg.get("mask_x0", center_x - axis_x)) * scale))
    x1 = int(round(float(cfg.get("mask_x1", center_x + axis_x)) * scale))
    y0 = int(round(float(cfg.get("mask_y0", center_y - axis_y)) * scale))
    y1 = int(round(float(cfg.get("mask_y1", center_y + axis_y)) * scale))

    # Binary hard core. Rectangle is used for this dataset because the audited
    # landmark envelope must be fully hidden, including its corner extremes.
    mask = np.zeros((image_size, image_size), dtype=np.float32)
    if shape == "rectangle":
        x0, x1 = max(0, x0), min(image_size - 1, x1)
        y0, y1 = max(0, y0), min(image_size - 1, y1)
        cv2.rectangle(mask, (x0, y0), (x1, y1), color=1.0, thickness=-1)
    else:
        cv2.ellipse(mask, (center_x, center_y), (axis_x, axis_y), 0.0, 0.0, 360.0, 1.0, -1)

    # Feather outside the fully hidden core.  GaussianBlur followed by
    # max(core, blur) jumps from 1.0 inside the rectangle to roughly 0.5 just
    # outside it, which leaves a visible rectangular seam.  A distance ramp is
    # continuous at the core boundary: 1.0 at the edge and 0.0 after ``sigma``
    # pixels.
    if sigma > 0:
        hard_core = mask.copy()
        outside = (hard_core < 0.5).astype(np.uint8)
        distance = cv2.distanceTransform(outside, cv2.DIST_L2, 5)
        feather = 0.5 * (1.0 + np.cos(np.pi * np.clip(distance / sigma, 0.0, 1.0)))
        feather[distance >= sigma] = 0.0
        mask = np.where(hard_core >= 0.5, 1.0, feather)
        mask = np.clip(mask, 0.0, 1.0).astype(np.float32)

    return mask


def apply_mask(
    image_rgb: np.ndarray,
    mask: np.ndarray,
    fill_mode: str = "zero",
) -> np.ndarray:
    """
    Applies the mask to an RGB image.

    Args:
        image_rgb: [H, W, 3] float32 or uint8 RGB image.
        mask: [H, W] float32 mask in [0, 1] where 1.0 means masked.
        fill_mode: 'zero' (default) or 'mean' to fill masked area.

    Returns:
        masked_image: Same shape and type as input with masked region blanked out.
    """
    img_float = image_rgb.astype(np.float32)
    mask_3d = mask[:, :, np.newaxis]

    if fill_mode == "mean":
        fill_val = img_float.mean(axis=(0, 1), keepdims=True)
    else:
        fill_val = 0.0

    # 1 - mask: keep original where mask is 0, replace where mask is 1
    masked = img_float * (1.0 - mask_3d) + fill_val * mask_3d

    if image_rgb.dtype == np.uint8:
        return np.clip(masked, 0, 255).astype(np.uint8)
    return masked.astype(np.float32)


def apply_mask_tensor(
    image_tensor: torch.Tensor,
    mask_tensor: torch.Tensor,
    fill_mode: str = "zero",
) -> torch.Tensor:
    """
    Applies the mask to a PyTorch tensor.

    Args:
        image_tensor: [..., 3, H, W] float32 image tensor in [0, 255].
        mask_tensor: [H, W] or [1, 1, H, W] float32 mask in [0, 1].
        fill_mode: 'zero' or 'mean'.

    Returns:
        masked_tensor: Same shape as image_tensor.
    """
    if mask_tensor.dim() == 2:
        m = mask_tensor.unsqueeze(0).unsqueeze(0)
    elif mask_tensor.dim() == 3:
        m = mask_tensor.unsqueeze(0)
    else:
        m = mask_tensor

    m = m.to(device=image_tensor.device, dtype=image_tensor.dtype)

    if fill_mode == "mean":
        # Average across spatial dimensions
        fill_val = image_tensor.mean(dim=(-2, -1), keepdim=True)
    else:
        fill_val = 0.0

    return image_tensor * (1.0 - m) + fill_val * m


def visualize_mask(
    save_path: Union[str, Path],
    sample_image_path: Optional[Union[str, Path]] = None,
    config: Optional[Dict[str, Any]] = None,
) -> Path:
    """
    Saves a visualization panel comparing:
    Original Crop | Mask (Grayscale) | Masked Generator Input | Mask Heatmap Overlay.

    Args:
        save_path: Destination image path (.png or .jpg).
        sample_image_path: Optional path to an RGB/BGR image crop. If None, creates synthetic face.
        config: Mask configuration dictionary.

    Returns:
        Path to the saved visualization image.
    """
    save_path = Path(save_path)
    save_path.parent.mkdir(parents=True, exist_ok=True)

    mask = create_lower_face_mask(image_size=224, config=config)

    if sample_image_path is not None and Path(sample_image_path).exists():
        img_bgr = cv2.imread(str(sample_image_path))
        if img_bgr is not None:
            img_bgr = cv2.resize(img_bgr, (224, 224), interpolation=cv2.INTER_LINEAR)
            img_bgr = apply_focus_crop(img_bgr, config, output_size=224)
            img_rgb = cv2.cvtColor(img_bgr, cv2.COLOR_BGR2RGB)
        else:
            img_rgb = _create_synthetic_face(224)
    else:
        img_rgb = _create_synthetic_face(224)

    input_mask = (mask >= 0.999).astype(np.float32)
    masked_rgb = apply_mask(img_rgb, input_mask, fill_mode="zero")

    # Grayscale mask display [224, 224, 3]
    mask_vis = (mask * 255.0).astype(np.uint8)
    mask_vis_3ch = cv2.cvtColor(mask_vis, cv2.COLOR_GRAY2RGB)

    # Red overlay for visualization
    overlay = img_rgb.copy().astype(np.float32)
    overlay[:, :, 0] = overlay[:, :, 0] * (1.0 - 0.5 * mask) + 255.0 * 0.5 * mask
    overlay = np.clip(overlay, 0, 255).astype(np.uint8)

    # Assemble 1x4 panel
    panel = np.concatenate([img_rgb, mask_vis_3ch, masked_rgb, overlay], axis=1)

    # Draw header text with warning
    header = np.zeros((40, panel.shape[1], 3), dtype=np.uint8)
    cv2.putText(
        header,
        "AUDITED DATA MASK (Original | Blend Mask | Hard-masked Input | Blend Overlay)",
        (10, 26),
        cv2.FONT_HERSHEY_SIMPLEX,
        0.55,
        (0, 255, 255),
        1,
        cv2.LINE_AA,
    )
    final_img = np.concatenate([header, panel], axis=0)

    # Convert back to BGR for cv2.imwrite
    final_bgr = cv2.cvtColor(final_img, cv2.COLOR_RGB2BGR)
    cv2.imwrite(str(save_path), final_bgr)
    return save_path


def _create_synthetic_face(size: int = 224) -> np.ndarray:
    """Generates a simple synthetic face image for testing and visualization."""
    face = np.full((size, size, 3), 210, dtype=np.uint8)
    # Face skin tone
    cv2.ellipse(face, (size // 2, size // 2), (size // 2 - 20, size // 2 - 10), 0, 0, 360, (220, 180, 150), -1)
    # Eyes
    cv2.circle(face, (size // 2 - 35, size // 2 - 25), 10, (50, 50, 50), -1)
    cv2.circle(face, (size // 2 + 35, size // 2 - 25), 10, (50, 50, 50), -1)
    # Nose
    cv2.line(face, (size // 2, size // 2 - 10), (size // 2, size // 2 + 20), (160, 120, 100), 3)
    # Mouth
    cv2.ellipse(face, (size // 2, int(size * 0.70)), (30, 12), 0, 0, 360, (180, 60, 60), -1)
    return face


if __name__ == "__main__":
    out_vis = Path("C:/Users/ACER/AndroidStudioProjects/Praktika/lina_training/outputs/mask_visualization.png")
    visualize_mask(out_vis)
    print(f"Mask visualization written to: {out_vis}")
