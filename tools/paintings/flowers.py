"""Pictures of flowers for Quiet Colours."""
import numpy as np

from brushes import curve

BOUQUET = {
    "wall": "#24414d", "walllit": "#335663", "table": "#b98a5e", "tablelit": "#d9b07d",
    "leaf1": "#1f5a4c", "leaf2": "#3f7f5b", "leaf3": "#7ba968", "leaf4": "#b4cb8b",
    "rose1": "#a63a62", "rose2": "#d4648a", "rose3": "#ee94ac", "rose4": "#fac4ca", "rose5": "#ffe6df",
    "wine1": "#4f1a38", "wine2": "#7f2447", "wine3": "#b23855",
    "sun1": "#c9522e", "sun2": "#ea7d3c", "sun3": "#f7a84f", "sun4": "#fdd07e",
    "cream": "#fff5e0", "creamshade": "#ead9bf", "blue1": "#33548f", "blue2": "#7597c9",
}


def peony(p, x, y, r, tones, heart):
    """Ruffled petals in three rows, each lying over the one before it."""
    turn = p.random.uniform(0, 6)
    for ring, (far, count, wide) in enumerate(((1, 8, 0.86), (0.75, 8, 0.66), (0.48, 6, 0.6))):
        for k in range(count):
            a = turn + ring * 0.5 + k * 2 * np.pi / count + p.random.uniform(-0.06, 0.06)
            way, across = np.array([np.cos(a), np.sin(a) * 0.93]), np.array([-np.sin(a), np.cos(a) * 0.93])
            edge = [(0.12, -0.12), (0.5, -0.4), (0.8, -0.46), (0.93, -0.3), (0.9, -0.1), (1, 0.08), (0.9, 0.24), (0.86, 0.42), (0.52, 0.42), (0.12, 0.12)]
            low = ((0, 1), (2, 3), (len(tones) - 1, 2))[ring][k % 2]
            p.smooth([np.array([x, y]) + way * u * far * r + across * v * wide * r for u, v in edge], tones[min(low, len(tones) - 1)])
    p.round(x, y, r * 0.2, r * 0.19, tones[1]); p.round(x, y, r * 0.11, r * 0.1, heart)


def dahlia(p, x, y, r, tones, rings):
    """Rows of pointed petals, each row lighter and set between the petals of the last."""
    turn = p.random.uniform(0, 1)
    for ring, (far, count) in enumerate(rings):
        for k in list(range(0, count, 2)) + list(range(1, count, 2)):
            a = turn + (k + 0.5 * (ring % 2)) * 2 * np.pi / count
            wide = 2 * np.pi * far * r * 0.66 / count * 1.28
            p.petal(x, y, a, far * r, max(wide, 7), tones[min(ring + k % 2, len(tones) - 1)], 0.35)
    p.round(x, y, r * 0.17, r * 0.17, tones[0]); p.round(x, y, max(r * 0.09, 3.4), max(r * 0.09, 3.4), tones[-1])


def spray(p, line, size, tones, wide=0.5, every=3):
    """A stem with leaves in pairs."""
    bent = curve(line, steps=8)
    p.ribbon(line, [5, 5], tones[0])
    for k in range(every, len(bent), every):
        way = np.arctan2(*(bent[k] - bent[k - 1])[::-1])
        grow = size * (1 - 0.35 * k / len(bent))
        for s in (-1, 1):
            p.petal(*bent[k], way + s * 0.85, grow, grow * wide, tones[0 if s > 0 else 1], 0.5)
    way = np.arctan2(*(bent[-1] - bent[-2])[::-1])
    p.petal(*bent[-1], way, size * 0.75, size * 0.36, tones[1], 0.5)


