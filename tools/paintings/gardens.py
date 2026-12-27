"""Big pictures of gardens and quiet places, for Quiet Colours. Cut into 500 pieces or more."""
import numpy as np

from brushes import between, curve

WISTERIA = {
    "sky1": "#bcdcec", "sky2": "#dcedec", "sky3": "#f6f0dc", "far1": "#a9c7b4", "far2": "#7daa93", "far3": "#4f8674",
    "wood": "#5b3b46", "woodlit": "#87606a", "vine1": "#49357f", "vine2": "#6f52ab", "vine3": "#9676cc", "vine4": "#bda2e6", "vine5": "#e3d2f7", "rose": "#dd8fbf",
    "leaf1": "#2f6149", "leaf2": "#548a55", "leaf3": "#8fb765", "leaf4": "#c3d983", "bridge": "#3b8a7b", "bridgelit": "#72bda2", "bridgeshade": "#26605e",
    "water1": "#2e6470", "water2": "#4d8c93", "water3": "#86b9b4", "wet": "#7d74b4", "pad": "#5e9c62", "padlit": "#97c56f", "lily": "#f7c6d3", "lilylit": "#fff1ea", "gold": "#f6c552", "iris": "#4a4fae", "irislit": "#8089dc",
}


def wisteria(p):
    """A green bridge over a lily pond, under wisteria."""
    c = WISTERIA
    p.bands([c["sky1"], c["sky2"], c["sky3"]], [-20, 120, 196], sway=3, long=220)
    for y, r, tones in ((262, 34, ("far1", "far2")), (292, 30, ("far2", "far1")), (322, 28, ("far3", "far2"))):
        for x in range(-10, 380, 42):
            p.crown(x + p.random.uniform(-8, 8), y + p.random.uniform(-14, 10), r, r * .9, [c[tones[0]], c[tones[1]], c["far1"]], 5)
    for x, y, tall in ((40, 344, 150), (322, 342, 170), (286, 346, 110)):
        p.cedar(x, y, tall, c["far3"], c["far2"], half=.16)
    p.bands([c["water3"], c["water2"], c["water1"]], [340, 398, 520], sway=3, long=130)
    # What hangs above shows in the water.
    for k in range(40):
        y = 372 + k * 6.4
        p.lens(p.random.uniform(0, 360), y, p.random.uniform(20, 46), 3.6 + k * .04, c[("wet", "water1", "water3", "vine3", "water2")[k % 5]])
    for x in (-6, 44, 316, 364):
        p.crown(x, 346, 34, 22, [c["leaf1"], c["leaf2"], c["leaf3"]], 6)
    rise = lambda s, y: y - 74 * (1 - s * s)
    line = lambda y, half=190: [(180 + s * half, rise(s, y)) for s in np.linspace(-1, 1, 30)]
    p.shape([*line(428), *line(446)[::-1]], c["bridgeshade"]); p.shape([*line(418), *line(430)[::-1]], c["bridgelit"])
    for s in np.linspace(-.94, .94, 15):
        x, y = 180 + s * 190, rise(s, 420)
        p.box(x - 3, y - 46, 6, 50, c["bridge" if abs(s) < .9 else "bridgeshade"])
    p.shape([*line(368), *line(378)[::-1]], c["bridge"]); p.shape([*line(392), *line(399)[::-1]], c["bridgeshade"])
    for s in (-.8, -.27, .27, .8):
        x, y = 180 + s * 190, rise(s, 420)
        p.box(x - 5, y - 62, 10, 96, c["bridgeshade"]); p.box(x - 5, y - 62, 4.8, 66, c["bridgelit"]); p.box(x - 7, y - 66, 14, 6, c["bridge"])
    # Lilies.
    for x, y, w in ((60, 486, 38), (138, 470, 26), (214, 496, 34), (296, 476, 36), (106, 528, 40), (258, 544, 44), (338, 526, 30), (24, 548, 34), (180, 562, 36)):
        pad(p, c, x, y, w)
    for x, y, s in ((70, 474, 14), (222, 482, 15), (116, 512, 17), (270, 526, 18), (328, 514, 13), (186, 548, 15)):
        for a in (-2.7, -.45, -2.35, -.8, -1.95, -1.2, -1.57):
            p.petal(x, y + 4, a, s, s * .5, c["lily" if a in (-2.7, -.45, -1.95, -1.2) else "lilylit"], point=.8)
        p.round(x, y, 4.4, 3.6, c["gold"])
    # Irises in front.
    for k in range(44):
        x = -8 + k * 8.8
        p.petal(x, 652, -1.57 + p.random.uniform(-.28, .28), p.random.uniform(60, 124), 9, c[("leaf1", "leaf2", "leaf3")[k % 3]], point=.9)
    for x, y, s in ((22, 556, 1), (58, 590, 1.1), (104, 604, .9), (262, 600, 1), (304, 570, 1.1), (344, 594, 1), (150, 616, .9), (216, 618, .9)):
        for a, tone in ((-2.2, "iris"), (-.94, "iris"), (-1.57, "irislit"), (2.5, "irislit"), (.64, "irislit"), (1.57, "iris")):
            p.petal(x, y, a, 21 * s, 13 * s, c[tone], point=.35)
        p.round(x, y + 3, 4, 5, c["gold"])
    # The branch and all that hangs from it.
    p.ribbon([(-10, 34), (70, 20), (160, 38), (250, 18), (370, 40)], [17, 13, 12, 11, 15], c["wood"])
    p.ribbon([(-10, 29), (70, 15), (160, 33), (250, 13), (370, 35)], [6, 5, 5, 5, 6], c["woodlit"])
    p.ribbon([(352, 660), (346, 420), (360, 220), (340, 60), (356, -10)], [34, 24, 20, 17, 20], c["wood"]); p.ribbon([(343, 660), (339, 420), (353, 220), (334, 60)], [8, 7, 6, 6], c["woodlit"])
    for k in range(17):
        x = -4 + k * 23
        p.crown(x, 4 + (k % 3) * 9, 21, 14, [c["leaf1"], c["leaf2"], c["leaf3"], c["leaf4"]], 5)
    for k, x in enumerate((8, 34, 58, 84, 108, 133, 158, 184, 210, 236, 262, 288, 314, 340)):
        long = (176, 118, 206, 136, 90, 158, 112, 74, 140, 98, 186, 124, 220, 150)[k]
        cluster(p, c, x, 24 + (k % 3) * 6, long, 19 if k % 2 else 22, k % 4 == 3)


