from __future__ import annotations

import json
import re
import zipfile
from collections import Counter, defaultdict
from pathlib import Path


ROOT = Path(r"C:\Users\ACER\AndroidStudioProjects\Praktika\lina_training")
SOURCES = [
    {
        "label": "new_171",
        "zip": Path(r"C:\Users\ACER\Downloads\avatar_series_new_171clips_by_video.zip"),
        "prompt": ROOT / "prompts_200_vietnamese_videos.txt",
        "path_video_required": True,
    },
    {
        "label": "old_200",
        "zip": Path(r"C:\Users\ACER\Downloads\avatar_series_old_200clips.zip"),
        "prompt": ROOT / "prompts_50_vietnamese_videos.txt",
        "path_video_required": False,
    },
]
FORBIDDEN = re.compile(r'[?"*<>|:/\\]')
HEADER = re.compile(r"^Video\s+(\d{3})\s+—\s+(.+?)\s*$", re.MULTILINE)
SENTENCE = re.compile(r".+?(?:[.!?](?=\s|$)|$)")
VIDEO_DIR = re.compile(r"(?:^|/)Video(\d{3})(?:/|$)", re.IGNORECASE)


def parse_prompts(path: Path) -> dict[int, list[str]]:
    text = path.read_text(encoding="utf-8-sig")
    headers = list(HEADER.finditer(text))
    result: dict[int, list[str]] = {}
    for index, match in enumerate(headers):
        start = match.end()
        end = headers[index + 1].start() if index + 1 < len(headers) else len(text)
        body = text[start:end].strip()
        sentences = [m.group(0).strip() for m in SENTENCE.finditer(body) if m.group(0).strip()]
        result[int(match.group(1))] = sentences
    return result


def clean_windows_name(text: str) -> str:
    text = FORBIDDEN.sub("", text).strip()
    text = text.rstrip(".").rstrip()
    return text


def truncate_utf8(text: str, max_bytes: int = 251) -> str:
    if len(text.encode("utf-8")) <= max_bytes:
        return text
    raw = text.encode("utf-8")[:max_bytes]
    while True:
        try:
            cut = raw.decode("utf-8")
            break
        except UnicodeDecodeError:
            raw = raw[:-1]
    if len(cut) < len(text) and cut and not text[len(cut):].startswith(" "):
        cut = cut.rsplit(" ", 1)[0]
    return cut.rstrip()


def candidates(prompts: dict[int, list[str]]) -> tuple[dict[int, dict[str, list[tuple[int, int]]]], dict[str, list[tuple[int, int, int]]]]:
    by_video: dict[int, dict[str, list[tuple[int, int]]]] = {}
    global_map: dict[str, list[tuple[int, int, int]]] = defaultdict(list)
    for video, sentences in prompts.items():
        local: dict[str, list[tuple[int, int]]] = defaultdict(list)
        for start in range(len(sentences)):
            for end in range(start + 1, len(sentences) + 1):
                speech = " ".join(sentences[start:end])
                name = truncate_utf8(clean_windows_name(speech))
                local[name].append((start + 1, end))
                global_map[name].append((video, start + 1, end))
        by_video[video] = dict(local)
    return by_video, dict(global_map)


def audit(source: dict) -> dict:
    prompts = parse_prompts(source["prompt"])
    by_video, global_map = candidates(prompts)
    rows = []
    with zipfile.ZipFile(source["zip"]) as archive:
        infos = [info for info in archive.infolist() if not info.is_dir()]
        mp4s = [info for info in infos if info.filename.lower().endswith(".mp4")]
        for info in mp4s:
            normalized_path = info.filename.replace("\\", "/")
            basename = normalized_path.rsplit("/", 1)[-1]
            stem = basename[:-4]
            dir_match = VIDEO_DIR.search(normalized_path)
            path_video = int(dir_match.group(1)) if dir_match else None
            matches: list[tuple[int, int, int]] = []
            if path_video is not None and path_video in by_video:
                matches = [(path_video, a, b) for a, b in by_video[path_video].get(stem, [])]
            elif not source["path_video_required"]:
                matches = global_map.get(stem, [])
            rows.append(
                {
                    "path": info.filename,
                    "basename": basename,
                    "video_from_path": path_video,
                    "size": info.file_size,
                    "compressed_size": info.compress_size,
                    "filename_utf8_bytes": len(basename.encode("utf-8")),
                    "matches": matches,
                }
            )

        duplicate_names = {name: count for name, count in Counter(row["basename"] for row in rows).items() if count > 1}
        per_video = defaultdict(list)
        for row in rows:
            if len(row["matches"]) == 1:
                video, first, last = row["matches"][0]
                per_video[video].append((first, last, row["path"]))
        coverage = {}
        for video, spans in sorted(per_video.items()):
            counts = Counter(i for first, last, _ in spans for i in range(first, last + 1))
            total = len(prompts[video])
            coverage[f"Video{video:03d}"] = {
                "clip_count": len(spans),
                "spans": [[a, b] for a, b, _ in sorted(spans)],
                "missing_sentences": [i for i in range(1, total + 1) if counts[i] == 0],
                "overlapped_sentences": [i for i in range(1, total + 1) if counts[i] > 1],
            }

        return {
            "label": source["label"],
            "zip": str(source["zip"]),
            "zip_bytes": source["zip"].stat().st_size,
            "prompt": str(source["prompt"]),
            "prompt_video_count": len(prompts),
            "entry_count": len(infos),
            "mp4_count": len(mp4s),
            "non_mp4_count": len(infos) - len(mp4s),
            "uncompressed_mp4_bytes": sum(row["size"] for row in rows),
            "matched_unique": sum(len(row["matches"]) == 1 for row in rows),
            "matched_ambiguous": sum(len(row["matches"]) > 1 for row in rows),
            "unmatched": sum(not row["matches"] for row in rows),
            "path_video_missing": sum(row["video_from_path"] is None for row in rows),
            "basename_duplicate_groups": len(duplicate_names),
            "basename_duplicate_files": sum(duplicate_names.values()),
            "max_filename_utf8_bytes": max((row["filename_utf8_bytes"] for row in rows), default=0),
            "filenames_over_255_bytes": sum(row["filename_utf8_bytes"] > 255 for row in rows),
            "matched_videos": sorted(per_video),
            "coverage": coverage,
            "unmatched_examples": [row["path"] for row in rows if not row["matches"]][:25],
            "ambiguous_examples": [
                {"path": row["path"], "matches": row["matches"]}
                for row in rows if len(row["matches"]) > 1
            ][:25],
            "rows": rows,
        }


def main() -> None:
    reports = [audit(source) for source in SOURCES]
    output = ROOT / "new_avatar_zip_audit.json"
    output.write_text(json.dumps(reports, ensure_ascii=False, indent=2), encoding="utf-8")
    concise = []
    for report in reports:
        concise.append({key: value for key, value in report.items() if key not in {"rows", "coverage"}})
        concise[-1]["complete_videos"] = sum(
            not item["missing_sentences"] and not item["overlapped_sentences"]
            for item in report["coverage"].values()
        )
        concise[-1]["incomplete_videos"] = [
            video for video, item in report["coverage"].items()
            if item["missing_sentences"] or item["overlapped_sentences"]
        ]
    print(json.dumps(concise, ensure_ascii=False, indent=2))
    print(f"REPORT={output}")


if __name__ == "__main__":
    main()
