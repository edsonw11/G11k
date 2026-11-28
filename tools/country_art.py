"""Sprites of the country area, merged by gen_assets.build_sprites. Returns {name: PIL image}.

Roadside props are named prop_<name>[_<variant>] (Prop.spriteName), landmarks landmark_<name> (LandmarkKind.spriteName).
Everything is original: simple shapes, thick dark outline, flat colors with one soft shade.
Preview:  python3 tools/country_art.py   (writes dist/preview/countries.png)
"""
import math
import os

from PIL import Image, ImageDraw

K = (43, 29, 26, 255)
CLEAR = (0, 0, 0, 0)


def c(r, g, b):
    return (r, g, b, 255)


def shade(col, f=0.78):
    return tuple(int(v * f) for v in col[:3]) + (255,)


def light(col, f=0.35):
    return tuple(int(v + (255 - v) * f) for v in col[:3]) + (255,)


def canvas(w, h):
    img = Image.new("RGBA", (w, h), CLEAR)
    return img, ImageDraw.Draw(img)


def rr(d, box, fill, r=2):
    d.rounded_rectangle(box, radius=r, fill=fill, outline=K)


def rect(d, box, fill):
    d.rectangle(box, fill=fill, outline=K)


def poly(d, pts, fill):
    d.polygon(pts, fill=fill, outline=K)


def ell(d, box, fill):
    d.ellipse(box, fill=fill, outline=K)


# ------------------------------------------------------------------ props
def cactus(variant):
    img, d = canvas(24, 34)
    g = c(70, 168, 84)
    if variant == 0:  # a tall cactus with two arms
        rr(d, [9, 3, 15, 33], g, 3)
        rr(d, [2, 15, 10, 19], g, 2)
        rr(d, [2, 8, 6, 19], g, 2)
        rr(d, [14, 19, 22, 23], g, 2)
        rr(d, [18, 12, 22, 23], g, 2)
        d.line([(13, 6), (13, 30)], fill=shade(g))
    else:  # a round one with a flower
        ell(d, [4, 14, 20, 33], g)
        d.line([(12, 16), (12, 31)], fill=shade(g))
        d.line([(8, 18), (8, 30)], fill=shade(g))
        d.line([(16, 18), (16, 30)], fill=shade(g))
        ell(d, [9, 10, 15, 16], c(255, 120, 160))
        d.point([(12, 13)], fill=c(255, 220, 90))
    return img


def pine(snow):
    img, d = canvas(24, 40)
    rect(d, [10, 32, 14, 39], c(120, 78, 44))
    g = c(34, 112, 70)
    for top, bot, half in ((2, 14, 6), (9, 23, 9), (17, 34, 11)):
        poly(d, [(12, top), (12 + half, bot), (12 - half, bot)], g)
        d.line([(12, top + 3), (12 - half + 3, bot - 2)], fill=shade(g, 0.8))
        if snow:
            poly(d, [(12, top), (12 + half * 0.62, top + (bot - top) * 0.55), (12 + 3, top + (bot - top) * 0.45),
                     (12, top + (bot - top) * 0.6), (12 - 3, top + (bot - top) * 0.45), (12 - half * 0.62, top + (bot - top) * 0.55)],
                 c(244, 248, 252))
    return img


def vineyard():
    img, d = canvas(38, 22)
    for x in (2, 17, 32):
        rect(d, [x, 10, x + 2, 21], c(130, 90, 56))
    rr(d, [0, 2, 37, 13], c(120, 176, 60), 4)
    for x in range(4, 34, 5):
        d.rectangle([x, 4, x + 2, 6], fill=c(168, 214, 96))
    for x in range(3, 36, 4):
        ell(d, [x, 12, x + 3, 16], c(120, 60, 140))
    return img


def olive():
    img, d = canvas(28, 30)
    trunk = c(134, 100, 70)
    poly(d, [(11, 29), (13, 17), (9, 12), (12, 12), (15, 17), (18, 29)], trunk)
    d.line([(10, 12), (7, 8)], fill=K)
    leaf = c(132, 160, 108)
    for box in ([1, 4, 14, 16], [10, 1, 26, 14], [8, 9, 24, 20], [3, 10, 12, 19]):
        ell(d, box, leaf)
    for x, y in ((6, 8), (15, 6), (19, 13), (10, 14)):
        d.rectangle([x, y, x + 2, y + 1], fill=light(leaf))
    d.point([(8, 11), (17, 10), (21, 9)], fill=c(70, 60, 50))
    return img