def cluster(p, c, x, y, long, wide, rosy):
    """One hanging bunch, wide on top and running out to a point."""
    tones = ["vine1", "vine2", "vine3", "vine4", "vine5"]
    rows = int(long / 9)
    for row in range(rows):
        t = row / rows
        half = wide * (1 - t) ** .75 * (.62 + .5 * min(1, t * 6))
        many = max(1, int(half / 5))
        for k in range(many):
            bx = x + (k - (many - 1) / 2) * 2 * half / max(many, 1) + p.random.uniform(-1.5, 1.5)
            tone = int(np.clip(t * 3.4 + (many / 2 - k) * .5 + p.random.uniform(-.7, .7), 0, 4))
            p.round(bx, y + row * 9 + p.random.uniform(-1.5, 1.5), 6.4 - t * 1.6, 5.6, c["rose" if rosy and tone > 2 else tones[tone]])


def pad(p, c, x, y, w):
    high = w * .36
    p.round(x, y + 2, w, high, c["leaf1"]); p.round(x, y, w, high, c["pad"])
    for k in range(4):
        a = .5 + k * 1.57
        rim = [(x + w * .94 * np.cos(t), y + high * .92 * np.sin(t)) for t in np.linspace(a, a + .85, 7)]
        p.shape([(x, y), *rim], c["padlit"])
    p.shape([(x, y), (x + w * 1.02, y - high * .5), (x + w * 1.04, y + high * .12)], c["water2"])


LOTUS = {
    "water1": "#1e4a5c", "water2": "#2e6a76", "water3": "#4f949a", "water4": "#8cc3bd", "leaf1": "#1f5248", "leaf2": "#33755a", "leaf3": "#58996a", "leaf4": "#8dbf7c", "leaf5": "#c2dc9a",
    "pink1": "#a83868", "pink2": "#d35f8b", "pink3": "#ee93ae", "pink4": "#f9c1cd", "pink5": "#fdE4e4", "gold": "#f2b63e", "goldlit": "#fbdc82", "pod": "#a5b85a", "podlit": "#d4d98a", "stem": "#6f8f4c",
    "orange": "#ee6a3c", "orangelit": "#fba167", "white": "#fff6ea", "wing": "#3f5fae", "winglit": "#7fa4e0", "dark": "#2a2a48",
}


def lotus(p):
    """Lotus leaves from above, fish between them and a dragonfly."""
    c = LOTUS
    p.bands([c["water2"], c["water1"], c["water2"], c["water3"]], [-20, 170, 330, 520], sway=7, long=150)
    for k in range(70):
        p.lens(p.random.uniform(0, 360), 6 + k * 9.2, p.random.uniform(16, 40), 3.8, c[("water3", "water4", "water1", "water3", "water2")[k % 5]], lean=p.random.uniform(-.08, .08))
    for k in range(26):
        x, y = p.random.uniform(6, 354), p.random.uniform(10, 630)
        p.round(x, y, 4, 3.4, c["leaf5" if k % 2 else "leaf4"])
    for x, y, a, s, orange in ((150, 268, .6, 1, True), (222, 402, 2.7, 1.1, False), (92, 498, -.5, .95, True), (262, 170, 2.2, .8, False)):
        fish(p, c, x, y, a, s, orange)
    for x, y, r, turn in ((54, 96, 76, .4), (318, 66, 66, 2.2), (196, 60, 50, 4.2), (330, 268, 70, 3.0), (32, 300, 62, 5.6), (300, 520, 86, 3.8), (60, 596, 82, 5.2), (184, 606, 56, 4.4), (152, 184, 34, 1.2), (190, 330, 30, 2.6), (346, 400, 40, 2.9), (14, 432, 38, .3)):
        leaf(p, c, x, y, r, turn)
    for x, y, s, turn in ((96, 158, 62, -1.5), (254, 300, 74, -1.72), (106, 420, 66, -1.42), (290, 446, 44, -1.6)):
        bloom(p, c, x, y, s, turn)
    for x, y, s in ((206, 158, 34), (36, 206, 30), (196, 508, 36)):
        p.ribbon([(x + 5, y + 92), (x + 3, y + 40), (x, y)], [6, 6, 6], c["stem"])
        for a, tone in ((-2.15, "pink1"), (-1.0, "pink1"), (-1.85, "pink2"), (-1.28, "pink3"), (-1.57, "pink4")):
            p.petal(x, y + 4, a, s * 1.2, s * .56, c[tone], point=.75)
        p.petal(x - 3, y + 6, -2.4, s * .5, s * .32, c["leaf3"]); p.petal(x + 3, y + 6, -.74, s * .5, s * .32, c["leaf4"])
    for x, y, r in ((338, 176, 23), (28, 510, 21)):
        p.ribbon([(x, y + 80), (x, y)], [7, 7], c["stem"])
        p.shape([(x - r, y), (x + r, y), (x + r * .34, y + r * 1.5), (x - r * .34, y + r * 1.5)], c["pod"]); p.round(x, y, r, r * .5, c["podlit"])
        for sx, sy in ((-.6, 0), (-.2, -.2), (.25, -.16), (.62, .02), (-.1, .2), (.32, .2)):
            p.round(x + sx * r, y + sy * r, 3.6, 2.9, c["leaf1"])
    dragonfly(p, c, 186, 226, -.7, 1.0); dragonfly(p, c, 330, 340, -2.3, .8)


