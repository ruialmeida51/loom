"""Big pictures of towns, for Quiet Colours. What is painted here is cut into 500 pieces or more."""
import numpy as np

from brushes import between, curve

RIBEIRA = {
    "sky1": "#5b86c4", "sky2": "#8fb0dc", "sky3": "#f3c1a4", "sky4": "#fbd9a0", "cloud": "#fff0dc", "cloudshade": "#e9a99a",
    "hill": "#7d7fae", "iron": "#4b4a6e", "ochre": "#eeb04c", "rose": "#d9706a", "cream": "#fbe7c6", "blue": "#7fb0cf",
    "white": "#fffaf0", "brick": "#b5523c", "tile": "#d9653f", "tileshade": "#9c3f34", "glass": "#33455f", "lit": "#ffd870",
    "frame": "#fff4dc", "green": "#3f7a63", "door": "#7a3b3a", "stone": "#b9a08e", "stoneshade": "#8a7272",
    "water1": "#2f6f96", "water2": "#4b91b2", "water3": "#f0a878", "wood": "#5b3532", "plank": "#a5673f", "sail": "#f6ead2",
}


def house(p, c, x, ground, wide, floors, wall, high=25):
    """A narrow river house: windows in rows, washing on a balcony and a tiled roof."""
    tall = floors * high + 6
    top = ground - tall
    p.box(x, top, wide, tall, c[wall])
    p.box(x + wide - 4.5, top, 4.5, tall, c["stoneshade"])
    p.shape([(x - 3, top + 3), (x + 4, top - 12), (x + wide - 4, top - 12), (x + wide + 3, top + 3)], c["tile"])
    p.box(x - 3, top + 1, wide + 6, 5, c["tileshade"])
    if p.random.random() < 0.5:
        p.box(x + wide * 0.62, top - 22, 8, 14, c["brick"]); p.box(x + wide * 0.62 - 2, top - 24, 12, 5, c["tileshade"])
    many = max(1, int((wide - 6) // 15))
    pitch = (wide - 5) / many
    for floor in range(floors):
        y = top + 9 + floor * high
        for k in range(many):
            wx = x + pitch * (k + 0.5) - 5
            p.box(wx - 1.8, y - 1.8, 13.6, 17.5, c["frame"])
            glass = "lit" if p.random.random() < 0.3 else "glass"
            p.box(wx, y, 10, 14, c[glass])
            if wall in ("cream", "white") and glass == "glass":
                p.box(wx, y, 5, 14, c["green"])
        if floor and p.random.random() < 0.3:
            p.box(x + 1, y + 15, wide - 6, 5, c["iron"])


def ribeira(p):
    """Houses climbing up from a river, the way they do in Porto."""
    c = RIBEIRA
    p.bands([c["sky1"], c["sky2"], c["sky3"], c["sky4"]], [-20, 58, 112, 158], sway=3, long=240)
    p.cloud(70, 88, 66, 26, c["cloud"], c["cloudshade"]); p.cloud(286, 62, 74, 30, c["cloud"], c["cloudshade"])
    p.cloud(196, 128, 48, 18, c["cloud"], c["cloudshade"])
    p.land([(-20, 226), (60, 196), (150, 214), (230, 188), (380, 214)], c["hill"])
    # The bridge: an arch of iron with a road across its top.
    outer = curve([(196, 372), (222, 286), (282, 236), (342, 246), (392, 296)])
    inner = curve([(214, 372), (238, 298), (284, 256), (338, 264), (386, 312)])
    p.shape([*outer, *inner[::-1]], c["iron"])
    for x in (226, 250, 274, 298, 322, 346):
        p.box(x, 224, 5.5, 44 + abs(x - 296) * 0.62, c["iron"])
    p.box(150, 214, 230, 9, c["iron"]); p.box(150, 221, 230, 5, c["stoneshade"])
    # A tower on the hill, then the rows of houses in front of each other.
    p.box(92, 132, 24, 96, c["cream"]); p.box(108, 132, 8, 96, c["stone"]); p.box(87, 160, 34, 6, c["stoneshade"]); p.box(87, 126, 34, 7, c["stoneshade"])
    p.arch(98, 140, 11, 18, c["glass"]); p.arch(98, 174, 11, 20, c["glass"])
    p.shape([(90, 127), (104, 94), (118, 127)], c["tile"]); p.shape([(104, 94), (118, 127), (108, 127)], c["tileshade"])
    walls = ["ochre", "white", "rose", "blue", "cream", "brick"]
    before = None
    for ground, left, right, floors in ((292, -6, 178, (2, 3)), (352, -14, 206, (2, 4)), (424, -8, 372, (3, 5))):
        x = left
        while x < right:
            wide = int(p.random.integers(24, 40))
            wall = [w for w in walls if w != before][p.random.integers(5)]
            before = wall
            many = int(p.random.integers(*floors))
            if ground == 424 and x > 200:
                many = min(many, 3)
            house(p, c, x, ground, wide, many, wall)
            x += wide
    # Doors and awnings along the quay.
    for k, x in enumerate(range(2, 360, 34)):
        p.box(x, 402, 26, 24, c["door"] if k % 3 else c["green"])
        p.shape([(x - 4, 408), (x, 398), (x + 26, 398), (x + 30, 408)], c["sail"] if k % 2 else c["rose"])
        p.box(x + 9, 411, 8, 15, c["lit"] if k % 2 else c["glass"])
    p.box(-5, 424, 370, 10, c["stone"])
    p.stones(p.cover(lambda b: b.box(-5, 433, 370, 27, "#ffffff")), 24, [c["stone"], c["stoneshade"], c["cloudshade"]])
    # The river, with the evening in it.
    p.bands([c["water2"], c["water1"]], [459, 566], sway=2.5, long=120)
    for k in range(34):
        y = 470 + k * 5.2
        p.lens(p.random.uniform(0, 360), y, p.random.uniform(20, 52), 3.4 + k * 0.05, c[("water3", "sky4", "water1", "water3", "sky2")[k % 5]])
    for x, y, s, way in ((104, 556, 1.0, 1), (268, 520, 0.72, -1)):
        boat(p, c, x, y, s, way)


def boat(p, c, x, y, s, way):
    """A flat river boat with barrels and one square sail."""
    at = lambda points: [(x + way * a * s, y + b * s) for a, b in points]
    p.shape(at([(-84, -22), (-60, 2), (52, 4), (92, -30), (70, 22), (-52, 22)]), c["wood"])
    p.shape(at([(-76, -12), (-60, 2), (52, 4), (84, -20), (78, -8), (54, 11), (-58, 10)]), c["plank"])
    p.shape(at([(-3, 2), (-2, -118), (4, -118), (4, 2)]), c["wood"])
    p.shape(at([(-40, -112), (44, -112), (52, -44), (0, -34), (-48, -44)]), c["sail"])
    p.shape(at([(6, -112), (44, -112), (52, -44), (22, -37)]), c["cloudshade"])
    p.shape(at([(-44, -118), (48, -118), (48, -111), (-44, -111)]), c["wood"])
    for k in range(4):
        bx, by = x + way * (-44 + k * 17) * s, y - 4 * s
        p.round(bx, by, 8.5 * s, 9 * s, c["brick"]); p.round(bx, by, 4.6 * s, 5 * s, c["ochre"])
    p.shape(at([(-72, -8), (-104, 24), (-98, 26), (-66, -4)]), c["plank"])


CANAL = {
    "sky1": "#181f4a", "sky2": "#25346c", "sky3": "#3f4f91", "moon": "#fff3c9", "halo": "#6673b4", "star": "#f8df9c",
    "hill": "#2b2f5e", "wall": "#e9e2e4", "wallshade": "#a8a3c4", "wood": "#3b2338", "woodlit": "#74434a", "tile": "#4c4d7c",
    "tileshade": "#30315a", "edge": "#7f80ae", "lit": "#ffc95c", "glow": "#fff0b4", "warm": "#ef8a45", "red": "#cf3f43",
    "stone": "#77759a", "stonelit": "#a19cba", "stoneshade": "#4b4a72", "water1": "#1f2f62", "water2": "#2f4a83", "water3": "#4a6ba3",
    "wetlit": "#e58f4a", "wetwall": "#7b86b8", "leaf1": "#1f4a50", "leaf2": "#35705f", "leaf3": "#6ba072", "boat": "#5a3038",
}


def canal(p):
    """Old storehouses along a canal, with the lamps lit."""
    c = CANAL
    p.bands([c["sky1"], c["sky2"], c["sky3"]], [-20, 86, 168], sway=4, long=220)
    p.round(262, 84, 44, 44, c["halo"]); p.round(262, 84, 30, 30, c["moon"]); p.round(253, 78, 6, 5, c["star"]); p.round(270, 94, 8, 6, c["star"])
    for x, y, r in ((44, 44, 3), (120, 30, 3.4), (170, 70, 3), (88, 96, 3), (330, 38, 3.2), (206, 26, 3), (340, 130, 3), (28, 118, 3.2)):
        p.shape([(x, y - r * 1.7), (x + r * .7, y - r * .5), (x + r * 1.7, y), (x + r * .7, y + r * .5), (x, y + r * 1.7), (x - r * .7, y + r * .5), (x - r * 1.7, y), (x - r * .7, y - r * .5)], c["star"])
    p.land([(-20, 214), (70, 176), (150, 206), (240, 172), (380, 200)], c["hill"])
    for x, y, w, high, tall, kind in ((58, 246, 60, 136, 40, 0), (296, 238, 72, 144, 46, 0), (178, 262, 66, 120, 36, 1)):
        storehouse(p, c, x, y, w, high, tall, kind)
    # The quay, its stones, and the lamps along it.
    p.box(-5, 382, 370, 9, c["stonelit"])
    p.stones(p.cover(lambda b: b.box(-5, 390, 370, 40, "#ffffff")), 25, [c["stone"], c["stoneshade"], c["edge"]])
    for x in (24, 116, 236, 344):
        p.box(x - 3, 336, 6, 48, c["wood"]); p.shape([(x - 13, 338), (x, 326), (x + 13, 338)], c["tileshade"])
        p.box(x - 8, 338, 16, 18, c["lit"]); p.box(x - 3, 338, 6, 18, c["glow"]); p.box(x - 10, 355, 20, 5, c["wood"])
    # Water, first plain and then full of windows.
    p.bands([c["water2"], c["water1"], c["water2"], c["water1"]], [429, 470, 528, 590], sway=2, long=140)
    for x, wide in ((24, 15), (58, 26), (116, 15), (178, 34), (236, 15), (296, 32), (344, 14)):
        for k in range(13):
            y = 438 + k * 15 + p.random.uniform(-2, 2)
            tone = ("glow", "lit", "wetlit", "warm")[min(k // 3, 3)] if wide == 15 or k % 3 else "wetwall"
            p.lens(x + p.random.uniform(-6, 6), y, wide * p.random.uniform(.6, 1.05), 3.6, c[tone])
    for k in range(16):
        p.lens(p.random.uniform(0, 360), 446 + k * 12, p.random.uniform(26, 48), 3.4, c["water3"])
    # The bridge, low and round, with people's lanterns on it.
    arch = lambda up, half, y=478: [(180 + s * half, y - up * (1 - s * s)) for s in np.linspace(-1, 1, 24)]
    p.shape([*arch(66, 196, 500), (376, 540), (-16, 540)], c["stone"])
    p.stones(p.cover(lambda b: b.shape([*arch(60, 196, 506), (376, 546), (-16, 546)], "#ffffff")), 27, [c["stone"], c["stoneshade"], c["edge"], c["tile"]])
    p.shape([*arch(70, 92, 546), (272, 548), (88, 548)], c["water1"])
    for k in range(5):
        p.lens(180 + (k % 2) * 16 - 8, 500 + k * 10, 46 - k * 3, 3.6, c["wetlit" if k % 2 else "water3"])
    p.shape([*arch(66, 196, 496), *arch(66, 196, 505)[::-1]], c["stonelit"])
    p.shape([*arch(66, 196, 472), *arch(66, 196, 479)[::-1]], c["red"])
    for s in np.linspace(-.92, .92, 11):
        x, y = 180 + s * 196, 472 - 66 * (1 - s * s)
        p.box(x - 3.2, y - 6, 6.4, 32, c["red"]); p.round(x, y - 7, 4.4, 4.4, c["lit"])
    # A boat with its own lamp, and willow leaves over everything.
    p.shape([(66, 582), (82, 602), (190, 604), (222, 574), (206, 616), (188, 624), (88, 624), (72, 606)], c["boat"])
    p.shape([(66, 582), (82, 602), (190, 604), (222, 574), (214, 594), (192, 611), (84, 610)], c["woodlit"])
    p.shape([(112, 602), (118, 572), (172, 572), (180, 602)], c["wood"]); p.shape([(106, 574), (120, 560), (170, 560), (186, 574)], c["tile"])
    p.box(126, 578, 14, 18, c["lit"]); p.box(150, 578, 14, 18, c["glow"]); p.box(203, 548, 5.4, 34, c["wood"]); p.round(205.5, 552, 8, 10, c["warm"]); p.round(205.5, 552, 4, 5.4, c["glow"])
    for x, long in ((4, 250), (22, 190), (40, 226), (62, 150), (84, 186), (108, 112), (132, 136), (156, 74), (352, 212), (334, 150), (314, 106)):
        end = (x + p.random.uniform(-6, 14), long)
        p.ribbon([(x, -10), between((x, -10), end, .5), end], [5, 4.4], c["leaf1"])
        for k, y in enumerate(np.arange(4, long, 14)):
            for way in (-1, 1):
                p.petal(x + (end[0] - x) * y / long, y, 1.57 + way * .62, 19, 8, c[("leaf2", "leaf3", "leaf1")[(k + (way > 0)) % 3]], point=.8)


def storehouse(p, c, x, y, w, high, tall, kind):
    foot = y + high
    p.box(x - w, y, 2 * w, high, c["wall"]); p.box(x + w * .8, y, w * .2, high, c["wallshade"])
    # Dark boards with white joints below, small barred windows above.
    p.box(x - w, foot - 48, 2 * w, 48, c["wood"])
    for k in range(int(2 * w // 16)):
        p.box(x - w + 3 + k * 16, foot - 45, 10, 45, c["woodlit" if k % 2 else "tileshade"])
    many = 3 if w > 64 else 2
    for k in range(many):
        wx = x - w + (k + .5) * 2 * w / many
        p.box(wx - 14, y + 18, 28, 27, c["wood"])
        for bar in range(3):
            p.box(wx - 11.4 + bar * 8, y + 21, 6.2, 21, c["lit" if (bar + k) % 3 else "glow"])
        p.shape([(wx - 18, y + 19), (wx - 12, y + 11), (wx + 12, y + 11), (wx + 18, y + 19)], c["tile"])
    p.box(x - 17, foot - 52, 34, 52, c["wood"]); p.box(x - 13, foot - 48, 12, 48, c["lit"]); p.box(x + 1, foot - 48, 12, 48, c["warm"])
    if kind:
        for k in range(4):
            p.shape([(x - 20 + k * 10, foot - 54), (x - 11 + k * 10, foot - 54), (x - 11 + k * 10, foot - 30), (x - 15.5 + k * 10, foot - 34), (x - 20 + k * 10, foot - 30)], c["red"])
    for s in (-1, 1):
        p.round(x + s * (w - 14), foot - 62, 8, 11, c["warm"]); p.round(x + s * (w - 14), foot - 62, 4, 6, c["glow"])
    p.shape([(x - w - 6, foot - 80), (x - w + 4, foot - 92), (x + w - 4, foot - 92), (x + w + 6, foot - 80)], c["tileshade"])
    p.roof(x, y + 3, w + 13, tall, w * .62, (c["tile"], c["tileshade"], c["edge"]), lift=6, ribs=5, under=c["wood"], droop=5)
    p.box(x - w * .66, y - tall, w * 1.32, 7, c["edge"])


STREET = {
    "sky1": "#f7b98a", "sky2": "#fbd3a0", "sky3": "#fdebc4", "sun": "#fff6d8", "hill1": "#b993ab", "hill2": "#8d7198",
    "tower": "#5a4468", "towerlit": "#8a5f7c", "wall": "#f1dcbc", "wallshade": "#c79f8a", "wood": "#4a2b2e", "woodlit": "#8a5140", "slat": "#b57850",
    "tile": "#66708e", "tileshade": "#454c6c", "edge": "#98a0b4", "lit": "#ffd374", "red": "#c8443a", "redlit": "#ee7650", "stone": "#c0ab9d",
    "stoneshade": "#94807f", "stonelit": "#e0cfba", "leaf1": "#8e2f34", "leaf2": "#c94832", "leaf3": "#ec7c36", "leaf4": "#f9b34c", "green": "#50705a", "blue": "#3f6494",
}


def street(p):
    """Steps up a street of wooden shops, with a pagoda where it ends."""
    c = STREET
    p.bands([c["sky1"], c["sky2"], c["sky3"]], [-20, 92, 176], sway=3, long=260)
    p.round(206, 190, 46, 46, c["sun"])
    p.land([(-20, 266), (90, 226), (180, 250), (270, 216), (380, 256)], c["hill1"]); p.land([(-20, 296), (120, 262), (200, 284), (380, 262)], c["hill2"])
    x = 180
    for k, (eave, half) in enumerate(((286, 46), (248, 41), (212, 36), (178, 31), (146, 27))):
        p.box(x - half * .56, eave - 2, half * 1.12, 40 - k * 1.5, c["tower"]); p.box(x - half * .22, eave + 5, half * .44, 16, c["lit"])
        p.roof(x, eave, half, 17, half * .5, (c["towerlit"], c["tower"], c["tower"]), lift=6, under=c["tower"], droop=4)
    p.box(x - 3, 88, 6, 44, c["tower"]); p.round(x, 88, 4.4, 5, c["towerlit"])
    for k in range(3):
        p.round(x, 100 + k * 10, 8, 3.4, c["towerlit"])
    # The ground runs to a point behind the tower. Depth 0 is the nearest.
    van = np.array([180, 300.0])
    def at(side, depth, low):
        """A place on the wall of one side, [low] from the ground up in near sizes."""
        near = 1 / (1 + depth * 1.5)
        return (van[0] + side * 214 * near, van[1] + (372 - low) * near)
    def quad(side, a, b, low, high, colour, out=0):
        push = lambda place, d: (place[0] - side * out / (1 + d * 1.5), place[1])
        p.shape([push(at(side, a, low), a), push(at(side, b, low), b), push(at(side, b, high), b), push(at(side, a, high), a)], colour)
    p.shape([at(-1, 0, 0), at(-1, 3.4, 0), at(1, 3.4, 0), at(1, 0, 0)], c["stone"])
    ends = [0, .34, .74, 1.24, 1.86, 2.6, 3.4]
    for side in (-1, 1):
        for k in reversed(range(6)):
            a, b = ends[k] + .015, ends[k + 1]
            shop(p, c, quad, at, side, a, b, k + (side > 0))
    # Steps, each lit on top.
    for k in range(15):
        d = 3.1 * (1 - k / 15) ** 1.7
        near = 1 / (1 + d * 1.5)
        y, half, tall = van[1] + 372 * near, 142 * near, 40 * near * .62
        p.shape([(180 - half, y - tall), (180 + half, y - tall), (180 + half * 1.06, y), (180 - half * 1.06, y)], c["stoneshade"])
        p.shape([(180 - half, y - tall), (180 + half, y - tall), (180 + half * 1.03, y - tall * .45), (180 - half * 1.03, y - tall * .45)], c["stonelit"])
        if k > 6:
            for s in (-.36, .31):
                p.shape([(180 + half * s, y - tall * .45), (180 + half * s + 5.4, y - tall * .45), (180 + half * s + 5.6, y), (180 + half * s, y)], c["stone"])
    # Leaves over the street, and some that have come down.
    for x, y, w, h in ((-4, 40, 74, 54), (58, 12, 60, 34), (28, 96, 44, 34), (352, 22, 66, 46), (312, 6, 46, 26), (352, 92, 40, 36)):
        p.maple(x, y, w, h, [c["leaf1"], c["leaf2"], c["leaf3"], c["leaf4"]], 9)
    for k in range(26):
        y = 430 + k * 8
        x = 180 + p.random.uniform(-1, 1) * (40 + k * 4.4)
        p.petal(x, y, p.random.uniform(0, 6.28), 11 + k * .12, 8, c[("leaf2", "leaf3", "leaf4")[k % 3]], point=.8)


def shop(p, c, quad, at, side, a, b, kind):
    mid = lambda t: a + (b - a) * t
    quad(side, a, b, 0, 372, c["wood"]); quad(side, a, b, 204, 330, c["wall"] if kind % 2 else c["woodlit"])
    # Upstairs: slats before a lit room.
    for k in range(4):
        quad(side, mid(.12 + k * .2), mid(.24 + k * .2), 222, 296, c["lit" if (k + kind) % 3 == 0 else "slat"])
    quad(side, a, b, 204, 216, c["wood"])
    # Downstairs: an open front with a curtain over it.
    quad(side, mid(.08), mid(.92), 12, 150, c["lit" if kind % 3 else "wallshade"])
    for k in range(5):
        quad(side, mid(.08 + k * .17), mid(.22 + k * .17), 100, 152, c[("blue", "red", "green")[kind % 3]])
    for k in range(3):
        quad(side, mid(.1 + k * .3), mid(.3 + k * .3), 12, 44 + 12 * ((k + kind) % 2), c[("slat", "redlit", "leaf4", "woodlit")[(k + kind) % 4]])
    quad(side, mid(.44), mid(.5), 12, 150, c["wood"])
    # Two roofs, the lower one leaning out over the street.
    for low, high, out in ((168, 206, 34), (322, 372, 40)):
        near, far = [np.array(at(side, d, low)) for d in (a - .01, b)], None
        lean = lambda d, l, o: (at(side, d, l)[0] - side * o / (1 + d * 1.5), at(side, d, l)[1])
        p.shape([lean(a - .01, low, out), lean(b, low, out), lean(b, high, 0), lean(a - .01, high, 0)], c["tile"])
        for k in range(4):
            t, u = mid(.06 + k * .24), mid(.17 + k * .24)
            p.shape([lean(t, low, out), lean(u, low, out), lean(u, high, 0), lean(t, high, 0)], c["tileshade"])
        p.shape([lean(a - .01, low - 9, out), lean(b, low - 9, out), lean(b, low + 2, out), lean(a - .01, low + 2, out)], c["edge"])
    place = at(side, mid(.5), 142)
    near = 1 / (1 + mid(.5) * 1.5)
    x, y = place[0] - side * 30 * near, place[1]
    p.round(x, y, 14 * near + 1, 20 * near + 1, c["red"]); p.round(x - 3 * near, y, 6 * near + .6, 15 * near, c["redlit"])
    p.box(x - 8 * near, y - 23 * near, 16 * near, 5 * near + 1, c["wood"]); p.box(x - 8 * near, y + 18 * near, 16 * near, 5 * near + 1, c["wood"])


VIADUCT = {
    "sky1": "#79a9cf", "sky2": "#aecfdf", "sky3": "#f0e3c8", "cloud": "#fffaf0", "cloudshade": "#d5dce0", "far1": "#8ea3bf", "far2": "#6f83a8", "snow": "#f6f8fa",
    "dark": "#43303c", "leaf1": "#8b3432", "leaf2": "#c24c30", "leaf3": "#e67a35", "leaf4": "#f6ab42", "leaf5": "#fbd272", "pine1": "#254a46", "pine2": "#3f6e58", "pine3": "#7b9a62",
    "stone": "#b39c90", "stonelit": "#d8c4ac", "stoneshade": "#84707a", "engine": "#2f3344", "enginelit": "#5a627c", "red": "#a83236", "redlit": "#d35646", "gold": "#f0bd58", "glass": "#fff0b8",
    "water1": "#2d6d80", "water2": "#4f9aa3", "water3": "#93cbc6", "foam": "#eef7f0", "rock1": "#4f4a5c", "rock2": "#7e7684", "rock3": "#ada3a4",
}


def viaduct(p):
    """An old train over a valley in October."""
    c = VIADUCT
    p.bands([c["sky1"], c["sky2"], c["sky3"]], [-20, 74, 138], sway=3, long=280)
    p.cloud(300, 70, 70, 26, c["cloud"], c["cloudshade"]); p.cloud(48, 56, 54, 20, c["cloud"], c["cloudshade"])
    peaks = [(-20, 196), (34, 126), (66, 152), (122, 82), (176, 148), (222, 108), (276, 160), (322, 122), (380, 176)]
    p.shape([*peaks, (380, 300), (-20, 300)], c["far1"])
    for (x, y), wide, deep in (((34, 126), 24, 34), ((122, 82), 40, 50), ((222, 108), 32, 38), ((322, 122), 28, 32)):
        p.shape([(x, y - 1), (x + wide * .8, y + deep * .84), (x + wide * .42, y + deep * .62), (x + wide * .2, y + deep), (x - wide * .1, y + deep * .6), (x - wide * .36, y + deep * .95), (x - wide * .8, y + deep * 1.0)], c["snow"])
        p.shape([(x, y), (x + wide * 1.5, y + 90), (x + wide * .5, y + 100), (x + wide * .22, y + 50)], c["far2"])
    # Woods behind, in every colour a wood has.
    warm = [c["leaf1"], c["leaf2"], c["leaf3"], c["leaf4"], c["leaf5"]]
    cool = [c["pine1"], c["pine2"], c["pine3"]]
    def woods(rows, sizes, pines=.25):
        for y in rows:
            for x in np.arange(-10, 384, sizes * 1.25):
                at = x + p.random.uniform(-8, 8), y + p.random.uniform(-9, 9)
                if p.random.random() < pines:
                    p.cedar(at[0], at[1] + sizes, sizes * 2.9, c["pine1"], c["pine2"], half=.24)
                else:
                    k = int(p.random.integers(0, 3))
                    p.crown(*at, sizes * .8, sizes * .74, warm[k:k + 3] if p.random.random() < .84 else cool, 4)
    p.land([(-20, 222), (90, 200), (200, 226), (300, 196), (380, 214)], c["leaf1"])
    woods((222, 246, 272, 300), 19)
    woods((338, 376), 26)
    # The valley floor and its river.
    p.land([(-20, 420), (120, 410), (240, 416), (380, 404)], c["pine2"])
    left, right = curve([(196, 410), (170, 452), (206, 500), (120, 560), (60, 650)]), curve([(226, 410), (222, 452), (276, 500), (262, 560), (300, 650)])
    p.shape([*left, *right[::-1]], c["water2"])
    with p.within(p.where(c["water2"])):
        for k in range(38):
            y = 420 + k * 6
            p.lens(190 + p.random.uniform(-80, 80), y, 12 + k * .8, 3 + k * .06, c[("water1", "water3", "foam", "water1", "water3")[k % 5]], lean=p.random.uniform(-.1, .1))
    # Stone arches, tallest where the valley is deepest.
    deck = 268
    p.box(-10, deck, 380, 14, c["stonelit"]); p.box(-10, deck + 12, 380, 7, c["stoneshade"])
    piers = [-4, 70, 144, 218, 292, 366]
    feet = [372, 432, 462, 468, 436, 380]
    body = p.cover(lambda b: [b.box(-10, deck + 18, 380, 48, "#ffffff"), *[b.shape([(x - 12, deck + 40), (x + 12, deck + 40), (x + 15, foot), (x - 15, foot)], "#ffffff") for x, foot in zip(piers, feet)]])
    holes = p.cover(lambda b: [b.shape([(x + 12, 480), (x + 12, deck + 62), *[(x + 37 - 25 * np.cos(t), deck + 62 - 34 * np.sin(t)) for t in np.linspace(0, np.pi, 20)], (x + 62, 480)], "#ffffff") for x in piers[:-1]])
    keep = body & ~holes
    p.fill(keep, c["stone"])
    p.stones(keep, 23, [c["stone"], c["stoneshade"], c["stonelit"], c["rock2"]])
    for x in piers[:-1]:
        for t in np.linspace(.12, np.pi - .12, 9):
            a, b = t - .13, t + .13
            place = lambda r, u: (x + 37 - (25 + r) * np.cos(u), deck + 62 - (34 + r) * np.sin(u))
            p.shape([place(0, a), place(0, b), place(8.5, b), place(8.5, a)], c["stonelit"])
    train(p, c, deck)
    # Rocks and the nearest trees.
    for x, y, w, h in ((176, 470, 22, 15), (282, 516, 28, 19), (132, 552, 30, 20), (276, 580, 34, 24), (66, 604, 40, 28), (322, 628, 46, 30), (210, 536, 16, 10), (186, 616, 22, 14)):
        p.rock(x, y, w, h, (c["rock1"], c["rock2"], c["rock3"]))
    for x, y, s, k in ((20, 474, 40, 1), (72, 498, 30, 2), (-6, 536, 46, 0), (322, 470, 38, 2), (352, 520, 42, 0), (318, 556, 28, 1), (30, 584, 34, 2)):
        p.box(x - 4, y, 8, s * 1.4, c["dark"]); p.crown(x, y, s, s * .9, warm[k:k + 3], 8)
    p.cedar(100, 486, 92, c["pine1"], c["pine2"]); p.cedar(340, 470, 78, c["pine1"], c["pine3"]); p.cedar(278, 470, 60, c["pine1"], c["pine2"])


def train(p, c, rail):
    # Smoke first, trailing back over the carriages.
    for x, y, r in ((66, 196, 15), (90, 180, 19), (122, 168, 23), (160, 162, 25), (202, 166, 24), (244, 176, 20), (284, 190, 15)):
        p.puff(x, y, r * 1.2, r * .8, c["cloudshade"], 7); p.puff(x - r * .2, y - r * .25, r * .9, r * .55, c["cloud"], 6)
    for x in (128, 206, 284):
        p.box(x, rail - 40, 72, 32, c["red"]); p.box(x, rail - 40, 72, 6, c["redlit"]); p.box(x - 2, rail - 46, 76, 7, c["enginelit"])
        for k in range(4):
            p.box(x + 6 + k * 16, rail - 30, 11, 12, c["glass"])
        p.box(x, rail - 14, 72, 5, c["gold"]); p.box(x - 6, rail - 14, 8, 6, c["engine"])
        for w in (14, 30, 50, 64):
            p.round(x + w, rail - 5, 6, 6, c["engine"]); p.round(x + w, rail - 5, 2.8, 2.8, c["enginelit"])
    p.box(94, rail - 36, 28, 26, c["engine"]); p.box(98, rail - 42, 20, 8, c["dark"])
    p.box(66, rail - 46, 26, 36, c["engine"]); p.box(62, rail - 52, 34, 7, c["red"]); p.box(71, rail - 40, 14, 13, c["glass"])
    p.box(20, rail - 36, 48, 22, c["enginelit"]); p.box(20, rail - 22, 48, 9, c["engine"]); p.round(20, rail - 25, 5, 12, c["gold"])
    p.box(26, rail - 54, 9, 19, c["engine"]); p.box(23, rail - 57, 15, 6, c["gold"]); p.round(48, rail - 37, 7, 7, c["gold"])
    p.shape([(12, rail - 14), (4, rail - 1), (22, rail - 1), (24, rail - 14)], c["red"])
    for x, r in ((32, 8), (50, 8), (69, 9), (86, 6), (102, 6), (114, 6)):
        p.round(x, rail - r + 1, r, r, c["red"]); p.round(x, rail - r + 1, r * .5, r * .5, c["gold"])


HARBOUR = {
    "sky1": "#f59f8c", "sky2": "#f9c39a", "sky3": "#fde2b2", "sun": "#fff4cc", "cloud": "#d9809a", "cloudlit": "#fbd0b8", "hill": "#8f7fae", "hill2": "#66659a",
    "white": "#fff6e6", "shade": "#c9b6c4", "roof": "#c9513f", "roofshade": "#8e3645", "teal": "#3c8b8d", "navy": "#2c4170", "mustard": "#eeb044", "pink": "#ec8f8b", "glass": "#fbe39a",
    "wood": "#6b4146", "plank": "#b77f5e", "planklit": "#dba97c", "rope": "#f3d9a4", "water1": "#2b5b86", "water2": "#467fa3", "water3": "#77a9bd", "gold": "#f8b978", "net": "#4d8f7a", "red": "#d8483c", "dark": "#33284a",
}


def harbour(p):
    """Fishing boats home for the evening."""
    c = HARBOUR
    p.bands([c["sky1"], c["sky2"], c["sky3"]], [-20, 70, 138], sway=3, long=240)
    p.round(92, 168, 34, 34, c["sun"])
    for x, y, w, h in ((60, 52, 74, 7), (250, 40, 90, 8), (320, 72, 60, 6), (180, 90, 60, 5), (20, 108, 50, 5), (290, 118, 74, 6)):
        p.lens(x, y, w, h, c["cloud"]); p.lens(x - 8, y - h * .55, w * .7, h * .55, c["cloudlit"])
    p.land([(-20, 206), (80, 190), (170, 150), (250, 122), (380, 142)], c["hill"]); p.land([(-20, 226), (120, 212), (230, 172), (380, 178)], c["hill2"])
    # The town around the bay.
    walls = ["white", "mustard", "pink", "teal", "white", "shade"]
    for row, (y, x0) in enumerate(((206, 196), (236, 130), (268, 50), (302, -8))):
        x = x0
        while x < 366:
            wide, tall = int(p.random.integers(26, 38)), int(p.random.integers(34, 50))
            wall = walls[(row * 2 + int(x) // 9) % 6]
            p.box(x, y - tall + 20, wide, tall + 10, c[wall]); p.box(x + wide - 5, y - tall + 20, 5, tall + 10, c["shade" if wall != "shade" else "hill"])
            p.shape([(x - 3, y - tall + 22), (x + wide / 2, y - tall + 6), (x + wide + 3, y - tall + 22)], c["roof"])
            p.shape([(x + wide / 2, y - tall + 6), (x + wide + 3, y - tall + 22), (x + wide * .6, y - tall + 22)], c["roofshade"])
            for k in range(2):
                p.box(x + 4 + k * (wide - 9) / 2, y - tall + 28, 7.4, 9.5, c["glass" if (k + row + int(x)) % 3 else "navy"])
            x += wide + 1
    # A lighthouse on the far wall.
    p.box(-8, 306, 150, 14, c["shade"]); p.shape([(18, 308), (24, 212), (44, 212), (50, 308)], c["white"])
    for k in range(3):
        y = 226 + k * 28
        p.shape([(23 - k * 1.6, y), (45 + k * 1.6, y), (46 + k * 1.9, y + 14), (22 - k * 1.9, y + 14)], c["red"])
    p.box(20, 206, 28, 7, c["dark"]); p.box(26, 190, 16, 16, c["glass"]); p.shape([(23, 191), (34, 178), (45, 191)], c["red"])
    p.box(-8, 318, 380, 14, c["shade"]); p.stones(p.cover(lambda b: b.box(-8, 324, 380, 20, "#ffffff")), 23, [c["shade"], c["hill"], c["hill2"]])
    p.bands([c["water3"], c["water2"], c["water1"]], [342, 400, 520], sway=3, long=130)
    for k in range(44):
        y = 350 + k * 6.6
        near = 92 + p.random.uniform(-34, 34) if k % 2 else p.random.uniform(0, 360)
        p.lens(near, y, p.random.uniform(18, 44), 3.4 + k * .05, c["gold" if k % 2 else ("water1", "water3", "sky2", "water2")[k // 2 % 4]])
    # The boats, from the farthest to the nearest.
    for x, y, s, way, hull, band in ((290, 392, .62, -1, "red", "white"), (120, 404, .66, 1, "teal", "mustard"), (236, 462, .9, 1, "mustard", "navy"), (84, 520, 1.14, 1, "navy", "red")):
        trawler(p, c, x, y, s, way, hull, band)
    # A wooden pier with what fishing leaves on it.
    p.shape([(214, 640), (246, 536), (380, 516), (380, 660), (210, 660)], c["plank"])
    for k in range(8):
        a = k / 8
        y0, y1 = 536 + a ** 1.3 * 120, 536 + (a + .07) ** 1.3 * 120
        p.shape([(246 - a * 32, y0), (380, y0 - 20 + a * 20), (380, y1 - 20 + a * 20), (246 - a * 32 - 2, y1)], c["planklit" if k % 2 else "wood"])
    for x, y in ((250, 530), (232, 588)):
        p.box(x - 7, y - 26, 14, 48, c["wood"]); p.round(x, y - 26, 8, 4.4, c["planklit"]); p.box(x - 9, y - 12, 18, 6, c["rope"])
    p.crown(328, 556, 40, 24, [c["navy"], c["net"], c["teal"]], 9)
    for k, (x, y) in enumerate(((300, 566), (318, 542), (342, 548), (354, 570), (326, 572))):
        p.round(x, y, 7.4, 7.4, c[("red", "mustard", "white")[k % 3]]); p.round(x - 1.4, y - 1.4, 3.2, 3.2, c["gold" if k % 3 else "pink"])
    p.box(268, 592, 58, 30, c["planklit"]); p.box(268, 602, 58, 5.4, c["wood"]); p.box(268, 616, 58, 6, c["wood"])
    for k in range(5):
        p.petal(272 + k * 9, 592, -.5, 24, 10, c[("water3", "shade", "water2")[k % 3]], point=.7)
    for x, y, s in ((206, 96, 1), (232, 118, .8), (296, 90, .9), (146, 124, .7)):
        p.shape([(x - 17 * s, y - 7 * s), (x - 7 * s, y - 9 * s), (x, y - 2 * s), (x + 7 * s, y - 9 * s), (x + 17 * s, y - 7 * s), (x + 7 * s, y - 3 * s), (x, y + 6 * s), (x - 7 * s, y - 3 * s)], c["white"])


def trawler(p, c, x, y, s, way, hull, band):
    at = lambda points: [(x + way * a * s, y + b * s) for a, b in points]
    box = lambda a, b, w, h, colour: p.shape(at([(a, b), (a + w, b), (a + w, b + h), (a, b + h)]), c[colour])
    p.lens(x, y + 30 * s, 84 * s, 7 * s, c["dark"])
    box(-50, -96, 5, 100, "wood"); box(22, -118, 6, 112, "wood")
    p.shape(at([(26, -114), (82, -26), (77, -24), (24, -106)]), c["rope"]); p.shape(at([(-48, -94), (22, -114), (22, -109), (-46, -88)]), c["rope"])
    p.shape(at([(-48, -86), (-78, -22), (-73, -20), (-45, -80)]), c["rope"])
    for k in range(5):
        a = at([(-40 + k * 13, -94 - k * 3.6), (-29 + k * 13, -97 - k * 3.6), (-34 + k * 13, -80 - k * 3.6)])
        p.shape(a, c[("red", "mustard", "white", "teal", "pink")[k]])
    box(-34, -56, 48, 50, "white"); box(6, -56, 8, 50, "shade"); box(-39, -62, 59, 8, band)
    for k in range(3):
        box(-29 + k * 13, -47, 9.4, 13, "glass" if k != 1 else "navy")
    box(-16, -28, 13, 24, "wood"); box(-28, -80, 11, 20, "red"); box(-30, -84, 15, 6, "dark")
    p.shape(at([(-84, -26), (-60, -8), (46, -8), (94, -36), (74, 30), (-66, 30)]), c[hull])
    p.shape(at([(-84, -26), (-60, -8), (46, -8), (94, -36), (90, -23), (48, 2), (-62, 2), (-81, -14)]), c[band])
    p.shape(at([(-70, 16), (80, 14), (74, 30), (-66, 30)]), c["dark"])
    for k in range(3):
        p.round(x + way * (-38 + k * 32) * s, y + 9 * s, 7.4 * s, 7.4 * s, c["rope"]); p.round(x + way * (-38 + k * 32) * s, y + 9 * s, 3.6 * s, 3.6 * s, c["dark"])


# (scene, its box, colours in all, pieces to stop at, what lies flat, what keeps one colour)
TOWNS = {
    "ribeira": (ribeira, RIBEIRA, 48, 900, ("sky1", "sky2", "sky3", "sky4", "water1", "water2", "water3"), ("glass", "lit", "frame", "iron")),
    "canal": (canal, CANAL, 48, 900, ("sky1", "sky2", "sky3", "water1", "water2", "water3"), ("glow", "star")),
    "street": (street, STREET, 48, 900, ("sky1", "sky2", "sky3"), ("sun",)),
    "viaduct": (viaduct, VIADUCT, 48, 900, ("sky1", "sky2", "sky3", "water1", "water2", "water3"), ("glass", "gold")),
    "harbour": (harbour, HARBOUR, 48, 900, ("sky1", "sky2", "sky3", "water1", "water2", "water3"), ("glass", "sun")),
}
