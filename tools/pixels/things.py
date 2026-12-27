"""Everything on the roofs: what hurts, what breaks, what is worth having, and what the cat can wear."""
import math

import numpy as np
from PIL import Image, ImageDraw

from kit import Sp, hx, put

DARK = '#2a1636'
# Nothing else in the game is this red, so whatever has a line of it around it hurts.
DANGER = '#ff2f55'


def ringed(im, colour, dark=None):
    """The picture with a line around the outside of it."""
    w, h = im.size
    big = Image.new('RGBA', (w + 4, h + 4), (0, 0, 0, 0))
    big.alpha_composite(im, (2, 2))
    for ring in filter(None, (dark, colour)):
        solid = np.pad(np.array(big)[..., 3] > 0, 1)
        near = solid[:-2, 1:-1] | solid[2:, 1:-1] | solid[1:-1, :-2] | solid[1:-1, 2:]
        a = np.array(big)
        a[near & ~solid[1:-1, 1:-1]] = (*hx(ring), 255)
        big = Image.fromarray(a)
    return big


def cactus(ring=DANGER):
    s = Sp(24, 24)
    g = ('#2c6b58', '#4aa06a', '#8fd487')
    for x, y, rx, ry in ((12, 10, 5, 8.5), (5, 11, 2.8, 4), (19.4, 9, 2.8, 4.2)):
        s.ell(x, y, rx, ry, g[0])
        s.ell(x + .5, y - .5, rx * .72, ry * .84, g[1])
        s.ell(x + .9, y - 1.4, rx * .3, ry * .55, g[2])
    s.box(7, 12, 4, 3, g[0])
    s.box(14, 11, 4, 3, g[0])
    s.poly([(5, 16), (19, 16), (17, 24), (7, 24)], '#b8494f', False)
    s.poly([(12, 16), (19, 16), (17, 24), (12, 24)], '#dc6b4f', False)
    s.box(4, 15, 16, 2.4, '#ef8a5f')
    im = s.bake(DARK, .5)
    d = ImageDraw.Draw(im)
    for x, y in ((9, 4), (12, 6), (15, 5), (10, 9), (14, 10), (12, 12), (4, 9), (6, 12), (19, 6), (20, 10)):
        d.point((x, y), fill=hx('#fff6d6'))
    for x, y in ((11, 0), (12, 0), (13, 0), (12, 1)):
        d.point((x, y), fill=hx('#ff8fae'))
    return ringed(im, ring)


