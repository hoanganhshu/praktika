import subprocess
import zipfile
from pathlib import Path


OUT = Path(r"C:\Users\ACER\AndroidStudioProjects\Praktika\lina_training\new_avatar_audit_previews")
SPECS = [
    (Path(r"C:\Users\ACER\Downloads\avatar_series_new_171clips_by_video.zip"), [0, 84, 170], "new"),
    (Path(r"C:\Users\ACER\Downloads\avatar_series_old_200clips.zip"), [0, 99, 199], "old"),
]


OUT.mkdir(exist_ok=True)
for zip_path, indices, label in SPECS:
    with zipfile.ZipFile(zip_path) as archive:
        videos = [item for item in archive.infolist() if not item.is_dir() and item.filename.lower().endswith(".mp4")]
        for number, index in enumerate(indices, start=1):
            video_path = OUT / f"{label}_{number}.mp4"
            video_path.write_bytes(archive.read(videos[index]))
            for second in (0, 5, 9):
                image_path = OUT / f"{label}_{number}_t{second}.png"
                subprocess.run(
                    ["ffmpeg", "-loglevel", "error", "-y", "-ss", str(second), "-i", str(video_path), "-frames:v", "1", str(image_path)],
                    check=True,
                )
print(OUT)
