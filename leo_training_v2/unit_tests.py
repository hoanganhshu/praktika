"""
unit_tests.py — Unit tests for the Lina lip-sync training pipeline.

Run with:  python unit_tests.py
Or:        python -m pytest unit_tests.py -v
"""
from __future__ import annotations

import sys
import unittest
from pathlib import Path

import numpy as np
import torch
import yaml

ROOT = Path(__file__).resolve().parent
sys.path.insert(0, str(ROOT))

CFG_PATH = ROOT / "config.yaml"


def load_config() -> dict:
    with open(CFG_PATH, "r", encoding="utf-8") as f:
        return yaml.safe_load(f)


class TestPraktikaAudioAlignment(unittest.TestCase):
    """Regression tests for the shared frame/audio timeline."""

    def test_forward_context_starts_at_timestamp_mapped_embedding(self):
        from audio_alignment import context_indices_for_frame

        indices = context_indices_for_frame(
            10,
            fps=24.0,
            sample_rate=24000,
            hop_samples=960,
            num_audio_frames=16,
            mode="forward",
        )
        np.testing.assert_array_equal(indices, np.arange(10, 26))

    def test_24fps_frames_map_by_timestamp_to_25hz_embeddings(self):
        from audio_alignment import embedding_index_for_frame

        expected = {0: 0, 1: 1, 10: 10, 23: 23, 24: 25, 48: 50}
        for frame, embedding in expected.items():
            self.assertEqual(
                embedding_index_for_frame(
                    frame, fps=24.0, sample_rate=24000, hop_samples=960
                ),
                embedding,
            )

    def test_start_window_and_end_padding_match_apk(self):
        from precompute_audio import extract_audio_window

        audio = np.arange(200, dtype=np.float32)
        window = extract_audio_window(audio, anchor_sample=190, window_size=20, window_type="start")
        np.testing.assert_array_equal(
            window, np.concatenate([np.arange(190, 200, dtype=np.float32), np.zeros(10)])
        )

    def test_apk_600ms_prime_shifts_first_encoder_window(self):
        """At video t=0 the first encoder anchor is WAV t=-600 ms."""
        from precompute_audio import extract_audio_window

        audio = np.ones(24000, dtype=np.float32)
        first = extract_audio_window(
            audio,
            anchor_sample=-14400,
            window_size=4800,
            window_type="start",
        )
        at_video_time = extract_audio_window(
            audio,
            anchor_sample=0,
            window_size=4800,
            window_type="start",
        )
        np.testing.assert_array_equal(first, np.zeros(4800, dtype=np.float32))
        np.testing.assert_array_equal(at_video_time, np.ones(4800, dtype=np.float32))


