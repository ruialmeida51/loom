"""Six pictures of Japan for Quiet Colours."""
import numpy as np

from brushes import between, curve

PAGODA = {
    "sky1": "#5fa3d3", "sky2": "#86bfe2", "sky3": "#b3d9ec", "sky4": "#dcebea", "sky5": "#fbe6d2",
    "far": "#7f9cc6", "farshade": "#6381b1", "snow": "#fffaf4", "snowshade": "#c9d8ee",
    "hill1": "#8fb7b4", "hill2": "#5f9a88", "hill3": "#3c7566",
    "red": "#d8492f", "redshade": "#a6302c", "dark": "#4a2a34", "gold": "#f0b64a", "wall": "#f8e4bf",
    "tile": "#4d6b78", "tileshade": "#35505f", "stone": "#b7b0ae", "stoneshade": "#8c8792",
    "pink1": "#c65b86", "pink2": "#e88bab", "pink3": "#f7b7cb", "pink4": "#ffdfe6", "bark": "#6b4247",
}


def pagoda(p):
    c = PAGODA
    p.bands([c["sky1"], c["sky2"], c["sky3"], c["sky4"], c["sky5"]], [-20, 92, 176, 246, 312], sway=1.6, long=300)
    p.cloud(44, 164, 62, 26, c["snow"], c["sky4"]); p.cloud(328, 142, 52, 24, c["snow"], c["sky4"])
    for x, y, w, h in ((150, 172, 40, 4), (338, 262, 60, 5), (18, 286, 60, 5)):
        p.lens(x, y, w, h, c["snow"])
    # The mountain, its sides sweeping out as a volcano's do.
    left = [(-60, 420), (0, 352), (48, 282), (84, 218), (106, 186)]
    right = [(132, 186), (156, 220), (196, 284), (250, 350), (330, 420)]
    p.shape([*curve(left), (113, 190), (120, 184), (126, 190), *curve(right)], c["far"])
    p.shape([(126, 190), *curve(right), (190, 420), (168, 372), (176, 336), (150, 296), (152, 262), (134, 232)], c["farshade"])
    p.shape([*curve([(62, 257), (84, 218), (106, 186)]), (113, 190), (120, 184), (126, 190), *curve([(132, 186), (156, 220), (181, 262)]),
             (170, 254), (164, 274), (152, 250), (146, 290), (134, 254), (124, 278), (114, 250), (104, 292), (95, 254), (84, 276), (78, 250)], c["snow"])
    p.shape([(126, 190), *curve([(132, 186), (156, 220), (181, 262)]), (170, 254), (164, 274), (152, 250), (146, 290), (134, 254), (140, 224)], c["snowshade"])
    for ridge in ([(60, 300), (40, 352), (58, 420), (84, 420), (72, 350)], [(112, 296), (98, 344), (112, 420), (140, 420), (122, 350)]):
        p.smooth(ridge, c["farshade"])
    p.land([(-20, 372), (40, 352), (110, 376), (180, 362), (260, 374), (380, 340)], c["hill1"])
    p.land([(-20, 402), (50, 392), (120, 404), (200, 388), (300, 396), (380, 372)], c["hill2"])
    # The town below.
    for x, y, w, roof in ((12, 432, 30, "tile"), (52, 424, 26, "bark"), (88, 434, 32, "tileshade"), (128, 426, 26, "tile"),
                          (28, 460, 36, "tileshade"), (74, 458, 32, "tile"), (116, 464, 34, "bark"), (-6, 474, 30, "tile")):
        p.box(x + 2, y, w - 4, 16, c["wall"])
        p.shape([(x - 3, y + 2), (x + 5, y - 9), (x + w - 5, y - 9), (x + w + 3, y + 2)], c[roof])
        p.box(x + w / 2 - 3, y + 5, 6, 8, c["tileshade"])
    p.land([(-20, 494), (60, 478), (150, 486), (220, 470), (300, 472), (380, 452)], c["hill3"])
    p.crown(338, 432, 40, 32, [c["hill3"], c["hill2"], c["hill1"]], 5)
    p.crown(140, 474, 28, 20, [c["hill3"], c["hill2"], c["hill1"]], 4)
    # The pagoda, painted from the ground up.
    x = 238
    p.box(x - 78, 508, 156, 12, c["stone"]); p.box(x - 78, 520, 156, 10, c["stoneshade"])
    levels = [(452, 104, 55, 56), (390, 94, 48, 62), (332, 85, 42, 58), (278, 76, 36, 54), (228, 68, 31, 50)]
    for k, (eave, roof, wall, pitch) in enumerate(levels):
        floor = eave + pitch - (0 if k == 0 else 26)
        p.box(x - wall, eave, 2 * wall, floor - eave, c["red"])
        p.box(x + wall * 0.72, eave, wall * 0.28, floor - eave, c["redshade"])
        high = floor - eave - (16 if k else 12)
        side = wall * 0.34
        for s in (-1, 1):
            p.box(x + s * wall * 0.62 - side / 2, eave + 11, side, high, c["wall"])
        p.box(x - wall * 0.24, eave + 11, wall * 0.48, high + (0 if k else 4), c["dark"])
        if k == 0:
            p.box(x - 2.7, eave + 11, 5.4, high + 4, c["gold"])
        else:
            p.box(x - wall - 9, floor - 7, 2 * wall + 18, 6, c["redshade"])
        p.roof(x, eave, roof, 40 if k == 4 else 27, 7 if k == 4 else wall + 3 - 5, (c["tile"], c["tileshade"], c["gold"]), lift=9, ribs=3 if k == 4 else 4, under=c["redshade"], droop=5)
    p.box(x - 7, 182, 14, 8, c["gold"]); p.box(x - 2.7, 112, 5.4, 72, c["gold"])
    for k in range(4):
        p.round(x, 170 - k * 13, 9 - k * 1.2, 3.6, c["gold"])
    p.round(x, 112, 4.6, 6, c["gold"])
    # Steps up to it, between fences.
    for k in range(8):
        y, wide = 530 + k * 14, 27 + k * 5
        p.box(x - wide, y, 2 * wide, 8, c["wall"]); p.box(x - wide, y + 7, 2 * wide, 8, c["stone"])
    for s in (-1, 1):
        p.ribbon([(x + s * 31, 520), (x + s * 74, 646)], [5, 7], c["red"], bent=False)
        for k in range(4):
            y = 528 + k * 32
            p.box(x + s * (33 + k * 11) - 3.4, y - 14, 6.8, 30, c["redshade"])
            p.box(x + s * (33 + k * 11) - 4.5, y - 17, 9, 6, c["gold"])
    blossom = [c["pink1"], c["pink2"], c["pink3"], c["pink4"]]
    for a, b, w, h in ((334, 520, 44, 36), (122, 528, 40, 32)):
        p.ribbon([(a, b + 40), (a + 3, b)], [9, 7], c["bark"]); p.crown(a, b, w, h, blossom, 7)
    p.ribbon([(52, 650), (58, 590), (48, 540)], [15, 11, 7], c["bark"]); p.ribbon([(57, 596), (88, 566)], [8, 6], c["bark"])
    for a, b, w, h, n in ((36, 536, 60, 44, 9), (96, 578, 52, 40, 8), (18, 604, 44, 40, 7), (336, 596, 46, 44, 8)):
        p.crown(a, b, w, h, blossom, n)
    # A branch close by.
    p.ribbon([(-10, 96), (40, 62), (96, 44), (158, 40)], [13, 10, 8, 5], c["bark"]); p.ribbon([(52, 58), (84, 84), (118, 92)], [7, 6, 5], c["bark"])
    p.ribbon([(78, 48), (108, 18), (140, 6)], [7, 6, 5], c["bark"])
    for a, b, w, h, n in ((14, 34, 44, 34, 7), (70, 18, 34, 24, 5), (120, 92, 24, 17, 4), (150, 12, 30, 20, 5), (66, 78, 20, 15, 3)):
        p.crown(a, b, w, h, blossom, n)
    for a, b, s in ((104, 46, 11), (164, 40, 11), (38, 74, 11), (142, 90, 9)):
        for k in range(5):
            t = k * 2 * np.pi / 5 - 1.57
            p.round(a + s * 0.62 * np.cos(t), b + s * 0.62 * np.sin(t), s * 0.5, s * 0.5, c["pink4" if k % 2 else "snow"])
        p.round(a, b, 3.2, 3.2, c["pink1"])


