"""Small 16x16 pictures for the question gates (edu package, render/GateRenderer), merged by gen_assets.build_sprites.
Returns {"edu_<name>": PIL image}. The names match Word.icon in edu/WordLists.java and the counting icons of MathQuestions.
Clean cartoon style: thick dark outline, flat colors with one soft shade, round friendly faces. All art is original."""
from PIL import Image, ImageDraw

K = (43, 29, 26, 255)
SIZE = 16


def rgb(r, g, b):
    return (r, g, b, 255)


WHITE, BLACK = rgb(250, 250, 250), rgb(60, 60, 66)
RED, ORANGE, YELLOW, GREEN = rgb(226, 70, 62), rgb(244, 150, 40), rgb(255, 214, 64), rgb(86, 186, 72)
BLUE, PURPLE, PINK, BROWN = rgb(70, 130, 226), rgb(150, 86, 200), rgb(248, 150, 190), rgb(150, 98, 56)
GRAY, SILVER, GOLD, TAN = rgb(150, 154, 162), rgb(200, 204, 212), rgb(232, 190, 40), rgb(238, 200, 150)
SKY, LEAF, SAND, DARK = rgb(150, 210, 250), rgb(60, 150, 60), rgb(240, 214, 140), rgb(90, 90, 100)


class Pic:
    """A 16x16 canvas with outlined shapes."""

    def __init__(self):
        self.img = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 0))
        self.d = ImageDraw.Draw(self.img)

    def ell(self, x0, y0, x1, y1, fill):
        self.d.ellipse([x0, y0, x1, y1], fill=fill, outline=K)

    def box(self, x0, y0, x1, y1, fill):
        self.d.rectangle([x0, y0, x1, y1], fill=fill, outline=K)

    def poly(self, pts, fill):
        self.d.polygon(pts, fill=fill, outline=K)

    def px(self, x, y, c=K):
        self.img.putpixel((x, y), c)

    def line(self, x0, y0, x1, y1, c=K):
        self.d.line([x0, y0, x1, y1], fill=c)

    def eyes(self, y=6, gap=3):
        for x in (7 - gap // 2, 8 + gap // 2):
            self.px(x, y)
            self.px(x, y + 1)


def face(base, ears, snout=None, nose=K):
    """The round face shared by the animals: ears behind, head, eyes, snout."""
    p = Pic()
    for e in ears:
        e(p)
    p.ell(2, 3, 13, 14, base)
    p.eyes(6, 4)
    if snout:
        p.ell(5, 9, 10, 13, snout)
    p.px(7, 10, nose)
    p.px(8, 10, nose)
    return p


def round_ears(c):
    return lambda p: (p.ell(1, 1, 5, 5, c), p.ell(10, 1, 14, 5, c))


def point_ears(c):
    return lambda p: (p.poly([(2, 5), (3, 0), (7, 3)], c), p.poly([(13, 5), (12, 0), (8, 3)], c))


def long_ears(c):
    return lambda p: (p.ell(3, 0, 6, 8, c), p.ell(9, 0, 12, 8, c))


def floppy_ears(c):
    return lambda p: (p.ell(0, 3, 4, 11, c), p.ell(11, 3, 15, 11, c))


# ---------------------------------------------------------------- animals
def dog():
    p = face(TAN, [floppy_ears(BROWN)], WHITE)
    p.px(7, 11, BLACK)
    return p.img


def cat():
    p = face(ORANGE, [point_ears(ORANGE)], None, PINK)
    p.line(0, 9, 3, 10)
    p.line(12, 10, 15, 9)
    return p.img


def cow():
    p = face(WHITE, [round_ears(BLACK)], PINK)
    p.box(3, 4, 5, 5, BLACK)
    p.px(5, 10, K)
    p.px(10, 10, K)
    return p.img


def pig():
    p = face(PINK, [point_ears(PINK)], rgb(238, 120, 150))
    return p.img


def rabbit():
    p = face(WHITE, [long_ears(PINK)], None, PINK)
    return p.img


def lion():
    p = Pic()
    p.ell(0, 1, 15, 15, ORANGE)
    p.ell(3, 4, 12, 13, GOLD)
    p.eyes(6, 3)
    p.px(7, 10)
    p.px(8, 10)
    return p.img


def monkey():
    p = face(BROWN, [round_ears(TAN)], TAN)
    p.ell(3, 5, 12, 9, TAN)
    p.eyes(6, 3)
    return p.img


def frog():
    p = Pic()
    p.ell(1, 0, 6, 5, GREEN)
    p.ell(9, 0, 14, 5, GREEN)
    p.ell(1, 3, 14, 14, GREEN)
    p.px(4, 2)
    p.px(11, 2)
    p.line(4, 10, 11, 10)
    return p.img


def bear():
    p = face(BROWN, [round_ears(BROWN)], TAN)
    return p.img


def sheep():
    p = Pic()
    for x, y in ((1, 2), (6, 0), (10, 2), (0, 7), (11, 7), (3, 10), (8, 10)):
        p.ell(x, y, x + 5, y + 5, WHITE)
    p.ell(4, 4, 11, 14, BLACK)
    p.px(6, 7, WHITE)
    p.px(9, 7, WHITE)
    return p.img


def tiger():
    p = face(ORANGE, [point_ears(ORANGE)], WHITE)
    for x in (3, 12):
        p.line(x, 4, x, 6)
    p.line(7, 3, 8, 3)
    return p.img


def duck():
    p = Pic()
    p.ell(3, 1, 12, 10, YELLOW)
    p.ell(1, 8, 14, 15, YELLOW)
    p.poly([(9, 5), (15, 6), (9, 8)], ORANGE)
    p.px(7, 4)
    return p.img


def bird():
    p = Pic()
    p.poly([(1, 6), (5, 8), (3, 12)], BLUE)
    p.ell(3, 3, 12, 12, BLUE)
    p.ell(5, 7, 9, 11, rgb(120, 170, 240))
    p.poly([(11, 6), (15, 7), (11, 9)], ORANGE)
    p.px(9, 5)
    return p.img


def fish():
    p = Pic()
    p.poly([(11, 8), (15, 3), (15, 13)], ORANGE)
    p.ell(1, 3, 12, 13, ORANGE)
    p.px(4, 7)
    p.line(7, 5, 7, 11)
    return p.img


def elephant():
    p = Pic()
    p.ell(0, 2, 6, 11, GRAY)
    p.ell(9, 2, 15, 11, GRAY)
    p.ell(3, 2, 12, 11, SILVER)
    p.box(6, 8, 9, 15, SILVER)
    p.eyes(5, 3)
    return p.img


def horse():
    p = Pic()
    p.poly([(3, 0), (5, 4), (8, 1)], BROWN)
    p.poly([(7, 1), (13, 4), (11, 14), (6, 14), (4, 6)], BROWN)
    p.ell(5, 8, 12, 15, TAN)
    p.px(8, 5)
    p.px(8, 12)
    p.px(10, 12)
    return p.img


# ---------------------------------------------------------------- vehicles
def car():
    p = Pic()
    p.poly([(4, 4), (11, 4), (14, 8), (1, 8)], SKY)
    p.box(0, 8, 15, 12, RED)
    p.ell(2, 10, 5, 14, BLACK)
    p.ell(10, 10, 13, 14, BLACK)
    return p.img


def bus():
    p = Pic()
    p.box(0, 2, 15, 12, YELLOW)
    for x in (2, 6, 10):
        p.box(x, 4, x + 2, 6, SKY)
    p.ell(2, 10, 5, 14, BLACK)
    p.ell(10, 10, 13, 14, BLACK)
    return p.img


def truck():
    p = Pic()
    p.box(0, 3, 9, 11, WHITE)
    p.poly([(9, 5), (13, 5), (15, 8), (15, 11), (9, 11)], BLUE)
    p.box(11, 6, 13, 8, SKY)
    p.ell(1, 10, 4, 14, BLACK)
    p.ell(10, 10, 13, 14, BLACK)
    return p.img


def bike():
    p = Pic()
    p.ell(0, 8, 6, 14, WHITE)
    p.ell(9, 8, 15, 14, WHITE)
    p.line(3, 11, 7, 6)
    p.line(7, 6, 12, 11)
    p.line(3, 11, 12, 11)
    p.line(7, 6, 10, 4)
    p.line(5, 5, 7, 5)
    return p.img


def plane():
    p = Pic()
    p.poly([(0, 7), (15, 6), (15, 9), (0, 9)], WHITE)
    p.poly([(5, 7), (9, 0), (11, 0), (9, 7)], SILVER)
    p.poly([(5, 9), (9, 15), (11, 15), (9, 9)], SILVER)
    p.poly([(0, 7), (1, 3), (3, 3), (3, 7)], RED)
    p.px(13, 7, BLUE)
    return p.img


def boat():
    p = Pic()
    p.line(8, 1, 8, 9)
    p.poly([(9, 1), (14, 8), (9, 8)], WHITE)
    p.poly([(1, 10), (15, 10), (12, 14), (4, 14)], RED)
    return p.img


def train():
    p = Pic()
    p.box(1, 2, 12, 11, BLUE)
    p.box(3, 4, 6, 7, SKY)
    p.box(8, 4, 11, 7, SKY)
    p.box(12, 6, 15, 11, RED)
    p.ell(2, 11, 5, 14, BLACK)
    p.ell(9, 11, 12, 14, BLACK)
    return p.img


def wheel():
    p = Pic()
    p.ell(1, 1, 14, 14, BLACK)
    p.ell(4, 4, 11, 11, SILVER)
    p.ell(6, 6, 9, 9, GRAY)
    return p.img


def key():
    p = Pic()
    p.ell(1, 3, 8, 10, GOLD)
    p.ell(3, 5, 6, 8, (0, 0, 0, 0))
    p.box(8, 6, 15, 8, GOLD)
    p.box(12, 8, 13, 11, GOLD)
    p.box(14, 8, 15, 10, GOLD)
    return p.img


# ---------------------------------------------------------------- road
def bridge():
    p = Pic()
    p.box(0, 8, 15, 10, GRAY)
    p.box(0, 11, 3, 15, DARK)
    p.box(12, 11, 15, 15, DARK)
    p.d.arc([2, 4, 13, 14], 180, 360, fill=K)
    p.line(3, 3, 3, 8)
    p.line(12, 3, 12, 8)
    p.line(3, 3, 12, 3)
    return p.img


def tunnel():
    p = Pic()
    p.box(0, 2, 15, 15, GRAY)
    p.ell(3, 4, 12, 20, BLACK)
    p.box(0, 13, 15, 15, DARK)
    return p.img


def cone():
    p = Pic()
    p.poly([(8, 1), (13, 12), (3, 12)], ORANGE)
    p.box(1, 12, 14, 14, DARK)
    p.line(5, 8, 11, 8, WHITE)
    p.line(6, 5, 10, 5, WHITE)
    return p.img


def sign():
    p = Pic()
    p.box(7, 8, 8, 15, GRAY)
    p.poly([(8, 0), (15, 4), (15, 8), (8, 11), (1, 8), (1, 4)], BLUE)
    p.line(4, 6, 11, 6, WHITE)
    p.px(10, 4, WHITE)
    p.px(10, 8, WHITE)
    return p.img


def map_():
    p = Pic()
    p.poly([(0, 3), (5, 1), (10, 3), (15, 1), (15, 13), (10, 15), (5, 13), (0, 15)], SAND)
    p.line(5, 1, 5, 13)
    p.line(10, 3, 10, 15)
    p.line(2, 10, 8, 6, RED)
    p.px(12, 8, RED)
    return p.img


# ---------------------------------------------------------------- food
def apple():
    p = Pic()
    p.ell(1, 3, 14, 15, RED)
    p.line(8, 3, 9, 0)
    p.poly([(9, 1), (13, 0), (11, 3)], GREEN)
    p.px(4, 6, rgb(255, 150, 140))
    return p.img


def banana():
    p = Pic()
    p.poly([(2, 4), (5, 12), (12, 14), (15, 9), (13, 9), (10, 11), (6, 9), (5, 3)], YELLOW)
    p.px(3, 2)
    return p.img


def bread():
    p = Pic()
    p.ell(0, 3, 15, 14, rgb(214, 150, 70))
    p.line(4, 6, 6, 10)
    p.line(8, 5, 10, 9)
    p.line(11, 6, 12, 10)
    return p.img


def milk():
    p = Pic()
    p.poly([(4, 4), (8, 0), (12, 4), (12, 15), (4, 15)], WHITE)
    p.box(4, 8, 12, 12, BLUE)
    return p.img


def cheese():
    p = Pic()
    p.poly([(0, 6), (15, 1), (15, 13), (0, 13)], YELLOW)
    p.ell(3, 9, 5, 11, GOLD)
    p.ell(9, 6, 12, 9, GOLD)
    p.ell(11, 10, 13, 12, GOLD)
    return p.img


def egg():
    p = Pic()
    p.ell(3, 1, 12, 14, WHITE)
    p.px(6, 4, SILVER)
    return p.img


def cake():
    p = Pic()
    p.box(1, 8, 14, 14, BROWN)
    p.box(1, 6, 14, 9, PINK)
    p.box(7, 2, 8, 6, RED)
    p.px(7, 1, YELLOW)
    p.px(8, 1, YELLOW)
    return p.img


def water():
    p = Pic()
    p.poly([(3, 1), (12, 1), (11, 15), (4, 15)], SKY)
    p.box(4, 1, 11, 4, WHITE)
    return p.img


def juice():
    p = Pic()
    p.poly([(3, 3), (12, 3), (11, 15), (4, 15)], ORANGE)
    p.line(9, 3, 11, 0)
    p.box(3, 3, 12, 5, YELLOW)
    return p.img


def orange():
    p = Pic()
    p.ell(1, 2, 14, 15, ORANGE)
    p.poly([(8, 2), (11, 0), (10, 3)], GREEN)
    p.px(4, 6, YELLOW)
    return p.img


def grapes():
    p = Pic()
    for x, y in ((2, 4), (6, 4), (10, 4), (4, 8), (8, 8), (6, 12)):
        p.ell(x, y, x + 4, y + 4, PURPLE)
    p.line(7, 0, 7, 3)
    p.poly([(8, 1), (12, 0), (10, 3)], GREEN)
    return p.img


def icecream():
    p = Pic()
    p.poly([(4, 8), (11, 8), (8, 15)], TAN)
    p.ell(3, 1, 12, 9, PINK)
    p.px(6, 4, WHITE)
    return p.img


def tomato():
    p = Pic()
    p.ell(1, 3, 14, 15, RED)
    p.poly([(4, 3), (8, 5), (12, 3), (8, 0)], GREEN)
    return p.img


def potato():
    p = Pic()
    p.ell(0, 3, 15, 14, rgb(200, 150, 90))
    p.px(5, 7)
    p.px(10, 9)
    p.px(8, 5)
    return p.img


def pizza():
    p = Pic()
    p.poly([(0, 2), (15, 2), (8, 15)], YELLOW)
    p.box(0, 1, 15, 3, rgb(214, 150, 70))
    p.ell(5, 5, 7, 7, RED)
    p.ell(8, 8, 10, 10, RED)
    return p.img


def coffee():
    p = Pic()
    p.box(2, 5, 11, 13, WHITE)
    p.d.arc([9, 6, 15, 11], 270, 90, fill=K)
    p.box(3, 5, 10, 7, BROWN)
    p.line(5, 0, 6, 3, SILVER)
    p.line(8, 0, 9, 3, SILVER)
    return p.img


# ---------------------------------------------------------------- places
def house():
    p = Pic()
    p.box(2, 7, 13, 15, TAN)
    p.poly([(0, 8), (8, 1), (15, 8)], RED)
    p.box(6, 10, 9, 15, BROWN)
    p.box(10, 9, 12, 11, SKY)
    return p.img


def school():
    p = Pic()
    p.box(0, 6, 15, 15, rgb(220, 120, 90))
    p.poly([(5, 6), (8, 1), (11, 6)], GRAY)
    p.box(6, 10, 9, 15, BROWN)
    for x in (1, 11):
        p.box(x, 8, x + 3, 10, SKY)
    p.px(8, 4, YELLOW)
    return p.img


def beach():
    p = Pic()
    p.box(0, 10, 15, 15, SAND)
    p.box(0, 8, 15, 10, BLUE)
    p.line(8, 3, 8, 11)
    p.poly([(2, 4), (8, 0), (14, 4)], RED)
    return p.img


def mountain():
    p = Pic()
    p.poly([(0, 15), (6, 3), (11, 15)], GRAY)
    p.poly([(7, 15), (11, 6), (15, 15)], rgb(120, 126, 136))
    p.poly([(4, 7), (6, 3), (8, 7), (6, 6)], WHITE)
    return p.img


def city():
    p = Pic()
    p.box(0, 6, 5, 15, rgb(140, 150, 180))
    p.box(6, 1, 10, 15, rgb(110, 120, 160))
    p.box(11, 8, 15, 15, rgb(160, 130, 120))
    for x, y in ((1, 8), (3, 11), (7, 4), (8, 8), (7, 11), (12, 11), (13, 13)):
        p.px(x, y, YELLOW)
    return p.img


def castle():
    p = Pic()
    p.box(2, 5, 13, 15, SILVER)
    for x in (2, 6, 10):
        p.box(x, 2, x + 2, 5, SILVER)
    p.ell(6, 9, 9, 18, DARK)
    return p.img


def lake():
    p = Pic()
    p.ell(0, 5, 15, 14, BLUE)
    p.line(4, 9, 7, 9, WHITE)
    p.line(9, 11, 12, 11, WHITE)
    p.poly([(1, 5), (3, 0), (5, 5)], LEAF)
    return p.img


# ---------------------------------------------------------------- weather
def sun():
    p = Pic()
    for a in ((7, 0, 8, 2), (7, 13, 8, 15), (0, 7, 2, 8), (13, 7, 15, 8), (2, 2, 3, 3), (12, 2, 13, 3), (2, 12, 3, 13), (12, 12, 13, 13)):
        p.box(*a, YELLOW)
    p.ell(3, 3, 12, 12, YELLOW)
    p.eyes(6, 3)
    return p.img


def cloud_shape(p, col, y=3):
    p.ell(1, y + 3, 8, y + 10, col)
    p.ell(5, y, 12, y + 8, col)
    p.ell(8, y + 3, 15, y + 10, col)
    p.box(4, y + 5, 11, y + 9, col)
    p.d.rectangle([5, y + 6, 11, y + 8], fill=col)


def cloud():
    p = Pic()
    cloud_shape(p, WHITE, 3)
    return p.img


def rain():
    p = Pic()
    cloud_shape(p, SILVER, 0)
    for x in (3, 7, 11):
        p.line(x, 11, x - 1, 14, BLUE)
    return p.img


def snow():
    p = Pic()
    p.line(7, 1, 7, 14, SKY)
    p.line(1, 7, 14, 7, SKY)
    p.line(3, 3, 12, 12, SKY)
    p.line(12, 3, 3, 12, SKY)
    p.ell(5, 5, 9, 9, WHITE)
    return p.img


def wind():
    p = Pic()
    p.line(1, 5, 11, 5, SKY)
    p.d.arc([9, 2, 14, 7], 270, 90, fill=SKY)
    p.line(0, 9, 13, 9, SKY)
    p.d.arc([11, 8, 15, 13], 270, 90, fill=SKY)
    p.line(2, 12, 9, 12, SKY)
    return p.img


def moon():
    p = Pic()
    p.ell(2, 1, 13, 14, YELLOW)
    p.ell(6, 0, 16, 11, (0, 0, 0, 0))
    p.d.ellipse([7, 1, 17, 10], fill=(0, 0, 0, 0))
    return p.img


def star():
    p = Pic()
    p.poly([(8, 0), (10, 5), (15, 6), (11, 9), (12, 15), (8, 12), (4, 15), (5, 9), (1, 6), (6, 5)], YELLOW)
    return p.img


def bolt():
    p = Pic()
    p.poly([(9, 0), (3, 9), (7, 9), (5, 15), (13, 6), (9, 6), (11, 0)], YELLOW)
    return p.img


def fog():
    p = Pic()
    for y, x in ((3, 1), (7, 4), (11, 0)):
        p.box(x, y, x + 11, y + 2, SILVER)
    return p.img


def rainbow():
    p = Pic()
    for r, c in ((7, RED), (6, ORANGE), (5, YELLOW), (4, GREEN), (3, BLUE)):
        p.d.arc([8 - r, 14 - r - 2, 8 + r, 14 + r - 2], 180, 360, fill=c)
    p.d.arc([0, 5, 15, 20], 180, 360, fill=K)
    return p.img


def ice():
    p = Pic()
    p.poly([(2, 5), (8, 1), (14, 5), (12, 14), (4, 14)], rgb(190, 235, 250))
    p.line(6, 5, 5, 11, WHITE)
    return p.img


# ---------------------------------------------------------------- counting and colors
def ball():
    p = Pic()
    p.ell(1, 1, 14, 14, RED)
    p.d.arc([1, 1, 14, 14], 200, 340, fill=WHITE)
    p.line(2, 8, 13, 8, WHITE)
    return p.img


def flower():
    p = Pic()
    p.line(8, 9, 8, 15, LEAF)
    for x, y in ((6, 0), (6, 6), (2, 3), (10, 3)):
        p.ell(x, y, x + 4, y + 4, PINK)
    p.ell(6, 3, 9, 6, YELLOW)
    return p.img


COLORS = {"red": RED, "blue": BLUE, "green": GREEN, "yellow": YELLOW, "orange": ORANGE, "purple": PURPLE, "pink": PINK,
          "brown": BROWN, "black": BLACK, "white": WHITE, "gray": GRAY, "gold": GOLD, "silver": SILVER, "violet": rgb(120, 80, 220)}


def swatch(col):
    p = Pic()
    p.ell(1, 1, 14, 14, col)
    p.d.arc([3, 3, 12, 12], 200, 280, fill=WHITE)
    return p.img


def build(sprite, pal):
    out = {}
    makers = [dog, cat, cow, pig, rabbit, lion, monkey, frog, bear, sheep, tiger, duck, bird, fish, elephant, horse,
              car, bus, truck, bike, plane, boat, train, wheel, key, bridge, tunnel, cone, sign,
              apple, banana, bread, milk, cheese, egg, cake, water, juice, orange, grapes, icecream, tomato, potato, pizza, coffee,
              house, school, beach, mountain, city, castle, lake,
              sun, cloud, rain, snow, wind, moon, star, bolt, fog, rainbow, ice, ball, flower]
    for fn in makers:
        out["edu_" + fn.__name__] = fn()
    out["edu_map"] = map_()
    for name, col in COLORS.items():
        out["edu_color_" + name] = swatch(col)
    return out


if __name__ == "__main__":
    # preview sheet: python3 tools/edu_art.py /tmp/edu_sheet.png
    import sys
    pics = build(None, None)
    cols = 12
    sheet = Image.new("RGBA", (cols * 40, ((len(pics) + cols - 1) // cols) * 40), (120, 170, 120, 255))
    for i, (name, im) in enumerate(sorted(pics.items())):
        sheet.alpha_composite(im.resize((32, 32), Image.NEAREST), ((i % cols) * 40 + 4, (i // cols) * 40 + 4))
    sheet.save(sys.argv[1] if len(sys.argv) > 1 else "/tmp/edu_sheet.png")
    print(len(pics), "icons")
