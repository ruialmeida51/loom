"""Button Box: Aunt Odile's sewing box, everything in it and everything that got in.

One pixel is 1.3 of the board, which makes a place for a button 40 pixels wide."""
import colorsys
import math
from pathlib import Path

import numpy as np
from PIL import Image, ImageDraw
from scipy.ndimage import binary_dilation, distance_transform_edt, gaussian_filter

import paths
from belongings import INK, box, f, o, p, r, round_, s
from laundry import hexes, middle
from storm import trimmed

HERE = Path(__file__).resolve().parent
OLD = {**paths.read(HERE / 'drawings/guests.txt'), **paths.read(HERE / 'drawings/cast.txt'), **paths.read(HERE / 'drawings/box.txt')}
TILE = 40
COLUMNS, ROWS = 7, 8
EDGE = 7
SPAN = 49
KINDS = ('coral', 'mustard', 'sky', 'leaf', 'plum', 'cream')
LININGS = {'sewing': '5C4B70', 'boo': '33304F', 'zoo': '3F7A66', 'arcade': '23395D', 'unexplained': '2F4A45'}
# What is woven into the lining, five pixels wide.
WOVEN = {
    'sewing': ('..#..', '.###.', '##.##', '.###.', '..#..'), 'boo': ('.###.', '#.#.#', '#####', '#####', '#.#.#'),
    'zoo': ('#.#.#', '.....', '.###.', '#####', '.#.#.'), 'arcade': ('.#.#.', '#####', '#.#.#', '#####', '#...#'),
    'unexplained': ('.###.', '#...#', '#.#.#', '#...#', '.###.'),
}


def turned(rows, degrees):
    """The same drawing the other way up, so that its pixels stay square."""
    c, n = math.cos(math.radians(degrees)), math.sin(math.radians(degrees))
    out = []
    for row in rows:
        path = paths.shape(row)[3]
        text = ''.join('M' + 'L'.join(f'{x * c - y * n:.2f} {x * n + y * c:.2f}' for x, y in points) + ('Z' if closed else '')
                       for points, closed in paths.lines(path))
        out.append(row[:len(row) - len(path)] + text)
    return out


def piece(rows, size=TILE, span=SPAN):
    return paths.pixels(rows, size, span)


def toned(c, by):
    return tuple(max(0, min(255, round(x * by))) for x in c)


def grain(wide, high, base, seed):
    """Wood that runs across, in four browns."""
    dice = np.random.default_rng(seed)
    a = np.zeros((high, wide, 4), np.uint8)
    a[..., 3] = 255
    rows = np.cumsum(dice.normal(0, .5, high))
    for y in range(high):
        wave = np.sin((y + 2.4 * np.sin(np.arange(wide) / 23 + rows[y] * .2)) * .85)
        level = np.where(wave > .82, .86, np.where(wave < -.86, 1.1, 1.0))
        a[y, :, :3] = np.clip(np.array(hexes(base)) * level[:, None], 0, 255)
    return Image.fromarray(a)


def frame():
    """The drawer with nothing in it: a wooden edge with brass corners, and what is under the places."""
    wide, high = COLUMNS * TILE + 2 * EDGE, ROWS * TILE + 2 * EDGE
    im = grain(wide, high, 'B9773F', 3)
    draw = ImageDraw.Draw(im)
    for inset, tone in ((0, INK), (1, 'E0A868'), (EDGE - 1, '5E3420')):
        draw.rectangle([inset, inset, wide - 1 - inset, high - 1 - inset], outline='#' + tone)
    draw.line([1, high - 2, wide - 2, high - 2], fill='#8a5228')
    draw.line([wide - 2, 1, wide - 2, high - 2], fill='#8a5228')
    for x, y in ((0, 0), (wide - 1, 0), (0, high - 1), (wide - 1, high - 1)):
        a, b = (1 if x == 0 else -1), (1 if y == 0 else -1)
        for u in range(14):
            for v in range(14 - u):
                if (u < EDGE or v < EDGE) and u + v > 1:
                    edge = u + v in (2, 13) or u == 0 or v == 0
                    im.putpixel((x + a * u, y + b * v), (*hexes('2A1B2E' if edge else 'F4CE6A' if u + v < 8 else 'D9A43C'), 255))
        im.putpixel((x + a * 4, y + b * 4), (*hexes('8A5A1C'), 255))
        for u, v in ((0, 0), (1, 0), (0, 1)):
            im.putpixel((x + a * u, y + b * v), (0, 0, 0, 0))
    return im


