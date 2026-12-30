"""Review the published AE2 visual bounds at the recorded scale, including toolbars."""
from collections import Counter
import csv
import json
from pathlib import Path
import re

from PIL import Image, ImageDraw

ROOT = Path("build/atm-review")
SOURCE = ROOT / "desktop/atlas"
REPORT = ROOT / "report"


def check_controls(path, width, height, expanded_action):
    controls = json.loads(path.read_bytes())
    kinds = [control["kind"] for control in controls]
    expanded = ["FOCUS", "PIN", "LOCK", expanded_action, "CLOSE"]
    rows = [["ELLIPSIS", "CLOSE"], expanded]
    if expanded_action == "ELLIPSIS":
        rows.append(["SORT_WINDOWS", "SORT_INVENTORY", *expanded])
    if kinds not in rows:
        raise ValueError(f"Unexpected controls in {path.name}: {controls}")
    bounds = []
    for control in controls:
        x, y = control["x"], control["y"]
        right, bottom = x + control["width"], y + control["height"]
        if not (0 <= x < right <= width and 0 <= y < bottom <= height):
            raise ValueError(f"Offscreen or empty control in {path.name}: {control}")
        if any(x < r and right > l and y < b and bottom > t for l, t, r, b in bounds):
            raise ValueError(f"Overlapping controls in {path.name}: {controls}")
        bounds.append((x, y, right, bottom))
    return len(controls)


def read_view(row, expanded_action):
    file = row["file"]
    label = row["label"]
    if not re.fullmatch(r"[a-z0-9_-]+", label) or file != f"{int(row['index']):02d}-{label}.png":
        raise ValueError(f"Invalid atlas view {file}")
    width, height = int(row["guiWidth"]), int(row["guiHeight"])
    x, y, w, h = (int(row["visual" + attr]) for attr in ("X", "Y", "Width", "Height"))
    if not (0 <= x < x + w <= width and 0 <= y < y + h <= height):
        raise ValueError(f"Visual bounds outside the viewport in {label}")
    path = SOURCE / file
    controls = check_controls(path.with_suffix(".controls.json"), width, height, expanded_action)
    with Image.open(path, formats=["PNG"]) as image:
        if image.size != (width * 2, height * 2):
            raise ValueError(f"Unexpected GUI scale for {label}")
        if label == "sky-stone-chest":
            # At scale two the same 80 x 9 title area is shared by AE2 15's
            # light panel and the dark panel introduced in later versions.
            left, top = (int(row["bodyX"]) + 8) * 2, (int(row["bodyY"]) + 6) * 2
            title = image.crop((left, top, left + 160, top + 18)).convert("L")
            colors = Counter(title.getdata()).most_common(2)
            if len(colors) != 2 or colors[1][1] < 200 or abs(colors[0][0] - colors[1][0]) < 96:
                raise ValueError(f"Missing or low-contrast Sky Stone Chest title in {file}: {colors}")
        # Sample one pixel per logical pixel. Keep the original PNG in the capture job.
        view = image.crop((x * 2, y * 2, (x + w) * 2, (y + h) * 2))
        return view.resize((w, h), Image.Resampling.NEAREST), controls


def main():
    profile = json.loads((REPORT / "sources.json").read_bytes())["profile"]
    expanded_action = "ELLIPSIS" if profile.startswith("atlas-1.21.1-") else "LINK"
    with (SOURCE / "manifest.csv").open(encoding="utf8") as manifest:
        rows = list(csv.DictReader(manifest))
    if not rows or len({row["label"] for row in rows}) != len(rows):
        raise ValueError("Empty atlas or duplicate presentation")
    with (REPORT / "views.csv").open("w", newline="", encoding="utf8") as result:
        out = csv.writer(result)
        out.writerow(["sheet", "label", "menu", "controls", "width", "height"])
        for start in range(0, len(rows), 15):
            page = start // 15 + 1
            group = rows[start:start + 15]
            views = [read_view(row, expanded_action) for row in group]
            width = max(368, max(view.width for view, _ in views) + 12)
            height = max(view.height for view, _ in views) + 30
            sheet = Image.new("RGB", (width * 3, height * ((len(group) + 2) // 3)), "#171e24")
            pen = ImageDraw.Draw(sheet)
            for i, (row, (view, controls)) in enumerate(zip(group, views)):
                x, y = i % 3 * width, i // 3 * height
                pen.text((x + 6, y + 4), row["label"])
                sheet.paste(view, (x + (width - view.width) // 2, y + 21))
                out.writerow([page, row["label"], row["menu"], controls, view.width, view.height])
            sheet.save(REPORT / f"views-{page}.png")
    print(f"Checked controls and visual bounds on {len(rows)} presentations")


if __name__ == "__main__":
    main()
