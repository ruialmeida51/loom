"""The hardest pictures of Quiet Colours: more than a thousand pieces, and shades that are closer
still. Each is full of small things, so that there is something to find in every corner."""
import numpy as np

from brushes import curve

LIBRARY = {
    "wall": "#2b2440", "wood": "#5a3630", "woodlit": "#8a5640", "woodshade": "#38222c", "night": "#1f2c5c", "nightlit": "#3b539a", "moon": "#fbf1cf", "star": "#c9d4f4",
    "red": "#a33a3e", "wine": "#6e2740", "orange": "#cf7038", "ochre": "#dca548", "green": "#3f7356", "moss": "#7f9455", "teal": "#2f7480", "blue": "#3d5b9c", "violet": "#6f5596", "rose": "#c97a8c", "cream": "#ecd9b0", "grey": "#77808f",
    "lamp": "#ffd77a", "lamplit": "#fff3c4", "rug": "#8f3448", "ruglit": "#c25a58", "rugblue": "#36507e", "floor": "#7a4a38", "floorlit": "#a3694a", "chair": "#2f6658", "chairlit": "#569278", "cat": "#241c30", "leaf": "#4f8a5c",
}
BOOKS = ("red", "wine", "orange", "ochre", "green", "moss", "teal", "blue", "violet", "rose", "cream", "grey")


def fill_shelf(p, c, x, y, wide, high):
    """A shelf of them, standing, leaning and lying on their sides."""
    r, end, before = p.random, x + wide, None
    while x < end - 5:
        tone = [b for b in BOOKS if b != before][r.integers(len(BOOKS) - 1)]
        before = tone
        if r.random() < .1 and end - x > 24:
            for k in range(4):
                p.box(x, y + high - 6 * (k + 1), 21 - k * 2, 6, c[BOOKS[(r.integers(12) + k * 5) % 12]])
            x += 23
            continue
        thick, tall = r.uniform(5.2, 9.4), high * r.uniform(.68, .97)
        thick = min(thick, end - x)
        lean = 5 if r.random() < .08 and end - x > 16 else 0
        top = y + high - tall
        p.shape([(x + lean, top), (x + lean + thick, top), (x + thick, y + high), (x, y + high)], c[tone])
        mark = "ochre" if tone not in ("ochre", "cream") else "wine"
        if r.random() < .55 and thick > 6 and not lean:
            p.box(x, top + tall * .2, thick, 4, c[mark])
        x += thick + lean