TORII = {
    "sky1": "#343566", "sky2": "#6a4d8f", "sky3": "#a3588f", "sky4": "#dc6d7c", "sky5": "#f49368", "sky6": "#fbbd72",
    "sun": "#fff1c4", "glow": "#ffd98a", "far": "#8d6fa6", "shore": "#46325f",
    "red": "#e2492f", "lit": "#ff7a4a", "shade": "#a32a3a", "dark": "#2c2347", "gold": "#e9a63c",
    "sea1": "#e58a7d", "sea2": "#b8638a", "sea3": "#7d5296", "sea4": "#463f7e", "wet": "#8a2f52", "wetdark": "#4a2a5c",
    "pine": "#2b5a5b", "pinelit": "#5b8f6c", "rock": "#6f6485", "rocklit": "#a48fa6",
}


def torii(p):
    c = TORII
    p.bands([c["sky1"], c["sky2"], c["sky3"], c["sky4"], c["sky5"], c["sky6"]], [-20, 74, 150, 222, 288, 346], sway=1.6, long=320)
    p.round(180, 344, 62, 62, c["sky6"]); p.round(180, 344, 46, 46, c["glow"]); p.round(180, 344, 31, 31, c["sun"])
    for x, y, w, h, tone in ((70, 58, 90, 7, "sky2"), (44, 64, 60, 6, "sky3"), (300, 96, 86, 8, "sky3"), (330, 112, 60, 6, "sky4"),
                             (60, 128, 84, 8, "sky4"), (110, 142, 60, 6, "sky5"), (292, 176, 90, 8, "sky5"), (340, 190, 50, 6, "sky6"),
                             (36, 204, 70, 7, "sky5"), (20, 216, 60, 6, "sky6"), (320, 262, 70, 7, "sky6"), (44, 276, 62, 6, "glow"), (308, 316, 50, 5, "glow")):
        p.lens(x, y, w, h, c[tone])
    p.shape([*curve([(-10, 366), (30, 344), (62, 330), (92, 350), (122, 372), (150, 394)]), (-10, 394)], c["far"])
    p.shape([*curve([(236, 394), (262, 368), (298, 338), (330, 350), (372, 320)]), (372, 394)], c["far"])
    p.shape([*curve([(-10, 378), (20, 370), (48, 376), (84, 394)]), (-10, 394)], c["sea4"])
    p.shape([*curve([(276, 394), (306, 372), (340, 362), (372, 356)]), (372, 394)], c["sea4"])
    p.box(-5, 392, 370, 260, c["sea1"])
    p.bands([c["sea2"], c["sea3"], c["sea4"]], [446, 506, 572], sway=2, long=200)
    for x, y, w, h, tone in ((60, 420, 60, 4, "sky6"), (300, 414, 52, 4, "sky6"), (322, 440, 50, 4, "sea2"), (30, 446, 52, 5, "sea2"), (316, 474, 46, 5, "sea3"),
                             (20, 488, 46, 5, "sea1"), (52, 506, 56, 5, "sea3"), (338, 512, 42, 5, "sea2"), (300, 540, 58, 5, "sea4"), (28, 540, 40, 5, "sea2"), (336, 566, 40, 5, "sea3")):
        p.lens(x, y, w, h, c[tone])
    for x, y, w, h, tone in ((96, 462, 36, 4, "sea3"), (262, 456, 40, 4, "sea1"), (60, 474, 30, 4, "sea1"), (236, 520, 34, 5, "sea4"), (116, 530, 36, 5, "sea1"), (250, 566, 40, 5, "sea2"),
                             (90, 566, 36, 5, "sea3"), (262, 600, 44, 5, "sea3"), (180, 612, 60, 6, "sea2"), (290, 624, 34, 5, "sea2"), (150, 632, 44, 5, "sea3")):
        p.lens(x, y, w, h, c[tone])
    for x, y, s in ((66, 402, 1), (302, 404, 1.15)):
        p.shape([(x - 13 * s, y), (x + 14 * s, y), (x + 9 * s, y + 7 * s), (x - 8 * s, y + 7 * s)], c["dark"])
        p.shape([(x, y - 30 * s), (x + 13 * s, y - 3), (x, y - 3)], c["sun"]); p.shape([(x - 1, y - 24 * s), (x - 1, y - 3), (x - 10 * s, y - 3)], c["glow"])
    # The gate: two great posts, each held by two small ones, and a lintel that lifts at its ends.
    before = p.sheet.copy()
    foot = 474
    for s in (-1, 1):
        for out in (-1, 1):
            x = 180 + s * 76 + out * 25
            p.box(x - 5, 366, 10, foot + 4 - 366, c["shade"]); p.shape([(x - 9, 368), (x - 5, 360), (x + 5, 360), (x + 9, 368)], c["dark"])
        p.box(180 + s * 76 - 32, 388, 64, 8, c["red"]); p.box(180 + s * 76 - 32, 432, 64, 8, c["red"])
        low, high = 180 + s * 78, 180 + s * 70
        p.shape([(low - 13, foot + 6), (high - 10, 214), (high + 10, 214), (low + 13, foot + 6)], c["red"])
        p.shape([(low - 13, foot + 6), (high - 10, 214), (high - 3, 214), (low - 5, foot + 6)] if s > 0 else [(low + 5, foot + 6), (high + 3, 214), (high + 10, 214), (low + 13, foot + 6)], c["lit"])
        p.box(low - 15, 462, 30, 16, c["dark"])
    p.box(76, 262, 208, 16, c["red"]); p.box(76, 272, 208, 6, c["shade"])
    p.box(167, 214, 26, 50, c["dark"]); p.box(172.5, 220, 15, 36, c["gold"])
    x = np.linspace(-1, 1, 30)
    def lintel(half, y, lift): return [(180 + t * half, y - lift * abs(t) ** 2.6) for t in x]
    def beam(half, y, lift, deep, colour): p.shape([*lintel(half, y, lift), *lintel(half - 3, y + deep, lift)[::-1]], colour)
    beam(122, 205, 8, 13, c["shade"]); beam(130, 192, 10, 14, c["red"]); beam(141, 181, 13, 13, c["dark"])
    gate = np.any(np.asarray(p.sheet) != np.asarray(before), -1)
    p.reflect(gate, foot + 6, {c["red"]: c["wet"], c["lit"]: c["wet"], c["shade"]: c["wetdark"], c["dark"]: c["wetdark"], c["gold"]: c["sky5"]}, squash=0.42)
    # The sun's road across the water.
    for k, y in enumerate(np.linspace(400, 622, 17)):
        wide = 15 + 18 * abs(np.sin(k * 1.7)) + k * 0.8
        p.lens(180 + 9 * np.sin(k * 2.4), y, wide, 3.6 + k * 0.12, c["sun" if k < 5 else "glow" if k < 11 else "sky6"])
    # The near shore, a lantern and an old pine.
    for a, b, w, h in ((8, 576, 34, 22), (92, 622, 30, 20), (50, 596, 40, 26), (128, 640, 26, 18), (12, 616, 36, 28), (74, 640, 38, 24)):
        p.rock(a, b, w, h, (c["shore"], c["rock"], c["rocklit"]))
    for a, b, w, h, tone in ((33, 572, 30, 9, "rock"), (42, 532, 12, 42, "rock"), (35, 526, 26, 8, "rocklit"), (39, 508, 18, 19, "dark"), (42.5, 511, 11, 13, "sun")):
        p.box(a, b, w, h, c[tone])
    p.roof(48, 509, 22, 15, 4, (c["rock"], c["rock"], c["rocklit"]), lift=4, droop=4); p.round(48, 492, 4, 5, c["rock"])
    p.ribbon([(372, 700), (352, 600), (338, 520), (350, 440), (330, 370)], [30, 24, 18, 13, 8], c["dark"])
    p.ribbon([(342, 540), (306, 510), (276, 512)], [11, 8, 6], c["dark"]); p.ribbon([(349, 450), (322, 430), (304, 432)], [9, 7, 5], c["dark"])
    for a, b, w, h in ((272, 506, 34, 14), (314, 494, 34, 13), (352, 478, 30, 14), (302, 426, 27, 12), (344, 408, 32, 14), (326, 366, 28, 13), (352, 540, 28, 14)):
        p.puff(a, b, w, h, c["pine"], 11); p.puff(a - 4, b - 5, w * 0.7, h * 0.5, c["pinelit"], 9)
    for a, b, s in ((112, 104, 12), (150, 94, 9), (86, 90, 9)):
        p.shape([(a, b), (a - s, b - s * .75), (a - 2 * s, b - s * .2), (a - s, b - s * .1), (a, b + s * .6), (a + s, b - s * .1), (a + 2 * s, b - s * .2), (a + s, b - s * .75)], c["dark"])