def leaf(p, c, x, y, r, turn):
    """Round, cut into wedges by its veins, lit where it faces up and left."""
    many = max(9, int(r / 4.2))
    p.round(x + 3, y + 5, r, r * .96, c["water1"])
    for k in range(many):
        a, b = turn + k * 6.2832 / many, turn + (k + 1) * 6.2832 / many
        light = .5 - .5 * np.sin((a + b) / 2 + .8)
        ruffle = 1 + .05 * np.sin(k * 2.4)
        tones = ["leaf1", "leaf2", "leaf3", "leaf4", "leaf5"]
        tone = int(np.clip(light * 3.2 + (k % 2) * .9, 0, 3))
        rim = [(x + r * ruffle * np.cos(t), y + r * .96 * ruffle * np.sin(t)) for t in np.linspace(a, b, 5)]
        p.shape([(x, y), *rim], c[tones[tone]])
        inner = [(x + r * .62 * np.cos(t), y + r * .6 * np.sin(t)) for t in np.linspace(a, b, 5)]
        p.shape([(x, y), *inner], c[tones[min(tone + 1, 4)]])
        if r > 44:
            far = [(x + r * .3 * np.cos(t), y + r * .29 * np.sin(t)) for t in np.linspace(a, b, 5)]
            p.shape([(x, y), *far], c[tones[tone]])
    p.round(x, y, max(r * .11, 4), max(r * .1, 4), c["leaf5"])


def bloom(p, c, x, y, s, turn):
    rings = ((1.0, 11, "pink1", "pink2", .34), (.84, 9, "pink2", "pink3", .34), (.66, 8, "pink3", "pink4", .33), (.46, 6, "pink4", "pink5", .28))
    for long, many, dark, light, wide in rings:
        order = sorted(range(many), key=lambda k: abs(np.sin(turn + k * 6.2832 / many) + 1))[::-1]
        for k in order:
            a = turn + k * 6.2832 / many
            p.petal(x, y, a, s * long, s * wide, c[dark], point=.62); p.petal(x, y, a - .05, s * long * .84, s * wide * .5, c[light], point=.62)
    p.round(x, y, s * .2, s * .19, c["gold"]); p.round(x, y, s * .13, s * .12, c["podlit"])
    for k in range(9):
        a = k * .698
        p.round(x + s * .235 * np.cos(a), y + s * .225 * np.sin(a), 3.2, 3.2, c["goldlit"])


def fish(p, c, x, y, a, s, orange):
    way, side = np.array([np.cos(a), np.sin(a)]), np.array([-np.sin(a), np.cos(a)])
    at = lambda points: [tuple(np.array([x, y]) + way * u * s + side * v * s) for u, v in points]
    body = c["orange"] if orange else c["white"]
    p.smooth(at([(46, 0), (32, 13), (6, 17), (-26, 8), (-44, 2), (-44, -2), (-26, -8), (6, -17), (32, -13)]), body)
    p.shape(at([(-40, 0), (-68, 18), (-60, 2), (-70, -14)]), c["orangelit" if orange else "white"])
    for v in (1, -1):
        p.shape(at([(20, 13 * v), (2, 32 * v), (-2, 15 * v)]), c["orangelit"])
    p.smooth(at([(24, -8), (30, 6), (14, 12), (4, 0), (10, -12)]), c["white" if orange else "orange"])
    p.smooth(at([(-8, -9), (-4, 8), (-22, 7), (-24, -6)]), c["white" if orange else "orange"])
    for v in (1, -1):
        p.round(*at([(37, 7 * v)])[0], 2.9, 2.9, c["dark"])


def dragonfly(p, c, x, y, a, s):
    for turn, tone in ((1.2, "wing"), (1.75, "winglit"), (-1.2, "wing"), (-1.75, "winglit")):
        p.petal(x, y, a + turn, 44 * s, 12 * s, c[tone], point=.3)
    way = np.array([np.cos(a), np.sin(a)])
    p.ribbon([(x + way[0] * 12 * s, y + way[1] * 12 * s), (x - way[0] * 46 * s, y - way[1] * 46 * s)], [10 * s, 9 * s, 5.4 * s, 5.4 * s], c["dark"], bent=False)
    p.round(x + way[0] * 15 * s, y + way[1] * 15 * s, 6.4 * s, 6.4 * s, c["orange"])