def cherry(variant):
    img, d = canvas(34, 36)
    rect(d, [14, 22, 19, 35], c(112, 76, 56))
    poly(d, [(16, 24), (7, 16), (9, 14), (17, 21)], c(112, 76, 56))
    poly(d, [(18, 24), (27, 15), (25, 13), (17, 21)], c(112, 76, 56))
    blossom = c(255, 176, 204) if variant == 0 else c(250, 238, 244)
    for box in ([1, 8, 16, 24], [17, 7, 33, 23], [8, 1, 26, 17]):
        ell(d, box, blossom)
    hi = c(255, 214, 230)
    for x, y in ((6, 12), (22, 10), (14, 5), (26, 16), (10, 18)):
        d.rectangle([x, y, x + 2, y + 1], fill=hi)
    return img


def dune(variant):
    img, d = canvas(50, 18)
    sand = c(238, 206, 130)
    if variant == 0:
        d.chord([0, 2, 49, 36], 180, 360, fill=sand, outline=K)
        d.polygon([(25, 3), (30, 8), (36, 16), (25, 16)], fill=shade(sand, 0.88))
    else:
        d.chord([0, 6, 30, 36], 180, 360, fill=sand, outline=K)
        d.chord([20, 1, 49, 36], 180, 360, fill=sand, outline=K)
        d.line([(34, 4), (44, 16)], fill=shade(sand, 0.85))
    d.line([(0, 17), (49, 17)], fill=K)
    return img


def ice(variant):
    img, d = canvas(30, 28)
    ib, il, idk = c(170, 222, 246), c(235, 249, 255), c(110, 170, 214)
    if variant == 0:
        poly(d, [(2, 27), (4, 12), (10, 6), (16, 12), (18, 27)], ib)
        poly(d, [(12, 27), (14, 8), (19, 1), (26, 9), (28, 27)], ib)
        d.line([(15, 8), (17, 3)], fill=il)
        d.line([(15, 9), (15, 25)], fill=idk)
        d.line([(6, 12), (6, 24)], fill=il)
    else:
        poly(d, [(1, 27), (3, 14), (12, 10), (22, 14), (28, 27)], ib)
        poly(d, [(8, 12), (14, 2), (20, 12)], il)
        d.line([(10, 17), (9, 25)], fill=il)
        d.line([(20, 16), (22, 26)], fill=idk)
    return img


def phone_box():
    img, d = canvas(16, 30)
    red = c(220, 40, 44)
    rr(d, [1, 3, 14, 29], red, 1)
    d.pieslice([1, 0, 14, 8], 180, 360, fill=red, outline=K)
    for y in (6, 13, 20):
        for x in (3, 8):
            d.rectangle([x, y, x + 3, y + 5], fill=c(190, 232, 250), outline=K)
    d.rectangle([2, 26, 13, 28], fill=shade(red))
    return img


def neon(variant):
    img, d = canvas(26, 38)
    glow = (c(255, 70, 190), c(60, 230, 255))[variant]
    alt = (c(60, 230, 255), c(255, 220, 60))[variant]
    rect(d, [12, 20, 14, 37], c(70, 74, 86))
    rr(d, [1, 2, 24, 22], c(36, 30, 56), 2)
    d.rectangle([4, 5, 21, 7], fill=glow)
    d.rectangle([4, 10, 12, 12], fill=alt)
    d.rectangle([15, 10, 21, 12], fill=glow)
    d.rectangle([4, 15, 21, 17], fill=alt)
    return img


def roo_sign():
    img, d = canvas(24, 32)
    rect(d, [11, 18, 13, 31], c(110, 114, 124))
    poly(d, [(12, 0), (23, 11), (12, 22), (1, 11)], c(255, 206, 40))
    roo = [
        "..........",
        "......##..",
        ".....###..",
        "......##..",
        ".....###..",
        "....####.#",
        "...##.####",
        "..###.#...",
        ".####.##..",
    ]
    for y, row in enumerate(roo):
        for x, ch in enumerate(row):
            if ch == "#":
                d.point([(7 + x - 3, 4 + y)], fill=K)
    return img


