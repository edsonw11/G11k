"""Sprites of the car area, merged by gen_assets.build_sprites. Returns {name: PIL image}.

Per car id (picape, fusca, jipe, buggy, van, super_picape):
  car_<id>_rear, car_<id>_rear_c1 .. _c5   rear view while driving (40 to 48 px wide); the base name is color 0
  car_<id>_side, car_<id>_side_c1 .. _c5   side view for the garage (about 60 px long), dad and son in the window
build() gives the 1x sprites, build_hd() the 2x twins (hd_art merges them for the 32 BITS mode).

Everything is drawn with one small painter at 4x (1x) or 8x (2x) and sampled down, so the 1x art is crisp pixel art and
the 2x art is its smoother twin. Style: one thick dark outline, a flat body color, ONE soft shade, one light spot.
The crew heads are NOT in the rear sprites: the game draws them behind a tint in the glass box of each CarSpec.
The window boxes below must match car/Cars.java.
"""
from PIL import Image, ImageChops, ImageDraw, ImageFilter

K = (43, 29, 26)
CLEAR = (0, 0, 0, 0)
GLASS, GLASS_GLINT = (46, 62, 92), (112, 150, 200)
TIRE, TIRE_LIGHT = (34, 30, 40), (84, 80, 98)
RED, RED_LIGHT = (240, 56, 76), (255, 150, 160)
CHROME, CHROME_SHADE = (214, 220, 230), (150, 160, 178)
BAR = (70, 74, 86)
SKIN = (232, 180, 140)
HAIR_DAD, HAIR_SON = (40, 32, 28), (122, 74, 38)
CYAN = (90, 230, 255)

COLORS = 6
IDS = ["picape", "fusca", "jipe", "buggy", "van", "super_picape"]
# color 0 per car, then the five shared paint jobs (red, blue, green, orange, purple)
DEFAULT_BODY = {"picape": (206, 214, 226), "fusca": (112, 200, 176), "jipe": (214, 182, 112), "buggy": (156, 212, 74),
                "van": (74, 192, 192), "super_picape": (226, 236, 246)}
SHARED_BODY = [(222, 62, 72), (72, 122, 222), (72, 172, 92), (248, 166, 40), (152, 92, 202)]


def body_colors(car_id):
    return [DEFAULT_BODY[car_id]] + SHARED_BODY


def mix(a, b, t):
    return tuple(round(a[i] + (b[i] - a[i]) * t) for i in range(3))


def shade_of(c):
    return (round(c[0] * 0.74), round(c[1] * 0.76), round(min(255, c[2] * 0.88 + 8)))


def light_of(c):
    return mix(c, (255, 252, 236), 0.5)


class Painter:
    """Masks are L images at f times the sprite size; halo() paints the outline of a union, fill() paints a mask."""

    def __init__(self, w, h, k):
        self.w, self.h, self.k, self.f = w, h, k, 4 * k
        self.im = Image.new("RGBA", (w * self.f, h * self.f), CLEAR)

    def _blank(self):
        return Image.new("L", self.im.size, 0)

    def poly(self, pts):
        m = self._blank()
        ImageDraw.Draw(m).polygon([(x * self.f, y * self.f) for x, y in pts], fill=255)
        return m

    def rect(self, x0, y0, x1, y1):
        m = self._blank()
        ImageDraw.Draw(m).rectangle([x0 * self.f, y0 * self.f, x1 * self.f - 1, y1 * self.f - 1], fill=255)
        return m

    def rrect(self, x0, y0, x1, y1, r):
        m = self._blank()
        ImageDraw.Draw(m).rounded_rectangle([x0 * self.f, y0 * self.f, x1 * self.f - 1, y1 * self.f - 1], radius=r * self.f, fill=255)
        return m

    def ellipse(self, x0, y0, x1, y1):
        m = self._blank()
        ImageDraw.Draw(m).ellipse([x0 * self.f, y0 * self.f, x1 * self.f - 1, y1 * self.f - 1], fill=255)
        return m

    def circle(self, cx, cy, r):
        return self.ellipse(cx - r, cy - r, cx + r, cy + r)

    def line(self, pts, width):
        m = self._blank()
        ImageDraw.Draw(m).line([(x * self.f, y * self.f) for x, y in pts], fill=255, width=round(width * self.f), joint="curve")
        return m

    def halo(self, *masks):
        u = masks[0]
        for m in masks[1:]:
            u = ImageChops.lighter(u, m)
        self.im.paste(K + (255,), (0, 0), u.filter(ImageFilter.MaxFilter(2 * self.f + 1)))

    def fill(self, mask, color, clip=None):
        if clip is not None:
            mask = ImageChops.multiply(mask, clip)
        self.im.paste(tuple(color) + (255,), (0, 0), mask)

    def solid(self, mask, color, clip=None):
        """Outline and fill of one shape."""
        self.halo(mask)
        self.fill(mask, color, clip)

    def finish(self):
        if self.k == 1:
            return self.im.resize((self.w, self.h), Image.NEAREST)
        small = self.im.convert("RGBa").resize((self.w * self.k, self.h * self.k), Image.BOX).convert("RGBA")
        small.putdata([(r, g, b, 255) if a >= 128 else CLEAR for r, g, b, a in small.getdata()])
        return small


