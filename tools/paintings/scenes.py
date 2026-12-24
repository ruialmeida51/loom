"""The paintings of Quiet Colours."""
import numpy as np

from easel import Easel, ramp, rgb


def lake(e):
    horizon = 365
    e.fill(e.y >= 0, ["#2c3e73", "#7a5f9a", "#d9798a", "#f5a56f", "#fde0a0"], e.y / horizon + 0.05 * e.noise(60, 7))
    clouds = e.noise(60, 9) + 0.5 * np.sin(e.y / 30)
    e.fill((clouds > 0.8) & (e.y < 270), ["#f7b58a", "#c9688c", "#5d4a88"], (clouds - 0.8) / 1.5 + 0.3 * (1 - e.y / 280))
    with e.draw() as p:
        p.round(235, 255, 58, 58, "#f6b183"); p.round(235, 255, 30, 30, "#fff3cf")
    e.mountain(e.line(horizon, [(45, 125, 130), (165, 165, 150), (320, 150, 140)], 1.5), ["#5a5a94", "#8a78ae", "#e9a49c"], ["#7f8fc4", "#c9c4e4", "#ffeedd"], 46)
    e.mountain(e.line(horizon + 5, [(-10, 105, 115), (105, 75, 105), (280, 95, 115)], 2), ["#3a3f70", "#5d5788", "#c57f86"])
    e.fill(e.below(e.line(horizon - 10, rough=3)), ["#2f4a5c", "#4f7a68", "#c8a35c"], 0.45 + 0.25 * e.noise(25, 4))
    with e.draw() as p:
        for x in e.random.permutation(np.linspace(-6, 368, 25)):
            p.pine(x, horizon + e.random.uniform(-4, 6), e.random.uniform(38, 78), "#1f3348", ["#2f5a5e", "#4f7f73"])
        p.box(66, 330, 74, 40, "#8a4b34")
        for row in range(3): p.box(66, 331 + row * 14, 74, 6, "#b56a44")
        p.shape([(56, 334), (76, 300), (130, 300), (150, 334)], "#5b2f3d"); p.shape([(60, 327), (69, 312), (137, 312), (146, 327)], "#7f4352")
        p.box(116, 286, 11, 20, "#d8b49a")
        p.window(72, 341, 18, 17, "#f1dcc0", "#ffd36b"); p.window(117, 341, 18, 17, "#f1dcc0", "#ffd36b"); p.box(96, 342, 14, 28, "#3f6a72")
    e.mirror(horizon + 5, 640, "#2b3a6b")
    ripples = e.noise(38, 3)
    e.fill((e.y > 385) & (ripples > 1.35), ["#f2b98d", "#c57a93"], (e.y - 385) / 200)
    shore = e.line(588, rough=5, soft=14) - 52 / (1 + np.exp((205 - e.x[0]) / 13))
    e.fill(e.below(shore), ["#1d3340", "#2f5b50", "#5d8a55", "#b7b45f"], 0.42 + 0.24 * e.noise(5, 14))
    with e.draw() as p:
        for i in range(9):
            t = i / 8; y = 618 - t * 118; half = 44 - 20 * t
            p.shape([(116 - half, y), (116 + half, y), (116 + half * .96, y - 11 + 4 * t), (116 - half * .96, y - 11 + 4 * t)], ["#a8694b", "#c98f63"][i % 2])
        for x, y in ((75, 608), (157, 608), (92, 512), (141, 512)):
            p.box(x - 4, y - 38, 8, 50, "#5a3542"); p.round(x, y - 38, 5, 3, "#e0a878")
        for i in range(16):
            x = e.random.uniform(212, 352); y = e.random.uniform(548, 628); s = 4 + (y - 530) / 22
            p.stroke([(x, y), (x + 3, y + s * 5)], 2, "#8fb067")
            p.flower(x, y, s, [("#e2577a", "#ffa3ad"), ("#f3a63f", "#ffe08a"), ("#8d6cc7", "#cdb3ee"), ("#f7efe0", "#f3c6c6")][i % 4], "#ffd36b")


def lavender(e):
    e.fill(e.y >= 0, ["#6fa9d6", "#a9d0e6", "#f7e3c0", "#fbc98f"], e.y / 260)
    clouds = e.noise(45, 12) - (e.y - 90) ** 2 / 9000
    e.fill((clouds > 0.55) & (e.y < 200), ["#f6cfc0", "#fff1dc", "#ffffff"], (clouds - 0.55) / 1.2)
    e.mountain(e.line(262, [(60, 75, 150), (250, 95, 170)], 2), ["#6d7fb4", "#92a0cb", "#d9b9c4"], rough=(22, 14))
    e.mountain(e.line(275, [(150, 40, 150), (360, 55, 160)], 2), ["#5f8a6d", "#88ab74", "#c9c67c"], rough=(20, 7))
    ground = e.y > 272
    middle, top = 205, 262
    lane = (e.x - middle) / np.maximum(e.y - top, 1)
    row = np.abs(((lane * 2.6) % 1) - 0.5) * 2
    tuft = 0.12 * e.noise(5, 6)
    e.fill(ground, ["#4b3a86", "#6f56b0", "#9a7ed0", "#cdb0ea"], 0.95 - row * 0.8 + 2 * tuft)
    e.fill(ground & (row + tuft > 0.86), ["#b98a5a", "#8fa35c", "#d8bd7c"], 0.5 + 0.5 * e.noise(6, 8))
    with e.draw() as p:
        for x, tall in ((24, 92), (40, 112), (57, 84), (322, 96), (340, 118)):
            p.round(x, 285 - tall / 2, tall * .1, tall / 2, "#2f5a4c"); p.round(x + 2.5, 287 - tall / 2, tall * .06, tall * .44, "#5a8a58")
        p.box(120, 232, 96, 50, "#e9c795"); p.box(186, 232, 30, 50, "#c99b6c")
        p.shape([(112, 235), (134, 208), (200, 208), (224, 235)], "#b5533c"); p.shape([(116, 230), (125, 219), (212, 219), (219, 230)], "#d9785a")
        p.box(150, 196, 12, 18, "#c99b6c"); p.box(216, 246, 46, 36, "#f1d9ae"); p.shape([(212, 249), (222, 234), (258, 234), (267, 249)], "#c8664a")
        p.arch(150, 250, 14, 32, "#6b4a3a")
        for x in (128, 171): p.window(x, 247, 14, 17, "#7fa9b8", "#33506b", False)
        p.window(192, 247, 15, 17, "#7fa9b8", "#33506b", False); p.window(232, 257, 14, 14, "#7fa9b8", "#33506b", False)
        p.bush(276, 278, 16, ["#3f6e4e", "#6c9a58", "#a8bf6a"]); p.bush(102, 280, 13, ["#3f6e4e", "#6c9a58", "#a8bf6a"])


