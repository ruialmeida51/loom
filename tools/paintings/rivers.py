"""Pictures of rivers and fields for Quiet Colours."""
import numpy as np

from brushes import curve
from easel import SCALE

TERRACES = {
    "sky1": "#7fa8cf", "sky2": "#b4c8dc", "sky3": "#f2d3c4", "sky4": "#fbc69b", "sky5": "#ffe2a8", "sun": "#fff7d9",
    "far1": "#a9b0c9", "far2": "#8197b0", "far3": "#5f8590", "mist": "#e6dcd6",
    "water1": "#fdcf8f", "water2": "#f6b795", "water3": "#93bcd6", "water4": "#cfe0df",
    "green1": "#22504a", "green2": "#3a7450", "green3": "#66984f", "green4": "#9cbb58", "green5": "#cfd877",
    "river": "#4f8fb3", "riverlit": "#7fb7cc", "riverdark": "#33688f", "wood": "#5e4338", "thatch": "#c59a5c",
}


def terraces(p):
    c = TERRACES
    p.bands([c["sky1"], c["sky2"], c["sky3"], c["sky4"], c["sky5"]], [-20, 58, 104, 146, 184], sway=2, long=280)
    p.round(214, 194, 48, 48, c["sky5"]); p.round(214, 194, 28, 28, c["sun"])
    for x, y, w, h, tone in ((70, 40, 70, 6, "sky2"), (290, 34, 60, 6, "sky2"), (60, 84, 60, 6, "sky3"), (300, 80, 62, 7, "sky3"), (120, 128, 60, 6, "sky4"), (330, 126, 50, 6, "sky4"), (40, 166, 50, 6, "sky5")):
        p.lens(x, y, w, h, c[tone])
    p.shape([(-10, 260), (-10, 176), (28, 150), (58, 172), (86, 158), (124, 200), (168, 232), (200, 262)], c["far1"])
    p.shape([(190, 264), (240, 224), (272, 182), (300, 194), (330, 152), (372, 176), (372, 264)], c["far1"])
    p.shape([(30, 150), (58, 172), (50, 200), (74, 226), (60, 262), (120, 262), (90, 210)], c["far2"]) ; p.shape([(330, 152), (372, 176), (372, 264), (330, 264), (344, 214), (326, 190)], c["far2"])
    p.land([(-20, 214), (40, 206), (110, 232), (190, 250), (260, 238), (330, 214), (380, 208)], c["far2"])
    for x, y, w in ((90, 240, 90), (280, 238, 80), (190, 252, 70)): p.lens(x, y, w, 7, c["mist"])
    p.land([(-20, 238), (50, 236), (130, 254), (200, 262), (290, 246), (380, 232)], c["far3"])
    # Terraces follow the lie of the land: bands of one smooth hillside.
    rows, columns = np.mgrid[0:p.sheet.size[1], 0:p.sheet.size[0]] / SCALE
    middle = 196 + 62 * np.sin((rows - 250) / 70) * np.clip((rows - 250) / 260, 0, 1)
    away = columns - middle
    lift = 104 * (1 - np.exp(-(away / 120) ** 2)) * np.clip((rows - 235) / 190, 0.18, 1.5)
    spur = 15 * np.sin(columns / 44 + 1.4 * np.sin(rows / 150)) * np.clip((rows - 240) / 200, 0.2, 1)
    lie = rows + lift + spur * np.clip(np.abs(away) / 90, 0.1, 1)
    deep = np.clip((lie - 262) / 430, 0, None) ** 0.78 * 13.5
    ground = lie > 262
    step, part = np.floor(deep).astype(int), deep % 1
    p.fill(ground, c["green2"])
    for k in range(0, step[ground].max() + 1):
        on = ground & (step == k)
        width = 46 + 7 * k
        cell = np.floor((columns + 37 * k + 8 * np.sin(rows / 9 + k)) / width).astype(int)
        for n in np.unique(cell[on]):
            here = on & (cell == n)
            early = ["water1", "green4", "water2", "green5", "water1", "green3"]
            late = ["water3", "green4", "water4", "green3", "water3", "green5"]
            tone = (early if k < 5 else late)[(n * 5 + k * 2) % 6]
            p.fill(here, c[tone])
        bank = 0.36 if k < 5 else 0.3
        p.fill(on & (part > 1 - bank), c["green1" if k % 2 else "green2"])
        if k > 6: p.fill(on & (part > 1 - bank) & (part < 1 - bank * 0.56), c["green3" if k % 2 else "green4"])
    # The river, holding the sunrise far off and the last of the night close by.
    half = 6 + 36 * np.clip((rows - 256) / 384, 0, 1) ** 1.2 + 3.5 * np.sin(rows / 17) * np.clip((rows - 300) / 200, 0, 1)
    flow = (rows > 256) & (np.abs(away) < half)
    p.fill((rows > 256) & (np.abs(away + 1.5) < half + 5 + 3 * np.sin(rows / 11)), c["green3"])
    with p.within(flow):
        p.bands([c["sun"], c["water1"], c["water2"], c["riverlit"], c["river"], c["riverdark"]], [240, 288, 338, 392, 456, 560], sway=5, long=90)
        for y, off, w, h, tone in ((322, -8, 14, 4, "sun"), (352, 8, 16, 4.5, "water1"), (376, -10, 18, 5, "riverlit"), (410, 12, 22, 5, "water2"), (432, -12, 20, 5, "river"), (448, 14, 22, 5, "water4"),
                                   (482, -16, 26, 6, "riverlit"), (508, 16, 26, 6, "riverdark"), (534, -10, 28, 6, "riverlit"), (586, 18, 30, 7, "river"), (612, -18, 32, 7, "river"), (570, -26, 22, 6, "riverlit")):
            p.lens(196 + 62 * np.sin((y - 250) / 70) * min((y - 250) / 260, 1) + off, y, w, h, c[tone])
    greens = [c["green1"], c["green2"], c["green3"], c["green4"]]
    for x, y, w, h, n in ((26, 262, 26, 18, 4), (70, 270, 18, 13, 3), (334, 256, 28, 20, 4), (292, 262, 18, 13, 3), (120, 276, 14, 10, 3)):
        p.crown(x, y, w, h, greens[:3] if w < 20 else greens, n)

    def hut(x, y, s):
        p.box(x - 17 * s, y - 20 * s, 34 * s, 20 * s, c["wood"]); p.box(x - 12 * s, y - 14 * s, 9 * s, 9 * s, c["sky5"]); p.box(x + 3 * s, y - 15 * s, 9 * s, 15 * s, c["green1"])
        p.shape([(x - 27 * s, y - 16 * s), (x - 8 * s, y - 42 * s), (x + 8 * s, y - 42 * s), (x + 27 * s, y - 16 * s)], c["thatch"])
        p.shape([(x + 4 * s, y - 42 * s), (x + 8 * s, y - 42 * s), (x + 27 * s, y - 16 * s), (x + 10 * s, y - 16 * s)], c["wood"])
    hut(84, 356, 1); hut(316, 418, 1.35)
    p.crown(48, 344, 22, 17, greens, 4); p.crown(354, 396, 24, 20, greens, 4); p.crown(284, 416, 13, 9, greens[:3], 3)
    # Someone out early.
    x, y = 66, 556
    p.box(x - 10, y - 14, 8, 17, c["wood"]); p.box(x + 2, y - 14, 8, 17, c["wood"])
    p.shape([(x - 11, y - 44), (x + 11, y - 44), (x + 15, y - 12), (x - 15, y - 12)], c["riverdark"]); p.box(x - 13, y - 26, 26, 6, c["water1"])
    p.ribbon([(x + 8, y - 40), (x + 20, y - 26)], [8, 6], c["riverdark"]); p.ribbon([(x + 22, y - 56), (x + 22, y + 4)], [5.4, 5.4], c["wood"], bent=False)
    p.round(x, y - 48, 7, 7, c["wood"]); p.shape([(x - 23, y - 49), (x, y - 67), (x + 23, y - 49), (x, y - 45)], c["thatch"]); p.shape([(x, y - 67), (x + 23, y - 49), (x + 4, y - 47)], c["sky5"])
    # Rice standing close by.
    for x, y, s in ((10, 660, 1), (62, 668, .74), (350, 660, 1.05), (300, 668, .74)):
        for k, a in enumerate((-0.72, 0.72, -0.36, 0.36, 0)):
            p.petal(x + a * 14, y, -np.pi / 2 + a, (104 - 22 * abs(a)) * s, 19 * s, c[("green1", "green1", "green3", "green2", "green4")[k]], 1)
        p.petal(x + 4 * s, y - 84 * s, -np.pi / 2 + 0.7, 32 * s, 13 * s, c["green5"], .5)