ALLEY = {
    "night": "#1d2248", "dusk": "#2f3a6e", "haze": "#4f5a93", "glow": "#8a6f9c", "cloud": "#3d4a80",
    "wood": "#5a3632", "woodlit": "#8a5038", "wooddark": "#36242f", "beam": "#241a2b", "plaster": "#a97b62",
    "light": "#ffd879", "lightlow": "#f4a547", "paper": "#fff0c0", "tile": "#3b4a66", "tilelit": "#62779a", "tiledark": "#28324f",
    "red": "#d8402f", "redlit": "#ff7a4d", "blue": "#3f6fa0", "stone": "#50486c", "stonelit": "#6c6a8c", "stonedark": "#34345a",
    "wet": "#c9824f", "umbrella": "#e2b04a", "umbrellashade": "#b5762f",
}


def alley(p):
    c = ALLEY
    p.bands([c["night"], c["dusk"], c["haze"], c["glow"]], [-20, 92, 178, 246], sway=2, long=200)
    for x, y, w, h, tone in ((150, 60, 70, 8, "dusk"), (214, 78, 60, 7, "cloud"), (150, 130, 60, 8, "cloud"), (216, 160, 50, 7, "haze")):
        p.lens(x, y, w, h, c[tone])
    eye = 316
    def at(s, z, h, out=0.0): return (180 + s * (150 - out) / z, eye + (300 - h) / z)
    # The tower at the end of the street.
    for k, (y, roof, wall) in enumerate(((300, 47, 26), (266, 42, 23), (234, 37, 20), (204, 33, 17), (176, 29, 14))):
        p.box(180 - wall, y, 2 * wall, 34, c["wooddark"])
        for s in (-1, 1): p.box(180 + s * wall * 0.52 - 3.5, y + 7, 7, 9, c["lightlow"])
        p.roof(180, y, roof, 17, wall - 4, (c["tile"], c["tiledark"], c["tilelit"]), lift=5, droop=5)
    p.box(177, 130, 6, 32, c["wooddark"])
    p.box(120, 326, 120, 60, c["wooddark"])
    # The street: rows of slabs, shining where the windows are.
    p.shape([at(-1, 5, 0), at(1, 5, 0), at(1, .8, 0), at(-1, .8, 0)], c["stone"])
    rows = 5 / np.linspace(1, 6.2, 13) ** 1.0
    for i, (z0, z1) in enumerate(zip(rows, rows[1:])):
        for k in range(5):
            tone = ["stone", "stonelit", "stonedark", "stone"][(i * 3 + k * 2 + (i * k) % 3) % 4]
            a, b = -1 + 0.4 * k + 0.12 * (i % 2), -1 + 0.4 * (k + 1) + 0.12 * (i % 2)
            a, b = max(a, -1), min(b, 1)
            p.shape([(180 + a * 150 / z0, eye + 300 / z0), (180 + b * 150 / z0, eye + 300 / z0), (180 + b * 150 / z1, eye + 300 / z1), (180 + a * 150 / z1, eye + 300 / z1)], c[tone])
    def face(s, z0, z1, h0, h1, colour, out=0.0):
        p.shape([at(s, z0, h0, out), at(s, z1, h0, out), at(s, z1, h1, out), at(s, z0, h1, out)], c[colour])
    def eaves(s, z0, z1, h, out, rise, tone=0):
        z = np.linspace(0, 1, 7 if z1 < 1.6 else 5)
        for k, (a, b) in enumerate(zip(z, z[1:])):
            u, v = 1 / (1 / z0 + (1 / z1 - 1 / z0) * a), 1 / (1 / z0 + (1 / z1 - 1 / z0) * b)
            p.shape([at(s, u, h, out), at(s, v, h, out), at(s, v, h + rise), at(s, u, h + rise)], c["tile" if (k + tone) % 2 else "tiledark"])
        p.shape([at(s, z0, h, out), at(s, z1, h, out), at(s, z1, h - 15, out), at(s, z0, h - 15, out)], c["tilelit"])
    houses = [(3.7, 5.2), (2.75, 3.7), (2.0, 2.75), (1.42, 2.0), (0.8, 1.42)]
    for s in (-1, 1):
        for i, (z0, z1) in enumerate(houses):
            near = z0 if i < 4 else 0.4
            tall = 560 + 40 * ((i + (s > 0)) % 2)
            def z(t): return 1 / (1 / z0 + (1 / z1 - 1 / z0) * t)
            wall = ["wood", "woodlit", "wood", "plaster", "wood"][(i + (s > 0) * 1) % 5]
            face(s, z0, z1, 0, tall, wall)
            face(s, z0, z1, 0, 34, "wooddark")
            # Upstairs, lamplight behind the slats.
            face(s, z(.14), z(.86), 372, 480, "beam")
            slats = [1, 1, 2, 3, 6][i]
            for k in range(slats):
                a, b = .17 + .66 * (k + .1) / slats, .17 + .66 * (k + .84) / slats
                face(s, z(a), z(b), 384, 468, "light" if (i + k + (s > 0)) % 3 else "lightlow")
            # Downstairs, a door with a curtain and a wide window.
            face(s, z(.08), z(.4), 0, 232, "beam"); face(s, z(.11), z(.37), 6, 150, "lightlow")
            cloth = "blue" if (i + (s > 0)) % 2 else "red"
            face(s, z(.1), z(.235), 140, 226, cloth); face(s, z(.265), z(.38), 140, 226, cloth)
            face(s, z(.48), z(.93), 66, 232, "beam")
            for k in range(max(slats - 1, 2)):
                n = max(slats - 1, 2); a, b = .5 + .41 * (k + .08) / n, .5 + .41 * (k + .88) / n
                face(s, z(a), z(b), 152, 222, "paper" if k % 2 else "light"); face(s, z(a), z(b), 76, 138, "light" if k % 2 else "lightlow")
            eaves(s, z0, z1, 278, 34, 62, i); 
            p.shape([at(s, near, tall - 24), at(s, z1, tall - 24), at(s, z1, tall - 24, 40), at(s, near, tall - 24, 40)], c["beam"])
            face(s, near, z1, tall - 26, tall + 6, "tilelit" if (i + (s > 0)) % 2 else "tile", 40)
    # Lamplight lying on the wet stones, and rings where the drops land.
    for s, z, w in ((1, 2.35, 11), (-1, 2.2, 12), (-1, 1.52, 17), (1, 1.62, 16), (1, 1.12, 22), (-1, 1.06, 23)):
        x, y = at(s, z, 0, 46)
        for k in range(5):
            wide = w * (1 - 0.13 * k) * (0.72 if k % 2 else 1)
            p.lens(x + (2 if k % 2 else -1) * 2 / z, y + 3 + k * 15 / z, wide, 5.6 / z ** 0.6, c["lightlow" if k % 2 == 0 else "wet"])
    for x, y, w in ((124, 604, 24), (222, 566, 20), (146, 552, 17), (226, 622, 22), (180, 588, 16)):
        p.round(x, y, w, w * 0.36, c["tilelit"]); p.round(x, y, w - 6.5, w * 0.36 - 4.6 if w > 19 else 2.5, c["stonedark"])
    for x, y in ((128, 24), (168, 40), (214, 18), (246, 58), (150, 92), (196, 82), (228, 112), (140, 156), (262, 30), (216, 170), (104, 52), (184, 128 - 8)):
        p.shape([(x + 5, y - 15), (x + 10, y - 15), (x + 1, y + 16), (x - 4, y + 16)], c["tilelit"])
    # Paper lanterns.
    for s, z, h in ((-1, 3.1, 236), (1, 3.3, 236), (1, 2.35, 236), (-1, 2.2, 236), (-1, 1.52, 232), (1, 1.62, 232), (1, 1.08, 226), (-1, 1.02, 226)):
        x, y = at(s, z, h, 46); w, t = 25 / z, 33 / z
        p.box(x - 2, y - t - 10 / z, 4, 12 / z, c["beam"])
        p.round(x, y, w, t, c["red"]); p.round(x - w * .22, y, w * .5, t * .86, c["redlit"])
        if w > 12: p.round(x - w * .22, y, w * .28, t * .5, c["light"])
        p.box(x - w * .55, y - t - 1, w * 1.1, max(t * .22, 4), c["beam"]); p.box(x - w * .55, y + t * .84, w * 1.1, max(t * .22, 4), c["beam"])
    # Someone going home.
    x, y = 176, 494
    for k, w in enumerate((22, 17, 12)): p.lens(x + 2, y + 6 + k * 11, w, 4.4, c["stonedark"])
    p.shape([(x - 13, y - 52), (x + 13, y - 52), (x + 17, y - 4), (x - 17, y - 4)], c["blue"]); p.box(x - 15, y - 34, 30, 11, c["red"]); p.box(x - 6, y - 33, 12, 13, c["paper"])
    p.box(x - 10, y - 5, 7, 7, c["paper"]); p.box(x + 3, y - 5, 7, 7, c["paper"])
    p.round(x, y - 60, 9, 11, c["beam"])
    top, half = (x + 2, y - 104), 43
    rim = [(x + 2 + half * np.cos(a), y - 66 - 9 * np.sin(a)) for a in np.linspace(np.pi, 2 * np.pi, 9)]
    rim = [(px, y - 68 + 7 * np.sin((px - x) / half * 1.5 + 1.57)) for px in np.linspace(x + 2 - half, x + 2 + half, 9)]
    for k in range(8):
        p.shape([top, rim[k], between(rim[k], rim[k + 1], .5) + np.array([0, -2.5]), rim[k + 1]], c["umbrella" if k % 2 else "umbrellashade"])
    p.box(x - 1, y - 111, 6, 9, c["beam"])


