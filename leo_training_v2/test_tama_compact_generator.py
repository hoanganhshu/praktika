"""Structural guards for the APK-aligned compact generator."""

import torch

from model_generator import LinaGenerator


def compact_config() -> dict:
    return {
        "generator_variant": "tama_compact_v1",
        "mask_shape": "perimeter",
        "mask_perimeter_feather_pixels": 14,
        "use_high_frequency_refiner": False,
    }


def test_compact_generator_matches_mobile_budget_and_contract():
    model = LinaGenerator(compact_config()).eval()
    parameters = sum(parameter.numel() for parameter in model.parameters())
    depthwise = sum(
        1 for module in model.modules()
        if isinstance(module, torch.nn.Conv2d)
        and module.groups == module.in_channels
        and module.groups > 1
    )
    assert 1_800_000 <= parameters <= 2_100_000
    assert depthwise == 26
    with torch.no_grad():
        image = torch.rand(1, 3, 224, 224) * 255.0
        audio = torch.rand(1, 16, 512)
        output = model(image, audio)
    assert output.shape == image.shape


def test_compact_generator_keeps_outer_edge_identical():
    model = LinaGenerator(compact_config()).eval()
    with torch.no_grad():
        image = torch.rand(1, 3, 224, 224) * 255.0
        output = model(image, torch.rand(1, 16, 512))
    assert torch.equal(output[:, :, 0, :], image[:, :, 0, :])
    assert torch.equal(output[:, :, -1, :], image[:, :, -1, :])
    assert torch.equal(output[:, :, :, 0], image[:, :, :, 0])
    assert torch.equal(output[:, :, :, -1], image[:, :, :, -1])


def test_compact_128_contract_and_224_weight_compatibility():
    cfg_224 = compact_config()
    cfg_128 = dict(
        cfg_224,
        image_size=128,
        mask_perimeter_feather_pixels=9,
    )
    source = LinaGenerator(cfg_224).eval()
    target = LinaGenerator(cfg_128).eval()
    weights = dict(source.state_dict())
    weights.pop("feather_mask")
    incompatible = target.load_state_dict(weights, strict=False)
    assert incompatible.missing_keys == ["feather_mask"]
    assert incompatible.unexpected_keys == []
    with torch.no_grad():
        image = torch.rand(1, 3, 128, 128) * 255.0
        output = target(image, torch.rand(1, 16, 512))
    assert output.shape == image.shape
    assert target.feather_mask.shape == (1, 1, 128, 128)