FALLS = {
    "sky": "#f6f3cf", "sky2": "#d9ecc6", "leaf1": "#153f3c", "leaf2": "#23614b", "leaf3": "#3d8553", "leaf4": "#74ab54", "leaf5": "#b5cf62", "leaf6": "#a3d0a4",
    "rock1": "#2b3a49", "rock2": "#455566", "rock3": "#657480", "rock4": "#8d9594", "rock5": "#b9b8a6",
    "fall": "#ffffff", "fall2": "#d6eef0", "fall3": "#a5d6de", "pool1": "#1c6a7c", "pool2": "#2a8f99", "pool3": "#55b7b3", "pool4": "#93d8c8",
    "bark": "#4b3a38", "barklit": "#7a5a46", "flower": "#f08a9a", "gold": "#f7c75e",
}


def falls(p):
    c = FALLS
    p.bands([c["sky2"], c["sky"]], [-20, 60], sway=3)
    p.land([(-20, 150), (60, 112), (120, 130), (180, 118), (260, 126), (380, 96)], c["leaf6"])
    for k, x in enumerate(np.linspace(20, 340, 11)):
        p.cedar(x, 178, 64 + 20 * abs(np.sin(k * 2.1)), c["leaf3"], c["leaf4"], 0.24)
    p.land([(-20, 172), (90, 158), (180, 166), (270, 156), (380, 160)], c["leaf4"])
    # Cliffs of standing stone, the far ones paler.
    back = p.cover(lambda b: b.shape([(60, 420), (66, 176), (110, 166), (180, 172), (250, 164), (300, 172), (304, 420)], "#ffffff"))
    p.stones(back, 17, [c["rock3"], c["rock4"], c["rock5"], c["rock2"]], 2.6)
    # The water comes over in two leaps.
    lip = [(146, 176), (152, 168), (212, 168), (218, 176)]
    p.shape([*lip, (222, 292), (226, 300), (138, 300), (142, 292)], c["fall"])
    for x, w, y0, y1, tone in ((150, 10, 176, 290, "fall3"), (168, 9, 182, 262, "fall2"), (184, 10, 172, 298, "fall3"), (203, 9, 190, 296, "fall2"), (213, 8, 176, 250, "fall3"),):
        p.streak(x + w / 2, y0, y1, w, c[tone])
    p.shape([(122, 306), (134, 292), (232, 290), (246, 304), (254, 396), (114, 396)], c["fall"])
    for x, w, y0, y1, tone in ((124, 11, 312, 392, "fall3"), (146, 10, 304, 370, "fall2"), (164, 12, 312, 394, "fall3"), (187, 10, 302, 366, "fall2"), (205, 12, 310, 392, "fall3"), (229, 11, 306, 384, "fall2")):
        p.streak(x + w / 2, y0, y1, w, c[tone])
    for x, y, w, h in ((128, 300, 15, 9), (238, 300, 16, 10), (180, 299, 13, 7)): p.rock(x, y, w, h, (c["rock1"], c["rock2"], c["leaf4"]))
    # The pool and the river out of it.
    p.land([(-20, 392), (100, 388), (180, 392), (270, 388), (380, 394)], c["pool3"])
    p.land([(-20, 432), (90, 424), (190, 436), (290, 424), (380, 434)], c["pool2"])
    p.land([(-20, 520), (90, 506), (190, 524), (290, 508), (380, 520)], c["pool1"])
    for x, w, h in ((118, 24, 9), (148, 28, 12), (184, 32, 13), (220, 28, 12), (250, 22, 9)): p.puff(x, 392, w, h, c["fall"], 9)
    for x, w, h in ((134, 20, 7), (170, 24, 8), (208, 24, 8), (240, 16, 6)): p.puff(x, 398, w, h, c["fall2"], 8)
    for x, y, w, h, tone in ((178, 418, 60, 5, "pool4"), (110, 430, 40, 5, "pool4"), (256, 436, 44, 5, "pool3"), (170, 452, 56, 6, "pool3"), (240, 470, 48, 6, "pool4"), (120, 482, 44, 6, "pool3"), (196, 502, 58, 6, "pool3"), (140, 536, 50, 6, "pool2"), (236, 548, 50, 6, "pool2"), (180, 578, 60, 7, "pool3"), (128, 606, 46, 6, "pool2"), (226, 616, 50, 7, "pool2")):
        p.lens(x, y, w, h, c[tone])
    # The near walls.
    tones = [c["rock1"], c["rock2"], c["rock3"], c["rock4"]]
    left = p.cover(lambda b: b.shape([(-10, 520), (-10, 150), (40, 144), (74, 160), (84, 200), (78, 252), (98, 300), (92, 372), (104, 420), (70, 452), (30, 520)], "#ffffff"))
    right = p.cover(lambda b: b.shape([(372, 540), (372, 132), (316, 140), (288, 160), (282, 212), (290, 262), (268, 312), (276, 380), (262, 424), (306, 470), (330, 540)], "#ffffff"))
    p.stones(left, 22, tones, 2.7); p.stones(right, 22, tones, 2.7)
    greens = [c["leaf1"], c["leaf2"], c["leaf3"], c["leaf4"], c["leaf5"]]
    for x, y, w, h, n in ((34, 146, 56, 24, 6), (326, 136, 52, 24, 6), (82, 206, 17, 11, 3), (284, 222, 17, 11, 3), (94, 306, 19, 12, 3), (270, 322, 18, 12, 3), (20, 300, 26, 14, 3), (346, 330, 28, 15, 3)):
        p.crown(x, y, w, h, greens[1:] if n < 5 else greens, n)
    # Great trees leaning in.
    p.ribbon([(-14, 690), (-6, 470), (10, 330), (4, 180), (26, 40), (20, -20)], [48, 38, 27, 24, 20, 16], c["bark"]); p.ribbon([(-24, 690), (-13, 470), (2, 330), (-3, 180), (18, 40), (12, -20)], [24, 18, 13, 11, 9, 8], c["barklit"])
    p.ribbon([(20, 110), (60, 60), (108, 44)], [13, 9, 6], c["bark"])
    p.ribbon([(380, 690), (370, 440), (352, 300), (360, 150), (338, 30), (344, -20)], [44, 34, 24, 20, 16, 14], c["bark"]); p.ribbon([(346, 80), (310, 48), (268, 40)], [11, 8, 5], c["bark"])
    for x, y, w, h, n in ((34, 22, 70, 36, 9), (104, 30, 48, 28, 7), (326, 22, 62, 38, 9), (262, 26, 40, 24, 6), (30, 78, 36, 22, 5), (338, 78, 34, 22, 5)):
        p.crown(x, y, w, h, greens, n)
    # Boulders, ferns and a few flowers along the near bank.
    stone = (c["rock1"], c["rock2"], c["rock4"])
    for x, y, w, h in ((82, 470, 26, 18), (284, 484, 30, 20), (180, 548, 18, 11), (54, 520, 36, 26), (316, 536, 38, 28), (98, 566, 24, 16), (262, 588, 26, 18), (24, 584, 48, 36), (346, 600, 44, 38), (76, 640, 40, 28), (296, 646, 40, 30)):
        p.rock(x, y, w, h, stone)
        if w > 28: p.crown(x - w * .3, y - h * .72, w * .55, h * .26, greens[2:], 3)

    def fern(x, y, a, long, tone):
        line = [np.array([x, y]) + np.array([np.cos(a + b * .5), np.sin(a + b * .5)]) * long * b for b in np.linspace(0, 1, 8)]
        for k in range(1, 8):
            size = long * 0.34 * (1 - k / 9.5)
            for s in (-1, 1): p.petal(*line[k], a + s * 1.05, size, max(size * .42, 5.4), c[tone], .8)
        p.ribbon(line, [5, 5], c[tone])
    for x, y, a, long, tone in ((-4, 640, -0.95, 86, "leaf3"), (6, 650, -0.35, 74, "leaf4"), (-6, 600, -1.35, 66, "leaf2"), (366, 640, -2.2, 88, "leaf3"), (356, 652, -2.8, 74, "leaf4"), (368, 590, -1.85, 66, "leaf2")):
        fern(x, y, a, long, tone)
    for x, y in ((62, 606, ), (318, 586), (100, 624), (286, 624)): p.flower5(x, y, 9, c["flower"], c["gold"])