def bouquet(p):
    c = BOUQUET
    p.box(-5, -5, 370, 650, c["wall"])
    p.shape([(230, -5), (365, -5), (365, 330), (110, 566), (-5, 566), (-5, 210)], c["walllit"])
    p.box(-5, 560, 370, 90, c["table"]); p.lens(186, 604, 170, 15, c["wall"]) ; p.box(-5, 560, 370, 8, c["tablelit"])
    p.lens(60, 632, 74, 5, c["tablelit"]); p.lens(316, 626, 56, 5, c["tablelit"])
    # A painted jar.
    jar = [(138, 452), (142, 470), (116, 496), (104, 532), (112, 572), (138, 604), (180, 610), (222, 604), (248, 572), (256, 532), (244, 496), (218, 470), (222, 452)]
    shape = curve(jar)
    p.shape(shape, c["cream"])
    with p.within(p.cover(lambda b: b.shape(shape, "#ffffff"))):
        p.shape([*curve([(222, 440), (206, 480), (226, 520), (222, 570), (196, 620)]), (280, 620), (280, 440)], c["creamshade"])
        p.box(90, 478, 180, 7, c["blue1"]); p.box(90, 584, 180, 7, c["blue1"])
        for k, x in enumerate((116, 180, 244)):
            for a in range(8): p.petal(x, 533, a * np.pi / 4, 29 if a % 2 == 0 else 20, 13, c["blue1" if a % 2 == 0 else "blue2"], 0.6)
            p.round(x, 533, 5.5, 5.5, c["sun3"])
        for x in (148, 212):
            for s in (-1, 1): p.petal(x, 533, s * np.pi / 2, 38, 13, c["blue2"], 0.7)
            p.round(x, 533, 5, 5, c["blue1"])
    # Greenery behind.
    dark, mid, light, pale = c["leaf1"], c["leaf2"], c["leaf3"], c["leaf4"]
    for line, size, tones in (([(130, 300), (84, 180), (50, 52)], 38, (mid, light)), ([(230, 300), (284, 170), (314, 46)], 38, (mid, light)), ([(180, 300), (172, 140), (184, 22)], 36, (mid, pale)),
                              ([(150, 430), (90, 462), (30, 466)], 31, (mid, light)), ([(214, 430), (276, 466), (334, 470)], 31, (mid, pale))):
        spray(p, line, size, tones)
    for ring, (far, count, tone) in enumerate(((1, 17, "leaf1"), (0.93, 16, "leaf2"))):
        for k in range(count):
            a = (k + 0.5 * ring) * 2 * np.pi / count
            x, y = 180 + 118 * np.cos(a) * far, 262 + 140 * np.sin(a) * far
            p.petal(x, y, a, 62, 32, c[tone], .7)
            if ring: p.petal(x + 8 * np.cos(a), y + 8 * np.sin(a), a + .07, 48, 11, light, .8)
    p.round(180, 262, 136, 158, dark)
    for k in range(16):
        a = k * 2.4; d = 26 + 7 * k
        p.petal(180 + d * np.cos(a), 262 + 1.1 * d * np.sin(a), a + .5, 46, 22, c[("leaf2", "leaf3")[k % 2]], .7)
    berries = ((102, 186), (258, 184), (122, 340), (252, 346), (182, 146), (24, 388), (340, 366), (16, 262), (346, 258))
    for x, y in berries: p.ribbon([(x, y), (180, 290)], [6, 6], mid, bent=False)
    rose = [c["rose1"], c["rose2"], c["rose3"], c["rose4"], c["rose5"]]
    cream = [c["rose3"], c["rose4"], c["rose5"], c["cream"]]
    wine = [c["wine1"], c["wine2"], c["wine3"], c["rose2"]]
    sun = [c["sun1"], c["sun2"], c["sun3"], c["sun4"]]
    full, small = ((1, 14), (0.76, 11), (0.5, 8)), ((1, 11), (0.68, 8))
    dahlia(p, 182, 82, 46, wine, small)
    peony(p, 98, 118, 53, cream, c["sun3"]); peony(p, 266, 116, 54, rose[:4], c["sun4"])
    dahlia(p, 48, 212, 47, sun, small); dahlia(p, 318, 210, 47, wine, small)
    dahlia(p, 118, 410, 48, wine, small); dahlia(p, 296, 402, 42, sun, small)
    peony(p, 62, 324, 55, rose, c["sun4"]); peony(p, 302, 308, 56, cream, c["sun3"])
    peony(p, 208, 404, 55, rose[:4], c["sun4"])
    dahlia(p, 180, 248, 84, sun, full)
    # Berries in the gaps.
    for x, y in berries:
        for ox, oy, tone in ((-6, 4, "wine3"), (7, 3, "wine2"), (0, -7, "wine3")): p.round(x + ox, y + oy, 7, 7, c[tone])
    for x, y, a in ((58, 594, .4), (300, 598, 2.8), (330, 612, 1)):
        p.petal(x, y, a, 26, 14, c["rose3"], .3); p.petal(x + 4, y + 2, a + .2, 17, 7, c["rose4"], .3)


