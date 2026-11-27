from __future__ import annotations

import json
import subprocess
import tempfile
import zipfile
from collections import Counter
from pathlib import Path


ROOT = Path(r"C:\Users\ACER\AndroidStudioProjects\Praktika\lina_training")
ZIPS = [
    Path(r"C:\Users\ACER\Downloads\avatar_series_new_171clips_by_video.zip"),
    Path(r"C:\Users\ACER\Downloads\avatar_series_old_200clips.zip"),
]


def ratio(value: str | None) -> float | None:
    if not value or value == "0/0":
        return None
    left, right = value.split("/", 1)
    return float(left) / float(right)


def probe(path: Path) -> dict:
    command = [
        "ffprobe", "-v", "error", "-show_streams", "-show_format",
        "-of", "json", str(path),
    ]
    result = subprocess.run(command, check=False, capture_output=True, text=True, encoding="utf-8")
    if result.returncode:
        return {"error": result.stderr.strip() or f"ffprobe exit {result.returncode}"}
    payload = json.loads(result.stdout)
    video = next((s for s in payload.get("streams", []) if s.get("codec_type") == "video"), None)
    audio = next((s for s in payload.get("streams", []) if s.get("codec_type") == "audio"), None)
    fmt = payload.get("format", {})
    return {
        "duration": float(fmt["duration"]) if fmt.get("duration") else None,
        "format": fmt.get("format_name"),
        "video_codec": video.get("codec_name") if video else None,
        "width": video.get("width") if video else None,
        "height": video.get("height") if video else None,
        "pix_fmt": video.get("pix_fmt") if video else None,
        "fps": ratio(video.get("avg_frame_rate")) if video else None,
        "r_fps": ratio(video.get("r_frame_rate")) if video else None,
        "video_duration": float(video["duration"]) if video and video.get("duration") else None,
        "video_frames": int(video["nb_frames"]) if video and video.get("nb_frames") else None,
        "audio_codec": audio.get("codec_name") if audio else None,
        "sample_rate": int(audio["sample_rate"]) if audio and audio.get("sample_rate") else None,
        "channels": audio.get("channels") if audio else None,
        "channel_layout": audio.get("channel_layout") if audio else None,
        "audio_duration": float(audio["duration"]) if audio and audio.get("duration") else None,
    }


def distribution(rows: list[dict], key: str) -> dict[str, int]:
    return dict(Counter(str(row.get(key)) for row in rows))


def main() -> None:
    output_rows = []
    summaries = []
    with tempfile.TemporaryDirectory(prefix="avatar_media_audit_") as temp_dir:
        temp = Path(temp_dir)
        for zip_path in ZIPS:
            rows = []
            with zipfile.ZipFile(zip_path) as archive:
                bad_crc = archive.testzip()
                mp4s = [i for i in archive.infolist() if not i.is_dir() and i.filename.lower().endswith(".mp4")]
                for index, info in enumerate(mp4s, start=1):
                    local = temp / f"{zip_path.stem}_{index:04d}.mp4"
                    with archive.open(info) as source, local.open("wb") as target:
                        while chunk := source.read(1024 * 1024):
                            target.write(chunk)
                    media = probe(local)
                    local.unlink()
                    row = {"zip": str(zip_path), "path": info.filename, "bytes": info.file_size, **media}
                    rows.append(row)
            output_rows.extend(rows)
            valid = [row for row in rows if "error" not in row]
            durations = [row["duration"] for row in valid if row["duration"] is not None]
            av_deltas = [
                abs(row["audio_duration"] - row["video_duration"])
                for row in valid
                if row["audio_duration"] is not None and row["video_duration"] is not None
            ]
            summaries.append(
                {
                    "zip": str(zip_path),
                    "mp4_count": len(rows),
                    "crc_error": bad_crc,
                    "probe_errors": sum("error" in row for row in rows),
                    "resolution": distribution(valid, "width") | {},
                    "resolution_pairs": dict(Counter(f"{row['width']}x{row['height']}" for row in valid)),
                    "fps": distribution(valid, "fps"),
                    "video_codec": distribution(valid, "video_codec"),
                    "pixel_format": distribution(valid, "pix_fmt"),
                    "audio_codec": distribution(valid, "audio_codec"),
                    "sample_rate": distribution(valid, "sample_rate"),
                    "channels": distribution(valid, "channels"),
                    "duration_min": min(durations, default=None),
                    "duration_max": max(durations, default=None),
                    "duration_mean": sum(durations) / len(durations) if durations else None,
                    "av_duration_delta_max": max(av_deltas, default=None),
                    "av_duration_delta_over_100ms": sum(delta > 0.1 for delta in av_deltas),
                }
            )
    report = {"summaries": summaries, "rows": output_rows}
    output = ROOT / "new_avatar_media_audit.json"
    output.write_text(json.dumps(report, ensure_ascii=False, indent=2), encoding="utf-8")
    print(json.dumps(summaries, ensure_ascii=False, indent=2))
    print(f"REPORT={output}")


if __name__ == "__main__":
    main()
