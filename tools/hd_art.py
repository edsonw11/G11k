"""Hand tuned "32 BITS" art: SNES style versions of the most visible sprites (copied from G12k: the pickup, coin, star).

build_hd_sprites() returns {name: PIL image}, each exactly 2x the size of the
gen_assets sprite with the same name, alpha only 0 or 255.

Look (clean 16 bit cartoon): thick 2 px dark brown outlines tinted by the
material next to them, bright base colours with ONE soft shade and a small
highlight per material, round faces with dot eyes (white glint), a small
smile, rosy cheeks, hair as big soft shapes with one sheen streak.

Two techniques:
  * stylize(): pixel art sprites (here the coin and the star).
    The source map is scaled with Scale2x (rounded corners, 2 px outlines),
    then every colour region gets its shade, highlight and face details.
  * Canvas: the pickup is redrawn from their polygons at 4x supersampling and
    averaged down, so curves are smooth (colours blend, alpha stays 0/255).
"""
import os
import sys
from collections import Counter, deque

from PIL import Image, ImageChops, ImageDraw

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import gen_assets  # noqa: E402
from hd_upscale import _scale2x  # noqa: E402

K = (43, 29, 26)
CLEAR = (0, 0, 0, 0)
EYE = (38, 24, 36)
MOUTH = (150, 52, 62)
BLUSH = (240, 112, 122)
WHITE = (255, 255, 255)


# ------------------------------------------------------------------ colour helpers
def mix(a, b, t):
    return tuple(round(a[i] + (b[i] - a[i]) * t) for i in range(3))


def shade_of(c, warm=False):
    """One soft shade: darker, nudged to a cool purple (skin: warm red)."""
    if warm:
        return (round(c[0] * 0.90), round(c[1] * 0.74), round(c[2] * 0.72))
    return (round(c[0] * 0.76), round(c[1] * 0.78), round(min(255, c[2] * 0.90 + 8)))


def light_of(c):
    return mix(c, (255, 250, 226), 0.42)


def deep_of(c):
    return (round(c[0] * 0.38 + 14), round(c[1] * 0.36 + 8), round(c[2] * 0.42 + 14))


# ------------------------------------------------------------------ pixel art stylizer
def _components(cells, w, h, conn8):
    """cells: set of (x, y). Returns a list of sets (connected components)."""
    steps = [(1, 0), (-1, 0), (0, 1), (0, -1)]
    if conn8:
        steps += [(1, 1), (1, -1), (-1, 1), (-1, -1)]
    seen, comps = set(), []
    for c in cells:
        if c in seen:
            continue
        comp, dq = {c}, deque([c])
        seen.add(c)
        while dq:
            x, y = dq.popleft()
            for dx, dy in steps:
                n = (x + dx, y + dy)
                if n in cells and n not in seen:
                    seen.add(n)
                    comp.add(n)
                    dq.append(n)
        comps.append(comp)
    return comps