def totem():
    img, d = canvas(16, 42)
    blocks = ((1, c(214, 70, 52)), (11, c(60, 150, 190)), (21, c(250, 200, 60)), (31, c(60, 160, 90)))
    for y, col in blocks:
        rr(d, [2, y, 13, y + 10], col, 2)
        d.rectangle([4, y + 3, 5, y + 4], fill=K)
        d.rectangle([10, y + 3, 11, y + 4], fill=K)
        d.rectangle([5, y + 7, 10, y + 8], fill=K)
    poly(d, [(0, 9), (2, 5), (2, 12)], c(250, 250, 250))
    poly(d, [(15, 9), (13, 5), (13, 12)], c(250, 250, 250))
    poly(d, [(7, 0), (10, 4), (4, 4)], c(250, 200, 60))
    return img


def adobe(variant):
    img, d = canvas(42, 32)
    body = (c(244, 122, 160), c(70, 190, 190))[variant]
    trim = (c(255, 210, 70), c(250, 120, 60))[variant]
    rect(d, [2, 8, 39, 31], body)
    rect(d, [0, 4, 41, 9], shade(body, 0.85))
    for x in range(2, 40, 6):
        d.rectangle([x, 5, x + 2, 8], fill=trim)
    rr(d, [16, 17, 26, 31], c(120, 76, 50), 3)
    rect(d, [5, 14, 12, 21], c(190, 232, 250))
    rect(d, [30, 14, 37, 21], c(190, 232, 250))
    d.line([(8, 14), (8, 21)], fill=K)
    d.line([(33, 14), (33, 21)], fill=K)
    return img


def torii():
    img, d = canvas(38, 32)
    red = c(222, 52, 44)
    rect(d, [5, 8, 9, 31], red)
    rect(d, [28, 8, 32, 31], red)
    rect(d, [9, 14, 28, 17], red)
    poly(d, [(0, 4), (3, 8), (34, 8), (37, 4), (30, 6), (7, 6)], K)
    poly(d, [(1, 3), (4, 6), (33, 6), (36, 3), (30, 5), (7, 5)], c(60, 50, 54))
    d.line([(4, 5), (33, 5)], fill=red)
    return img


def obelisk():
    img, d = canvas(12, 42)
    sand = c(226, 190, 120)
    poly(d, [(3, 41), (4, 8), (8, 8), (9, 41)], sand)
    poly(d, [(4, 8), (6, 0), (8, 8)], c(255, 214, 90))
    d.line([(5, 12), (5, 38)], fill=light(sand))
    d.line([(7, 12), (7, 38)], fill=shade(sand))
    return img


def rock(variant):
    img, d = canvas(32, 22)
    col = c(196, 108, 72)
    if variant == 0:
        poly(d, [(1, 21), (3, 11), (10, 4), (20, 3), (28, 10), (31, 21)], col)
        d.line([(14, 6), (12, 20)], fill=shade(col))
        d.line([(5, 12), (9, 8)], fill=light(col))
    else:
        poly(d, [(1, 21), (2, 14), (8, 9), (13, 14), (17, 5), (25, 8), (30, 21)], col)
        d.polygon([(17, 8), (24, 10), (28, 20), (20, 20)], fill=shade(col))
    return img


def hedge():
    img, d = canvas(40, 18)
    g = c(58, 140, 62)
    rr(d, [0, 3, 39, 17], g, 4)
    for x in range(3, 38, 6):
        ell(d, [x, 0, x + 6, 7], g)
    for x, y in ((6, 9), (15, 6), (24, 10), (33, 7), (29, 13)):
        d.rectangle([x, y, x + 1, y + 1], fill=c(250, 240, 120))
    d.line([(2, 14), (37, 14)], fill=shade(g, 0.8))
    return img


def water_tower():
    img, d = canvas(26, 46)
    for x0, x1 in ((4, 8), (17, 21)):
        poly(d, [(x0, 45), (x0 + 2, 26), (x1 - 2, 26), (x1, 45)], c(120, 90, 64))
    d.line([(6, 40), (19, 28)], fill=K)
    d.line([(19, 40), (6, 28)], fill=K)
    rr(d, [2, 10, 23, 27], c(190, 130, 84), 3)
    poly(d, [(1, 11), (12, 1), (24, 11)], c(120, 90, 64))
    for y in (15, 21):
        d.line([(3, y), (22, y)], fill=shade(c(190, 130, 84)))
    return img