CARP = {
    "sky": "#fdeccb", "mist": "#f4d9ae", "hill": "#c7b98a", "hillnear": "#8f9a68",
    "leaf1": "#7c1f2e", "leaf2": "#b52d33", "leaf3": "#dc452f", "leaf4": "#f47b3c", "leaf5": "#fbb04d", "gold": "#fad27a",
    "moss1": "#3d5a42", "moss2": "#66864c", "moss3": "#9db05a", "bark": "#4a3035",
    "bridgelit": "#f2704a", "bridgedark": "#8e2434", "cap": "#2f3440",
    "deep": "#1f5560", "water": "#2f7279", "shallow": "#4f9391", "shine": "#a9cdb9",
    "stone": "#8b8a86", "stonelit": "#bcb8aa", "stonedark": "#5d6166", "white": "#fffaf0",
}


def carp_pond(p):
    c = CARP
    red = c["leaf3"]
    p.bands([c["sky"], c["mist"]], [-20, 80], sway=2)
    p.land([(-20, 142), (60, 104), (150, 120), (230, 92), (380, 128)], c["hill"])
    p.land([(-20, 158), (70, 146), (170, 156), (260, 136), (380, 156)], c["hillnear"])
    reds = [c["leaf1"], c["leaf2"], red, c["leaf4"], c["leaf5"]]
    golds = [red, c["leaf4"], c["leaf5"], c["gold"]]
    greens = [c["moss1"], c["moss2"], c["moss3"]]
    for x, y, w, h, box in ((120, 150, 34, 24, greens), (232, 142, 36, 26, golds), (172, 156, 28, 18, greens), (64, 160, 34, 24, golds), (290, 156, 34, 24, greens)):
        (p.maple if box is golds else p.crown)(x, y, w, h, box, 5)
    # A tea house among the trees.
    p.box(150, 138, 62, 40, c["white"]); p.box(156, 144, 14, 34, c["bark"]); p.box(176, 144, 12, 20, c["gold"]); p.box(193, 144, 12, 20, c["gold"]); p.box(148, 174, 66, 7, c["bark"])
    p.roof(181, 140, 48, 26, 20, (c["stonedark"], c["cap"], c["stone"]), lift=5, ribs=3, droop=5)
    p.land([(-20, 196), (60, 184), (160, 180), (270, 184), (380, 192)], c["moss2"])
    p.land([(-20, 206), (90, 200), (180, 194), (300, 200), (380, 204)], c["moss3"])
    p.land([(-20, 218), (60, 214), (180, 212), (300, 214), (380, 218)], c["water"])
    # The water: the bridge and the trees lie in it, and it darkens towards us.
    p.bands([c["deep"]], [398], sway=10, long=240)
    for x, y, w, h, tone in ((40, 300, 46, 5, "shallow"), (322, 306, 46, 6, "shallow"), (330, 330, 50, 7, "shallow"), (28, 342, 48, 7, "shallow"),
                             (190, 350, 60, 6, "shine"), (90, 392, 60, 7, "water"), (280, 402, 66, 8, "water"), (40, 470, 56, 8, "water"), (322, 492, 50, 8, "water"), (170, 540, 70, 8, "water"), (70, 590, 60, 8, "shallow"), (300, 598, 60, 8, "water")):
        p.lens(x, y, w, h, c[tone])
    # The bridge.
    def way(t, up=0.0): return (30 + 300 * t, 246 - 58 * np.sin(np.pi * t) - up)
    ts = np.linspace(0, 1, 40)
    def strip(low, high, colour, a=0.0, b=1.0):
        t = a + (b - a) * ts
        p.shape([*[way(s, high) for s in t], *[way(s, low) for s in t[::-1]]], colour)
    for t in (0.2, 0.4, 0.6, 0.8):
        x, y = way(t); p.box(x - 4.5, y, 9, 268 - y, c["bridgedark"])
    strip(-13, 1, c["bridgedark"]); strip(-5, 3, c["bridgelit"])
    for t in np.linspace(0.02, 0.98, 6):
        x, y = way(t); p.box(x - 4, y - 41, 8, 42, c["bridgedark"])
    wet = {tone: c["leaf1"] for tone in (c["bridgelit"], c["bridgedark"])}
    p.reflect(p.y_between(130, 270) & p.where(*wet), 270, wet, squash=0.62, wave=2)
    strip(12, 17.4, red); strip(27, 34, red)
    for t in np.linspace(0.02, 0.98, 11):
        x, y = way(t); p.box(x - 3, y - 36, 6, 37, red)
    for t in np.linspace(0.02, 0.98, 6):
        x, y = way(t); p.box(x - 4, y - 41, 8, 42, c["bridgedark"]); p.round(x, y - 43, 5, 5.4, c["cap"])
    stones = (c["stonedark"], c["stone"], c["stonelit"])
    for x, y, w, h in ((14, 262, 34, 22), (346, 264, 32, 24), (54, 274, 20, 13), (308, 276, 20, 12)): p.rock(x, y, w, h, stones)
    # A stone lantern on the bank.
    p.box(327, 232, 34, 8, c["stonedark"]); p.box(337, 200, 13, 34, c["stone"]); p.box(329, 194, 30, 8, c["stonelit"]); p.box(333, 174, 22, 21, c["stonedark"]); p.box(338, 178, 12, 13, c["gold"])
    p.roof(344, 175, 25, 16, 5, (c["stone"], c["stone"], c["stonelit"]), lift=4, droop=4); p.round(344, 157, 4.4, 6, c["stone"])
    # Maples overhead.
    p.ribbon([(-14, 250), (20, 190), (30, 110), (22, 20)], [30, 20, 16, 12], c["bark"]); p.ribbon([(28, 130), (70, 84), (124, 62)], [11, 8, 5], c["bark"]);
    for x, y, w, h, n in ((36, 34, 62, 44, 9), (112, 28, 50, 34, 7), (24, 104, 40, 28, 6), (106, 78, 36, 22, 5), (334, 34, 58, 44, 9), (352, 92, 30, 26, 5), (252, 16, 44, 26, 6)):
        p.maple(x, y, w, h, reds, n)
    # The carp.
    def carp(x, y, long, turn, bend, body, marks, fin):
        t = np.linspace(0, 1, 26)
        a = turn + bend * (t - 0.35)
        step = long / 25 * np.stack([np.cos(a), np.sin(a)], -1)
        spine = np.array([x, y]) - np.cumsum(step, 0) + step[:9].sum(0)
        side = np.stack([-np.sin(a), np.cos(a)], -1)
        fat = long * 0.135 * np.interp(t, [0, 0.04, 0.12, 0.3, 0.55, 0.8, 1], [0.25, 0.62, 0.86, 1, 0.86, 0.45, 0.26])[:, None]
        back = a[-1] + np.pi
        for off, size in ((-0.42, 1), (0.42, 0.92)): p.petal(*(spine[-1] + 3 * np.array([np.cos(a[-1]), np.sin(a[-1])])), back + off, long * 0.34 * size, long * 0.15, fin, 0.8)
        for s in (-1, 1): p.petal(*(spine[7] + side[7] * s * fat[7] * 0.7), a[7] + np.pi - s * 0.95, long * 0.25, long * 0.12, fin, 0.3)
        outline = np.vstack([spine + side * fat, (spine - side * fat)[::-1]])
        p.shape(outline, body)
        with p.within(p.cover(lambda b: b.shape(outline, "#ffffff"))):
            for at, off, w, h, colour in marks:
                k = int(at * 25); px, py = spine[k] + side[k] * off * long * 0.12
                r = np.linspace(0, 2 * np.pi, 9)[:-1]
                way_, across = np.array([np.cos(a[k]), np.sin(a[k])]), side[k]
                p.smooth([np.array([px, py]) + way_ * np.cos(q) * w * long * p.random.uniform(.85, 1.15) + across * np.sin(q) * h * long * p.random.uniform(.85, 1.15) for q in r], colour)
    white, gold, ink = c["white"], c["leaf5"], c["cap"]
    carp(108, 344, 92, -0.35, 0.9, white, [(.12, 0, .1, .1, red), (.5, .2, .15, .1, red)], c["sky"])
    carp(250, 384, 100, 2.7, -0.8, gold, [(.4, 0, .22, .05, c["leaf4"])], c["gold"])
    carp(124, 470, 124, 0.5, -1.0, white, [(.14, .1, .09, .1, red), (.42, -.3, .12, .09, ink), (.68, .2, .1, .1, red)], c["sky"])
    carp(270, 478, 130, -2.5, 0.9, red, [(.3, .5, .16, .07, white), (.62, -.4, .13, .07, white)], c["leaf4"])
    carp(126, 588, 122, 3.4, 0.9, white, [(.3, 0, .16, .1, red), (.1, .5, .05, .05, ink), (.66, -.2, .09, .08, ink)], c["sky"])
    carp(326, 618, 96, -0.35, -0.7, c["cap"], [(.35, 0, .2, .05, c["leaf4"]), (.72, 0, .09, .05, c["leaf4"])], c["stonedark"])
    # Leaves on the water.
    for k, (x, y, s) in enumerate(((184, 418, 11), (76, 424, 10), (340, 440, 11), (190, 520, 12), (66, 556, 12), (232, 556, 10), (328, 352, 9), (64, 624, 11), (186, 356, 9), (20, 372, 9))):
        a = p.random.uniform(0, 6)
        tips = [1, .42, .86, .4, .72, .3, .3, .72, .4, .86, .42]
        p.shape([(x + s * 1.25 * r * np.cos(a + m * 2 * np.pi / 11), y + s * r * np.sin(a + m * 2 * np.pi / 11)) for m, r in enumerate(tips)], c[["leaf3", "leaf4", "leaf5", "leaf2"][k % 4]])
    for x, y, r in ((36, 408, 21), (338, 398, 22), (334, 548, 23), (26, 540, 20), (196, 636, 24)):
        p.round(x, y, r, r * 0.55, c["moss1"]); p.round(x - 2, y - 2, r * 0.76, r * 0.36, c["moss2"])
        p.shape([(x, y), (x + r * 1.05, y - r * 0.3), (x + r * 1.05, y + r * 0.2)], c["deep"])
    for x, y, w, h in ((-2, 640, 44, 26), (364, 646, 40, 34)): p.rock(x, y, w, h, stones)