class TestDatasetShapes(unittest.TestCase):
    """Test that dataset returns correct tensor shapes."""

    def setUp(self):
        self.cfg = load_config()
        self.dataset_root = Path(self.cfg["dataset_root"])
        self.csv_path = self.dataset_root / "train.csv"
        if not self.csv_path.exists():
            self.skipTest("train.csv not found")

    def test_sample_shapes(self):
        from dataset import LinaDataset
        ds = LinaDataset(self.csv_path, self.dataset_root, self.cfg, mode="train")
        self.assertGreater(len(ds), 0, "Dataset is empty")
        sample = ds[0]

        self.assertIn("target_image", sample)
        self.assertIn("masked_image", sample)
        self.assertIn("audio_context", sample)

        target = sample["target_image"]
        masked = sample["masked_image"]
        audio  = sample["audio_context"]

        self.assertEqual(target.shape, (3, 224, 224), f"target shape wrong: {target.shape}")
        self.assertEqual(masked.shape, (3, 224, 224), f"masked shape wrong: {masked.shape}")
        self.assertEqual(audio.shape,  (16, 512),     f"audio shape wrong: {audio.shape}")

    def test_pixel_range(self):
        """Images should be float32 in [0, 255]."""
        from dataset import LinaDataset
        ds = LinaDataset(self.csv_path, self.dataset_root, self.cfg, mode="train")
        sample = ds[0]
        target = sample["target_image"]
        self.assertTrue(target.min() >= 0.0,   f"target min < 0: {target.min()}")
        self.assertTrue(target.max() <= 255.0, f"target max > 255: {target.max()}")

    def test_quality_filter(self):
        """Only quality_ok==1 rows should be loaded."""
        from dataset import LinaDataset
        import pandas as pd
        ds = LinaDataset(self.csv_path, self.dataset_root, self.cfg, mode="train")
        self.assertTrue((ds.df["quality_ok"] == 1).all(), "Dataset includes non-quality rows")
        reasons = ds.df["excluded_reason"].fillna("")
        self.assertTrue((reasons == "").all(), "Dataset includes explicitly excluded rows")
        from mask_utils import transform_box_to_focus
        x0, y0, x1, y1 = transform_box_to_focus(
            ds.df["mouth_min_x"], ds.df["mouth_min_y"],
            ds.df["mouth_max_x"], ds.df["mouth_max_y"], self.cfg, 224,
        )
        self.assertTrue((x0 >= self.cfg["mask_x0"]).all())
        self.assertTrue((y0 >= self.cfg["mask_y0"]).all())
        self.assertTrue((x1 <= self.cfg["mask_x1"]).all())
        self.assertTrue((y1 <= self.cfg["mask_y1"]).all())

    def test_focus_crop_uses_configured_source_rectangle(self):
        from mask_utils import apply_focus_crop

        image = np.zeros((224, 224, 3), dtype=np.uint8)
        x0, y0 = self.cfg["focus_crop_x0"], self.cfg["focus_crop_y0"]
        size = self.cfg["focus_crop_size"]
        image[y0:y0 + size, x0:x0 + size] = 173
        focused = apply_focus_crop(image, self.cfg, output_size=224)
        self.assertEqual(focused.shape, (224, 224, 3))
        self.assertTrue((focused == 173).all())


class TestMaskProperties(unittest.TestCase):
    """Test mask generation and application."""

    def setUp(self):
        self.cfg = load_config()

    def test_mask_shape(self):
        from mask_utils import create_lower_face_mask
        mask = create_lower_face_mask(224, self.cfg)
        self.assertEqual(mask.shape, (224, 224))
        self.assertEqual(mask.dtype, np.float32)

    def test_mask_range(self):
        from mask_utils import create_lower_face_mask
        mask = create_lower_face_mask(224, self.cfg)
        self.assertTrue(mask.min() >= 0.0, "Mask has values < 0")
        self.assertTrue(mask.max() <= 1.0, "Mask has values > 1")

    def test_masked_region_zeroed(self):
        """Masked region (mask==1) should be zeroed in masked_image."""
        from mask_utils import create_lower_face_mask, apply_mask
        mask = create_lower_face_mask(224, self.cfg)
        # Create a bright test image
        image = np.ones((224, 224, 3), dtype=np.float32) * 200.0
        masked = apply_mask(image, mask)
        # Where mask == 1.0 (fully masked), pixels should be 0 or fill value
        fully_masked = mask > 0.99
        if fully_masked.any():
            self.assertTrue(
                np.all(masked[fully_masked] <= 10.0),
                "Fully-masked pixels not zeroed out"
            )

    def test_unmasked_region_unchanged(self):
        """Unmasked region (mask==0) must be identical to original."""
        from mask_utils import create_lower_face_mask, apply_mask
        mask = create_lower_face_mask(224, self.cfg)
        image = np.random.rand(224, 224, 3).astype(np.float32) * 255.0
        masked = apply_mask(image, mask)
        unmasked = mask == 0.0
        if unmasked.any():
            np.testing.assert_array_almost_equal(
                masked[unmasked], image[unmasked], decimal=4,
                err_msg="Unmasked pixels were changed"
            )