def chimney(ring=DANGER):
    """The kind they have in the Algarve, and it is hot."""
    im = Image.new('RGBA', (20, 36), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    R = lambda box, c: d.rectangle(box, fill=hx(c))
    R([2, 12, 17, 35], '#fff0dc'); R([2, 12, 6, 35], '#cba8bd'); R([7, 12, 8, 35], '#e9cbc7')
    for x, y in ((5, 17), (9, 17), (13, 17), (5, 22), (9, 22), (13, 22)):
        R([x, y, x + 1, y + 2], '#7a3f66')
    R([0, 9, 19, 12], '#dc6b4f'); d.line([(0, 9), (19, 9)], fill=hx('#ffc58a')); d.line([(0, 12), (19, 12)], fill=hx('#8a3850'))
    R([3, 4, 16, 8], '#fff0dc')
    for x in range(4, 16, 3):
        R([x, 5, x + 1, 8], '#ff7a3c'); d.point((x, 5), fill=hx('#ffd34f'))
    d.polygon([(1, 4), (18, 4), (10, 0), (9, 0)], fill=hx('#dc6b4f')); d.line([(10, 0), (17, 3)], fill=hx('#ffb272'))
    R([2, 28, 17, 30], '#5b7fc0'); d.line([(2, 28), (17, 28)], fill=hx('#a9c4ec'))
    return ringed(im, ring)


def washing(ring=DANGER):
    """Sheets on a line, low enough to end up in. To run under."""
    im = Image.new('RGBA', (62, 86), (0, 0, 0, 0))
    s = Sp(62, 86)
    s.poly([(4, 4), (30, 6), (29, 46), (24, 44), (18, 47), (11, 44), (5, 46)], '#cfd6ee', False)
    s.poly([(12, 5), (30, 6), (29, 46), (24, 44), (18, 47), (14, 45)], '#f4f1ff', False)
    s.poly([(32, 6), (58, 4), (57, 46), (50, 44), (44, 47), (38, 44), (33, 46)], '#f3b9a8', False)
    s.poly([(41, 5), (58, 4), (57, 46), (50, 44), (44, 47), (42, 45)], '#ffd9c2', False)
    for y in range(12, 46, 8):
        s.box(5, y, 25, 2, '#8fb0ea', clip=['#cfd6ee', '#f4f1ff'])
    for x in range(36, 58, 7):
        for y in range(12, 46, 9):
            s.ell(x + (y // 9 % 2) * 3, y, 1.7, 1.7, '#e8735f', clip=['#f3b9a8', '#ffd9c2'])
    cloth = s.bake(DARK, .35)
    im.alpha_composite(cloth)
    return ringed(im.crop((0, 0, 62, 50)), ring)


def washing_posts():
    im = Image.new('RGBA', (70, 90), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    for x in (0, 67):
        d.rectangle([x, 0, x + 2, 89], fill=hx('#8a5a4a')); d.line([(x, 0), (x, 89)], fill=hx('#c98a5c')); d.line([(x + 2, 0), (x + 2, 89)], fill=hx('#5b3445'))
    for x in range(1, 69):
        d.point((x, 4 + round(2 * math.sin(x / 69 * math.pi))), fill=hx('#fff0dc'))
    return im


def crate(ring=DANGER):
    im = Image.new('RGBA', (22, 22), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    d.rectangle([0, 0, 21, 21], fill=hx('#6b3b32')); d.rectangle([1, 1, 20, 20], fill=hx('#c98348'))
    for y in (1, 6, 11, 16):
        d.line([(1, y), (20, y)], fill=hx('#f0b26c')); d.line([(1, y + 4), (20, y + 4)], fill=hx('#8d5138'))
    for x in (1, 18):
        d.rectangle([x, 1, x + 2, 20], fill=hx('#e09a58')); d.line([(x, 1), (x, 20)], fill=hx('#ffd08a'))
    f = put(None, [' ooooo o', 'oaaaaooo', 'oakaaaao', ' ooooo o'], {'o': '#6b3b32', 'a': '#fff0c9', 'k': '#6b3b32'})
    im.alpha_composite(f, (7, 9))
    return ringed(im, ring)


def pigeon(frame):
    """Never hurts anybody, and is soft to land on. Frames 0 and 1 stand, 2 and 3 fly."""
    s = Sp(28, 24)
    flies = frame > 1
    dy = 1 if frame == 1 else 0
    s.poly([(2, 15), (8, 10 + dy), (18, 10 + dy), (21, 15), (17, 19.6), (9, 20), (4, 18)], '#8f8fb8')
    s.poly([(7, 13), (11, 10.6 + dy), (18, 11 + dy), (20, 15), (15, 17), (9, 16)], '#b9bcdc', clip=['#8f8fb8'])
    s.ell(19.5, 7.4 + dy, 4.4, 4.4, '#8f8fb8')
    s.ell(20.2, 6.8 + dy, 3, 2.8, '#b9bcdc')
    s.poly([(15.6, 10 + dy), (22, 10.6 + dy), (20, 14), (15, 13.4)], '#4fb39a')
    s.poly([(17, 10.4 + dy), (21, 10.8 + dy), (19, 12.2)], '#a7e3b8')
    if not flies:
        s.poly([(1, 16), (7, 12.4), (14, 13), (12, 17), (5, 18.6)], '#666a9a')
        s.poly([(5, 15), (8, 13), (13, 13.4), (10, 15.4)], '#8f8fb8')
    elif frame == 2:
        s.poly([(6, 14), (3, 1), (9, 2), (15, 12)], '#666a9a'); s.poly([(8, 12), (6, 3), (9, 4), (13, 11)], '#b9bcdc')
    else:
        s.poly([(6, 13), (2, 22), (8, 23.5), (15, 15)], '#666a9a'); s.poly([(8, 15), (6, 21), (9, 21), (13, 15)], '#8f8fb8')
    s.poly([(23.4, 7 + dy), (27, 8.8 + dy), (23.4, 9.6 + dy)], '#f2a65a', False)
    im = s.bake(DARK, .5)
    d = ImageDraw.Draw(im)
    d.point((21, 6 + dy), fill=hx('#ffd34f')); d.point((22, 6 + dy), fill=hx('#2a1636')); d.point((23, 8 + dy), fill=hx('#fff0dc'))
    if not flies:
        for x in (10, 15):
            d.line([(x, 20), (x, 22)], fill=hx('#e8735f')); d.line([(x - 1, 23), (x + 1, 23)], fill=hx('#c2506f'))
    return im


FISH = ['  ooooo   o', 'oohwwwaoooa', 'ohkwwaaaaab', 'owwwaaaaabb', 'oobaaabooob', '  ooooo   o']
GOLD = {'o': '#8a4a2c', 'h': '#fffbe0', 'w': '#ffe9a0', 'a': '#ffc04a', 'b': '#e8893a', 'k': '#5a2a3c'}


def fish(tail):
    rows = list(FISH)
    if tail:
        rows = ['  ooooo    ', 'oohwwwaooo ', 'ohkwwaaaaao', 'owwwaaaaabo', 'oobaaabooo ', '  ooooo    ']
    return put(None, rows, GOLD)


def golden():
    """Worth many of the others: a big one with a crown, for who jumps twice."""
    f = put(None, FISH, GOLD).resize((22, 12), 0)
    im = Image.new('RGBA', (26, 20), (0, 0, 0, 0))
    im.alpha_composite(f, (2, 7))
    im.alpha_composite(put(None, ['y  y  y', 'yy y yy', 'yyyyyyy', 'orororo'], {'y': '#fff3a8', 'o': '#ffb52e', 'r': '#ff5f7d'}), (3, 2))
    d = ImageDraw.Draw(im)
    d.rectangle([6, 10, 7, 10], fill=hx('#fffbe0')); d.line([(9, 9), (13, 9)], fill=hx('#fffbe0'))
    return ringed(im, '#fff8d0')


def bubble(size=30):
    """Whatever is in one of these is good for you."""
    s = Sp(size, size)
    c = size / 2
    s.ell(c, c, c - .5, c - .5, '#c9fbff'); s.ell(c, c, c - 1.8, c - 1.8, '#3f9fe0'); s.ell(c + .6, c - .6, c - 3.4, c - 3.4, '#5fc3f2')
    s.poly([(c - 9, c - 3), (c - 6, c - 8), (c - 1, c - 10.4), (c - 4, c - 7), (c - 7, c - 2)], '#f2ffff')
    s.ell(c + 7.4, c + 7.2, 1.5, 1.5, '#d5fbff')
    return s.bake('#1d4f94', .2)


def icon(power):
    s = Sp(18, 18)
    if power == 'magnet':
        s.line([(4, 14), (4, 8), (6, 4), (9, 3), (12, 4), (14, 8), (14, 14)], 4.4, '#e8385a')
        s.line([(4, 9), (6, 4.6), (9, 3.4)], 1.4, '#ff9aa8')
        for x in (2, 12):
            s.box(x, 12, 4, 4, '#fff6e6'); s.box(x + 2.6, 12, 1.4, 4, '#b9c3da')
    elif power == 'shield':
        s.poly([(9, 1), (15.6, 3.4), (15, 10), (9, 16.6), (3, 10), (2.4, 3.4)], '#ffd34f')
        s.poly([(9, 3), (14, 4.8), (13.4, 9.6), (9, 14.4)], '#ff9f3c')
        s.poly([(9, 3), (9, 14.4), (4.6, 9.6), (4, 4.8)], '#fff3a8')
    elif power == 'springs':
        s.box(3, 15, 12, 2, '#e8893a')
        for i in range(3):
            s.box(4 + i % 2, 12 - i * 3, 9, 2, '#ffd34f' if i % 2 else '#fff6c2')
            s.box(4 if i % 2 else 12, 10.6 - i * 3, 2, 2, '#c9822e')
        s.poly([(9, 0), (14.4, 5), (3.6, 5)], '#ffffff', False)
        return s.bake()
    else:
        s.taper([(14.4, 3.6), (13.6, 8), (10, 12.4), (3, 15.4)], 6, 1.6, '#c81f3c'); s.taper([(13.4, 4.4), (12, 8), (8, 11.8)], 3, 1, '#ff5a4a')
        s.ell(12.2, 5.4, 1, 1.4, '#ffd0b0'); s.line([(14, 3), (15.6, 1)], 1.8, '#4c9a66', False)
    return s.bake('#1d2c5e', .55)


def power(name):
    im = bubble()
    im.alpha_composite(icon(name), (6, 6))
    return im


def warn():
    return put(None, ['   oooooo   ', '  oyyyyyyo  ', ' oyyyrryyyo ', 'oyyyyrryyyyo', 'oyyyyrryyyyo', 'oyyyyrryyyyo', 'oyyyyrryyyyo', 'oyyyyyyyyyyo', ' oyyyrryyyo ', '  oyyrryyo  ', '   oooooo   '],
               {'o': '#ff2f55', 'y': '#fff8e0', 'r': '#e0123e'})


def life(full):
    """A small cat's face. There are nine of them, but three count."""
    key = {'o': '#120c26', 'd': '#332b54', 'l': '#514682', 'y': '#ffd34f', 'k': '#231334', 'p': '#ff8a9a', 'r': '#fff0dc'}
    if not full:
        key = {'o': '#4b3f66', 'r': '#6a5a86'}
        rows = ['rr       rr', 'ror     ror', 'roorrrrroor', 'rooooooooor', 'rooooooooor', 'rooooooooor', 'rooooooooor', ' rooooooor ', '  rrrrrrr  ']
        return put(None, rows, key)
    return put(None, ['rr       rr', 'ror     ror', 'rdorrrrrodr', 'rdllllllldr', 'rdlldddlddr', 'royykdyykor', 'rdyykdyykdr', ' rdddpdddr ', '  rrrrrrr  '], key)


def coil():
    s = Sp(9, 9)
    for i in range(3):
        s.line([(1.6, 6.6 - i * 2.2), (7.4, 5.8 - i * 2.2)], 1.4, '#ffd34f' if i % 2 else '#fff6c2', False)
    s.box(.6, 7, 7.8, 1.8, '#e8893a')
    return s.bake('#5a2a3c', .4)


def flame(frame):
    s = Sp(30, 20)
    w = (0, 2, -1)[frame]
    s.poly([(29, 4), (18, 1 + w), (12, 4), (1 + w, 5), (9, 9), (0, 12 - w), (10, 14), (6 - w, 18), (19, 18), (29, 16)], '#ff5a3c')
    s.poly([(29, 6), (19, 4), (13, 7), (6 + w, 8), (12, 11), (8 - w, 14), (19, 15.4), (29, 14)], '#ffa53c')
    s.poly([(29, 8), (20, 7), (14 + w, 10), (20, 13), (29, 12)], '#fff0a8')
    return s.bake()


def dust(frame):
    s = Sp(16, 12)
    r = (2.6, 3.8, 3)[frame]
    for x, y, k in ((5, 9, 1), (9, 7.6, 1.15), (12.4, 9.4, .7)):
        s.ell(x - frame, y - frame * .8, r * k, r * k * .85, '#e9d3e0')
        s.ell(x + .4 - frame, y - .7 - frame * .8, r * k * .6, r * k * .5, '#fff6ec')
    if frame == 2:
        s.ell(6, 5.4, 2, 1.6, None or '#fff6ec')
    return s.bake()


def spark(frame):
    rows = (['  y  ', '  y  ', 'yywyy', '  y  ', '  y  '], ['     ', '  y  ', ' ywy ', '  y  ', '     '], ['     ', '     ', '  w  ', '     ', '     '])[frame]
    return put(None, rows, {'y': '#ffe98a', 'w': '#ffffff'})


def loot(name):
    s = Sp(24, 26)
    G = ('#2f6a5c', '#4c9a66', '#86c76b')
    if name == 'vase':
        s.poly([(9, 6), (15, 6), (15, 9), (19, 14), (18, 21), (15, 26), (9, 26), (6, 21), (5, 14), (9, 9)], '#3f6fb5'); s.poly([(12, 6), (15, 6), (15, 9), (19, 14), (18, 21), (15, 26), (13, 26)], '#6f9fe0')
        s.box(8, 5, 8, 2, '#e9f1ff'); s.box(4, 14, 16, 2.4, '#e9f1ff', clip=['#3f6fb5', '#6f9fe0']); s.ell(12, 20, 2.6, 2.6, '#e9f1ff', clip=['#3f6fb5', '#6f9fe0'])
    elif name == 'geranium':
        for x, y in ((6, 8), (12, 5), (18, 8), (9, 12), (15, 12)):
            s.ell(x, y, 3.8, 3.6, G[0]); s.ell(x + .5, y - .7, 2.6, 2.3, G[1])
        for x, y in ((6, 6), (12, 3.4), (18, 6.4), (14.6, 10)):
            s.ell(x, y, 2.6, 2.4, '#c8385f'); s.ell(x + .5, y - .6, 1.6, 1.4, '#ff7d8f')
        s.poly([(6, 16), (18, 16), (16, 26), (8, 26)], '#b8494f', False); s.poly([(12, 16), (18, 16), (16, 26), (12, 26)], '#dc6b4f', False); s.box(5, 15, 14, 2.4, '#ef8a5f')
    elif name == 'gnome':
        s.poly([(6, 17), (12, 14), (18, 17), (19, 26), (5, 26)], '#3f6fb5'); s.box(5, 21, 14, 2, '#3a2540', clip=['#3f6fb5']); s.box(11, 21, 2.4, 2, '#ffd34f')
        s.ell(12, 12, 4.4, 4, '#f4b48c'); s.poly([(7, 12), (17, 12), (15, 19), (12, 22), (9, 19)], '#fff6ec'); s.ell(12.6, 12.6, 1.4, 1.2, '#e8836a')
        s.poly([(6.4, 10.4), (13, 0), (17.6, 10.4)], '#c8385f', False); s.poly([(12, 9.4), (13, 0), (17.6, 10.4)], '#ee5f72', False)
    elif name == 'trophy':
        s.line([(6, 6), (3, 7), (4, 12), (8, 13)], 1.8, '#c9822e'); s.line([(18, 6), (21, 7), (20, 12), (16, 13)], 1.8, '#c9822e')
        s.poly([(5.6, 4), (18.4, 4), (17, 13), (13.4, 17), (13.4, 20), (10.6, 20), (10.6, 17), (7, 13)], '#e8a33a', False); s.poly([(12, 4), (18.4, 4), (17, 13), (13.4, 17), (13.4, 20), (12, 20)], '#ffd34f', False)
        s.box(14.6, 5, 1.6, 6, '#fff6c2'); s.box(7, 20, 10, 6, '#6b3b52'); s.box(9, 22, 6, 2, '#ffd34f')
    elif name == 'urn':
        s.poly([(6, 9), (18, 9), (20, 14), (17, 21), (14, 24), (10, 24), (7, 21), (4, 14)], '#7d86a8'); s.poly([(12, 9), (18, 9), (20, 14), (17, 21), (14, 24), (12, 24)], '#aab4d0')
        s.box(5, 7, 14, 2.4, '#d5dcec'); s.poly([(8, 7), (12, 3), (16, 7)], '#7d86a8'); s.ell(12, 2.8, 1.6, 1.6, '#ffd34f'); s.box(8, 24, 8, 2, '#5b6388'); s.box(9.4, 13, 5.2, 1.4, '#3f4568'); s.box(11.3, 11.4, 1.4, 6, '#3f4568')
    elif name == 'cake':
        s.box(3, 17, 18, 8, '#f6d9cf'); s.box(6, 10, 12, 7, '#f6d9cf'); s.box(12, 17, 9, 8, '#fff3ea'); s.box(12, 10, 6, 7, '#fff3ea')
        for x in range(3, 21, 3): s.ell(x + 1.5, 18, 1.7, 1.7, '#ff8fae')
        for x in range(6, 18, 3): s.ell(x + 1.5, 11, 1.7, 1.7, '#ff8fae')
        s.box(8.6, 4, 2.6, 6, '#2a2440'); s.box(12.6, 4, 2.8, 6, '#ffffff'); s.ell(9.9, 3.4, 1.5, 1.5, '#f4b48c'); s.ell(14, 3.4, 1.5, 1.5, '#f4b48c'); s.box(1.6, 25, 21, 1, '#aab4d0')
    elif name == 'pumpkin':
        for x, r, c in ((7, 5.4, '#c95a24'), (17, 5.4, '#f08a34'), (12, 6.4, '#e8762c')):
            s.ell(x, 17.6, r, 8, c)
        s.ell(14, 13.4, 2, 3, '#ffb563'); s.poly([(10.6, 10), (11.4, 5), (15, 4), (13.6, 10)], '#4c9a66')
        for x in (8.4, 15.6): s.poly([(x - 2, 18), (x, 14.6), (x + 2, 18)], '#ffe98a', False)
        s.poly([(6.6, 20), (17.6, 20), (15, 23.4), (12.6, 21.8), (10, 23.4)], '#ffe98a', False)
    elif name == 'crystal_ball':
        s.ell(12, 12, 9, 9, '#6b4bb0'); s.ell(12.6, 11.4, 7.4, 7.4, '#9a74e0'); s.ell(13.4, 13.6, 4, 3, '#d9b8ff'); s.ell(8.8, 7.6, 2.2, 1.8, '#f6ecff'); s.poly([(5, 26), (7, 20), (17, 20), (19, 26)], '#c9822e', False); s.poly([(12, 20), (17, 20), (19, 26), (12, 26)], '#ffc04a', False)
    elif name == 'cartridges':
        for y, c, l, x in ((19, '#3f6fb5', '#7fb0f0', 4), (12, '#b8364a', '#f0707a', 3), (5, '#3f8c66', '#7fd09a', 5)):
            s.box(x, y, 17, 7, c); s.box(x + 1, y, 15, 1.2, l); s.box(x + 4, y + 2.4, 9, 3, '#fff3dc'); s.box(x + 5, y + 3.4, 5, 1, c)
    elif name == 'robot':
        s.box(5, 12, 14, 10, '#7d86a8'); s.box(12, 12, 7, 10, '#aab4d0'); s.box(6, 4, 12, 8, '#8f99bd'); s.box(6, 4, 12, 1.4, '#d5dcec'); s.box(7.6, 6.4, 8.8, 3.6, '#1f2440')
        s.box(9, 7.4, 1.8, 1.8, '#6ff0c0'); s.box(13.2, 7.4, 1.8, 1.8, '#6ff0c0'); s.box(11.5, 1, 1, 3, '#7d86a8'); s.ell(12, 1.2, 1.3, 1.3, '#ff5f7d'); s.box(7, 22, 4, 4, '#5b6388'); s.box(13, 22, 4, 4, '#5b6388'); s.ell(12, 16.8, 2, 2, '#ff8fae'); s.box(2.6, 13, 2.4, 7, '#5b6388'); s.box(19, 13, 2.4, 7, '#5b6388')
    else:  # popcorn
        for x, y in ((7, 8), (11, 5.4), (16, 7), (13, 9), (9, 10.4), (17.4, 10)):
            s.ell(x, y, 3, 2.8, '#e8b95a'); s.ell(x + .4, y - .6, 2.1, 1.9, '#fff3c2')
        s.poly([(4.6, 11), (19.4, 11), (17, 26), (7, 26)], '#fff6ec', False)
        for x in (6, 11, 16): s.poly([(x - .8, 11), (x + 2, 11), (x + 1.2, 26), (x, 26)], '#e0415c', False, clip=['#fff6ec'])
    return s.bake(DARK, .55)


LOOT = ['vase', 'geranium', 'gnome', 'trophy', 'urn', 'cake', 'pumpkin', 'crystal_ball', 'cartridges', 'robot', 'popcorn']


def shard(n):
    s = Sp(6, 6)
    s.poly([[(0, 2), (3, 0), (5, 4), (2, 6)], [(1, 0), (6, 2), (3, 6)], [(0, 0), (4, 1), (5, 5), (1, 4)]][n], '#ffffff', False)
    return s.bake()


def wearing(name):
    """@return the picture, and which of its points goes on the top of the head."""
    s = Sp(26, 22)
    on = (12, 18)
    if name == 'bow':
        s.poly([(5, 13), (12, 17), (5, 21)], '#e0415c', False); s.poly([(19, 13), (12, 17), (19, 21)], '#b52a4c', False); s.ell(12, 17, 2, 2, '#ff8a9a')
        on = (12, 7)
    elif name == 'thimble':
        s.poly([(6.6, 18), (8, 9), (12, 7), (16, 9), (17.4, 18)], '#9aa6c4'); s.poly([(12, 7), (16, 9), (17.4, 18), (13, 18)], '#d9e2f2')
        for y in (10, 12.4, 14.8):
            for x in range(8, 17, 2): s.box(x + (y > 12 and y < 13), y, 1, 1, '#66719a')
        s.box(5.4, 17, 13.4, 2.4, '#c2cce2')
    elif name == 'witch':
        s.poly([(1, 18.6), (12, 15), (23.6, 18.6), (12, 21)], '#33244e'); s.poly([(6.6, 17.6), (9, 9), (13, 4), (18, 1), (16, 6), (17.6, 17.6)], '#4b3672'); s.poly([(12, 6), (18, 1), (16, 6), (17.6, 17.6), (13, 17.6)], '#6d51a0')
        s.box(6.8, 14.4, 11, 2.6, '#ffa53c', clip=['#4b3672', '#6d51a0']); s.box(11, 14, 3, 3.4, '#ffe98a')
    elif name == 'cosy':
        s.poly([(5, 19), (6, 11), (12, 7), (18, 11), (19, 19)], '#3f8c86')
        for i, c in enumerate(('#ffd9c2', '#ef8a5f', '#ffd9c2')): s.box(4, 10 + i * 3, 16, 1.4, c, clip=['#3f8c86'])
        s.ell(12, 6, 2.8, 2.6, '#ef8a5f'); s.ell(12.6, 5.4, 1.6, 1.4, '#ffc9a0'); s.box(4, 18, 16, 1.6, '#2d6677')
    elif name == 'pixel_glasses':
        im = put(None, ['kkkkkkkkkkkkk', 'k kwkkk kwkkk', '  kkwkk kkwkk', '   kkk   kkk '], {'k': '#120c26', 'w': '#ffffff'})
        return im, (4, -4)
    elif name == 'nightcap':
        s.poly([(6, 18), (7.4, 10), (13, 7), (4, 5), (-1, 12), (1, 15), (4, 9.6), (10, 10), (17, 12), (18, 18)], '#6f9fe0'); s.poly([(6, 18), (8, 11), (12, 9), (17, 11), (18, 18)], '#a9c9f6')
        s.box(5, 16.6, 14, 2.8, '#fff6ec'); s.ell(1.6, 15, 2.4, 2.4, '#fff6ec')
    elif name == 'detective':
        s.poly([(3, 18), (6, 10.6), (12, 8), (18, 10.6), (21.6, 18)], '#8d6a4a'); s.poly([(12, 8), (18, 10.6), (21.6, 18), (12, 18)], '#b98f62')
        for x in range(4, 22, 4): s.line([(x, 8), (x + 1, 18)], 1, '#6b4a3a', False, clip=['#8d6a4a', '#b98f62'])
        s.box(4, 13, 17, 1, '#6b4a3a', clip=['#8d6a4a', '#b98f62']); s.poly([(1, 19), (6, 17), (18, 17), (24, 19.6), (12, 20)], '#6b4a3a'); s.ell(12, 8, 1.6, 1.2, '#d9b27c')
    elif name == 'crown':
        s.poly([(6, 18), (5, 9), (9, 13), (12, 7), (15, 13), (19, 9), (18, 18)], '#ffc04a', False); s.poly([(12, 7), (15, 13), (19, 9), (18, 18), (12, 18)], '#ffe07a', False); s.box(6, 16, 12, 2.4, '#e8893a')
        s.box(11, 15.6, 2, 2, '#ff5f7d')
    else:  # a space helmet goes around everything
        g = Sp(26, 26)
        g.ell(13, 13, 12.6, 12.4, '#dfe9ff'); g.ell(13, 13, 11.2, 11, '#7fc4f0')
        im = g.bake('#33406e', .3)
        a = np.array(im); inside = (a[..., :3] == hx('#7fc4f0')).all(-1); a[inside, 3] = 90
        im = Image.fromarray(a); d = ImageDraw.Draw(im)
        for p in ((7, 6), (8, 5), (9, 5), (6, 7), (6, 8), (10, 4)): d.point(p, fill=hx('#ffffff'))
        return im, (12, 7)
    return s.bake(DARK, .5), on


WORN = ['bow', 'thimble', 'witch', 'cosy', 'pixel_glasses', 'nightcap', 'detective', 'space_helmet', 'crown']


def awning(frame):
    """Throws whoever lands on it. Frame 1 is just after."""
    im = Image.new('RGBA', (64, 40), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    dip = 5 if frame else 0
    for x in range(64):
        y = round((3 if not frame else 2) + dip * math.sin(x / 63 * math.pi))
        light = x // 8 % 2
        d.line([(x, y), (x, y + 13)], fill=hx('#fff8e6' if light else '#35b58a'))
        d.line([(x, y), (x, y + 1)], fill=hx('#ffffff' if light else '#8ff0c0'))
        d.line([(x, y + 10), (x, y + 13)], fill=hx('#d8d3e0' if light else '#23866c'))
        if x % 8 not in (0, 7):
            d.line([(x, y + 14), (x, y + 16)], fill=hx('#d8d3e0' if light else '#23866c'))
    up = put(None, ['   w   ', '  www  ', ' wwwww ', 'wwwwwww', '  www  ', '  www  '], {'w': '#ffd34f'})
    im.alpha_composite(ringed(up, '#7a4a1c'), (27, 20 + dip))
    for x in (3, 60):
        d.line([(x, 17), (x, 39)], fill=hx('#6b4a6a')); d.line([(x + 1, 17), (x + 1, 39)], fill=hx('#b79ab8'))
    return im


def lift():
    """A pallet on a crane, which goes up and down."""
    im = Image.new('RGBA', (64, 30), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    d.rectangle([0, 0, 63, 5], fill=hx('#f0b26c')); d.line([(0, 0), (63, 0)], fill=hx('#ffe0a6')); d.line([(0, 5), (63, 5)], fill=hx('#8d5138'))
    for x in range(0, 64, 13):
        d.line([(x, 1), (x, 5)], fill=hx('#a8643c'))
    for x in (4, 27, 50):
        d.rectangle([x, 6, x + 9, 9], fill=hx('#8d5138'))
    d.rectangle([0, 10, 63, 13], fill=hx('#c98348')); d.line([(0, 10), (63, 10)], fill=hx('#f0b26c'))
    for x in (8, 32, 56):
        a = put(None, ['  y  ', ' yyy ', 'yyyyy', '     ', 'yyyyy', ' yyy ', '  y  '], {'y': '#ffd34f'})
        im.alpha_composite(a, (x - 2, 17))
    return im


def sign():
    """A board to write on, from a chain."""
    im = Image.new('RGBA', (100, 26), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    for x in (12, 87):
        for y in range(0, 6, 2):
            d.point((x, y), fill=hx('#fff0dc')); d.point((x + 1, y + 1), fill=hx('#8a5a4a'))
    d.rectangle([1, 5, 98, 25], fill=hx('#5b3140')); d.rectangle([0, 6, 99, 24], fill=hx('#5b3140')); d.rectangle([2, 7, 97, 23], fill=hx('#fff0d0')); d.line([(2, 23), (97, 23)], fill=hx('#dcb890'))
    for x in (4, 95):
        d.point((x, 9), fill=hx('#b8794a')); d.point((x, 21), fill=hx('#b8794a'))
    return im
