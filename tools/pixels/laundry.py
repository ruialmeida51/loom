"""Sock Match: the socks, the cat on top of them, and the launderette at three in the morning.

One pixel is 1.3 of the board, so the pile stays easy to tell apart."""
import math
import random
from pathlib import Path

import numpy as np
from PIL import Image, ImageDraw

import paths
from belongings import INK, at, box, f, o, p, r, round_, s, spark
from storm import moved, trimmed

HERE = Path(__file__).resolve().parent
OLD = paths.read(HERE / 'drawings/socks.txt')
SOCK = 'M-17 -24L4 -24L4 1Q21 4 20 14Q18 23 4 22L-9 22Q-19 20 -17 5Z'
KINDS = ('stripes', 'ghosts', 'bats', 'pumpkins', 'cats', 'frogs', 'ducks', 'hearts', 'aliens', 'saucers', 'pirate', 'fish', 'eggs',
         'popcorn', 'inside_out')
WOOL = {'stripes': 'E0503F', 'ghosts': '8A63C2', 'bats': 'F2B632', 'cats': 'F08DB0', 'ducks': '9BD1F2', 'hearts': '3F78C9',
        'saucers': '1E9AA0', 'fish': 'F47B3C', 'pumpkins': '2F6B4F'}
SIZE = 58


def hexes(word):
    return tuple(int(word[i:i + 2], 16) for i in (0, 2, 4))


def laid(*layers):
    """Flat drawings on top of each other, each with its own colours, shaded as one."""
    ids, colours = np.zeros((SIZE, SIZE), int), [None]
    for rows, within in layers:
        some, own = paths.flat(rows, SIZE, SIZE)
        for n, c in enumerate(own):
            if n == 0:
                continue
            if c not in colours:
                colours.append(c)
            ids[(some == n) & within] = colours.index(c)
    return ids, colours


def sock(kind, gold):
    shape = paths.flat([f('FFFFFF', SOCK)], SIZE, SIZE)[0] > 0
    pattern = [row for row in OLD[f'sock_{kind}'] if 'FFFFFF66' not in row]
    everywhere = np.ones((SIZE, SIZE), bool)
    ids, colours = laid((pattern, shape), ([s(INK, 1.4, SOCK)], everywhere))
    im = np.array(paths.shade(ids, colours))
    # The cuff is ribbed: one stitch in, one stitch out, and a seam under it.
    ink = paths.INK
    for y in range(SIZE):
        for x in range(SIZE):
            up = y - SIZE // 2
            if not shape[y, x] or tuple(im[y, x, :3]) == ink or up > -17:
                continue
            c = im[y, x, :3].astype(float)
            to = np.array((255, 246, 230)) if x % 3 else np.array((90, 50, 90))
            im[y, x, :3] = (c + (to - c) * (.42 if x % 3 else .16)).round()
            if up == -17:
                im[y, x, :3] = (c * .62).round()
    im = Image.fromarray(im)
    return trimmed(ringed(im, ('#ffe27a', '#e8a91c')) if gold else im)


def ringed(im, tones):
    """A gold thread all the way round, lighter on the side of the light."""
    out = Image.new('RGBA', (im.width + 4, im.height + 4))
    mask = im.getchannel('A').point(lambda v: 255 if v else 0)
    for reach, tone in ((2, '#7a4a12'), (1, None)):
        for dx in range(-reach, reach + 1):
            for dy in range(-reach, reach + 1):
                if abs(dx) + abs(dy) > reach:
                    continue
                shade = tone or (tones[0] if dx + dy < 0 else tones[1])
                out.paste(shade, (2 + dx, 2 + dy), mask)
    out.alpha_composite(im, (2, 2))
    return out


def roll(kind):
    return trimmed(paths.pixels(OLD[f'roll_{kind}'], 40, 44))


# ---- the cat

FUR = '3B3346'