POPPIES = {
    "sky1": "#4f9fd8", "sky2": "#7cbbe5", "sky3": "#abd6ee", "sky4": "#d3e5ef", "cloud": "#ffffff",
    "far": "#8fabc9", "hill2": "#86ad62", "hill3": "#b4c966", "wheat": "#ecc766", "wheatdark": "#d6a650",
    "tree1": "#28533f", "tree2": "#45794a", "stem": "#5f9548",
    "wall": "#fbf1dc", "wallshade": "#d9cbbf", "roof": "#c4573c", "roofdark": "#96403a", "blue": "#4a7fb0",
    "lupin1": "#5b4a9e", "lupin2": "#8a74c8", "lupin3": "#c4aee8", "pink": "#d9689a", "poppy1": "#a81f2c", "poppy2": "#dc3a30", "poppy3": "#fb6a4a", "heart": "#33232f",
}


def poppies(p):
    c = POPPIES
    p.bands([c["sky1"], c["sky2"], c["sky3"], c["sky4"]], [-20, 74, 142, 200], sway=2, long=260)
    p.cloud(84, 112, 78, 44, c["cloud"], c["sky4"]); p.cloud(286, 70, 66, 34, c["cloud"], c["sky4"]); p.cloud(236, 172, 50, 20, c["cloud"], c["sky4"])
    p.lens(40, 168, 60, 5, c["cloud"]); p.lens(330, 134, 44, 5, c["cloud"])
    p.land([(-20, 236), (50, 212), (120, 226), (200, 204), (290, 222), (380, 198)], c["far"])
    p.land([(-20, 256), (60, 242), (150, 252), (240, 234), (380, 246)], c["stem"])
    p.land([(-20, 278), (80, 262), (200, 270), (300, 256), (380, 266)], c["hill2"])
    p.shape([*curve([(230, 272), (290, 257), (380, 262)]), (380, 284), *curve([(380, 284), (300, 278), (230, 272)])], c["wheat"])
    p.shape([*curve([(-20, 276), (40, 266), (110, 265)]), *curve([(110, 265), (60, 280), (-20, 292)])], c["hill3"])
    greens = [c["tree1"], c["tree2"], c["stem"], c["hill2"]]
    for x, y, w, h, n in ((20, 262, 20, 13, 3), (52, 256, 16, 11, 3), (300, 252, 17, 11, 3), (336, 250, 22, 14, 3)): p.crown(x, y, w, h, greens[:3], n)
    p.land([(-20, 312), (90, 296), (220, 300), (380, 290)], c["hill3"])
    # The farm: the house, its lean-to and a barn, with trees behind.
    for x, y, w, h, n in ((112, 262, 30, 34, 6), (236, 254, 34, 38, 6), (206, 270, 22, 24, 4)): p.crown(x, y, w, h, greens, n)
    for x, tall in ((74, 92), (90, 74)):
        p.petal(x, 312, -np.pi / 2, tall, tall * .26, c["tree1"], .7); p.petal(x - 2, 308, -np.pi / 2, tall * .86, tall * .13, c["tree2"], .8)
    p.box(122, 262, 74, 48, c["wall"]); p.shape([(196, 310), (196, 262), (214, 236), (232, 262), (232, 310)], c["wallshade"])
    p.shape([(114, 266), (132, 232), (216, 232), (198, 266)], c["roof"]); p.shape([(216, 232), (238, 264), (231, 268), (213, 243), (199, 268), (194, 266)], c["roofdark"])
    for x in (134, 160, 186): p.shape([(x + 4, 232), (x + 11, 232), (x - 5, 266), (x - 12, 266)], c["roofdark"])
    p.box(146, 216, 12, 22, c["wallshade"]); p.box(144, 212, 16, 6, c["roofdark"])
    for x in (130, 172): p.box(x - 3, 275, 20, 15, c["blue"]); p.box(x + 2, 275, 10, 15, c["heart"])
    p.box(151, 276, 14, 34, c["blue"]); p.box(207, 270, 14, 15, c["heart"]); p.box(209, 247, 9, 10, c["heart"])
    p.box(258, 268, 66, 40, c["roof"]); p.shape([(250, 272), (262, 246), (320, 246), (332, 272)], c["heart"]); p.shape([(276, 274), (291, 250), (306, 274)], c["roof"]); p.round(291, 264, 4, 4, c["wall"])
    p.box(278, 280, 26, 28, c["wall"]); p.shape([(281, 283), (301, 283), (281, 305)], c["roofdark"]); p.shape([(301, 305), (301, 283), (281, 305)], c["roofdark"]); p.ribbon([(280, 306), (302, 282)], [5, 5], c["wall"], bent=False)
    p.crown(342, 290, 26, 22, greens, 4); p.crown(38, 296, 26, 18, greens, 4); p.crown(244, 304, 13, 9, greens[1:], 3)
    # The fields run down to us: wheat, lupins, then poppies.
    p.land([(-20, 326), (90, 314), (220, 308), (380, 316)], c["hill2"])
    p.shape([(178, 308), (190, 308), (212, 344), (150, 378), (118, 378), (176, 342)], c["wheat"])
    p.land([(-20, 352), (100, 342), (240, 352), (380, 340)], c["wheat"])
    for x in np.linspace(-20, 380, 9): p.shape([(180 + (x - 180) * .82, 340), (180 + (x - 180) * .82 + 9, 340), (180 + (x - 180) * 1.05 + 14, 390), (180 + (x - 180) * 1.05, 390)], c["wheatdark"])
    p.shape([(-10, 330), (-10, 356), *curve([(-20, 354), (100, 344), (240, 354), (380, 342)]), (370, 330), *curve([(380, 324), (240, 334), (100, 326), (-20, 336)])], c["hill2"])
    p.land([(-20, 392), (90, 380), (230, 392), (380, 378)], c["tree2"])
    for row, (base, size, count) in enumerate(((418, 0.95, 7), (440, 1.2, 6))):
        for k, x in enumerate(np.linspace(18 - 18 * row, 342 + 18 * row, count)):
            x, y, s = x + p.random.uniform(-5, 5), base + p.random.uniform(-5, 5), size * p.random.uniform(0.92, 1.1)
            for a in (-0.7, 0.7, 0): p.petal(x, y + 12, -np.pi / 2 + a, 26 * s, 9, c["stem"], 0.8)
            tones = [("lupin1", "lupin2", "lupin3"), ("poppy1", "pink", "lupin3")][(k + row) % 2]
            for n in range(5):
                wide = (10.5, 9.8, 8.4, 6.4, 4.2)[n] * s
                p.puff(x, y - 4 - n * 10.5 * s, wide, (7 if n < 4 else 8) * s, c[tones[n % 2 if n < 3 else 2 if n == 4 else 1]], 8)
    p.land([(-20, 446), (90, 434), (230, 448), (380, 434)], c["tree1"])
    p.land([(-20, 520), (110, 540), (250, 520), (380, 536)], c["tree2"])
    for k in range(17):
        x, y = k * 22 + p.random.uniform(-6, 6), p.random.uniform(510, 640)
        p.petal(x, y, -np.pi / 2 + p.random.uniform(-.4, .4), p.random.uniform(40, 70), 9, c["stem" if k % 3 else "hill2"], 1)

    def poppy(x, y, r, side=False):
        """Four broad petals around a dark heart, or a cup seen from the side."""
        p.ribbon([(x, y), (x + r * .2, y + r * 1.8), (x - r * .1, y + r * 3.6)], [5, 5], c["stem"])
        if side:
            p.smooth([(x - r, y - r * .5), (x - r * .5, y - r * .8), (x, y - r * .6), (x + r * .5, y - r * .85), (x + r, y - r * .45), (x + r * .6, y + r * .45), (x, y + r * .62), (x - r * .6, y + r * .45)], c["poppy1"])
            p.smooth([(x - r, y - r * .5), (x - r * .45, y - r * .3), (x, y - r * .1), (x + r * .15, y + r * .55), (x - r * .6, y + r * .4)], c["poppy3"])
            p.smooth([(x + r, y - r * .45), (x + r * .5, y - r * .28), (x + r * .02, y - r * .1), (x, y + r * .6), (x + r * .62, y + r * .42)], c["poppy2"])
            return
        turn = p.random.uniform(-.3, .3)
        for a, tone, size in ((-1.57, "poppy2", 1), (1.57, "poppy2", 1), (0, "poppy3", .95), (3.14, "poppy3", .95)):
            a += turn
            mx, my = x + np.cos(a) * r * .5, y + np.sin(a) * r * .42
            way, across = np.array([np.cos(a), np.sin(a) * .86]), np.array([-np.sin(a), np.cos(a) * .86])
            p.smooth([np.array([mx, my]) + way * r * size * u + across * r * size * v for u, v in ((-.5, 0), (-.3, -.5), (.1, -.72), (.42, -.42), (.52, 0), (.44, .4), (.1, .72), (-.3, .5))], c[tone])
        if r > 15: p.puff(x, y, r * .46, r * .42, c["poppy1"], 8)
        p.round(x, y, r * .3, r * .27, c["heart"]); p.round(x, y, r * .13, r * .12, c["hill3"]) if r > 27 else None
    for x, y, r, side in ((40, 456, 10, 0), (86, 450, 9, 1), (128, 462, 10, 0), (176, 454, 9, 1), (222, 462, 11, 0), (268, 454, 9, 1), (312, 460, 11, 0), (350, 450, 9, 1),
                          (16, 494, 14, 1), (66, 500, 16, 0), (116, 498, 14, 1), (196, 500, 16, 0), (248, 494, 14, 1), (296, 502, 17, 0), (346, 496, 14, 1), (156, 508, 13, 0),
                          (28, 552, 24, 0), (98, 554, 22, 1), (166, 556, 26, 0), (238, 548, 22, 1), (312, 560, 28, 0),
                          (62, 610, 30, 0), (134, 622, 24, 1), (214, 612, 32, 0), (288, 624, 25, 1), (350, 618, 22, 1), (4, 626, 20, 1)):
        poppy(x, y, r, bool(side))
    for x, y in ((132, 520), (272, 522), (60, 530), (354, 528)):
        p.ribbon([(x, y + 40), (x + 2, y + 8), (x + 5, y - 2)], [5, 5], c["stem"]); p.round(x + 6, y, 6, 8.5, c["hill2"])