def cypress():
    img, d = canvas(16, 44)
    rect(d, [7, 38, 9, 43], c(120, 78, 44))
    ell(d, [2, 1, 14, 40], c(40, 100, 60))
    d.line([(8, 6), (8, 36)], fill=shade(c(40, 100, 60), 0.8))
    d.line([(5, 12), (5, 32)], fill=light(c(40, 100, 60), 0.2))
    return img


def mudhouse():
    img, d = canvas(38, 28)
    wall = c(222, 186, 124)
    rect(d, [1, 6, 36, 27], wall)
    rect(d, [0, 3, 37, 7], shade(wall, 0.85))
    rr(d, [14, 13, 23, 27], c(90, 60, 44), 4)
    rect(d, [4, 11, 9, 16], c(60, 56, 70))
    rect(d, [28, 11, 33, 16], c(60, 56, 70))
    d.rectangle([2, 0, 6, 3], fill=wall, outline=K)
    return img


# ------------------------------------------------------------------ landmarks
def window_rows(d, x0, y0, x1, y1, step_x=5, step_y=6, on=(255, 236, 140, 255), off=(70, 90, 120, 255), seed=0):
    for yi, y in enumerate(range(y0, y1, step_y)):
        for xi, x in enumerate(range(x0, x1, step_x)):
            d.rectangle([x, y, x + 1, y + 2], fill=on if (xi * 7 + yi * 3 + seed) % 4 else off)


def ny_skyline():
    img, d = canvas(124, 78)
    water = c(70, 130, 200)
    blocks = [(0, 20, 22, (122, 140, 168)), (20, 6, 20, (150, 112, 100)), (38, 24, 18, (96, 112, 140)),
              (96, 14, 16, (140, 120, 112)), (110, 30, 14, (112, 128, 156))]
    for x, top, w, col in blocks:
        rect(d, [x, top + 26, x + w, 76], c(*col))
        window_rows(d, x + 3, top + 30, x + w - 3, 74, seed=x)
    # the stepped tower with an antenna (original art deco style)
    base = c(176, 184, 198)
    rect(d, [56, 34, 94, 76], base)
    rect(d, [62, 20, 88, 36], base)
    rect(d, [67, 10, 83, 22], base)
    rect(d, [71, 4, 79, 12], light(base))
    d.line([(75, 0), (75, 4)], fill=K)
    window_rows(d, 59, 38, 92, 74, seed=3)
    window_rows(d, 65, 24, 86, 34, step_y=5, seed=1)
    d.line([(75, 12), (75, 20)], fill=shade(base))
    rect(d, [0, 70, 123, 77], water)
    d.line([(6, 74), (30, 74)], fill=light(water))
    d.line([(70, 76), (100, 76)], fill=light(water))
    return img


def golden_gate():
    img, d = canvas(132, 76)
    red = c(214, 70, 44)
    sea = c(64, 140, 210)
    poly(d, [(0, 76), (0, 44), (14, 36), (30, 50), (30, 76)], c(96, 150, 84))
    poly(d, [(100, 76), (110, 40), (124, 32), (131, 38), (131, 76)], c(96, 150, 84))
    rect(d, [0, 66, 131, 75], sea)
    for x in (34, 94):
        rect(d, [x, 8, x + 5, 66], red)
        rect(d, [x - 1, 22, x + 6, 25], red)
        rect(d, [x - 1, 42, x + 6, 45], red)
    d.line([(0, 58), (131, 58)], fill=K, width=3)
    d.line([(0, 57), (131, 57)], fill=c(230, 230, 236))
    d.line([(2, 40), (36, 10)], fill=red, width=2)
    d.line([(96, 10), (130, 40)], fill=red, width=2)
    d.line([(36 + (96 - 36) * t / 20, 10 + 44 * math.sin(t / 20 * math.pi)) for t in range(21)], fill=red, width=2)
    for x in range(40, 92, 6):
        t = (x - 36) / 60
        y = 10 + 44 * math.sin(t * math.pi)
        d.line([(x, y), (x, 57)], fill=shade(red))
    return img