def cat(awake, breath=0):
    low = breath
    rows = [p(FUR, f'M-46 18Q-49 {-21 + low} 0 {-24 + low}Q51 {-21 + low} 48 18Z', 2),
            f('574C66', f'M-8 {-20 + low}Q24 {-22 + low} 38 {-8 + low}Q16 {-16 + low} -8 {-16 + low}Z'),
            f('2E2738', 'M-20 17Q10 8 44 17Z'),
            p(FUR, 'M-4 18Q-6 10 8 10Q18 10 18 18Z', 1.6), p(FUR, 'M20 18Q18 10 32 10Q42 10 42 18Z', 1.6),
            p(FUR, 'M-53 -2L-51 -30L-38 -18L-23 -18L-10 -30L-9 -2Q-12 16 -31 16Q-50 16 -53 -2Z', 2),
            f('E790AA', 'M-49 -17L-48 -25L-42 -18ZM-13 -17L-12 -25L-19 -18Z')]
    if awake:
        rows += [f('F2D25A', round_(-39, -3, 5.4, 4.6)), f('F2D25A', round_(-22, -3, 5.4, 4.6)), f(INK, box(-40, -7, 3, 8)), f(INK, box(-23, -7, 3, 8)),
                 s(INK, 2.6, 'M-46 -10L-34 -6M-15 -10L-27 -6')]
    else:
        rows += [s('F2D25A', 2.4, 'M-44 -3Q-39 2 -34 -3M-27 -3Q-22 2 -17 -3')]
    rows += [f('E790AA', 'M-33 2L-28 2L-30.5 5Z'), s('8A7C9C', 1, 'M-50 4L-42 5M-50 8L-42 7.4M-11 4L-19 5M-11 8L-19 7.4'), s(INK, 1.4, 'M-34 8Q-31 10 -30.5 6Q-30 10 -27 8')]
    return paths.pixels(rows, 92, 116)


def tail():
    return trimmed(paths.pixels([s(INK, 11, 'M0 4Q22 6 24 -8T14 -26'), s(FUR, 7.4, 'M0 4Q22 6 24 -8T14 -26'), s('8A7C9C', 6, 'M16 -23L14 -26')], 56, 70))


# ---- the machines

def machine(n):
    lamp = ('E0503F', 'F2B632', '48A36B', '3F78C9')[n]
    rows = [p('E9EEF2', 'M-37 -51L37 -51Q45 -51 45 -43L45 43Q45 51 37 51L-37 51Q-45 51 -45 43L-45 -43Q-45 -51 -37 -51Z', 2),
            f('C3CEDA', box(-42, -46, 84, 15)), f('8794A8', box(-42, -32, 84, 2.6)), p('F7FAFC', box(-39, -44, 26, 10), 1.4), f('A9B6C6', box(-30, -36, 9, 2.6)),
            f('3A3A58', box(-9, -43, 24, 9)), f('7CF0C0', box(-6, -41, 4, 5)), f('7CF0C0', box(0, -41, 4, 5)), f('7CF0C0', box(6, -41, 6, 5)),
            o(lamp, 23, -39, 4.4, line=1.4), o('F7FAFC', 35, -39, 4.4, line=1.4), s(INK, 1.4, 'M35 -39L35 -43'),
            o('9FAFC0', 0, 8, 35, line=2), f('D5DFE8', round_(0, 8, 32)), o('75869C', 0, 8, 28, line=2), f('B8C6D4', box(-41, 44, 82, 3)),
            r('75869C', 30, 2, 8, 12, 1.4)]
    im = paths.pixels(rows, 80, 104)
    return trimmed(im)


DRUM = 41
FRAMES = 16


def drum(frame):
    """Three socks and their water, going round behind the glass."""
    big = 6
    im = Image.new('RGB', (DRUM * big, DRUM * big), '#141b36')
    draw = ImageDraw.Draw(im)
    c = DRUM / 2
    for k in range(18):
        a = k * math.pi / 9 + frame * math.tau / FRAMES
        x, y = c + 17 * math.cos(a), c + 17 * math.sin(a)
        draw.ellipse([(x - .9) * big, (y - .9) * big, (x + .9) * big, (y + .9) * big], fill='#26305a')
    for k, (wool, trim) in enumerate((('E0503F', 'FFF1DE'), ('F2B632', '2B2340'), ('9BD1F2', 'FFD447'), ('F08DB0', '2B2340'))):
        a = frame * math.tau / FRAMES + k * math.tau / 4
        x, y = c + 9.5 * math.cos(a), c + 1.5 + 9 * math.sin(a)
        way, side = (math.cos(a + 1.2), math.sin(a + 1.2)), (-math.sin(a + 1.2), math.cos(a + 1.2))
        place = lambda u, v: ((x + way[0] * u + side[0] * v) * big, (y + way[1] * u + side[1] * v) * big)
        draw.polygon([place(*q) for q in ((-8, -3.4), (3, -3.4), (8, 0), (8, 5), (3, 6), (0, 3.4), (-8, 3.4))], fill='#' + wool)
        draw.polygon([place(*q) for q in ((-8, -3.4), (-5, -3.4), (-5, 3.4), (-8, 3.4))], fill='#' + trim)
    im = im.resize((DRUM, DRUM), Image.Resampling.BOX).quantize(24, dither=Image.Dither.NONE).convert('RGBA')
    a = np.array(im)
    y, x = np.mgrid[:DRUM, :DRUM]
    water = 23 + (np.sin(x * .42 + frame * math.tau / FRAMES * 2) * 1.6).round()
    wet = y >= water
    a[wet, :3] = (a[wet, :3] * .62 + np.array((86, 160, 206)) * .38).round()
    a[y == water, :3] = (190, 232, 246)
    away = np.hypot(x - c + .5, y - c + .5)
    a[(away > 12) & (away < 15) & (x < 14) & (y < 15), :3] = (232, 242, 250)
    a[(np.hypot(x - 31, y - 31) < 2.2), :3] = (150, 184, 216)
    a[away > c, 3] = 0
    return Image.fromarray(a)