# ------------------------------------------------------------------ shared parts
def wheel_block(p, x0, y0, x1, y1):
    m = p.rrect(x0, y0, x1, y1, 2)
    p.solid(m, TIRE)
    p.fill(p.rect(x0 + 1, y0 + 2, x0 + 2, y1 - 2), TIRE_LIGHT)


def tail_light(p, x0, y0, x1, y1):
    p.solid(p.rect(x0, y0, x1, y1), RED)
    p.fill(p.rect(x0, y0, x1, y0 + 1), RED_LIGHT)


def glass_box(p, x0, y0, x1, y1, r=1):
    """The rear window: the game draws the heads inside this exact rectangle."""
    g = p.rrect(x0, y0, x1, y1, r)
    p.solid(g, GLASS)
    p.fill(p.line([(x0 + 3, y1 - 0.5), (x0 + 8, y0 + 0.5)], 1.6), GLASS_GLINT, g)
    p.fill(p.line([(x0 + 10, y1 - 0.5), (x0 + 13, y0 + 0.5)], 0.9), GLASS_GLINT, g)
    return g


# ------------------------------------------------------------------ rear views
def draw_rear(car_id, body, k):
    sh, li = shade_of(body), light_of(body)
    if car_id == "fusca":
        p = Painter(42, 32, k)
        wheel_block(p, 3, 22, 10, 31)
        wheel_block(p, 32, 22, 39, 31)
        cabin, low = p.rrect(5, 2, 37, 22, 8), p.rrect(2, 12, 40, 28, 5)
        p.halo(cabin, low)
        p.fill(cabin, body)
        p.fill(low, body)
        p.fill(p.rect(0, 22, 42, 28), sh, low)
        p.fill(p.ellipse(8, 3, 20, 7), li, cabin)
        glass_box(p, 10, 5, 32, 13, 2)
        for i in range(5):
            p.fill(p.rect(15, 17 + i * 2 - (1 if i == 0 else 0), 27, 18 + i * 2 - (1 if i == 0 else 0)), sh if i % 2 else K)
        tail_light(p, 4, 15, 9, 19)
        tail_light(p, 33, 15, 38, 19)
        p.solid(p.rect(3, 26, 39, 29), CHROME)
        p.fill(p.rect(3, 28, 39, 29), CHROME_SHADE)
        p.fill(p.rect(18, 22, 24, 25), (240, 240, 240))
        return p.finish()
    if car_id == "jipe":
        p = Painter(44, 34, k)
        wheel_block(p, 2, 24, 9, 33)
        wheel_block(p, 35, 24, 42, 33)
        box = p.rrect(3, 2, 41, 29, 3)
        p.solid(box, body)
        p.fill(p.rect(3, 22, 41, 29), sh, box)
        p.fill(p.rect(5, 3, 15, 4), li, box)
        p.fill(p.rect(3, 2, 41, 4), BAR, box)  # roof rack
        glass_box(p, 8, 5, 36, 13, 1)
        p.fill(p.rect(6, 5, 8, 14), sh, box)
        p.fill(p.rect(36, 5, 38, 14), sh, box)
        spare = p.circle(22, 22, 5.5)
        p.solid(spare, TIRE)
        p.fill(p.circle(22, 22, 3.2), CHROME)
        p.fill(p.circle(22, 22, 1.4), CHROME_SHADE)
        tail_light(p, 4, 15, 7, 22)
        tail_light(p, 37, 15, 40, 22)
        p.solid(p.rect(3, 28, 41, 31), BAR)
        return p.finish()
    if car_id == "buggy":
        p = Painter(42, 30, k)
        wheel_block(p, 1, 13, 10, 29)
        wheel_block(p, 32, 13, 41, 29)
        eng = p.rrect(9, 15, 33, 27, 3)
        p.solid(eng, body)
        p.fill(p.rect(9, 22, 33, 27), sh, eng)
        p.fill(p.rect(13, 17, 29, 21), (60, 64, 76), eng)
        for i in range(4):
            p.fill(p.rect(14 + i * 4, 17, 15 + i * 4, 21), (110, 116, 132), eng)
        cage = p.rect(9, 2, 33, 4)
        side_l, side_r = p.rect(9, 2, 11, 15), p.rect(31, 2, 33, 15)
        p.halo(cage, side_l, side_r)
        for m in (cage, side_l, side_r):
            p.fill(m, BAR)
        g = p.rect(11, 5, 31, 13)
        p.fill(g, GLASS)
        p.fill(p.line([(13, 12.5), (17, 5.5)], 1.4), GLASS_GLINT, g)
        p.fill(p.rect(12, 14, 30, 16), BAR)
        tail_light(p, 10, 22, 13, 25)
        tail_light(p, 29, 22, 32, 25)
        p.solid(p.rect(12, 26, 30, 28), CHROME)
        return p.finish()
    if car_id == "van":
        p = Painter(46, 36, k)
        wheel_block(p, 3, 27, 10, 35)
        wheel_block(p, 36, 27, 43, 35)
        box = p.rrect(2, 1, 44, 32, 4)
        p.solid(box, body)
        p.fill(p.rect(2, 24, 44, 32), sh, box)
        p.fill(p.rect(5, 2, 17, 3), li, box)
        glass_box(p, 7, 4, 39, 12, 2)
        p.fill(p.rect(23, 13, 24, 28), K)
        p.fill(p.rect(2, 20, 44, 21), li, box)
        tail_light(p, 3, 14, 6, 25)
        tail_light(p, 40, 14, 43, 25)
        p.fill(p.rect(18, 24, 21, 25), CHROME_SHADE)
        p.solid(p.rect(3, 30, 43, 33), BAR)
        return p.finish()
    if car_id == "super_picape":
        p = Painter(48, 30, k)
        wheel_block(p, 1, 18, 10, 29)
        wheel_block(p, 38, 18, 47, 29)
        hull = p.poly([(9, 1), (39, 1), (47, 10), (47, 26), (1, 26), (1, 10)])
        p.solid(hull, body)
        p.fill(p.rect(0, 20, 48, 27), sh, hull)
        p.fill(p.line([(10, 1.6), (38, 1.6)], 1.2), li, hull)
        glass_box(p, 10, 3, 38, 11, 1)
        p.fill(p.rect(1, 13, 47, 17), (30, 34, 48), hull)
        p.fill(p.rect(2, 14, 46, 16), RED)
        p.fill(p.rect(2, 14, 46, 15), RED_LIGHT)
        p.fill(p.rect(2, 22, 46, 23), CYAN, hull)
        p.fill(p.poly([(5, 19), (13, 19), (9, 22)]), (30, 34, 48), hull)
        p.fill(p.poly([(35, 19), (43, 19), (39, 22)]), (30, 34, 48), hull)
        p.fill(p.rect(20, 18, 28, 21), CHROME, hull)
        return p.finish()
    raise KeyError(car_id)


