"""Turns the older drawings, which are paths in a text file, into pixel art.

A drawing is made small with flat colours first. Then every patch of colour gets its light from the
top left and its shade at the bottom right, and the outline takes some of the colour next to it."""
import math
import re

import numpy as np
from PIL import Image, ImageDraw

FINE = 8
INK = (0x2A, 0x1B, 0x2E)
TOKEN = re.compile(r'[MLHVQTCAZmlhvqtcaz]|-?\d*\.?\d+(?:e-?\d+)?')


def read(file):
    drawings, rows = {}, None
    for row in open(file):
        row = row.rstrip('\n')
        if row.startswith('@'):
            rows = drawings[row[1:]] = []
        elif row.strip():
            rows.append(row)
    return drawings


def colour(word):
    return tuple(int(word[i:i + 2], 16) for i in range(0, len(word), 2))


def shape(row):
    """What it is filled with, its line, how wide that is, and its path."""
    kind = row[0]
    if kind == 'f':
        _, fill, path = row.split(' ', 2)
        return colour(fill), None, 0, path
    if kind == 's':
        _, line, width, path = row.split(' ', 3)
        return None, colour(line), float(width), path
    _, fill, line, width, path = row.split(' ', 4)
    return colour(fill), colour(line), float(width), path


def arc(x0, y0, rx, ry, turn, large, sweep, x, y):
    if (x0, y0) == (x, y) or not rx or not ry:
        return [(x, y)]
    f = math.radians(turn)
    c, s = math.cos(f), math.sin(f)
    dx, dy = (x0 - x) / 2, (y0 - y) / 2
    a, b = c * dx + s * dy, -s * dx + c * dy
    over = (a / rx) ** 2 + (b / ry) ** 2
    if over > 1:
        rx, ry = rx * math.sqrt(over), ry * math.sqrt(over)
    under = rx ** 2 * b ** 2 + ry ** 2 * a ** 2
    k = math.sqrt(max(0, (rx ** 2 * ry ** 2 - under) / under)) * (-1 if large == sweep else 1)
    u, v = k * rx * b / ry, -k * ry * a / rx
    cx, cy = c * u - s * v + (x0 + x) / 2, s * u + c * v + (y0 + y) / 2
    start = math.atan2((b - v) / ry, (a - u) / rx)
    span = math.atan2((-b - v) / ry, (-a - u) / rx) - start
    if sweep and span < 0:
        span += 2 * math.pi
    if not sweep and span > 0:
        span -= 2 * math.pi
    out = []
    for i in range(1, 25):
        g = start + span * i / 24
        p, q = rx * math.cos(g), ry * math.sin(g)
        out.append((c * p - s * q + cx, s * p + c * q + cy))
    return out


def lines(path):
    """The path as lists of points, each with whether it is closed."""
    words = TOKEN.findall(path)
    out, now, at, bend, i, order = [], [], (0, 0), (0, 0), 0, None

    def take(n):
        nonlocal i
        got = [float(w) for w in words[i:i + n]]
        i += n
        return got

    while i < len(words):
        if words[i].isalpha():
            order = words[i]
            i += 1
        near, big = order.islower(), order.upper()
        ox, oy = at if near else (0, 0)
        if big == 'Z':
            if now:
                out.append((now, True))
                at = now[0]
            now = []
            continue
        if big == 'M':
            if now:
                out.append((now, False))
            x, y = take(2)
            at = (x + ox, y + oy)
            now = [at]
            order = 'l' if near else 'L'
            continue
        if not now:
            now = [at]
        if big == 'L':
            x, y = take(2)
            now.append((x + ox, y + oy))
        elif big == 'H':
            now.append((take(1)[0] + ox, at[1]))
        elif big == 'V':
            now.append((at[0], take(1)[0] + oy))
        elif big in 'QT':
            # A T goes on the way the curve before it came.
            if big == 'Q':
                a, b, x, y = take(4)
            else:
                a, b = 2 * at[0] - bend[0] - ox, 2 * at[1] - bend[1] - oy
                x, y = take(2)
            bend = (a + ox, b + oy)
            for k in range(1, 15):
                t = k / 14
                now.append(tuple((1 - t) ** 2 * p + 2 * t * (1 - t) * q + t * t * r for p, q, r in (
                    (at[0], a + ox, x + ox), (at[1], b + oy, y + oy))))
        elif big == 'C':
            a, b, c, d, x, y = take(6)
            for k in range(1, 19):
                t = k / 18
                now.append(tuple(
                    (1 - t) ** 3 * p + 3 * t * (1 - t) ** 2 * q + 3 * t * t * (1 - t) * r + t ** 3 * s
                    for p, q, r, s in ((at[0], a + ox, c + ox, x + ox), (at[1], b + oy, d + oy, y + oy))))
        elif big == 'A':
            rx, ry, turn, large, sweep, x, y = take(7)
            now += arc(*at, rx, ry, turn, bool(large), bool(sweep), x + ox, y + oy)
        at = now[-1]
    if now:
        out.append((now, False))
    return out