BAMBOO = {
    "mist1": "#eef3cf", "mist2": "#d2e4b2", "mist3": "#abcd9a", "far1": "#93bf8a", "far2": "#6fa678", "far3": "#4b8867", "near1": "#2d6a50", "near2": "#4a8f58", "near3": "#83b862", "near4": "#bfdb7f",
    "joint": "#e6eeb4", "dark": "#1d4540", "path1": "#d9c3a0", "path2": "#bb9c80", "path3": "#947566", "fence": "#a07c4c", "fencelit": "#d8b36e", "stone1": "#5c6a70", "stone2": "#87949a", "stone3": "#b9c2bd", "moss": "#7d9c4a",
    "lit": "#ffdf8a", "red": "#cb4a3c", "redlit": "#ea7a54", "redshade": "#8f3338", "fox": "#ea8740", "foxlit": "#fcc48a", "white": "#fff7e6", "leaf": "#f0c34e",
}


def bamboo(p):
    """A path through tall bamboo, with gates along it and somebody waiting."""
    c = BAMBOO
    p.bands([c["mist3"], c["mist2"], c["mist1"]], [-20, 110, 210], sway=8, long=240)
    p.round(180, 300, 70, 110, c["white"])
    # Stems, thin and pale at the back, thick and dark in front.
    for row, (count, wide, tones, foot) in enumerate(((30, 6, ("far1", "mist3"), 420), (24, 8.6, ("far2", "far1"), 450), (18, 12, ("far3", "far2"), 486), (12, 18, ("near1", "near2"), 560))):
        for k in range(count):
            x = -10 + (k + p.random.uniform(.1, .9)) * 380 / count
            if abs(x - 180) < 26 + row * 22:
                continue
            stem(p, c, x, foot + p.random.uniform(-10, 14), wide, tones, p.random.uniform(-6, 6))
    # The ground and the path.
    p.land([(-20, 452), (90, 440), (180, 436), (270, 440), (380, 452)], c["near2"]); p.land([(-20, 500), (80, 478), (180, 470), (280, 480), (380, 498)], c["near1"])
    p.shape([*curve([(168, 436), (150, 476), (128, 540), (62, 660)]), *curve([(192, 436), (212, 476), (246, 540), (330, 660)])[::-1]], c["path1"])
    for k in range(13):
        y = 444 + k ** 1.28 * 8.2
        half = 14 + (y - 436) * .58
        many = 2 + k // 3
        for j in range(many):
            x = 184 + ((j + .5 + (k % 2) * .24) / many - .55) * 2 * half
            p.smooth([(x - half / many * .84, y), (x, y - 4 - k * .4), (x + half / many * .84, y), (x, y + 4.5 + k * .55)], c[("path2", "path3", "path2", "stone3")[(k + j) % 4]])
    # Red gates, one behind the other.
    for y, half, tall in ((446, 24, 84), (472, 40, 132), (522, 68, 216)):
        gate(p, c, 182, y, half, tall)
    # A low fence on each side.
    for side in (-1, 1):
        for k in range(11):
            t = k / 10
            x, y, h = 180 + side * (54 + 150 * t ** 1.4), 470 + 128 * t ** 1.4, 22 + 34 * t
            p.shape([(x - 4 - t * 3, y - h), (x + 4 + t * 3, y - h - 2), (x + 4 + t * 3, y + 8), (x - 4 - t * 3, y + 8)], c["fence" if k % 2 else "fencelit"])
        for low in (.35, .8):
            pts = [(180 + side * (54 + 150 * t ** 1.4), 470 + 128 * t ** 1.4 - (22 + 34 * t) * low) for t in np.linspace(0, 1.05, 14)]
            p.ribbon(pts, [5, 7.4], c["fencelit" if low < .5 else "fence"], bent=False)
    lantern(p, c, 58, 588, 1.12); lantern(p, c, 300, 556, .84)
    # A fox on the path.
    x, y = 206, 578
    p.smooth([(x + 16, y + 20), (x + 44, y + 24), (x + 58, y - 2), (x + 48, y - 24), (x + 40, y - 6), (x + 28, y + 6)], c["fox"]); p.smooth([(x + 58, y - 4), (x + 48, y - 26), (x + 44, y - 12), (x + 50, y + 2)], c["white"])
    p.smooth([(x - 14, y + 26), (x - 17, y), (x - 6, y - 20), (x + 9, y - 16), (x + 21, y + 8), (x + 19, y + 26)], c["fox"]); p.smooth([(x - 12, y + 18), (x - 13, y - 6), (x - 2, y - 12), (x + 3, y + 6), (x - 2, y + 24)], c["white"])
    p.shape([(x - 25, y - 45), (x - 16, y - 34), (x - 4, y - 34), (x + 6, y - 46), (x + 8, y - 24), (x - 8, y - 10), (x - 24, y - 24)], c["fox"]); p.shape([(x - 23, y - 26), (x - 12, y - 24), (x - 8, y - 18), (x - 4, y - 24), (x + 7, y - 26), (x - 8, y - 9)], c["white"])
    for dx in (-15, -2):
        p.round(x + dx, y - 27, 2.8, 2.6, c["dark"])
    p.round(x - 8.5, y - 12, 3, 2.8, c["dark"])
    for dx in (-10, 8):
        p.round(x + dx, y + 26, 7, 4.4, c["redshade"])
    # Ferns, leaves overhead and leaves that fell.
    for x, y, s in ((14, 620, 60), (110, 634, 44), (264, 634, 46), (348, 622, 62), (24, 520, 40), (346, 512, 42)):
        for k in range(9):
            p.petal(x, y, -2.9 + k * .33, s * (1 - abs(k - 4) * .05), s * .19, c[("near2", "near3", "near1", "near4")[k % 4]], point=.9)
    for k in range(76):
        x, y = p.random.uniform(-10, 370), abs(p.random.normal(0, 62))
        if abs(x - 180) < 70 - y * .2 and y > 76:
            continue
        for j in range(3):
            p.petal(x, y, 1.0 + j * .5 + p.random.uniform(-.2, .2), 34, 9.4, c[("near1", "near2", "near3", "near4")[int(p.random.integers(4))]], point=.9)
    for k in range(16):
        p.petal(p.random.uniform(90, 290), p.random.uniform(474, 634), p.random.uniform(0, 6), 14, 7, c["leaf" if k % 2 else "near4"], point=.8)