IRISES = {
    "sky": "#fbf3cc", "mist": "#e3edc4", "far1": "#b3d49a", "far2": "#8dbd88", "far3": "#5b9a75", "dark": "#1f5147", "deep": "#17403f",
    "wis1": "#5d4a9c", "wis2": "#8470c4", "wis3": "#ab97de", "wis4": "#d3c2f0", "wis5": "#f1e6fa",
    "iris1": "#3b2f7f", "iris2": "#5a4fb8", "iris3": "#8a86dc", "gold": "#f9cf4e", "leaf1": "#2f7a56", "leaf2": "#63a656", "leaf3": "#a0cb5e",
    "plank1": "#c08a5c", "plank2": "#a46f49", "plank3": "#dcae7c", "post": "#5a3d38", "water1": "#4d9a9c", "water2": "#80bfb2", "pink": "#ee9dbb",
}


def irises(p):
    c = IRISES
    p.bands([c["sky"], c["mist"]], [-20, 190], sway=3)
    p.land([(-20, 262), (60, 236), (150, 252), (240, 230), (380, 250)], c["far1"])
    for x, y, w, h, n in ((40, 262, 44, 32, 5), (120, 266, 34, 24, 4), (232, 258, 40, 30, 5), (318, 262, 46, 34, 5)): p.crown(x, y, w, h, [c["far3"], c["far2"], c["far1"]], n)
    p.land([(-20, 292), (90, 280), (200, 290), (300, 278), (380, 288)], c["far2"])
    p.land([(-20, 304), (100, 298), (220, 304), (380, 298)], c["water2"])
    p.land([(-20, 366), (120, 372), (250, 360), (380, 370)], c["water1"])
    for x, y, w, h, tone in ((150, 338, 54, 5, "water1"), (320, 346, 44, 5, "water1"), (40, 350, 40, 5, "water1"), (300, 384, 50, 6, "water2"), (60, 392, 50, 6, "water2")):
        p.lens(x, y, w, h, c[tone])

    def clump(x, y, tall, count, tones):
        """Sword leaves standing in a fan."""
        for k, a in enumerate(np.linspace(-0.5, 0.5, count)[np.argsort(-np.abs(np.linspace(-1, 1, count)))]):
            p.petal(x + a * tall * 0.4, y, -np.pi / 2 + a, tall * (1 - 0.35 * abs(a)), max(tall * 0.13, 7), tones[k % len(tones)], 1)

    def bloom(x, y, r, kind):
        """An iris: three petals standing and three falling, a tongue of gold on each of those."""
        low, mid, high = kind
        p.ribbon([(x, y), (x + r * .1, y + r * 2.4)], [5, 5], c["leaf1"])
        for a in (-2.15, -1.0): p.petal(x, y, a, r * 1.02, r * .72, mid, .15)
        p.petal(x, y + r * .05, -np.pi / 2, r * 1.2, r * .74, high, .15)
        for a in (2.72, 0.42): p.petal(x, y, a, r * 1.15, r * .74, low, .05); p.petal(x, y, a, r * .55, max(r * .26, 5.4), c["gold"], .5)
        p.petal(x, y - r * .1, np.pi / 2, r * 1.2, r * .86, mid, .05); p.petal(x, y - r * .08, np.pi / 2, r * .6, max(r * .28, 5.6), c["gold"], .5)
    kinds = [(c["iris1"], c["iris2"], c["iris3"]), (c["iris2"], c["iris3"], c["wis4"]), (c["wis3"], c["wis4"], c["wis5"])]
    # Far beds, then the walk that turns its way between them.
    for k, x in enumerate((16, 58, 100, 262, 304, 346)):
        clump(x, 340 + 4 * (k % 2), 46, 4, [c["far3"], c["leaf2"], c["leaf1"]])
        for ox, oy in ((-9, -34), (9, -44)): p.puff(x + ox, 340 + oy, 7, 6, c[("iris2", "wis3", "pink")[(k + (ox > 0)) % 3]], 6)

    def deck(near, far, start, wide, count):
        """Boards laid crosswise from [near] to [far] away, on short posts."""
        at = lambda across, away, down=0.0: (180 + 236 * across / away, 214 + (430 + down) / away)
        end = start + wide
        for across in (start + 0.06, end - 0.06):
            for away in (near, (near + far) / 2): x, y = at(across, away); p.box(x - 5 / away - 1, y, 10 / away + 2, 40 / away, c["post"])
        p.shape([at(start, near), at(end, near), at(end, near, 16), at(start, near, 16)], c["post"])
        p.shape([at(start, far), at(start, near), at(start, near, 13), at(start, far, 13)], c["post"]); p.shape([at(end, far), at(end, near), at(end, near, 13), at(end, far, 13)], c["post"])
        cuts = 1 / np.linspace(1 / far, 1 / near, count + 1)
        for k, (u, v) in enumerate(zip(cuts, cuts[1:])):
            p.shape([at(start, u), at(end, u), at(end, v), at(start, v)], c[("plank1", "plank3", "plank2")[(k + count) % 3]])
    deck(3.9, 5.4, -0.1, 0.8, 3); deck(2.42, 4.0, -0.72, 0.8, 5); deck(1.5, 2.5, -0.12, 0.8, 6); deck(0.9, 1.56, -0.72, 0.8, 8)
    # Near beds.
    for x, y, tall, n in ((28, 440, 80, 5), (334, 462, 100, 6), (76, 470, 56, 4)):
        clump(x, y, tall, n, [c["leaf1"], c["leaf2"], c["dark"], c["leaf3"]])
    for x, y, r, k in ((14, 372, 16, 1), (50, 384, 17, 0), (306, 378, 17, 2), (344, 372, 18, 0)): bloom(x, y, r, kinds[k])
    p.shape([*curve([(204, 660), (226, 580), (270, 534), (320, 520), (380, 512)]), (380, 660)], c["dark"])
    p.shape([*curve([(-20, 520), (14, 540), (34, 590), (36, 660)]), (-20, 660)], c["dark"])
    for x, y, tall, n in ((240, 660, 118, 5), (290, 660, 150, 6), (346, 660, 170, 6), (4, 660, 130, 5)):
        clump(x, y, tall, n, [c["leaf1"], c["leaf2"], c["far3"], c["leaf3"]])
    for x, y, r, k in ((352, 498, 26, 1), (292, 516, 27, 0), (236, 566, 25, 2), (330, 574, 30, 2), (276, 604, 27, 1), (16, 530, 26, 0), (24, 610, 25, 2), (352, 626, 24, 0)): bloom(x, y, r, kinds[k])
    # Wisteria over everything, hanging from its frame.
    p.box(-5, 26, 370, 10, c["post"]); p.box(-5, 64, 370, 8, c["post"])
    for x in (22, 112, 250, 340): p.box(x - 5, -5, 10, 92, c["post"])
    for x, y, w, h, n in ((30, 14, 50, 22, 5), (112, 22, 44, 20, 4), (190, 10, 48, 20, 5), (268, 22, 46, 20, 4), (342, 12, 40, 24, 4)): p.crown(x, y, w, h, [c["dark"], c["leaf1"], c["leaf2"], c["leaf3"]], n - 1)

    def raceme(x, y, wide, long, tones):
        steps = max(4, int(long / 19))
        for k in range(steps):
            t = k / (steps - 1)
            w = wide * (1 - .72 * t ** 1.3); down = y + t * long
            p.puff(x + 2 * np.sin(k * 2), down, w, long / steps * .82, tones[min(int(t * len(tones)), len(tones) - 1)], 8)
    purple, pale = [c["wis1"], c["wis2"], c["wis3"], c["wis4"]], [c["wis2"], c["wis3"], c["wis4"], c["wis5"]]
    for x, y, w, long, tones in ((52, 62, 17, 96, pale), (128, 58, 16, 82, purple), (208, 58, 16, 92, pale), (290, 60, 17, 88, purple),
                                 (16, 60, 20, 150, purple), (90, 64, 19, 138, purple), (168, 60, 19, 124, purple), (250, 64, 20, 142, purple), (326, 60, 21, 160, pale), (358, 60, 17, 116, purple)):
        raceme(x, y, w, long, tones)


FLOWERS = {
    "bouquet": (bouquet, BOUQUET, 300),
    "irises": (irises, IRISES, 300),
}