def stylize(src, skin=(), hair=(), cheeks=True, sheen=True, eyes=True):
    """Return the 2x SNES style version of a pixel art sprite."""
    src = src.convert("RGBA")
    w, h = src.size
    W, H = w * 2, h * 2
    px = [p if p[3] > 0 else CLEAR for p in src.getdata()]
    big = _scale2x(px, w, h)
    skin, hair = set(skin), set(hair)

    def idx(x, y):
        return y * W + x

    def inside(x, y):
        return 0 <= x < W and 0 <= y < H

    def col(x, y):
        return big[idx(x, y)] if inside(x, y) else CLEAR

    kind = [0] * (W * H)  # 0 clear, 1 outline, 2 fill
    for i, p in enumerate(big):
        if p[3] == 0:
            kind[i] = 0
        elif p[:3] == K:
            kind[i] = 1
        else:
            kind[i] = 2

    # --- facial features: small isolated dark blobs (eyes, mouth)
    outline_cells = {(i % W, i // W) for i, k in enumerate(kind) if k == 1}
    features = []
    for comp in _components(outline_cells, W, H, False):
        xs = [c[0] for c in comp]
        ys = [c[1] for c in comp]
        if len(comp) > 12 or max(xs) - min(xs) > 3 or max(ys) - min(ys) > 3:
            continue
        ring = {(x + dx, y + dy) for x, y in comp for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))} - comp
        if all(inside(*c) and kind[idx(*c)] == 2 for c in ring):
            features.append(comp)
    lipcol = {}
    lips = {gen_assets.LIPS_W, gen_assets.LIPS_M}
    lip_cells = {(i % W, i // W) for i, p in enumerate(big) if p[3] and p[:3] in lips}
    for comp in _components(lip_cells, W, H, False):
        features.append(comp)
        lipcol[id(comp)] = mix(next(big[idx(*c)] for c in comp)[:3], MOUTH, 0.5)
    work = list(big)
    feature_cells = set()
    for comp in features:
        around = Counter()
        for x, y in comp:
            for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                if inside(x + dx, y + dy) and kind[idx(x + dx, y + dy)] == 2 and (x + dx, y + dy) not in comp:
                    around[big[idx(x + dx, y + dy)]] += 1
        if not around:
            continue
        fill = around.most_common(1)[0][0]
        for x, y in comp:
            work[idx(x, y)] = fill
            kind[idx(x, y)] = 2
            feature_cells.add((x, y))

    # --- colour regions (4 connected, same colour)
    label = [-1] * (W * H)
    regions = []
    for y in range(H):
        for x in range(W):
            i = idx(x, y)
            if kind[i] != 2 or label[i] >= 0:
                continue
            rid = len(regions)
            cells, dq = [], deque([(x, y)])
            label[i] = rid
            while dq:
                cx, cy = dq.popleft()
                cells.append((cx, cy))
                for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                    nx, ny = cx + dx, cy + dy
                    if inside(nx, ny):
                        j = idx(nx, ny)
                        if kind[j] == 2 and label[j] < 0 and work[j] == work[i]:
                            label[j] = rid
                            dq.append((nx, ny))
            regions.append(cells)

    def run(x, y, dx, dy, cap=12):
        n, rid = 0, label[idx(x, y)]
        while n < cap:
            nx, ny = x + dx * (n + 1), y + dy * (n + 1)
            if not inside(nx, ny) or label[idx(nx, ny)] != rid:
                break
            n += 1
        return n + 1  # distance (in pixels) to the first pixel of another region

    out = [None] * (W * H)
    spot = {}
    for rid, cells in enumerate(regions):
        base = work[idx(*cells[0])][:3]
        is_skin = base in skin
        is_hair = base in hair
        sh, li = shade_of(base, is_skin), light_of(base)
        for x, y in cells:
            du, dd = run(x, y, 0, -1), run(x, y, 0, 1)
            dl, dr = run(x, y, -1, 0), run(x, y, 1, 0)
            vert, horiz = du + dd - 1, dl + dr - 1
            tv = 1 if vert < 9 else 2
            th = 1 if horiz < 9 else 2
            shaded = (dd <= tv and vert >= 5) or (dr <= th and horiz >= 5)
            if is_skin and not shaded:
                for k in (1, 2):
                    if inside(x, y - k) and work[idx(x, y - k)][:3] in hair and kind[idx(x, y - k)] == 2:
                        shaded = True
            out[idx(x, y)] = sh if shaded else base
            spot[(x, y)] = (du, dl, shaded)
        # highlight: small spot near the top left, a sheen streak on hair
        if len(cells) >= 10 and not is_skin or len(cells) >= 40:
            cand = [c for c in cells if spot[c][0] >= 2 and spot[c][1] >= 2 and not spot[c][2]]
            if not cand:
                cand = [c for c in cells if not spot[c][2] and spot[c][0] >= 2]
            if cand:
                px0, py0 = min(cand, key=lambda c: c[0] * 1.0 + c[1] * 1.5)
                streak = [(px0, py0), (px0 + 1, py0)]
                if is_hair and sheen:
                    span = max(3, min(7, int((max(c[0] for c in cells) - min(c[0] for c in cells)) * 0.4)))
                    streak = [(px0 + i, py0) for i in range(span)] + [(px0 + i, py0 + 1) for i in range(1, span - 2)]
                lc = light_of(base) if sum(base) < 720 else (255, 255, 255)
                for sx, sy in streak:
                    if inside(sx, sy) and label[idx(sx, sy)] == rid and not spot[(sx, sy)][2]:
                        out[idx(sx, sy)] = lc

    # --- faces: dot eyes with a glint, small smile, rosy cheeks
    if eyes:
        for comp in features:
            xs = [c[0] for c in comp]
            ys = [c[1] for c in comp]
            x0, x1, y0, y1 = min(xs), max(xs), min(ys), max(ys)
            tall = (y1 - y0) >= (x1 - x0) and id(comp) not in lipcol
            if tall:
                keep = [c for c in comp if (y1 - y0 < 3 or c[1] < y1)]  # dot eye: drop the last row of tall ones
                for c in comp:
                    out[idx(*c)] = EYE if c in keep else out[idx(*c)]
                out[idx(x0, y0)] = WHITE
                if cheeks and base_is_skin(work, big, comp, skin, idx, inside):
                    for cy in (y1 + 1, y1 + 2):
                        for cx in (x0 - 3, x0 - 2, x0 - 1):
                            if inside(cx, cy) and kind[idx(cx, cy)] == 2 and work[idx(cx, cy)][:3] in skin \
                                    and (cx, cy) not in feature_cells:
                                out[idx(cx, cy)] = mix(work[idx(cx, cy)][:3], BLUSH, 0.62)
            else:
                mouth_color = lipcol.get(id(comp), MOUTH)
                # small smile: the corners go up, the middle sits low
                if x1 - x0 >= 2:
                    cells = [(x, y1) for x in range(x0 + 1, x1)] + [(x0, y0), (x1, y0)]
                else:
                    cells = [(x, y) for x, y in comp]
                for c in cells:
                    out[idx(*c)] = mouth_color
    else:
        for comp in features:
            for c in comp:
                out[idx(*c)] = EYE

    # --- outlines tinted by the material they touch
    for i, k in enumerate(kind):
        if k == 1:
            x, y = i % W, i // W
            neigh = []
            for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1), (1, 1), (-1, -1), (1, -1), (-1, 1)):
                if inside(x + dx, y + dy) and kind[idx(x + dx, y + dy)] == 2:
                    neigh.append(work[idx(x + dx, y + dy)][:3])
            if neigh:
                c = Counter(neigh).most_common(1)[0][0]
                out[i] = mix(K, deep_of(c), 0.45)
            else:
                out[i] = K
    # --- inner anti aliasing: a fill pixel boxed in by two outline pixels at a corner
    final = list(out)
    for y in range(H):
        for x in range(W):
            i = idx(x, y)
            if kind[i] != 2:
                continue
            for a, b in (((0, -1), (-1, 0)), ((0, -1), (1, 0)), ((0, 1), (-1, 0)), ((0, 1), (1, 0))):
                p1, p2 = (x + a[0], y + a[1]), (x + b[0], y + b[1])
                if inside(*p1) and inside(*p2) and kind[idx(*p1)] == 1 and kind[idx(*p2)] == 1 \
                        and (x, y) not in feature_cells:
                    final[i] = mix(out[i], out[idx(*p1)], 0.5)
                    break

    img = Image.new("RGBA", (W, H), CLEAR)
    img.putdata([(*final[i], 255) if kind[i] else CLEAR for i in range(W * H)])
    return img


