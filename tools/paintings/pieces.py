"""Cuts a painting into pieces to colour, the way a paint-by-numbers kit does."""
import heapq

import numpy as np
from scipy import ndimage
from scipy.cluster.vq import kmeans2
from skimage import color, measure

from easel import SCALE, rgb

# A piece narrower than this, from its middle to its edge, is lost under a finger.
NARROWEST = 2.3


def cut(image, colours, count, narrowest=NARROWEST):
    """Gives (labels from 1, a colour for each label, the palette). [colours] is how many to find,
    or the colours themselves for a picture painted from a box of them."""
    soft = np.stack([ndimage.median_filter(image[..., c], 5) for c in range(3)], -1) / 255
    lab = color.rgb2lab(soft)
    flat = lab.reshape(-1, 3).astype(np.float32)
    if isinstance(colours, int):
        random = np.random.default_rng(1)
        some = flat[random.choice(len(flat), 30_000, False)]
        palette, _ = kmeans2(some, colours, seed=2, minit="++", iter=40)
    else:
        palette = color.rgb2lab(np.array([rgb(colour) for colour in colours]) / 255).astype(np.float32)
        colours = len(palette)
    nearest = np.concatenate([
        ((part[:, None] - palette[None]) ** 2).sum(-1).argmin(1) for part in np.array_split(flat, 40)
    ]).reshape(lab.shape[:2])
    votes = np.stack([
        ndimage.uniform_filter((nearest == c).astype(np.float32), 5) for c in range(colours)
    ])
    numbers = votes.argmax(0)
    labels, numbers = merge(
        measure.label(numbers + 1, connectivity=1), numbers, palette, count, narrowest)
    used = np.unique(numbers)
    order = used[np.argsort(palette[used, 0])]
    place = {c: i + 1 for i, c in enumerate(order)}
    shown = np.clip(color.lab2rgb(palette[order]) * 255, 0, 255).round().astype(int)
    return labels, {k: place[c] for k, c in enumerate(numbers) if k}, shown


def merge(labels, numbers, palette, count, narrowest):
    """Joins the pieces that matter least to the neighbour most like them, until [count] remain."""
    total = labels.max() + 1
    area = np.bincount(labels.ravel(), minlength=total).astype(float) / SCALE ** 2
    colour = np.zeros(total, int)
    colour[labels.ravel()] = numbers.ravel()
    room = np.zeros(total)
    distance = edge_distance(labels)
    np.maximum.at(room, labels.ravel(), distance.ravel())
    borders = [dict() for _ in range(total)]
    for a, b in ((labels[:, 1:], labels[:, :-1]), (labels[1:], labels[:-1])):
        apart = a != b
        pairs, length = np.unique(np.stack([a[apart], b[apart]]), axis=1, return_counts=True)
        for (one, two), long in zip(pairs.T, length):
            borders[one][two] = borders[one].get(two, 0) + long
            borders[two][one] = borders[two].get(one, 0) + long
    parent = np.arange(total)

    def likeness(one, two):
        apart = np.linalg.norm(palette[colour[one]] - palette[colour[two]])
        return apart / (1 + 0.15 * np.log1p(borders[one][two]))

    def weight(piece):
        if not borders[piece]:
            return np.inf
        closest = min(likeness(piece, other) for other in borders[piece])
        # Whatever is too narrow goes first, however bright it is.
        narrow = 1 if room[piece] >= narrowest else 1e-4
        return narrow * min(area[piece], 260) ** 0.75 * closest

    alive = total - 1
    version = np.zeros(total, int)
    queue = [(weight(piece), piece, 0) for piece in range(1, total)]
    heapq.heapify(queue)
    while queue:
        cost, piece, seen = heapq.heappop(queue)
        if parent[piece] != piece or seen != version[piece]:
            continue
        if alive <= count and cost > 0 and room[piece] >= narrowest:
            break
        if not borders[piece]:
            continue
        into = min(borders[piece], key=lambda other: likeness(piece, other))
        parent[piece] = into
        if area[piece] > area[into]:
            colour[into] = colour[piece]
        area[into] += area[piece]
        room[into] = max(room[into], room[piece])
        for other, long in borders[piece].items():
            del borders[other][piece]
            if other != into:
                borders[other][into] = borders[other].get(into, 0) + long
                borders[into][other] = borders[into].get(other, 0) + long
        borders[piece] = {}
        alive -= 1
        for other in (into, *borders[into]):
            version[other] += 1
            heapq.heappush(queue, (weight(other), other, version[other]))
    for piece in range(total):
        root = piece
        while parent[root] != root:
            root = parent[root]
        parent[piece] = root
    merged = colour[parent[labels]]
    joined = measure.label(merged + 1, connectivity=1)
    final = np.zeros(joined.max() + 1, int)
    final[joined.ravel()] = merged.ravel()
    return joined, final


def edge_distance(labels):
    same = np.ones(labels.shape, bool)
    same[:, 1:] &= labels[:, 1:] == labels[:, :-1]
    same[1:] &= labels[1:] == labels[:-1]
    same[0] = same[-1] = same[:, 0] = same[:, -1] = False
    return ndimage.distance_transform_edt(same) / SCALE


def outline(mask, x, y):
    """An SVG path around [mask], whose corner sits at [x], [y], with its holes filled in."""
    grown = ndimage.gaussian_filter(np.pad(mask, 6).astype(float), 1.0)
    # A little larger than it is, so that no white shows between two neighbours.
    lines = measure.find_contours(grown, 0.36)
    points = max(lines, key=len)
    points = measure.approximate_polygon(points, 1.1)[:-1]
    # find_contours counts from the middle of a point.
    points = (points[:, ::-1] - 5.5 + [x, y]) / SCALE
    return rounded(points)


def rounded(points):
    """Sharp corners stay sharp and the others become curves. In tenths from the point before, so
    the file stays small, and always from where the pen really is, so nothing drifts."""
    points = np.round(points * 10).astype(int)
    points = points[np.any(points != np.roll(points, 1, 0), 1)]
    before, after = np.roll(points, 1, 0), np.roll(points, -1, 0)
    pen = (before[0] + points[0]) // 2
    path = [f"M{tenths(pen[0])} {tenths(pen[1])}"]
    for last, here, following in zip(before, points, after):
        a, b = here - last, following - here
        turn = (a @ b) / max(np.linalg.norm(a) * np.linalg.norm(b), 1e-6)
        end = (here + following) // 2
        path.append(f"{'l' if turn < 0.35 else 'q'}{step(here - pen)}")
        path.append(f" {step(end - (here if turn < 0.35 else pen))}")
        pen = end
    return "".join(path) + "Z"


def step(way):
    return f"{tenths(way[0])} {tenths(way[1])}"


def tenths(number):
    return f"{number / 10:.1f}".removesuffix(".0")


def lines(labels, numbers):
    """The game's file: the largest pieces first, since the small ones lie on top of them."""
    found = []
    for index, where in enumerate(ndimage.find_objects(labels), 1):
        if where is None:
            continue
        mask = ndimage.binary_fill_holes(labels[where] == index)
        found.append((-mask.sum(), index, outline(mask, where[1].start, where[0].start)))
    return [f"{numbers[index]} 0 0 {path}" for _, index, path in sorted(found)]
