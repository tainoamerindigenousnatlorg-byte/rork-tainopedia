"""Cuts the header emblem and lettering out of the owner's original logo. Crops and scales only; nothing is redrawn."""
from pathlib import Path

import numpy as np
from PIL import Image

root = Path(__file__).resolve().parent.parent / "app/src/main"
logo = np.array(Image.open(root / "assets/brand/tainopedia-logo-original.png").convert("RGBA"))
DENSITIES = {"mdpi": 1, "hdpi": 1.5, "xhdpi": 2, "xxhdpi": 3, "xxxhdpi": 4}
# The clear gap between the book and the lettering lies between rows 1008 and 1023.
PARTS = {"logo_emblem": (0, 1015, 64), "logo_wordmark": (1015, 1254, 260)}

for name, (top, bottom, width_dp) in PARTS.items():
    part = logo[top:bottom]
    dark = (part[..., 3] > 128) & (part[..., :3].sum(2) < 250)
    ys, xs = np.where(dark)
    # Two pixels of room keep the soft outer edge of the outline.
    box = (max(xs.min() - 2, 0), max(ys.min() - 2, 0), min(xs.max() + 3, part.shape[1]), min(ys.max() + 3, part.shape[0]))
    image = Image.fromarray(part).crop(tuple(int(v) for v in box))
    print(name, image.size, round(image.width / image.height, 4))
    for density, scale in DENSITIES.items():
        width = round(width_dp * scale)
        size = (width, round(width * image.height / image.width))
        folder = root / f"res/drawable-{density}"
        folder.mkdir(exist_ok=True)
        image.convert("RGBa").resize(size, Image.LANCZOS).convert("RGBA").save(folder / f"{name}.webp", lossless=True, quality=100, exact=False)