DOURO = {
    "sky1": "#6db3d6", "sky2": "#a8d3df", "sky3": "#e6e6cf", "sky4": "#fbdca6",
    "far": "#a9a3c0", "far2": "#8b86ab", "slope1": "#c99a5b", "slope2": "#e3bd74", "vine1": "#46603a", "vine2": "#6f8b42", "vine3": "#a3ae4e", "red": "#b8573a",
    "wall": "#fff4de", "wallshade": "#d8c3b4", "roof": "#d56a3f", "dark": "#3a2c36",
    "river1": "#20607a", "river2": "#3585a0", "river3": "#69b0bd", "river4": "#f3cd95",
    "hull": "#7c4a34", "hulllit": "#aa6b43", "sail": "#f9e6c0", "sailshade": "#dcb98d", "grape": "#5a3a6e", "grapelit": "#8f66a3",
}


def douro(p):
    c = DOURO
    p.bands([c["sky1"], c["sky2"], c["sky3"], c["sky4"]], [-20, 70, 132, 182], sway=2, long=260)
    p.cloud(196, 118, 62, 26, c["wall"], c["sky3"]); p.lens(300, 92, 50, 5, c["wall"]); p.lens(150, 150, 60, 5, c["wall"]); p.lens(236, 170, 46, 5, c["wall"])
    p.land([(-20, 214), (60, 190), (130, 212), (200, 186), (270, 204), (380, 176)], c["far"])
    p.land([(-20, 236), (90, 214), (170, 236), (250, 216), (380, 226)], c["far2"])
    rows, columns = np.mgrid[0:p.sheet.size[1], 0:p.sheet.size[0]] / SCALE

    def hill(ridge, foot, wide, tones, sway=0.0):
        """A hillside cut into steps, each step a wall of warm stone and a row of vines."""
        x = np.arange(columns.shape[1]) / SCALE
        top = np.interp(x, *np.array(curve(ridge)).T)[None, :]
        low = np.interp(x, *np.array(curve(foot)).T)[None, :]
        inside = (rows > top) & (rows < low) & (x[None, :] >= ridge[0][0]) & (x[None, :] <= ridge[-1][0])
        level = rows - top * .42 + sway * np.sin(columns / 19)
        band = np.floor((level - level[inside].min()) / wide).astype(int)
        for k in np.unique(band[inside]): p.fill(inside & (band == k), c[tones[k % len(tones)]])
        return inside

    hill([(96, 300), (150, 258), (214, 226), (290, 240), (380, 214)], [(96, 330), (150, 334), (260, 336), (380, 338)], 10, ["vine3", "slope2", "vine2", "slope1"], 1.2)
    hill([(-20, 178), (30, 170), (84, 208), (140, 262), (196, 330)], [(-20, 380), (60, 372), (140, 352), (196, 336)], 9.5, ["slope1", "vine2", "slope2", "vine1"], 1.4)
    hill([(236, 356), (276, 300), (318, 262), (380, 236)], [(236, 362), (290, 378), (340, 392), (380, 398)], 10.5, ["vine1", "slope2", "vine3", "slope1"], 1.6)
    # Plots of vines gone red, a chapel on the hill, and the quinta above the water.
    greens = [c["vine1"], c["vine2"], c["vine3"]]
    p.box(20, 150, 26, 24, c["wall"]); p.shape([(16, 152), (33, 136), (50, 152)], c["roof"]); p.box(29, 160, 8, 14, c["dark"]); p.box(30, 124, 6, 14, c["wallshade"])
    p.crown(66, 184, 14, 12, greens, 3); p.crown(4, 172, 14, 11, greens, 3)
    p.box(262, 316, 78, 38, c["wall"]); p.box(318, 316, 22, 38, c["wallshade"]); p.shape([(254, 319), (268, 298), (334, 298), (348, 319)], c["roof"])
    p.box(278, 288, 10, 14, c["wallshade"]); p.box(230, 332, 34, 24, c["wall"]); p.shape([(224, 334), (234, 320), (260, 320), (268, 334)], c["red"])
    for x in (270, 286, 302, 324): p.box(x - 1, 325, 8, 11, c["river1"])
    p.arch(286, 339, 9, 15, c["dark"]); p.box(240, 340, 8, 9, c["river1"]); p.box(270, 341, 8, 9, c["river1"]); p.box(303, 341, 8, 9, c["river1"])
    for x, tall in ((352, 66), (366, 54), (222, 44)):
        p.petal(x, 362, -np.pi / 2, tall, 15, c["vine1"], .7)
    p.crown(212, 352, 18, 12, greens, 3); p.crown(304, 364, 26, 11, greens, 4); p.crown(250, 366, 24, 10, greens, 4); p.crown(346, 372, 26, 14, greens, 4)
    p.box(96, 336, 26, 18, c["wall"]); p.shape([(91, 338), (99, 326), (119, 326), (127, 338)], c["roof"]); p.box(105, 343, 8, 11, c["dark"]); p.crown(78, 352, 16, 11, greens, 3); p.crown(30, 366, 26, 13, greens, 4)
    # The river bends in from behind the hills.
    water = p.cover(lambda b: b.shape([*curve([(-20, 384), (60, 374), (130, 354), (190, 336), (214, 334)]), *curve([(222, 336), (206, 350), (228, 364), (290, 378), (380, 400)]), (380, 660), (-20, 660)], "#ffffff"))
    with p.within(water):
        p.bands([c["river3"], c["river2"], c["river1"]], [300, 408, 520], sway=4, long=220)
        for x, y, w, h, tone in ((190, 356, 34, 4, "river4"), (150, 376, 44, 5, "river4"), (230, 392, 50, 5, "river4"), (70, 396, 56, 5, "vine3"), (320, 412, 56, 6, "vine3"), (170, 412, 60, 6, "river4"), (60, 424, 46, 6, "river3"), (260, 436, 54, 6, "river3"),
                                 (330, 456, 44, 6, "river3"), (30, 462, 46, 6, "river3"), (330, 498, 44, 6, "river1"), (24, 506, 42, 6, "river3"), (70, 592, 56, 7, "river2"), (300, 586, 58, 7, "river2"), (180, 618, 70, 7, "river2"), (40, 626, 50, 6, "river3"), (330, 628, 46, 7, "river3")):
            p.lens(x, y, w, h, c[tone])
    # The boat's own colours in the water, then the boat.
    for x, y, w, h, tone in ((186, 566, 98, 8, "hull"), (176, 580, 74, 6, "sailshade"), (188, 594, 54, 6, "sailshade"), (170, 606, 32, 5, "sailshade")): p.lens(x, y, w, h, c[tone])
    p.ribbon([(180, 540), (180, 396)], [7, 6], c["dark"], bent=False); p.box(118, 404, 124, 6, c["hull"])
    p.shape([*curve([(122, 410), (180, 414), (238, 410)]), *curve([(238, 410), (248, 450), (240, 500)]), *curve([(240, 500), (180, 512), (122, 500)]), *curve([(122, 500), (112, 452), (122, 410)])], c["sail"])
    sail = p.cover(lambda b: b.shape([*curve([(122, 410), (180, 414), (238, 410)]), *curve([(238, 410), (248, 450), (240, 500)]), *curve([(240, 500), (180, 512), (122, 500)]), *curve([(122, 500), (112, 452), (122, 410)])], "#ffffff"))
    with p.within(sail):
        for x in (134, 176, 218): p.shape([(x, 400), (x + 18, 400), (x + 20, 520), (x - 2, 520)], c["sailshade"])
        for k in range(8): p.petal(180, 456, k * np.pi / 4, 29 if k % 2 == 0 else 21, 14, c["red" if k % 2 == 0 else "roof"], 0.9)
        p.round(180, 456, 6.5, 6.5, c["sail"])
    p.ribbon([(180, 398), (76, 540)], [5, 5], c["dark"], bent=False);
    p.shape([(180, 392), (212, 384), (206, 392), (212, 400), (180, 402)], c["roof"])
    for k in range(5):
        x = 122 + k * 25
        p.round(x, 530, 13, 13, c["hull"]); p.round(x, 530, 9, 9, c["hulllit"])
    for k in range(3): x = 135 + k * 25; p.round(x, 510, 13, 13, c["hull"]); p.round(x, 510, 9, 9, c["hulllit"])
    p.box(262, 494, 6, 46, c["hull"]); p.box(296, 490, 6, 40, c["hull"]); p.box(252, 508, 60, 7, c["hulllit"])
    p.ribbon([(282, 478), (322, 512), (366, 562)], [5, 6, 9], c["dark"], bent=False)
    x, y = 280, 508
    p.box(x - 8, y - 18, 16, 19, c["grape"]); p.shape([(x - 10, y - 42), (x + 10, y - 42), (x + 9, y - 17), (x - 9, y - 17)], c["wall"]); p.box(x - 9, y - 22, 18, 6, c["red"]); p.round(x, y - 48, 7, 7.4, c["hulllit"]); p.lens(x, y - 53, 14, 4, c["dark"]); p.ribbon([(x + 3, y - 37), (x + 8, y - 26), (x + 17, y - 24)], [7, 6, 5.4], c["sailshade"])
    p.shape([*curve([(46, 510), (70, 536), (120, 545), (240, 545), (300, 530), (334, 498)]), *curve([(334, 498), (322, 546), (280, 566), (180, 570), (92, 564), (60, 546), (46, 510)])], c["hull"])
    p.shape([*curve([(46, 510), (70, 536), (120, 545), (240, 545), (300, 530), (334, 498)]), *curve([(331, 511), (300, 540), (240, 553), (120, 553), (68, 545), (50, 520)])], c["hulllit"])
    # A vine overhead.
    p.ribbon([(-10, 26), (50, 14), (110, 24), (160, 8)], [10, 8, 6, 5], c["hull"]); p.ribbon([(372, 40), (330, 18), (280, 20)], [9, 7, 5], c["hull"])

    def leaf(x, y, r, turn, tone, vein):
        tips = [(0, 1.05), (.3, .7), (.62, .98), (.92, .62), (1.25, .9), (1.7, .55), (2.3, .72), (2.8, .5), (3.14, .3)]
        edge = [(a, d) for a, d in tips] + [(-a, d) for a, d in tips[-2:0:-1]]
        p.shape([(x + r * d * np.cos(a + turn), y + r * d * np.sin(a + turn)) for a, d in edge], c[tone])
        p.shape([(x + r * d * np.cos(a + turn), y + r * d * np.sin(a + turn)) for a, d in [(np.pi, .3), *tips[:-1]]], c[vein])
    for x, y, r, turn, k in ((14, 22, 30, 1.9, 0), (56, 32, 28, 1.3, 1), (98, 18, 26, 1.7, 0), (134, 24, 22, 1.2, 1), (26, 66, 25, 1.5, 1), (344, 30, 30, 1.4, 0), (306, 18, 27, 1.9, 1), (352, 72, 24, 1.8, 1), (270, 22, 20, 1.6, 0), (72, 4, 24, 1, 0), (326, 2, 22, 1.5, 0)):
        leaf(x, y, r, turn, ("vine1", "vine2")[k], ("vine2", "vine3")[k])
    for gx, gy in ((78, 62), (318, 66)):
        for row, n in enumerate((4, 4, 3, 2, 1)):
            for k in range(n): x, y = gx + (k - (n - 1) / 2) * 12 + (row % 2) * 1.5, gy + row * 10; p.round(x, y, 7, 7, c["grape" if (k + row) % 2 else "grapelit"])


RIVERS = {
    "terraces": (terraces, TERRACES, 300),
    "falls": (falls, FALLS, 300),
    "poppies": (poppies, POPPIES, 300),
    "douro": (douro, DOURO, 300),
}
