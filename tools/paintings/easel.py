"""What the scenes are painted with. Everything is in picture units, 360 wide and 640 high."""
import numpy as np
from PIL import Image, ImageDraw
from scipy import ndimage

WIDTH, HEIGHT, SCALE = 360, 640, 3


def rgb(colour):
    return np.array([int(colour[i:i + 2], 16) for i in (1, 3, 5)], float)


def ramp(stops, at):
    """Colours along evenly spaced [stops], where [at] goes from 0 to 1."""
    colours = np.array([rgb(stop) for stop in stops])
    places = np.linspace(0, 1, len(stops))
    at = np.clip(at, 0, 1)
    return np.stack([np.interp(at, places, colours[:, c]) for c in range(3)], -1)


class Easel:
    def __init__(self, seed):
        self.random = np.random.default_rng(seed)
        self.y, self.x = np.mgrid[0:HEIGHT * SCALE, 0:WIDTH * SCALE] / SCALE
        self.image = np.zeros((*self.x.shape, 3))

    def noise(self, wide, high, octaves=3):
        """Soft hills and valleys around 0, about [wide] by [high]."""
        total = np.zeros(self.x.shape)
        for octave in range(octaves):
            # Worked out small and enlarged, which is many times faster.
            shrink = 3
            rough = self.random.standard_normal([n // shrink + 1 for n in self.x.shape])
            size = [n * SCALE / shrink / 2 ** octave for n in (high, wide)]
            soft = ndimage.gaussian_filter(rough, size, mode="reflect")
            soft = ndimage.zoom(soft / soft.std(), shrink, order=1)
            total += soft[:total.shape[0], :total.shape[1]] / 2 ** octave
        return total / total.std()

    def fill(self, where, stops, at=0.0):
        colours = ramp(stops, np.broadcast_to(at, self.x.shape)[where])
        self.image[where] = colours

    def line(self, base, bumps=(), rough=0, soft=6):
        """A height for every column: [bumps] are (x, height, half width) above [base]."""
        x = self.x[0]
        height = np.full(x.shape, float(base))
        for middle, tall, half in bumps:
            height = np.minimum(height, base - tall + np.abs(x - middle) * tall / half)
        if rough:
            wander = ndimage.gaussian_filter1d(self.random.standard_normal(x.size), soft * SCALE)
            height += rough * wander / wander.std()
        return height

    def below(self, line):
        return self.y > line[None, :]

    def mountain(self, line, stops, snow=None, depth=0, rough=(14, 30), lit=1):
        """A range lit from one side. [snow] colours reach [depth] down from the top."""
        where = self.below(line)
        folds = self.noise(*rough)
        fall = np.gradient(ndimage.gaussian_filter1d(line, 6 * SCALE)) * SCALE * lit
        light = 0.5 - np.clip(fall, -1.2, 1.2)[None, :] * 0.3 + 0.16 * folds
        self.fill(where, stops, light)
        if snow:
            reach = depth * (1 + 0.45 * self.noise(9, 14))
            self.fill(where & (self.y - line[None, :] < reach), snow, light)

    def draw(self):
        """A pen for sharp shapes. Leaving the block puts them on the picture."""
        return Pen(self)

    def mirror(self, shore, bottom, tint, share=0.3, wave=2.0):
        """Water below [shore] showing what is above it."""
        where = (self.y > shore) & (self.y < bottom)
        depth = np.clip(self.y - shore, 0, None)
        wobble = (0.6 + depth * wave / 60) * np.sin(depth / (1 + depth * 0.02) + self.noise(40, 3))
        rows = np.clip((shore - depth) * SCALE, 0, self.x.shape[0] - 1)
        columns = np.clip((self.x + wobble) * SCALE, 0, self.x.shape[1] - 1)
        for c in range(3):
            seen = ndimage.map_coordinates(self.image[..., c], [rows[where], columns[where]], order=1)
            self.image[..., c][where] = seen * (1 - share) + rgb(tint)[c] * share


class Pen:
    def __init__(self, easel):
        self.easel = easel

    def __enter__(self):
        self.sheet = Image.fromarray(np.clip(self.easel.image, 0, 255).astype("uint8"))
        self.ink = ImageDraw.Draw(self.sheet)
        return self

    def __exit__(self, *_):
        self.easel.image = np.asarray(self.sheet).astype(float)

    def shape(self, points, colour):
        self.ink.polygon([(x * SCALE, y * SCALE) for x, y in points], fill=colour)

    def box(self, x, y, width, height, colour):
        self.shape([(x, y), (x + width, y), (x + width, y + height), (x, y + height)], colour)

    def round(self, x, y, wide, high, colour):
        edges = [(x - wide) * SCALE, (y - high) * SCALE, (x + wide) * SCALE, (y + high) * SCALE]
        self.ink.ellipse(edges, fill=colour)

    def stroke(self, points, width, colour):
        self.ink.line([(x * SCALE, y * SCALE) for x, y in points], fill=colour,
                      width=round(width * SCALE), joint="curve")

    def arch(self, x, y, width, height, colour):
        """An opening with a round top, [height] in all."""
        self.round(x + width / 2, y + width / 2, width / 2, width / 2, colour)
        self.box(x, y + width / 2, width, height - width / 2, colour)

    def window(self, x, y, width, height, frame, glass, bars=True):
        self.box(x, y, width, height, frame)
        edge = 1.8
        if not bars:
            self.box(x + edge, y + edge, width - 2 * edge, height - 2 * edge, glass)
            return
        pane = (width - 3 * edge) / 2, (height - 3 * edge) / 2
        for column in range(2):
            for row in range(2):
                self.box(x + edge + column * (pane[0] + edge), y + edge + row * (pane[1] + edge),
                         *pane, glass)

    def pine(self, x, y, tall, dark, lights):
        layers = int(3 + tall / 22)
        self.box(x - tall * 0.02, y - tall * 0.1, tall * 0.04, tall * 0.1, "#3b2430")
        for layer in range(layers):
            up = layer / layers
            low = y - tall * (0.07 + 0.9 * up)
            half = tall * 0.23 * (1 - up) + 1.4
            top = low - tall * 0.9 / layers * 1.6
            self.shape([(x - half, low), (x, top), (x + half, low)], dark)
            self.shape([(x, low - 1), (x, top), (x + half, low)], lights[layer % len(lights)])

    def bush(self, x, y, size, colours, blobs=9):
        random = self.easel.random
        for blob in range(blobs):
            part = blob / blobs
            self.round(x + random.uniform(-1, 1) * size * (1 - part * 0.5),
                       y + size * 0.4 - part * size * 0.9 + random.uniform(-0.2, 0.2) * size,
                       size * 0.42, size * 0.34, colours[min(int(part * len(colours)), len(colours) - 1)])

    def flower(self, x, y, size, petals, middle, count=6):
        turn = self.easel.random.uniform(0, 6)
        for petal in range(count):
            angle = turn + petal * 2 * np.pi / count
            self.round(x + size * np.cos(angle), y + size * np.sin(angle), size * 0.6, size * 0.6,
                       petals[petal % len(petals)])
        self.round(x, y, size * 0.5, size * 0.5, middle)