def cove(e):
    e.fill(e.y >= 0, ["#5fb4dc", "#9fd6e6", "#fbe7c6"], e.y / 230)
    clouds = e.noise(50, 11) - ((e.y - 60) / 60) ** 2
    e.fill(clouds > 0.35, ["#f8ddc8", "#ffffff"], clouds - 0.35)
    e.fill((e.y > 205), ["#7fcfd6", "#3a9fb5", "#23708f"], (e.y - 205) / 330 + 0.09 * e.noise(40, 4))
    cliff = (e.x > 250 - (e.y - 80) * 0.5 + 7 * e.noise(10, 10)) & (e.y < 512)
    e.fill(cliff & (e.y > 78), ["#5d7f55", "#86a75f", "#c6c072"], 0.5 + 0.24 * e.noise(11, 9))
    rock = cliff & (e.y > 474 + 6 * e.noise(20, 20))
    e.fill(rock, ["#6d5560", "#a57f72", "#e0b893"], 0.5 + 0.25 * e.noise(8, 12))
    walls = [("#f2a65e", "#cf7b45"), ("#e96f5c", "#bb4c48"), ("#f8d47a", "#d6a653"), ("#f4b6a6", "#cf8580"), ("#a8d2c0", "#74a596"), ("#fbeed2", "#d9c09c"), ("#e58f9f", "#b9647c")]
    with e.draw() as p:
        i = 0
        for level in range(6):
            base = 208 + level * 52
            x = 262 - level * 33 + e.random.uniform(-6, 6)
            while x < 366:
                wide, tall = e.random.uniform(35, 50), e.random.uniform(52, 82)
                wall, shade = walls[(i * 3 + level) % 7]; y = base - tall
                p.box(x, y, wide, tall + 8, wall); p.box(x + wide * .76, y, wide * .24, tall + 8, shade)
                p.shape([(x - 3, y + 1), (x + wide * .18, y - 10), (x + wide * .86, y - 10), (x + wide + 3, y + 1)], ["#b5533c", "#94423a", "#cc6d4a"][i % 3])
                for wx in (x + wide * .13, x + wide * .45):
                    for wy in (y + 9, y + 32): p.box(wx, wy, 7, 13, ["#2f5f6b", "#40607c"][i % 2]) if (i + int(wy)) % 5 else p.arch(wx, wy, 7.5, 14, "#fff3c9")
                x += wide + 0.5; i += 1
        for x, y, s in ((236, 214, 13), (350, 268, 15), (170, 312, 14), (330, 480, 18), (118, 420, 15), (290, 372, 11)): p.bush(x, y, s, ["#33614a", "#5f8f55", "#a8bf6a"])
        p.box(44, 506, 320, 9, "#f0d9b4"); p.box(44, 515, 320, 12, "#a57f72")
    e.mirror(524, 640, "#2f8fab", 0.62, 3)
    e.fill((e.y > 528) & (e.noise(26, 3) > 1.3), ["#bfe6e2"])
    with e.draw() as p:
        for x, y, hull, band in ((42, 442, "#f3efe2", "#d9503f"), (70, 566, "#d9503f", "#fff3dc"), (172, 588, "#f8d47a", "#2f7fa6"), (292, 560, "#3d8f7a", "#fff3dc"), (300, 618, "#f3efe2", "#d9503f")):
            p.round(x + 4, y + 13, 34, 4, "#1f5f7d"); p.shape([(x - 32, y - 6), (x + 34, y - 9), (x + 23, y + 11), (x - 21, y + 11)], hull); p.shape([(x - 32, y - 6), (x + 34, y - 9), (x + 32, y - 3), (x - 29, y)], band); p.box(x - 6, y - 7, 9, 4, "#7a4e3a")