VILLAGE = {
    "sky1": "#8fa6d2", "sky2": "#b9bfe0", "sky3": "#e3cfe0", "sky4": "#fbdccb", "sky5": "#ffeccb",
    "peak": "#a49bd2", "peakshade": "#7d86ba", "peaksnow": "#f8e9ea",
    "snow": "#ffffff", "snow2": "#e2eaf6", "snow3": "#c3d2ea", "snow4": "#a0b4d8",
    "tree1": "#2c4a5c", "tree2": "#48707a", "tree3": "#6f979a",
    "thatch": "#a67c52", "thatchdark": "#77543c", "wood": "#5d3f38", "wooddark": "#3a2a30", "light": "#ffcf6a", "lightlow": "#f19d4a", "wall": "#e8d5b8",
    "ice": "#5e8fb5", "icelit": "#8fbcd6", "fruit": "#ef6f38",
}


def village(p):
    c = VILLAGE
    p.bands([c["sky1"], c["sky2"], c["sky3"], c["sky4"], c["sky5"]], [-20, 66, 122, 172, 216], sway=2, long=260)
    for x, y, w, h, tone in ((82, 46, 70, 7, "sky2"), (120, 58, 50, 6, "sky3"), (290, 82, 66, 7, "sky3"), (250, 96, 50, 6, "sky4"), (56, 132, 58, 6, "sky4"), (330, 148, 54, 6, "sky5")):
        p.lens(x, y, w, h, c[tone])
    # Mountains with the last light on one side.
    def range_(points, base):
        for (x0, y0), (x1, y1), (x2, y2) in points:
            p.shape([(x0, y0), (x1, y1), (x2, y2), (x2, base), (x0, base)], c["peakshade"])
            mid = x1 + (x2 - x1) * 0.12
            p.shape([(x0, y0), (x1, y1), (mid, y1 + (base - y1) * .3), (mid - 9, y1 + (base - y1) * .5), (mid + 6, base), (x0, base)], c["peak"])
            down = (y0 - y1) * 0.46
            left, right = x1 - (x1 - x0) * .46, x1 + (x2 - x1) * .46
            p.shape([(left, y1 + down), (x1, y1), (right, y1 + (y2 - y1) * .46), (x1 + (right - x1) * .62, y1 + down * .84), (x1 + (right - x1) * .34, y1 + down * 1.3), (mid - 2, y1 + down * .8), (x1 - (x1 - left) * .3, y1 + down * 1.25), (x1 - (x1 - left) * .62, y1 + down * .8)], c["peaksnow"])
    range_([((-40, 290), (44, 176), (130, 290)), ((220, 290), (320, 160), (420, 290)), ((90, 290), (182, 196), (270, 290))], 292)
    for k, x in enumerate(np.linspace(-6, 366, 19)):
        p.cedar(x + p.random.uniform(-4, 4), 304 + p.random.uniform(-5, 5), p.random.uniform(42, 70), c["tree2"], c["tree3"] if k % 2 else c["snow2"], 0.2)
    p.land([(-20, 300), (70, 288), (170, 300), (270, 286), (380, 298)], c["snow3"])
    for x, y, t in ((14, 330, 86), (44, 322, 66), (338, 326, 84), (310, 316, 62), (356, 340, 74)):
        p.cedar(x, y, t, c["tree1"], c["tree2"], 0.2)
    p.land([(-20, 332), (60, 314), (150, 326), (250, 312), (380, 334)], c["snow2"])

    def house(x, y, w, lit=0):
        """Seen from its left gable end: [x], [y] is the foot of the front corner, [w] the gable's width."""
        wall, tall, deep = w * 0.3, w * 1.02, w * 0.74
        top = (x + w / 2, y - wall - tall)
        back = lambda q: (q[0] + deep, q[1] - w * 0.1)
        # The long side: wall, eave and the roof under its snow.
        p.shape([(x + w, y), back((x + w, y)), back((x + w, y - wall)), (x + w, y - wall)], c["wooddark"])
        for k in range(2):
            a = (0.16 + 0.44 * k) * deep
            p.shape([(x + w + a, y - wall * .78 - a * .135), (x + w + a + deep * .28, y - wall * .78 - (a + deep * .28) * .135), (x + w + a + deep * .28, y - wall * .3 - (a + deep * .28) * .135), (x + w + a, y - wall * .3 - a * .135)], c["light" if (k + lit) % 2 else "lightlow"])
        low = (x + w * 1.12, y - wall * 0.78)
        thick = w * 0.085
        p.shape([(top[0], top[1] - thick), back((top[0], top[1] - thick)), back(low), low], c["thatch"])
        p.shape([low, back(low), (back(low)[0] - w * .03, back(low)[1] - thick), (low[0] - w * .03, low[1] - thick)], c["thatchdark"])
        e = lambda s, r: tuple(np.array([top[0], top[1] - thick]) * (1 - r) + np.array(low) * r + np.array([deep, -w * .1]) * s)
        p.shape([e(0, -.05), e(1, -.05), e(1, .74), e(.86, .82), e(.7, .73), e(.5, .84), e(.3, .74), e(.14, .8), e(0, .7)], c["snow"])
        p.shape([e(.52, .0), e(1, -.05), e(1, .74), e(.86, .82), e(.7, .73), e(.62, .6), e(.7, .4)], c["snow3"])
        # The gable end: boards, floors and lamplit paper windows.
        p.shape([(x, y), (x + w, y), (x + w, y - wall), top, (x, y - wall)], c["wood"])
        for k, (up, half, n) in enumerate(((.06, .36, 4), (.36, .23, 2), (.64, .1, 1))):
            yy = y - wall - tall * up
            high, wide = tall * 0.17, 2 * half * w / n
            for i in range(n): p.box(x + w / 2 - half * w + i * wide + wide * .1, yy - high, wide * .8, high, c["light" if (i + k + lit) % 3 else "lightlow"])
            p.box(x + w * (.5 - half - .07), yy, w * (2 * half + .14), max(tall * .045, 3), c["thatchdark"])
        n = 3
        p.box(x + w * .06, y - wall * .86, w * .88, wall * .86, c["wall"])
        p.box(x + w * .4, y - wall * .8, w * .2, wall * .8, c["wooddark"])
        for a in (.12, .68): p.box(x + w * a, y - wall * .7, w * .2, wall * .42, c["light"])
        # The thick edge of the thatch, with snow lying on it.
        for s, foot in ((-1, (x - w * .12, y - wall * .78)), (1, low)):
            p.shape([(top[0], top[1] - thick * 1.2), (top[0], top[1] + thick * 1.5), (foot[0] - s * thick * 1.25, foot[1]), foot], c["thatch"])
        p.shape([(top[0] + 1, top[1] - thick * 2.2), (top[0] + 1, top[1] - thick * .7), (x - w * .1, y - wall * .9), (x - w * .17, y - wall * .86)], c["snow2"])
        p.shape([(top[0] - 1, top[1] - thick * 2.2), (top[0] + w * .06, top[1] - thick * .7), (low[0], low[1] - thick * .2), (low[0] + w * .02, low[1] - thick * 1.3)], c["snow"])

    for x, y, t in ((136, 352, 70), (232, 350, 66), (254, 358, 82), (284, 354, 64)): p.cedar(x, y, t, c["tree1"], c["tree2"], 0.2)
    house(148, 366, 46, 1)
    p.cedar(140, 384, 58, c["tree1"], c["tree3"], 0.2); p.cedar(8, 400, 84, c["tree1"], c["tree3"], 0.2)
    house(24, 392, 68)
    p.land([(-20, 402), (60, 386), (150, 392), (250, 374), (380, 384)], c["snow"])
    for a, b, w, h in ((60, 402, 90, 7), (300, 392, 80, 6)): p.lens(a, b, w, h, c["snow3"])
    house(196, 486, 104, 1)
    p.land([(-20, 474), (60, 452), (150, 470), (240, 484), (380, 478)], c["snow2"])
    for x, y, w, h in ((60, 484, 64, 6), (262, 494, 84, 6), (30, 520, 46, 6), (300, 530, 60, 6)): p.lens(x, y, w, h, c["snow3"])
    # A stream coming down between the houses, and a plank bridge.
    p.shape([*curve([(150, 402), (136, 430), (160, 462), (142, 500), (96, 540), (70, 590), (66, 650)]), *curve([(178, 650), (172, 600), (184, 548), (204, 508), (194, 466), (162, 430), (166, 402)])], c["snow4"])
    p.shape([*curve([(152, 402), (142, 430), (168, 462), (152, 502), (108, 544), (84, 592), (80, 650)]), *curve([(162, 650), (158, 600), (170, 546), (192, 508), (184, 466), (156, 430), (162, 402)])], c["ice"])
    for x, y, w, h in ((150, 424, 7, 3), (168, 476, 13, 4), (166, 512, 20, 4.5), (132, 548, 24, 5), (124, 582, 26, 5), (114, 622, 28, 6)): p.lens(x, y, w, h, c["icelit"])
    p.shape([(88, 500), (228, 512), (228, 524), (88, 512)], c["thatchdark"]); p.shape([(86, 493), (230, 505), (230, 514), (86, 502)], c["snow"])
    for x in (96, 138, 178, 218): p.box(x - 3, 478 + (x - 88) * .085, 6, 22, c["wood"]); p.round(x, 478 + (x - 88) * .085, 6, 3.6, c["snow"])
    # Drifts and stones close by.
    p.shape([*curve([(176, 660), (186, 590), (240, 566), (310, 572), (380, 550)]), (380, 660)], c["snow"]); p.shape([*curve([(196, 660), (240, 606), (310, 600), (380, 584)]), (380, 660)], c["snow2"])
    p.shape([*curve([(-20, 566), (30, 560), (70, 584), (76, 660)]), (-20, 660)], c["snow"]); p.shape([*curve([(-20, 604), (24, 598), (56, 622), (60, 660)]), (-20, 660)], c["snow2"])
    for x, y, w, h in ((86, 604, 15, 11), (176, 574, 15, 11), (100, 560, 11, 8), (168, 628, 16, 12)):
        p.rock(x, y, w, h, (c["tree1"], c["tree2"], c["snow"]))
    # A persimmon tree that kept its fruit.
    p.ribbon([(322, 652), (316, 590), (326, 530), (312, 470)], [18, 13, 10, 6], c["wooddark"])
    boughs = [[(321, 556), (288, 520), (252, 512)], [(325, 540), (348, 500), (372, 488)], [(318, 498), (292, 470), (278, 436)], [(320, 510), (344, 460), (342, 426)]]
    for bough in boughs:
        p.ribbon(bough, [8, 6, 5], c["wooddark"])
    for bough, places in zip(boughs, ((0.3, 0.62, 0.94), (0.4, 0.75), (0.3, 0.62, 0.95), (0.35, 0.66, 0.95))):
        line = curve(bough)
        for k, at in enumerate(places):
            x, y = line[int(at * (len(line) - 1))]
            p.round(x + (-2 if k % 2 else 2), y + 8, 6.6, 6.2, c["fruit"])
    for x, y, w in ((268, 509, 16), (356, 491, 13)): p.lens(x, y, w, 4.4, c["snow"], .1)
    p.cedar(16, 652, 150, c["tree1"], c["tree3"], 0.24, 6)