# ------------------------------------------------------------------ side views (faces right)
def wheel_side(p, cx, cy, r, glow=None):
    p.solid(p.circle(cx, cy, r), TIRE)
    p.fill(p.circle(cx, cy, r * 0.55), CHROME)
    p.fill(p.circle(cx, cy, r * 0.22), glow or CHROME_SHADE)


def heads(p, xs, y):
    """Dad (front, short dark hair) and son (brown hair) seen from the side."""
    for x, hair in zip(xs, (HAIR_SON, HAIR_DAD)):
        h = p.circle(x, y, 2.3)
        p.fill(h, SKIN)
        p.fill(p.ellipse(x - 2.5, y - 2.6, x + 2.1, y + 0.5), hair, p.circle(x, y, 2.5))


def draw_side(car_id, body, k):
    sh, li = shade_of(body), light_of(body)
    if car_id == "picape":
        p = Painter(62, 30, k)
        base = p.rrect(2, 12, 60, 23, 2)
        cab = p.poly([(24, 12), (29, 3), (45, 3), (52, 12)])
        p.halo(base, cab)
        p.fill(base, body)
        p.fill(cab, body)
        p.fill(p.rect(0, 19, 62, 24), sh, base)
        p.fill(p.line([(30, 3.6), (44, 3.6)], 1.2), li, cab)
        g = p.poly([(30, 5), (44, 5), (49, 12), (30, 12)])
        p.fill(g, GLASS)
        wheel_side(p, 15, 23, 5.5)
        wheel_side(p, 47, 23, 5.5)
        heads(p, (34, 42), 8.5)
        p.fill(p.rect(59, 14, 61, 17), (255, 236, 130))
        p.fill(p.rect(2, 14, 4, 17), RED)
        return p.finish()
    if car_id == "fusca":
        p = Painter(58, 30, k)
        cabin, low = p.ellipse(11, 2, 44, 23), p.rrect(2, 12, 56, 24, 5)
        p.halo(cabin, low)
        p.fill(cabin, body)
        p.fill(low, body)
        p.fill(p.rect(0, 20, 58, 25), sh, low)
        p.fill(p.ellipse(15, 3, 27, 7), li, cabin)
        g = p.rrect(17, 5, 39, 14, 3)
        p.fill(g, GLASS)
        heads(p, (24, 32), 9.5)
        wheel_side(p, 14, 24, 5.5)
        wheel_side(p, 43, 24, 5.5)
        p.fill(p.circle(53, 16, 2), (255, 236, 130))
        p.fill(p.rect(3, 15, 5, 18), RED)
        return p.finish()
    if car_id == "jipe":
        p = Painter(64, 32, k)
        hull = p.poly([(5, 3), (40, 3), (40, 11), (62, 11), (62, 24), (5, 24)])
        p.solid(hull, body)
        p.fill(p.rect(0, 20, 64, 25), sh, hull)
        p.fill(p.line([(7, 3.6), (39, 3.6)], 1.2), BAR, hull)
        g = p.rect(10, 5, 38, 12)
        p.fill(g, GLASS)
        heads(p, (17, 27), 9)
        p.solid(p.circle(4, 17, 4.5), TIRE)
        p.fill(p.circle(4, 17, 2), CHROME)
        wheel_side(p, 17, 25, 6)
        wheel_side(p, 49, 25, 6)
        p.fill(p.rect(60, 13, 62, 16), (255, 236, 130))
        p.fill(p.rect(5, 14, 7, 18), RED)
        return p.finish()
    if car_id == "buggy":
        p = Painter(60, 32, k)
        hull = p.poly([(6, 17), (30, 15), (50, 13), (58, 17), (58, 24), (6, 24)])
        p.solid(hull, body)
        p.fill(p.rect(0, 20, 60, 25), sh, hull)
        p.fill(p.rect(10, 17, 20, 20), (60, 64, 76), hull)
        cage = [p.line([(14, 16), (18, 5), (38, 5), (42, 14)], 1.8), p.line([(28, 5), (28, 15)], 1.4)]
        p.halo(*cage)
        for m in cage:
            p.fill(m, BAR)
        heads(p, (23, 32), 10)
        wheel_side(p, 12, 24, 7)
        wheel_side(p, 48, 24, 6)
        p.fill(p.rect(56, 15, 58, 18), (255, 236, 130))
        return p.finish()
    if car_id == "van":
        p = Painter(62, 32, k)
        hull = p.poly([(3, 4), (46, 4), (52, 11), (60, 15), (60, 26), (3, 26)])
        p.solid(hull, body)
        p.fill(p.rect(0, 22, 62, 27), sh, hull)
        p.fill(p.rect(3, 19, 60, 20), li, hull)
        g = p.poly([(7, 6), (45, 6), (50, 12), (7, 12)])
        p.fill(g, GLASS)
        heads(p, (14, 24), 9)
        p.fill(p.rect(30, 6, 31, 12), body)
        wheel_side(p, 16, 26, 5.5)
        wheel_side(p, 47, 26, 5.5)
        p.fill(p.rect(58, 17, 60, 20), (255, 236, 130))
        p.fill(p.rect(3, 15, 5, 19), RED)
        return p.finish()
    if car_id == "super_picape":
        p = Painter(62, 28, k)
        hull = p.poly([(2, 15), (8, 10), (24, 5), (40, 5), (53, 11), (60, 15), (60, 22), (2, 22)])
        p.solid(hull, body)
        p.fill(p.rect(0, 19, 62, 23), sh, hull)
        p.fill(p.line([(10, 10.5), (26, 6.5), (39, 6.5)], 1.2), li, hull)
        g = p.poly([(26, 7), (40, 7), (49, 11.5), (26, 11.5)])
        p.fill(g, GLASS)
        heads(p, (31, 38), 9)
        p.fill(p.rect(3, 17, 59, 18), CYAN, hull)
        wheel_side(p, 15, 22, 5.5, CYAN)
        wheel_side(p, 47, 22, 5.5, CYAN)
        p.fill(p.rect(57, 14, 60, 15), CYAN)
        p.fill(p.rect(2, 14, 4, 16), RED)
        return p.finish()
    raise KeyError(car_id)