def flat(rows, size, span, thick=1.0, skip_clear=True):
    """A square of [size] pixels that shows [span] units across, each pixel with one plain colour."""
    k = size * FINE / span
    whole = size * FINE
    ids, colours = Image.new('L', (whole, whole), 0), [None]

    def number(c):
        if c not in colours:
            colours.append(c)
        return colours.index(c)

    draw = ImageDraw.Draw(ids)
    spot = lambda p: (p[0] * k + whole / 2, p[1] * k + whole / 2)
    for row in rows:
        fill, line, width, path = shape(row)
        parts = lines(path)
        if fill and not (skip_clear and len(fill) == 4 and fill[3] < 0x90):
            # What lies inside two parts of one shape is a hole.
            mask = np.zeros((whole, whole), bool)
            for points, _ in parts:
                if len(points) < 3:
                    continue
                one = Image.new('L', (whole, whole), 0)
                ImageDraw.Draw(one).polygon([spot(p) for p in points], fill=1)
                mask ^= np.array(one, bool)
            a = np.array(ids)
            a[mask] = number(fill[:3])
            ids = Image.fromarray(a)
            draw = ImageDraw.Draw(ids)
        if line and not (len(line) == 4 and line[3] < 0x90):
            r = max(width * k * thick, FINE * .95) / 2
            for points, closed in parts:
                points = [spot(p) for p in (points + points[:1] if closed else points)]
                for (ax, ay), (bx, by) in zip(points, points[1:]):
                    n = max(1, int(math.hypot(bx - ax, by - ay) / 2))
                    for j in range(n + 1):
                        x, y = ax + (bx - ax) * j / n, ay + (by - ay) * j / n
                        draw.ellipse([x - r, y - r, x + r, y + r], fill=number(line[:3]))
    a = np.array(ids).reshape(size, FINE, size, FINE).transpose(0, 2, 1, 3).reshape(size, size, -1)
    counts = np.stack([(a == n).sum(-1) for n in range(len(colours))])
    # Ink wins a little too easily where a drawing gets small, so it has to have more.
    for n, c in enumerate(colours):
        if c == INK:
            counts[n] = counts[n] * .86
    return counts.argmax(0), colours


def mix(a, b, t):
    return tuple(int(round(x + (y - x) * t)) for x, y in zip(a, b))


def lit(c):
    return mix(c, (255, 240, 200), .34)


def shaded(c):
    dark = tuple(x * .72 for x in c)
    return mix(dark, (70, 34, 96), .22)


def patches(ids):
    """Numbers every connected patch of one colour."""
    size = ids.shape[0]
    out, n = np.full(ids.shape, -1), 0
    for y in range(size):
        for x in range(size):
            if out[y, x] >= 0 or ids[y, x] == 0:
                continue
            stack = [(y, x)]
            out[y, x] = n
            while stack:
                v, u = stack.pop()
                for b, a in ((v + 1, u), (v - 1, u), (v, u + 1), (v, u - 1)):
                    if 0 <= b < size and 0 <= a < size and out[b, a] < 0 and ids[b, a] == ids[v, u]:
                        out[b, a] = n
                        stack.append((b, a))
            n += 1
    return out, n


def shade(ids, colours):
    size = ids.shape[0]
    out = np.zeros((size, size, 4), np.uint8)
    for n, c in enumerate(colours):
        if n:
            out[ids == n] = (*c, 255)
    numbers, count = patches(ids)
    for n in range(count):
        ys, xs = np.nonzero(numbers == n)
        c = colours[ids[ys[0], xs[0]]]
        if len(ys) < 14 or sum(c) < 170:
            continue
        # How far towards the light each pixel of the patch is, from 0 to 1.
        far = -(xs * .7 + ys * 1.0)
        t = (far - far.min()) / max(1e-6, far.max() - far.min())
        inside = lambda y, x: 0 <= y < size and 0 <= x < size and numbers[y, x] == n
        for y, x, q in zip(ys, xs, t):
            under = not inside(y + 1, x) or not inside(y, x + 1)
            over = not inside(y - 1, x) or not inside(y, x - 1)
            deep = not inside(y + 2, x) or not inside(y, x + 2)
            if q < .3 or (under and q < .62) or (len(ys) > 90 and deep and q < .45):
                out[y, x, :3] = shaded(c)
            elif q > .84 or (over and q > .6 and len(ys) > 30):
                out[y, x, :3] = lit(c)
    # The outline is softer on the side of the light.
    ink = [n for n, c in enumerate(colours) if c == INK]
    dark = np.isin(ids, ink)
    pad = np.pad(ids, 1)
    for y, x in zip(*np.nonzero(dark)):
        outer = pad[y, x + 1] == 0 or pad[y + 1, x] == 0
        inner = [m for m in (pad[y + 2, x + 1], pad[y + 1, x + 2]) if m and m not in ink]
        if outer and inner:
            out[y, x, :3] = mix(INK, shaded(colours[inner[0]]), .42)
    return Image.fromarray(out)


def pixels(rows, size, span=50, thick=1.0):
    return shade(*flat(rows, size=size, span=span, thick=thick))
