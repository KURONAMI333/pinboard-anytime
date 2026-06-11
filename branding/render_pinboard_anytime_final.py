# -*- coding: utf-8 -*-
"""Pinboard, Anytime icon — FINAL. KURONAMI333 picked C: slate rounded bg + board face (Subject-Max).

Outputs:
  branding/pinboard_anytime_icon_512/256/128/64.png   publish masters
  src/main/resources/logo.png                         in-jar logo (256) for mod menu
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

SLATE = (40, 44, 52)
FACTOR = 30

front = Image.open(FRONT).convert("RGBA")
subject = front.crop((2, 1, 14, 15))  # 12 x 14 board face
SW, SH = subject.size


def build_master():
    big = Image.new("RGBA", (N, N), (0, 0, 0, 0))
    d = ImageDraw.Draw(big)
    margin = int(N * 0.02)
    radius = int(N * 0.20)
    d.rounded_rectangle(
        [margin, margin, N - margin, N - margin], radius=radius, fill=SLATE + (255,)
    )
    canvas = big.resize((OUT, OUT), Image.LANCZOS)

    sized = subject.resize((SW * FACTOR, SH * FACTOR), Image.NEAREST)
    x = (OUT - sized.width) // 2
    y = (OUT - sized.height) // 2

    # soft drop shadow
    alpha = sized.split()[3].point(lambda v: 90 if v > 0 else 0)
    sh = Image.new("RGBA", (OUT, OUT), (0, 0, 0, 0))
    off = max(2, FACTOR // 8)
    sh.paste((0, 0, 0, 90), (x + off, y + off), alpha)
    canvas = Image.alpha_composite(canvas, sh)

    canvas.alpha_composite(sized, (x, y))
    return canvas


master = build_master()
for sz in (512, 256, 128, 64):
    master.resize((sz, sz), Image.LANCZOS).save(
        os.path.join(HERE, f"pinboard_anytime_icon_{sz}.png")
    )
    print("saved", sz)

master.resize((256, 256), Image.LANCZOS).save(os.path.join(RES, "logo.png"))
print("saved in-jar logo.png (256)")