def base_is_skin(work, big, comp, skin, idx, inside):
    c = next(iter(comp))
    return work[idx(*c)][:3] in skin


# ------------------------------------------------------------------ vehicles: supersampled drawing
SS = 4  # supersampling factor


def _rgba(c):
    return tuple(c) + (255,)


class Canvas:
    """Draws in final (2x) pixel units at SS times the resolution, then averages down."""

    def __init__(self, w, h):
        self.w, self.h = w, h
        self.im = Image.new("RGBA", (w * SS, h * SS), CLEAR)
        self.d = ImageDraw.Draw(self.im)

    def _pts(self, pts):
        return [(x * SS, y * SS) for x, y in pts]

    def poly(self, pts, fill, outline=None, width=2):
        self.d.polygon(self._pts(pts), fill=_rgba(fill))
        if outline:
            loop = self._pts(list(pts) + [pts[0], pts[1]])
            self.d.line(loop, fill=_rgba(outline), width=round(width * SS), joint="curve")

    def rect(self, x0, y0, x1, y1, fill, outline=None, width=2):
        self.poly([(x0, y0), (x1, y0), (x1, y1), (x0, y1)], fill, outline, width)

    def rrect(self, x0, y0, x1, y1, r, fill, outline=None, width=2):
        box = [x0 * SS, y0 * SS, x1 * SS, y1 * SS]
        if outline:
            o = width * SS / 2
            self.d.rounded_rectangle([box[0] - o, box[1] - o, box[2] + o, box[3] + o], radius=r * SS + o, fill=_rgba(outline))
            self.d.rounded_rectangle([box[0] + o, box[1] + o, box[2] - o, box[3] - o], radius=max(0, r * SS - o), fill=_rgba(fill))
        else:
            self.d.rounded_rectangle(box, radius=r * SS, fill=_rgba(fill))

    def ellipse(self, x0, y0, x1, y1, fill, outline=None, width=2):
        box = [x0 * SS, y0 * SS, x1 * SS, y1 * SS]
        if outline:
            o = width * SS / 2
            self.d.ellipse([box[0] - o, box[1] - o, box[2] + o, box[3] + o], fill=_rgba(outline))
            self.d.ellipse([box[0] + o, box[1] + o, box[2] - o, box[3] - o], fill=_rgba(fill))
        else:
            self.d.ellipse(box, fill=_rgba(fill))

    def circle(self, cx, cy, r, fill, outline=None, width=2):
        self.ellipse(cx - r, cy - r, cx + r, cy + r, fill, outline, width)

    def line(self, pts, fill, width=2):
        self.d.line(self._pts(pts), fill=_rgba(fill), width=round(width * SS), joint="curve")

    def clipped(self, mask_draw):
        """Return a layer; whatever is drawn on it only shows inside the shape mask_draw draws."""
        return _Layer(self, mask_draw)

    def finish(self):
        small = self.im.convert("RGBa").resize((self.w, self.h), Image.BOX).convert("RGBA")
        px = [(r, g, b, 255) if a >= 128 else CLEAR for r, g, b, a in small.getdata()]
        small.putdata(px)
        return small


