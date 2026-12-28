"""Aunt Odile's shop: the room as she left it, and every thing that comes back once a drawer is tidy.

One pixel is 1.3 of the picture on the page, like the board."""
import math
import random

import numpy as np
from PIL import Image, ImageDraw
from scipy.ndimage import distance_transform_edt, gaussian_filter

import places
import sewing
from laundry import hexes
from sewing import FINE, INK, grain, modelled, shades, toned

WIDE, HIGH, FLOOR = 300, 200, 150
LINE = '#2a1b2e'
# Where each thing goes, from the back to the front. The game lists them in the order they come back.
AT = {
    'wallpaper': (0, 0), 'floor': (0, FLOOR), 'window': (10, 14), 'drawers': (104, 20), 'fabrics': (212, 24), 'lamp': (184, 0),
    'counter': (96, 108), 'machine': (142, 84), 'cat': (104, 90), 'plant': (6, 104), 'mannequin': (238, 82), 'customer': (48, 90),
}


def blank(w, h):
    return Image.new('RGBA', (w, h))


def shaped(w, h, shape, tones, tall=5., soft=.55, extra=None):
    """Something round and lit. `shape` draws it in white, eight times as large."""
    mask = Image.new('L', (w * FINE, h * FINE))
    shape(ImageDraw.Draw(mask), lambda *v: [q * FINE for q in v])
    fine = np.array(mask) > 0
    deep = distance_transform_edt(fine) / FINE
    height = np.sqrt(np.clip(tall ** 2 - np.clip(tall - deep, 0, tall) ** 2, 0, None)) * soft * 1.6
    if extra is not None:
        y, x = (np.mgrid[:h * FINE, :w * FINE] + .5) / FINE
        height = height + extra(x, y)
    return modelled(fine, height, tones)


def curve(points, n=8):
    from kit import curve as smooth
    return smooth(points, True, n)


def blob(*points):
    def draw(d, big):
        d.polygon([tuple(big(*q)) for q in curve(points)], fill=255)
    return draw


def plank(w, h, tone, seed, rim=True):
    im = grain(w, h, tone, seed)
    d = ImageDraw.Draw(im)
    if rim:
        d.rectangle([0, 0, w - 1, h - 1], outline=LINE)
        d.line([1, 1, w - 2, 1], fill=(*toned(hexes(tone), 1.28), 255))
        d.line([1, h - 2, w - 2, h - 2], fill=(*toned(hexes(tone), .66), 255))
    return im


def web(d, x, y, size, side, down=1):
    colour = '#b9b3c6'
    for a in (0, 22, 45, 68, 90):
        u, v = math.cos(math.radians(a)) * size, math.sin(math.radians(a)) * size
        d.line([x, y, x + side * u, y + down * v], fill=colour)
    for r in (.35, .62, .88):
        ring = [(x + side * math.cos(math.radians(a)) * size * r * (.93 if a % 45 else 1), y + down * math.sin(math.radians(a)) * size * r * (.93 if a % 45 else 1)) for a in (0, 22, 45, 68, 90)]
        d.line(ring, fill=colour)


def dusty():
    """The walls and the floor when nobody has been in for years."""
    im = Image.new('RGBA', (WIDE, HIGH), '#6e6580')
    d = ImageDraw.Draw(im)
    dice = random.Random(4)
    for x in range(0, WIDE, 20):
        d.rectangle([x, 0, x + 9, FLOOR], fill='#746b87')
    for _ in range(26):
        x, y, w = dice.randrange(WIDE), dice.randrange(FLOOR), dice.randrange(6, 26)
        for k in range(dice.randrange(3, 9)):
            d.line([x + dice.randrange(4), y + k, x + w - dice.randrange(5), y + k], fill=dice.choice(['#675e79', '#7b728e']))
    # Paper that lets go of the wall.
    for x, y, w, h in ((96, 0, 26, 46), (206, 58, 20, 40), (282, 0, 18, 70)):
        d.polygon([(x, y), (x + w, y), (x + w - 3, y + h * .7), (x + w * .5, y + h), (x + 3, y + h * .8)], fill='#8f86a2', outline='#51485f')
        d.polygon([(x + w * .5, y + h), (x + w - 3, y + h * .7), (x + w + 5, y + h * .9), (x + w * .8, y + h + 6)], fill='#a59cb6', outline='#51485f')
    # The mark where the drawers hung.
    for x in range(108, 200, 23):
        for y in (24, 62):
            d.rectangle([x, y, x + 22, y + 38], fill='#8a81a0', outline='#685f7b')
    im.alpha_composite(grain(WIDE, HIGH - FLOOR, '6B5A62', 12), (0, FLOOR))
    d.rectangle([0, FLOOR - 7, WIDE, FLOOR], fill='#584d66'); d.line([0, FLOOR - 8, WIDE, FLOOR - 8], fill='#857b96'); d.line([0, FLOOR, WIDE, FLOOR], fill=LINE)
    for y in (162, 178):
        d.line([0, y, WIDE, y], fill='#4c3f4b')
    for x, y in ((40, 151), (130, 163), (90, 179), (210, 151), (250, 163), (190, 179)):
        d.line([x, y, x, y + 12], fill='#4c3f4b')
    for x, y, s, side, down in ((0, 0, 46, 1, 1), (299, 0, 40, -1, 1), (12, 149, 26, 1, -1)):
        web(d, x, y, s, side, down)
    return im


