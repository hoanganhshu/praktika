import json
from pathlib import Path

import cv2
import numpy as np


ROOT = Path(r"C:\Users\ACER\AndroidStudioProjects\Praktika\lina_training\dataset_new_pending_review")
data = json.loads((ROOT / "audit_manifest.json").read_text(encoding="utf-8"))
rows = data["clips"]
metrics = ["head_shift_max_px", "upper_adjacent_diff_max", "brightness_range"]
values = {key: np.asarray([row[key] for row in rows], dtype=np.float64) for key in metrics}
limits = {}
for key, array in values.items():
    median = float(np.median(array))
    mad = float(np.median(np.abs(array - median)))
    limits[key] = median + (6.0 if key == "brightness_range" else 4.0) * max(mad, 0.05)

candidates = []
for row in rows:
    reasons = [key for key in metrics if row[key] > limits[key]]
    if reasons:
        candidates.append((row, reasons))

page_dir = ROOT / "review_pages"
page_dir.mkdir(exist_ok=True)
cards = []
for row, reasons in candidates:
    image = cv2.imread(str(ROOT / "flagged_previews" / f"{row['clip_id']}.jpg"))
    image = cv2.resize(image, (1152, 192), interpolation=cv2.INTER_AREA)
    cv2.rectangle(image, (0, 0), (1151, 38), (0, 0, 0), -1)
    cv2.putText(image, f"{row['clip_id']} | {', '.join(reasons)}", (12, 27), cv2.FONT_HERSHEY_SIMPLEX, 0.68, (0, 255, 255), 2)
    cards.append(image)

for page_number in range(0, len(cards), 6):
    batch = cards[page_number:page_number + 6]
    while len(batch) < 6:
        batch.append(np.zeros_like(cards[0]))
    page = np.vstack(batch)
    cv2.imwrite(str(page_dir / f"review_page_{page_number // 6 + 1:02d}.jpg"), page, [cv2.IMWRITE_JPEG_QUALITY, 92])
print(page_dir)
print(len(candidates))