def pyramid_maya():
    img, d = canvas(104, 68)
    stone, edge = c(206, 190, 150), c(160, 144, 110)
    tiers = [(0, 56, 103), (8, 44, 95), (16, 32, 87), (24, 22, 79), (32, 12, 71)]
    for x0, y0, x1 in tiers:
        rect(d, [x0, y0, x1, 67 if y0 == 56 else y0 + 12], stone)
        d.rectangle([x1 - 8, y0 + 1, x1 - 1, y0 + 11 if y0 != 56 else 66], fill=edge)
    rect(d, [38, 2, 65, 13], stone)
    rect(d, [44, 5, 59, 13], c(40, 36, 44))
    rect(d, [36, 0, 67, 3], edge)
    rect(d, [46, 14, 57, 67], c(224, 208, 170))
    for y in range(15, 67, 3):
        d.line([(46, y), (57, y)], fill=edge)
    return img


def cn_tower():
    img, d = canvas(38, 118)
    con = c(206, 210, 218)
    poly(d, [(15, 117), (17, 42), (21, 42), (23, 117)], con)
    poly(d, [(18, 40), (19, 4), (20, 4), (21, 40)], con)
    d.line([(19, 0), (19, 8)], fill=K)
    rr(d, [10, 38, 28, 46], c(236, 238, 244), 3)
    d.rectangle([12, 41, 26, 42], fill=c(70, 90, 130))
    rr(d, [14, 56, 24, 60], c(236, 238, 244), 1)
    poly(d, [(8, 117), (14, 100), (24, 100), (30, 117)], shade(con))
    d.line([(19, 48), (19, 100)], fill=shade(con))
    return img


def lake_peaks():
    img, d = canvas(132, 64)
    rock, snow = c(104, 122, 156), c(246, 250, 255)
    poly(d, [(0, 40), (22, 6), (40, 26), (58, 2), (84, 34), (104, 12), (131, 40)], rock)
    poly(d, [(22, 6), (30, 17), (24, 15), (20, 19), (14, 16)], snow)
    poly(d, [(58, 2), (68, 16), (60, 13), (56, 19), (48, 14)], snow)
    poly(d, [(104, 12), (112, 24), (106, 21), (102, 25), (96, 21)], snow)
    d.polygon([(58, 2), (84, 34), (66, 34)], fill=shade(rock, 0.86))
    rect(d, [0, 40, 131, 63], c(70, 150, 190))
    d.line([(10, 48), (40, 48)], fill=c(190, 228, 244))
    d.line([(70, 56), (110, 56)], fill=c(190, 228, 244))
    for x, h in ((4, 14), (14, 18), (112, 16), (122, 12)):
        poly(d, [(x + 5, 40 - h), (x + 10, 41), (x, 41)], c(34, 112, 70))
    return img


def big_ben():
    img, d = canvas(78, 104)
    stone = c(222, 194, 128)
    rect(d, [38, 28, 62, 103], stone)
    rect(d, [36, 24, 64, 30], shade(stone))
    poly(d, [(40, 24), (50, 2), (60, 24)], c(86, 108, 118))
    d.line([(50, 0), (50, 3)], fill=K)
    ell(d, [41, 33, 59, 51], c(252, 252, 246))
    d.line([(50, 42), (50, 36)], fill=K)
    d.line([(50, 42), (55, 44)], fill=K)
    for y in (58, 74, 88):
        for x in (41, 53):
            d.rectangle([x, y, x + 5, y + 8], fill=shade(stone, 0.6), outline=K)
    rect(d, [0, 70, 38, 103], c(206, 178, 116))
    for x in range(3, 36, 7):
        d.rectangle([x, 78, x + 3, 98], fill=shade(stone, 0.55))
    poly(d, [(0, 70), (10, 62), (28, 62), (38, 70)], c(86, 108, 118))
    return img


def eiffel():
    img, d = canvas(84, 124)
    iron, deep = c(138, 108, 84), c(96, 74, 58)
    poly(d, [(41, 0), (44, 0), (50, 40), (60, 76), (74, 123), (62, 123), (56, 100), (28, 100), (22, 123), (10, 123), (24, 76), (34, 40)], iron)
    poly(d, [(33, 100), (51, 100), (46, 88), (38, 88)], CLEAR)  # arch cut
    d.pieslice([30, 90, 54, 124], 180, 360, fill=CLEAR)
    d.line([(33, 100), (51, 100)], fill=K)
    rect(d, [24, 72, 60, 78], deep)
    rect(d, [33, 38, 51, 42], deep)
    for y0, y1, x0, x1 in ((46, 70, 34, 50), (80, 98, 18, 66)):
        for i in range(0, 8):
            xa = x0 + (x1 - x0) * i / 8
            xb = x0 + (x1 - x0) * (i + 1) / 8
            d.line([(xa, y0), (xb, y1)], fill=deep)
            d.line([(xb, y0), (xa, y1)], fill=deep)
    d.line([(42, 0), (42, 10)], fill=K)
    return img


