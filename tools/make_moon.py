#!/usr/bin/env python3
"""Cuts the moon images used by the app out of a photograph.

Usage: python3 tools/make_moon.py SOURCE.jpg

SOURCE is NASA/JPL/USGS image PIA00405, from the Galileo spacecraft (public
domain): https://commons.wikimedia.org/wiki/File:Full_moon.jpeg
Needs Pillow and NumPy.
"""

import sys
from pathlib import Path

import numpy as np
from PIL import Image, ImageDraw

SIZE = 768
# The average colour of the new moon.
NEW_MOON = (0x57, 0x5B, 0x6B)
# How much of the photograph's contrast the new moon keeps.
NEW_CONTRAST = 0.25
# The photograph is not quite full: there is a sliver of shadow at the upper
# left. The crop moves this far down and right to leave it out.
SHADOW = 10
OUT = Path(__file__).resolve().parent.parent / "app/src/main/res/drawable-nodpi"


def fit_circle(image):
    """Least-squares circle through the left and right edges of the disc."""
    lit = np.asarray(image.convert("L")) > 24
    points = []
    for y in range(0, lit.shape[0], 4):
        xs = np.flatnonzero(lit[y])
        if xs.size:
            points += [(xs[0], y), (xs[-1] + 1, y)]
    p = np.array(points, dtype=float)
    keep = np.ones(len(p), bool)
    for _ in range(5):
        a = np.c_[2 * p, np.ones(len(p))]
        cx, cy, c = np.linalg.lstsq(a[keep], (p**2).sum(1)[keep], rcond=None)[0]
        r = np.sqrt(c + cx**2 + cy**2)
        # Drop points where shadow or noise hides the true edge.
        keep = np.abs(np.hypot(p[:, 0] - cx, p[:, 1] - cy) - r) < 4
    return cx, cy, r


def main():
    source = Image.open(sys.argv[1]).convert("RGB")
    cx, cy, r = fit_circle(source)
    print(f"disc: centre ({cx:.1f}, {cy:.1f}), radius {r:.1f}")
    # A smaller circle that leaves out the shadow, and the dark fringe left by
    # the black background.
    cx, cy, r = cx + SHADOW, cy + SHADOW, r - SHADOW * 2**0.5 - 2
    disc = source.resize((SIZE, SIZE), Image.LANCZOS, box=(cx - r, cy - r, cx + r, cy + r))

    # Drawn large and shrunk, for a smooth edge.
    mask = Image.new("L", (SIZE * 4, SIZE * 4))
    ImageDraw.Draw(mask).ellipse((0, 0, SIZE * 4 - 1, SIZE * 4 - 1), fill=255)
    mask = mask.resize((SIZE, SIZE), Image.LANCZOS)

    grey = np.asarray(disc.convert("L"), dtype=float)
    inside = np.asarray(mask) == 255
    shade = 1 + NEW_CONTRAST * (grey / grey[inside].mean() - 1)
    dim = np.clip(shade[..., None] * NEW_MOON, 0, 255).round().astype(np.uint8)

    for name, image in (("moon_full", disc), ("moon_new", Image.fromarray(dim))):
        image.putalpha(mask)
        image.save(OUT / f"{name}.png", optimize=True)


if __name__ == "__main__":
    main()