def boarded(im, d):
    """A little evening comes in between the boards."""
    d.rectangle([14, 20, 92, 106], fill='#3b3550', outline=LINE)
    d.rectangle([17, 23, 89, 103], fill='#c98a6e')
    for k, (y, lean) in enumerate(((20, 1), (37, -2), (55, 2), (72, -1), (89, 1))):
        board = plank(90, 15, '7C6A70', 20 + k).rotate(lean, Image.Resampling.NEAREST, expand=True)
        im.alpha_composite(board, (8, y - 1))
        for x in (14, 90):
            d.rectangle([x, y + 6, x + 1, y + 7], fill='#d0c7d8')


def fallen(im, d):
    im.alpha_composite(plank(78, 7, '6F5C62', 31).rotate(7, Image.Resampling.NEAREST, expand=True), (212, 44))
    im.alpha_composite(plank(78, 7, '6F5C62', 32), (212, 84))
    web(d, 289, 84, 22, -1, 1)


def cord(im, d):
    d.line([206, 0, 206, 22], fill=LINE); d.ellipse([202, 22, 210, 31], fill='#8d86a0', outline=LINE)


def covered(im, d):
    """Something under a sheet."""
    folds = lambda x, y: 1.5 * np.cos(x / 3.2 + np.sin(y / 11) * 1.6) * np.clip(y / 30, 0, 1)
    shape = blob((4, 8), (30, 3), (62, 6), (94, 2), (118, 8), (119, 34), (121, 56), (100, 59), (84, 55), (62, 60), (40, 55), (20, 60), (2, 57), (4, 32))
    im.alpha_composite(shaped(122, 62, shape, shades(.74, .10, .74), 6, .5, folds), (95, 104))