def library(p):
    """A library at night, books from the floor to the ceiling."""
    c = LIBRARY
    p.box(-5, -5, 370, 650, c["wall"])
    for left, wide in ((-14, 122), (252, 122)):
        p.box(left, -5, wide, 512, c["woodshade"])
        for row in range(11):
            y = 2 + row * 45
            fill_shelf(p, c, left + 8, y, wide - 16, 38)
            p.box(left + 4, y + 38, wide - 8, 6, c["woodlit"])
        p.box(left, -5, 8, 512, c["wood"]); p.box(left + wide - 8, -5, 8, 512, c["wood"])
        p.box(left + wide - 8, -5, 3.6, 512, c["woodlit"])
    # The window in the middle, with a town asleep behind it.
    p.arch(112, 24, 136, 268, c["woodlit"]); p.arch(119, 32, 122, 256, c["night"])
    glass = p.cover(lambda b: b.arch(119, 32, 122, 256, "#ffffff"))
    with p.within(glass):
        p.bands([c["night"], c["nightlit"], c["blue"]], [-20, 128, 206], sway=5, long=90)
        p.round(204, 92, 22, 22, c["moon"]); p.round(197, 87, 5, 5, c["cream"]); p.round(210, 99, 6, 5, c["cream"])
        for k in range(26):
            p.round(p.random.uniform(120, 240), p.random.uniform(40, 200), 2.8, 2.8, c["star"])
        p.cloud(148, 142, 30, 11, c["star"], c["nightlit"]); p.cloud(222, 178, 26, 10, c["star"], c["nightlit"])
        for k in range(9):
            x, tall = 112 + k * 16, p.random.uniform(26, 66)
            p.box(x, 290 - tall, 16, tall, c["wall" if k % 2 else "cat"])
            p.shape([(x - 2, 290 - tall), (x + 8, 278 - tall), (x + 18, 290 - tall)], c["wine"])
            for w in range(int(tall // 14)):
                p.box(x + 3 + 6 * (w % 2), 296 - tall + w * 12, 5, 7, c["lamp"])
    for x in (156, 199):
        p.box(x, 34, 4.6, 256, c["woodlit"])
    for y in (118, 176, 234):
        p.box(118, y, 124, 4.6, c["woodlit"])
    p.box(104, 288, 152, 9, c["wood"]); p.box(104, 287, 152, 4, c["woodlit"])
    # Below the window more books, and what somebody left on top.
    p.box(108, 297, 144, 210, c["woodshade"])
    for row in range(4):
        fill_shelf(p, c, 114, 302 + row * 50, 132, 41); p.box(110, 343 + row * 50, 140, 7, c["woodlit"])
    plant(p, c, 132, 288, 26); plant(p, c, 236, 288, 18)
    p.round(178, 272, 14, 14, c["teal"]); p.shape([(168, 266), (178, 262), (186, 270), (178, 280), (170, 276)], c["moss"]); p.box(174, 285, 8, 4, c["ochre"])
    # The floor, a rug and a ladder.
    p.box(-5, 506, 370, 140, c["floor"])
    for row in range(7):
        for k in range(-1, 7):
            p.box(k * 62 + (row % 2) * 31, 506 + row * 20, 58, 9, c["floorlit"])
    p.round(180, 588, 168, 42, c["rug"]); p.round(180, 588, 150, 36, c["rugblue"]); p.round(180, 588, 132, 30, c["ruglit"]); p.round(180, 588, 92, 20, c["rug"])
    for k in range(26):
        a = k * 6.2832 / 26
        p.round(180 + 141 * np.cos(a), 588 + 33 * np.sin(a), 5, 3.6, c["cream" if k % 2 else "ochre"])
    for k in range(14):
        a = k * 6.2832 / 14
        p.petal(180 + 60 * np.cos(a), 588 + 13 * np.sin(a), a, 26, 9, c["ochre"])
    p.ribbon([(36, 540), (88, 20)], [7, 7], c["ochre"], bent=False); p.ribbon([(70, 546), (112, 20)], [7, 7], c["ochre"], bent=False)
    for k in range(15):
        t = k / 15
        p.ribbon([(38 + 50 * t, 520 - 490 * t), (71 + 40 * t, 524 - 494 * t)], [6, 6], c["cream"], bent=False)
    # Somebody's chair, the lamp and the one who owns it all.
    p.smooth([(222, 420), (262, 400), (304, 420), (310, 520), (298, 566), (228, 566), (214, 520)], c["chair"])
    p.smooth([(232, 430), (262, 414), (294, 430), (296, 506), (230, 506)], c["chairlit"])
    for x, y in ((248, 440), (276, 440), (262, 462), (248, 484), (276, 484)):
        p.round(x, y, 3.4, 3.4, c["ochre"])
    p.smooth([(228, 508), (296, 508), (304, 540), (220, 540)], c["leaf"])
    p.round(220, 520, 13, 17, c["chair"]); p.round(306, 520, 13, 17, c["chair"]); p.round(218, 514, 9, 9, c["chairlit"]); p.round(304, 514, 9, 9, c["chairlit"])
    p.box(226, 564, 7, 18, c["woodshade"]); p.box(292, 564, 7, 18, c["woodshade"])
    p.smooth([(240, 520), (250, 492), (272, 488), (288, 506), (286, 526), (262, 532)], c["cat"])
    p.round(248, 498, 13, 11, c["cat"]); p.shape([(237, 494), (238, 480), (247, 489)], c["cat"]); p.shape([(250, 489), (259, 480), (259, 495)], c["cat"])
    p.round(243, 498, 2.8, 2.8, c["lamp"]); p.round(253, 498, 2.8, 2.8, c["lamp"])
    p.box(324, 424, 6, 150, c["ochre"]); p.round(327, 576, 20, 6, c["woodlit"])
    p.shape([(300, 428), (314, 384), (340, 384), (354, 428)], c["lamp"]); p.shape([(306, 428), (318, 384), (328, 384), (324, 428)], c["lamplit"])
    # What did not go back on its shelf.
    for x, y, many in ((132, 566, 6), (172, 612, 4), (24, 604, 5), (336, 622, 4)):
        for k in range(many):
            p.box(x - 20 + (k * 7) % 5, y - k * 7, 40 - k * 2, 7, c[BOOKS[(k * 5 + int(x)) % 12]])
    p.shape([(184, 540), (208, 532), (208, 546), (184, 554)], c["cream"]); p.shape([(208, 532), (230, 542), (230, 556), (208, 546)], c["lamplit"])


def plant(p, c, x, y, size):
    p.shape([(x - size * .4, y - size * .5), (x + size * .4, y - size * .5), (x + size * .28, y), (x - size * .28, y)], c["orange"])
    for k in range(9):
        p.petal(x, y - size * .5, -3 + k * .36, size * (1 + .3 * (k % 2)), size * .4, c[("leaf", "moss", "green")[k % 3]])


REEF = {
    "sea1": "#7fd0d8", "sea2": "#48aabf", "sea3": "#2a7fa6", "sea4": "#1d5788", "sea5": "#173c68", "light": "#c4eee6", "sand": "#e8d3a0", "sandshade": "#c2a273", "rock": "#4a4468", "rocklit": "#77709a",
    "coral1": "#d9475a", "coral2": "#f2795f", "coral3": "#fbb08a", "pink1": "#c04e8c", "pink2": "#ec8fb8", "violet1": "#6a4a9e", "violet2": "#a383cf", "gold1": "#e0993a", "gold2": "#fbd06a", "green1": "#2d7a5e", "green2": "#66b07a", "green3": "#b3d98a",
    "white": "#fff7e6", "ink": "#22223e", "turtle": "#5b7a3f", "turtlelit": "#9bb35c", "blue": "#3565c9",
}


def reef(p):
    """A reef at noon, and everybody who lives there."""
    c = REEF
    r = p.random
    p.bands([c["sea1"], c["sea2"], c["sea3"]], [-20, 76, 178], sway=8, long=170)
    for x, wide, lean in ((40, 26, 90), (120, 18, 70), (196, 30, 80), (280, 20, 60)):
        p.shape([(x, -5), (x + wide, -5), (x + wide * 1.6 + lean, 300), (x + lean, 300)], c["sea1" if wide > 20 else "light"])
    p.bands([c["sea4"], c["sea5"]], [286, 430], sway=8, long=170)
    for k in range(34):
        p.lens(r.uniform(0, 360), 4 + k * 1.9, r.uniform(16, 44), 3.6, c[("light", "white", "sea2")[k % 3]])
    for k in range(60):
        x, y = r.uniform(0, 360), r.uniform(80, 420)
        p.lens(x, y, r.uniform(12, 30), 3.4, c[("sea2", "sea1", "sea3", "sea4")[min(3, int(y // 120))]])
    # Far rocks, then a wall of coral on either side.
    p.land([(-20, 420), (40, 372), (96, 410), (160, 452), (230, 430), (290, 380), (380, 402)], c["sea5"])
    for x in range(-6, 380, 26):
        p.crown(x, 424 + 18 * np.sin(x / 40), 22, 17, [c["sea5"], c["rock"], c["rocklit"]], 5)
    school(p, c); turtle(p, c, 128, 206)
    p.land([(-20, 520), (60, 548), (150, 566), (230, 560), (310, 536), (380, 512)], c["sandshade"])
    p.land([(-20, 566), (80, 584), (190, 592), (290, 580), (380, 562)], c["sand"])
    for x, y, w, h in ((14, 520, 50, 66), (344, 508, 54, 76), (92, 556, 40, 36), (276, 550, 42, 40), (186, 574, 34, 24)):
        p.rock(x, y, w, h, [c["ink"], c["rock"], c["rocklit"]])
    for x, y, s, tones in ((40, 470, 116, ("coral1", "coral2")), (322, 452, 128, ("violet1", "violet2")), (110, 540, 82, ("gold1", "gold2")), (262, 530, 88, ("pink1", "pink2")), (356, 560, 80, ("coral1", "coral3")), (4, 566, 74, ("pink1", "pink2"))):
        branches(p, c, x, y + 20, s, tones)
    for x, y, s in ((186, 520, 60), (226, 566, 44), (66, 590, 46)):
        fan(p, c, x, y + 34, s)
    for x, y, s, tones in ((150, 588, 24, ("green1", "green2", "green3")), (300, 598, 30, ("coral1", "coral2", "coral3")), (22, 618, 30, ("violet1", "violet2", "pink2")), (228, 620, 26, ("gold1", "gold2", "white"))):
        brain(p, c, x, y, s, tones)
    for x, y, s in ((112, 612, 1), (346, 624, 1.1), (268, 628, .8)):
        anemone(p, c, x, y, s)
    for k in range(18):
        x = 4 + k * 21
        for lean in (-.16, .12):
            p.petal(x, 652, -1.57 + lean + r.uniform(-.1, .1), r.uniform(34, 74), 9, c[("green1", "green2", "green3")[(k + (lean > 0)) % 3]], point=.9)
    for x, y, a in ((180, 612, .3), (60, 556, 1.1), (318, 566, .7)):
        for k in range(5):
            p.petal(x, y, a + k * 1.2566, 17, 11, c["coral2" if k % 2 else "coral3"], point=.4)
        p.round(x, y, 4, 4, c["gold2"])
    for x, y, s, way, tones in ((250, 262, 1.5, -1, ("gold2", "ink", "white")), (76, 330, 1.2, 1, ("blue", "gold2", "ink")), (300, 340, 1.1, -1, ("coral2", "white", "ink")), (176, 398, 1.3, 1, ("pink2", "violet1", "white")), (226, 470, .95, -1, ("coral2", "white", "ink")), (320, 160, 1.1, -1, ("blue", "gold2", "ink")), (58, 124, 1, 1, ("gold2", "white", "ink")), (150, 476, .9, 1, ("coral2", "white", "ink"))):
        fish(p, c, x, y, s, way, tones)
    for x, y, s in ((286, 70, 1.1), (332, 236, .8), (196, 116, .7)):
        jelly(p, c, x, y, s)
    for k in range(34):
        x, y = ((96, 300, 214, 30)[k % 4] + r.uniform(-14, 14), 60 + k * 12 % 420)
        p.round(x, y, 3.6, 3.6, c["white" if k % 3 else "light"])


def branches(p, c, x, y, size, tones):
    def grow(x, y, angle, long, wide, depth):
        ex, ey = x + long * np.cos(angle), y + long * np.sin(angle)
        for tone, share in ((tones[0], 1), (tones[1], .46)):
            shift = 0 if share == 1 else -wide * .16
            p.ribbon([(x + shift, y), (ex + shift, ey)], [wide * share, wide * share * .8], c[tone], bent=False)
        p.round(ex, ey, wide * .52, wide * .52, c[tones[1]])
        if depth:
            for turn in (-.52, .1, .6):
                grow(ex, ey, angle + turn + p.random.uniform(-.14, .14), long * .74, max(wide * .78, 6), depth - 1)
    for turn in (-.5, 0, .5):
        grow(x + turn * size * .2, y, -1.57 + turn, size * .4, size * .12, 2)


def fan(p, c, x, y, size):
    p.petal(x, y, -1.57, size * 1.4, size * 1.5, c["violet1"], point=.05)
    for k in range(9):
        a = -2.45 + k * .22
        p.ribbon([(x, y), (x + size * 1.2 * np.cos(a), y + size * 1.2 * np.sin(a))], [7, 4.4], c["pink2" if k % 2 else "violet2"], bent=False)
    for reach in (.5, .82, 1.12):
        line = [(x + size * reach * np.cos(a), y + size * reach * np.sin(a)) for a in np.linspace(-2.4, -.74, 9)]
        p.ribbon(line, [4.2, 4.2], c["pink1"])


def brain(p, c, x, y, size, tones):
    p.round(x, y, size, size * .8, c[tones[0]])
    for k in range(5):
        for m in range(6 - abs(k - 2)):
            wide = size * .3
            px, py = x + (m - (5 - abs(k - 2)) / 2) * wide * 1.06, y - size * .58 + k * size * .3
            p.round(px, py, wide * .46, size * .12, c[tones[1 if (k + m) % 3 else 2]])


def anemone(p, c, x, y, s):
    p.round(x, y + 8 * s, 24 * s, 12 * s, c["pink1"])
    for k in range(13):
        a = -2.9 + k * .215
        p.petal(x, y + 4, a, (34 + 8 * (k % 2)) * s, 8.5 * s, c["pink2" if k % 2 else "coral3"], point=.1)
        p.round(x + (34 + 8 * (k % 2)) * s * np.cos(a), y + 4 + (34 + 8 * (k % 2)) * s * np.sin(a), 3.7 * s, 3.7 * s, c["white"])


def fish(p, c, x, y, s, way, tones):
    at = lambda points: [(x + a * s * way, y + b * s) for a, b in points]
    p.shape(at([(-16, 0), (-31, -12), (-26, 0), (-31, 12)]), c[tones[1]])
    p.smooth(at([(-6, -10), (4, -21), (12, -11)]), c[tones[2]]); p.smooth(at([(-4, 10), (4, 19), (8, 9)]), c[tones[2]])
    p.smooth(at([(22, 1), (13, -10), (-4, -13), (-18, -3), (-18, 3), (-4, 12), (13, 10)]), c[tones[0]])
    p.shape(at([(6, -12), (12, -11), (11, 11), (5, 12)]), c[tones[1]]); p.shape(at([(-9, -10), (-4, -12), (-5, 11), (-10, 9)]), c[tones[1]])
    p.round(x + 15.5 * s * way, y - 2.4 * s, 3.3, 3.3, c["white"]); p.round(x + 16 * s * way, y - 2.4 * s, 1.8, 1.8, c["ink"])


def school(p, c):
    for k in range(30):
        t = k / 30
        x, y = 206 + 150 * t + 14 * np.sin(k * 2.1), 292 - 120 * t + 20 * np.cos(k * 1.7)
        p.lens(x, y, 11, 4.6, c["white" if k % 3 else "gold2"], lean=-.2); p.shape([(x - 8, y + 2), (x - 16, y - 4), (x - 15, y + 7)], c["sea1"])


def turtle(p, c, x, y):
    for a, long in ((-2.5, 56), (-.5, 66), (.55, 42), (2.6, 40)):
        p.petal(x + 24 * np.cos(a), y + 15 * np.sin(a), a, long, 24, c["turtle"], point=.3); p.petal(x + 28 * np.cos(a), y + 16 * np.sin(a), a, long * .6, 12, c["turtlelit"], point=.3)
    p.round(x + 60, y - 10, 17, 13, c["turtlelit"]); p.round(x + 66, y - 13, 3.2, 3.2, c["ink"])
    p.round(x, y, 50, 34, c["turtle"]); p.round(x, y - 3, 44, 28, c["green1"])
    for px, py, r in ((0, -4, 13), (-25, -6, 10), (25, -7, 10), (-13, 13, 10), (13, 12, 10), (-13, -22, 8.5), (13, -22, 8.5), (-34, 8, 6), (34, 7, 6)):
        turn = [(x + px + r * np.cos(a), y + py + r * .84 * np.sin(a)) for a in np.arange(6) * 1.0472]
        p.shape(turn, c["turtlelit"]); p.round(x + px - 1, y + py - 1, r * .5, r * .42, c["green3"])


def jelly(p, c, x, y, s):
    for k in range(5):
        px = x + (k - 2) * 8 * s
        p.ribbon([(px, y), (px + 5, y + 20 * s), (px - 4, y + 42 * s), (px + 3, y + (56 + 8 * (k % 2)) * s)], [6, 5, 4.4, 4], c["violet2" if k % 2 else "pink2"])
    p.round(x, y, 25 * s, 21 * s, c["pink2"])
    p.round(x - 4, y - 5 * s, 16 * s, 11 * s, c["white"])
    for k in range(5):
        p.round(x + (k - 2) * 10 * s, y + 9 * s, 6 * s, 6 * s, c["pink1"])


RAIN = {
    "sky": "#1d2148", "skylit": "#37376e", "haze": "#5d4f8c", "far": "#2b2c5a", "wall1": "#3a3358", "wall2": "#54415f", "wall3": "#2f4560", "wallshade": "#221f3d", "brick": "#74434f",
    "lit": "#ffd27a", "litwarm": "#f79d5c", "litcold": "#a5dce0", "blind": "#8f7f8c", "red": "#e2453f", "pink": "#f277a4", "teal": "#36b0a8", "blue": "#3f7fd6", "violet": "#9560c9", "green": "#5fae6b", "cream": "#fbe8c4",
    "road": "#262a4c", "roadlit": "#46507f", "kerb": "#7b7a98", "wire": "#141631", "coat": "#c9a02f", "coatlit": "#f2cb52", "umbrella": "#c8364e", "umbrellalit": "#f0707a", "skin": "#e2a98a", "leaf": "#3d7a63",
}
SIGNS = ("red", "pink", "teal", "blue", "violet", "green", "litwarm")


def front(p, c, x, top, wide, wall, seed):
    """A house front of small windows, pipes, boxes and signs."""
    r = np.random.default_rng(seed)
    p.box(x, top, wide, 660 - top, c[wall]); p.box(x, top - 4, wide, 8, c["wallshade"])
    many = max(2, int(wide // 21))
    pitch = wide / many
    for row in range(int((520 - top) // 34)):
        y = top + 12 + row * 34
        for k in range(many):
            wx, w = x + pitch * k + 3.4, pitch - 7
            glass = ("lit", "litwarm", "litcold", "wallshade", "far", "blind")[r.choice(6, p=[.2, .15, .13, .26, .16, .1])]
            p.box(wx - 1.7, y - 1.7, w + 3.4, 23.4, c["wallshade" if glass in ("lit", "litwarm", "litcold") else "kerb"])
            p.box(wx, y, w, 20, c[glass])
            if glass in ("lit", "litcold", "litwarm"):
                kind = r.integers(4)
                if kind == 0:
                    p.box(wx, y, w * .42, 20, c["cream"])
                elif kind == 1:
                    p.round(wx + w * .55, y + 15, 4.6, 5, c["wallshade"]); p.round(wx + w * .55, y + 9, 3.6, 3.6, c["wallshade"])
                elif kind == 2:
                    p.box(wx, y, w, 6, c["blind"])
            if r.random() < .22:
                p.box(wx - 1, y + 18, w + 2, 8, c["kerb"]); p.round(wx + w * .5, y + 22, 3.2, 3.2, c["wire"])
            elif r.random() < .18:
                p.crown(wx + w / 2, y + 20, w * .6, 6, [c["leaf"], c["green"]], 4)


def sign(p, c, x, y, wide, high, tone, seed):
    r = np.random.default_rng(seed)
    p.box(x - 2.4, y - 2.4, wide + 4.8, high + 4.8, c["wire"]); p.box(x, y, wide, high, c[tone])
    ink = "cream" if tone != "litwarm" else "red"
    rows, columns = max(1, int(high // 17)), max(1, int(wide // 17))
    for row in range(rows):
        for k in range(columns):
            sx, sy = x + (k + .5) * wide / columns, y + (row + .5) * high / rows
            kind = r.integers(5)
            if kind == 0:
                p.round(sx, sy, 5.6, 5.6, c[ink]); p.round(sx, sy, 2.4, 2.4, c[tone])
            elif kind == 1:
                p.box(sx - 5.5, sy - 5.5, 11, 3.8, c[ink]); p.box(sx - 1.9, sy - 5.5, 3.8, 11, c[ink])
            elif kind == 2:
                p.box(sx - 5.5, sy - 5, 11, 3.6, c[ink]); p.box(sx - 5.5, sy + 1.6, 11, 3.6, c[ink])
            elif kind == 3:
                p.shape([(sx, sy - 6), (sx + 6, sy + 5), (sx - 6, sy + 5)], c[ink])
            else:
                p.box(sx - 5.5, sy - 5.5, 3.8, 11, c[ink]); p.box(sx + 1.7, sy - 5.5, 3.8, 11, c[ink])


def rain(p):
    """A narrow street in the rain, and one yellow coat."""
    c = RAIN
    p.bands([c["sky"], c["skylit"], c["haze"]], [-20, 74, 170], sway=6, long=140)
    for k in range(9):
        x = 118 + k * 15
        tall = p.random.uniform(120, 220)
        p.box(x, 380 - tall, 15, tall + 20, c["far" if k % 2 else "wall3"])
        for w in range(int(tall // 13)):
            p.box(x + 3 + 5 * (w % 2), 386 - tall + w * 12, 5.4, 6, c["litwarm" if (w + k) % 3 else "haze"])
    for x, top, wide, wall, seed in ((92, 128, 46, "wall3", 1), (224, 104, 48, "wall2", 2), (40, 74, 64, "brick", 3), (258, 56, 62, "wall1", 4), (-12, 24, 66, "wall1", 5), (308, 6, 66, "wall2", 6)):
        front(p, c, x, top, wide, wall, seed)
    for x, y, w, h, tone in ((100, 150, 19, 88, "pink"), (86, 262, 21, 74, "teal"), (56, 110, 20, 90, "red"), (54, 318, 40, 20, "blue"), (238, 140, 19, 92, "litwarm"), (250, 262, 21, 80, "violet"), (292, 92, 21, 94, "green"), (288, 318, 40, 20, "red"), (18, 60, 20, 78, "violet"), (12, 232, 40, 20, "pink"), (330, 60, 20, 96, "blue"), (322, 250, 40, 20, "teal")):
        sign(p, c, x, y, w, h, tone, int(x + y))
    for a, b, d in ((60, 84, 30), (112, 96, 26), (190, 150, 34), (236, 120, 20)):
        p.ribbon([(-10, a), (180, a + d * 2), (370, b)], [4.4, 4.4], c["wire"])
    # Shops below, with awnings and lanterns.
    for x, w, tone in ((-10, 64, "red"), (54, 44, "teal"), (98, 34, "violet"), (228, 34, "blue"), (262, 46, "green"), (308, 64, "pink")):
        p.box(x, 414, w, 90, c["wallshade"]); p.box(x + 4, 430, w - 8, 66, c["lit"]); p.box(x + w * .56, 434, w * .3, 62, c["litwarm"])
        for k in range(int((w - 8) // 12)):
            for row in range(3):
                p.round(x + 10 + k * 12, 446 + row * 16, 4.6, 5, c[SIGNS[(k + row + int(x)) % 7]])
        n = max(3, int(w // 11))
        for k in range(n):
            p.shape([(x - 2 + k * (w + 4) / n, 408), (x - 2 + (k + 1) * (w + 4) / n, 408), (x - 4 + (k + 1) * (w + 8) / n, 428), (x - 4 + k * (w + 8) / n, 428)], c[tone if k % 2 else "cream"])
    for x, y in ((66, 392), (104, 388), (250, 388), (300, 394), (22, 398), (342, 398)):
        p.round(x, y, 9, 11, c["red"]); p.round(x - 2, y - 1, 4, 7, c["umbrellalit"]); p.box(x - 5, y - 13, 10, 4, c["wire"]); p.box(x - 5, y + 9, 10, 4, c["wire"])
    p.box(130, 396, 100, 30, c["far"])
    # The wet road gives all of it back.
    p.shape([(132, 420), (228, 420), (392, 660), (-32, 660)], c["road"])
    p.shape([(132, 500), (120, 500), (-52, 660), (-32, 660)], c["kerb"]); p.shape([(228, 500), (240, 500), (412, 660), (392, 660)], c["kerb"])
    p.land([(-20, 502), (380, 502)], c["road"], bent=False)
    for k in range(150):
        y = 506 + (k / 150) ** .8 * 136
        x = p.random.uniform(-5, 365)
        tone = ("litwarm", "lit", "roadlit", "pink", "roadlit", "teal", "violet", "roadlit", "blue", "red")[int((x / 36 + p.random.uniform(0, 2)) % 10)]
        p.lens(x, y, p.random.uniform(12, 32), 3.4 + (y - 500) / 60, c[tone])
    for k in range(6):
        p.shape([(150 + k * 11, 560 + k % 2), (158 + k * 11, 560), (152 + k * 14, 588), (142 + k * 14, 588)], c["cream"])
    # The coat, the umbrella and a bicycle that has been here longer.
    p.ribbon([(180, 548), (181, 440)], [4.6, 4.6], c["wire"], bent=False)
    p.smooth([(164, 500), (196, 500), (208, 566), (152, 566)], c["coat"]); p.smooth([(166, 502), (182, 502), (180, 564), (156, 564)], c["coatlit"])
    p.box(168, 564, 9, 22, c["wallshade"]); p.box(184, 564, 9, 22, c["wallshade"]); p.round(171, 588, 8, 4.4, c["red"]); p.round(190, 588, 8, 4.4, c["red"])
    p.round(180, 494, 11, 11, c["wire"])
    dome = p.cover(lambda b: b.round(180, 484, 66, 56, "#ffffff")) & p.y_between(0, 484)
    p.fill(dome, c["umbrella"])
    with p.within(dome):
        for left, right in ((-66, -40), (-14, 14), (40, 66)):
            p.shape([(180, 424), (180 + left * 1.1, 486), (180 + right * 1.1, 486)], c["umbrellalit"])
    for k in range(5):
        p.round(127.2 + k * 26.4, 485, 13.4, 6, c["umbrella" if k % 2 else "umbrellalit"])
    p.box(178, 420, 4.6, 10, c["wire"])
    for x in (286, 326):
        p.round(x, 548, 19, 19, c["wire"]); p.round(x, 548, 14, 14, c["roadlit"]); p.round(x, 548, 4, 4, c["wire"])
    p.ribbon([(286, 548), (300, 520), (322, 520), (326, 548)], [5, 5, 5, 5], c["teal"], bent=False); p.ribbon([(300, 520), (308, 548), (322, 520)], [5, 5], c["teal"], bent=False)
    p.box(292, 510, 17, 6, c["brick"]); p.ribbon([(322, 520), (320, 502), (332, 500)], [4.6, 4.6], c["wire"], bent=False)
    for k in range(80):
        x, y = p.random.uniform(0, 360), p.random.uniform(0, 500)
        p.ribbon([(x, y), (x - 5, y + 20)], [3.8, 3.8], c["skylit" if y < 300 else "haze"], bent=False)


GLASSHOUSE = {
    "sky1": "#8ec6e0", "sky2": "#c6e6ea", "sky3": "#fbeecb", "iron": "#2f5a55", "ironlit": "#6fa695", "leaf1": "#17443c", "leaf2": "#2b6a4c", "leaf3": "#4b8f55", "leaf4": "#86b85c", "leaf5": "#c5dc7c", "blue1": "#2d6b72", "blue2": "#62a3a0",
    "red": "#d4453e", "orange": "#f28a3c", "gold": "#fbc752", "pink1": "#cf4f86", "pink2": "#f3a0bc", "white": "#fff8e8", "violet": "#7d5bb0", "pot": "#b9603f", "potlit": "#e09064", "tile1": "#e9ddc4", "tile2": "#6d8f9c", "tile3": "#c98a6a",
    "trunk": "#6f4a3a", "trunklit": "#a07856", "water": "#3f8fa6", "beak": "#2a2338",
}


def glasshouse(p):
    """A glasshouse where everything has been left to grow."""
    c = GLASSHOUSE
    r = p.random
    p.bands([c["sky1"], c["sky2"], c["sky3"]], [-20, 120, 260], sway=5, long=200)
    p.cloud(120, 96, 50, 18, c["white"], c["sky2"]); p.cloud(256, 152, 56, 20, c["white"], c["sky2"])
    for k in range(-4, 5):
        line = [(180 + k * 45 * np.sin(t), 8 + 330 * (1 - np.cos(t))) for t in np.linspace(.05, 1.57, 14)]
        p.ribbon(line, [5, 6.4], c["iron"]); p.ribbon([(x - 1.8, y) for x, y in line], [2, 3], c["ironlit"])
    for y, half in ((34, 72), (78, 112), (134, 146), (200, 170), (270, 186)):
        p.ribbon([(180 - half, y + 9), (180, y), (180 + half, y + 9)], [5, 5, 5], c["iron"])
    p.box(150, 0, 60, 9, c["iron"])
    # Trees that have reached the roof.
    palm(p, c, 74, 420, 110, 176); palm(p, c, 300, 440, 262, 146); banana(p, c, 206, 462, 262)
    for k in range(42):
        x, y = r.uniform(-10, 370), r.uniform(300, 440)
        p.crown(x, y, r.uniform(18, 30), r.uniform(14, 22), [c["leaf1"], c["leaf2"], c["leaf3"], c["leaf4" if k % 2 else "blue1"]], 5)
    for x, y, s, kind in ((28, 330, 60, 0), (336, 318, 66, 0), (120, 392, 56, 1), (256, 384, 60, 1), (180, 420, 50, 0), (54, 432, 54, 1), (316, 430, 56, 1)):
        (monstera if kind else fern)(p, c, x, y, s)
    for x, y, s in ((90, 356, 1), (272, 340, 1.1), (150, 336, .8), (344, 392, 1), (18, 396, .9)):
        paradise(p, c, x, y, s)
    # Green ground, and a path of tiles through it.
    p.land([(-20, 452), (90, 462), (200, 456), (380, 450)], c["leaf1"])
    for k in range(150):
        x, y = r.uniform(-5, 365), 462 + k * 1.25
        p.petal(x, y, -1.57 + r.uniform(-.8, .8), r.uniform(20, 32), 10, c[("leaf2", "leaf3", "blue1", "leaf2", "leaf4")[k % 5]], point=.7)
    p.shape([(142, 470), (220, 470), (330, 660), (30, 660)], c["tile1"])
    for row in range(9):
        t0, t1 = (row / 9) ** 1.3, ((row + 1) / 9) ** 1.3
        for k in range(8):
            edge = lambda t, s: (142 - 112 * t + (78 + 222 * t) * s, 470 + 190 * t)
            tone = ("tile1", "tile2", "tile3")[(k + row * 2) % 3]
            p.shape([edge(t0, k / 8), edge(t0, (k + 1) / 8), edge(t1, (k + 1) / 8), edge(t1, k / 8)], c[tone])
            mx, my = edge((t0 + t1) / 2, (k + .5) / 8)
            if row > 3:
                p.round(mx, my, 4 + row * .5, 3 + row * .3, c["white" if tone != "tile1" else "tile3"])
    for x, y, s, tones in ((26, 560, 46, 0), (336, 566, 50, 1), (74, 500, 34, 1), (290, 502, 36, 0), (10, 638, 44, 1), (352, 642, 44, 0)):
        p.shape([(x - s * .5, y - s * .1), (x + s * .5, y - s * .1), (x + s * .36, y + s * .7), (x - s * .36, y + s * .7)], c["pot"]); p.box(x - s * .56, y - s * .2, s * 1.12, s * .2, c["potlit"]); p.box(x - s * .4, y + s * .1, s * .2, s * .5, c["potlit"])
        if tones:
            for k in range(15):
                p.petal(x, y - s * .16, -3 + k * .205, s * (1.1 + .3 * (k % 3)), s * .22, c[("leaf2", "leaf4", "leaf3", "leaf5")[k % 4]], point=.8)
        else:
            for k in range(13):
                fx, fy = x + r.uniform(-1, 1) * s * .6, y - s * r.uniform(.3, 1.2)
                p.petal(x, y - s * .1, np.arctan2(fy - y, fx - x), s * .9, 9, c["leaf3" if k % 2 else "leaf2"])
                p.flower5(fx, fy, 8, c[("pink2", "white", "violet", "orange")[k % 4]], c["gold"])
    for k in range(15):
        x = -4 + k * 27 if k < 7 else 190 + (k - 7) * 25
        long = r.uniform(60, 170)
        p.ribbon([(x, -4), (x + 7, long * .5), (x - 3, long)], [4.4, 4.4], c["leaf2"])
        for m in range(int(long / 13)):
            y = 6 + m * 13
            p.petal(x + 3 * np.sin(m), y, .5 if m % 2 else 2.6, 17, 10, c[("leaf3", "leaf4", "leaf2")[(m + k) % 3]])
        p.flower5(x - 3, long, 8.5, c[("red", "pink1", "orange")[k % 3]], c["gold"])
    toucan(p, c, 112, 268); parrot(p, c, 292, 292)
    for x, y, tone in ((196, 232, "orange"), (228, 312, "blue2"), (60, 236, "pink2"), (168, 372, "gold"), (330, 214, "violet")):
        for a, s in ((-2.5, 15), (-.6, 15), (2.5, 11), (.6, 11)):
            p.petal(x, y, a, s, s * .8, c[tone], point=.1)
        p.box(x - 1.9, y - 7, 3.8, 14, c["beak"])


def palm(p, c, x, y, tx, ty):
    p.ribbon([(x, y + 40), ((x + tx) / 2 + 8, (y + ty) / 2), (tx, ty)], [17, 13, 11], c["trunk"])
    for k in range(17):
        t = k / 17
        px, py = x + (tx - x) * t + 32 * t * (1 - t), y + (ty - y) * t
        p.box(px - 7, py, 13, 5, c["trunklit"])
    for k, a in enumerate((-2.9, -2.3, -1.7, -1.1, -.5, .1, 2.9, .6, 2.4)):
        end = np.array([tx + 84 * np.cos(a), ty + 62 * np.sin(a) + 26])
        spine = curve([(tx, ty), (tx + 46 * np.cos(a), ty + 44 * np.sin(a) - 8), tuple(end)])
        for m in range(4, len(spine) - 1, max(1, len(spine) // 12)):
            way = np.arctan2(*(spine[m + 1] - spine[m])[::-1])
            for side in (-1, 1):
                p.petal(*spine[m], way + side * .8, 24 * (1 - m / len(spine) * .5), 8, c[("leaf2", "leaf3", "leaf4", "leaf5")[(k + m // 3 + (side > 0)) % 4]], point=.9)
        p.ribbon(spine[::4], [4, 3.6], c["leaf1"])


def banana(p, c, x, y, ty):
    p.ribbon([(x, y), (x + 4, ty)], [19, 13], c["leaf3"]); p.ribbon([(x - 4, y), (x + 1, ty)], [6, 5], c["leaf4"])
    for k, a in enumerate((-2.75, -2.1, -1.5, -.95, -.35)):
        long = 104 - abs(k - 2) * 8
        p.petal(x + 3, ty + 6, a, long * 1.06, 56, c["leaf2"], point=.2)
        for m in range(8):
            t = .12 + m * .105
            bx, by = x + 3 + long * t * np.cos(a), ty + 6 + long * t * np.sin(a)
            for side in (-1, 1):
                p.petal(bx, by, a + side * 1.15, 17 * np.sin(3.14 * (t * .9 + .06)) + 3, 9, c[("leaf3", "leaf5", "leaf4")[(m + (side > 0)) % 3]], point=.5)
        p.ribbon([(x + 3, ty + 6), (x + 3 + long * np.cos(a), ty + 6 + long * np.sin(a))], [5, 3.6], c["leaf5"], bent=False)


def fern(p, c, x, y, s):
    for k in range(9):
        a = -2.95 + k * .345
        for m in range(8):
            t = .15 + m * .11
            bx, by = x + s * t * np.cos(a), y + s * t * np.sin(a) + 12 * t * t
            for side in (-1, 1):
                p.petal(bx, by, a + side * .95, s * .28 * (1.1 - t), 7, c[("leaf4", "leaf2", "leaf3", "leaf5")[(k + m + (side > 0)) % 4]], point=.7)


def monstera(p, c, x, y, s):
    for k, (a, size) in enumerate(((-2.7, .8), (-.4, .8), (-2.05, 1), (-1.05, 1), (-1.57, 1.1))):
        ex, ey = x + s * .5 * np.cos(a), y + s * .5 * np.sin(a)
        p.petal(ex, ey, a, s * size, s * .74 * size, c["blue1"], point=.12)
        for m in range(4):
            t = .16 + m * .2
            for side in (-1, 1):
                p.petal(ex + s * size * t * np.cos(a), ey + s * size * t * np.sin(a), a + side * .82, s * .36 * size, 9.5, c[("blue2", "leaf3", "leaf4")[(m + k + (side > 0)) % 3]], point=.4)


def paradise(p, c, x, y, s):
    p.ribbon([(x + 6, y + 70 * s), (x + 3, y + 30 * s), (x, y)], [6, 5.4, 6], c["leaf3"])
    p.petal(x, y, .12, 34 * s, 11 * s, c["violet"], point=.9)
    for a, tone in ((-2.3, "orange"), (-1.85, "red"), (-1.4, "gold"), (-.95, "orange"), (-.5, "red")):
        p.petal(x + 2, y, a, 30 * s, 10 * s, c[tone], point=.8)


def toucan(p, c, x, y):
    p.ribbon([(x - 60, y + 40), (x + 52, y + 32)], [9, 7], c["trunk"])
    p.shape([(x - 10, y + 20), (x - 26, y + 64), (x - 12, y + 66), (x + 2, y + 30)], c["beak"])
    p.smooth([(x - 12, y - 12), (x + 6, y - 18), (x + 16, y), (x + 10, y + 30), (x - 8, y + 34), (x - 18, y + 10)], c["beak"])
    p.round(x + 7, y - 14, 14, 13, c["beak"]); p.round(x + 10, y - 2, 9, 11, c["white"]); p.round(x + 10, y - 15, 5.4, 5.4, c["blue2"]); p.round(x + 11, y - 15, 2.4, 2.4, c["beak"])
    p.smooth([(x + 18, y - 24), (x + 42, y - 24), (x + 56, y - 8), (x + 40, y - 8), (x + 18, y - 6)], c["orange"]); p.smooth([(x + 18, y - 24), (x + 40, y - 24), (x + 50, y - 15), (x + 18, y - 16)], c["gold"]); p.shape([(x + 48, y - 18), (x + 57, y - 6), (x + 45, y - 8)], c["beak"])


def parrot(p, c, x, y):
    p.ribbon([(x - 46, y + 46), (x + 74, y + 34)], [7, 9], c["trunk"])
    p.shape([(x - 4, y + 30), (x + 8, y + 88), (x + 16, y + 86), (x + 10, y + 28)], c["water"]); p.shape([(x + 6, y + 30), (x + 18, y + 78), (x + 25, y + 74), (x + 14, y + 26)], c["red"])
    p.smooth([(x - 10, y - 8), (x + 8, y - 12), (x + 18, y + 8), (x + 10, y + 36), (x - 8, y + 34), (x - 14, y + 10)], c["red"])
    p.smooth([(x + 2, y + 2), (x + 17, y + 6), (x + 14, y + 38), (x + 4, y + 30)], c["gold"]); p.smooth([(x + 5, y + 16), (x + 16, y + 18), (x + 14, y + 46), (x + 6, y + 36)], c["water"])
    p.round(x - 4, y - 13, 14, 13, c["red"]); p.round(x - 8, y - 14, 7, 6, c["white"]); p.round(x - 8, y - 15, 2.6, 2.6, c["beak"]); p.smooth([(x - 14, y - 16), (x - 22, y - 10), (x - 18, y), (x - 12, y - 5)], c["beak"])


# The scene, its box, how many colours and pieces, what lies flat and what keeps its one colour.
THOUSANDS = {
    "books": (library, LIBRARY, 64, 1300, ("night", "nightlit", "floor", "floorlit"), ("moon", "star", "cat")),
    "reef": (reef, REEF, 64, 1200, ("sea1", "sea2", "sea3", "sea4", "sea5", "sand", "sandshade"), ("white", "ink")),
    "rain": (rain, RAIN, 64, 1350, ("sky", "skylit", "haze", "road", "roadlit"), ("wire", "cream")),
    "glasshouse": (glasshouse, GLASSHOUSE, 64, 1400, ("sky1", "sky2", "sky3"), ("white", "beak")),
}
