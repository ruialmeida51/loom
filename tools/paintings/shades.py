"""Splits the flat colours of a painting into close shades, so that a leaf is not one green but
three that are nearly the same. This is what makes the big pictures big."""
import numpy as np
from scipy import ndimage
from skimage import color

from easel import SCALE, rgb

STEP = 5.5


def soft_noise(random, shape, wide, high):
    """Hills and valleys around 0, about [wide] by [high] units."""
    shrink = 3
    total = np.zeros(shape)
    for octave in range(2):
        rough = random.standard_normal([n // shrink + 2 for n in shape])
        size = [n * SCALE / shrink / 2 ** octave for n in (high, wide)]
        soft = ndimage.zoom(ndimage.gaussian_filter(rough, size, mode="reflect"), shrink, order=1)
        soft = soft[:shape[0], :shape[1]]
        total += soft / soft.std() / (1.6 ** octave)
    return total / total.std()


def shaded(image, box, count, wide=(), still=(), grain=6.5, seed=11, step=STEP):
    """Gives (the picture in shades, the box of all its colours), [count] of them in all.

    [wide] names what lies flat, such as water and sky, whose shades run across the page. [still]
    names what keeps its one colour, such as a lit window. [step] is how far apart two shades of
    one colour are, in lightness out of 100."""
    random = np.random.default_rng(seed)
    names = list(box)
    flat = np.array([rgb(box[name]) for name in names])
    which = ((image[:, :, None, :] - flat[None, None]) ** 2).sum(-1).argmin(-1)
    area = np.bincount(which.ravel(), minlength=len(names)) / SCALE ** 2
    shades = share(names, area, count, still)
    round_noise = soft_noise(random, which.shape, grain, grain)
    wide_noise = soft_noise(random, which.shape, grain * 4.5, grain * 0.62)
    whole = np.zeros((*which.shape, 3))
    colours = {}
    for index, name in enumerate(names):
        here = which == index
        if not here.any():
            continue
        lab = color.rgb2lab(flat[index][None, None] / 255)[0, 0]
        many = shades[name]
        if many == 1:
            whole[here] = flat[index]
            colours[name] = box[name]
            continue
        light = wide_noise if name in wide else round_noise * 0.8 + slope(here) * 0.9
        edges = np.quantile(light[here], np.linspace(0, 1, many + 1)[1:-1])
        level = np.digitize(light, edges)
        for k in range(many):
            up = (k - (many - 1) / 2) * step
            # Light is a little warm and shade a little cold, as it is outside.
            tone = lab + [up, 0.16 * up, 0.42 * up]
            shown = np.clip(color.lab2rgb(tone[None, None])[0, 0] * 255, 0, 255).round()
            whole[here & (level == k)] = shown
            colours[f"{name}{k}"] = "#%02x%02x%02x" % tuple(shown.astype(int))
    return whole, colours


def slope(here):
    """1 towards the upper left edge of every shape and -1 towards the lower right."""
    soft = ndimage.gaussian_filter(here.astype(float), 3.2 * SCALE)
    down, across = np.gradient(soft)
    way = down + across
    return np.clip(way / (np.abs(way[here]).mean() + 1e-9), -2, 2) / 2


def share(names, area, count, still):
    """How many shades each colour gets: the largest first, and never more than four."""
    shades = {name: 1 for name, size in zip(names, area) if size > 0}
    size = dict(zip(names, area))
    while sum(shades.values()) < count:
        most = max((name for name in shades if name not in still and shades[name] < 4),
                   key=lambda name: size[name] / shades[name] ** 1.7, default=None)
        if most is None:
            break
        shades[most] += 1
    return {name: shades.get(name, 1) for name in names}
