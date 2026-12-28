"""The workroom behind Aunt Odile's shop: what she left half made, and what moved in since.

Drawn with the same tools and at the same size as the shop, which it opens after."""
import math
import random

import numpy as np
from PIL import Image, ImageDraw

from laundry import hexes
from sewing import FINE, grain, shades, toned
from shop import FLOOR, HIGH, LINE, WIDE, blank, blob, plank, shaped, web

# Where each thing goes, from the back to the front.
AT = {
    'walls': (0, 0), 'boards': (0, FLOOR), 'skylight': (100, 2), 'threads': (8, 10), 'patterns': (102, 58), 'wardrobe': (208, 14),
    'tenant': (226, 34), 'rail': (2, 86), 'table': (62, 112), 'iron': (72, 99), 'radio': (134, 91), 'swan': (178, 78),
}


def forgotten():
    """Bare brick, bare boards and a lot of dust."""
    im = Image.new('RGBA', (WIDE, HIGH), '#5c5470')
    d = ImageDraw.Draw(im)
    dice = random.Random(9)
    for row in range(19):
        for x in range(-16 + row % 2 * 10, WIDE, 20):
            tone = dice.choice(['#665e7b', '#625a76', '#6c6482', '#5f5772'])
            d.rectangle([x, row * 8, x + 18, row * 8 + 6], fill=tone)
            d.line([x, row * 8, x + 18, row * 8], fill='#776f8d')
    for x, y, w, h in ((30, 6, 60, 40), (196, 60, 40, 60), (110, 90, 50, 34)):
        d.polygon([(x, y), (x + w * .7, y - 4), (x + w, y + h * .4), (x + w * .8, y + h), (x + w * .2, y + h * .9), (x - 5, y + h * .5)], fill='#7d7592')
    im.alpha_composite(grain(WIDE, HIGH - FLOOR, '5F5260', 27), (0, FLOOR))
    d.rectangle([0, FLOOR - 5, WIDE, FLOOR], fill='#4a4158'); d.line([0, FLOOR - 6, WIDE, FLOOR - 6], fill='#7b718c'); d.line([0, FLOOR, WIDE, FLOOR], fill=LINE)
    for y in (160, 176):
        d.line([0, y, WIDE, y], fill='#43384a')
    for x, y in ((60, 151), (150, 161), (100, 177), (230, 151), (270, 161)):
        d.line([x, y, x, y + 9], fill='#43384a')
    for x, y, s, side, down in ((0, 0, 38, 1, 1), (299, 0, 52, -1, 1)):
        web(d, x, y, s, side, down)
    return im


def shuttered(im, d):
    d.polygon([(110, 4), (192, 4), (200, 50), (102, 50)], fill='#3b3550', outline=LINE)
    for k in range(4):
        im.alpha_composite(plank(94, 11, '6F6272', 120 + k), (104 - k % 2 * 3, 4 + k * 12))


def pegs(im, d):
    im.alpha_composite(plank(88, 84, '6A5D6B', 130), (8, 10))
    for row in range(5):
        for col in range(9):
            d.line([14 + col * 9, 22 + row * 15, 16 + col * 9, 20 + row * 15], fill='#a79bb0', width=1)
    d.ellipse([57, 78, 64, 83], fill='#8d8498', outline=LINE)


def nailed(im, d):
    """A wardrobe somebody did not want opened."""
    im.alpha_composite(plank(84, 140, '67566A', 140), (208, 16)); d.line([250, 20, 250, 152], fill=LINE)
    for x in (214, 255):
        d.rectangle([x, 26, x + 31, 146], outline='#4a3d50')
    for y, lean in ((44, 9), (84, -7), (118, 4)):
        im.alpha_composite(plank(94, 11, '93808C', 150 + y).rotate(lean, Image.Resampling.NEAREST, expand=True), (203, y - 6))
        for x in (212, 286):
            d.rectangle([x, y + 4, x + 1, y + 5], fill='#ddd3e4')