class _Layer(Canvas):
    def __init__(self, parent, mask_draw):
        self.parent = parent
        self.w, self.h = parent.w, parent.h
        self.im = Image.new("RGBA", parent.im.size, CLEAR)
        self.d = ImageDraw.Draw(self.im)
        mask = Image.new("L", parent.im.size, 0)
        mask_draw(ImageDraw.Draw(mask), SS)
        self.mask = mask

    def __enter__(self):
        return self

    def __exit__(self, *exc):
        alpha = ImageChops.multiply(self.im.getchannel("A"), self.mask)
        self.im.putalpha(alpha)
        self.parent.im.alpha_composite(self.im)


def clip_poly(pts):
    return lambda d, s: d.polygon([(x * s, y * s) for x, y in pts], fill=255)


def clip_ellipse(x0, y0, x1, y1):
    return lambda d, s: d.ellipse([x0 * s, y0 * s, x1 * s, y1 * s], fill=255)


def clip_rect(x0, y0, x1, y1):
    return clip_poly([(x0, y0), (x1, y0), (x1, y1), (x0, y1)])


GLASS_BASE, GLASS_GLINT = (52, 70, 100), (132, 168, 214)
TIRE, TIRE_LIGHT = (38, 34, 44), (84, 80, 98)
RIM, RIM_LIGHT, RIM_DARK = (200, 208, 222), (244, 248, 255), (132, 142, 162)


def wheel_rect(cv, x0, y0, x1, y1):
    """A wheel seen from behind: rounded dark block with a light edge."""
    cv.rrect(x0, y0, x1, y1, 3, TIRE, K, 2)
    cv.line([(x0 + 3, y0 + 2.5), (x0 + 3, y1 - 3)], TIRE_LIGHT, 1.6)


def truck_rear(size):
    cv = Canvas(*size)
    steel, steel_shade, steel_light = (206, 214, 226), (150, 162, 182), (250, 252, 255)
    wheel_rect(cv, 6, 46, 20, 63)
    wheel_rect(cv, 70, 46, 84, 63)
    body = [(22, 2), (68, 2), (88, 24), (88, 52), (2, 52), (2, 24)]
    cv.poly(body, steel, K, 2)
    with cv.clipped(clip_poly(body)) as ly:
        ly.rect(0, 40, 92, 54, steel_shade)
        ly.line([(24, 4.4), (66, 4.4)], steel_light, 2)
        ly.line([(4, 24), (24, 4.6)], steel_light, 2)
        ly.rect(2, 36, 88, 39, (178, 190, 208))
    glass = [(26, 6), (64, 6), (78, 20), (12, 20)]
    cv.poly(glass, GLASS_BASE, K, 1.6)
    with cv.clipped(clip_poly(glass)) as ly:
        ly.line([(20, 20), (32, 6)], GLASS_GLINT, 3)
        ly.line([(36, 20), (42, 8)], GLASS_GLINT, 1.6)
        ly.rect(0, 17, 92, 21, (36, 50, 76))
    cv.rect(4, 26, 86, 29, (255, 64, 82))
    cv.rect(4, 26, 86, 27.2, (255, 150, 160))
    cv.rect(35, 34, 55, 38, (230, 234, 242), (60, 66, 80), 1.2)
    cv.line([(4, 41), (86, 41)], (118, 128, 150), 1.4)
    return cv.finish()



VEHICLE_BUILDERS = {"truck_rear": truck_rear}

# ------------------------------------------------------------------ which sprite is what
ITEM_NAMES = ["coin", "star"]


def build_hd_sprites():
    """{name: image} at exactly 2x the gen_assets sprite of the same name."""
    sprites = gen_assets.build_sprites()
    out = {}
    for name in ITEM_NAMES:
        out[name] = stylize(sprites[name], cheeks=False, sheen=False)
    out.update({n: b((sprites[n].width * 2, sprites[n].height * 2)) for n, b in VEHICLE_BUILDERS.items()})
    import car_art  # 2x twins of the car garage and rear sprites
    out.update(car_art.build_hd())
    return out