class TestAudioAlignment(unittest.TestCase):
    """Test audio embedding window computation."""

    def setUp(self):
        self.cfg = load_config()
        self.dataset_root = Path(self.cfg["dataset_root"])
        self.csv_path = self.dataset_root / "train.csv"
        if not self.csv_path.exists():
            self.skipTest("train.csv not found")

    def test_audio_window_shape(self):
        """Audio context must be [16, 512] for any frame."""
        from dataset import LinaDataset
        ds = LinaDataset(self.csv_path, self.dataset_root, self.cfg, mode="train")
        sample = ds[0]
        audio = sample["audio_context"]
        self.assertEqual(audio.shape, (16, 512))

    def test_audio_boundary_padding_start(self):
        """Frame 0 should not raise an error (zero padding)."""
        from dataset import LinaDataset
        import pandas as pd
        ds = LinaDataset(self.csv_path, self.dataset_root, self.cfg, mode="train")
        df = ds.df
        # Find a row with frame_index == 0
        first_rows = df[df["frame_index"] == 0]
        if first_rows.empty:
            self.skipTest("No frame_index==0 in dataset")
        idx = df.index.get_loc(first_rows.index[0])
        sample = ds[idx]
        audio = sample["audio_context"]
        self.assertEqual(audio.shape, (16, 512))
        self.assertFalse(torch.isnan(audio).any(), "NaN in boundary audio")

    def test_audio_not_all_zeros(self):
        """Audio embeddings should not be all-zero for a real sample."""
        from dataset import LinaDataset
        ds = LinaDataset(self.csv_path, self.dataset_root, self.cfg, mode="train")
        sample = ds[0]
        audio = sample["audio_context"]
        self.assertFalse((audio == 0).all(), "Audio context is all zeros")


class TestGeneratorShapes(unittest.TestCase):
    """Test generator forward pass shapes."""

    def setUp(self):
        self.cfg = load_config()
        self.device = torch.device("cpu")

    def test_forward_shape(self):
        from model_generator import LinaGenerator
        G = LinaGenerator(self.cfg).to(self.device)
        G.eval()
        B = 2
        masked = torch.rand(B, 3, 224, 224) * 255.0
        audio  = torch.rand(B, 16, 512)
        with torch.no_grad():
            out = G(masked, audio)
        self.assertEqual(out.shape, (B, 3, 224, 224), f"Generator output shape wrong: {out.shape}")

    def test_tama_source_detail_path_is_native_resolution(self):
        """The learned source mask/detail path must remain at 224x224."""
        from model_generator import LinaGenerator
        G = LinaGenerator(self.cfg).to(self.device).eval()
        image = torch.rand(1, 3, 224, 224) * 255.0
        audio = torch.rand(1, 16, 512)
        with torch.no_grad():
            raw, learned_mask = G.decode_raw(image, audio)
        self.assertEqual(raw.shape, (1, 3, 224, 224))
        self.assertEqual(learned_mask.shape, (1, 1, 224, 224))
        self.assertTrue(hasattr(G.decoder, "source_detail"))
        self.assertEqual(G.decoder.out_conv[0].in_channels, 8)

    def test_output_range(self):
        """Generator output should be roughly in [0, 255] range."""
        from model_generator import LinaGenerator
        G = LinaGenerator(self.cfg).to(self.device)
        G.eval()
        masked = torch.rand(1, 3, 224, 224) * 255.0
        audio  = torch.rand(1, 16, 512)
        with torch.no_grad():
            out = G(masked, audio)
        self.assertTrue(out.min() >= -50.0, f"Output min too low: {out.min():.1f}")
        self.assertTrue(out.max() <= 320.0, f"Output max too high: {out.max():.1f}")

    def test_audio_projection_preserves_temporal_order(self):
        """Reversing audio must change the spatial audio feature map."""
        from model_generator import AudioProjection
        projection = AudioProjection().eval()
        audio = torch.randn(2, 16, 512)
        with torch.no_grad():
            normal = projection(audio)
            reversed_audio = projection(torch.flip(audio, dims=[1]))
        self.assertEqual(normal.shape, (2, 256, 4, 4))
        self.assertGreater(
            (normal - reversed_audio).abs().mean().item(), 1e-4,
            "AudioProjection is insensitive to temporal order",
        )
        self.assertGreater(
            normal.var(dim=(-2, -1)).mean().item(), 1e-6,
            "AudioProjection collapsed all 16 time positions",
        )