def stem(p, c, x, foot, wide, tones, lean):
    dark, light = tones
    at = lambda y: x + lean * (foot - y) / foot * 3
    y = foot
    while y > -40:
        up = y - wide * 1.2 - p.random.uniform(34, 46)
        p.shape([(at(y) - wide / 2, y), (at(up) - wide / 2, up), (at(up) + wide / 2, up), (at(y) + wide / 2, y)], c[dark])
        if wide > 8:
            p.shape([(at(y) - wide / 2, y), (at(up) - wide / 2, up), (at(up) - wide * .02, up), (at(y) - wide * .02, y)], c[light])
        if wide > 7:
            p.box(at(y) - wide / 2 - 1.4, y - 2.6, wide + 2.8, 5.2, c["joint" if wide > 11 else light])
        y = up


def gate(p, c, x, y, half, tall):
    s = half / 68
    post = max(13 * s, 5.4)
    for side in (-1, 1):
        p.box(x + side * half * .86 - post / 2, y - tall, post, tall, c["red"]); p.box(x + side * half * .86 + (post * .1 if side > 0 else -post / 2), y - tall, post * .4, tall, c["redlit" if side < 0 else "redshade"])
        p.box(x + side * half * .86 - post * .68, y - max(16 * s, 6), post * 1.36, max(16 * s, 6), c["dark"])
    p.box(x - half * 1.04, y - tall * .78, half * 2.08, max(11 * s, 5.4), c["red"])
    top = lambda d: [(x + t * half * 1.32, y - tall - d + 9 * s * t * t * -1) for t in np.linspace(-1, 1, 16)]
    p.shape([*top(max(17 * s, 7)), *top(0)[::-1]], c["red"]); p.shape([*top(max(25 * s, 12)), *top(max(16 * s, 6.4))[::-1]], c["dark"])
    if s > .5:
        p.box(x - 11 * s, y - tall, 22 * s, tall * .22, c["dark"]); p.box(x - 7 * s, y - tall + 4 * s, 14 * s, tall * .16, c["lit"])


def lantern(p, c, x, y, s):
    box = lambda a, b, w, h, tone: p.box(x + a * s, y + b * s, w * s, h * s, c[tone])
    box(-22, -8, 44, 10, "stone1"); box(-16, -17, 32, 10, "stone2"); box(-8, -54, 16, 38, "stone2"); box(1, -54, 7, 38, "stone1")
    box(-19, -63, 38, 10, "stone3"); box(-15, -88, 30, 26, "stone1"); box(-9, -84, 18, 19, "lit"); box(-2, -84, 4.8, 19, "stone1")
    p.shape([(x - 30 * s, y - 84 * s), (x - 11 * s, y - 104 * s), (x + 11 * s, y - 104 * s), (x + 30 * s, y - 84 * s), (x + 20 * s, y - 87 * s), (x - 20 * s, y - 87 * s)], c["stone2"])
    p.shape([(x - 30 * s, y - 84 * s), (x - 11 * s, y - 104 * s), (x, y - 104 * s), (x - 10 * s, y - 87 * s)], c["moss"])
    p.round(x, y - 109 * s, 6.4 * s, 7.4 * s, c["stone3"])


ONSEN = {
    "sky1": "#161c40", "sky2": "#232d5e", "sky3": "#3a4a82", "hill1": "#4c5e94", "hill2": "#33426f", "snow1": "#fbfaff", "snow2": "#d6def2", "snow3": "#a7b6dc", "snow4": "#7a8cc0",
    "wood1": "#3c2229", "wood2": "#6a3a36", "wood3": "#99593f", "lit1": "#fff0ae", "lit2": "#ffcf62", "lit3": "#f6a044", "red": "#c23b3d", "redlit": "#e8694c", "redshade": "#832c40",
    "pine1": "#16343f", "pine2": "#2b5a58", "stone1": "#454a6c", "stone2": "#6a7196", "stone3": "#939cc0", "water1": "#1f3a62", "water2": "#33608a", "water3": "#64a0b6", "steam": "#c5d3e6", "gold": "#e9963e",
}


