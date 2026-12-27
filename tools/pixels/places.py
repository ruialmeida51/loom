"""Where the cat runs: a sky, what stands far behind, the town, the trees and the roofs under its feet.

Every strip fits on to its own other end, so that it can go past for ever.
"""
import math
import random

import numpy as np
from PIL import Image, ImageDraw

from kit import B, Sp, hx, put

SKY_W, SKY_H, SKY_TOP = 64, 440, -80       # from above the tallest phone down to the horizon and below
STRIP = 540
FAR_TOP, FAR_H = 210, 250
TOWN_TOP, TOWN_H = 250, 400
ROOF_W, ROOF_H, EAVES = 144, 260, 44


def blank(w, h):
    return Image.new('RGBA', (w, h), (0, 0, 0, 0))


def around(strip, im, x, y):
    """Puts it down so that what goes over one end comes back in at the other."""
    w = strip.width
    for shift in (-w, 0, w):
        if x + shift < w and x + shift + im.width > 0:
            big = blank(w, strip.height)
            big.paste(im, (int(x + shift), int(y)))
            strip.alpha_composite(big)


def rect(d, box, colour):
    d.rectangle(box, fill=hx(colour))


def sky(stops):
    a = np.zeros((SKY_H, SKY_W, 3), np.uint8)
    for y in range(SKY_H):
        t = y + SKY_TOP
        i = max([k for k, (at, _) in enumerate(stops) if at <= t] or [0])
        one, two = stops[i], stops[min(i + 1, len(stops) - 1)]
        f = 0 if one is two else (t - one[0]) / (two[0] - one[0])
        f = max(0, (f - .5) / .5)
        for x in range(SKY_W):
            a[y, x] = hx(two[1] if f > B[y % 4, x % 4] else one[1])
    return Image.fromarray(a).convert('RGBA')


