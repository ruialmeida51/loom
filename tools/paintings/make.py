"""Paints the pictures of Quiet Colours: python3 make.py <folder> [name…]. Needs numpy, scipy,
scikit-image and Pillow. Writes a file for the game and two pictures to look at for each."""
import sys
from concurrent.futures import ProcessPoolExecutor
from pathlib import Path

import numpy as np
from PIL import Image

from brushes import Brush
from flowers import FLOWERS
from gardens import GARDENS
from japan import JAPAN
from pieces import NARROWEST, cut, lines
from rivers import RIVERS
from scenes import SCENES, paint
from shades import STEP, shaded
from thousands import THOUSANDS
from towns import TOWNS

# Painted flat, each from its own box of colours.
BOXED = JAPAN | RIVERS | FLOWERS
# The big ones: every colour of the box comes in shades that are nearly the same.
BIG = TOWNS | GARDENS
# Their pieces may be this narrow, so that nobody gets far without zooming in.
NARROWEST_BIG = 1.7
# The hardest: smaller pieces again, in shades that are closer than anywhere else.
NARROWEST_HARDEST = 1.5
STEP_HARDEST = 4.0


def make(task):
    folder, name = task
    narrowest = NARROWEST
    if name in BIG or name in THOUSANDS:
        scene, box, many, count, wide, still = (BIG | THOUSANDS)[name]
        brush = Brush(seed=7, background=next(iter(box.values())))
        scene(brush)
        hardest = name in THOUSANDS
        step = STEP_HARDEST if hardest else STEP
        image, box = shaded(brush.image, box, many, wide, still, step=step)
        colours = list(box.values())
        narrowest = NARROWEST_HARDEST if hardest else NARROWEST_BIG
    elif name in BOXED:
        scene, box, count = BOXED[name]
        colours = list(box.values())
        brush = Brush(seed=7, background=colours[0])
        scene(brush)
        image = brush.image
    else:
        _, colours, count = SCENES[name]
        image = paint(name)
    labels, numbers, palette = cut(image, colours, count, narrowest)
    (folder / f"{name}.txt").write_text("\n".join(lines(labels, numbers)) + "\n")
    Image.fromarray(image.astype("uint8")).save(folder / f"{name}-painted.png")
    place = np.array([0] + [numbers[k] for k in range(1, labels.max() + 1)])
    done = palette[place[labels] - 1].astype("uint8")
    edge = (labels != np.roll(labels, 1, 0)) | (labels != np.roll(labels, 1, 1))
    done[edge] = (done[edge] * 0.7).astype("uint8")
    Image.fromarray(done).save(folder / f"{name}-pieces.png")
    kotlin = ", ".join("0xFF%02X%02X%02X" % tuple(c) for c in palette)
    return f"{name}: {labels.max()} pieces, {len(palette)} colours\n  {kotlin}"


if __name__ == "__main__":
    folder = Path(sys.argv[1])
    names = sys.argv[2:] or [*SCENES, *BOXED, *BIG, *THOUSANDS]
    with ProcessPoolExecutor(3) as pool:
        for told in pool.map(make, [(folder, name) for name in names]):
            print(told)
