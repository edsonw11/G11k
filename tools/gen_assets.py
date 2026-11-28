#!/usr/bin/env python3
"""Generates every asset of Volta ao Mundo: pixel art sprites (PNG), the pixel font, the launcher icon and the
chiptune sounds (WAV). The road sprites, the pickup, the font and the sounds come from G12k (tools/gen_assets.py);
the palm, the landmarks and the finish arch are new.

All art is original and drawn here from text maps and polygons, so the look stays consistent.
Run:  python3 tools/gen_assets.py          (writes into android/app/src/main/res)
      python3 tools/gen_assets.py --preview (also writes dist/preview/sheet.png)
"""
import math
import os
import random
import struct
import sys
import wave

from PIL import Image, ImageDraw

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, "android", "app", "src", "main", "res")
DRAW = os.path.join(RES, "drawable-nodpi")
RAW = os.path.join(RES, "raw")
FONT_ORDER_JAVA = os.path.join(ROOT, "android", "app", "src", "main", "java", "com", "g11k", "corrida", "render", "FontOrder.java")

PAL = {
    "K": (43, 29, 26),     # outline
    "W": (255, 255, 255),
    "C": (255, 210, 58), "c": (215, 154, 18),
    "k": (59, 63, 70),
}
# lip colors of the G12k faces: hd_art.stylize keeps them as they are (no faces in this game yet)
LIPS_W = (206, 84, 96)
LIPS_M = (150, 90, 70)

def sprite(rows, name=None):
    width = max(len(r) for r in rows)
    for r in rows:
        if len(r) != width and name:
            print(f"  note: {name} row padded: {r!r}")
    img = Image.new("RGBA", (width, len(rows)), (0, 0, 0, 0))
    for y, row in enumerate(rows):
        for x, ch in enumerate(row.ljust(width, ".")):
            if ch != ".":
                img.putpixel((x, y), PAL[ch] + (255,))
    return img


STAR = [
    "...K...",
    "..KCK..",
    "KKKCKKK",
    "KCCCCCK",
    ".KCCCK.",
    ".KCKCK.",
    ".KK.KK.",
]

COIN = [
    "..KKKK..",
    ".KCCCCK.",
    "KCCWCCcK",
    "KCWCCCcK",
    "KCCCCCcK",
    "KCCCCcck",
    ".KccccK.",
    "..KKKK..",
]


# ---------------------------------------------------------------- vehicles and road things (drawn with polygons)
STEEL, STEEL_DARK, GLASS = (190, 198, 206, 255), (140, 148, 158, 255), (40, 48, 60, 255)
OUT = PAL["K"] + (255,)


