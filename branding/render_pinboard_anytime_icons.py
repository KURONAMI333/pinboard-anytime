# -*- coding: utf-8 -*-
"""Pinboard, Anytime icon — round 1. Class ① original → Subject-Max.

Subject = the pinboard face (cork + wood frame + note + pins), cropped from the
block-front texture's 12x14 content region. Placed BIG (75-90% of frame), no
ring/glow/badge. 6 candidates: transparent x2 scales + flat rounded-rect bg x4
colors. Contact sheet carries 96px / 48px legibility insets.
"""

import os
from PIL import Image, ImageDraw

SS, OUT = 4, 512
N = OUT * SS
HERE = os.path.dirname(__file__)
RES = os.path.abspath(os.path.join(HERE, "..", "src", "main", "resources"))
FRONT = os.path.join(
    RES, "assets", "pinboard_anytime", "textures", "block", "pinboard_front.png"
)
OUTDIR = os.path.join(HERE, "icon-candidates")
os.makedirs(OUTDIR, exist_ok=True)

# Subject: crop the 12x14 board face (region (2,1)-(14,15) of the 16px front tex)
front = Image.open(FRONT).convert("RGBA")
subject = front.crop((2, 1, 14, 15))  # 12 wide x 14 tall
SW, SH = subject.size  # 12, 14


def place_subject(canvas, factor):
    """Composite the subject scaled by an integer factor, centered."""
    sized = subject.resize((SW * factor, SH * factor), Image.NEAREST)
    x = (OUT - sized.width) // 2
    y = (OUT - sized.height) // 2
    canvas.alpha_composite(sized, (x, y))
    return canvas


def rounded_bg(rgb):
    """Flat rounded-rect background, supersampled for smooth corners."""
    big = Image.new("RGBA", (N, N), (0, 0, 0, 0))
    d = ImageDraw.Draw(big)
    margin = int(N * 0.02)
    radius = int(N * 0.20)  # ~20% rounded
    d.rounded_rectangle(
        [margin, margin, N - margin, N - margin], radius=radius, fill=rgb + (255,)
    )
    return big.resize((OUT, OUT), Image.LANCZOS)


def shadow_under(canvas, factor):
    """1px (at subject scale) soft drop shadow behind the subject."""
    sized = subject.resize((SW * factor, SH * factor), Image.NEAREST)
    alpha = sized.split()[3].point(lambda v: 90 if v > 0 else 0)
    sh = Image.new("RGBA", (OUT, OUT), (0, 0, 0, 0))
    x = (OUT - sized.width) // 2
    y = (OUT - sized.height) // 2
    off = max(2, factor // 8)
    sh.paste((0, 0, 0, 90), (x + off, y + off), alpha)
    return Image.alpha_composite(canvas, sh)


# factor 32 => 12*32=384 (75% w), 14*32=448 (87.5% h). factor 34 => 408 / 476 (93% h, fuller)
CANDS = [
    ("A_transparent_f32", None, 32),
    ("B_transparent_f34", None, 34),
    ("C_slate_f30", (40, 44, 52), 30),
    ("D_navy_f30", (26, 38, 64), 30),
    ("E_darkwood_f30", (58, 38, 22), 30),
    ("F_tan_f30", (214, 176, 126), 30),
]

finals = {}
for name, bg, f in CANDS:
    canvas = (
        Image.new("RGBA", (OUT, OUT), (0, 0, 0, 0)) if bg is None else rounded_bg(bg)
    )
    if bg is not None:
        canvas = shadow_under(canvas, f)
    canvas = place_subject(canvas, f)
    canvas.save(os.path.join(OUTDIR, f"pa_{name}.png"))
    finals[name] = canvas
    print("saved", name)

# --- contact sheet: 2 rows x 3, big tile + 96/48 insets, on neutral checker-ish bg ---
TILE, PAD, LABEL = 300, 24, 26
cols, rows = 3, 2
sw = PAD + cols * (TILE + PAD)
sh = PAD + rows * (TILE + LABEL + PAD)
sheet = Image.new("RGBA", (sw, sh), (52, 54, 60, 255))
sd = ImageDraw.Draw(sheet)
checker = Image.new("RGBA", (TILE, TILE), (70, 72, 78, 255))
cd = ImageDraw.Draw(checker)
for yy in range(0, TILE, 20):
    for xx in range(0, TILE, 20):
        if (xx // 20 + yy // 20) % 2 == 0:
            cd.rectangle([xx, yy, xx + 19, yy + 19], fill=(60, 62, 68, 255))

for i, (name, _, _) in enumerate(CANDS):
    t = finals[name]
    cx = PAD + (i % cols) * (TILE + PAD)
    cy = PAD + LABEL + (i // cols) * (TILE + LABEL + PAD)
    sheet.alpha_composite(checker, (cx, cy))
    sheet.alpha_composite(t.resize((TILE, TILE), Image.LANCZOS), (cx, cy))
    # 96 + 48 insets bottom-right
    i96 = t.resize((96, 96), Image.LANCZOS)
    i48 = t.resize((48, 48), Image.LANCZOS)
    sheet.alpha_composite(i96, (cx + TILE - 96 - 6, cy + TILE - 96 - 6))
    sheet.alpha_composite(i48, (cx + TILE - 96 - 6 - 48 - 8, cy + TILE - 48 - 6))
    sd.rectangle(
        [cx + TILE - 96 - 6, cy + TILE - 96 - 6, cx + TILE - 6, cy + TILE - 6],
        outline=(150, 150, 150),
    )
    sd.rectangle(
        [
            cx + TILE - 96 - 6 - 48 - 8,
            cy + TILE - 48 - 6,
            cx + TILE - 96 - 6 - 8,
            cy + TILE - 6,
        ],
        outline=(150, 150, 150),
    )
    sd.text((cx + 2, cy - 20), name, fill=(230, 230, 230))

sheet.convert("RGB").save(os.path.join(OUTDIR, "_contact_sheet.png"))
print("saved _contact_sheet.png")