def heap(im, d):
    """The table, under everything anybody ever put down."""
    im.alpha_composite(plank(146, 9, '776371', 160), (62, 126))
    for x in (68, 196):
        d.rectangle([x, 135, x + 6, 176], fill='#64525f', outline=LINE)
    for x, y, w, h in ((74, 104, 36, 23), (112, 110, 28, 17), (146, 98, 40, 29), (152, 84, 26, 15)):
        im.alpha_composite(plank(w, h, '8C7A84', 170 + x), (x, y)); d.rectangle([x + w // 2 - 2, y + 1, x + w // 2 + 1, y + h - 2], fill='#aa99a3')


def stand(im, d):
    d.line([198, 108, 198, 172], fill=LINE, width=3); d.line([186, 174, 210, 174], fill=LINE, width=3)
    im.alpha_composite(shaped(34, 60, blob((12, 2), (22, 2), (31, 16), (30, 40), (33, 57), (17, 59), (1, 57), (4, 38), (3, 16)), shades(.74, .10, .74), 5, .5, lambda x, y: 1.4 * np.cos(x / 2.6)), (182, 78))


OLD = {'skylight': shuttered, 'threads': pegs, 'wardrobe': nailed, 'table': heap, 'swan': stand}


def old(name):
    im = blank(WIDE, HIGH)
    OLD[name](im, ImageDraw.Draw(im))
    box = im.getbbox()
    return im.crop(box), box[:2]


def walls():
    """Painted boards in the blue she got cheap."""
    im = Image.new('RGBA', (WIDE, FLOOR), '#5b86a6')
    d = ImageDraw.Draw(im)
    dice = random.Random(3)
    for x in range(0, WIDE, 15):
        d.rectangle([x, 0, x + 14, FLOOR], fill=dice.choice(['#5f8bab', '#6691b0', '#5a85a5']))
        d.line([x, 0, x, FLOOR], fill='#426a8c'); d.line([x + 1, 0, x + 1, FLOOR], fill='#83abc4')
        for _ in range(3):
            y = dice.randrange(FLOOR); d.line([x + dice.randrange(4, 11), y, x + dice.randrange(4, 11), y + dice.randrange(4, 14)], fill='#54809f')
    for y, c in ((0, LINE), (1, '#f2d9b0'), (2, '#f2d9b0'), (3, '#c9a87c'), (4, LINE), (140, LINE), (141, '#fbe8c6'), (142, '#f2d9b0'), (143, '#f2d9b0'), (144, '#e0c093'), (145, '#e0c093'), (146, '#e0c093'), (147, '#c9a87c'), (148, '#c9a87c'), (149, LINE)):
        d.line([0, y, WIDE, y], fill=c)
    return im


def boards():
    im = grain(WIDE, HIGH - FLOOR, 'A9704E', 33)
    d = ImageDraw.Draw(im)
    d.rectangle([0, 0, WIDE, 3], fill='#754536')
    for y in (11, 27):
        d.line([0, y, WIDE, y], fill='#754536'); d.line([0, y + 1, WIDE, y + 1], fill='#cb9268')
    for x, y, h in ((60, 1, 10), (150, 12, 15), (100, 28, 21), (230, 1, 10), (270, 12, 15)):
        d.line([x, y, x, y + h], fill='#754536')
    # Pins, thread and the corners of things.
    dice = random.Random(8)
    for _ in range(26):
        x, y, c = dice.randrange(6, 290), dice.randrange(7, 47), dice.choice(['#f6d25a', '#ff8fb0', '#e6e2ee', '#7fd0c4', '#e8334a'])
        if dice.random() < .5:
            d.line([x, y, x + 3, y - 1], fill='#e6e2ee'); d.point((x + 3, y - 1), fill=c)
        else:
            d.arc([x, y, x + dice.randrange(5, 11), y + 4], 160, 380, fill=c)
    return im


def skylight():
    """A window in the slope of the roof, and the moon in it."""
    im = blank(102, 52)
    d = ImageDraw.Draw(im)
    d.polygon([(8, 0), (93, 0), (101, 50), (0, 50)], fill='#f2d9b0', outline=LINE)
    d.polygon([(13, 4), (88, 4), (95, 45), (6, 45)], fill=LINE)
    sky = blank(102, 52)
    s = ImageDraw.Draw(sky)
    for y in range(52):
        q = math.floor(y / 52 * 7 + y % 2 * .5) / 7
        s.line([0, y, 101, y], fill=tuple(int(a + (b - a) * q) for a, b in zip((0x2b, 0x2f, 0x6b), (0x7d, 0x6f, 0xb8))))
    dice = random.Random(5)
    for _ in range(22):
        s.point((dice.randrange(8, 94), dice.randrange(5, 34)), fill=dice.choice(['#fff6e4', '#c9c4f0']))
    s.ellipse([58, 9, 76, 27], fill='#fff3cf'); s.ellipse([62, 13, 66, 17], fill='#ecd9b2'); s.ellipse([68, 19, 71, 22], fill='#ecd9b2')
    s.polygon([(6, 45), (20, 34), (31, 45)], fill='#4c3f72'); s.polygon([(62, 45), (82, 32), (100, 45)], fill='#4c3f72'); s.rectangle([79, 26, 85, 38], fill='#4c3f72')
    # Someone who comes by at night to look at the buttons.
    s.polygon([(30, 45), (31, 35), (30, 30), (33, 33), (37, 33), (40, 30), (39, 36), (43, 45)], fill=LINE); s.point((33, 35), fill='#ffd34f'); s.point((37, 35), fill='#ffd34f')
    mask = Image.new('L', im.size); ImageDraw.Draw(mask).polygon([(14, 5), (87, 5), (94, 44), (7, 44)], fill=255)
    im.paste(sky, (0, 0), mask)
    for a, b in (((38, 4), (35, 45)), ((63, 4), (66, 45)), ((10, 24), (91, 24))):
        d.line([a, b], fill='#f2d9b0', width=2)
    return im


def threads():
    """Every colour there is, and one there should not be."""
    im = plank(88, 84, '9C6240', 131)
    d = ImageDraw.Draw(im)
    tones = ['e8334a', 'f0703a', 'f4b52e', '9ccb4a', '3f9e4e', '35b0a6', '2f8fe0', '5a5fd0', 'a04fc4']
    dice = random.Random(6)
    for row in range(5):
        y = 5 + row * 15
        d.rectangle([3, y - 2, 84, y + 11], fill='#5e3429')
        for col, tone in enumerate(tones):
            x = 5 + col * 9; r = np.array(toned(hexes(tone), (1.28, 1.1, .95, .8, .62)[row]))
            if (row, col) == (2, 6):
                d.rectangle([x + 1, y + 9, x + 5, y + 10], fill='#e0b27a'); continue
            d.rectangle([x, y, x + 6, y + 10], fill=LINE)
            d.rectangle([x, y, x + 6, y + 1], fill='#f6e2bd'); d.rectangle([x, y + 9, x + 6, y + 10], fill='#e0b27a')
            for k in range(2, 9):
                for u in range(1, 6):
                    light = (1.22, 1.1, 1, .88, .74)[u - 1] * (1 if k % 2 else .86)
                    d.point((x + u, y + k), fill=tuple(int(min(255, v * light)) for v in r))
        im.alpha_composite(plank(84, 4, 'D9985A', 180 + row), (2, y + 11))
    d.line([(47, 46), (47, 58), (50, 68), (46, 80)], fill='#2f8fe0')
    return im


def patterns():
    """Paper shapes for people with a number of arms."""
    im = blank(74, 48)
    d = ImageDraw.Draw(im)
    for x, y, w, h, lean, tone in ((0, 4, 32, 38, -4, '#f4e3c0'), (26, 0, 26, 34, 3, '#fbeed2'), (46, 8, 26, 34, -2, '#efd9b0')):
        page = Image.new('RGBA', (w, h), tone); q = ImageDraw.Draw(page); q.rectangle([0, 0, w - 1, h - 1], outline='#a98a62')
        if x == 0:
            for k in range(3):
                q.arc([4, 8 + k * 8, 15, 18 + k * 8], 90, 270, fill='#4a6fa0'); q.arc([16, 8 + k * 8, 27, 18 + k * 8], 270, 90, fill='#4a6fa0')
            q.rectangle([12, 6, 19, 33], outline='#4a6fa0')
        elif x == 26:
            q.polygon([(9, 5), (16, 5), (21, 28), (4, 28)], outline='#c83f55'); q.line([12, 8, 12, 26], fill='#e79aa4')
        else:
            q.ellipse([5, 6, 20, 21], outline='#4a6fa0'); q.ellipse([9, 10, 16, 17], outline='#4a6fa0'); q.line([4, 27, 21, 27], fill='#c83f55')
        page = page.rotate(lean, Image.Resampling.NEAREST, expand=True); im.alpha_composite(page, (x, y))
        d.ellipse([x + w // 2, y + 2, x + w // 2 + 3, y + 5], fill='#e8334a', outline=LINE)
    return im


def wardrobe():
    im = plank(84, 142, '7A3F3A', 141)
    d = ImageDraw.Draw(im)
    im.alpha_composite(plank(84, 11, 'A65C48', 142), (0, 0)); im.alpha_composite(plank(84, 9, 'A65C48', 143), (0, 131))
    # The dark inside, then a door that is shut and one that is not.
    d.rectangle([6, 13, 77, 129], fill='#1c1230', outline=LINE)
    d.line([8, 24, 44, 24], fill='#c98a4b')
    for x, c in ((10, '8a4fc4'), (17, '2f6f73'), (24, 'b83a52')):
        d.rectangle([x, 28, x + 6, 96], fill=toned(hexes(c), .5), outline='#120a20'); d.line([x + 3, 24, x + 3, 28], fill='#8f8798')
    im.alpha_composite(plank(37, 116, '94493F', 144), (41, 13))
    for y, h in ((19, 44), (69, 52)):
        d.rectangle([47, y, 71, y + h], outline='#5b2a30'); d.line([48, y + h + 1, 72, y + h + 1], fill='#c57a5e'); d.line([72, y + 1, 72, y + h + 1], fill='#c57a5e')
        d.polygon([(59, y + 8), (67, y + h // 2), (59, y + h - 8), (51, y + h // 2)], fill='#a65c48', outline='#5b2a30')
    d.ellipse([42, 66, 46, 70], fill='#ffd34f', outline=LINE)
    left = plank(9, 116, '94493F', 145); im.alpha_composite(left, (0, 13)); d.line([8, 14, 8, 128], fill='#c57a5e')
    # The crest is a button. Of course it is.
    d.ellipse([34, -6, 49, 9], fill='#e9b44c', outline=LINE); d.point((39, 2), fill=LINE); d.point((44, 2), fill=LINE); d.point((39, 5), fill=LINE); d.point((44, 5), fill=LINE)
    return im


def tenant():
    """It was there before the wardrobe. It likes to be asked."""
    im = blank(40, 110)
    fur = shades(.76, .42, .46)
    fuzz = lambda x, y: .9 * np.cos(x * 1.7 + np.sin(y * .7) * 2)
    im.alpha_composite(shaped(40, 110, blob((3, 12), (8, 4), (14, 3), (20, 9), (22, 26), (21, 60), (23, 108), (1, 108), (2, 50)), fur, 7, .55, fuzz))
    d = ImageDraw.Draw(im)
    for x, y, r in ((6, 14, 4), (15, 12, 5), (10, 23, 3)):
        d.ellipse([x - r + 2, y - r, x + r + 2, y + r], fill='#fff3b0', outline=LINE); d.ellipse([x + 2, y - 1, x + 4, y + 1], fill=LINE)
    d.arc([5, 24, 19, 36], 20, 160, fill='#1c1230', width=2)
    for x in (9, 14):
        d.polygon([(x, 34), (x + 2, 34), (x + 1, 37)], fill='#fff6e4')
    # One long arm, round the door, with a cup of tea.
    im.alpha_composite(shaped(40, 110, blob((12, 48), (22, 46), (30, 50), (32, 57), (29, 63), (25, 62), (26, 56), (22, 53), (13, 56)), fur, 3, .55, fuzz))
    d.rounded_rectangle([24, 62, 34, 71], 2, fill='#fff6e4', outline=LINE); d.arc([32, 64, 38, 69], 260, 100, fill='#fff6e4'); d.rectangle([26, 65, 32, 66], fill='#e8334a')
    for x in (27, 31):
        d.line([(x, 58), (x + 1, 55), (x, 52)], fill='#efe9f6')
    return im


def rail():
    """Half a lobster, most of a moon and all of a ghost."""
    im = blank(66, 98)
    d = ImageDraw.Draw(im)
    for x in (4, 60):
        d.rectangle([x, 4, x + 2, 92], fill='#c9a24a', outline=LINE); d.ellipse([x - 2, 91, x + 4, 97], fill='#4a4158', outline=LINE)
    d.rectangle([3, 3, 63, 5], fill='#ffd97a', outline=LINE); d.rectangle([4, 84, 62, 86], fill='#c9a24a', outline=LINE)
    for x in (15, 32, 50):
        d.line([(x, 4), (x, 9)], fill='#e6e2ee'); d.line([(x - 6, 13), (x, 9), (x + 6, 13)], fill='#e6e2ee')
    folds = lambda x, y: 1.3 * np.cos(x * 1.1)
    ghost = shaped(66, 98, blob((43, 14), (50, 10), (57, 14), (60, 40), (61, 70), (56, 67), (52, 73), (48, 67), (42, 72), (41, 40)), shades(.70, .10, .97), 5, .5, folds); im.alpha_composite(ghost)
    d.ellipse([46, 20, 49, 25], fill=LINE); d.ellipse([53, 20, 56, 25], fill=LINE)
    red = shades(.01, .74, .90)
    for k in range(6):
        im.alpha_composite(shaped(66, 98, lambda q, big, k=k: q.rounded_rectangle(big(8 + k * .5, 14 + k * 8, 23 - k * .5, 24 + k * 8), 4 * FINE, fill=255), red, 4, .55))
    for flip, x in ((1, 5), (-1, 26)):
        im.alpha_composite(shaped(66, 98, blob((x, 26), (x + 3 * flip, 34), (x + 1 * flip, 46), (x - 4 * flip, 50), (x - 5 * flip, 42), (x - 2 * flip, 36)), red, 3, .5))
    im.alpha_composite(shaped(66, 98, blob((9, 60), (15, 58), (22, 60), (26, 70), (15, 74), (5, 70)), red, 4, .55, folds))
    # The moon is a hat. It is worn over one ear.
    crescent = [(33 + 11 * math.cos(math.radians(a)), 25 + 11 * math.sin(math.radians(a))) for a in range(70, 291, 20)]
    crescent += [(38 + 9 * math.cos(math.radians(a)), 25 + 9 * math.sin(math.radians(a))) for a in range(280, 79, -20)]
    im.alpha_composite(shaped(66, 98, blob(*crescent), shades(.13, .52, .99), 4, .55)); d.point((26, 23), fill=LINE); d.line([25, 29, 27, 30], fill=LINE)
    im.alpha_composite(shaped(66, 98, blob((28, 40), (38, 40), (42, 62), (38, 78), (28, 78), (24, 62)), shades(.65, .55, .55), 4, .5, folds))
    for x, y in ((30, 50), (36, 58), (29, 66), (35, 72)):
        d.point((x, y), fill='#ffe48a'); d.point((x + 1, y), fill='#ffe48a'); d.point((x, y + 1), fill='#ffe48a')
    return im


def swan():
    """For an opera. One wing is still to do."""
    im = blank(46, 98)
    d = ImageDraw.Draw(im)
    d.rectangle([21, 66, 24, 90], fill='#a5673c', outline=LINE)
    for a in (8, 37):
        d.line([(22, 86), (a, 95)], fill=LINE, width=4); d.line([(22, 86), (a, 95)], fill='#c98a4b', width=2)
    white, shade = shades(.60, .10, .99), shades(.62, .16, .92)
    im.alpha_composite(shaped(46, 98, blob((17, 20), (28, 20), (33, 28), (30, 42), (31, 48), (14, 48), (15, 42), (12, 28)), shades(.10, .28, .96), 7, .6))
    folds = lambda x, y: 1.5 * np.cos((x - 22) * .9) * np.clip((y - 44) / 14, 0, 1)
    im.alpha_composite(shaped(46, 98, blob((14, 45), (31, 45), (42, 58), (45, 70), (36, 69), (30, 75), (22, 70), (14, 75), (8, 69), (0, 70), (4, 57)), white, 6, .55, folds))
    for k in range(4):
        im.alpha_composite(shaped(46, 98, blob((16, 24 + k * 4), (10, 26 + k * 5), (2, 34 + k * 6), (1, 39 + k * 6), (9, 36 + k * 5), (17, 30 + k * 4)), white if k % 2 else shade, 3, .5))
    # The neck goes round and looks at whoever is late.
    im.alpha_composite(shaped(46, 98, blob((21, 26), (20, 16), (24, 8), (31, 3), (38, 5), (39, 11), (34, 12), (31, 9), (27, 12), (26, 18), (28, 27)), white, 3, .55))
    d.polygon([(38, 6), (45, 10), (38, 11)], fill='#ff9a3c', outline=LINE); d.point((35, 7), fill=LINE); d.point((36, 7), fill=LINE)
    d.rectangle([14, 43, 31, 46], fill='#e9b44c', outline=LINE)
    for a, b in (((30, 26), (34, 29)), ((31, 31), (35, 34)), ((30, 36), (34, 39))):
        d.line([a, b], fill='#e8334a')
    return im


def table():
    """Big enough to cut out a sail. It has been done."""
    im = blank(146, 66)
    d = ImageDraw.Draw(im)
    for x in (8, 130):
        im.alpha_composite(plank(8, 48, '8F5638', 200 + x), (x, 16))
    im.alpha_composite(plank(118, 6, '8F5638', 203), (14, 46))
    for x, w, c, m in ((22, 34, '#2f6f73', '#6fb3a4'), (58, 30, '#c83f55', '#f49ab0'), (90, 32, '#6a4fa0', '#b79ae0')):
        d.rounded_rectangle([x, 37, x + w, 45], 3, fill=c, outline=LINE); d.line([x + 3, 39, x + w - 3, 39], fill=m); d.ellipse([x + w - 7, 38, x + w - 1, 44], fill='#f6e2bd', outline=LINE)
    im.alpha_composite(plank(146, 12, 'D9985A', 204), (0, 6)); im.alpha_composite(plank(146, 5, 'B87445', 205), (0, 17))
    # Cloth that falls off the front, chalk lines and all.
    folds = lambda x, y: 1.3 * np.cos(x * .55) * np.clip((y - 10) / 8, 0, 1)
    im.alpha_composite(shaped(146, 66, blob((36, 6), (92, 5), (98, 12), (96, 32), (84, 30), (72, 35), (60, 30), (46, 34), (34, 29), (31, 12)), shades(.93, .46, .96), 4, .4, folds))
    for x in range(42, 90, 6):
        d.line([x, 9, x + 3, 9], fill='#fff6e4')
    # Scissors.
    d.line([(104, 12), (118, 8)], fill='#e6e2ee', width=2); d.line([(104, 8), (118, 12)], fill='#c5bfd2', width=2)
    for y in (4, 11):
        d.ellipse([118, y, 124, y + 5], outline='#e8334a', width=2)
    d.rectangle([127, 1, 136, 9], fill='#e8334a', outline=LINE)
    for x, y in ((128, -1), (131, 0), (134, -1)):
        d.line([x, y + 1, x, y + 3], fill='#e6e2ee')
    return im


def iron():
    """Heavy, hot and older than the plug."""
    im = blank(28, 24)
    d = ImageDraw.Draw(im)
    im.alpha_composite(shaped(28, 24, blob((2, 20), (5, 13), (14, 9), (23, 10), (25, 20)), shades(.64, .22, .50), 5, .6)); d.line([3, 20, 25, 20], fill='#e6e2ee')
    d.rounded_rectangle([8, 3, 23, 7], 2, fill='#a5503f', outline=LINE); d.line([10, 7, 10, 11], fill=LINE, width=2); d.line([21, 7, 21, 11], fill=LINE, width=2); d.line([10, 4, 20, 4], fill='#dd8a6a')
    return im


def radio():
    im = blank(36, 30)
    im.alpha_composite(plank(34, 22, 'C0703F', 211), (1, 7))
    d = ImageDraw.Draw(im)
    d.line([28, 7, 34, 0], fill='#e6e2ee'); d.rounded_rectangle([4, 10, 18, 25], 3, fill='#f2d9b0', outline=LINE)
    for y in range(12, 24, 2):
        d.line([6, y, 16, y], fill='#a98a62')
    d.rectangle([21, 10, 31, 15], fill='#ffe48a', outline=LINE); d.line([26, 11, 26, 14], fill='#e8334a')
    for x in (22, 28):
        d.ellipse([x, 19, x + 4, 23], fill='#f2d9b0', outline=LINE)
    return im


def glow():
    """The moon, down through the skylight and over the table."""
    w, h = 220, 176
    y, x = np.mgrid[:h, :w]
    middle, half = 110 + (y - 6) * .1, 40 + y * .34
    level = np.clip(1.25 - np.abs(x - middle) / half, 0, 1) ** .8 * np.clip(1.2 - y / h, 0, 1) * 4.5
    dither = np.array([[0, .5], [.75, .25]])[y % 2, x % 2]
    a = np.zeros((h, w, 4), np.uint8)
    a[..., :3] = hexes('CFE0FF'); a[..., 3] = np.floor(level + dither) * 12
    return Image.fromarray(a)


THINGS = {'walls': walls, 'boards': boards, 'skylight': skylight, 'threads': threads, 'patterns': patterns, 'wardrobe': wardrobe, 'tenant': tenant, 'rail': rail, 'swan': swan, 'table': table, 'iron': iron, 'radio': radio}


def sheet():
    """Like the shop's: everything is anchored to the corner of the room."""
    out = [('room', forgotten(), (0, 0)), ('glow', glow(), (40, 6))]
    out += [(name, draw(), AT[name]) for name, draw in THINGS.items()]
    out += [(f'old_{name}', *old(name)) for name in OLD]
    return [(name, im, [(-x, -y)]) for name, im, (x, y) in out]


def room(back):
    found = {name: (im, (-points[0][0], -points[0][1])) for name, im, points in sheet()}
    im = found['room'][0].copy()
    for name in AT:
        there = name if name in back else f'old_{name}'
        if there in found:
            im.alpha_composite(*found[there])
    im.alpha_composite(*found['glow']) if 'skylight' in back else im.alpha_composite(Image.new('RGBA', im.size, (34, 24, 66, 96)))
    return im


if __name__ == '__main__':
    import sys
    half = {'table', 'skylight', 'walls', 'threads', 'boards', 'rail'}
    out = Image.new('RGB', (1812, 1200), '#fff')
    for k, back in enumerate((set(), half, set(AT))):
        scale = 2 if k < 2 else 4
        out.paste(room(back).convert('RGB').resize((300 * scale, 200 * scale), 0), (0 if k < 2 else 612, k * 412 if k < 2 else 0))
    out.save(sys.argv[1])