def truck_rear():
    img = Image.new("RGBA", (46, 32), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    d.rectangle([3, 23, 10, 31], fill=(25, 25, 28, 255))
    d.rectangle([35, 23, 42, 31], fill=(25, 25, 28, 255))
    d.polygon([(11, 1), (34, 1), (44, 12), (44, 26), (1, 26), (1, 12)], fill=STEEL, outline=OUT)
    d.polygon([(13, 3), (32, 3), (39, 10), (6, 10)], fill=GLASS)
    d.rectangle([2, 13, 43, 14], fill=(255, 40, 60, 255))
    d.rectangle([2, 20, 43, 25], fill=STEEL_DARK)
    d.rectangle([18, 17, 27, 18], fill=(90, 96, 104, 255))
    return img


def car_rear(body):
    img = Image.new("RGBA", (30, 22), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    dark = tuple(int(c * 0.7) for c in body[:3]) + (255,)
    d.rectangle([2, 16, 7, 21], fill=(25, 25, 28, 255))
    d.rectangle([22, 16, 27, 21], fill=(25, 25, 28, 255))
    d.rounded_rectangle([5, 1, 24, 10], radius=3, fill=body, outline=OUT)
    d.rectangle([7, 3, 22, 8], fill=GLASS)
    d.rounded_rectangle([0, 8, 29, 18], radius=2, fill=body, outline=OUT)
    d.rectangle([1, 15, 28, 17], fill=dark)
    d.rectangle([2, 11, 6, 12], fill=(255, 60, 60, 255))
    d.rectangle([23, 11, 27, 12], fill=(255, 60, 60, 255))
    d.rectangle([11, 13, 18, 14], fill=(240, 240, 240, 255))
    return img


def cone():
    return sprite([
        "....KK....",
        "...KFFK...",
        "...KFFK...",
        "..KWWWWK..",
        "..KFFFFK..",
        "..KFFFFK..",
        ".KWWWWWWK.",
        ".KFFFFFFK.",
        ".KFFFFFFK.",
        "KKKKKKKKKK",
        "KkkkkkkkkK",
        "KKKKKKKKKK",
    ])


def ramp():
    img = Image.new("RGBA", (32, 12), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    d.polygon([(6, 0), (25, 0), (31, 11), (0, 11)], fill=(255, 210, 40, 255), outline=OUT)
    for x in range(2, 30, 7):
        d.polygon([(x, 10), (x + 3, 2), (x + 5, 2), (x + 2, 10)], fill=(40, 40, 40, 255))
    return img


def tree_d():
    img = Image.new("RGBA", (26, 36), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    d.rectangle([11, 22, 15, 35], fill=(138, 90, 43, 255), outline=OUT)
    d.ellipse([1, 1, 25, 27], fill=(60, 170, 75, 255), outline=OUT)
    d.ellipse([5, 5, 13, 12], fill=(110, 210, 120, 255))
    return img


def house_d(body, roof):
    img = Image.new("RGBA", (46, 40), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    d.rectangle([3, 16, 42, 39], fill=body, outline=OUT)
    d.polygon([(0, 17), (23, 1), (45, 17)], fill=roof, outline=OUT)
    d.rectangle([19, 26, 27, 39], fill=(156, 91, 46, 255), outline=OUT)
    d.rectangle([7, 21, 14, 28], fill=(191, 232, 255, 255), outline=OUT)
    d.rectangle([31, 21, 38, 28], fill=(191, 232, 255, 255), outline=OUT)
    return img


def building_d(body):
    img = Image.new("RGBA", (34, 62), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    d.rectangle([0, 0, 33, 61], fill=body, outline=OUT)
    for y in range(4, 54, 8):
        for x in range(4, 30, 8):
            d.rectangle([x, y, x + 4, y + 4], fill=(255, 243, 176, 255))
    d.rectangle([13, 52, 20, 61], fill=(60, 60, 70, 255))
    return img


def lamp_d():
    img = Image.new("RGBA", (10, 40), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    d.rectangle([4, 4, 5, 39], fill=(59, 63, 70, 255))
    d.rectangle([1, 0, 8, 4], fill=(255, 230, 128, 255), outline=OUT)
    return img


def bush_d():
    img = Image.new("RGBA", (26, 14), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    d.ellipse([0, 2, 25, 13], fill=(70, 160, 60, 255), outline=OUT)
    d.ellipse([4, 4, 10, 8], fill=(120, 210, 110, 255))
    return img


# ---------------------------------------------------------------- 5 x 7 pixel font
FONT_ORDER = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789!?:x+-.`'^~,"
FONT = {
    "A": [".###.", "#...#", "#...#", "#####", "#...#", "#...#", "#...#"],
    "B": ["####.", "#...#", "#...#", "####.", "#...#", "#...#", "####."],
    "C": [".###.", "#...#", "#....", "#....", "#....", "#...#", ".###."],
    "D": ["####.", "#...#", "#...#", "#...#", "#...#", "#...#", "####."],
    "E": ["#####", "#....", "#....", "####.", "#....", "#....", "#####"],
    "F": ["#####", "#....", "#....", "####.", "#....", "#....", "#...."],
    "G": [".###.", "#...#", "#....", "#.###", "#...#", "#...#", ".####"],
    "H": ["#...#", "#...#", "#...#", "#####", "#...#", "#...#", "#...#"],
    "I": [".###.", "..#..", "..#..", "..#..", "..#..", "..#..", ".###."],
    "J": ["..###", "...#.", "...#.", "...#.", "#..#.", "#..#.", ".##.."],
    "K": ["#...#", "#..#.", "#.#..", "##...", "#.#..", "#..#.", "#...#"],
    "L": ["#....", "#....", "#....", "#....", "#....", "#....", "#####"],
    "M": ["#...#", "##.##", "#.#.#", "#.#.#", "#...#", "#...#", "#...#"],
    "N": ["#...#", "##..#", "#.#.#", "#..##", "#...#", "#...#", "#...#"],
    "O": [".###.", "#...#", "#...#", "#...#", "#...#", "#...#", ".###."],
    "P": ["####.", "#...#", "#...#", "####.", "#....", "#....", "#...."],
    "Q": [".###.", "#...#", "#...#", "#...#", "#.#.#", "#..#.", ".##.#"],
    "R": ["####.", "#...#", "#...#", "####.", "#.#..", "#..#.", "#...#"],
    "S": [".####", "#....", "#....", ".###.", "....#", "....#", "####."],
    "T": ["#####", "..#..", "..#..", "..#..", "..#..", "..#..", "..#.."],
    "U": ["#...#", "#...#", "#...#", "#...#", "#...#", "#...#", ".###."],
    "V": ["#...#", "#...#", "#...#", "#...#", "#...#", ".#.#.", "..#.."],
    "W": ["#...#", "#...#", "#...#", "#.#.#", "#.#.#", "##.##", "#...#"],
    "X": ["#...#", "#...#", ".#.#.", "..#..", ".#.#.", "#...#", "#...#"],
    "Y": ["#...#", "#...#", ".#.#.", "..#..", "..#..", "..#..", "..#.."],
    "Z": ["#####", "....#", "...#.", "..#..", ".#...", "#....", "#####"],
    "0": [".###.", "#...#", "#..##", "#.#.#", "##..#", "#...#", ".###."],
    "1": ["..#..", ".##..", "..#..", "..#..", "..#..", "..#..", ".###."],
    "2": [".###.", "#...#", "....#", "...#.", "..#..", ".#...", "#####"],
    "3": ["####.", "....#", "....#", ".###.", "....#", "....#", "####."],
    "4": ["...#.", "..##.", ".#.#.", "#..#.", "#####", "...#.", "...#."],
    "5": ["#####", "#....", "####.", "....#", "....#", "#...#", ".###."],
    "6": [".###.", "#....", "#....", "####.", "#...#", "#...#", ".###."],
    "7": ["#####", "....#", "...#.", "..#..", ".#...", ".#...", ".#..."],
    "8": [".###.", "#...#", "#...#", ".###.", "#...#", "#...#", ".###."],
    "9": [".###.", "#...#", "#...#", ".####", "....#", "....#", ".###."],
    "!": ["..#..", "..#..", "..#..", "..#..", "..#..", ".....", "..#.."],
    "?": [".###.", "#...#", "....#", "...#.", "..#..", ".....", "..#.."],
    ":": [".....", "..#..", "..#..", ".....", "..#..", "..#..", "....."],
    "x": [".....", ".....", "#...#", ".#.#.", "..#..", ".#.#.", "#...#"],
    "+": [".....", "..#..", "..#..", "#####", "..#..", "..#..", "....."],
    "-": [".....", ".....", ".....", "#####", ".....", ".....", "....."],
    ".": [".....", ".....", ".....", ".....", ".....", ".....", "..#.."],
    # accent marks: drawn by the game above a letter (bottom two rows are the mark)
    "`": [".....", ".....", ".....", ".....", ".....", ".#...", "..#.."],
    "'": [".....", ".....", ".....", ".....", ".....", "...#.", "..#.."],
    "^": [".....", ".....", ".....", ".....", ".....", "..#..", ".#.#."],
    "~": [".....", ".....", ".....", ".....", ".....", ".#..#", "#.##."],
    ",": [".....", ".....", ".....", ".....", "..#..", "..#..", ".#..."],
}


def font_atlas():
    img = Image.new("RGBA", (6 * len(FONT_ORDER), 7), (0, 0, 0, 0))
    for i, ch in enumerate(FONT_ORDER):
        for y, row in enumerate(FONT[ch]):
            for x, c in enumerate(row):
                if c == "#":
                    img.putpixel((i * 6 + x, y), (255, 255, 255, 255))
    return img



# ---------------------------------------------------------------- new for Volta ao Mundo: palm, landmarks, finish arch
def palm():
    img = Image.new("RGBA", (30, 46), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    trunk, trunk_dark = (176, 122, 70, 255), (130, 86, 48, 255)
    for i in range(9):  # a gently curved trunk made of rings
        y = 44 - i * 4
        x = 13 + int(round(3 * math.sin(i / 8 * 1.6)))
        d.rectangle([x, y - 4, x + 4, y], fill=trunk, outline=OUT)
        d.line([(x + 1, y - 1), (x + 3, y - 1)], fill=trunk_dark)
    leaf, leaf_dark = (70, 175, 70, 255), (44, 128, 52, 255)
    cx, cy = 17, 9
    for ang in (-160, -120, -60, -20, 200, 90):
        a = math.radians(ang)
        tip = (cx + math.cos(a) * 14, cy + math.sin(a) * 9 + 4)
        mid = (cx + math.cos(a) * 7, cy + math.sin(a) * 4 - 2)
        d.polygon([(cx, cy - 1), mid, tip, (mid[0], mid[1] + 3), (cx, cy + 2)], fill=leaf, outline=OUT)
        d.line([(cx, cy), mid, tip], fill=leaf_dark)
    for dx in (-2, 2):
        d.ellipse([cx + dx - 2, cy + 1, cx + dx + 2, cy + 5], fill=(120, 80, 40, 255), outline=OUT)
    return img


def landmark_twin_hills():
    """Two round granite hills by the sea (a famous bay), a little cable car between them."""
    img = Image.new("RGBA", (128, 74), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    rock, rock_dark, green = (150, 138, 128, 255), (112, 102, 96, 255), (74, 150, 70, 255)
    d.ellipse([4, 30, 54, 92], fill=rock, outline=OUT)            # the small hill
    d.chord([4, 30, 54, 92], 200, 260, fill=rock_dark)
    d.ellipse([56, 2, 120, 118], fill=rock, outline=OUT)         # the tall one
    d.chord([56, 2, 120, 118], 195, 250, fill=rock_dark)
    for x0, x1 in ((6, 52), (58, 118)):
        d.rectangle([x0, 56, x1, 62], fill=green)
    d.rectangle([0, 62, 127, 73], fill=(61, 140, 214, 255), outline=OUT)
    d.line([(6, 66), (30, 66)], fill=(160, 214, 250, 255))
    d.line([(70, 69), (100, 69)], fill=(160, 214, 250, 255))
    d.line([(30, 31), (88, 4)], fill=OUT)                         # the cable
    d.rectangle([56, 15, 62, 20], fill=(230, 60, 50, 255), outline=OUT)
    d.line([(59, 15), (59, 17)], fill=OUT)
    return img


def landmark_waterfall():
    """A tall waterfall between green cliffs, with mist at the bottom."""
    img = Image.new("RGBA", (104, 72), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    cliff, cliff_dark, top = (112, 92, 70, 255), (86, 70, 54, 255), (70, 160, 66, 255)
    d.polygon([(0, 71), (0, 10), (12, 6), (36, 8), (40, 71)], fill=cliff, outline=OUT)
    d.polygon([(64, 71), (66, 6), (90, 4), (103, 10), (103, 71)], fill=cliff, outline=OUT)
    d.polygon([(0, 10), (12, 4), (36, 6), (38, 12), (0, 14)], fill=top, outline=OUT)
    d.polygon([(66, 6), (90, 2), (103, 8), (103, 12), (66, 12)], fill=top, outline=OUT)
    for x in (8, 22, 78, 92):
        d.line([(x, 20), (x - 3, 60)], fill=cliff_dark)
    d.rectangle([38, 8, 66, 64], fill=(170, 220, 250, 255), outline=OUT)
    for x in range(41, 64, 4):
        d.line([(x, 10), (x, 62)], fill=(255, 255, 255, 255))
    for cx in (40, 52, 64):
        d.ellipse([cx - 9, 58, cx + 9, 71], fill=(240, 248, 255, 255), outline=OUT)
    return img


def finish_arch():
    """Two posts beside the road and a checkered banner with CHEGADA on it."""
    img = Image.new("RGBA", (116, 64), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    for x0 in (2, 106):
        d.rectangle([x0, 10, x0 + 7, 63], fill=(236, 236, 240, 255), outline=OUT)
        d.rectangle([x0 + 1, 52, x0 + 6, 62], fill=(220, 50, 50, 255))
    d.rectangle([0, 0, 115, 19], fill=(220, 50, 50, 255), outline=OUT)
    for i in range(0, 114, 4):
        for row in (1, 15):
            if (i // 4 + row) % 2 == 0:
                d.rectangle([1 + i, row, 4 + i, row + 3], fill=(255, 255, 255, 255))
            else:
                d.rectangle([1 + i, row, 4 + i, row + 3], fill=(30, 30, 36, 255))
    x = 58 - (7 * 6 - 1) // 2
    for ch in "CHEGADA":
        for yy, r in enumerate(FONT[ch]):
            for xx, c in enumerate(r):
                if c == "#":
                    img.putpixel((x + xx, 6 + yy), (255, 255, 255, 255))
        x += 6
    return img


# ---------------------------------------------------------------- write sprites
def build_sprites():
    out = {}
    out["truck_rear"] = truck_rear()
    for i, col in enumerate([(224, 72, 72, 255), (61, 123, 224, 255), (242, 194, 48, 255)]):
        out[f"car_{i}"] = car_rear(col)
    PAL.update({"F": (255, 140, 20)})
    out["cone"] = cone()
    out["ramp"] = ramp()
    out["tree_d"] = tree_d()
    out["palm"] = palm()
    out["bush_d"] = bush_d()
    out["house_d0"] = house_d((255, 217, 160, 255), (192, 80, 77, 255))
    out["house_d1"] = house_d((184, 224, 240, 255), (79, 127, 192, 255))
    out["building_d0"] = building_d((181, 101, 90, 255))
    out["building_d1"] = building_d((140, 155, 174, 255))
    out["lamp_d"] = lamp_d()
    out["landmark_twin_hills"] = landmark_twin_hills()
    out["landmark_waterfall"] = landmark_waterfall()
    out["finish_arch"] = finish_arch()
    out["star"] = sprite(STAR)
    out["coin"] = sprite(COIN)
    out["font"] = font_atlas()
    # art owned by separate modules (one per area, so each can grow alone)
    import country_art
    import car_art
    import edu_art
    out.update(country_art.build(sprite, PAL))
    out.update(car_art.build(sprite, PAL))
    out.update(edu_art.build(sprite, PAL))
    return out


def launcher_icon(sprites):
    """The pickup from behind on a road that runs to the horizon, under a big sun."""
    size = 48
    img = Image.new("RGBA", (size, size), (120, 200, 255, 255))
    d = ImageDraw.Draw(img)
    d.ellipse([28, 4, 42, 18], fill=(255, 214, 70, 255), outline=OUT)
    d.rectangle([0, 22, size, size], fill=(110, 190, 80, 255))
    d.polygon([(21, 22), (27, 22), (44, 48), (4, 48)], fill=(107, 111, 118, 255))
    d.polygon([(23, 22), (25, 22), (25.5, 48), (22.5, 48)], fill=(255, 255, 255, 255))
    truck = sprites["truck_rear"].resize((34, 24), Image.NEAREST)
    img.alpha_composite(truck, (7, 23))
    return img


# ---------------------------------------------------------------- sounds (original chiptune)
SR = 11025


def tone(freq, dur, vol=0.3, kind="square", duty=0.25, sweep_to=None, decay=True):
    n = int(SR * dur)
    out = []
    phase = 0.0
    for i in range(n):
        t = i / n
        f = freq if sweep_to is None else freq + (sweep_to - freq) * t
        phase = (phase + f / SR) % 1.0
        if kind == "square":
            v = 1.0 if phase < duty else -1.0
        elif kind == "tri":
            v = 4 * abs(phase - 0.5) - 1
        elif kind == "sine":
            v = math.sin(2 * math.pi * phase)
        else:
            v = random.uniform(-1, 1)
        env = (1 - t) ** 1.5 if decay else min(1.0, (1 - t) * 8)
        attack = min(1.0, i / (SR * 0.004))
        out.append(v * vol * env * attack)
    return out


def silence(dur):
    return [0.0] * int(SR * dur)


def write_wav(name, samples, bits=16):
    path = os.path.join(RAW, name + ".wav")
    with wave.open(path, "wb") as w:
        w.setnchannels(1)
        w.setsampwidth(bits // 8)
        w.setframerate(SR)
        if bits == 8:
            w.writeframes(bytes(int(max(-1, min(1, s)) * 120) + 128 for s in samples))
        else:
            w.writeframes(b"".join(struct.pack("<h", int(max(-1, min(1, s)) * 32000)) for s in samples))


def note(name):
    names = {"C": 0, "D": 2, "E": 4, "F": 5, "G": 7, "A": 9, "B": 11}
    semis = names[name[0]] + (1 if "#" in name else 0) + (int(name[-1]) + 1) * 12
    return 440.0 * 2 ** ((semis - 69) / 12)


def song(bpm, melody, bass, arp=False, repeats=2):
    """Original chiptune: square lead, pulsing triangle bass, noise drums."""
    eighth = 60 / bpm / 2
    bar_len = int(SR * eighth * 8)
    mix = [0.0] * (bar_len * len(melody) * repeats + SR)

    def put(start, samples):
        for k, v in enumerate(samples):
            if start + k < len(mix):
                mix[start + k] += v

    pos = 0
    for rep in range(repeats):
        for bar, root in zip(melody, bass):
            steps = bar.split()
            for i, st in enumerate(steps):
                if st in (".", "-"):
                    continue
                length = 1
                while i + length < len(steps) and steps[i + length] == "-":
                    length += 1
                put(pos + int(SR * eighth * i), tone(note(st), eighth * length * 0.92, 0.17, "square", 0.25))
            r = note(root)
            for e in range(8):  # driving bass: root and octave on eighths
                f = r * (2 if e % 2 else 1)
                put(pos + int(SR * eighth * e), tone(f, eighth * 0.9, 0.2, "tri", decay=False))
                if arp:
                    put(pos + int(SR * eighth * e), tone(r * [4, 5, 6, 8][e % 4], eighth * 0.45, 0.05, "square", 0.5))
            for beat in range(4):
                t0 = pos + int(SR * eighth * 2 * beat)
                if beat % 2 == 0:
                    put(t0, tone(160, 0.09, 0.35, "sine", sweep_to=50))  # kick
                else:
                    put(t0, tone(0, 0.08, 0.16, "noise"))  # snare
                put(t0 + int(SR * eighth), tone(0, 0.025, 0.05, "noise"))  # hat
            pos += bar_len
    return mix[:pos]


def build_sounds():
    random.seed(7)
    write_wav("sfx_coin", tone(988, 0.05, 0.25, decay=False) + tone(1319, 0.2, 0.25))
    write_wav("sfx_bump", tone(0, 0.08, 0.3, "noise") + tone(260, 0.2, 0.3, "tri", sweep_to=120))
    write_wav("sfx_skid", tone(0, 0.45, 0.22, "noise"))
    write_wav("sfx_green", tone(784, 0.2, 0.3, "sine") + tone(1047, 0.4, 0.3, "sine"))
    write_wav("sfx_dash", tone(0, 0.05, 0.2, "noise") + tone(300, 0.25, 0.22, "square", 0.5, sweep_to=1400))
    write_wav("sfx_whoosh", tone(0, 0.14, 0.18, "noise", decay=False))
    write_wav("sfx_honk", [a + b for a, b in zip(tone(392, 0.3, 0.2, "square", 0.5, decay=False), tone(494, 0.3, 0.2, "square", 0.5, decay=False))])
    write_wav("sfx_boing", tone(180, 0.32, 0.3, "tri", sweep_to=980))
    write_wav("sfx_beep", tone(660, 0.12, 0.28, "square", 0.5))
    write_wav("sfx_go", tone(1320, 0.35, 0.3, "square", 0.5))
    write_wav("sfx_hooray", tone(523, 0.09, 0.25, decay=False) + tone(659, 0.09, 0.25, decay=False) + tone(784, 0.09, 0.25, decay=False)
              + tone(1047, 0.18, 0.25, decay=False) + tone(784, 0.09, 0.25, decay=False) + tone(1047, 0.5, 0.3))
    write_wav("sfx_button", tone(880, 0.08, 0.25, "square", 0.5))
    # engine loop: whole number of periods so it loops without a click
    eng = [0.18 * (1.0 if (i * 68 / SR) % 1.0 < 0.3 else -1.0) + random.uniform(-0.03, 0.03) for i in range(int(SR * 0.5))]
    write_wav("sfx_engine", eng)
    drive_melody = [
        "A4 . C5 . E5 . A5 G5", "F5 . E5 . C5 . D5 .", "G4 . B4 . D5 . G5 F5", "E5 . D5 . B4 . C5 .",
        "A5 - G5 - E5 - C5 D5", "F5 - E5 - D5 - C5 .", "B4 C5 D5 E5 F5 G5 A5 B5", "C6 - - . G5 - - .",
    ]
    write_wav("music_drive", song(168, drive_melody, ["A1", "F1", "G1", "C2", "A1", "F1", "G1", "C2"], arp=True), bits=8)


ICON_SIZES = (("mipmap-mdpi", 48), ("mipmap-hdpi", 72), ("mipmap-xhdpi", 96), ("mipmap-xxhdpi", 144), ("mipmap-xxxhdpi", 192))


def main():
    os.makedirs(DRAW, exist_ok=True)
    os.makedirs(RAW, exist_ok=True)
    sprites = build_sprites()
    for name, img in sprites.items():
        img.save(os.path.join(DRAW, name + ".png"))
    icon = launcher_icon(sprites)
    for folder, px in ICON_SIZES:
        os.makedirs(os.path.join(RES, folder), exist_ok=True)
        icon.resize((px, px), Image.NEAREST).save(os.path.join(RES, folder, "ic_launcher.png"))
    import dev_icon  # the dev APK gets the same icon in gray with a DEV band
    dev_icon.write_dev_icons(icon, os.path.join(ROOT, "android", "app", "src", "dev", "res"), ICON_SIZES)
    build_sounds()
    with open(FONT_ORDER_JAVA, "w") as f:
        f.write("package com.g11k.corrida.render;\n\n/** Generated by tools/gen_assets.py: glyph order of res/drawable-nodpi/font.png. */\n"
                "final class FontOrder {\n    static final String CHARS = \"" + FONT_ORDER.replace("\\", "\\\\").replace('"', '\\"')
                + "\";\n\n    private FontOrder() { }\n}\n")
    if "--preview" in sys.argv:
        preview(sprites, icon)
    print(f"ok: {len(sprites)} sprites, icon, sounds")


def preview(sprites, icon):
    os.makedirs(os.path.join(ROOT, "dist", "preview"), exist_ok=True)
    items = [v for k, v in sprites.items() if k != "font"] + [icon]
    w = sum(i.width + 4 for i in items)
    sheet = Image.new("RGBA", (w, 80), (90, 170, 230, 255))
    x = 2
    for i in items:
        sheet.alpha_composite(i, (x, 2))
        x += i.width + 4
    sheet.alpha_composite(sprites["font"], (2, 72))
    sheet.resize((sheet.width * 3, sheet.height * 3), Image.NEAREST).save(os.path.join(ROOT, "dist", "preview", "sheet.png"))


if __name__ == "__main__":
    main()
