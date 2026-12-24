"""Paints the pictures of Quiet Colours: python3 make.py <folder> [name…]. Needs numpy, scipy,
scikit-image and Pillow. Writes a file for the game and two pictures to look at for each."""
import sys
from concurrent.futures import ProcessPoolExecutor
from pathlib import Path

import numpy as np
from PIL import Image

from pieces import cut, lines
from scenes import SCENES, paint


def make(task):
    folder, name = task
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
    names = sys.argv[2:] or list(SCENES)
    with ProcessPoolExecutor(3) as pool:
        for told in pool.map(make, [(folder, name) for name in names]):
            print(told)