def arc():
    img, d = canvas(76, 62)
    st = c(222, 206, 170)
    rect(d, [2, 6, 73, 61], st)
    rect(d, [0, 2, 75, 8], shade(st, 0.9))
    d.rectangle([2, 12, 73, 16], fill=shade(st, 0.8))
    for x in range(5, 72, 5):
        d.rectangle([x, 12, x + 2, 15], fill=light(st))
    d.rectangle([26, 26, 49, 61], fill=c(120, 150, 190), outline=K)
    d.pieslice([26, 18, 49, 40], 180, 360, fill=c(120, 150, 190), outline=K)
    d.rectangle([27, 29, 48, 60], fill=c(120, 150, 190))
    rect(d, [28, 56, 47, 61], shade(st))
    return img


def sagrada():
    img, d = canvas(112, 114)
    st = c(214, 182, 128)
    rect(d, [4, 70, 107, 113], st)
    for x in range(10, 104, 12):
        d.rectangle([x, 80, x + 5, 108], fill=c(90, 70, 70), outline=K)
    d.line([(4, 76), (107, 76)], fill=shade(st))

    def spire(cx, top, half, base):
        poly(d, [(cx - half, base), (cx - half + 1, top + 14), (cx, top), (cx + half - 1, top + 14), (cx + half, base)], st)
        for y in range(top + 18, base - 4, 7):
            d.rectangle([cx - 2, y, cx + 2, y + 2], fill=c(90, 70, 70))
        ell(d, [cx - 3, top - 4, cx + 3, top + 2], c(250, 190, 70))
    for cx, top in ((16, 22), (36, 8), (56, 0), (76, 8), (96, 22)):
        spire(cx, top, 8 if cx == 56 else 7, 72)
    return img


def colosseum():
    img, d = canvas(124, 60)
    st = c(222, 188, 130)
    poly(d, [(0, 59), (0, 20), (12, 10), (110, 10), (123, 24), (123, 59)], st)
    poly(d, [(70, 10), (110, 10), (123, 24), (123, 28), (96, 14), (70, 14)], c(150, 120, 90))  # broken rim
    for row, y in enumerate((14, 28, 42)):
        for x in range(6, 118, 9):
            if row == 0 and x > 70:
                continue
            d.rectangle([x, y, x + 5, y + 10], fill=c(104, 78, 70), outline=K)
            d.pieslice([x, y - 3, x + 5, y + 3], 180, 360, fill=c(104, 78, 70))
        d.line([(0, y + 12), (123, y + 12)], fill=shade(st))
    return img


def pisa():
    img, d = canvas(48, 92)
    st = c(240, 232, 214)
    for tier in range(7):
        y = 84 - tier * 11
        sx = tier * 1.7
        poly(d, [(14 + sx, y), (32 + sx, y), (32 + sx, y - 10), (14 + sx, y - 10)], st)
        for k in range(4):
            xx = 17 + sx + k * 4
            d.rectangle([xx, y - 8, xx + 1, y - 2], fill=c(110, 100, 94))
    sx = 7 * 1.7
    poly(d, [(18 + sx, 7 + 0), (28 + sx, 7), (28 + sx, 0), (18 + sx, 0)], c(214, 120, 90))
    rect(d, [8, 85, 40, 91], c(110, 160, 90))
    return img


def giza():
    img, d = canvas(132, 64)
    sand, side = c(236, 198, 110), c(206, 160, 84)
    for apex, base, lx, rx in (((96, 14), 63, 62, 131), ((42, 4), 63, 4, 80), ((16, 36), 63, 0, 36)):
        poly(d, [(lx, base), apex, (rx, base)], sand)
        poly(d, [apex, (rx, base), ((apex[0] + 2), base)], side)
    rect(d, [0, 60, 131, 63], c(226, 186, 100))
    return img