CASTLE = {
    "sky1": "#4a4a8c", "sky2": "#6f66a8", "sky3": "#9c86c0", "sky4": "#d0a3c8", "sky5": "#f4c5c6", "moon": "#fff3d6",
    "hillfar": "#7f78ae", "hill1": "#3d5a62", "hill2": "#587a6c", "hill3": "#88a077",
    "wall": "#fdf4ea", "wallshade": "#d6cbe0", "tile": "#4c5c80", "tiledark": "#333f63", "tilelit": "#8494b6", "window": "#2a2c4c", "gold": "#f2bd5c",
    "stone1": "#77738e", "stone2": "#928da2", "stone3": "#b1a9b4", "stone4": "#5d5a78",
    "pink1": "#b0528a", "pink2": "#dc7fab", "pink3": "#f5aecb", "pink4": "#ffdbe6", "bark": "#543a4e",
}


def castle(p):
    c = CASTLE
    p.bands([c["sky1"], c["sky2"], c["sky3"], c["sky4"], c["sky5"]], [-20, 78, 148, 214, 272], sway=2, long=260)
    p.round(76, 92, 34, 34, c["sky3"]); p.round(76, 92, 25, 25, c["moon"])
    for x, y, w, h, tone in ((40, 122, 60, 6, "sky4"), (110, 58, 50, 6, "sky2"), (310, 62, 60, 7, "sky3"), (340, 120, 44, 6, "sky4"), (30, 190, 56, 6, "sky5"), (330, 196, 50, 6, "sky5")):
        p.lens(x, y, w, h, c[tone])
    p.land([(-20, 322), (50, 296), (110, 316), (220, 330), (300, 300), (380, 318)], c["hillfar"])
    p.land([(-20, 372), (40, 350), (100, 356), (260, 350), (330, 346), (380, 362)], c["hill2"])
    roof = (c["tile"], c["tiledark"], c["tilelit"])

    def storey(x, y, half, high, eave, top, tall, windows, ribs):
        """Walls standing on [y], and the roof over them."""
        p.box(x - half, y - high, 2 * half, high, c["wall"]); p.box(x + half * .6, y - high, half * .4, high, c["wallshade"])
        for k in range(windows):
            wx = x - half * .8 + (k + .5) * half * 1.6 / windows
            p.box(wx - 3.2, y - high * .62, 6.4, high * .42, c["window"])
        p.roof(x, y - high, eave, tall, top, roof, lift=8, ribs=ribs, under=c["wallshade"], droop=5)

    def gable(x, y, half, high):
        """The small pointed roof set into a big one."""
        side = np.linspace(0, 1, 8)
        line = [(x - half * (1 - t), y - high * t ** 1.35) for t in side]
        other = [(2 * x - a, b) for a, b in line]
        p.shape([*line, *other[::-1]], c["tilelit"])
        p.shape([(x - half * .66, y), (x, y - high * .74), (x + half * .66, y)], c["wall"])
        p.round(x, y - high * .22, 3, 3.4, c["gold"])

    # The keep on its stone foot.
    foot = p.cover(lambda b: b.shape([*curve([(98, 440), (112, 400), (124, 366), (130, 344)]), *curve([(290, 344), (296, 366), (308, 400), (322, 440)])], "#ffffff"))
    storey(210, 346, 74, 34, 100, 66, 30, 6, 5)
    storey(210, 288, 58, 28, 84, 52, 28, 5, 4)
    gable(210, 262, 32, 24)
    storey(210, 232, 46, 25, 68, 40, 25, 4, 3)
    storey(210, 182, 34, 22, 56, 26, 26, 3, 3)
    gable(210, 160, 19, 15)
    p.box(180, 129, 60, 7, c["tilelit"])
    for s in (-1, 1): p.shape([(210 + s * 32, 134), (210 + s * 25, 134), (210 + s * 29, 121), (210 + s * 37, 116)], c["gold"])
    gable(168, 312, 24, 20); gable(252, 312, 24, 20)
    stones = [c["stone1"], c["stone2"], c["stone3"], c["stone4"]]
    p.stones(foot, 24, stones)
    # A corner tower and the wall that runs to it.
    low = p.cover(lambda b: b.shape([(-10, 470), (-10, 412), (92, 412), (104, 470)], "#ffffff"))
    p.box(-10, 388, 130, 24, c["wall"]); p.box(-10, 380, 134, 9, c["tile"]); p.box(-10, 388, 132, 5, c["tilelit"])
    for x in (76, 94, 110): p.box(x, 398, 6, 8, c["window"])
    storey(34, 414, 32, 34, 48, 28, 24, 3, 3); storey(34, 360, 23, 22, 38, 10, 22, 2, 2)
    p.stones(low, 22, stones)
    p.land([(-20, 470), (60, 448), (150, 432), (260, 430), (380, 414)], c["hill1"])
    # Trees climbing the hill.
    p.crown(334, 392, 38, 32, [c["hill1"], c["hill2"], c["hill3"]], 5); p.crown(130, 424, 26, 18, [c["hill1"], c["hill2"], c["hill3"]], 4)
    blossom = [c["pink1"], c["pink2"], c["pink3"], c["pink4"]]
    for x, y, w, h, n in ((300, 436, 38, 28, 6), (64, 462, 42, 30, 6), (352, 452, 34, 30, 5), (190, 444, 44, 26, 6), (248, 462, 36, 28, 5), (128, 470, 40, 28, 6), (20, 496, 38, 32, 6), (318, 496, 46, 32, 7)):
        p.ribbon([(x, y + h + 12), (x + 2, y)], [7, 6], c["bark"]); p.crown(x, y, w, h, blossom, n)
    # The path up, the moat and its wall.
    p.shape([*curve([(166, 560), (178, 530), (196, 512), (186, 492), (200, 476)]), *curve([(212, 476), (204, 492), (222, 512), (216, 534), (214, 560)])], c["wallshade"])
    p.land([(-20, 548), (80, 540), (180, 546), (280, 540), (380, 546)], c["hill3"])
    p.stones(p.y_between(556, 592), 24, stones)
    p.box(-5, 551, 370, 8, c["hill2"])
    p.box(-5, 592, 370, 60, c["sky2"])
    for x, y, w, h, tone in ((60, 604, 70, 6, "sky3"), (250, 602, 64, 5, "sky3"), (160, 616, 60, 6, "sky4"), (320, 622, 50, 6, "sky4"), (40, 628, 54, 6, "sky1"), (220, 634, 60, 6, "sky1")):
        p.lens(x, y, w, h, c[tone])
    # Blossom close by.
    p.ribbon([(-10, 660), (30, 600), (66, 566), (110, 560)], [18, 13, 9, 6], c["bark"]); p.ribbon([(372, 660), (336, 610), (290, 590), (262, 594)], [16, 12, 8, 5], c["bark"])
    for x, y, w, h, n in ((30, 566, 50, 34, 8), (84, 588, 34, 22, 5), (12, 622, 40, 30, 6), (338, 580, 46, 34, 8), (286, 606, 34, 22, 5), (352, 630, 34, 28, 5)):
        p.crown(x, y, w, h, blossom, n)
    for x, y in ((132, 600), (186, 600), (150, 632), (232, 618), (116, 622), (204, 626)): p.round(x, y, 5, 3.4, c["pink4"])


JAPAN = {
    "pagoda": (pagoda, PAGODA, 300),
    "torii": (torii, TORII, 300),
    "alley": (alley, ALLEY, 300),
    "carp": (carp_pond, CARP, 300),
    "village": (village, VILLAGE, 300),
    "castle": (castle, CASTLE, 300),
}