def onsen(p):
    """A bath house on a snowy night, every window lit."""
    c = ONSEN
    p.bands([c["sky1"], c["sky2"], c["sky3"]], [-20, 74, 146], sway=4, long=240)
    p.shape([(-20, 216), (40, 150), (92, 186), (160, 112), (228, 178), (286, 134), (380, 206), (380, 330), (-20, 330)], c["hill1"])
    p.shape([(160, 112), (228, 178), (240, 240), (190, 230), (176, 170)], c["hill2"]); p.shape([(40, 150), (92, 186), (100, 240), (60, 230)], c["hill2"]); p.shape([(286, 134), (380, 206), (380, 260), (310, 220)], c["hill2"])
    for x, y, w in ((160, 112, 34), (40, 150, 24), (286, 134, 28)):
        p.shape([(x, y - 1), (x + w, y + w * .92), (x + w * .4, y + w * .66), (x + w * .1, y + w * 1.2), (x - w * .4, y + w * .74), (x - w, y + w * 1.1)], c["snow2"])
    for k, x in enumerate(range(-6, 380, 24)):
        snowy(p, c, x + p.random.uniform(-6, 6), 288 + p.random.uniform(-10, 10), p.random.uniform(76, 118))
    # The house: a tower of three floors, a wing on each side.
    for x, y, half, high, wins in ((66, 300, 72, 102, 4), (302, 312, 66, 92, 4)):
        wing(p, c, x, y, half, high, wins); snowroof(p, c, x, y, half + 13, 36, half * .56)
    for y, half, high, wins, tall in ((286, 76, 124, 5, 40), (222, 62, 46, 4, 32), (166, 48, 40, 3, 44)):
        wing(p, c, 184, y, half, high, wins); snowroof(p, c, 184, y, half + 15, tall, half * .56 if y == 166 else half * .84)
    p.shape([(150, 366), (164, 344), (204, 344), (218, 366)], c["snow2"]); p.shape([(146, 370), (150, 362), (218, 362), (222, 370)], c["snow4"])
    p.box(158, 370, 52, 44, c["wood1"]); p.box(163, 374, 20, 40, c["lit2"]); p.box(186, 374, 20, 40, c["lit1"])
    for k in range(4):
        p.shape([(159 + k * 13, 370), (170.5 + k * 13, 370), (170.5 + k * 13, 390), (159 + k * 13, 390)], c["red" if k % 2 else "redshade"])
    # Snow on the bank, and stones down to the water.
    p.land([(-20, 414), (70, 402), (180, 412), (290, 402), (380, 412)], c["snow2"]); p.land([(-20, 436), (90, 424), (200, 432), (380, 422)], c["snow3"])
    p.bands([c["water2"], c["water1"]], [462, 560], sway=6, long=170)
    for k in range(34):
        y = 474 + k * 5
        near = (184, 66, 302)[k % 3] + p.random.uniform(-30, 30)
        p.lens(near if k % 4 else p.random.uniform(0, 360), y, p.random.uniform(18, 40), 3.5 + k * .04, c[("lit3", "water3", "gold", "water1", "lit2")[k % 5]])
    for x, y, w, h in ((16, 462, 34, 24), (62, 470, 26, 16), (108, 466, 28, 18), (252, 466, 30, 19), (300, 472, 26, 17), (346, 462, 34, 26), (6, 548, 30, 24), (350, 560, 34, 28), (22, 612, 46, 32), (332, 624, 50, 34), (86, 632, 34, 18), (270, 636, 32, 16)):
        p.rock(x, y, w, h, (c["stone1"], c["stone2"], c["stone3"])); p.smooth([(x - w * .8, y - h * .2), (x - w * .5, y - h * .86), (x, y - h * 1.12), (x + w * .5, y - h * .94), (x + w * .74, y - h * .34), (x + w * .3, y - h * .5), (x - w * .1, y - h * .3), (x - w * .5, y - h * .36)], c["snow1"])
    # A red bridge with snow on its rail.
    rise = lambda s, y: y - 40 * (1 - s * s)
    line = lambda y, half=112: [(180 + s * half, rise(s, y)) for s in np.linspace(-1, 1, 24)]
    p.shape([*line(530), *line(547)[::-1]], c["redshade"]); p.shape([*line(522), *line(533)[::-1]], c["snow2"])
    for s in np.linspace(-.96, .96, 9):
        x, y = 180 + s * 112, rise(s, 524)
        p.box(x - 4, y - 40, 8, 48, c["red"]); p.round(x, y - 42, 6, 5, c["snow1"])
    p.shape([*line(494), *line(504)[::-1]], c["redlit"]); p.shape([*line(488), *line(496)[::-1]], c["snow1"])
    for s in (-1, 1):
        x = 180 + s * 112
        p.box(x - 7, 480, 14, 70, c["redshade"]); p.box(x - 9, 462, 18, 20, c["wood1"]); p.box(x - 5.4, 465, 10.8, 14, c["lit1"]); p.shape([(x - 15, 464), (x, 450), (x + 15, 464)], c["snow1"])
    # Steam off the pool, and the nearest trees.
    for x, y, wide, tone in ((104, 596, 40, "steam"), (150, 604, 34, "snow3"), (206, 592, 42, "steam"), (240, 612, 34, "snow3"), (172, 626, 46, "steam")):
        for k in range(4):
            p.lens(x + 9 * np.sin(k * 1.7 + x), y - k * 9, wide * (1 - k * .2), 4.4, c[tone], lean=.06 * (-1) ** k)
    snowy(p, c, 10, 470, 190); snowy(p, c, 352, 474, 206); snowy(p, c, 46, 456, 104)
    for k in range(34):
        x, y = p.random.uniform(4, 356), p.random.uniform(6, 440)
        p.round(x, y, 3.6, 3.6, c["snow1" if k % 3 else "snow2"])


def snowy(p, c, x, y, tall):
    """A conifer with snow lying on every bough."""
    p.cedar(x, y, tall, c["pine1"], c["pine2"], half=.21)
    layers = max(3, int(tall / 17))
    for k in range(layers):
        low = y - tall * (.06 + .86 * k / layers)
        out = tall * .21 * (1 - k / layers) + 2.4
        high = tall * .3 / layers + 3
        p.shape([(x - out, low + tall * .02), (x - out * .3, low - high), (x + out * .36, low - high * .9), (x + out, low + tall * .02), (x + out * .42, low - high * .18), (x, low + high * .24), (x - out * .46, low - high * .1)], c["snow1" if k % 2 else "snow2"])