# ---- the room

WALL_WIDE, WALL_HIGH = 92, 440
COUNTER_HIGH = 220


def between(a, b, t):
    return tuple(round(x + (y - x) * t) for x, y in zip(hexes(a), hexes(b)))


def wall():
    """Glazed bricks, dark by the machines and lit pink by the sign lower down. It repeats across."""
    dice = random.Random(4)
    im = Image.new('RGBA', (WALL_WIDE, WALL_HIGH))
    draw = ImageDraw.Draw(im)
    tones = ['2F1D4C', '3F2459', '552B66', '702F6C', '8C3A70', '9E4370', '8A3A68', '6E2F60']
    course = 20
    for row in range(WALL_HIGH // course):
        t = row / (WALL_HIGH / course - 1) * (len(tones) - 1.001)
        base = between(tones[int(t)], tones[int(t) + 1], t % 1)
        y = row * course
        for k in range(-1, 3):
            x = k * 46 + (23 if row % 2 else 0)
            lift = dice.choice((-5, 0, 0, 0, 6)) if 0 <= k < 2 else 0
            tone = tuple(max(0, min(255, c + lift)) for c in base)
            draw.rectangle([x, y, x + 45, y + course - 1], fill=tuple(int(c * .74) for c in base))
            draw.rectangle([x + 1, y + 1, x + 44, y + course - 2], fill=tone)
            draw.line([x + 2, y + 1, x + 43, y + 1], fill=tuple(min(255, c + 17) for c in tone))
            draw.line([x + 1, y + 2, x + 1, y + course - 4], fill=tuple(min(255, c + 11) for c in tone))
            draw.line([x + 2, y + course - 2, x + 44, y + course - 2], fill=tuple(int(c * .87) for c in tone))
            if row % 5 == 2 and k == 0:
                draw.line([x + 6, y + 4, x + 11, y + 4], fill=tuple(min(255, c + 34) for c in tone))
    return im


def counter():
    """The folding table at the bottom."""
    im = Image.new('RGBA', (WALL_WIDE, COUNTER_HIGH), '#3a1a40')
    draw = ImageDraw.Draw(im)
    for y, tone in ((0, '#2a1b2e'), (1, '#f0a884'), (2, '#d9826e'), (3, '#c26a66'), (7, '#a65260'), (8, '#2a1b2e'), (9, '#251030'), (12, '#4a2250')):
        draw.rectangle([0, y, WALL_WIDE, COUNTER_HIGH], fill=tone)
    draw.rectangle([0, 9, WALL_WIDE, 11], fill='#2b1236')
    for x in range(0, WALL_WIDE, 23):
        draw.line([x, 12, x, COUNTER_HIGH], fill='#3a1a42')
        draw.line([x + 1, 12, x + 1, COUNTER_HIGH], fill='#5a2c5e')
        for y in range(18 + x % 3 * 9, COUNTER_HIGH, 31):
            draw.line([x + 9, y, x + 10, y + 7], fill='#421e48')
    for x, y in ((8, 4), (31, 5), (52, 4), (77, 5)):
        draw.line([x, y, x + 9, y], fill='#b25c62')
    return im


def rail():
    """The dark board behind the washing line."""
    im = Image.new('RGBA', (288, 60))
    draw = ImageDraw.Draw(im)
    for inset, tone in ((0, (24, 10, 34, 150)), (1, (52, 24, 62, 150)), (2, (30, 14, 40, 128))):
        for y in range(inset, 60 - inset):
            cut = max(0, 5 - (y - inset), 5 - (59 - inset - y)) if inset < 3 else 0
            draw.line([inset + cut, y, 287 - inset - cut, y], fill=tone)
    return im


def rope():
    im = Image.new('RGBA', (300, 14))
    for x in range(300):
        y = round(1 + 30.8 * (x / 299) * (1 - x / 299))
        im.putpixel((x, y), (*hexes('FFF1DA'), 255))
        im.putpixel((x, y + 1), (*hexes('D9BE98' if x % 4 else 'A98A6C'), 255))
        im.putpixel((x, y + 2), (*hexes('6A4A5A'), 110))
    return im


def peg(free):
    tone = ('8A7A92', '6A5C76') if free else ('F6C65A', 'C98A2A')
    im = Image.new('RGBA', (6, 14))
    draw = ImageDraw.Draw(im)
    draw.rectangle([0, 0, 5, 13], fill='#2a1b2e')
    draw.rectangle([1, 1, 2, 12], fill='#' + tone[0])
    draw.rectangle([3, 1, 4, 12], fill='#' + tone[1])
    draw.line([0, 5, 5, 5], fill='#c8d2dc')
    for spot in ((0, 0), (5, 0), (0, 13), (5, 13)):
        im.putpixel(spot, (0, 0, 0, 0))
    return im


def chair():
    rows = [r('A8703A', -22, -18, 7, 40, 1.6), r('A8703A', 16, -18, 7, 40, 1.6), p('DDA772', 'M-26 -22L26 -22Q30 -22 30 -17Q30 -11 26 -11L-26 -11Q-30 -11 -30 -17Q-30 -22 -26 -22Z', 1.6),
            r('DDA772', -28, 2, 57, 9, 1.6), f('F0C498', box(-26, 3.4, 52, 2))]
    return trimmed(paths.pixels(rows, 56, 73))


def moon():
    im = Image.new('RGBA', (76, 76))
    a = np.array(im)
    y, x = np.mgrid[:76, :76]
    away = np.hypot(x - 37.5, y - 37.5)
    for far, tone in ((37, (255, 220, 190, 26)), (31, (255, 226, 196, 44))):
        a[away < far] = tone
    a[away < 24] = (*hexes('F3DCA4'), 255)
    a[np.hypot(x - 35, y - 35) < 21.5] = (*hexes('FFF1CC'), 255)
    a[(np.hypot(x - 33, y - 33) < 15)] = (*hexes('FFF8E2'), 255)
    for cx, cy, size in ((29, 30, 4.4), (45, 44, 5.4), (32, 49, 3), (46, 27, 2.4)):
        a[np.hypot(x - cx, y - cy) < size] = (*hexes('EBD9A8'), 255)
        a[(np.hypot(x - cx, y - cy) < size) & (np.hypot(x - cx - 1, y - cy - 1) > size - 1)] = (*hexes('CDB482'), 255)
    a[(away >= 23) & (away < 24)] = (*hexes('C9A878'), 255)
    return Image.fromarray(a)


def fern():
    rows = []
    for k, (dark, light) in enumerate((('1F5A44', '2F7A4F'),) * 5 + (('2F7A4F', '58A868'),) * 4):
        x = (-40, -28, -14, 14, 32, -34, -20, 4, 24)[k]
        high = (-6, -22, -32, -30, -14, 4, -16, -26, -6)[k]
        rows += [s(INK, 7, f'M0 14Q{x * .5:g} {high - 14} {x} {high + 10}'), s(light, 4, f'M0 14Q{x * .5:g} {high - 14} {x} {high + 10}')]
        for t in (.35, .55, .75, .92):
            bx = 2 * t * (1 - t) * x * .5 + t * t * x
            by = (1 - t) ** 2 * 14 + 2 * t * (1 - t) * (high - 14) + t * t * (high + 10)
            rows.append(s(dark, 2.4, f'M{bx - 4:g} {by + 5:g}L{bx:g} {by:g}L{bx + 4:g} {by + 5:g}'))
    rows += [p('E8674A', 'M-18 10L18 10L14 34L-14 34Z', 1.8), r('F58A66', -20, 7, 40, 7, 1.8), f('FFC29A', box(-17, 9, 14, 2))]
    return trimmed(paths.pixels(rows, 80, 104))


def radio():
    rows = [s(INK, 2.4, 'M17 -16L29 -38'), o('E0503F', 29, -38, 2.6, line=1.2), p('7CC9C0', 'M-24 -17L24 -17Q28 -17 28 -13L28 13Q28 17 24 17L-24 17Q-28 17 -28 13L-28 -13Q-28 -17 -24 -17Z'),
            f('B6E8DE', box(-25, -14, 50, 3)), o('2A4A4A', -12, 2, 10.5, line=1.6), s('4F7C7A', 1.4, 'M-18 -2L-6 -2M-20 2L-4 2M-18 6L-6 6'),
            r('FFF1C8', 3, -8, 21, 10, 1.4), s('D9443C', 1.6, 'M14 -7L14 1'), o('F2B632', 7, 10, 3.4, line=1.2), o('F2B632', 19, 10, 3.4, line=1.2)]
    return trimmed(paths.pixels(rows, 62, 80))


def mirror_ball():
    size = 30
    im = np.zeros((size, size, 4), np.uint8)
    dice = random.Random(2)
    tones = {}
    for y in range(size):
        for x in range(size):
            u, v = (x - 14.5) / 14.5, (y - 14.5) / 14.5
            if u * u + v * v > 1:
                continue
            column = int((math.asin(max(-1, min(1, u / max(.05, math.sqrt(1 - v * v))))) / math.pi + .5) * 8)
            row = y // 4
            tone = tones.setdefault((row, column), dice.choice(('EFFAFF', 'C4D8E6', '9FB6CC', 'FFD3E1', 'BCA8E0', '8296B4')))
            c = np.array(hexes(tone)) * (1 - .4 * max(0, (u + v) / 1.5))
            im[y, x] = (*(c * (.72 if y % 4 == 3 else 1)).astype(int), 255)
            if u * u + v * v > .87:
                im[y, x, :3] = hexes(INK)
    return Image.fromarray(im)


def neon():
    """A sock in one line of light, with its glow in two steps."""
    shape = 'M-17 -24L4 -24L4 1Q21 4 20 14Q18 23 4 22L-9 22Q-19 20 -17 5ZM-17 -15L4 -15'
    out = Image.new('RGBA', (52, 60))
    for width, tone in ((15, (255, 92, 147, 40)), (9, (255, 92, 147, 84)), (4, (255, 92, 147, 255)), (1.4, (255, 232, 240, 255))):
        ids = paths.flat([s('FFFFFF', width, shape)], 60, 66)[0][:, 4:56]
        layer = Image.new('RGBA', (52, 60), tone)
        out.paste(layer, (0, 0), Image.fromarray((ids > 0).astype(np.uint8) * 255))
    return out


def button():
    rows = [o('E8709A', 0, 0, 20, line=3), o('F8A8C2', 0, 0, 13, line=0.1), *[f(INK, round_(x, y, 3)) for x in (-5, 5) for y in (-5, 5)]]
    return trimmed(paths.pixels(rows, 20, 48))


def middle(im):
    return [(im.width // 2, im.height // 2)]


def sheet():
    out = []
    for kind in KINDS:
        for gold in (False, True):
            im = sock(kind, gold)
            out.append((f"sock_{kind}{'_gold' if gold else ''}", im, middle(im)))
        if kind != 'inside_out':
            im = roll(kind)
            out.append((f'roll_{kind}', im, middle(im)))
    for name, im in (('cat_asleep_0', cat(False)), ('cat_asleep_1', cat(False, 1.4)), ('cat_cross', cat(True))):
        out.append((name, im, middle(im)))
    im = tail()
    out.append(('cat_tail', im, [(3, im.height - 5)]))
    for n in range(4):
        im = machine(n)
        out.append((f'machine_{n}', im, middle(im)))
    for frame in range(FRAMES):
        out.append((f'drum_{frame}', drum(frame), [(DRUM // 2, DRUM // 2)]))
    for name, im in (('wall', wall()), ('wall_top', wall().crop((0, 0, WALL_WIDE, 40))), ('counter', counter()), ('rail', rail()), ('rope', rope())):
        out.append((name, im, [(0, 0)]))
    for name, im in (('peg', peg(False)), ('peg_free', peg(True)), ('chair', chair()), ('thing_moon', moon()), ('thing_fern', fern()), ('thing_radio', radio()),
                     ('thing_mirror_ball', mirror_ball()), ('thing_neon_sign', neon()), ('button', button())):
        out.append((name, im, middle(im)))
    return out