def stars(w, h, colours, count, seed):
    r = random.Random(seed)
    im = blank(w, h)
    d = ImageDraw.Draw(im)
    for _ in range(count):
        d.point((r.randrange(w), int(h * r.random() ** 1.4)), fill=hx(r.choice(colours)))
    for _ in range(count // 12):
        x, y = r.randrange(3, w - 3), r.randrange(3, h // 2)
        for a, b in ((0, 0), (1, 0), (-1, 0), (0, 1), (0, -1)):
            d.point((x + a, y + b), fill=hx(colours[0]))
    return im


def disc(radius, rim, face, marks=None):
    s = Sp(radius * 2 + 2, radius * 2 + 2)
    c = radius + 1
    s.ell(c, c, radius, radius, rim)
    s.ell(c, c, radius * .86, radius * .86, face)
    for x, y, q in marks or ():
        s.ell(c + x * radius, c + y * radius, q * radius, q * radius * .9, rim)
    return s.bake()


def cloud(w, h, seed, cols):
    r = random.Random(seed)
    s = Sp(w, h)
    base, lumps, n = h - 5, [], max(6, w // 11)
    for i in range(n):
        t = i / (n - 1)
        x = 8 + t * (w - 16)
        q = (h * .13) + (h * .27) * math.sin(math.pi * min(1, max(0, t + r.uniform(-.1, .1))))
        lumps.append((x, base - q * .75, q))
        if .22 < t < .78:
            lumps.append((x + r.uniform(-4, 4), base - q * 1.7, q * .85))
        if .38 < t < .62:
            lumps.append((x + r.uniform(-5, 5), base - q * 2.4, q * .62))
    # Nothing sticks out at the sides, or it would be cut straight.
    lumps = [(min(max(x, q + 1), w - q - 2), y, q) for x, y, q in lumps if y - q > 1]
    shade, mid, lit, high = cols
    for x, y, q in lumps:
        s.ell(x, y, q, q, shade)
    s.box(5, base - 3, w - 10, 4, shade)
    for dx, dy, kx, ky, colour, over in ((.12, .16, .84, .8, mid, (shade, mid)), (.26, .32, .62, .56, lit, (mid, lit)), (.36, .5, .36, .27, high, (lit, high))):
        for x, y, q in lumps:
            s.ell(x + q * dx, y - q * dy, q * kx, q * ky, colour, clip=list(over))
    return s.bake()


def hills(strip, top, height, colour, seed, waves=3):
    r = random.Random(seed)
    parts = [(k, r.uniform(0, 6.3), 1 / k) for k in range(1, waves + 1)]
    whole = sum(p[2] for p in parts)
    d = ImageDraw.Draw(strip)
    for x in range(strip.width):
        v = sum(math.sin(x / strip.width * 2 * math.pi * k + at) * size for k, at, size in parts) / whole
        d.line([(x, int(top + height * (.5 - v * .5))), (x, strip.height)], fill=hx(colour))


def water(strip, top, bands, glints, seed):
    r = random.Random(seed)
    d = ImageDraw.Draw(strip)
    h = strip.height
    for y in range(top, h):
        d.line([(0, y), (strip.width, y)], fill=hx(bands[min(len(bands) - 1, (y - top) // 22)]))
    for _ in range(strip.width * 2 // 3):
        x, y = r.randrange(strip.width), r.randrange(top + 2, h)
        d.line([(x, y), (x + r.randrange(3, 10), y)], fill=hx(r.choice(glints)))


def tree(strip, x, y, q, cols, seed):
    r = random.Random(seed)
    w, h = int(q * 2.8), int(q * 2.6)
    s = Sp(w, h)
    dark, mid, lit, fleck = cols
    lumps = [(q * 1.4 + r.uniform(-1, 1) * q * .75, q * 1.3 + r.uniform(-1, .8) * q * .6, q * r.uniform(.32, .5)) for _ in range(12)]
    for a, b, k in lumps:
        s.ell(a, b, k, k, dark)
    for a, b, k in lumps:
        s.ell(a + k * .15, b - k * .2, k * .75, k * .7, mid, clip=[dark, mid])
    for a, b, k in lumps:
        s.ell(a + k * .3, b - k * .4, k * .45, k * .38, lit, clip=[mid, lit])
    for _ in range(int(q * 2)):
        a, b, k = r.choice(lumps)
        s.box(int(a + r.uniform(-.2, .8) * k), int(b - r.uniform(-.2, .9) * k), 1, 1, fleck, clip=[mid, lit])
    around(strip, s.bake(), x - q * 1.4, y - q * 1.3)


def fir(strip, x, foot, h, cols, snow=None):
    s = Sp(int(h * .7) + 4, h + 4)
    c = s.w / 2
    dark, mid = cols
    for i in range(4):
        y = h * (.02 + i * .2)
        half = h * (.1 + i * .075)
        s.poly([(c, y), (c + half, y + h * .3), (c + half * .4, y + h * .27), (c - half * .4, y + h * .29), (c - half, y + h * .3)], dark, False)
        s.poly([(c, y), (c + half, y + h * .3), (c + half * .4, y + h * .27), (c + 1, y + h * .2)], mid, False)
        if snow:
            s.poly([(c, y), (c + half * .7, y + h * .2), (c + half * .2, y + h * .16), (c - half * .3, y + h * .19), (c - half * .6, y + h * .2)], snow, False)
    s.box(c - 1.5, h * .9, 3, h * .1 + 4, '#5a4160')
    around(strip, s.bake(), x - c, foot - h)


def cypress(strip, x, foot, h, cols):
    s = Sp(16, h + 2)
    s.poly([(8, 0), (12, h * .4), (13, h * .75), (9, h), (6, h), (3, h * .75), (4, h * .4)], cols[0])
    s.poly([(8.6, 2), (11, h * .4), (11.6, h * .7), (8.6, h * .9)], cols[1], clip=[cols[0]])
    around(strip, s.bake(), x - 8, foot - h)


def pane(d, x, y, w, h, frame, lit, shade, r=None):
    """One window, with somebody at home or not."""
    d.rectangle([x - 1, y - 1, x + w, y + h], fill=hx(frame))
    if lit:
        rect(d, [x, y, x + w - 1, y + h - 1], lit[1]); rect(d, [x, y, x + w // 2, y + h // 3], lit[2]); rect(d, [x, y + h - 2, x + w - 1, y + h - 1], lit[0])
    else:
        rect(d, [x, y, x + w - 1, y + h - 1], shade[0]); d.line([(x + 1, y + h // 2), (x + w - 3, y + 1)], fill=hx(shade[1]))
    d.line([(x + w // 2, y), (x + w // 2, y + h - 1)], fill=hx(frame)); d.line([(x, y + h // 2), (x + w - 1, y + h // 2)], fill=hx(frame))


def house(w, h, wall, roof, seed, lit=('#f5ad62', '#ffd98a', '#fff3c0'), dim=('#5c5794', '#8a86c6'), snow=None, chance=.55):
    r = random.Random(seed)
    im = blank(w + 6, h + 18)
    d = ImageDraw.Draw(im)
    base, shade, light = wall
    rect(d, [3, 14, w + 2, h + 17], base); rect(d, [3, 14, 3 + w // 4, h + 17], shade); rect(d, [w + 1, 14, w + 2, h + 17], light)
    m, dk, lt = map(hx, roof)
    for i in range(12):
        inset = max(0, (11 - i) // 2)
        a, b = inset, w + 5 - inset
        d.line([(a, 3 + i), (b, 3 + i)], fill=m)
        for x in range(a, b + 1):
            if (x + (i // 3) * 2) % 4 == 0:
                d.point((x, 3 + i), fill=dk)
            if i % 3 == 0 and (x + (i // 3) * 2) % 4 in (1, 2):
                d.point((x, 3 + i), fill=lt)
        if snow and i < 7 + (i % 2):
            d.line([(a, 3 + i), (b, 3 + i)], fill=hx(snow[0] if i < 5 else snow[1]))
    if snow:
        for x in range(1, w + 5, 5):
            d.line([(x, 10), (x + r.randrange(2, 4), 10 + r.randrange(0, 4))], fill=hx(snow[0]))
    d.line([(0, 15), (w + 5, 15)], fill=dk)
    for y in range(20, h + 8, 17):
        for x in range(9, w - 6, 14):
            pane(d, x, y, 7, 10, light, lit if r.random() < chance else None, dim)
            if r.random() < .3 and not snow:
                rect(d, [x - 1, y + 10, x + 7, y + 11], roof[1])
                for q in range(x - 1, x + 8):
                    if r.random() < .75:
                        d.point((q, y + 9 - r.randrange(2)), fill=hx(r.choice(['#5f9a7c', '#f0637f', '#5f9a7c', '#ff9aa8'])))
    return im


def haze(strip, top, colour, first, last):
    """Evening air, thicker towards the ground, so that what is behind stays behind."""
    v = blank(*strip.size)
    d = ImageDraw.Draw(v)
    for y in range(top, strip.height):
        part = min(1, (y - top) / 130)
        d.line([(0, y), (strip.width, y)], fill=(*hx(colour), int(first + (last - first) * part)))
    a = strip.getchannel('A')
    v.putalpha(Image.fromarray(np.minimum(np.array(v.getchannel('A')), np.array(a))))
    strip.alpha_composite(v)


# ---- under its feet

def tiles(im, cols, rows=4):
    """Terracotta, or anything else that lies like it."""
    d = ImageDraw.Draw(im)
    w = im.width
    dk, m, l, hi, top, deep = cols
    for x in range(0, w, 9):
        rect(d, [x, 0, x + 8, 5], l); d.line([(x + 1, 0), (x + 7, 0)], fill=hx(top)); d.line([(x + 1, 1), (x + 6, 1)], fill=hx(hi)); d.line([(x + 8, 0), (x + 8, 5)], fill=hx(dk)); d.line([(x, 5), (x + 8, 5)], fill=hx(m))
    d.line([(0, 6), (w, 6)], fill=hx(deep))
    for r in range(rows):
        y = 7 + r * 8
        off = (r % 2) * 4
        for X in range(w):
            xx = (X - off) % 8
            for yy in range(8):
                col = m if xx == 1 else l if xx in (2, 3, 4, 5) else dk if xx in (0, 7) else m
                if xx in (3, 4) and yy < 6:
                    col = hi if r < 2 else l
                if yy == 7:
                    col = dk if xx in (0, 1, 6, 7) else m
                if yy == 0:
                    col = deep if xx in (0, 1, 6, 7) else m
                d.point((X, y + yy), fill=hx(col))


def gutter(im, cols, y=39):
    d = ImageDraw.Draw(im)
    rect(d, [0, y, im.width, y + 3], cols[1]); d.line([(0, y), (im.width, y)], fill=hx(cols[0])); d.line([(0, y + 3), (im.width, y + 3)], fill=hx(cols[2]))


def pattern(im, rows, key, top):
    t = put(None, rows, key)
    for y in range(top, im.height, t.height):
        for x in range(0, im.width, t.width):
            im.alpha_composite(t.crop((0, 0, min(t.width, im.width - x), min(t.height, im.height - y))), (x, y))


def under(im, colour=(70, 40, 100), y=EAVES):
    """The shadow of the roof on the wall."""
    v = blank(*im.size)
    d = ImageDraw.Draw(v)
    d.rectangle([0, y, im.width, y + 4], fill=(*colour, 120)); d.rectangle([0, y + 5, im.width, y + 9], fill=(*colour, 60))
    im.alpha_composite(v)


def shutters(frame, shut, glow, sill, plants=True, seed=3):
    im = blank(34, 42)
    d = ImageDraw.Draw(im)
    rect(d, [5, 0, 28, 34], frame); rect(d, [7, 2, 26, 32], glow[0]); rect(d, [7, 2, 26, 20], glow[1]); rect(d, [9, 3, 17, 13], glow[2])
    rect(d, [16, 2, 17, 32], frame); rect(d, [7, 14, 26, 15], frame)
    for x in (0, 29):
        rect(d, [x, 1, x + 4, 33], shut[1])
        for y in range(3, 33, 3):
            d.line([(x + 1, y), (x + 3, y)], fill=hx(shut[0])); d.line([(x + 1, y + 1), (x + 3, y + 1)], fill=hx(shut[2]))
    rect(d, [3, 35, 30, 38], sill[0]); d.line([(3, 35), (30, 35)], fill=hx(sill[1]))
    if plants:
        r = random.Random(seed)
        for _ in range(120):
            d.point((r.randrange(3, 31), r.randrange(28, 36)), fill=hx(r.choice(['#3f7f63', '#5fae6e', '#8fd07a', '#5fae6e', '#ff6f86', '#ffb3b8'])))
    return im


def rooftops():
    out = {'sky': sky([(0, '#3d3a78'), (30, '#4d4590'), (70, '#6f52a3'), (112, '#9a5fae'), (150, '#c96fa8'), (184, '#ec8596'), (214, '#fba584'), (240, '#ffc58a'), (262, '#ffe0a6')]),
           'stars': stars(270, 130, ['#fff0d8', '#c9b8f2', '#9d8bd0'], 44, 3), 'sun': disc(27, '#ffeec0', '#fff8dc')}
    cl = ('#8a62ae', '#c57fb4', '#f5a7ad', '#ffdcc0')
    out['cloud_1'], out['cloud_2'], out['cloud_3'] = cloud(150, 84, 4, cl), cloud(120, 60, 9, cl), cloud(70, 28, 2, ('#7a5aa8', '#a56fb2', '#d98cb0', '#f5b4b8'))
    far = blank(STRIP, FAR_H)
    hills(far, 26, 34, '#a867a6', 5, 2); hills(far, 36, 26, '#8f5a9e', 8, 3)
    water(far, 58, ['#e58f97', '#c77ba4', '#9f6bab', '#7d62a8'], ['#ffc58a', '#ffe0a6', '#b985bd', '#9a78bd', '#9a78bd'], 4)
    boat = put(None, ['   L   ', '  LL   ', ' LLL   ', ' LLLK  ', 'LLLLK  ', '    K  ', 'DDDDDDD', ' DDDDD '], {'L': '#fff0dc', 'K': '#6d3f74', 'D': '#7b3f6b'})
    for x, y in ((90, 60), (330, 66), (450, 58)):
        around(far, boat, x, y)
    around(far, put(None, [' RR ', ' YY ', 'RWWR', ' WW ', ' RR ', ' WW ', ' WW ', ' RR ', ' WW ', ' WW '], {'R': '#c2506f', 'W': '#ffe6cf', 'Y': '#fff8c8'}), 230, 24)
    out['far'] = far
    walls = [('#c98fb0', '#a8749f', '#e2abbd'), ('#d9a08f', '#b47f8c', '#efbfa0'), ('#8d86c4', '#746caf', '#a9a3d8'), ('#d7b2a4', '#b18c9c', '#ecd0b6'), ('#7fa3bf', '#6684a9', '#9fc2cc')]
    town = blank(STRIP, TOWN_H)
    r = random.Random(12)
    x = 0
    while x < STRIP - 20:
        w = r.choice([34, 40, 44, 52])
        around(town, house(min(w, STRIP - x), 390, r.choice(walls), ('#b4526b', '#8d3f66', '#d3716f'), x + 9), x, r.randrange(4, 46)); x += w
    haze(town, 0, '#ec96aa', 40, 120)
    green = ('#7f6f9a', '#8f92a4', '#a9b7a4', '#ffd79a')
    for i in range(11):
        tree(town, r.randrange(STRIP), r.randrange(110, 190), r.randrange(14, 24), green, i)
    out['town'] = town
    roofs = []
    for n in range(3):
        im = blank(ROOF_W, ROOF_H)
        tiles(im, ('#7c2f4e', '#b8494f', '#dc6b4f', '#ffa566', '#ffd08a', '#5e2347'))
        d = ImageDraw.Draw(im)
        if n == 0:
            rect(d, [0, EAVES, ROOF_W, ROOF_H], '#f1ddcb')
            pattern(im, ['BBBBBBBB', 'BWWbbWWB', 'BWbWWbWB', 'BbWYYWbB', 'BbWYYWbB', 'BWbWWbWB', 'BWWbbWWB', 'BBBBBBBB'], {'B': '#5b7fc0', 'W': '#e9ecf2', 'b': '#86a8da', 'Y': '#f3bf5e'}, EAVES + 16)
            rect(d, [0, EAVES + 12, ROOF_W, EAVES + 15], '#d9a24f'); d.line([(0, EAVES + 12), (ROOF_W, EAVES + 12)], fill=hx('#ffd98a'))
        else:
            wall, shade, light = (('#f0b672', '#dc9560', '#ffd79a'), ('#eeb0a4', '#d98d92', '#ffd2bd'))[n - 1]
            rect(d, [0, EAVES, ROOF_W, ROOF_H], wall)
            r = random.Random(n)
            for _ in range(34):
                a, b = r.randrange(ROOF_W), r.randrange(EAVES + 12, ROOF_H)
                d.line([(a, b), (min(ROOF_W - 1, a + r.randrange(3, 9)), b)], fill=hx(r.choice([shade, light])))
            for b in range(EAVES + 150, ROOF_H, 6):
                for a in range((b // 6 % 2) * 6, ROOF_W, 12):
                    d.rectangle([a, b, a + 10, b + 4], outline=hx(shade))
            rect(d, [0, EAVES + 60, ROOF_W, EAVES + 61], '#fff0dc')
        shut = (('#2d6677', '#3f8c86', '#63b8a0'), ('#3b5a9a', '#5b7fc0', '#8fb0ea'), ('#7a4f86', '#9a6fae', '#c7a0d8'))[n]
        for i, a in enumerate((20, 92)):
            im.alpha_composite(shutters('#fff3df', shut, ('#f7a758', '#ffd27a', '#fff0b4'), ('#b8494f', '#ffa566'), seed=n * 2 + i), (a, EAVES + 22))
            im.alpha_composite(shutters('#fff3df', shut, ('#f7a758', '#ffd27a', '#fff0b4'), ('#b8494f', '#ffa566'), seed=n * 2 + i + 9), (a, EAVES + 100))
        gutter(im, ('#cfe3dc', '#6e8fa8', '#46587f')); under(im)
        roofs.append(im)
    out['roofs'] = roofs
    return out


def gardens():
    out = {'sky': sky([(0, '#4f9fd6'), (60, '#6cb8e2'), (120, '#8fd0ea'), (170, '#b3e2ea'), (215, '#d6eedd'), (250, '#fbf0c4'), (275, '#ffe2a8')]),
           'stars': None, 'sun': disc(22, '#fff3bf', '#fffdf0')}
    cl = ('#a9c9e8', '#d5e6f4', '#f6fafc', '#ffffff')
    out['cloud_1'], out['cloud_2'], out['cloud_3'] = cloud(160, 78, 14, cl), cloud(112, 54, 19, cl), cloud(74, 30, 22, cl)
    far = blank(STRIP, FAR_H)
    hills(far, 20, 46, '#a9d3c4', 3, 2); hills(far, 40, 40, '#8cc3a0', 7, 3)
    r = random.Random(4)
    for i in range(26):
        x = r.randrange(STRIP); cypress(far, x, 78 + r.randrange(10), r.randrange(14, 26), ('#5f9f86', '#7dbb98'))
    mill = put(None, ['   W    W  ', '    W  W   ', '     WW    ', '    RRRR   ', '   WRRRRW  ', '  W WWWW W ', '    WWWS   ', '    WKWS   ', '    WWWS   ', '   WWWWSS  ', '   WWKWSS  ', '   WWWWSS  '], {'W': '#fff8ea', 'S': '#d5d8dc', 'R': '#e08a6a', 'K': '#7a8fa8'})
    around(far, mill, 150, 34); around(far, mill, 420, 30)
    hills(far, 66, 26, '#79b689', 9, 4)
    d = ImageDraw.Draw(far)
    for y in range(92, FAR_H, 5):
        for x in range(0, STRIP):
            if (x // 3 + y) % 4 == 0:
                d.point((x, y + (x // 9) % 3), fill=hx('#93c994'))
    out['far'] = far
    town = blank(STRIP, TOWN_H)
    r = random.Random(23)
    walls = [('#f3e2c2', '#d9c3b0', '#fff6de'), ('#e9c7b2', '#cfa6a2', '#fbe2cc'), ('#cfe0dc', '#b0c6cc', '#eaf4ee')]
    for x, y in ((14, 40), (128, 56), (210, 34), (330, 48), (440, 40)):
        around(town, house(r.choice([52, 58, 66]), 380, r.choice(walls), ('#d98a6a', '#b5695e', '#efab84'), x, lit=('#e3f2f4', '#c9e6f0', '#ffffff'), dim=('#8fb6cc', '#cfe8f0')), x, y)
    hills(town, 92, 22, '#7fbb84', 31, 4)
    for i in range(16):
        tree(town, r.randrange(STRIP), r.randrange(84, 130), r.randrange(14, 24), r.choice([('#5f9f7c', '#7dba86', '#a5d594', '#f6f3b8'), ('#c78aa8', '#e6a9be', '#fbd0d8', '#fff4f0')]), i + 40)
    hills(town, 142, 16, '#6aa878', 17, 5)
    d = ImageDraw.Draw(town)
    for _ in range(900):
        x, y = r.randrange(STRIP), r.randrange(160, TOWN_H)
        if town.getpixel((x, y))[:3] == hx('#6aa878'):
            d.point((x, y), fill=hx(r.choice(['#8cc78c', '#8cc78c', '#fff3c9', '#ffb3b8', '#5b9a70'])))
    haze(town, 0, '#e9f6e4', 60, 100)
    out['town'] = town
    roofs = []
    for n in range(3):
        im = blank(ROOF_W, ROOF_H)
        d = ImageDraw.Draw(im)
        r = random.Random(n + 60)
        stone = (('#d8b48e', '#b98f78', '#f0d3a8'), ('#c9b9b0', '#a5949a', '#e6dacb'), ('#cf9a7c', '#a9706a', '#ecc09a'))[n]
        rect(d, [0, 30, ROOF_W, ROOF_H], stone[1])
        for b in range(40, ROOF_H, 11):
            a = -(b // 11 % 2) * 9
            while a < ROOF_W:
                w = 18
                rect(d, [a + 1, b + 1, a + w - 1, b + 9], stone[0]); d.line([(a + 1, b + 1), (a + w - 2, b + 1)], fill=hx(stone[2]))
                if (a // 18 + b) % 3 == 0:
                    rect(d, [a + 4, b + 4, a + 9, b + 6], stone[2])
                a += w
        s = Sp(ROOF_W, 60)     # the hedge that grows over the top of it
        g = ('#2f7a5c', '#48a068', '#7ccb74')
        s.box(0, 3, ROOF_W, 30, g[0]); s.box(0, 1, ROOF_W, 6, g[1])
        for a in range(0, ROOF_W + 1, 12):
            s.ell(a, 32, 7, 6 + (a // 12 % 3) * 2, g[0])
        for _ in range(70):
            a, b, q = r.uniform(4, ROOF_W - 4), r.uniform(7, 32), r.uniform(2, 3.6)
            s.ell(a, b, q, q * .8, g[1], clip=[g[0], g[1]]); s.ell(a + .7, b - .8, q * .5, q * .4, g[2], clip=[g[1]])
        s.box(0, 0, ROOF_W, 1.6, '#b6ea8f')
        im.alpha_composite(s.bake())
        for _ in range(26):
            a, b = r.randrange(2, ROOF_W - 3), r.randrange(8, 36)
            c = r.choice(('#ffffff', '#ff9ab4', '#ffd34f', '#c9a6ff'))
            for k, j in ((0, -1), (-1, 0), (1, 0), (0, 1)):
                d.point((a + k, b + j), fill=hx(c))
            d.point((a, b), fill=hx('#ffb52e'))
        for a in range(8, ROOF_W, 24):     # ivy
            b = 36
            for _ in range(r.randrange(14, 46)):
                d.rectangle([a, b, a + 1, b + 1], fill=hx(r.choice(g))); b += 1; a = min(ROOF_W - 2, max(0, a + r.choice((-1, 0, 0, 1))))
        if n != 1:
            im.alpha_composite(shutters('#fff8ea', ('#3f7f63', '#5fae6e', '#9fdc8a'), ('#8fc3d8', '#bfe6ee', '#f2ffff'), ('#8a5a4a', '#c98a5c'), seed=n), (56, 74))
        roofs.append(im)
    out['roofs'] = roofs
    return out


def market():
    out = {'sky': sky([(0, '#141638'), (60, '#1c1d4c'), (120, '#2a2662'), (170, '#3e2f78'), (215, '#5c3b88'), (250, '#84498f'), (280, '#b05a8c')]),
           'stars': stars(270, 220, ['#fff6d8', '#b9c0ff', '#7f86cf'], 110, 6), 'sun': disc(23, '#e6e0c8', '#fffbe6', [(-.3, -.2, .18), (.25, .3, .24), (.3, -.35, .1)])}
    cl = ('#2b2a66', '#3b3680', '#514a98', '#7466b4')
    out['cloud_1'], out['cloud_2'], out['cloud_3'] = cloud(150, 48, 5, cl), cloud(110, 38, 8, cl), cloud(80, 26, 2, cl)
    far = blank(STRIP, FAR_H)
    r = random.Random(9)
    d = ImageDraw.Draw(far)
    x = 0
    while x < STRIP:
        w, h = r.randrange(16, 34), r.randrange(20, 74)
        rect(d, [x, 90 - h, x + w, FAR_H], '#3b2c72')
        if r.random() < .4:
            d.polygon([(x - 1, 90 - h), (x + w + 1, 90 - h), (x + w // 2, 76 - h)], fill=hx('#3b2c72'))
        for a in range(x + 3, x + w - 3, 5):
            for b in range(94 - h, 150, 7):
                if r.random() < .3:
                    rect(d, [a, b, a + 1, b + 2], r.choice(['#ffb35c', '#ffe08a', '#c96fa8']))
        x += w
    out['far'] = far
    town = blank(STRIP, TOWN_H)
    walls = [('#5a3f80', '#46306a', '#74559a'), ('#6b3f72', '#52305e', '#88558c'), ('#41467f', '#333869', '#5a60a0')]
    x = 0
    while x < STRIP - 20:
        w = r.choice([38, 46, 54])
        around(town, house(min(w, STRIP - x), 390, r.choice(walls), ('#8a3f6e', '#5f2b58', '#b05a80'), x + 2, lit=('#ff8f4a', '#ffc25c', '#fff0a8'), dim=('#2b2a5c', '#4a4a88'), chance=.7), x, r.randrange(6, 56)); x += w
    haze(town, 0, '#3a2a70', 50, 130)
    d = ImageDraw.Draw(town)
    for k, y in enumerate((62, 96, 138)):      # strings of lanterns
        for x in range(STRIP):
            d.point((x, int(y + 9 * abs(math.sin(x / 90 * math.pi + k)))), fill=hx('#241a4a'))
        for x in range(8 + k * 7, STRIP, 26):
            b = int(y + 9 * abs(math.sin(x / 90 * math.pi + k)))
            c = (('#ff6f5c', '#ffb08a'), ('#ffc04a', '#fff0a8'), ('#5fd0c0', '#c9fff0'))[(x // 26 + k) % 3]
            glow = blank(24, 24); gd = ImageDraw.Draw(glow)
            for q, al in ((11, 22), (8, 34)):
                gd.ellipse([12 - q, 12 - q, 12 + q, 12 + q], fill=(*hx(c[0]), al))
            around(town, glow, x - 12, b - 7)
            rect(d, [x - 3, b + 2, x + 3, b + 8], c[0]); rect(d, [x - 2, b + 1, x + 2, b + 9], c[0]); rect(d, [x - 1, b + 3, x + 1, b + 7], c[1]); d.point((x, b + 10), fill=hx('#241a4a'))
    out['town'] = town
    roofs = []
    for n in range(3):
        im = blank(ROOF_W, ROOF_H)
        tiles(im, (('#1d3f5c', '#2a6478', '#35878c', '#62b8a8', '#b6f0d0', '#142a48'), ('#3f2a66', '#5c3f8c', '#7a58b0', '#a884dc', '#e0c4ff', '#2a1a4c'), ('#5c2440', '#8a3450', '#b04a5a', '#e07a6a', '#ffc49a', '#40162f'))[n])
        d = ImageDraw.Draw(im)
        wall = (('#4a3355', '#3a2646', '#61466c'), ('#3d3a66', '#2f2c54', '#544f84'), ('#57384a', '#442a3c', '#714c5e'))[n]
        rect(d, [0, EAVES, ROOF_W, ROOF_H], wall[0])
        for a in range(0, ROOF_W, 8):
            d.line([(a, EAVES), (a, ROOF_H)], fill=hx(wall[1])); d.line([(a + 1, EAVES), (a + 1, ROOF_H)], fill=hx(wall[2]))
        for a in (10, 82):
            glow = blank(68, 74); gd = ImageDraw.Draw(glow)
            for q, al in ((0, 26), (5, 30), (9, 34)):
                gd.rounded_rectangle([q, q, 67 - q, 73 - q], 12, fill=(255, 170, 90, al))
            im.alpha_composite(glow, (a - 7, EAVES + 12))
            rect(d, [a, EAVES + 20, a + 52, EAVES + 66], '#2a1a3c'); rect(d, [a + 2, EAVES + 22, a + 50, EAVES + 64], '#ffb35c'); rect(d, [a + 2, EAVES + 22, a + 50, EAVES + 42], '#ffd98a')
            for k in range(a + 13, a + 50, 13):
                rect(d, [k, EAVES + 22, k + 1, EAVES + 64], '#6b3b32')
            rect(d, [a + 2, EAVES + 50, a + 50, EAVES + 51], '#6b3b32')
            for k in range(3):    # what is for sale
                rect(d, [a + 6 + k * 14, EAVES + 54, a + 13 + k * 14, EAVES + 63], ('#c8385f', '#3f8c86', '#7a58b0')[k]); rect(d, [a + 7 + k * 14, EAVES + 52, a + 12 + k * 14, EAVES + 54], '#fff0dc')
            for k in range(0, 54, 6):
                rect(d, [a - 1 + k, EAVES + 16, a + 4 + k, EAVES + 26], ('#e0415c', '#fff0dc')[k // 6 % 2]); rect(d, [a + k, EAVES + 27, a + 3 + k, EAVES + 27], ('#e0415c', '#fff0dc')[k // 6 % 2])
            rect(d, [a + 4, EAVES + 96, a + 48, EAVES + 140], '#2a1a3c'); rect(d, [a + 6, EAVES + 98, a + 46, EAVES + 138], '#ff9f5c'); rect(d, [a + 25, EAVES + 98, a + 26, EAVES + 138], '#6b3b32')
        gutter(im, ('#ffd98a', '#c9822e', '#5a2a3c')); under(im, (20, 10, 50))
        for a in range(6, ROOF_W, 24):     # lanterns under the eaves
            c = ('#ff6f5c', '#ffb08a') if a // 24 % 2 else ('#ffc04a', '#fff0a8')
            rect(d, [a, 43, a, 45], '#241a4a'); rect(d, [a - 3, 47, a + 3, 53], c[0]); rect(d, [a - 2, 46, a + 2, 54], c[0]); rect(d, [a - 1, 48, a + 1, 52], c[1])
        roofs.append(im)
    out['roofs'] = roofs
    return out


def harbour():
    out = {'sky': sky([(0, '#2f6f8f'), (60, '#3f8a9f'), (115, '#5fa8ac'), (165, '#8fc3b4'), (205, '#c3d8b4'), (238, '#f2dfae'), (265, '#ffc98f')]),
           'stars': None, 'sun': disc(20, '#ffe9b4', '#fff9e0')}
    cl = ('#5f9aa8', '#86b8b8', '#b9d8c8', '#eaf0d8')
    out['cloud_1'], out['cloud_2'], out['cloud_3'] = cloud(170, 50, 5, cl), cloud(120, 38, 11, cl), cloud(80, 24, 2, cl)
    far = blank(STRIP, FAR_H)
    hills(far, 40, 22, '#86b0a8', 2, 2)
    water(far, 64, ['#e3c79c', '#a9c0a8', '#7fb0b0', '#5f97a6'], ['#fff0c4', '#ffd9a0', '#9fcac0', '#4f8aa0'], 8)
    def ship(w, hull, boxes):
        im = blank(w, 34); d = ImageDraw.Draw(im); d.polygon([(0, 22), (w - 1, 22), (w - 7, 33), (6, 33)], fill=hx(hull)); d.line([(0, 22), (w - 1, 22)], fill=hx('#fff0dc')); d.line([(5, 31), (w - 7, 31)], fill=hx('#c2506f'))
        q = random.Random(w)
        for x in range(8, w - 22, 9):
            for y in range(q.randrange(1, 4)):
                rect(d, [x, 18 - y * 4, x + 7, 21 - y * 4], q.choice(boxes)); d.line([(x, 18 - y * 4), (x + 7, 18 - y * 4)], fill=hx('#f6dcb4'))
        rect(d, [w - 18, 8, w - 9, 21], '#fff6e6'); rect(d, [w - 16, 10, w - 11, 11], '#3f6f86'); rect(d, [w - 14, 2, w - 11, 8], '#e08a6a')
        return im
    around(far, ship(96, '#3f6f86', ['#c98a78', '#8fb0a0', '#d9b07a']), 60, 46); around(far, ship(70, '#7a5a72', ['#8fb0a0', '#d9b07a']), 330, 42)
    out['far'] = far
    town = blank(STRIP, TOWN_H)
    r = random.Random(3)
    def crane(h, colour, shade):
        s = Sp(120, h)
        for a in (34, 58):
            s.box(a, 20, 3, h, colour)
        for y in range(24, h, 22):
            s.line([(35, y), (59, y + 22)], 1.4, shade, False); s.line([(59, y), (35, y + 22)], 1.4, shade, False)
        s.box(4, 16, 112, 4, colour); s.box(4, 19, 112, 1.4, shade); s.poly([(46, 0), (49, 0), (62, 16), (32, 16)], colour, False); s.line([(47, 1), (112, 16)], 1.2, shade, False); s.line([(47, 1), (8, 16)], 1.2, shade, False)
        s.box(50, 20, 12, 9, '#fff0dc'); s.box(52, 22, 8, 4, '#4f8aa0'); s.box(96, 20, 1.2, 40, shade); s.box(92, 60, 10, 3, shade); s.box(8, 20, 14, 9, shade)
        return s.bake()
    for x, y, c in ((20, 6, ('#e0935a', '#b86a50')), (210, 24, ('#d9675c', '#a8485a')), (390, 2, ('#e0935a', '#b86a50'))):
        around(town, crane(300, *c), x, y)
    x = 0
    colours = [('#c96a5c', '#a04c54', '#e89478'), ('#4f8f9c', '#3a7088', '#7fbab8'), ('#d9a05a', '#b27a50', '#f4c884'), ('#6f7fa8', '#566490', '#98a8c8')]
    while x < STRIP - 10:
        for level in range(r.randrange(2, 5)):
            c = r.choice(colours); im = blank(50, 22); d = ImageDraw.Draw(im)
            rect(d, [0, 0, 49, 21], c[0]); d.line([(0, 0), (49, 0)], fill=hx(c[2])); d.line([(0, 21), (49, 21)], fill=hx(c[1]))
            for a in range(3, 49, 4):
                d.line([(a, 2), (a, 19)], fill=hx(c[1])); d.line([(a + 1, 2), (a + 1, 19)], fill=hx(c[2]))
            around(town, im, x + r.randrange(-2, 3), 176 - level * 22)
        x += 54
    d = ImageDraw.Draw(town)
    rect(d, [0, 198, STRIP, TOWN_H], '#5f97a6')
    for y in range(198, TOWN_H, 3):
        for x in range((y * 7) % 23, STRIP, 23):
            d.line([(x, y), (x + r.randrange(4, 12), y)], fill=hx(r.choice(['#7fb0b0', '#4f8aa0', '#9fcac0'])))
    haze(town, 0, '#cfe3cf', 60, 90)
    out['town'] = town
    roofs = []
    for n in range(3):
        im = blank(ROOF_W, ROOF_H)
        d = ImageDraw.Draw(im)
        c = (('#8a3f4c', '#b0565a', '#d97a68', '#ffb890'), ('#2f5f74', '#40808f', '#5fa6a8', '#b0e6d4'), ('#5a5a80', '#7878a0', '#9c9cc0', '#dcdcf2'))[n]
        for a in range(ROOF_W):       # corrugated iron
            k = a % 6
            d.line([(a, 3), (a, 38)], fill=hx(c[0] if k == 0 else c[1] if k in (1, 5) else c[2] if k in (2, 4) else c[3]))
        for a, b, q, e in ((20, 14, 30, 8), (76, 22, 22, 10), (110, 10, 18, 7)):    # rust
            for y in range(b, b + e):
                for z in range(a, a + q):
                    if (z * 7 + y * 13) % 5 < 2:
                        d.point((z, y), fill=hx('#c9703c'))
        rect(d, [0, 0, ROOF_W, 3], c[2]); d.line([(0, 0), (ROOF_W, 0)], fill=hx('#fff6e0')); d.line([(0, 4), (ROOF_W, 4)], fill=hx(c[0])); rect(d, [0, 21, ROOF_W, 22], c[0])
        brick = (('#b56a54', '#94504c', '#cf8868'), ('#8f8a8c', '#74707c', '#aca8a4'), ('#a8604f', '#884848', '#c47e62'))[n]
        rect(d, [0, EAVES, ROOF_W, ROOF_H], brick[1])
        for b in range(EAVES, ROOF_H, 5):
            for a in range(-(b // 5 % 2) * 5, ROOF_W, 10):
                rect(d, [a, b, a + 8, b + 3], brick[2] if (a * 3 + b * 7) % 11 == 0 else brick[0])
        for a in (16, 88):
            rect(d, [a - 2, EAVES + 20, a + 41, EAVES + 58], '#d9cfc0'); rect(d, [a, EAVES + 22, a + 39, EAVES + 56], '#2f5f74'); rect(d, [a, EAVES + 22, a + 39, EAVES + 34], '#7fc0c4')
            for k in range(a + 9, a + 39, 10):
                rect(d, [k, EAVES + 22, k, EAVES + 56], '#d9cfc0')
            rect(d, [a, EAVES + 39, a + 39, EAVES + 39], '#d9cfc0'); rect(d, [a - 3, EAVES + 58, a + 42, EAVES + 60], '#fff0dc')
            rect(d, [a, EAVES + 94, a + 39, ROOF_H], c[1])
            for y in range(EAVES + 97, ROOF_H, 6):
                rect(d, [a, y, a + 39, y], c[0]); rect(d, [a, y + 1, a + 39, y + 1], c[2])
        gutter(im, ('#fff0dc', '#b0a8a0', '#5f5a6c')); under(im, (40, 40, 70))
        roofs.append(im)
    out['roofs'] = roofs
    return out


def snow():
    out = {'sky': sky([(0, '#5a5fa8'), (60, '#7479bf'), (115, '#9497d2'), (165, '#b8b0df'), (205, '#dcc2e2'), (238, '#f7d2da'), (268, '#ffe6d2')]),
           'stars': stars(270, 110, ['#ffffff', '#d5d8ff', '#a9aee6'], 26, 9), 'sun': disc(20, '#fff0e0', '#fffdf6')}
    cl = ('#9a9ad0', '#bcb8e2', '#dcd4f0', '#fff6fa')
    out['cloud_1'], out['cloud_2'], out['cloud_3'] = cloud(150, 60, 3, cl), cloud(120, 46, 13, cl), cloud(76, 28, 2, cl)
    far = blank(STRIP, FAR_H)
    d = ImageDraw.Draw(far)
    for k, (peak, colour, lit, cap) in enumerate(((0, '#a8a3d4', '#bcb6e0', '#f6f2ff'), (22, '#8f8cc6', '#a5a0d4', '#ffffff'))):
        r = random.Random(k + 5)
        for x in range(-20, STRIP + 20, 58):
            c, h, w = x + r.randrange(20), peak + r.randrange(18), r.randrange(44, 64)
            for shift in (-STRIP, 0, STRIP):
                a = c + shift
                d.polygon([(a, h), (a + w, 110), (a - w, 110)], fill=hx(colour)); d.polygon([(a, h), (a + w, 110), (a + 6, 110), (a - 4, h + 40)], fill=hx(lit))
                d.polygon([(a, h), (a + 15, h + 25), (a + 7, h + 21), (a + 2, h + 30), (a - 5, h + 22), (a - 13, h + 27)], fill=hx(cap))
    hills(far, 84, 14, '#d6d2ee', 6, 3)
    for i in range(44):
        x = random.Random(i).randrange(STRIP); fir(far, x, 104 + i % 9, 16 + i % 8, ('#7a7fb4', '#8f94c4'), '#e9e6fa')
    out['far'] = far
    town = blank(STRIP, TOWN_H)
    r = random.Random(8)
    walls = [('#a8788c', '#8a5f7c', '#c498a0'), ('#8c86b4', '#726c9e', '#aaa4cc'), ('#b89a94', '#988088', '#d4bab0')]
    for x, y in ((6, 34), (86, 58), (166, 40), (262, 30), (346, 60), (430, 42)):
        around(town, house(r.choice([50, 58, 64]), 380, r.choice(walls), ('#8a5f7c', '#6b4668', '#a87a90'), x, snow=('#ffffff', '#d5d8f4'), chance=.75), x, y)
    haze(town, 0, '#d8d2f0', 40, 90)
    hills(town, 128, 18, '#e4e2f6', 14, 4)
    for i in range(15):
        fir(town, r.randrange(STRIP), 142 + r.randrange(30), r.randrange(44, 74), ('#5a6a94', '#7484aa'), '#f6f6ff')
    hills(town, 158, 14, '#d2d2ee', 15, 5)
    haze(town, 150, '#c4c2e6', 0, 130)
    out['town'] = town
    roofs = []
    for n in range(4):
        im = blank(ROOF_W, ROOF_H)
        d = ImageDraw.Draw(im)
        if n < 3:
            tiles(im, (('#4c3a66', '#6b5284', '#8a6ca0', '#a88cbc', '#d0b8dc', '#36264c'), ('#6b3548', '#8f4a58', '#b0646a', '#cc8480', '#ecb0a4', '#4c2236'), ('#3a4c74', '#4f6890', '#6c88ac', '#90acc8', '#c0d8e8', '#283458'))[n])
        else:       # ice, from end to end
            rect(d, [0, 0, ROOF_W, 38], '#5fb4e0')
            for a in range(ROOF_W):
                for b in range(38):
                    k = (a + b * 2) % 48
                    if k < 9 or k in (13, 14):
                        d.point((a, b), fill=hx('#a9e6f8'))
            rect(d, [0, 0, ROOF_W, 4], '#dffaff'); d.line([(0, 0), (ROOF_W, 0)], fill=hx('#ffffff')); d.line([(0, 5), (ROOF_W, 5)], fill=hx('#3f8ec4'))
            for a in range(10, ROOF_W, 36):
                for k, j in ((0, 0), (1, 0), (-1, 0), (0, 1), (0, -1), (2, 0), (-2, 0), (0, 2), (0, -2)):
                    d.point((a + k, 18 + j + a % 3 * 4), fill=hx('#ffffff'))
        wood = (('#8a5a5c', '#6b4450', '#aa7a70'), ('#6c6a9a', '#54527e', '#8c8ab4'), ('#9c7a6c', '#7a5c5c', '#bc9c88'), ('#6c6a9a', '#54527e', '#8c8ab4'))[n]
        rect(d, [0, EAVES, ROOF_W, ROOF_H], wood[0])
        for b in range(EAVES, ROOF_H, 7):
            d.line([(0, b), (ROOF_W, b)], fill=hx(wood[1])); d.line([(0, b + 1), (ROOF_W, b + 1)], fill=hx(wood[2]))
        for i, a in enumerate((20, 92)):
            w = shutters('#fff6f0', (('#7a3448', '#a84a5c', '#d0747c'), ('#3b4a7a', '#5866a0', '#8894cc'), ('#3a6a64', '#54908a', '#86c0b0'), ('#3b4a7a', '#5866a0', '#8894cc'))[n], ('#ff9f4a', '#ffc86a', '#fff2b8'), ('#f4f4ff', '#ffffff'), plants=False)
            wd = ImageDraw.Draw(w)
            for q in range(4, 30):
                wd.line([(q, 34 - (q * 5 % 3)), (q, 36)], fill=hx('#ffffff'))
            im.alpha_composite(w, (a, EAVES + 22)); im.alpha_composite(w, (a, EAVES + 100))
        gutter(im, ('#e8ecff', '#a8acd4', '#666a9a')); under(im, (50, 40, 100))
        if n < 3:        # deep snow on top of the tiles
            s = Sp(ROOF_W, 40)
            s.box(0, 0, ROOF_W, 9, '#cdd2f2')
            for a in range(0, ROOF_W + 1, 12):
                s.ell(a, 9, 7.5, 4 + (a // 12 % 3) * 2.4, '#cdd2f2')
            s.box(0, 0, ROOF_W, 6, '#f2f4ff')
            for a in range(6, ROOF_W + 1, 12):
                s.ell(a, 6, 6.6, 2.4 + (a // 12 % 2) * 1.6, '#f2f4ff')
            s.box(0, 0, ROOF_W, 2, '#ffffff')
            im.alpha_composite(s.bake())
        for a in range(3, ROOF_W, 7):      # icicles
            for b in range(3 + (a * 5) % 8):
                d.point((a, 43 + b), fill=hx('#dff4ff')); 
                if b < 4:
                    d.point((a + 1, 43 + b), fill=hx('#9fc8ec'))
        roofs.append(im)
    out['roofs'] = roofs
    return out


PLACES = {'rooftops': rooftops, 'gardens': gardens, 'market': market, 'harbour': harbour, 'snow': snow}