def wing(p, c, x, y, half, high, many):
    p.box(x - half, y, 2 * half, high, c["wood2"]); p.box(x + half * .82, y, half * .18, high, c["wood1"])
    pitch = 2 * half / many
    rows = 1 if high < 60 else 2
    for row in range(rows):
        top = y + 9 + row * 46
        for k in range(many):
            wx = x - half + k * pitch + 3
            tall = 27 if rows == 1 else 30
            p.box(wx, top, pitch - 6, tall, c["wood1"])
            for bar in range(2):
                wide = (pitch - 12) / 2
                p.box(wx + 2.4 + bar * (wide + 1.4), top + 2.4, wide, tall - 4.8, c[("lit2", "lit1", "lit3")[(k + bar + row) % 3]])
        p.box(x - half - 7, top + 33, 2 * half + 14, 5.4, c["wood3"])
        for k in range(int(half / 7)):
            p.box(x - half - 5 + k * 14.6, top + 27, 5, 7, c["wood3"])


def snowroof(p, c, x, y, half, tall, top):
    p.roof(x, y + 3, half, tall, top, (c["snow1"], c["snow2"], c["snow4"]), lift=8, ribs=3, under=c["wood1"], droop=6)
    p.box(x - top - 3, y - tall - 1, 2 * top + 6, 7, c["snow3"])
    for k in range(int(half / 9)):
        s = -.9 + k * 1.8 / (int(half / 9) - 1)
        ey = y + 8 - 8 * abs(s) ** 3.2
        p.shape([(x + s * half - 3.4, ey), (x + s * half + 3.4, ey), (x + s * half, ey + 13)], c["snow2" if k % 2 else "snow3"])


PEONIES = {
    "back1": "#233a52", "back2": "#33566b", "back3": "#517e8a", "leaf1": "#1f4b43", "leaf2": "#35705a", "leaf3": "#5e9a68", "leaf4": "#9cc27a",
    "red1": "#7c1f3f", "red2": "#ad2f52", "red3": "#d5526c", "red4": "#ee8590", "pink1": "#c9608f", "pink2": "#e58fb2", "pink3": "#f5b8cc", "pink4": "#fddde2",
    "cream1": "#d9a878", "cream2": "#f1cda0", "cream3": "#fbe6c6", "cream4": "#fff8ea", "gold": "#f0a93a", "goldlit": "#fbd672", "wood": "#5d3a3c", "woodlit": "#946252",
    "blue1": "#2c4f9a", "blue2": "#4f83cf", "blue3": "#96bfea", "chest": "#e98a4a", "white": "#ffffff", "dark": "#1f1c30",
}


def peonies(p):
    """Peonies as large as plates, two birds and a butterfly."""
    c = PEONIES
    p.bands([c["back2"], c["back1"], c["back2"], c["back3"]], [-20, 170, 360, 540], sway=12, long=200)
    for x, y, r in ((40, 60, 40), (320, 210, 50), (30, 390, 46), (300, 600, 52), (180, 30, 34)):
        p.round(x, y, r, r, c["back3"]); p.round(x - 5, y - 5, r * .66, r * .66, c["back2"])
    p.ribbon([(-10, 250), (80, 216), (170, 226), (260, 180), (370, 128)], [15, 13, 12, 10, 8], c["wood"]); p.ribbon([(-10, 246), (80, 212), (170, 222), (260, 177), (370, 126)], [6, 5.4, 5.4, 5, 5], c["woodlit"])
    p.ribbon([(150, 224), (176, 300), (160, 420), (190, 660)], [9, 11, 13, 16], c["wood"]); p.ribbon([(146, 224), (172, 300), (156, 420), (184, 660)], [5, 5, 5.4, 6], c["woodlit"])
    for x, y, a, s in ((60, 232, 2.4, 78), (110, 214, -2.2, 74), (204, 200, -1.2, 70), (240, 206, 1.2, 78), (330, 146, .9, 66), (30, 262, 1.4, 70), (172, 300, .3, 86), (164, 330, 2.9, 84), (160, 440, .1, 92), (164, 470, 2.7, 88),
                       (180, 560, -.4, 94), (184, 590, 3.4, 90), (290, 160, -1.9, 66), (176, 250, 2.7, 64), (186, 620, .3, 96), (340, 420, 2.3, 80), (20, 560, -.6, 84), (350, 40, 2.4, 84), (10, 20, .7, 80), (120, 10, 1.6, 60)):
        for turn, size in ((0, 1), (.7, .8), (-.7, .8)):
            leaf_blade(p, c, x, y, a + turn, s * size)
    for x, y, s, tones in ((92, 118, 84, "red"), (270, 330, 94, "pink"), (74, 480, 90, "cream"), (268, 556, 82, "red"), (286, 66, 62, "cream"), (170, 392, 44, "red"), (24, 330, 44, "pink"), (150, 612, 48, "pink")):
        peony(p, c, x, y, s, [c[tones + k] for k in "1234"])
    for x, y, s, tones in ((196, 158, 23, "pink"), (346, 246, 24, "red"), (20, 190, 22, "cream"), (352, 470, 22, "cream")):
        p.round(x, y, s, s, c[tones + "1"]); p.petal(x, y + s, -2.0, s * 1.9, s * 1.1, c[tones + "2"], point=.4); p.petal(x, y + s, -1.2, s * 1.9, s * 1.1, c[tones + "3"], point=.4); p.petal(x, y + s, -1.6, s * 1.6, s * .8, c[tones + "4"], point=.4)
        for a in (-2.7, -1.6, -.4):
            p.petal(x, y + s, a, s * .8, s * .46, c["leaf3"], point=.8)
    bird(p, c, 142, 216, 1, 1); bird(p, c, 226, 456, .92, -1)
    x, y = 196, 86
    for side in (-1, 1):
        p.petal(x, y, -1.57 + side * .82, 44, 32, c["gold"], point=.2); p.petal(x, y, -1.57 + side * .82, 32, 19, c["goldlit"], point=.2, start=4)
        p.petal(x, y, 1.57 - side * .7, 30, 24, c["chest"], point=.15); p.round(x + side * 14, y + 17, 4.4, 4.4, c["blue2"]); p.round(x + side * 27, y - 27, 4.6, 4.6, c["white"])
    p.ribbon([(x, y - 14), (x, y + 22)], [6, 7, 5.4], c["dark"], bent=False)