class TestGANGradientFlow(unittest.TestCase):
    """Test that GAN gradient flow is correct."""

    def setUp(self):
        self.cfg = load_config()
        self.device = torch.device("cpu")

    def test_generator_gradient_from_reconstruction(self):
        """Generator must receive gradient from reconstruction loss."""
        from model_generator import LinaGenerator
        G = LinaGenerator(self.cfg).to(self.device)

        masked = torch.rand(1, 3, 224, 224) * 255.0
        audio  = torch.rand(1, 16, 512)
        target = torch.rand(1, 3, 224, 224) * 255.0

        generated = G(masked, audio)
        loss = torch.nn.functional.l1_loss(generated, target)
        loss.backward()

        has_grad = any(p.grad is not None and p.grad.abs().sum() > 0
                       for p in G.parameters())
        self.assertTrue(has_grad, "Generator received no gradient from reconstruction loss")

    def test_discriminator_frozen_during_g_step(self):
        """D parameters must have zero grad during generator update step."""
        from model_generator import LinaGenerator
        from model_discriminator import MouthPatchGAN, extract_mouth_crop

        G = LinaGenerator(self.cfg).to(self.device)
        D = MouthPatchGAN(self.cfg).to(self.device)

        masked = torch.rand(1, 3, 224, 224) * 255.0
        audio  = torch.rand(1, 16, 512)

        # Simulate G step: freeze D
        for p in D.parameters():
            p.requires_grad_(False)

        generated = G(masked, audio)
        mouth_fake = extract_mouth_crop(generated, self.cfg)
        pred = D(mouth_fake)
        loss_gan_G = (1 - pred).mean()  # simple G loss
        loss_gan_G.backward()

        # D params should have no gradient
        for p in D.parameters():
            self.assertIsNone(p.grad, "D has gradient during G step — requires_grad_(False) failed")

        # G params should have gradient
        has_grad = any(p.grad is not None for p in G.parameters() if p.requires_grad)
        self.assertTrue(has_grad, "G has no gradient after G step")

    def test_generated_not_detached_in_g_step(self):
        """Generated tensor in G step must require grad (not detached)."""
        from model_generator import LinaGenerator
        G = LinaGenerator(self.cfg).to(self.device)
        masked = torch.rand(1, 3, 224, 224) * 255.0
        audio  = torch.rand(1, 16, 512)
        generated = G(masked, audio)
        self.assertTrue(generated.requires_grad,
                        "generated.requires_grad is False — it was detached or G has no learnable params")


class TestSyncNetFrozen(unittest.TestCase):
    """Test that SyncNet receives no gradient when used."""

    def setUp(self):
        self.cfg = load_config()

    def test_syncnet_params_frozen(self):
        """SyncNet parameters must have zero gradient after loss.backward()."""
        from model_syncnet import SyncNetModule
        cfg = dict(self.cfg)
        cfg["use_sync_loss"] = True  # Force enable for this test

        sync = SyncNetModule()
        audio  = torch.rand(1, 16, 512)
        mouth  = torch.rand(1, 3, 64, 64, requires_grad=True)

        loss = sync.compute_sync_loss(mouth, audio)

        loss.backward()
        for p in sync.parameters():
            self.assertIsNone(p.grad,
                              "SyncNet received gradient — it must be frozen during training")


if __name__ == "__main__":
    unittest.main(verbosity=2)
