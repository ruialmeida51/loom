"""Paints the pictures of Quiet Colours: python3 make.py <folder> [name…]. Needs numpy, scipy,
scikit-image and Pillow. Writes a file for the game and two pictures to look at for each."""
import sys
from concurrent.futures import ProcessPoolExecutor
from pathlib import Path

import numpy as np
from PIL import Image

from brushes import Brush
from flowers import FLOWERS
from japan import JAPAN
from pieces import cut, lines
from rivers import RIVERS
from scenes import SCENES, paint

# Painted flat, each from its own box of colours.
BOXED = JAPAN | RIVERS | FLOWERS


def make(task):
    folder, name = task
    if name in BOXED:
        scene, box, count = BOXED[name]
        colours = list(box.values())
        brush = Brush(seed=7, background=colours[0])
        scene(brush)
        image = brush.image
    else:
        _, colours, count = SCENES[name]
        image = paint(name)
    labels, numbers, palette = cut(image, colours, count)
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
    names = sys.argv[2:] or [*SCENES, *BOXED]
    with ProcessPoolExecutor(3) as pool:
        for told in pool.map(make, [(folder, name) for name in names]):
            print(told)