def leaf_blade(p, c, x, y, a, s):
    p.petal(x, y, a, s, s * .34, c["leaf1"], point=.85); p.petal(x, y, a - .06, s * .94, s * .19, c["leaf2"], point=.85)
    way, side = np.array([np.cos(a), np.sin(a)]), np.array([np.sin(a), -np.cos(a)])
    for k in range(3):
        at = np.array([x, y]) + way * s * (.2 + k * .2) + side * s * .015
        p.petal(*at, a - .62, s * .2, s * .075 + 2.4, c["leaf3" if k % 2 else "leaf4"], point=.8)


def peony(p, c, x, y, s, tones):
    """Ruffled petals in rings, the outer ones wide and low, the inner ones cupped round the gold."""
    for ring, (far, many, size) in enumerate(((.66, 9, .46), (.52, 8, .4), (.36, 7, .34), (.2, 5, .27))):
        turn = ring * .5 + p.random.uniform(0, 1)
        for k in range(many):
            a = turn + k * 6.2832 / many
            px, py = x + s * far * np.cos(a), y + s * far * .94 * np.sin(a)
            for shrink, tone in ((1, ring), (.7, ring + 1)):
                r = s * size * shrink
                edge = [(px + r * (1 + .1 * np.sin(5 * t + k)) * np.cos(t) - np.cos(a) * r * .22 * (shrink < 1), py + r * .88 * (1 + .1 * np.sin(5 * t + k)) * np.sin(t) - np.sin(a) * r * .22 * (shrink < 1)) for t in np.linspace(0, 6.2832, 26)[:-1]]
                p.shape(edge, tones[min(tone, 3) if (k + ring) % 3 or shrink == 1 else max(min(tone, 3) - 1, 0)])
    p.round(x, y, s * .15, s * .14, c["gold"])
    for k in range(7):
        p.round(x + s * .13 * np.cos(k * .9), y + s * .12 * np.sin(k * .9), 3.4, 3.4, c["goldlit"])


def bird(p, c, x, y, s, way):
    at = lambda points: [(x + way * a * s, y + b * s) for a, b in points]
    p.shape(at([(-30, -8), (-78, 26), (-70, 32), (-60, 30), (-24, 4)]), c["blue1"]); p.shape(at([(-34, -4), (-72, 28), (-66, 31), (-28, 4)]), c["blue2"])
    p.smooth(at([(26, -44), (36, -34), (32, -18), (18, -2), (-8, 6), (-34, 0), (-30, -12), (-8, -30), (8, -46)]), c["blue2"])
    p.smooth(at([(34, -32), (32, -16), (18, 0), (-6, 6), (-20, 4), (2, -10), (18, -26)]), c["chest"]); p.smooth(at([(18, -2), (-6, 6), (-26, 4), (-6, -3)]), c["white"])
    p.smooth(at([(6, -32), (12, -18), (-10, -4), (-44, 6), (-24, -14), (-8, -28)]), c["blue1"])
    for k in range(3):
        p.shape(at([(-2 - k * 11, -21 + k * 6), (4 - k * 11, -16 + k * 6), (-16 - k * 11, -5 + k * 5), (-22 - k * 9, -7 + k * 5)]), c["blue3"])
    p.smooth(at([(8, -48), (22, -52), (34, -44), (34, -34), (22, -32), (10, -36)]), c["blue2"]); p.smooth(at([(9, -46), (20, -52), (31, -47), (22, -44)]), c["blue3"])
    p.shape(at([(34, -42), (47, -36), (34, -33)]), c["gold"]); p.round(*at([(25, -40)])[0], 3.2 * s, 3.2 * s, c["dark"])


# (scene, its box, colours in all, pieces to stop at, what lies flat, what keeps one colour)
GARDENS = {
    "wisteria": (wisteria, WISTERIA, 48, 900, ("sky1", "sky2", "sky3", "water1", "water2", "water3"), ("gold",)),
    "lotus": (lotus, LOTUS, 48, 950, ("water1", "water2", "water3", "water4"), ("gold", "goldlit", "dark")),
    "bamboo": (bamboo, BAMBOO, 48, 900, (), ("lit", "joint", "dark")),
    "onsen": (onsen, ONSEN, 48, 900, ("sky1", "sky2", "sky3", "water1", "water2", "water3"), ("lit1", "lit2", "lit3")),
    "peonies": (peonies, PEONIES, 48, 900, (), ("gold", "goldlit", "dark", "white")),
}
