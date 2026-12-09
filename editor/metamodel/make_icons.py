#!/usr/bin/env python3
"""
Icons of the harness elements (Pillow): images/m<entity>.png (20x20, tree
and toolbar), images/<entity>.png (44x44, INGENIAS view) and
images/diag_HarnessModel.png (64x64, the diagram). Run from the editor folder.
"""
import os
import sys

from PIL import Image, ImageDraw, ImageFont

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import harness_spec as spec  # noqa: E402

FONTS = ["/System/Library/Fonts/Supplemental/Arial Bold.ttf",
         "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"]


def font(size):
    for f in FONTS:
        if os.path.exists(f):
            return ImageFont.truetype(f, size)
    return ImageFont.load_default()


def badge(size, color, letter, scale=4):
    s = size * scale
    im = Image.new("RGBA", (s, s), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    pad = max(1, s // 16)
    d.rounded_rectangle([pad, pad, s - pad - 1, s - pad - 1], radius=s // 4, fill=color + (255,),
                        outline=tuple(max(0, c - 60) for c in color) + (255,), width=max(1, s // 24))
    fs = int(s * (0.62 if len(letter) == 1 else 0.44 if len(letter) == 2 else 0.34))
    f = font(fs)
    box = d.textbbox((0, 0), letter, font=f)
    w, h = box[2] - box[0], box[3] - box[1]
    d.text(((s - w) / 2 - box[0], (s - h) / 2 - box[1]), letter, font=f, fill=(255, 255, 255, 255))
    return im.resize((size, size), Image.LANCZOS)


def diagram_icon():
    s = 64 * 4
    im = Image.new("RGBA", (s, s), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    # the agent (outer harness) around an intelligence, with its tools
    d.ellipse([20, 20, s - 20, s - 20], outline=(30, 64, 175, 255), width=18)
    d.ellipse([70, 70, s - 70, s - 70], fill=(37, 99, 235, 255))
    f = font(64)
    box = d.textbbox((0, 0), "AI", font=f)
    d.text(((s - box[2] + box[0]) / 2 - box[0], (s - box[3] + box[1]) / 2 - box[1]), "AI", font=f,
           fill=(255, 255, 255, 255))
    for x, y, c in ((8, 8, (234, 88, 12)), (s - 72, 8, (220, 38, 38)), (8, s - 72, (5, 150, 105)),
                    (s - 72, s - 72, (219, 39, 119))):
        d.rounded_rectangle([x, y, x + 64, y + 64], radius=14, fill=c + (255,))
    return im.resize((64, 64), Image.LANCZOS)


def main():
    for name, d in spec.ENTITIES.items():
        badge(20, d["color"], d["letter"]).save(f"images/m{name.lower()}.png")
        badge(44, d["color"], d["letter"]).save(f"images/{name.lower()}.png")
    diagram_icon().save(f"images/diag_{spec.HARNESS['name']}.png")
    print("icons written")


if __name__ == "__main__":
    main()