def tram(e):
    e.fill(e.y >= 0, ["#78b7de", "#bfe0ea", "#fde3bb"], e.y / 280)
    clouds = e.noise(40, 10) - ((e.y - 70) / 70) ** 2
    e.fill(clouds > 0.5, ["#fbe3d0", "#ffffff"], clouds - 0.5)
    e.fill(e.y > 252, ["#6fb3c6", "#8fcbd2"], (e.y - 252) / 40 + 0.2 * e.noise(20, 2))
    e.fill(e.below(e.line(252, [(180, 14, 140)], 2)) & (e.y < 256), ["#7f9fae"])
    with e.draw() as p:
        def tower(x, right, base, tall, wall, tile, sign):
            wide = right - x; p.box(x, base - tall, wide, tall + 260, wall)
            p.box(x, base - tall - 5, wide, 6, "#fff3dc")
            p.shape([(x, base - tall - 5), (x + 7, base - tall - 21), (right - 7, base - tall - 21), (right, base - tall - 5)], "#c25f45")
            columns = max(int(wide // 27), 1); gap = wide / columns
            for row in range(int((tall + 40) // 52)):
                for column in range(columns):
                    wx = x + gap * (column + .5) - 7.5; wy = base - tall + 12 + row * 52
                    p.box(wx - 2.5, wy - 2.5, 20, 34, "#fff3dc"); p.box(wx, wy, 7, 29, "#39677d" if (row + column + sign) % 3 else "#ffd98a"); p.box(wx + 8, wy, 7, 29, "#5b90a0")
                    p.box(wx - 5, wy + 27, 25, 7, "#3a3440" if (row + column) % 2 else tile)
                    if (row * 2 + column + sign) % 3 == 0:
                        for k in range(3): p.round(wx - 2 + k * 9, wy + 26, 5, 4.4, ["#e2577a", "#f3a63f", "#6c9a58"][k])
        tower(-10, 58, 420, 372, "#e9a94f", "#7a9fb8", 0); tower(58, 104, 400, 285, "#5f9fb5", "#fff3dc", 1); tower(104, 133, 380, 208, "#f1b3a2", "#b5533c", 2)
        tower(304, 372, 420, 390, "#d7685c", "#7a9fb8", 1); tower(262, 304, 400, 300, "#f6dfae", "#b5533c", 2); tower(234, 262, 380, 215, "#8fbf9f", "#fff3dc", 0)
        p.shape([(133, 318), (234, 318), (380, 640), (-20, 640)], "#b9a59c"); p.shape([(133, 318), (-20, 640), (-60, 640), (-60, 430), (104, 330)], "#ded0be"); p.shape([(234, 318), (380, 640), (420, 640), (420, 430), (262, 330)], "#ded0be")
        for i in range(13):
            y, z = 318 + (i / 13) ** 1.7 * 322, 318 + ((i + 1) / 13) ** 1.7 * 322
            for k in range(6):
                if (i + k) % 2 == 0:
                    at = lambda part, low: 184 + (part / 6 - .5) * (101 + (low - 318) * .93)
                    p.shape([(at(k, y), y), (at(k + 1, y), y), (at(k + 1, z), z), (at(k, z), z)], "#a28d88")
        for side in (-1, 1): p.shape([(184 + side * 13, 318), (184 + side * 15, 318), (184 + side * 98, 640), (184 + side * 90, 640)], "#5a5563")
        p.box(134, 372, 100, 148, "#f2b632"); p.box(134, 372, 100, 9, "#fff3dc"); p.shape([(140, 372), (150, 360), (218, 360), (228, 372)], "#d98f24"); p.box(134, 448, 100, 24, "#fff3dc"); p.box(134, 472, 100, 48, "#e09a28")
        for x, w in ((141, 25), (171, 26), (202, 25)): p.box(x, 389, w, 48, "#2f4a5c"); p.shape([(x, 389), (x + w * .6, 389), (x, 425)], "#7fb3c4")
        p.box(162, 362, 44, 9, "#2f3a4a"); p.box(168, 364, 32, 5, "#ffe9b0"); p.round(184, 484, 11, 11, "#fff3dc"); p.round(184, 484, 7, 7, "#ffd98a")
        for x in (148, 220): p.round(x, 497, 6.5, 6.5, "#d9503f")
        p.box(130, 517, 108, 9, "#3a3440"); p.shape([(146, 526), (222, 526), (212, 540), (156, 540)], "#5a5563"); p.stroke([(184, 360), (184, 300)], 2.4, "#3a3440"); p.stroke([(110, 262), (184, 300), (260, 258)], 2.2, "#3a3440")
        for x, y in ((30, 520), (340, 545)):
            p.shape([(x - 14, y), (x + 14, y), (x + 10, y + 28), (x - 10, y + 28)], "#b5533c"); p.box(x - 16, y - 3, 32, 7, "#d9785a"); p.bush(x, y - 18, 20, ["#33614a", "#5f8f55", "#a8bf6a"], 11)


def autumn(e):
    e.fill(e.y >= 0, ["#f6d58a", "#fbe9bf", "#f3b765"], e.y / 380 + 0.1 * e.noise(30, 30))
    for depth, (stops, cover) in enumerate(((["#c9803f", "#eab25a", "#f7d583"], .1), (["#9a4a34", "#d9713a", "#f2a94c"], .55), (["#6b2f34", "#b5453a", "#e9803f"], 1.0))):
        leaves = e.noise(13 + depth * 3, 11 + depth * 3); away = np.abs(e.x - 178 + depth * 6) / 180
        crown = leaves + 2.6 * away - e.y / 330 + 0.2 - cover * .35
        e.fill((crown > 0.55) & (e.y < 400 - 30 * (2 - depth)), stops, 0.5 + 0.28 * leaves)
    e.fill(e.below(e.line(385, rough=3)), ["#7a3b34", "#b8573a", "#e08a45", "#f4bf62"], 0.45 + 0.24 * e.noise(12, 5) + (e.y - 520) / 900)
    bend = 178 + 26 * np.sin((e.y - 385) / 62) * (e.y - 385) / 255; half = 7 + (e.y - 385) * .33
    path = (e.y > 385) & (np.abs(e.x - bend) < half + 2.5 * e.noise(8, 5))
    e.fill(path, ["#a07860", "#cfa77c", "#f3d9a4"], 0.5 + 0.22 * e.noise(20, 5) + (bend - e.x) / half * .15)
    with e.draw() as p:
        for x, base, wide in ((128, 398, 5), (232, 396, 5), (92, 420, 8), (268, 424, 9), (44, 470, 14), (322, 482, 16)):
            lean = (178 - x) * .05
            p.shape([(x - wide, base + 6), (x - wide * .55, base - 60), (x - wide * .45 + lean, 0), (x + wide * .5 + lean, 0), (x + wide * .55, base - 60), (x + wide, base + 6)], "#3f2a36"); p.shape([(x - wide * .1, base + 2), (x - wide * .05, base - 60), (x + lean, 0), (x + wide * .4 + lean, 0), (x + wide * .5, base - 60), (x + wide * .8, base + 4)], "#7a4d45")
            for k in range(3):
                y = 60 + k * 80 + x % 30; s = -1 if (k + x) % 2 else 1; p.stroke([(x, y + 26), (x + s * wide * 3.2, y - 8)], max(wide * .35, 1.8), "#3f2a36")
    leaves = e.noise(12, 10) - e.y / 160 + np.abs(e.x - 180) / 150
    e.fill(leaves > 1.05, ["#8f3a36", "#cf5a3a", "#f09a45", "#fbd070"], 0.5 + 0.3 * e.noise(7, 6))
    with e.draw() as p:
        p.box(222, 470, 62, 7, "#8a5a44"); p.box(222, 458, 62, 7, "#a8714f"); p.box(222, 446, 62, 7, "#a8714f")
        for x in (228, 272): p.box(x, 444, 5, 48, "#3a3440")
        p.round(253, 466, 9, 6, "#d9503f"); p.stroke([(150, 408), (150, 350)], 3, "#3a3440"); p.shape([(143, 350), (157, 350), (154, 334), (146, 334)], "#ffe9a0"); p.shape([(141, 335), (159, 335), (150, 326)], "#3a3440")
        for i in range(26):
            x, y = e.random.uniform(5, 355), e.random.uniform(500, 634); s = 5 + (y - 480) / 26; a = e.random.uniform(0, 6)
            q = [(x + s * r * np.cos(a + k * np.pi / 5), y + s * r * np.sin(a + k * np.pi / 5) * .75) for k, r in enumerate([1, .5] * 5)]; p.shape(q, ["#b5333a", "#f7c04f", "#ee7f38", "#8a2f3a"][i % 4])


def aurora(e):
    e.fill(e.y >= 0, ["#0f1a3f", "#1b2d5c", "#27487a", "#3a6a8f"], e.y / 380 + 0.05 * e.noise(50, 20))
    sway = e.x + 34 * np.sin(e.y / 62) + 16 * np.sin(e.y / 27 + 1)
    for shift, stops in ((0, ["#1f5a73", "#2fa38c", "#7fe0a0", "#d6f7b8"]), (115, ["#3a4a8f", "#7a5ab8", "#d07fc4", "#f7b8cf"])):
        band = np.exp(-(((sway - 95 - shift * 1.35) % 330 - 90) / 46) ** 2) * np.clip(1.25 - np.abs(e.y - 165) / 210, 0, 1) + .07 * e.noise(6, 60)
        e.fill((band > .34) & (e.y < 350), stops, (band - .3) / .85)
    with e.draw() as p:
        for _ in range(16): p.round(e.random.uniform(8, 352), e.random.uniform(8, 200), 2.7, 2.7, "#fff6d8")
    e.mountain(e.line(375, [(70, 120, 120), (215, 160, 140), (350, 110, 120)], 2), ["#28406f", "#466a98", "#7fb0b8"], ["#6f93c4", "#a9cbe0", "#e6f7ea"], 50)
    e.fill(e.below(e.line(372, [(300, 18, 200)], 3, 14)), ["#6f8fc0", "#a5c4de", "#dcebf2"], .55 + .25 * e.noise(40, 8) + (e.y - 420) / 700)
    with e.draw() as p:
        for x in e.random.permutation(np.linspace(0, 360, 17)):
            t = e.random.uniform(45, 90); y = 385 + e.random.uniform(-5, 8); p.pine(x, y, t, "#14294a", ["#2c5670", "#cfe4ee"])
        p.box(176, 398, 92, 50, "#5b3340")
        for row in range(3): p.box(176, 402 + row * 16, 92, 8, "#8a5044")
        p.shape([(164, 402), (192, 358), (252, 358), (280, 402)], "#e9f4f7"); p.shape([(222, 358), (252, 358), (280, 402), (238, 402)], "#a9c6de"); p.box(238, 340, 12, 26, "#7a4a4c"); p.box(236, 336, 16, 6, "#e9f4f7")
        p.window(184, 410, 24, 22, "#3a2433", "#ffd36b"); p.window(238, 410, 24, 22, "#3a2433", "#ffd36b"); p.arch(214, 408, 18, 40, "#c94f45")
        p.shape([(210, 448), (236, 448), (250, 520), (212, 640), (120, 640), (190, 520)], "#8fb0d4"); p.shape([(180, 432), (212, 432), (218, 452), (172, 452)], "#ffe9b0"); p.shape([(236, 432), (266, 432), (276, 452), (238, 452)], "#ffe9b0")
        for x, y, t in ((32, 560, 190), (88, 520, 105), (326, 590, 215), (292, 500, 90)): p.pine(x, y, t, "#122442", ["#2c5670", "#dcecf3"])
        p.shape([(228, 566), (240, 520), (266, 520), (276, 566)], "#b5453a"); p.round(253, 512, 13, 13, "#7a4a34"); p.shape([(240, 508), (253, 490), (267, 508)], "#f3a63f"); p.round(253, 490, 4, 4, "#fff6d8"); p.box(239, 519, 28, 6, "#ffd36b"); p.box(233, 564, 14, 8, "#3a2433"); p.box(257, 564, 14, 8, "#3a2433")


def island(e):
    e.fill(e.y >= 0, ["#3f8fd0", "#84c2e6", "#f7dcc4", "#f9b99b"], e.y / 235)
    clouds = e.noise(55, 8) - ((e.y - 150) / 60) ** 2
    e.fill(clouds > 0.3, ["#f7c6b4", "#fff1e2"], clouds - 0.3)
    e.fill(e.y > 222, ["#3f9cc4", "#2673a8", "#1f5688"], (e.y - 222) / 230 + 0.12 * e.noise(34, 3))
    e.fill(e.below(e.line(224, [(80, 30, 90), (190, 18, 80)], 1.5)) & (e.y < 224), ["#7f8fbc", "#a9a6c8"], .5 + .3 * e.noise(20, 6))
    slope = e.y > 262 + (e.x - 60) * -0.18 + 5 * e.noise(20, 20)
    e.fill(slope & (e.x > 70 + 14 * e.noise(20, 20) - (e.y - 260) * .5), ["#a9765f", "#cf9c78", "#ecc79c"], .5 + .25 * e.noise(12, 10))
    with e.draw() as p:
        def house(x, y, w, h, door=0):
            p.box(x, y, w, h, "#fffaf0"); p.box(x + w * .72, y, w * .28, h, "#c9d6ea"); p.box(x - 1.5, y - 3, w + 3, 5, "#e9e4e0")
            for k in range(int(w * .72 // 20)): p.arch(x + 6 + k * 20, y + 11, 9, 16, "#2f6fb0" if (k + int(x)) % 2 else "#6fb0dc")
            if door: p.arch(x + w * .3, y + h - 30, 14, 30, "#2f6fb0"); p.round(x + w * .3 + 10, y + h - 14, 2.6, 2.6, "#ffd36b")
        def dome(x, y, r):
            p.box(x - r * 1.02, y - 2, r * 2.04, 14, "#fffaf0"); p.round(x, y - 2, r, r * .92, "#2f6fb0"); p.shape([(x + r * .15, y - r * .9), (x + r * .72, y - r * .62), (x + r, y - 2), (x + r * .4, y - 2)], "#1f4f8c"); p.box(x - r * 1.1, y - 3, r * 2.2, 5, "#e9e4e0"); p.box(x - 1.4, y - r - 13, 2.8, 13, "#fffaf0"); p.box(x - 5, y - r - 9, 10, 2.8, "#fffaf0")
        house(196, 250, 50, 60); house(262, 226, 58, 80); house(316, 262, 60, 70); dome(290, 226, 24)
        house(130, 304, 62, 66); house(206, 304, 70, 74, 1); house(292, 326, 80, 72); dome(236, 304, 27)
        p.box(150, 262, 32, 46, "#fffaf0"); p.box(173, 262, 9, 46, "#c9d6ea"); p.arch(157, 273, 11, 22, "#84c2e6"); p.round(162, 283, 4, 4.5, "#e0a13f"); p.shape([(147, 263), (166, 246), (185, 263)], "#fffaf0")
        house(60, 376, 78, 80, 1); house(150, 384, 60, 76); house(222, 392, 88, 84, 1); house(316, 408, 60, 90)
        house(-14, 466, 92, 90); house(262, 494, 110, 100, 1)
        p.shape([(150, 462), (214, 462), (262, 640), (70, 640)], "#ddd3c8")
        for i in range(9): 
            y = 468 + i * i * 1.5 + i * 7; w = 33 + i * 7; x = 181 - i * 2.2; p.shape([(x - w, y), (x + w, y), (x + w + 2, y + 5 + i * .7), (x - w - 2, y + 5 + i * .7)], "#fffaf0"); p.shape([(x - w - 1, y + 5 + i * .7), (x + w + 1, y + 5 + i * .7), (x + w + 2, y + 9 + i), (x - w - 2, y + 9 + i)], "#b9b3bc")
        for x, y, s in ((92, 470, 20), (286, 484, 24), (334, 392, 17), (22, 452, 20), (128, 300, 11)): p.bush(x, y, s, ["#3f7a52", "#c33f7f", "#e86aa3", "#f7a8c8"], 14)
        for x, y in ((36, 604), (300, 612)): p.shape([(x - 15, y - 20), (x + 15, y - 20), (x + 11, y + 14), (x - 11, y + 14)], "#c9704a"); p.box(x - 17, y - 25, 34, 8, "#e39468"); p.bush(x, y - 38, 20, ["#3f7a52", "#6fa85c", "#e8584a"], 12)


def garden(e):
    e.fill(e.y >= 0, ["#f7d9d3", "#fbeadb", "#f3c9c4"], e.y / 300 + .06 * e.noise(50, 14))
    e.mountain(e.line(262, [(110, 150, 150)], 1.5), ["#8d9cc0", "#b4bfd8", "#dcd9e4"], ["#cdd7ea", "#fffaf4"], 42)
    e.fill(e.below(e.line(268, [(40, 45, 120), (330, 60, 130)], 3)), ["#4f7f72", "#7fa884", "#b9c98f"], .5 + .26 * e.noise(12, 9))
    with e.draw() as p:
        x, y = 268, 316
        for level, (w, h) in enumerate(((56, 34), (46, 30), (37, 27), (28, 24))):
            p.box(x - w * .62, y - h, w * 1.24, h, "#b5453a"); 
            for k in range(3): p.box(x - w * .48 + k * w * .36, y - h + 11, w * .24, h - 14, "#f3dcb4" if k != 1 else "#6b2f34")
            p.shape([(x - w * 1.12, y - h + 5), (x - w * .72, y - h - 11), (x + w * .72, y - h - 11), (x + w * 1.12, y - h + 5), (x + w * .8, y - h + 1), (x - w * .8, y - h + 1)], "#34455e"); p.shape([(x - w * .8, y - h + 1), (x + w * .8, y - h + 1), (x + w * .7, y - h + 7), (x - w * .7, y - h + 7)], "#e8a45a")
            y -= h + 11
        p.stroke([(x, y), (x, y - 26)], 2.6, "#d9a441"); p.round(x, y - 10, 5, 3, "#d9a441"); p.round(x, y - 18, 3.6, 2.6, "#d9a441")
    e.fill(e.below(e.line(312, rough=4)), ["#4f7f5a", "#86a95f", "#c6cf7f"], .5 + .26 * e.noise(16, 5))
    e.mirror(345, 640, "#4f8f96", .5, 2.2)
    e.fill((e.y > 352) & (e.noise(32, 3) > 1.45), ["#d9ece4"])
    with e.draw() as p:
        def arc(lift, thick): return [(40 + 280 * t, 392 - lift - 62 * np.sin(np.pi * t)) for t in np.linspace(0, 1, 25)] + [(40 + 280 * t, 392 - lift + thick - 62 * np.sin(np.pi * t)) for t in np.linspace(1, 0, 25)]
        for t in (.22, .42, .6, .78): bx = 40 + 280 * t; by = 392 - 62 * np.sin(np.pi * t); p.box(bx - 4, by, 8, 414 - by + 16, "#7a2f34")
        p.shape(arc(0, 13), "#b5333a"); p.shape(arc(0, 4), "#e88a5a"); 
        for t in np.linspace(.03, .97, 11): bx = 40 + 280 * t; by = 392 - 62 * np.sin(np.pi * t); p.box(bx - 2.6, by - 32, 5.2, 32, "#d9503f"); p.round(bx, by - 34, 3.6, 3.6, "#34455e")
        p.shape(arc(28, 5), "#d9503f"); p.shape(arc(15, 4), "#d9503f")
        for x, y, r in ((62, 500, 24), (118, 540, 28), (40, 566, 22), (296, 506, 25), (238, 560, 20), (322, 556, 23), (178, 508, 17)):
            p.round(x, y, r, r * .42, "#3f7a5c"); p.shape([(x, y), (x + r * .95, y - r * .15), (x + r * .8, y + r * .24)], "#5fa0a0"); p.round(x - r * .3, y - r * .06, r * .5, r * .2, "#7fb06a")
        for x, y in ((112, 530), (300, 498), (48, 560)):
            for k in (-2, 2, -1, 1, 0): p.shape([(x, y + 3), (x + k * 6 - 4, y - 9 + abs(k) * 2), (x + k * 7, y - 17 + abs(k) * 5), (x + k * 6 + 4, y - 9 + abs(k) * 2)], ["#f7b5c4", "#e8789a", "#fde3e4"][abs(k)])
        for x, y, a, c in ((182, 556, .5, "#f08a3c"), (214, 598, -.6, "#fffaf0"), (110, 602, 2.8, "#e85a3c")):
            d, n = np.array([np.cos(a), np.sin(a) * .7]), np.array([-np.sin(a), np.cos(a)]); q = np.array([x, y]); f = lambda u, v: tuple(q + d * u + n * v)
            p.shape([f(-15, 0), f(-27, -9), f(-24, 0), f(-27, 9)], c); p.shape([f(21, 0), f(12, -7), f(-6, -7), f(-18, 0), f(-6, 7), f(12, 7)], c); p.shape([f(8, -7), f(-4, -7), f(-2, 0), f(6, 2)], "#fffaf0" if c != "#fffaf0" else "#e85a3c")
        p.shape([(-5, 640), (-5, 610), (60, 628), (90, 640)], "#6d7784"); p.shape([(364, 640), (364, 590), (310, 612), (270, 640)], "#6d7784"); p.shape([(364, 604), (364, 590), (310, 612), (330, 616)], "#a9b3ba")
        p.stroke([(-10, 330), (34, 230), (20, 120), (60, 20)], 15, "#5b3a3c"); p.stroke([(26, 190), (90, 120), (170, 92), (240, 98)], 7, "#5b3a3c"); p.stroke([(36, 90), (110, 50), (190, 30)], 6, "#5b3a3c")
    away = np.minimum.reduce([np.hypot((e.x - a) / 1.5, e.y - b) for a, b in ((30, 30), (95, 30), (170, 22), (235, 84), (160, 78), (90, 100), (20, 130), (260, 20), (330, 10))])
    bloom = e.noise(9, 7) - (away - 24) / 13
    e.fill(bloom > 0.4, ["#d97a98", "#f2a3b8", "#fbcdd6", "#fff0f0"], .45 + .27 * e.noise(7, 6))


def lighthouse(e):
    e.fill(e.y >= 0, ["#34406e", "#6a5f92", "#c98a9c", "#f6c39a"], e.y / 350 + .07 * e.noise(50, 10))
    clouds = e.noise(48, 14)
    e.fill((clouds > .35) & (e.y < 300), ["#f0a98f", "#a9789a", "#574f80", "#3b3f6b"], (clouds - .3) / 1.6 + .35 - e.y / 900)
    with e.draw() as p: p.shape([(232, 118), (-20, 40), (-20, 128)], "#fbe3a6"); p.shape([(232, 118), (380, 84), (380, 150)], "#fbe3a6")
    e.fill(e.y > 345, ["#7f8fb0", "#3f6d8c", "#28527a"], (e.y - 345) / 120 + .16 * e.noise(30, 4))
    head = e.line(350, [(250, 40, 130)], 4, 8)
    e.fill(e.below(head) & (e.x > 120 + (e.y - 340) * -.18 + 6 * e.noise(8, 8)), ["#3a3348", "#6d5866", "#b0826f", "#e6b38c"], .42 + .26 * e.noise(9, 16))
    e.fill((e.y > head[None, :] - 2) & (e.y < head[None, :] + 15 + 5 * e.noise(8, 8)) & (e.x > 128), ["#3f6e55", "#7fa35c", "#c9c06c"], .5 + .27 * e.noise(12, 6))
    with e.draw() as p:
        def side(t): return 25 - 9 * t
        for k in range(6):
            t, u = k / 6, (k + 1) / 6; a, b = 322 - 176 * t, 322 - 176 * u; c = ("#fff3e2", "#d3bfc4") if k % 2 else ("#d1493f", "#97343f")
            p.shape([(232 - side(t), a), (232 + side(t), a), (232 + side(u), b), (232 - side(u), b)], c[0]); p.shape([(232 + side(t) * .3, a), (232 + side(t), a), (232 + side(u), b), (232 + side(u) * .3, b)], c[1])
        for y in (298, 240, 180): p.arch(224, y - 8, 9, 17, "#34406e")
        p.box(209, 138, 46, 8, "#34324a"); p.box(219, 104, 26, 34, "#ffd766"); p.box(230, 104, 4, 34, "#34324a"); p.shape([(212, 105), (232, 84), (252, 105)], "#d1493f"); p.round(232, 82, 3.6, 3.6, "#34324a")
        for x in range(208, 258, 8): p.box(x, 126, 2.6, 12, "#34324a")
        p.box(264, 292, 62, 34, "#fff3e2"); p.box(308, 292, 18, 34, "#d3bfc4"); p.shape([(258, 294), (272, 272), (318, 272), (332, 294)], "#97343f"); p.window(272, 299, 13, 14, "#34324a", "#ffd766", False); p.window(291, 299, 13, 14, "#34324a", "#ffd766", False)
        for x, y, s in ((60, 170, 15), (112, 214, 12), (52, 262, 10), (152, 182, 11)): p.shape([(x, y), (x - s, y - s * .6), (x - s * 1.8, y - s * .1), (x - s, y - s * .15), (x, y + s * .4), (x + s, y - s * .15), (x + s * 1.8, y - s * .1), (x + s, y - s * .6)], "#fff3e2")
    for k in range(6):
        t = k / 5; base = 402 + 42 * k; x = e.x[0]
        crest = base + (9 + 10 * t) * np.sin(x / (22 + 12 * t) + k * 2.1) + (5 + 5 * t) * np.sin(x / 11 + k) 
        deep = e.y - crest[None, :]; where = (deep > 0) & (e.x < (150 + 60 * k + 12 * np.sin(e.y / 9) if k < 4 else 400))
        e.fill(where, ["#6fb3bd", "#3f83a0", "#2a5a84", "#1f3f66"], deep / 62 + .13 * e.noise(16, 6))
        foam = where & (deep < 7 + 6 * t + 5 * e.noise(7, 6)); e.fill(foam, ["#fff8ee", "#cfe6ea"], deep / 14)
    spray = np.hypot((e.x - 152) / 1.2, e.y - 432) + 9 * e.noise(6, 6)
    e.fill(spray < 36, ["#fff8ee", "#cfe6ea", "#8fc4cc"], spray / 40)


def library(e):
    e.fill(e.y >= 0, ["#5b3a3f"])
    with e.draw() as p:
        books = ["#b5453a", "#d98a3f", "#f0c264", "#4f7f72", "#34556e", "#7a4a6d", "#e8d3ae", "#8f3a44", "#6fa0a0"]
        def shelf(x, y, w, h):
            p.box(x, y, w, h, "#3a2430"); at = x + 1
            while at < x + w - 6:
                t = e.random.uniform(6, 11.5); tall = h * e.random.uniform(.66, .95); c = books[e.random.integers(9)]
                if at + t > x + w: break
                if e.random.random() < .1 and at + 20 < x + w: p.round(at + 9, y + h - 9, 8, 9, "#f7efe0"); at += 20; continue
                p.box(at, y + h - tall, t - .8, tall, c)
                if t > 8: p.box(at, y + h - tall * .8, t - .8, 4.5, "#f0c264" if c != "#f0c264" else "#8f3a44")
                at += t
            p.box(x - 2, y + h, w + 4, 6, "#a86f4a")
        for k in range(8): shelf(4, 12 + k * 52, 88, 45); shelf(268, 12 + k * 52, 88, 45)
        for x in (92, 260): p.box(x, 0, 8, 440, "#8a5640")
        p.arch(104, 26, 152, 300, "#a86f4a")
    glass = ((np.hypot(e.x - 180, e.y - 102) < 68) | ((np.abs(e.x - 180) < 68) & (e.y > 102))) & (e.y < 318)
    kept = e.image.copy(); e.fill(e.y >= 0, ["#26325c", "#4a4f86", "#a8789c", "#f0a98f"], e.y / 290 + .05 * e.noise(30, 8))
    with e.draw() as p:
        p.round(203, 78, 15, 15, "#fff1c9")
        for x, y in ((140, 82), (166, 60), (156, 128), (228, 138)): p.round(x, y, 2.8, 2.8, "#fff1c9")
        for x, w, h, c in ((108, 26, 70, "#34345c"), (134, 20, 98, "#453d68"), (154, 30, 58, "#2c3054"), (184, 22, 84, "#453d68"), (206, 26, 112, "#34345c"), (232, 22, 66, "#2c3054")):
            p.box(x, 318 - h, w, h, c); p.shape([(x - 2, 319 - h), (x + w / 2, 304 - h), (x + w + 2, 319 - h)], "#7a4a6d")
            for wy in np.arange(326 - h, 306, 17):
                for wx in (x + 4, x + w - 9.5): p.box(wx, wy, 5.5, 8, "#ffd36b" if e.random.random() < .6 else "#5b5f8c")
    e.image[~glass] = kept[~glass]
    with e.draw() as p:
        for x in (133, 178, 223): p.box(x - 2, 36 if x == 178 else 54, 4, 282, "#c98f63")
        for y in (102, 174, 246): p.box(112, y - 2, 136, 4, "#c98f63")
        p.box(100, 316, 160, 12, "#c98f63"); p.box(100, 328, 160, 112, "#8a5640"); p.box(110, 340, 66, 88, "#a86f4a"); p.box(184, 340, 66, 88, "#a86f4a")
        p.box(0, 434, 360, 12, "#8a5640")
    e.fill(e.y > 446, ["#7a4a3a", "#a56b4a", "#c48a5c"], .5 + .22 * e.noise(40, 3) + (np.floor((e.y - 446) / 26) % 2) * .22)
    with e.draw() as p:
        p.round(180, 566, 176, 62, "#7f2f3c"); p.round(180, 566, 156, 52, "#d98a3f"); p.round(180, 566, 144, 46, "#34556e"); 
        for k in range(14): a = k * 2 * np.pi / 14; p.round(180 + 120 * np.cos(a), 566 + 37 * np.sin(a), 8, 5, "#e8d3ae")
        p.round(180, 566, 80, 25, "#7f2f3c")
        p.shape([(66, 402), (86, 374), (190, 374), (208, 402), (214, 560), (58, 560)], "#4f7f72"); p.shape([(84, 390), (94, 384), (180, 384), (190, 390), (188, 486), (86, 486)], "#6fa090")
        for y in (412, 444): 
            for x in (112, 137, 162): p.round(x, y, 3.6, 3.6, "#34556e")
        p.shape([(44, 462), (74, 452), (80, 562), (50, 566)], "#34665f"); p.shape([(196, 452), (228, 462), (222, 566), (194, 562)], "#34665f"); p.round(59, 458, 18, 11, "#6fa090"); p.round(213, 458, 18, 11, "#6fa090")
        p.shape([(80, 494), (194, 494), (200, 524), (74, 524)], "#7fb09c"); p.box(74, 524, 126, 30, "#4f7f72"); p.box(62, 560, 10, 18, "#5b3a3f"); p.box(202, 560, 10, 18, "#5b3a3f")
        p.shape([(150, 420), (186, 428), (178, 484), (140, 474)], "#f0c264"); p.shape([(157, 430), (178, 435), (172, 462), (150, 456)], "#d98a3f")
        p.round(116, 498, 29, 15, "#e8a45a"); p.round(90, 490, 12, 11, "#e8a45a"); p.shape([(80, 484), (81, 470), (90, 480)], "#e8a45a"); p.shape([(91, 480), (99, 470), (101, 485)], "#e8a45a"); p.stroke([(140, 506), (120, 514), (96, 510)], 7, "#c9743c"); p.stroke([(112, 484), (109, 494)], 3.4, "#c9743c"); p.stroke([(122, 484), (121, 494)], 3.4, "#c9743c")
        p.box(268, 480, 6, 94, "#5b3a3f"); p.round(271, 482, 42, 11, "#e8d3ae"); p.round(271, 576, 20, 6, "#5b3a3f")
        p.shape([(240, 474), (274, 466), (274, 473), (240, 481)], "#34556e"); p.box(284, 456, 17, 20, "#b5453a"); p.stroke([(301, 460), (307, 466), (301, 472)], 3, "#b5453a"); p.stroke([(290, 450), (294, 440), (289, 430)], 3, "#e8d3ae")
        p.box(329, 380, 5, 210, "#3a2430"); p.round(331, 592, 20, 6, "#3a2430"); p.shape([(302, 384), (314, 344), (348, 344), (360, 384)], "#ffd98a"); p.shape([(340, 344), (348, 344), (360, 384), (348, 384)], "#f0b05a")
        p.shape([(8, 520), (52, 520), (46, 566), (14, 566)], "#d1795a"); 
        for k in range(9): a = -2.9 + k * .33; q = np.array([30 + 44 * np.cos(a), 512 + 70 * np.sin(a)]); m = np.array([30, 520]); n = np.array([-np.sin(a), np.cos(a)]) * 8; p.shape([tuple(m), tuple((m + q) / 2 + n), tuple(q), tuple((m + q) / 2 - n)], ["#3f7a52", "#6fa85c", "#2f5f4c"][k % 3])


def tulips(e):
    e.fill(e.y >= 0, ["#6fb3dc", "#b5dcea", "#fbeccf"], e.y / 290)
    clouds = e.noise(44, 15) - ((e.y - 110) / 110) ** 2
    e.fill((clouds > .25) & (e.y < 270), ["#c9d9e6", "#f3efe9", "#ffffff"], (clouds - .25) / 1.2)
    e.fill(e.below(e.line(292, rough=5, soft=4)), ["#4f7f5c", "#7fa56a"], .5 + .3 * e.noise(12, 5))
    with e.draw() as p:
        def mill(x, y, s, turn):
            p.shape([(x - 32 * s, y), (x + 32 * s, y), (x + 19 * s, y - 104 * s), (x - 19 * s, y - 104 * s)], "#a8604a"); p.shape([(x + 8 * s, y), (x + 32 * s, y), (x + 19 * s, y - 104 * s), (x + 5 * s, y - 104 * s)], "#7a4240")
            p.box(x - 40 * s, y - 44 * s, 80 * s, 6 * s, "#fff3dc"); p.shape([(x - 23 * s, y - 103 * s), (x - 15 * s, y - 130 * s), (x + 13 * s, y - 130 * s), (x + 23 * s, y - 103 * s)], "#34455e"); p.arch(x - 8 * s, y - 28 * s, 15 * s, 28 * s, "#3f7a72")
            for wy in (72, 92): p.box(x - 5 * s, y - wy * s, 10 * s, 12 * s, "#fff3dc")
            c = np.array([x, y - 114 * s])
            for k in range(4):
                a = turn + k * np.pi / 2; d = np.array([np.cos(a), np.sin(a)]); n = np.array([-d[1], d[0]]); f = lambda u, v: tuple(c + d * u * s + n * v * s)
                p.shape([f(20, 1), f(94, 1), f(94, 20), f(20, 20)], "#fff3dc")
                for q in range(4): p.shape([f(23 + q * 18, 4), f(37 + q * 18, 4), f(37 + q * 18, 17), f(23 + q * 18, 17)], "#e08a5a")
                p.stroke([tuple(c), f(97, 0)], 4.4 * s, "#5b3a3c")
            p.round(*c, 6 * s, 6 * s, "#f0c264")
        mill(70, 312, .62, .9); mill(258, 336, 1.22, .42)
        for x, w, c in ((118, 34, "#d9795a"), (150, 27, "#f0d3a0")): p.box(x, 290, w, 24, c); p.shape([(x - 4, 292), (x + 6, 274), (x + w - 6, 274), (x + w + 4, 292)], "#8f3f44"); p.box(x + 7, 296, 7, 9, "#34455e"); p.box(x + w - 13, 296, 7, 9, "#34455e")
    e.fill(e.below(e.line(318, [(258, -14, 130)], 1.5)) , ["#5f955c", "#92b565", "#c6cf7f"], .5 + .28 * e.noise(20, 4))
    centre = 66 + (e.y - 330) * .1; half = 14 + (e.y - 330) * .16
    water = (e.y > 330) & (np.abs(e.x - centre) < half); e.fill(water, ["#8fc6d8", "#5f9fbf", "#dfeff0"], .5 + .3 * e.noise(18, 3))
    lane = (e.x - 150) / np.maximum(e.y - 296, 1); field = (e.y > 344) & (e.x > centre + half + 8)
    row = np.floor(lane * 4.2).astype(int); inside = (lane * 4.2) % 1
    tones = [["#a82f45", "#d9485a", "#f58a84"], ["#d98a2f", "#f7b83f", "#ffe08a"], ["#b04a8c", "#e07ab0", "#f9b9d2"], ["#d95f35", "#f58a4a", "#fcc08a"], ["#6d4a9a", "#9a78c4", "#cdb3e6"]]
    for k in range(5): e.fill(field & (row % 5 == k), tones[k], .5 + .3 * e.noise(6, 5))
    e.fill(field & (inside < .13), ["#3f7a4c", "#7fa85a"], .5 + .4 * e.noise(6, 6))
    left = (e.y > 340) & (e.x < centre - half - 6); e.fill(left, tones[1], .5 + .3 * e.noise(6, 5))
    with e.draw() as p:
        p.shape([(20, 420), (104, 412), (112, 420), (108, 428), (26, 434)], "#8a5640"); p.shape([(20, 420), (104, 412), (106, 418), (24, 426)], "#c98f63"); p.box(60, 398, 5, 18, "#34455e"); p.round(62, 394, 6, 6, "#f3cda4"); p.shape([(53, 391), (62, 380), (72, 391)], "#d9485a")
        for x, y, s, c in ((40, 566, 1.35, 0), (112, 600, 1.5, 2), (196, 582, 1.3, 1), (262, 604, 1.55, 0), (326, 578, 1.4, 4), (152, 622, 1.2, 3), (6, 612, 1.3, 2)):
            a, b, d = tones[c]; p.stroke([(x, y), (x + 2, 660)], 5, "#3f7a4c"); p.shape([(x + 1, y + 62), (x + 20 * s, y + 14), (x + 11 * s, y + 60)], "#7fa85a"); p.shape([(x + 1, y + 66), (x - 19 * s, y + 24), (x - 9 * s, y + 66)], "#5f955c")
            p.shape([(x - 13 * s, y - 22 * s), (x - 3 * s, y - 10 * s), (x, y + 14 * s), (x - 11 * s, y + 8 * s), (x - 15 * s, y - 6 * s)], a); p.shape([(x + 13 * s, y - 22 * s), (x + 3 * s, y - 10 * s), (x, y + 14 * s), (x + 11 * s, y + 8 * s), (x + 15 * s, y - 6 * s)], b); p.shape([(x, y - 27 * s), (x + 8 * s, y - 8 * s), (x, y + 14 * s), (x - 8 * s, y - 8 * s)], d)


def canyon(e):
    e.fill(e.y >= 0, ["#3a2f6b", "#8a4a86", "#e2708a", "#fba66f", "#ffdf9a"], e.y / 360 + .05 * e.noise(60, 6))
    clouds = e.noise(62, 6) + .5 * np.sin(e.y / 21); e.fill((clouds > 1.0) & (e.y < 290), ["#fbb08a", "#c9688c", "#5d3f7a"], (clouds - 1) / 1.2 + .3 - e.y / 1200)
    with e.draw() as p: p.round(150, 288, 56, 56, "#ffc37a"); p.round(150, 288, 36, 36, "#fff3cf")
    def mesa(parts, foot, stops, wide):
        x = e.x[0]; top = np.full(x.shape, 999.0)
        for a, b, y, lean in parts: top = np.minimum(top, y + np.maximum(np.maximum(a - x, x - b), 0) * lean)
        top += 2.4 * e.noise(6, 6)[0]; where = (e.y > top[None, :]) & (e.y < foot)
        band = .16 * np.sin((e.y + 2 * e.noise(30, 30)) / 8.5) + .16 * e.noise(5, 34); e.fill(where, stops, .48 + band - (e.x - 180) / 1100)
    mesa([(-20, 60, 268, 3), (205, 300, 250, 3.4), (330, 380, 284, 3)], 372, ["#7a4a86", "#b5688c", "#e8948c"], 4)
    mesa([(-20, 40, 214, 3.4), (252, 292, 190, 5), (300, 390, 226, 4.2)], 408, ["#6b2f4f", "#a8434a", "#d96f4a", "#f7a865"], 6)
    e.fill(e.y > 392 + 5 * np.sin(e.x / 40), ["#8f4350", "#c9674c", "#ea9a5f", "#fbcb86"], .5 + .26 * e.noise(34, 6) - (e.y - 420) / 1500)
    bend = 172 + 60 * np.sin((e.y - 392) / 50) * np.clip((e.y - 392) / 160, 0, 1); half = 5 + np.clip(e.y - 392, 0, None) * .19
    river = (e.y > 396) & (np.abs(e.x - bend) < half); e.fill((e.y > 396) & (np.abs(e.x - bend) < half + 5 + (e.y - 396) * .03), ["#6f9a5c", "#a9bd6a"], .5 + .35 * e.noise(9, 6)); e.fill(river, ["#f7b58a", "#7fa9c4", "#3f6d9c", "#34508a"], (e.y - 396) / 230 + .17 * e.noise(24, 3))
    with e.draw() as p:
        def cactus(x, y, s, c, l):
            w = 8 * s
            for side, up, out in ((-1, 34, 21), (1, 48, 20)):
                p.stroke([(x, y - up * s), (x + side * out * s, y - up * s)], w * 1.25, c); p.box(x + side * out * s - w * .62, y - up * s - 27 * s, w * 1.25, 27 * s + w * .6, c); p.round(x + side * out * s, y - up * s - 27 * s, w * .62, w * .62, c); p.box(x + side * out * s, y - up * s - 25 * s, w * .4, 25 * s, l)
            p.box(x - w, y - 88 * s, 2 * w, 90 * s, c); p.round(x, y - 88 * s, w, w, c); p.box(x + w * .2, y - 88 * s, w * .55, 88 * s, l); p.round(x, y - 98 * s, 5 * s, 4.4 * s, "#f07aa0")
        cactus(318, 470, .62, "#2f5a55", "#6f9a5c"); cactus(38, 452, .5, "#2f5a55", "#6f9a5c"); cactus(300, 612, 1.45, "#24504f", "#5f9560"); cactus(48, 590, 1.05, "#24504f", "#5f9560")
        for x, y, s in ((92, 622, 24), (350, 630, 26), (238, 628, 15), (346, 520, 13)): p.shape([(x - s, y + 10), (x - s * .7, y - s * .5), (x, y - s * .8), (x + s * .8, y - s * .3), (x + s, y + 10)], "#7a3a4c"); p.shape([(x - s * .1, y - s * .78), (x + s * .8, y - s * .3), (x + s, y + 10), (x + s * .1, y + 10)], "#d97f5a")
        for x, y in ((86, 148), (112, 134), (66, 126)): p.shape([(x, y), (x - 11, y - 7), (x - 19, y - 2), (x - 10, y - 2), (x, y + 5), (x + 10, y - 2), (x + 19, y - 2), (x + 11, y - 7)], "#3a2f4f")


SCENES = {
    "lake": (lake, 26, 290),
    "lavender": (lavender, 24, 250),
    "cove": (cove, 26, 300),
    "tram": (tram, 26, 280),
    "autumn": (autumn, 22, 260),
    "aurora": (aurora, 24, 240),
    "island": (island, 22, 230),
    "garden": (garden, 26, 300),
    "lighthouse": (lighthouse, 24, 260),
    "library": (library, 26, 300),
    "tulips": (tulips, 26, 290),
    "canyon": (canyon, 24, 220),
}


def paint(name, seed=7):
    easel = Easel(seed)
    SCENES[name][0](easel)
    return np.clip(easel.image, 0, 255)