# ------------------------------------------------------------------ the pickup rear: recolor of the hand drawn truck
def recolor_steel(img, body):
    """Palette swap of the steel family (light gray blue, not the glass, outline, stripe or lights)."""
    out = img.copy()
    px = out.load()
    for y in range(out.height):
        for x in range(out.width):
            r, g, b, a = px[x, y]
            lum = (r + g + b) / 3
            if a and 135 <= lum <= 218 and abs(r - b) <= 34 and not (g - r > 20):
                f = lum / 205.0
                px[x, y] = (min(255, round(body[0] * f)), min(255, round(body[1] * f)), min(255, round(body[2] * f)), a)
    return out


def rear_name(car_id, i):
    return f"car_{car_id}_rear" + (f"_c{i}" if i else "")


def side_name(car_id, i):
    return f"car_{car_id}_side" + (f"_c{i}" if i else "")


def build(sprite=None, pal=None):
    import gen_assets
    out = {}
    for car_id in IDS:
        for i, body in enumerate(body_colors(car_id)):
            if car_id == "picape":
                base = gen_assets.truck_rear()
                out[rear_name(car_id, i)] = base if i == 0 else recolor_steel(base, body)
            else:
                out[rear_name(car_id, i)] = draw_rear(car_id, body, 1)
            out[side_name(car_id, i)] = draw_side(car_id, body, 1)
    return out


def build_hd():
    """2x twins of every sprite of build()."""
    import hd_art
    out = {}
    for car_id in IDS:
        for i, body in enumerate(body_colors(car_id)):
            if car_id == "picape":
                base = hd_art.truck_rear((92, 64))
                out[rear_name(car_id, i)] = base if i == 0 else recolor_steel(base, body)
            else:
                out[rear_name(car_id, i)] = draw_rear(car_id, body, 2)
            out[side_name(car_id, i)] = draw_side(car_id, body, 2)
    return out