def place(dark):
    """Linen under one button."""
    base = hexes('EBD6B8' if dark else 'F7EBD8')
    a = np.zeros((TILE, TILE, 4), np.uint8)
    a[..., :3], a[..., 3] = base, 255
    y, x = np.mgrid[:TILE, :TILE]
    a[(x % 4 == 1) & (y % 4 == 1), :3] = toned(base, .965)
    a[(x % 4 == 3) & (y % 4 == 3), :3] = toned(base, 1.02)
    a[0, :, :3] = a[:, 0, :3] = toned(base, 1.03)
    a[-1, :, :3] = a[:, -1, :3] = toned(base, .93)
    return Image.fromarray(a)


def patch(double=False):
    im = Image.new('RGBA', (TILE, TILE))
    draw = ImageDraw.Draw(im)
    draw.rounded_rectangle([1, 1, 38, 38], 4, fill='#a84f70')
    draw.rounded_rectangle([1, 1, 37, 37], 4, fill='#e99ab2')
    a = np.array(im)
    y, x = np.mgrid[:TILE, :TILE]
    cloth = (a[..., 0] == 0xe9)
    a[cloth & ((x // 5) % 2 == 0), :3] = hexes('F2B2C6')
    a[cloth & ((y // 5) % 2 == 0) & ((x // 5) % 2 == 0), :3] = hexes('FAD0DC')
    im = Image.fromarray(a)
    draw = ImageDraw.Draw(im)
    for k in range(5, 35, 6):
        for line in ([k, 4, k + 3, 4], [k, 34, k + 3, 34], [4, k, 4, k + 3], [34, k, 34, k + 3]):
            draw.line(line, fill='#fffbf2')
    if double:
        a = np.array(im)
        thread = (a[..., 0] == 255)
        a[~thread, :3] = a[~thread, :3] * (.86, .62, .80)
        im = Image.fromarray(a)
        draw = ImageDraw.Draw(im)
        for k in range(9, 30, 5):
            draw.line([k, k, k + 2, k + 2], fill='#fffbf2')
            draw.line([39 - k, k, 37 - k, k + 2], fill='#fffbf2')
    return im


def lining(name):
    """Quilted cloth: a cushion between every two seams, and something woven into each."""
    base = hexes(LININGS[name])
    a = np.zeros((TILE, TILE, 4), np.uint8)
    a[..., 3] = 255
    for y in range(TILE):
        for x in range(TILE):
            one, two = (x + y) % TILE, (x - y) % TILE
            c = base
            if one == 0 or two == 0:
                c = toned(base, .68)
            elif one == 1 or two == TILE - 1 or one == 2:
                c = toned(base, 1.2)
            elif one > TILE - 4 or two in (1, 2):
                c = toned(base, .86)
            a[y, x, :3] = c
    for cx, cy in ((20, 0), (0, 20)):
        for v, row in enumerate(WOVEN[name]):
            for u, mark in enumerate(row):
                if mark == '#':
                    a[(cy + v - 2) % TILE, (cx + u - 2) % TILE, :3] = toned(base, 1.3)
    for cx, cy in ((0, 0), (20, 20)):
        for v in range(-2, 3):
            for u in range(-2, 3):
                if abs(u) + abs(v) < 4:
                    ring = abs(u) == 2 or abs(v) == 2
                    a[(cy + v) % TILE, (cx + u) % TILE, :3] = toned(base, .5) if ring else hexes('FFE6A0' if u + v < 0 else 'D9A43C')
    return Image.fromarray(a)


def shelf():
    im = grain(TILE * 3, 220, '7A4A2A', 9)
    draw = ImageDraw.Draw(im)
    for y, tone in ((0, INK), (1, 'F0C48C'), (2, 'D29A5F'), (3, 'C98A4B'), (8, 'A86A38'), (9, INK), (10, '4A2A20'), (11, '4A2A20'), (12, '5E3824')):
        draw.line([0, y, im.width, y], fill='#' + tone)
        if tone == 'C98A4B':
            draw.rectangle([0, y, im.width, y + 5], fill='#' + tone)
    for x in range(6, im.width, 34):
        draw.line([x, 5, x + 14, 5], fill='#b87a42')
    return im


COVER_WIDE, COVER_HIGH = 300, 148


def wallpaper(wide):
    im = Image.new('RGBA', (wide, COVER_HIGH), '#e6c9d6')
    draw = ImageDraw.Draw(im)
    for x in range(0, wide, 20):
        draw.rectangle([x, 0, x + 9, COVER_HIGH], fill='#edd6e0')
        draw.line([x, 0, x, COVER_HIGH], fill='#d8b4c6')
        for y in range(8 + (x // 20 % 2) * 12, 110, 24):
            draw.line([x + 4, y, x + 6, y], fill='#c98fae')
            draw.line([x + 5, y - 1, x + 5, y + 1], fill='#c98fae')
    im.alpha_composite(grain(wide, 36, 'C98A4B', 5), (0, 112))
    for y, tone in ((112, '#2a1b2e'), (113, '#f0c48c'), (114, '#e0a868')):
        draw.line([0, y, wide, y], fill=tone)
    return im


def cover():
    """The box, open, with everything spilling out of it."""
    im = wallpaper(COVER_WIDE)
    draw = ImageDraw.Draw(im)
    def board(x, y, w, h, tone, seed):
        im.alpha_composite(grain(w, h, tone, seed), (x, y))
        draw.rectangle([x, y, x + w - 1, y + h - 1], outline='#2a1b2e')
        draw.line([x + 1, y + 1, x + w - 2, y + 1], fill='#f0c48c')
        draw.line([x + 1, y + h - 2, x + w - 2, y + h - 2], fill='#8a5228')
    shade = Image.new('RGBA', (180, 10), (60, 26, 40, 90))
    im.alpha_composite(shade, (60, 128))
    board(73, 10, 154, 54, 'B9773F', 1)
    quilt = lining('sewing')
    for x in range(79, 221, TILE):
        im.alpha_composite(quilt.crop((0, 0, min(TILE, 221 - x), 42)), (x, 16))
        im.alpha_composite(quilt.crop((0, 0, min(TILE, 221 - x), 3)), (x, 56))
    draw.rectangle([78, 15, 221, 59], outline='#2a1b2e')
    def put(name, x, y, size=TILE, span=SPAN, turn=0):
        rows = turned(OLD[name], turn) if turn else OLD[name]
        kind = name.removeprefix('button_')
        art = trimmed(button(kind) if kind in KINDS else piece(rows, size, span))
        im.alpha_composite(art, (x - art.width // 2, y - art.height))
    for k, name in enumerate(('spool', 'spool_sky', 'spool_mustard', 'spool_leaf')):
        put(name, 96 + k * 36, 62)
    for k, name in enumerate(('button_plum', 'scissors', 'cushion', 'button_cream', 'thimble')):
        put(name, 92 + k * 29, 84 - k % 2 * 3, turn=-20 if name == 'scissors' else 0)
    board(73, 74, 154, 28, 'D29A5F', 2)
    board(73, 101, 154, 32, 'B9773F', 7)
    for y in (88, 117):
        knob = trimmed(piece(OLD['button_coral'], 18, 44))
        im.alpha_composite(knob, (150 - knob.width // 2, y - knob.height // 2))
    for name, x, y in (('boo_cream', 40, 142), ('button_mustard', 14, 132), ('zoo_coral', 254, 138), ('odd_leaf', 284, 146)):
        put(name, x, y)
    moth = trimmed(piece(turned(OLD['moth'], 15), 44, 40))
    im.alpha_composite(moth, (258 - moth.width // 2, 40 - moth.height // 2))
    return im


# Buttons are modelled in light, not drawn: a raised rim, a dip and thread through the holes.
FINE = 8
# Hue, saturation and brightness of the plastic, then the outline and how many holes it has.
PLASTIC = {
    'coral': ((.99, .78, .90), 'round', 4), 'mustard': ((.115, .88, .96), 'square', 4), 'sky': ((.565, .80, .93), 'star', 2),
    'leaf': ((.37, .70, .70), 'leaf', 2), 'plum': ((.76, .62, .72), 'heart', 2), 'cream': ((.93, .36, .98), 'flower', 4),
}
THREAD = {'coral': 'FFECD6', 'mustard': '96343C', 'sky': 'FFF4DC', 'leaf': 'FFE282', 'plum': 'FFCD78', 'cream': '6E48A0'}
LIGHT = np.array([-.45, -.68, .58]) / np.linalg.norm([-.45, -.68, .58])


def softened(mask, by):
    """The same outline with its corners rounded off."""
    core = distance_transform_edt(mask) / FINE > by
    return distance_transform_edt(~core) / FINE < by - .01


def outline(shape):
    """Where the button is, eight times as fine as its pixels."""
    y, x = (np.mgrid[:TILE * FINE, :TILE * FINE] + .5) / FINE - TILE / 2
    out = np.hypot(x, y)
    if shape == 'round':
        return out < 16.3
    if shape == 'square':
        return softened((abs(x) < 15) & (abs(y) < 15), 5)
    if shape == 'star':
        return softened(out < 17.6 - 5.4 * (.5 - .5 * np.cos(5 * (np.arctan2(y, x) + math.pi / 2))) ** .8, 1.6)
    if shape == 'leaf':
        return softened((np.hypot(x - 9, y - 9) < 24.5) & (np.hypot(x + 9, y + 9) < 24.5), 1.5)
    if shape == 'heart':
        u, v = x / 16.5, (1.5 - y) / 15.9
        return (u * u + v * v - .72) ** 3 - 1.25 * u * u * v ** 3 < 0
    petals = [(10.2 * math.cos(a), 10.2 * math.sin(a)) for a in (k * math.pi / 3 + math.pi / 6 for k in range(6))]
    return np.any([out < 9] + [np.hypot(x - u, y - v) < 6.6 for u, v in petals], axis=0)


def shades(hue, strength, bright):
    """Six tones from shadow to shine. Shadows lean cool and lights lean warm."""
    side = -1 if .15 < hue < .7 else 1
    out = []
    for k in range(-3, 3):
        s = strength * (1 - .05 * k if k < 0 else 1 - .24 * k)
        v = bright * (1 + .17 * k) if k < 0 else bright + (1 - bright) * .42 * k
        out.append([int(255 * c) for c in colorsys.hsv_to_rgb((hue + side * .0175 * k) % 1, min(1, s), v)])
    return np.array(out)


def averaged(a):
    high, wide = a.shape
    return a.reshape(high // FINE, FINE, wide // FINE, FINE).mean((1, 3))


def modelled(fine, height, tones):
    """Pixels for the shape in `fine`, lit from the top left as high as `height` says."""
    down, across = np.gradient(gaussian_filter(height, FINE * .55), 1 / FINE)
    light = (LIGHT[2] - across * LIGHT[0] - down * LIGHT[1]) / np.sqrt(across ** 2 + down ** 2 + 1)
    there = averaged(fine.astype(float))
    solid = there > .5
    a = np.zeros((*there.shape, 4), np.uint8)
    level = np.digitize(averaged(np.where(fine, light, 0)) / np.maximum(there, .01), [.05, .33, .52, .72, .93])
    a[solid, :3], a[solid, 3] = tones[level[solid]], 255
    a[binary_dilation(solid) & ~solid] = (43, 27, 51, 255)
    return Image.fromarray(a)


def button(kind):
    plastic, shape, holes = PLASTIC[kind]
    fine = outline(shape)
    deep = distance_transform_edt(fine) / FINE
    height = np.minimum(deep, 2.6) * 1.1 - np.clip(deep - 3.4, 0, 1.6) + np.clip(deep - 6, 0, 8) * .1
    tones = shades(*plastic)
    return sewn(modelled(fine, height, tones), THREAD[kind], holes, tuple(tones[4]), 21 if shape == 'heart' else 20)


def sewn(im, thread, holes, lit, y):
    draw = ImageDraw.Draw(im)
    for u, v in ((-4, 0), (4, 0)) if holes == 2 else ((-4, -4), (4, -4), (-4, 4), (4, 4)):
        draw.rectangle([19 + u, y + v - 2, 20 + u, y + v + 1], fill='#2b1b33')
        draw.rectangle([18 + u, y + v - 1, 21 + u, y + v], fill='#2b1b33')
        draw.line([19 + u, y + v + 2, 20 + u, y + v + 2], fill=lit)
    light, dark = hexes(thread), toned(hexes(thread), .72)
    for lean in (0,) if holes == 2 else (1, -1):
        for k in range(-4, 5):
            at = y + k * lean
            draw.line([19 + k, at, 20 + k, at], fill=light)
            draw.point([20 + k, at + 1], fill=dark)
            if not lean:
                draw.point([20 + k, at - 1], fill=light)
    return im


def tin(double):
    """A biscuit tin seen from above. A second lid sits on it with a bow."""
    y, x = (np.mgrid[:TILE * FINE, :TILE * FINE] + .5) / FINE - TILE / 2
    fine = softened((abs(x) < 18) & (abs(y) < 18), 4)
    deep = distance_transform_edt(fine) / FINE
    height = np.minimum(deep, 2) * 1.2 - np.clip(deep - 3, 0, 1.5) * 1.1 + np.clip(deep - 5, 0, 1.2)
    im = modelled(fine, height, shades(.60, .30, .74))
    draw = ImageDraw.Draw(im)
    if double:
        for line, tone in (([17, 2, 22, 37], 'C8384A'), ([2, 17, 37, 22], 'C8384A'), ([17, 2, 18, 37], 'E8616C'), ([2, 17, 37, 18], 'E8616C')):
            draw.rectangle(line, fill='#' + tone)
        for side in (-1, 1):
            loop = [(20, 20), (20 + side * 10, 12), (20 + side * 12, 20), (20 + side * 10, 27)]
            draw.polygon(loop, fill='#F07A82', outline='#7A1E30')
        draw.rounded_rectangle([16, 16, 23, 23], 2, fill='#D8485A', outline='#7A1E30')
        return im
    draw.ellipse([11, 11, 28, 28], fill='#F3E3BF', outline='#4B5878')
    for u, v in ((-3, -1), (3, -1), (0, 3)):
        draw.ellipse([18 + u, 18 + v, 21 + u, 21 + v], fill='#C98A4B', outline='#8A5626')
    return im


def key():
    """An old brass key, bow up."""
    y, x = (np.mgrid[:TILE * FINE, :TILE * FINE] + .5) / FINE - TILE / 2
    bow = (np.hypot(x, y + 9) < 9) & (np.hypot(x, y + 9) > 3.6)
    shaft = (abs(x) < 2.6) & (y > -2) & (y < 17)
    teeth = (x > 0) & (x < 9) & (((y > 6) & (y < 10)) | ((y > 12) & (y < 16.5)))
    collar = (abs(x) < 4.6) & (abs(y - 1) < 1.6)
    fine = softened(bow | shaft | teeth | collar, .6)
    height = np.minimum(distance_transform_edt(fine) / FINE, 2.4) * 1.1
    return modelled(fine, height, shades(.12, .78, .97))


def grid(size):
    y, x = (np.mgrid[:size * FINE, :size * FINE] + .5) / FINE - size / 2
    return x, y


def eye(draw, x, y, size, lid, look=(0, 1)):
    """A round eye under a heavy lid that leans towards the middle."""
    draw.ellipse([x - size, y - size, x + size, y + size], fill='#FFF6E4', outline='#2b1b33', width=2)
    at, r = (x + look[0], y + look[1]), size * .45
    draw.ellipse([at[0] - r, at[1] - r, at[0] + r, at[1] + r], fill='#2b1b33')
    draw.rectangle([at[0] - r + 1, at[1] - r + 1, at[0] - r + 2, at[1] - r + 2], fill='#FFFFFF')
    lean = lid['lean']
    draw.polygon([(x - size - 1, y - size - 2), (x + size + 1, y - size - 2), (x + size + 1, y - size * .45 + lean), (x - size - 1, y - size * .45 - lean)], fill=lid['fill'], outline='#2b1b33')


def giant_knot(size=120):
    """Years of loose string that found each other. It is not pleased."""
    big = size / 120
    x, y = grid(size)
    x, y = x / big, y / big
    im = Image.new('RGBA', (size, size))
    # The two ends that stick out, then loops round and round, each over the last.
    strands = [
        [(-40 - 9 * math.sin(k / 9), 18 + k) for k in range(0, 36, 2)], [(38 + 11 * math.sin(k / 7), 20 + k) for k in range(0, 34, 2)],
        [(-30 - k * .55, -26 - 14 * math.sin(k / 9)) for k in range(0, 40, 2)],
    ]
    for turn, wide, high, off in ((0, 43, 39, 0), (62, 42, 27, 3), (-58, 42, 27, -3), (20, 43, 20, -10), (-24, 43, 19, 12), (90, 38, 15, 9), (8, 40, 12, 22), (-10, 38, 11, -25)):
        a = math.radians(turn)
        ring = []
        for k in range(0, 371, 10):
            u, v = wide * math.cos(math.radians(k)), high * math.sin(math.radians(k))
            ring.append((u * math.cos(a) - v * math.sin(a), u * math.sin(a) + v * math.cos(a) + off))
        strands.append(ring)
    body = np.hypot(x / 42, y / 40) < 1
    tones = shades(.075, .50, .90)
    im.alpha_composite(modelled(body, np.zeros_like(x), tones * 6 // 10))
    for n, strand in enumerate(strands):
        near, along, went = np.full(x.shape, 99.), np.zeros(x.shape), 0
        for (a, b), (c, d) in zip(strand, strand[1:]):
            long = max(.01, math.hypot(c - a, d - b))
            k = np.clip(((x - a) * (c - a) + (y - b) * (d - b)) / long ** 2, 0, 1)
            far = np.hypot(x - a - k * (c - a), y - b - k * (d - b))
            side = ((x - a) * (d - b) - (y - b) * (c - a)) / long
            closer = far < near
            near = np.where(closer, far, near)
            along = np.where(closer, went + k * long + side * .9, along)
            went += long
        rope = near < 6.2
        height = np.sqrt(np.clip(6.2 ** 2 - near ** 2, 0, None)) * 1.0 + .75 * np.cos(along * 2 * math.pi / 7.5)
        im.alpha_composite(modelled(rope, height * big, tones if n % 2 else shades(.055, .56, .82)))
    draw = ImageDraw.Draw(im)
    s = lambda *v: [int(round(size / 2 + q * big)) for q in v]
    if size > 60:
        for side in (-1, 1):
            cx, cy = s(side * 15, -3)
            eye(draw, cx, cy, 11, dict(lean=side * -4, fill='#8A5A34'), look=(-side * 2, 2))
        mouth = [s(-15, 20), s(-8, 15), s(0, 17), s(8, 15), s(15, 20)]
        draw.line([tuple(p) for p in mouth], fill='#2b1b33', width=4, joint='curve')
        draw.polygon([tuple(s(-9, 16)), tuple(s(-3, 16)), tuple(s(-6, 23))], fill='#FFF6E4', outline='#2b1b33')
        draw.polygon([tuple(s(9, 16)), tuple(s(3, 16)), tuple(s(6, 23))], fill='#FFF6E4', outline='#2b1b33')
    else:
        for side in (-1, 1):
            cx, cy = s(side * 17, -4)
            draw.ellipse([cx - 4, cy - 4, cx + 4, cy + 4], fill='#FFF6E4', outline='#2b1b33')
            draw.rectangle([cx - side - 1, cy, cx - side, cy + 1], fill='#2b1b33')
            draw.line([cx - 4, cy - 4 - side * -1, cx + 4, cy - 4 + side * -1], fill='#2b1b33', width=2)
    return im


def moth_queen(size=80):
    """A velvet moth with a crown. Every jumper in the house was hers."""
    big = size / 80
    x, y = grid(size)
    x, y = x / big, y / big
    im = Image.new('RGBA', (size, size))
    side = abs(x)

    def petal(cx, cy, wide, high, turn):
        a = math.radians(turn)
        u, v = side - cx, y - cy
        return ((u * math.cos(a) + v * math.sin(a)) / wide) ** 2 + ((-u * math.sin(a) + v * math.cos(a)) / high) ** 2

    low, top = petal(16, 17, 17, 14, 38), petal(21, -5, 20, 15, -24)
    fringe = .055 * np.cos(np.arctan2(y, side - 18) * 15)
    for where, tones in ((low, shades(.90, .42, .80)), (top, shades(.78, .44, .88))):
        wing = where < 1 + fringe
        im.alpha_composite(modelled(wing, np.sqrt(np.clip(1.1 - where, 0, 1)) * 7 * big + .5 * np.cos(where * 17), tones))
    for cx, cy, r in ((24, -7, 7.5), (18, 18, 5.5)):
        for reach, colour in ((r, '#FFE3A8'), (r * .66, '#E8616C'), (r * .34, '#2b1b33')):
            ring = np.hypot(side - cx, y - cy) < reach
            spot = np.zeros((size, size, 4), np.uint8)
            spot[averaged(ring.astype(float)) > .5] = (*hexes(colour.lstrip('#')), 255)
            im.alpha_composite(Image.fromarray(spot))
    body = (x / 7.5) ** 2 + ((y - 9) / 19) ** 2 < 1
    im.alpha_composite(modelled(body, (np.sqrt(np.clip(1 - (x / 7.5) ** 2, 0, 1)) * 6 + 1.1 * np.cos(y * 1.15)) * big, shades(.09, .38, .96)))
    head = np.hypot(x / 14.5, (y + 11) / 12) < 1
    im.alpha_composite(modelled(head, np.sqrt(np.clip(1 - np.hypot(x / 14.5, (y + 11) / 12) ** 2, 0, 1)) * 6 * big, shades(.09, .24, 1.0)))
    draw = ImageDraw.Draw(im)
    s = lambda *v: [int(round(size / 2 + q * big)) for q in v]
    for d in (-1, 1):
        draw.line([tuple(s(d * 5, -20)), tuple(s(d * 10, -29)), tuple(s(d * 17, -33))], fill='#2b1b33', width=max(1, int(3 * big)))
        for k in range(3):
            a, b = s(d * (8 + k * 4), -26 - k * 2.6)
            draw.line([a, b, a + d * 4 * big, b + 4 * big], fill='#2b1b33', width=max(1, int(2 * big)))
    crown = [s(-9, -20), s(-10, -30), s(-5, -25), s(0, -33), s(5, -25), s(10, -30), s(9, -20)]
    draw.polygon([tuple(p) for p in crown], fill='#FFD34F', outline='#2b1b33')
    if size > 60:
        draw.line([tuple(s(-7, -22)), tuple(s(7, -22))], fill='#D99A2B', width=2)
        a, b = s(0, -27)
        draw.ellipse([a - 2, b - 2, a + 2, b + 2], fill='#E8616C', outline='#2b1b33')
        for d in (-1, 1):
            cx, cy = s(d * 7, -11)
            draw.ellipse([cx - 5, cy - 4, cx + 4, cy + 5], fill='#2b1b33')
            draw.rectangle([cx - 3, cy - 2, cx - 2, cy - 1], fill='#FFFFFF')
            draw.rectangle([cx + 1, cy + 2, cx + 1, cy + 2], fill='#B79AD8')
            draw.line([cx + d * 6, cy - 8, cx - d * 5, cy - 4], fill='#2b1b33', width=2)
        a, b = s(0, -2)
        draw.line([a - 3, b, a, b - 1, a + 3, b], fill='#2b1b33', width=2)
    else:
        for d in (-1, 1):
            cx, cy = s(d * 5, -12)
            draw.rectangle([cx - 1, cy - 1, cx, cy + 1], fill='#2b1b33')
    return im


def sheet():
    out = []
    for theme in ('button', 'boo', 'zoo', 'arc', 'odd'):
        for kind in KINDS:
            out.append((f'{theme}_{kind}', button(kind) if theme == 'button' else piece(OLD[f'{theme}_{kind}'])))
    out += [('scissors_across', piece(turned(OLD['scissors'], 45))), ('scissors_down', piece(turned(OLD['scissors'], 135)))]
    for name in ('cushion', 'thimble', 'needle', 'jar', 'spool', 'spool_sky', 'spool_leaf', 'spool_mustard', 'spool_none'):
        out.append((name, piece(OLD[name])))
    out += [('knot', piece(OLD['knot'], span=52)), ('moth', piece(OLD['moth'], span=43)), ('patch', patch()), ('patch_double', patch(True)), ('tin', tin(False)), ('tin_double', tin(True)), ('key', key()),
            ('giant_knot', giant_knot()), ('giant_knot_small', giant_knot(40)), ('moth_queen', moth_queen()), ('moth_queen_small', moth_queen(40))]
    out += [(name, piece(rows, 48, 56)) for name, rows in OLD.items() if name.startswith('keep_')]
    out = [(name, im, middle(im)) for name, im in out]
    for name, im in (('frame', frame()), ('place_0', place(False)), ('place_1', place(True)), ('shelf', shelf()), ('cover', cover()), ('cover_side', wallpaper(TILE)),
                     *((f'lining_{name}', lining(name)) for name in LININGS)):
        out.append((name, im, [(0, 0)]))
    return out