def crates(im, d):
    for x, y, w, h in ((246, 132, 34, 28), (252, 114, 24, 20)):
        im.alpha_composite(plank(w, h, '8A7370', 40 + w), (x, y)); d.rectangle([x + w // 2 - 2, y + 1, x + w // 2 + 1, y + h - 2], fill='#a8938c')


OLD = {'window': boarded, 'fabrics': fallen, 'lamp': cord, 'counter': covered, 'mannequin': crates}


def old(name):
    """What is there until it comes back, and where."""
    im = blank(WIDE, HIGH)
    OLD[name](im, ImageDraw.Draw(im))
    left, top, right, bottom = im.getbbox()
    return im.crop((left, top, right, bottom)), (left, top)


def wallpaper():
    im = Image.new('RGBA', (WIDE, FLOOR), '#f0c3b0')
    d = ImageDraw.Draw(im)
    for x in range(0, WIDE, 20):
        d.rectangle([x, 0, x + 9, FLOOR], fill='#f6d2bd'); d.line([x, 0, x, FLOOR], fill='#e0a898')
        for y in range(9 + (x // 20 % 2) * 13, 112, 26):
            for u, v, c in ((0, -2, 'e0716f'), (-2, 0, 'e0716f'), (2, 0, 'e0716f'), (0, 1, 'e0716f'), (0, 0, 'ffe3a8'), (-1, 3, '7fa86d'), (1, 4, '7fa86d'), (0, 3, '5c8a63')):
                d.point((x + 5 + u, y + v), fill='#' + c)
    # Panels below.
    panel = grain(WIDE, 40, '5F9088', 14); im.alpha_composite(panel, (0, 112))
    for x in range(-6, WIDE, 34):
        d.rectangle([x + 5, 120, x + 29, 142], outline='#3f6a68'); d.line([x + 6, 143, x + 30, 143], fill='#86b5a8'); d.line([x + 30, 121, x + 30, 143], fill='#86b5a8')
    for y, c in ((111, LINE), (112, '#a4d0be'), (113, '#7fb3a5'), (114, '#4c7a76'), (146, '#86b5a8'), (147, '#5F9088'), (148, '#5F9088'), (149, LINE)):
        d.line([0, y, WIDE, y], fill=c)
    return im


def floor():
    im = grain(WIDE, HIGH - FLOOR, 'C4824B', 12)
    d = ImageDraw.Draw(im)
    d.rectangle([0, 0, WIDE, 3], fill='#8a5134')
    for y in (12, 28):
        d.line([0, y, WIDE, y], fill='#8a5134'); d.line([0, y + 1, WIDE, y + 1], fill='#dfa468')
    for x, y in ((40, 1), (130, 13), (90, 29), (210, 1), (250, 13), (190, 29)):
        d.line([x, y, x, y + (11 if y < 13 else 15 if y < 29 else 20)], fill='#8a5134')
    for k, (inset, c) in enumerate(((0, LINE), (1, '#e9b44c'), (4, '#b83a52'), (9, '#f6e2bd'), (11, '#b83a52'), (15, '#2f6f73'))):
        d.ellipse([22 + inset * 2, 12 + inset * .7, 190 - inset * 2, 44 - inset * .7], fill=c)
    for x in range(56, 160, 12):
        d.polygon([(x, 28), (x + 4, 25), (x + 8, 28), (x + 4, 31)], fill='#e9b44c')
    for x in range(26, 188, 5):
        half = 16 * math.sqrt(max(0, 1 - ((x - 106) / 84) ** 2)); d.line([x, 28 + half, x, 28 + half + 2], fill='#f6e2bd')
    return im


def window():
    """The street, with somebody home in most of it."""
    im = blank(88, 98)
    d = ImageDraw.Draw(im)
    view = blank(74, 80)
    v = ImageDraw.Draw(view)
    for y in range(80):
        k = y / 80; a, b = ((0x5b, 0x67, 0xb5), (0xf4, 0x9c, 0x9a)) if k < .55 else ((0xf4, 0x9c, 0x9a), (0xff, 0xdc, 0x9e)); q = k / .55 if k < .55 else (k - .55) / .45
        q = math.floor(q * 6 + ((y % 2) * .5)) / 6
        v.line([0, y, 74, y], fill=tuple(int(a[i] + (b[i] - a[i]) * min(1, q)) for i in range(3)))
    v.ellipse([44, 14, 58, 28], fill='#fff0c8')
    for w, h, wall, roof, seed, x in ((24, 34, ('#d98f86', '#b86f78', '#f0b39c'), ('#8a3b52', '#6b2a48', '#b8566a'), 3, -4), (22, 46, ('#8fa7c9', '#7189b3', '#b3c8dd'), ('#4c5b8f', '#39457a', '#6b7cb0'), 8, 18), (26, 28, ('#edc07e', '#cf9a66', '#fbdca0'), ('#a5503f', '#823a38', '#cf7355'), 5, 44)):
        house = places.house(w, h, wall, roof, seed, chance=.8); view.alpha_composite(house, (max(0, x), 80 - h - 8), (max(0, -x), 0))
    d.rectangle([3, 3, 84, 92], fill='#f6e2bd', outline=LINE); d.rectangle([6, 6, 81, 87], fill=LINE)
    im.alpha_composite(view, (7, 7))
    d.rectangle([42, 7, 45, 86], fill='#f6e2bd'); d.line([46, 7, 46, 86], fill='#b98f78'); d.rectangle([7, 44, 80, 46], fill='#f6e2bd'); d.line([7, 47, 80, 47], fill='#b98f78')
    for a, b in ((10, 26), (50, 62)):
        d.line([(a, b), (a + 12, b - 14)], fill='#ffffff'); d.line([(a + 4, b + 2), (a + 14, b - 10)], fill='#ffffff')
    im.alpha_composite(plank(88, 8, 'D9985A', 51), (0, 90))
    # Curtains with a scalloped top.
    folds = lambda x, y: 1.6 * np.cos(x * 1.05)
    cloth = shades(.985, .56, .86)
    left = shaped(24, 86, blob((1, 1), (21, 1), (19, 22), (12, 44), (6, 58), (10, 84), (1, 84)), cloth, 4, .4, folds)
    im.alpha_composite(left, (1, 3)); im.alpha_composite(left.transpose(Image.Transpose.FLIP_LEFT_RIGHT), (63, 3))
    for x in (4, 78):
        d.rectangle([x, 58, x + 6, 60], fill='#e9b44c', outline=LINE)
    top = shaped(88, 16, lambda q, big: [q.rectangle(big(1, 1, 87, 8), fill=255), *[q.ellipse(big(k * 12.2 + 1, 2, k * 12.2 + 13.4, 15), fill=255) for k in range(7)]], cloth, 4, .4, folds)
    im.alpha_composite(top, (0, 0))
    # The sign faces out, so from here it says the other thing.
    d.line([44, 48, 30, 56], fill=LINE); d.line([44, 48, 58, 56], fill=LINE)
    d.rectangle([28, 56, 60, 69], fill='#fff6e4', outline=LINE); d.rectangle([30, 58, 58, 67], outline='#c83f55')
    letters = {'O': ('###', '#.#', '#.#', '#.#', '###'), 'P': ('###', '#.#', '###', '#..', '#..'), 'E': ('###', '#..', '##.', '#..', '###'), 'N': ('#.#', '###', '###', '###', '#.#')}
    for k, c in enumerate('OPEN'):
        for y, row in enumerate(letters[c]):
            for x, on in enumerate(row):
                if on == '#':
                    d.point((35 + k * 5 + x, 60 + y), fill='#c83f55')
    return im


def drawers():
    """One tiny drawer for each kind of button there is."""
    im = plank(98, 84, 'A8623C', 61)
    d = ImageDraw.Draw(im)
    im.alpha_composite(plank(98, 7, 'D9985A', 62), (0, 0)); im.alpha_composite(plank(98, 6, 'C07A45', 63), (0, 78))
    tones = ['e8334a', 'f4b52e', '2f8fe0', '3f9e4e', '8a4fc4', 'ff8fc0', 'fff0d0', '4cc2b4']
    for row in range(5):
        for col in range(6):
            x, y = 4 + col * 15, 9 + row * 14
            im.alpha_composite(plank(14, 13, 'CF8B52' if (row + col) % 2 else 'C47C46', 70 + row * 6 + col), (x, y))
            c = tones[(row * 5 + col * 3) % 8]; r = hexes(c)
            d.ellipse([x + 3, y + 2, x + 10, y + 9], fill='#' + c, outline=LINE)
            d.line([x + 5, y + 3, x + 7, y + 3], fill=toned(r, 1.35)); d.point((x + 4, y + 4), fill=toned(r, 1.35))
            for u in (5, 8):
                d.point((x + u, y + 6), fill=LINE)
    # One was never closed.
    im.alpha_composite(plank(16, 14, 'DDA068', 90), (48, 38)); d.rectangle([49, 37, 62, 39], fill='#5a3026'); d.ellipse([52, 41, 59, 48], fill='#ff8fc0', outline=LINE); d.point((54, 44), fill=LINE); d.point((57, 44), fill=LINE)
    for x, c in ((50, 'e8334a'), (54, 'f4b52e'), (59, '2f8fe0')):
        d.ellipse([x, 34, x + 4, 38], fill='#' + c, outline=LINE)
    return im


def fabrics():
    im = blank(82, 78)
    d = ImageDraw.Draw(im)
    d.rectangle([2, 0, 5, 77], fill='#8a4e32', outline=LINE); d.rectangle([76, 0, 79, 77], fill='#8a4e32', outline=LINE)
    def bolt(x, y, w, h, base, mark):
        b = Image.new('RGBA', (w, h), base); q = ImageDraw.Draw(b)
        r = hexes(base.lstrip('#'))
        for X in range(w):
            for Y in range(h):
                if mark[0] == 'dots' and (X % 6 in (2, 3)) and ((Y + (X // 6 % 2) * 3) % 6 in (2, 3)) or mark[0] == 'stripes' and X % 5 < 2 or mark[0] == 'check' and (X // 3 + Y // 3) % 2 or mark[0] == 'waves' and (Y + round(1.4 * math.sin(X * .9))) % 5 == 0:
                    b.putpixel((X, Y), (*hexes(mark[1]), 255))
        a = np.array(b); shade = 1.12 - .5 * (np.linspace(-1, 1, w)[None, :] * .5 + .25) ** 2 - .16 * (np.linspace(-1, 1, w)[None, :] > .55)
        a[..., :3] = np.clip(a[..., :3] * shade[..., None], 0, 255); b = Image.fromarray(a); q = ImageDraw.Draw(b)
        q.rectangle([0, 0, w - 1, h - 1], outline=LINE); im.alpha_composite(b, (x, y))
        d.ellipse([x + w // 2 - 2, y + 2, x + w // 2 + 1, y + 4], fill='#f6e2bd', outline=LINE)
    for k, (w, h, c, m) in enumerate(((12, 28, '#c83f55', ('dots', 'ffe9c9')), (11, 31, '#2f6f73', ('stripes', '6fb3a4')), (13, 27, '#f0b64a', ('check', 'fbd987')), (12, 30, '#6a4fa0', ('waves', 'b79ae0')), (12, 26, '#f49ab0', ('dots', 'c83f55')))):
        bolt(8 + k * 13 + (k > 2), 33 - h, w, h, c, m)
    im.alpha_composite(plank(82, 6, 'C98A4B', 55), (0, 33))
    for k, (w, c, m) in enumerate(((30, '#3f78b8', ('stripes', 'a8d0f0')), (28, '#e8745a', ('waves', 'ffd0b0')), (26, '#5c9e62', ('check', '9fd08a')))):
        y = 63 - k * 8; d.rounded_rectangle([10 + k * 2, y, 10 + k * 2 + w, y + 8], 3, fill=c, outline=LINE); d.line([13 + k * 2, y + 2, 8 + k * 2 + w, y + 2], fill='#' + m[1]); d.line([13 + k * 2, y + 5, 8 + k * 2 + w, y + 5], fill='#' + m[1])
    for x, c in ((48, 'coral'), (62, 'sky')):
        jar = blank(14, 20); j = ImageDraw.Draw(jar); j.rounded_rectangle([0, 4, 13, 19], 3, fill='#cfe8ea', outline=LINE); j.rectangle([2, 1, 11, 4], fill='#c98a4b', outline=LINE)
        dice = random.Random(x)
        for _ in range(26):
            u, v = dice.randrange(2, 11), dice.randrange(9, 18); j.rectangle([u, v, u + 1, v + 1], fill='#' + dice.choice(['e8334a', 'f4b52e', '2f8fe0', '3f9e4e', '8a4fc4', 'ff8fc0']))
        j.line([2, 7, 2, 15], fill='#ffffff'); im.alpha_composite(jar, (x, 52))
    im.alpha_composite(plank(82, 6, 'C98A4B', 56), (0, 72))
    return im


def lamp():
    im = blank(44, 44)
    d = ImageDraw.Draw(im)
    d.line([22, 0, 22, 14], fill=LINE, width=2)
    d.ellipse([15, 24, 29, 37], fill='#fff3c0', outline='#f0b64a')
    shade = shaped(44, 32, blob((18, 12), (26, 12), (30, 18), (41, 27), (42, 30), (2, 30), (3, 27), (14, 18)), shades(.46, .55, .66), 5, .6)
    im.alpha_composite(shade); d.line([5, 30, 39, 30], fill='#ffe9a8')
    return im


def glow():
    """What the lamp does to the room, in rings that fade."""
    w, h = 220, 190
    y, x = np.mgrid[:h, :w]
    far = np.hypot((x - w / 2) / (w / 2), (y - 30) / 160)
    level = np.clip(1 - far, 0, 1) ** 1.3 * 5
    dither = np.array([[0, .5], [.75, .25]])[y % 2, x % 2]
    a = np.zeros((h, w, 4), np.uint8)
    a[..., :3] = hexes('FFE08A'); a[..., 3] = np.floor(level + dither) * 13
    return Image.fromarray(a)


def counter():
    im = blank(122, 54)
    d = ImageDraw.Draw(im)
    im.alpha_composite(plank(114, 44, 'B06A3E', 81), (4, 8))
    for x in range(10, 110, 27):
        d.rectangle([x, 16, x + 22, 45], outline='#6f3a28'); d.line([x + 1, 46, x + 23, 46], fill='#dba064'); d.line([x + 23, 17, x + 23, 46], fill='#dba064')
        d.polygon([(x + 11, 22), (x + 17, 31), (x + 11, 40), (x + 5, 31)], fill='#c98a4b', outline='#6f3a28')
    im.alpha_composite(plank(122, 10, 'E0A868', 82), (0, 0)); d.rectangle([1, 7, 120, 8], fill='#b87a42')
    # A measure along the edge, and scissors that have seen things.
    d.rectangle([8, 10, 100, 13], fill='#ffe48a', outline=LINE)
    for x in range(11, 100, 4):
        d.line([x, 11, x, 11 + (x % 8 == 3)], fill='#a5503f')
    return im


def machine():
    """Black, gold and older than anybody who has used it."""
    im = blank(48, 34)
    d = ImageDraw.Draw(im)
    im.alpha_composite(plank(46, 7, '8F4E34', 85), (1, 26))
    body = shaped(48, 30, lambda q, big: [q.rounded_rectangle(big(5, 5, 40, 14), 4 * FINE, fill=255), q.rounded_rectangle(big(30, 5, 41, 27), 3 * FINE, fill=255), q.rounded_rectangle(big(5, 5, 13, 20), 3 * FINE, fill=255)], shades(.62, .30, .40), 4, .6)
    im.alpha_composite(body)
    for x in (16, 20, 24):
        d.point((x, 9), fill='#ffd34f'); d.point((x + 1, 8), fill='#ffd34f'); d.point((x + 2, 9), fill='#ffd34f'); d.point((x + 1, 10), fill='#d99a2b')
    d.line([9, 20, 9, 25], fill='#e6e2ee'); d.line([6, 25, 13, 25], fill='#e6e2ee')
    d.ellipse([37, 7, 47, 19], fill='#3a3550', outline=LINE); d.ellipse([39, 9, 45, 17], outline='#ffd34f'); d.line([42, 9, 42, 17], fill='#ffd34f')
    d.rectangle([32, 0, 36, 5], fill='#e8334a', outline=LINE)
    cloth = shaped(26, 14, blob((1, 2), (22, 1), (25, 6), (18, 13), (10, 10), (2, 12)), shades(.94, .48, .92), 3, .5, lambda x, y: np.cos(x * .8)); im.alpha_composite(cloth, (0, 22))
    return im


def plant():
    im = blank(40, 62)
    ImageDraw.Draw(im).rectangle([18, 30, 21, 42], fill='#3f7a46', outline=LINE)
    leaf = shades(.36, .58, .66)
    dark = shades(.40, .60, .50)
    for k, (x, y, turn, tone) in enumerate(((13, 20, -38, dark), (25, 19, 36, dark), (6, 30, -70, dark), (32, 29, 70, dark), (19, 11, 0, leaf), (11, 27, -48, leaf), (28, 26, 46, leaf), (19, 25, 6, leaf))):
        a = math.radians(turn)
        def point(u, v, x=x, y=y, a=a):
            return (x + u * math.cos(a) - v * math.sin(a), y + u * math.sin(a) + v * math.cos(a))
        shape = blob(*[point(*q) for q in ((0, -11), (5, -5), (6, 2), (0, 12), (-6, 2), (-5, -5))])
        im.alpha_composite(shaped(40, 62, shape, tone, 3, .5))
        ImageDraw.Draw(im).line([point(0, -7), point(0, 9)], fill='#bfe08a')
    im.alpha_composite(shaped(40, 62, blob((8, 41), (31, 41), (30, 46), (27, 59), (12, 59), (9, 46)), shades(.05, .62, .84), 7, .6))
    d = ImageDraw.Draw(im); d.rounded_rectangle([6, 39, 33, 44], 2, fill='#e88a5c', outline=LINE); d.line([8, 40, 31, 40], fill='#ffc090')
    for x in range(12, 29, 4):
        d.polygon([(x, 51), (x + 2, 48), (x + 4, 51)], fill='#fff0d0')
    return im


def mannequin():
    """The best customer: always on time, never complains, no head."""
    im = blank(44, 92)
    d = ImageDraw.Draw(im)
    d.rectangle([20, 58, 23, 84], fill='#a5673c', outline=LINE)
    for a, b in ((8, 90), (35, 90)):
        d.line([(21, 80), (a, b)], fill=LINE, width=4); d.line([(21, 80), (a, b)], fill='#c98a4b', width=2)
    d.ellipse([18, 1, 25, 8], fill='#d9a43c', outline=LINE); d.rectangle([20, 7, 23, 12], fill='#a5673c', outline=LINE)
    im.alpha_composite(shaped(44, 92, blob((17, 11), (26, 11), (28, 17), (36, 20), (37, 28), (32, 40), (30, 46), (13, 46), (11, 40), (6, 28), (7, 20), (15, 17)), shades(.10, .28, .96), 8, .6))
    # A coat, half done, with a flower.
    folds = lambda x, y: 1.3 * np.cos((x - 21.5) * .85) * np.clip((y - 40) / 18, 0, 1)
    coat = shades(.49, .60, .62)
    im.alpha_composite(shaped(44, 92, blob((14, 17), (7, 19), (5, 28), (10, 40), (5, 60), (2, 74), (12, 77), (20, 76), (20, 44), (19, 30)), coat, 6, .5, folds))
    im.alpha_composite(shaped(44, 92, blob((29, 17), (36, 19), (38, 28), (33, 40), (38, 60), (41, 74), (31, 77), (23, 76), (23, 44), (24, 30)), coat, 6, .5, folds))
    for side in (0, 1):
        q = [(14, 17), (20, 31), (13, 27)] if not side else [(29, 17), (23, 31), (30, 27)]
        d.polygon(q, fill='#e9b44c', outline=LINE)
    d.rectangle([7, 41, 36, 44], fill='#c83f55', outline=LINE)
    for y in (36, 50, 57, 64):
        d.ellipse([24, y, 28, y + 4], fill='#ffd34f', outline=LINE)
    for u, v in ((0, -3), (3, 0), (-3, 0), (0, 3)):
        d.ellipse([31 + u - 2, 24 + v - 2, 31 + u + 1, 24 + v + 1], fill='#ff8fb0', outline='#a83a5c')
    d.rectangle([30, 23, 31, 24], fill='#ffe48a')
    d.line([(16, 60), (18, 72)], fill='#fff6e4'); d.line([(12, 52), (14, 57)], fill='#fff6e4')
    return im


def cat():
    """Asleep on the accounts."""
    im = blank(38, 22)
    d = ImageDraw.Draw(im)
    d.rectangle([2, 17, 34, 20], fill='#fff6e4', outline=LINE); d.line([4, 19, 32, 19], fill='#c9b7c9')
    fur = shades(.08, .62, .95)
    im.alpha_composite(shaped(38, 22, blob((8, 16), (8, 9), (15, 4), (25, 4), (33, 9), (34, 17), (22, 18)), fur, 7, .6))
    im.alpha_composite(shaped(38, 22, blob((1, 14), (2, 8), (3, 4), (6, 7), (10, 7), (13, 4), (14, 9), (14, 15), (8, 18)), fur, 5, .55))
    for x in (19, 23, 27):
        d.line([(x, 5), (x + 1, 9)], fill='#a8522c')
    d.line([(4, 11), (6, 11)], fill=LINE); d.line([(9, 11), (11, 11)], fill=LINE); d.point((7, 13), fill='#e8616c'); d.point((8, 13), fill='#e8616c')
    im.alpha_composite(shaped(38, 22, blob((32, 12), (36, 14), (35, 19), (25, 20), (15, 19), (15, 17), (26, 17), (32, 16)), fur, 2, .5))
    return im


def customer():
    """Came in for one button. Has been here since three."""
    im = blank(40, 96)
    d = ImageDraw.Draw(im)
    skin = shades(.055, .50, .74)
    for x in (13, 21):
        im.alpha_composite(shaped(40, 96, lambda q, big, x=x: q.rounded_rectangle(big(x, 66, x + 7, 91), 2 * FINE, fill=255), shades(.63, .45, .40), 4, .5))
        d.rounded_rectangle([x - 1, 88, x + 9, 94], 2, fill='#8a3b2c', outline=LINE); d.line([x + 1, 90, x + 6, 90], fill='#c8693f')
    folds = lambda x, y: 1.2 * np.cos(x * .8) * np.clip((y - 48) / 20, 0, 1)
    im.alpha_composite(shaped(40, 96, blob((12, 31), (21, 29), (29, 32), (31, 44), (31, 60), (34, 74), (20, 77), (6, 74), (9, 58), (9, 42)), shades(.115, .74, .92), 8, .55, folds))
    im.alpha_composite(shaped(40, 96, blob((13, 33), (17, 36), (15, 48), (20, 56), (29, 54), (30, 58), (20, 62), (11, 54), (9, 42)), shades(.115, .74, .84), 4, .55))
    im.alpha_composite(shaped(40, 96, blob((28, 53), (33, 52), (35, 56), (31, 59), (28, 58)), skin, 3, .5))
    d.ellipse([32, 47, 38, 53], fill='#e8334a', outline=LINE); d.point((34, 50), fill=LINE); d.point((36, 50), fill=LINE)
    im.alpha_composite(shaped(40, 96, blob((18, 24), (25, 24), (25, 33), (18, 33)), skin, 3, .5))
    # A scarf, a bun and glasses for reading small print on small drawers.
    im.alpha_composite(shaped(40, 96, blob((9, 12), (11, 4), (20, 1), (28, 4), (30, 11), (24, 16), (18, 26), (11, 24)), shades(.70, .42, .42), 6, .55))
    im.alpha_composite(shaped(40, 96, lambda q, big: q.ellipse(big(5, 1, 15, 11), fill=255), shades(.70, .42, .46), 5, .55))
    im.alpha_composite(shaped(40, 96, blob((17, 10), (24, 8), (30, 10), (31, 17), (29, 24), (22, 27), (17, 23), (16, 16)), skin, 6, .5))
    for x in (20, 27):
        d.ellipse([x, 14, x + 5, 19], fill='#d8f0f4', outline=LINE); d.point((x + 3, 16), fill=LINE); d.point((x + 3, 17), fill=LINE)
    d.line([26, 16, 26, 16], fill=LINE); d.line([(24, 23), (28, 22)], fill='#7a2b36')
    im.alpha_composite(shaped(40, 96, blob((13, 27), (22, 29), (30, 27), (31, 32), (22, 36), (12, 33)), shades(.97, .66, .84), 4, .5))
    im.alpha_composite(shaped(40, 96, blob((25, 32), (31, 32), (32, 47), (26, 46)), shades(.97, .66, .84), 3, .5)); d.line([26, 45, 31, 46], fill='#ffd34f')
    d.arc([2, 34, 24, 74], 150, 260, fill='#5a3026', width=2)
    im.alpha_composite(shaped(40, 96, blob((2, 56), (14, 56), (15, 70), (1, 70)), shades(.47, .50, .58), 4, .5)); d.rectangle([7, 60, 9, 62], fill='#ffd34f')
    return im


THINGS = {'wallpaper': wallpaper, 'floor': floor, 'window': window, 'drawers': drawers, 'fabrics': fabrics, 'lamp': lamp, 'counter': counter, 'machine': machine, 'cat': cat, 'plant': plant, 'mannequin': mannequin, 'customer': customer}


def sheet():
    """Everything with its own place in the room as its anchor, so that all of it is drawn at the same point."""
    out = [('room', dusty(), (0, 0)), ('glow', glow().crop((0, 0, WIDE - 96, 190)), (96, 10))]
    out += [(name, draw(), AT[name]) for name, draw in THINGS.items()]
    out += [(f'old_{name}', *old(name)) for name in OLD]
    return [(name, im, [(-x, -y)]) for name, im, (x, y) in out]


def room(back):
    """The picture with everything in `back` returned to it."""
    found = {name: (im, (-points[0][0], -points[0][1])) for name, im, points in sheet()}
    im = found['room'][0].copy()
    for name in AT:
        there = name if name in back else f'old_{name}'
        if there in found:
            im.alpha_composite(*found[there])
    im.alpha_composite(*found['glow']) if 'lamp' in back else im.alpha_composite(Image.new('RGBA', im.size, (34, 24, 66, 96)))
    return im


if __name__ == '__main__':
    import sys
    half = {'window', 'lamp', 'wallpaper', 'floor'}
    out = Image.new('RGB', (3 * 912, 600), '#fff')
    for k, back in enumerate((set(), half, set(AT))):
        out.paste(room(back).convert('RGB').resize((900, 600), 0), (k * 912, 0))
    out.save(sys.argv[1])
