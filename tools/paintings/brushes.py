"""Brushes for the pictures painted with a box of flat colours. Picture units, like the easel."""
from contextlib import contextmanager

import numpy as np
from PIL import Image, ImageDraw
from scipy import ndimage

from easel import HEIGHT, SCALE, WIDTH, rgb


def curve(points, closed=False, steps=12):
    """A smooth line through [points]."""
    points = np.array(points, float)
    around = np.vstack([points[-1:], points, points[:2]]) if closed else np.vstack([points[:1], points, points[-1:]])
    t = np.linspace(0, 1, steps, endpoint=False)[:, None]
    bent = []
    for a, b, c, d in zip(around, around[1:], around[2:], around[3:]):
        bent.append(0.5 * (2 * b + (c - a) * t + (2 * a - 5 * b + 4 * c - d) * t ** 2 + (3 * b - a - 3 * c + d) * t ** 3))
    return np.vstack(bent if closed else [*bent, points[-1:]])


def between(a, b, t):
    return tuple(np.array(a, float) + (np.array(b, float) - np.array(a, float)) * t)


class Brush:
    """Paints flat shapes one over another. Nothing thinner than 5 units survives the cutting."""

    def __init__(self, seed, background):
        self.random = np.random.default_rng(seed)
        self.sheet = Image.new("RGB", (WIDTH * SCALE, HEIGHT * SCALE), background)
        self.ink = ImageDraw.Draw(self.sheet)

    @property
    def image(self):
        return np.asarray(self.sheet).astype(float)

    def set(self, pixels):
        self.sheet = Image.fromarray(pixels.astype("uint8"))
        self.ink = ImageDraw.Draw(self.sheet)

    def fill(self, where, colour):
        now = np.array(self.sheet)
        now[where] = rgb(colour)
        self.set(now)

    # Plain shapes

    def shape(self, points, colour):
        self.ink.polygon([(x * SCALE, y * SCALE) for x, y in points], fill=colour)

    def smooth(self, points, colour):
        self.shape(curve(points, closed=True), colour)

    def box(self, x, y, wide, high, colour):
        self.shape([(x, y), (x + wide, y), (x + wide, y + high), (x, y + high)], colour)

    def round(self, x, y, wide, high, colour):
        self.ink.ellipse([(x - wide) * SCALE, (y - high) * SCALE, (x + wide) * SCALE, (y + high) * SCALE], fill=colour)

    def arch(self, x, y, wide, high, colour):
        self.round(x + wide / 2, y + wide / 2, wide / 2, wide / 2, colour)
        self.box(x, y + wide / 2, wide, high - wide / 2, colour)

    def ribbon(self, points, widths, colour, bent=True):
        """A line that swells and thins: a branch, a path, a stem."""
        line = curve(points) if bent else np.array(points, float)
        wide = np.interp(np.linspace(0, 1, len(line)), np.linspace(0, 1, len(widths)), widths)[:, None] / 2
        way = np.gradient(line, axis=0)
        way /= np.maximum(np.linalg.norm(way, axis=1), 1e-6)[:, None]
        side = np.stack([-way[:, 1], way[:, 0]], -1)
        self.shape(np.vstack([line + side * wide, (line - side * wide)[::-1]]), colour)

    def land(self, points, colour, bent=True):
        """Everything below a line across the page."""
        line = curve(points) if bent else points
        self.shape([*line, (WIDTH + 20, HEIGHT + 20), (-20, HEIGHT + 20)], colour)

    def bands(self, colours, tops, sway=4, long=150):
        """Skies and lakes: one colour under another, each edge a slow wave."""
        x = np.linspace(-10, WIDTH + 10, 60)
        for colour, top in zip(colours, tops):
            at, turn = self.random.uniform(0, 6, 2)
            y = top + sway * (np.sin(x / long * 6.28 + at) + 0.5 * np.sin(x / long * 14 + turn))
            self.land(list(zip(x, y)), colour, bent=False)

    def lens(self, x, y, wide, high, colour, lean=0.0):
        """A ripple or a streak of cloud, pointed at both ends."""
        t = np.linspace(-1, 1, 24)
        fat = high * (1 - t ** 2) ** 0.8
        middle = y + lean * t * wide
        self.shape(np.vstack([np.stack([x + t * wide, middle - fat], -1),
                              np.stack([x + t * wide, middle + fat * 0.7], -1)[::-1]]), colour)

    def streak(self, x, top, bottom, wide, colour):
        """Falling water, thin where it starts and frayed where it lands."""
        t = np.linspace(0, 1, 30)
        fat = wide / 2 * np.minimum(1, np.sqrt(t * 5)) * (1 - np.clip((t - 0.8) * 5, 0, 1) ** 2 * 0.85) * (1 + 0.16 * np.sin(t * 9 + x))
        y = top + t * (bottom - top)
        self.shape([*zip(x - fat, y), *zip((x + fat)[::-1], y[::-1])], colour)

    def petal(self, x, y, angle, long, wide, colour, point=0.6, start=0.0):
        """A leaf or petal growing out from [x], [y]. [point] 0 is round-ended and 1 is sharp."""
        t = np.linspace(0, 1, 18)
        fat = wide / 2 * np.sin(np.pi * t ** (0.75 + 0.5 * (1 - point))) ** (0.55 + 0.45 * point)
        way, side = np.array([np.cos(angle), np.sin(angle)]), np.array([-np.sin(angle), np.cos(angle)])
        spine = np.array([x, y]) + way * (start + t * long)[:, None]
        self.shape(np.vstack([spine + side * fat[:, None], (spine - side * fat[:, None])[::-1]]), colour)

    # Keeping paint inside something

    def cover(self, *drawn):
        """Where the given strokes land, each a function that takes a brush."""
        other = Brush(0, "#000000")
        other.random = self.random
        for stroke in drawn:
            stroke(other)
        return np.asarray(other.sheet)[..., 0] > 127

    def where(self, *colours):
        """Where the picture already has one of [colours]."""
        now = np.asarray(self.sheet)
        return np.any([np.all(now == rgb(colour).astype("uint8"), -1) for colour in colours], 0)

    def y_between(self, top, bottom):
        rows = np.arange(HEIGHT * SCALE)[:, None] / SCALE
        return np.broadcast_to((rows >= top) & (rows < bottom), (HEIGHT * SCALE, WIDTH * SCALE))

    @contextmanager
    def within(self, mask):
        before = self.sheet.copy()
        yield self
        self.sheet = Image.composite(self.sheet, before, Image.fromarray(mask))
        self.ink = ImageDraw.Draw(self.sheet)

    def reflect(self, thing, shore, colours, squash=0.8, wave=2.6):
        """Lays what is at [thing] upside down below [shore], in the [colours] water gives it."""
        now = np.array(self.sheet)
        rows, columns = np.mgrid[int(shore * SCALE):now.shape[0], 0:now.shape[1]]
        depth = rows / SCALE - shore
        shift = np.minimum(depth / 9, 1) * wave * np.sin(depth / (3.2 + depth * 0.03))
        up = np.clip(((shore - depth / squash) * SCALE).astype(int), 0, now.shape[0] - 1)
        along = np.clip(columns + (shift * SCALE).astype(int), 0, now.shape[1] - 1)
        seen = np.where(depth / squash < shore, True, False) & thing[up, along]
        above = now[up, along]
        for real, wet in colours.items():
            now[rows[0, 0]:][seen & np.all(above == rgb(real).astype("uint8"), -1)] = rgb(wet)
        self.set(now)

    # Things that grow

    def puff(self, x, y, wide, high, colour, count=9):
        """A mass with a scalloped edge."""
        self.round(x, y, wide * 0.72, high * 0.72, colour)
        turn = self.random.uniform(0, 6)
        for k in range(count):
            a = turn + k * 2 * np.pi / count
            r = self.random.uniform(0.3, 0.42) * min(wide, high)
            self.round(x + np.cos(a) * (wide - r), y + np.sin(a) * (high - r), r, r, colour)

    def crown(self, x, y, wide, high, colours, lobes=6):
        """Leaves or blossom lit from the upper left, in rounded lobes, darkest underneath."""
        self.puff(x, y, wide, high, colours[0], count=int(7 + (wide + high) / 14))
        turn = np.arange(lobes) * 2.4 + self.random.uniform(0, 6)
        away = np.sqrt((np.arange(lobes) + 0.5) / lobes) * 0.66
        size = max(1.02 / np.sqrt(lobes), 0.24)
        for ox, oy in sorted(zip(np.cos(turn) * away, np.sin(turn) * away), key=lambda place: -place[1]):
            w, h = wide * size * self.random.uniform(0.9, 1.15), high * size * self.random.uniform(0.9, 1.1)
            tone = int(np.clip((0.75 - oy) / 1.5 * (len(colours) - 1), 0, len(colours) - 2)) + 1
            lx, ly = x + (ox - 0.05) * wide, y + (oy - 0.12) * high
            self.puff(lx, ly, w, h, colours[tone], count=7)
            if min(w, h) > 9:
                self.puff(lx - w * 0.22, ly - h * 0.26, w * 0.55, h * 0.48, colours[min(tone + 1, len(colours) - 1)], count=6)

    def maple(self, x, y, wide, high, colours, lobes=6):
        """Like a crown, with the ragged edge of small pointed leaves."""
        turn = np.arange(lobes) * 2.4 + self.random.uniform(0, 6)
        away = np.sqrt((np.arange(lobes) + 0.5) / lobes) * 0.7
        size = max(1.02 / np.sqrt(lobes), 0.25)
        self.ragged(x, y, wide, high, colours[0])
        for ox, oy in sorted(zip(np.cos(turn) * away, np.sin(turn) * away), key=lambda place: -place[1]):
            tone = int(np.clip((0.75 - oy) / 1.5 * (len(colours) - 1), 0, len(colours) - 2)) + 1
            lx, ly = x + (ox - 0.05) * wide, y + (oy - 0.12) * high
            w, h = wide * size * 1.05, high * size
            self.ragged(lx, ly, w, h, colours[tone])
            if min(w, h) > 9:
                self.ragged(lx - w * 0.2, ly - h * 0.25, w * 0.6, h * 0.5, colours[min(tone + 1, len(colours) - 1)])

    def ragged(self, x, y, wide, high, colour):
        spikes = max(8, int((wide + high) * 0.26))
        a = np.linspace(0, 2 * np.pi, spikes * 2, endpoint=False) + self.random.uniform(0, 1)
        r = np.where(np.arange(spikes * 2) % 2, 0.84, 1.02) + self.random.uniform(-0.07, 0.07, spikes * 2)
        self.shape(np.stack([x + np.cos(a) * r * wide, y + np.sin(a) * r * high], -1), colour)

    def cloud(self, x, y, wide, high, light, shade):
        """Heaped up, flat underneath, with its shaded side low on the right."""
        sky = self.cover(lambda b: b.box(x - wide * 1.2, y - high * 2, wide * 2.4, high * 2, "#ffffff"))
        with self.within(sky):
            self.box(x - wide * 0.8, y - high * 0.3, wide * 1.6, high * 0.3, shade)
            for colour, down, small in ((shade, 0, 1), (light, -high * 0.16, 0.84)):
                for ox, oy, r in ((-0.72, -0.12, 0.3), (-0.4, -0.38, 0.42), (0.02, -0.62, 0.5), (0.42, -0.34, 0.42), (0.75, -0.1, 0.28)):
                    self.round(x + (ox * small - (1 - small) * 0.35) * wide, y + oy * high + down, r * wide * 0.72 * small, r * high * 1.25 * small, colour)

    def cedar(self, x, y, tall, dark, light, half=0.2, layers=None):
        """A conifer with drooping boughs, its left side in the light."""
        layers = layers or max(3, int(tall / 17))
        left, right, lit = [], [], []
        for k in range(layers):
            low, up = y - tall * (0.06 + 0.86 * k / layers), y - tall * (0.06 + 0.86 * (k + 0.62) / layers)
            out, back = tall * half * (1 - k / layers) + 2.4, tall * half * (1 - (k + 0.8) / layers) * 0.62 + 1.6
            left += [(x - out, low + tall * 0.02), (x - back, up)]
            right += [(x + out, low + tall * 0.02), (x + back, up)]
            lit += [(x - out, low + tall * 0.02), (x - back, up)]
        self.box(x - max(tall * 0.025, 2.6), y - tall * 0.1, max(tall * 0.05, 5.2), tall * 0.1, dark)
        self.shape([*left, (x, y - tall), *right[::-1]], dark)
        inner = [(x - (x - a) * 0.12, b) for a, b in lit]
        self.shape([*lit, (x, y - tall), *inner[::-1]], light)

    def rock(self, x, y, wide, high, colours):
        """A boulder: a dark side, a lit top and a face between them."""
        dark, middle, lit = colours
        j = lambda: self.random.uniform(-0.08, 0.08)
        edge = [(-1, 0.9), (-0.96 + j(), 0.2 + j()), (-0.62 + j(), -0.55 + j()), (-0.1 + j(), -0.95), (0.42 + j(), -0.8 + j()), (0.86 + j(), -0.15 + j()), (1, 0.9)]
        at = lambda points: [(x + a * wide, y + b * high) for a, b in points]
        self.shape(at(edge), dark)
        self.shape(at([edge[0], edge[1], edge[2], edge[3], (0.12, -0.3), (0.2, 0.3), (0.05, 0.9)]), middle)
        self.shape(at([edge[2], edge[3], edge[4], (0.12, -0.3), (-0.4, -0.12)]), lit)

    def flower5(self, x, y, size, petals, middle):
        for k in range(5):
            a = k * 2 * np.pi / 5 - 1.57
            self.round(x + size * 0.62 * np.cos(a), y + size * 0.62 * np.sin(a), size * 0.5, size * 0.5, petals)
        self.round(x, y, max(size * 0.32, 2.8), max(size * 0.32, 2.8), middle)

    # Things that are built

    def stones(self, mask, size, colours, flat=0.7):
        """Fitted stones, no two alike side by side."""
        ys, xs = np.nonzero(mask[::4, ::4])
        x0, x1, y0, y1 = xs.min() * 4 / SCALE, xs.max() * 4 / SCALE, ys.min() * 4 / SCALE, ys.max() * 4 / SCALE
        seeds = []
        for row, y in enumerate(np.arange(y0, y1 + size, size * flat)):
            for x in np.arange(x0 - size, x1 + size, size):
                seeds.append((x + (row % 2) * size / 2 + self.random.uniform(-0.2, 0.2) * size,
                              y + self.random.uniform(-0.14, 0.14) * size * flat))
        seeds = np.array(seeds)
        py, px = np.nonzero(mask)
        near = np.concatenate([
            (((seeds[None, :, 0] - part[:, None, 0]) * flat) ** 2 + (seeds[None, :, 1] - part[:, None, 1]) ** 2).argmin(1)
            for part in np.array_split(np.stack([px, py], -1) / SCALE, max(1, len(px) // 20_000))])
        cells = np.full(mask.shape, -1)
        cells[py, px] = near
        beside = {}
        for a, b in ((cells[:, 1:], cells[:, :-1]), (cells[1:], cells[:-1])):
            apart = (a != b) & (a >= 0) & (b >= 0)
            for one, two in np.unique(np.stack([a[apart], b[apart]], -1), axis=0):
                beside.setdefault(one, set()).add(two)
                beside.setdefault(two, set()).add(one)
        chosen = {}
        now = np.array(self.sheet)
        table = np.zeros((len(seeds), 3), "uint8")
        for cell in np.unique(near):
            taken = {chosen.get(other) for other in beside.get(cell, ())}
            free = [k for k in range(len(colours)) if k not in taken] or list(range(len(colours)))
            chosen[cell] = free[self.random.integers(len(free))]
            table[cell] = rgb(colours[chosen[cell]])
        now[py, px] = table[near]
        self.set(now)

    def roof(self, x, y, half, tall, top, colours, lift=7, ribs=0, under=None, droop=4):
        """A tiled roof with swept corners. [y] is the eave in the middle; [top] half the ridge."""
        tile, shade, edge = colours
        def eave(s): return y - lift * abs(s) ** 3.2
        def slope(s):
            t = np.linspace(0, 1, 14)
            low, high = np.array([x + s * half, eave(s)]), np.array([x + s * top, y - tall])
            sag = np.sin(np.pi * t) * abs(s) * half * 0.1
            line = low + (high - low) * t[:, None]
            return np.stack([line[:, 0] - np.sign(s) * sag, line[:, 1] + sag * tall / half], -1)
        across = np.linspace(-1, 1, 30)
        low = [(x + s * half, eave(s)) for s in across]
        if under:
            self.shape([*low, (x + half * 0.8, y + droop + 2), (x - half * 0.8, y + droop + 2)], under)
        self.shape([*slope(-1), *slope(1)[::-1], *low[::-1]], tile)
        if ribs:
            marks = np.linspace(-1, 1, 2 * ribs + 2)[1:-1]
            for a, b in zip(marks[::2], marks[1::2]):
                inside = [(x + s * half, eave(s)) for s in np.linspace(b, a, 6)]
                self.shape([*slope(a), *slope(b)[::-1], *inside], shade)
        self.shape([*low, *[(a, b + droop) for a, b in low[::-1]]], edge)