def sphinx():
    img, d = canvas(92, 46)
    sand, side = c(232, 196, 120), c(200, 160, 90)
    poly(d, [(2, 45), (4, 28), (24, 22), (60, 22), (80, 34), (90, 45)], sand)
    poly(d, [(60, 22), (80, 34), (90, 45), (60, 45)], side)
    rect(d, [4, 38, 40, 45], side)
    poly(d, [(4, 24), (8, 6), (22, 2), (30, 16), (28, 30), (8, 32)], sand)
    poly(d, [(2, 10), (8, 4), (12, 28), (6, 30)], c(70, 110, 170))
    poly(d, [(24, 10), (30, 16), (30, 28), (26, 30)], c(70, 110, 170))
    d.rectangle([12, 14, 13, 15], fill=K)
    d.rectangle([18, 14, 19, 15], fill=K)
    d.line([(13, 22), (19, 22)], fill=K)
    return img


def fuji():
    img, d = canvas(132, 76)
    body = c(110, 130, 190)
    poly(d, [(0, 75), (46, 18), (58, 6), (74, 6), (86, 18), (131, 75)], body)
    poly(d, [(58, 6), (74, 6), (86, 18), (78, 16), (74, 24), (68, 16), (62, 24), (58, 16), (50, 20), (46, 18)], c(250, 252, 255))
    d.polygon([(74, 6), (86, 18), (131, 75), (90, 75)], fill=shade(body, 0.86))
    for x in (30, 40, 98, 108):
        d.line([(x, 60), (x + 6, 75)], fill=shade(body, 0.8))
    rect(d, [0, 70, 131, 75], c(70, 150, 90))
    return img


def pagoda():
    img, d = canvas(60, 96)
    red, roof = c(206, 60, 52), c(70, 78, 98)
    for tier in range(5):
        y = 88 - tier * 17
        w = 24 - tier * 3
        rect(d, [30 - w // 2, y - 10, 30 + w // 2, y], c(240, 224, 190))
        d.rectangle([30 - 2, y - 8, 30 + 2, y - 1], fill=red)
        poly(d, [(30 - w // 2 - 8, y - 9), (30 - w // 2 + 1, y - 15), (30 + w // 2 - 1, y - 15), (30 + w // 2 + 8, y - 9)], roof)
    d.line([(30, 0), (30, 10)], fill=K)
    ell(d, [28, 4, 32, 8], c(250, 200, 60))
    rect(d, [10, 89, 50, 95], c(130, 130, 140))
    return img


def opera():
    img, d = canvas(132, 64)
    wh, sd = c(248, 248, 252), c(200, 210, 226)
    rect(d, [0, 48, 131, 63], c(70, 140, 210))
    rect(d, [4, 46, 127, 56], c(214, 196, 168))
    shells = [(8, 46, 40, 20, 1), (40, 46, 62, 4, 1), (62, 46, 96, 14, 1), (96, 46, 126, 26, 1), (20, 46, 52, 30, -1), (52, 46, 80, 18, -1), (80, 46, 108, 32, -1)]
    for x0, y0, x1, ty, _ in shells[:4]:
        poly(d, [(x0, y0), (x0 + (x1 - x0) * 0.2, ty + 10), ((x0 + x1) / 2, ty), (x1, ty + 12), (x1 - 2, y0)], wh)
        d.line([(x0 + 4, y0), ((x0 + x1) / 2, ty + 2)], fill=sd)
    for x0, y0, x1, ty, _ in shells[4:]:
        poly(d, [(x0, y0), ((x0 + x1) / 2, ty + 4), (x1, y0)], sd)
    d.line([(8, 52), (122, 52)], fill=K)
    return img


def uluru():
    img, d = canvas(132, 50)
    red = c(196, 90, 52)
    poly(d, [(0, 49), (4, 30), (22, 14), (60, 8), (100, 12), (124, 26), (131, 49)], red)
    poly(d, [(60, 8), (100, 12), (124, 26), (131, 49), (92, 49)], shade(red, 0.82))
    for x in (20, 36, 70, 84, 108):
        d.line([(x, 16 + abs(x - 64) // 6), (x - 4, 48)], fill=shade(red, 0.7))
    d.line([(10, 35), (28, 24)], fill=light(red, 0.2))
    return img


def fjord():
    img, d = canvas(132, 84)
    cliff, snow = c(104, 112, 130), c(246, 250, 255)
    poly(d, [(0, 83), (0, 4), (22, 0), (46, 14), (54, 83)], cliff)
    poly(d, [(131, 83), (131, 8), (112, 2), (88, 18), (80, 83)], cliff)
    poly(d, [(0, 4), (22, 0), (36, 8), (24, 12), (14, 9), (0, 14)], snow)
    poly(d, [(131, 8), (112, 2), (100, 9), (112, 13), (131, 14)], snow)
    for x in (10, 30, 120, 100):
        d.line([(x, 20), (x + (4 if x < 60 else -4), 70)], fill=shade(cliff, 0.8))
    rect(d, [52, 60, 82, 83], c(110, 190, 228))
    d.line([(58, 70), (74, 70)], fill=c(220, 244, 255))
    d.line([(60, 78), (78, 78)], fill=c(220, 244, 255))
    rect(d, [60, 54, 68, 61], c(206, 56, 48))
    poly(d, [(59, 54), (64, 49), (69, 54)], c(60, 50, 54))
    return img


def pole():
    img, d = canvas(44, 88)
    ell(d, [0, 74, 43, 87], c(238, 246, 252))
    for i in range(0, 60, 8):
        rect(d, [18, 14 + i, 25, 21 + i], c(222, 52, 44) if (i // 8) % 2 == 0 else c(250, 250, 250))
    ell(d, [14, 0, 29, 15], c(100, 190, 240))
    d.arc([14, 0, 29, 15], 200, 340, fill=light(c(100, 190, 240)))
    d.line([(14, 8), (29, 8)], fill=c(60, 140, 90))
    return img


# ------------------------------------------------------------------ registry
def build(sprite, pal):
    out = {}
    for v in (0, 1):
        out[f"prop_cactus_{v}"] = cactus(v)
        out[f"prop_cherry_{v}"] = cherry(v)
        out[f"prop_dune_{v}"] = dune(v)
        out[f"prop_ice_{v}"] = ice(v)
        out[f"prop_neon_{v}"] = neon(v)
        out[f"prop_adobe_{v}"] = adobe(v)
        out[f"prop_rock_{v}"] = rock(v)
    out["prop_pine"] = pine(False)
    out["prop_snow_pine"] = pine(True)
    out["prop_vineyard"] = vineyard()
    out["prop_olive"] = olive()
    out["prop_phone_box"] = phone_box()
    out["prop_roo_sign"] = roo_sign()
    out["prop_totem"] = totem()
    out["prop_torii"] = torii()
    out["prop_obelisk"] = obelisk()
    out["prop_hedge"] = hedge()
    out["prop_water_tower"] = water_tower()
    out["prop_cypress"] = cypress()
    out["prop_mudhouse"] = mudhouse()
    out["landmark_ny_skyline"] = ny_skyline()
    out["landmark_golden_gate"] = golden_gate()
    out["landmark_maya_pyramid"] = pyramid_maya()
    out["landmark_cn_tower"] = cn_tower()
    out["landmark_lake_peaks"] = lake_peaks()
    out["landmark_big_ben"] = big_ben()
    out["landmark_eiffel"] = eiffel()
    out["landmark_arc"] = arc()
    out["landmark_sagrada"] = sagrada()
    out["landmark_colosseum"] = colosseum()
    out["landmark_pisa"] = pisa()
    out["landmark_giza"] = giza()
    out["landmark_sphinx"] = sphinx()
    out["landmark_fuji"] = fuji()
    out["landmark_pagoda"] = pagoda()
    out["landmark_opera"] = opera()
    out["landmark_uluru"] = uluru()
    out["landmark_fjord"] = fjord()
    out["landmark_pole"] = pole()
    return out


if __name__ == "__main__":
    root = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
    sprites = build(None, None)
    os.makedirs(os.path.join(root, "dist", "preview"), exist_ok=True)
    props = [v for k, v in sprites.items() if k.startswith("prop_")]
    marks = [v for k, v in sprites.items() if k.startswith("landmark_")]
    sheet = Image.new("RGBA", (1000, 600), (120, 190, 235, 255))
    x = y = 4
    for img in props:
        sheet.alpha_composite(img, (x, y))
        x += img.width + 6
    x, y = 4, 60
    row_h = 0
    for img in marks:
        if x + img.width > 990:
            x, y, row_h = 4, y + row_h + 6, 0
        sheet.alpha_composite(img, (x, y))
        x += img.width + 6
        row_h = max(row_h, img.height)
    sheet.resize((sheet.width * 2, sheet.height * 2), Image.NEAREST).save(os.path.join(root, "dist", "preview", "countries.png"))
    print(len(sprites), "sprites")
