"""Dust Storm: who is out there, what the hero carries, and the rooms it all happens in."""
import math
import random
from pathlib import Path

import numpy as np
from PIL import Image, ImageDraw

import belongings
import fatima
import paths
from belongings import INK, at, box, f, o, p, r, round_, s, spark, star

HERE = Path(__file__).resolve().parent
COMMON = HERE.parents[1] / 'shared/games/common/src/commonMain/composeResources/files/sprites'
OLD = {
    **paths.read(COMMON / 'cast.txt'),
    **paths.read(COMMON / 'guests.txt'),
    **paths.read(HERE / 'drawings/stairs.txt'),
    **paths.read(HERE / 'drawings/storm.txt'),
}
EYE, WHITE, RED = '2A1B2E', 'FFFAF0', 'D9443C'


def glare(x, y, apart, size=3.4, lid=None):
    """Two eyes that have had enough."""
    out = []
    for side in (-1, 1):
        cx = x + side * apart
        out += [o(WHITE, cx, y, size, line=1.4), f(EYE, round_(cx + .8, y + .8, size * .46))]
        out.append(s(INK, 2.2, at((cx - side * size * 1.2, y - size * .7), (cx + side * size * 1.1, y - size * 1.5),
                                  closed=False)))
    return out


# ---- who is out there. Drawn in a square of 40 with the middle at 0, 0, and the feet at 15.

FOES = {
    'leftovers_slow': [
        s(INK, 3, 'M-5 11L-7 16L-11 16M5 11L7 16L11 16'), o('D9443C', 0, 1, 14, 12),
        f('F08A6A', 'M-10 -3Q-7 -9 -1 -9Q-7 -5 -10 -3Z'), p('5E9A3E', 'M0 -9L-9 -12L-3 -14L0 -19L3 -14L9 -12Z', 1.6),
        *glare(0, 0, 5), s(INK, 2, 'M-5 8Q0 5 5 8')],
    'leftovers_quick': [
        s(INK, 3, 'M-4 9L-8 15M4 9L8 15M0 10L0 16'), p('7FB548', 'M-17 3Q-10 -10 4 -9T17 -4Q12 9 -2 10T-17 3Z'),
        o('B9DC6A', -8, 1, 4.4, line=1.4), o('B9DC6A', 1, 0, 5, line=1.4), o('B9DC6A', 10, -2, 4, line=1.4),
        f(EYE, round_(-1, -1, 1.5)), f(EYE, round_(4, -1, 1.5)), s(INK, 1.8, 'M-3 -4L1 -3M6 -4L3 -3'),
        p('5E9A3E', 'M17 -4L20 -9L14 -8Z', 1.4)],
    'leftovers_heavy': [
        s(INK, 3.4, 'M-8 13L-9 17M8 13L9 17'), p('F0B848', 'M-18 13L-16 -5L4 -16L18 -3L18 13Z'),
        p('FFD978', 'M-16 -5L4 -16L18 -3Z', 1.6), o('C98A2A', -10, 8, 3, line=1.2), o('C98A2A', 12, 3, 2.6, line=1.2),
        o('C98A2A', 5, 11, 2, line=1.2), f('7FA860', 'M-18 13L-17 5L-12 9L-9 13Z'), *glare(1, 1, 5.4),
        s(INK, 2, 'M-3 10L6 9')],
    'leftovers_zigzag': [
        o('D6EEF6', -10, -8, 8, 5, 1.4), o('D6EEF6', 10, -8, 8, 5, 1.4), o('4A3E5E', 0, 2, 9, 10),
        s('7A6C96', 2.4, 'M-7 5L7 5M-6 9L6 9'), o('E0567C', -4.4, -4, 4, line=1.4), o('E0567C', 4.4, -4, 4, line=1.4),
        f('FFC9D6', round_(-5.4, -5, 1.2)), f('FFC9D6', round_(3.4, -5, 1.2))],
    'crawlers_slow': [
        p('C98FB2', 'M-19 15Q-20 6 -8 7Q0 7 3 0Q4 -9 11 -9T17 0Q18 15 8 15Z'), f('E8BCD2', 'M-14 11Q-4 10 4 9L4 12L-14 13Z'),
        s(INK, 4, 'M8 -8L5 -16M13 -8L16 -16'), s('C98FB2', 1.6, 'M8 -8L5 -16M13 -8L16 -16'),
        o(WHITE, 5, -16, 3, line=1.4), o(WHITE, 16, -16, 3, line=1.4), f(EYE, round_(5.4, -15.4, 1.3)),
        f(EYE, round_(16.4, -15.4, 1.3)), s(INK, 1.8, 'M8 2Q11 0 14 2')],
    'crawlers_quick': [
        s(INK, 2.6, 'M-10 4L-17 1M-10 9L-17 11M10 4L17 1M10 9L17 11M-8 12L-13 17M8 12L13 17'),
        p('2F8F7A', 'M0 -8Q13 -8 13 5T0 16T-13 5T0 -8Z'), s(INK, 2, 'M0 -4L0 16'), f('6CCBB0', 'M-9 0Q-7 -5 -3 -5L-4 4Z'),
        p('3A3350', 'M-8 -5Q-8 -14 0 -14T8 -5Q0 -2 -8 -5Z'), f('FFD65A', round_(-3.6, -8, 1.8)), f('FFD65A', round_(3.6, -8, 1.8)),
        s(INK, 2, 'M-4 -13L-9 -19M4 -13L9 -19')],
    'crawlers_heavy': [
        p('B8C88A', 'M-19 16Q-20 8 -12 9L10 9Q12 -2 17 -3Q21 -2 19 6Q18 16 10 16Z'), o('A8603C', -2, -2, 14, 13),
        s('E8A868', 3, 'M-2 -2Q-5 -5 -7 -1T0 5T8 -2T-1 -11T-12 -3'), o(WHITE, 16, -6, 3.2, line=1.4),
        f(EYE, round_(16.8, -5.6, 1.4)), s(INK, 2, 'M12 -10L18 -9')],
    'crawlers_zigzag': [
        o('D6EEF6', -7, -11, 7, 5, 1.4), o('D6EEF6', 4, -12, 7, 5, 1.4), p('F2C14E', 'M-15 3Q-10 -8 3 -7Q14 -6 14 2T3 10T-15 3Z'),
        f(INK, 'M-6 -6L-2 -7L-3 9L-7 8Z'), f(INK, 'M2 -7L5 -6L4 9L1 10Z'), s(INK, 2.4, 'M-14 3L-20 4'),
        o(WHITE, 10, -1, 3, line=1.4), f(EYE, round_(11, -.6, 1.4)), s(INK, 2, 'M6 -5L13 -4')],
}

BOSSES = {      # in a square of 90
    'fridge': [
        s(INK, 6, 'M-18 36L-18 42M18 36L18 42'), p('B8D8E0', 'M-28 -40L28 -40L28 38L-28 38Z', 3),
        f('E4F4F6', 'M-25 -37L-14 -37L-14 35L-25 35Z'), s(INK, 3, 'M-28 -12L28 -12'), r('7FA8B8', 18, -32, 5, 14, 2),
        r('7FA8B8', 18, -4, 5, 18, 2), *glare(-3, -25, 9, 6), p('3A3350', 'M-20 2L12 2L12 22L-20 22Z', 2.4),
        f(WHITE, 'M-20 2L-15 9L-10 2L-5 9L0 2L5 9L10 2Z'), f(WHITE, 'M-18 22L-13 15L-8 22L-3 15L2 22L7 15L12 22Z'),
        f('8FE0F0', 'M-28 38L-22 46L-18 38L-10 44L-4 38L6 47L10 38L20 43L28 38Z'), r('FFD65A', -22, -9, 8, 7, 1.6),
        r('E0567C', 2, 27, 9, 7, 1.6)],
    'wardrobe': [
        s(INK, 6, 'M-24 36L-26 43M24 36L26 43'), p('7A4630', 'M-32 -34L32 -34L32 38L-32 38Z', 3),
        p('9A6240', 'M-36 -42L36 -42L32 -33L-32 -33Z', 2.6), f('241838', box(-14, -28, 28, 62)),
        p('A8704A', 'M-32 -30L-14 -26L-14 34L-32 36Z', 2.4), p('A8704A', 'M32 -30L14 -26L14 34L32 36Z', 2.4),
        f('FFD65A', round_(-17, 6, 2.4)), f('FFD65A', round_(17, 6, 2.4)), f('FFE07A', round_(-6, -10, 4, 5)),
        f('FFE07A', round_(6, -10, 4, 5)), f(EYE, round_(-5, -9, 1.7, 2.6)), f(EYE, round_(7, -9, 1.7, 2.6)),
        s('F4E3D0', 2.4, 'M-8 6Q0 12 8 6'), p('C95A8A', 'M-12 14L-4 10L4 10L12 16L8 34L-10 34Z', 2),
        p('5B86C4', 'M-13 20L-22 28L-18 33L-10 27Z', 1.8), p('5B86C4', 'M13 20L23 26L20 32L10 27Z', 1.8)],
    'gnome': [
        p('5B7FC4', 'M-24 34Q-28 4 0 2T24 34Z', 3), s(INK, 7, 'M-12 34L-14 42M12 34L14 42'), p('D9443C', 'M0 -46Q16 -30 22 -8L-22 -8Q-16 -30 0 -46Z', 3),
        f('F08A6A', 'M-3 -36Q-13 -24 -15 -12L-9 -12Q-8 -26 -3 -36Z'), p('F4C8A4', 'M-18 -10Q0 -15 18 -10L16 4L-16 4Z', 2.4),
        p('F6F0E4', 'M-20 0Q-24 22 0 32Q24 22 20 0Q10 8 0 6T-20 0Z', 2.6), s('CFC4D8', 2, 'M-10 12Q-8 20 -3 24M8 12Q6 20 3 24'),
        *glare(0, -5, 7, 4.4), o('EE9A80', 0, 2, 5, 4, 2), s(INK, 5, 'M22 14L36 -20'), s('A8704A', 2.4, 'M22 14L36 -20'),
        p('AEB6C8', 'M30 -18L42 -22L44 -34L38 -30L36 -36L31 -31Z', 2.2)],
}

THINGS = {      # in a square of 50
    'fork': [s(INK, 7, 'M0 22L0 -2'), s('C8D0E0', 3.6, 'M0 22L0 -2'), p('C8D0E0', 'M-9 -20L-6 -20L-6 -8L-2 -8L-2 -20L2 -20L2 -8L6 -8L6 -20L9 -20L8 -2Q0 4 -8 -2Z', 2),
             f('F4F8FF', box(-8, -19, 1.6, 14))],
    'hanger': [s(INK, 7, 'M0 -7Q1 -12 5 -13T4 -21T-4 -18M0 -7L-21 12L21 12Z'), s('E0A860', 3.4, 'M0 -7Q1 -12 5 -13T4 -21T-4 -18M0 -7L-21 12L21 12Z')],
    'coffee': [s('FFFFFF', 2.4, 'M-6 -13Q-9 -17 -5 -21M3 -13Q0 -17 4 -21'), s(INK, 7, 'M12 -3Q22 -3 20 5T10 11'), s('E0567C', 3, 'M12 -3Q22 -3 20 5T10 11'),
               p('E0567C', 'M-15 -10L14 -10L11 17L-12 17Z'), f('F59AB4', 'M-12 -6L-8 -6L-7 13L-10 13Z'), p('4A2A1E', round_(-.5, -10, 14.5, 4), 1.8)],
    'robot': [p('3A3350', 'M-20 4Q-20 -12 0 -12T20 4L18 12L-18 12Z'), p('E4E8F2', 'M-17 1Q-15 -9 0 -9T17 1Q0 6 -17 1Z', 1.8), f('FFFFFF', 'M-12 -2Q-8 -6 -2 -7L-4 -3Z'),
              f('FF5A5A', round_(-6, 0, 2.4)), f('FF5A5A', round_(6, 0, 2.4)), s(INK, 2.2, 'M-10 -4L-3 -2M10 -4L3 -2'), s(INK, 3, 'M-18 12L-21 17M-10 13L-12 18M10 13L12 18M18 12L21 17')],
    'cushion': [p('8C5AC0', 'M-19 -17Q0 -11 19 -17Q13 0 19 17Q0 11 -19 17Q-13 0 -19 -17Z'), f('B48AE0', 'M-14 -13Q-4 -9 4 -10Q-8 -6 -11 6Q-12 -4 -14 -13Z'),
                p('F2C14E', star(0, 0, 8), 1.6), o('F2C14E', -19, -17, 2.6, line=1.4), o('F2C14E', 19, -17, 2.6, line=1.4), o('F2C14E', -19, 17, 2.6, line=1.4), o('F2C14E', 19, 17, 2.6, line=1.4)],
    'alarm': [s(INK, 5, 'M-10 14L-14 20M10 14L14 20'), o('F2C14E', -11, -13, 6.5), o('F2C14E', 11, -13, 6.5), s(INK, 4, 'M0 -12L0 -19'), o('E0567C', 0, 2, 16), o(WHITE, 0, 2, 11, line=1.8),
              s(INK, 2.6, 'M0 2L0 -5M0 2L5 5'), f('F59AB4', 'M-13 -2Q-11 -9 -5 -11L-7 -8Q-10 -6 -11 -1Z')],
    'torch': [f('FFF0A8', 'M4 -7L23 -23L25 -2L10 3Z'), p('5B6A8A', 'M-19 14L-3 -2L5 6L-11 22Z'), p('F2C14E', 'M-4 -4L4 -13L13 -4L7 7Z', 2), f('FFFFFF', 'M3 -11L11 -3L9 -1L1 -9Z'), f('9AA8C8', 'M-16 13L-4 1L-2 3L-14 15Z'),
              f(RED, round_(-5, 7, 2))],
    'battery': [r('C8D0E0', -4, -22, 8, 6), p('3FA86A', 'M-11 -16L11 -16L11 20L-11 20Z'), f('F2C14E', box(-10, -15, 20, 9)), f('8FE0A8', box(-9, -5, 3, 23)), p('FFFFFF', 'M3 -3L-5 7L0 7L-3 16L6 5L1 5Z', 1.4)],
    'cardigan': [p('4F8A6A', 'M-10 -18L-22 -8L-18 4L-12 1L-12 19L12 19L12 1L18 4L22 -8L10 -18L0 -4Z'), f('8CC8A0', 'M-10 -14L-18 -7L-16 -2L-10 -7Z'), s(INK, 1.8, 'M0 -4L0 19'), f('F2C14E', round_(3, 2, 1.8)),
                 f('F2C14E', round_(3, 8, 1.8)), f('F2C14E', round_(3, 14, 1.8)), s('2E5C46', 2, 'M-12 16L12 16')],
    'doorbell': [r('7A4630', -14, -20, 28, 40), r('E0A860', -9, -15, 18, 30, 1.8), o(WHITE, 0, 0, 7, line=2), f(RED, round_(0, 0, 3.6)), s('FFD65A', 2.4, 'M-18 -12Q-23 0 -18 12M18 -12Q23 0 18 12')],
    'mug': [p('9FD9E0', 'M-14 -12L12 -12L10 16L-12 16Z')],
    'pie': [p('E0A860', 'M-20 0Q-14 -16 0 -16T20 0L14 14L-14 14Z'), s('7A4630', 2.4, 'M-14 -4L-2 -14M-6 0L8 -13M6 0L15 -8'), f('B83A50', 'M-19 0L19 0L17 5Q12 9 9 5Q4 10 0 5Q-6 11 -9 5Q-14 9 -17 5Z'),
            spark(-16, -16, 5, 'FFD65A'), spark(17, -17, 6, 'FFD65A')],
    'pot': [s('FFFFFF', 2.6, 'M-7 -14Q-11 -18 -6 -22M5 -14Q1 -18 6 -22'), s(INK, 5, 'M-20 -2L-24 -2M20 -2L24 -2'), p('5B6A8A', 'M-18 -7L18 -7L15 17L-15 17Z'), f('9AA8C8', 'M-14 -3L-9 -3L-8 13L-12 13Z'),
            p('7F8EB0', 'M-20 -11L20 -11L20 -6L-20 -6Z', 1.8), o('F2C14E', 0, -13, 3, line=1.6)],
    'crate': [p('A8704A', 'M-17 -15L17 -15L17 17L-17 17Z'), s(INK, 2, 'M-17 -4L17 -4M-17 7L17 7'), s('D89A64', 2, 'M-14 -12L14 -12M-14 -1L14 -1'), s(INK, 4.6, 'M-13 -11L13 13'), s('C98A5A', 2, 'M-13 -11L13 13')],
    'vase': [p('4F8FC0', 'M-7 -18L7 -18L5 -10Q17 -2 13 11L8 18L-8 18L-13 11Q-17 -2 -5 -10Z'), f('A8D4F0', 'M-8 -2Q-12 4 -8 12L-5 12Q-8 4 -5 -4Z'), s(WHITE, 2.4, 'M-11 3Q-5 7 0 3T11 3'), p('6B4A3A', round_(0, -18, 7, 2), 1.4)],
    'lamp': [p('F2C14E', 'M-9 -20L9 -20L15 -2L-15 -2Z'), f('FFF0A8', 'M-7 -17L-1 -17L-3 -5L-11 -5Z'), s(INK, 6, 'M0 -2L0 14'), s('C98A5A', 2.4, 'M0 -2L0 14'), p('C98A5A', round_(0, 17, 10, 4), 1.8)],
}

COMPANIES = {
    'dust': {'slow': 'bunny', 'quick': 'sock', 'heavy': 'clump', 'zigzag': 'moth'},
    **{name: {kind: f'{name}_{kind}' for kind in ('slow', 'quick', 'heavy', 'zigzag')}
       for name in ('ghosts', 'arcade', 'visitors', 'leftovers', 'crawlers')},
}
HEROES = {'moss': 'moss', 'pip': 'pip', 'wick': 'wick', 'bram': 'bram', 'number_six': 'ghost', 'duke': 'duke', 'landlord': 'landlord'}
# What stands for each thing on the pages and over the board, by the name of a drawing.
WEAPONS = {
    'spines': 'moss', 'steam': 'pip', 'light': 'wick', 'broom': 'bram', 'ducks': 'duck', 'marbles': 'marble_sky', 'toast': 'toast',
    'forks': 'fork', 'hanger': 'hanger', 'puddle': 'spill', 'robot': 'robot', 'cushion': 'cushion', 'alarm': 'alarm', 'torch': 'torch',
}
ITEMS = {
    'mittens': 'item_hands', 'fairy_lights': 'item_lights', 'spring': 'item_spring', 'spoon': 'item_spoon', 'slippers': 'item_slippers',
    'lucky_button': 'button', 'honey': 'item_honey', 'pockets': 'item_pocket', 'rubber_band': 'band', 'coffee': 'coffee',
    'piggy_bank': 'piggy', 'cardigan': 'cardigan', 'doorbell': 'doorbell', 'battery': 'battery',
}
LOOT = {
    'button': 'button', 'purse': 'purse', 'biscuit': 'item_biscuit', 'magnet': 'item_magnet', 'duster': 'item_duster', 'clock': 'timer',
    'chilli': 'pepper', 'chest': 'chest',
}
IDEAS = {
    'leftovers': 'pie', 'full_moon': 'boo_mustard', 'big_hands': 'item_hands', 'slow_cooking': 'pot', 'deep_breath': 'wind',
    'restless': 'item_slippers', 'magnetic': 'item_magnet', 'thin_skin': 'needle', 'petty': 'moss', 'hoarder': 'shoebox', 'wide_load': 'bag',
    'early_bird': 'zoo_mustard',
}
UPGRADES = {
    'arms': 'item_spoon', 'vest': 'jumper', 'skin': 'odd_mustard', 'feet': 'item_slippers', 'haste': 'item_spring', 'eyes': 'opera',
    'reach': 'ladder', 'luck': 'clover', 'greed': 'piggy', 'not_yet': 'arc_coral', 'swaps': 'mirror', 'never': 'bin', 'head_start': 'gold',
    'one_more': 'item_hands', 'door': 'knocker',
}
SMALL = {'moss', 'pip', 'wick', 'bram', 'duck', 'toast', 'button', 'item_hands', 'item_lights', 'item_spring', 'item_spoon', 'item_slippers',
         'item_honey', 'item_pocket', 'item_biscuit', 'item_magnet', 'item_duster', 'item_polish', 'chest', 'marble_sky'}
LARGE = {'duke', 'landlord', 'ghost', 'left_sock', 'big_bun'}


def trimmed(im, room=0):
    x0, y0, x1, y1 = im.getbbox()
    return im.crop((x0 - room, y0 - room, x1 + room, y1 + room))


def icon(name, size=28):
    """As large as it fits in a square of [size]."""
    rows = {**OLD, **THINGS}[name]
    rough = paths.flat(rows, 100, 100)[0]
    ys, xs = np.nonzero(rough)
    wide = max(xs.max() - xs.min(), ys.max() - ys.min()) + 1
    mx, my = (xs.max() + xs.min() + 1) / 2 - 50, (ys.max() + ys.min() + 1) / 2 - 50
    big = size + 24
    im = paths.pixels(moved(rows, -mx, -my), big, big * wide / (size - 1))
    im = trimmed(im)
    out = Image.new('RGBA', (size, size))
    im = im.crop((0, 0, min(im.width, size), min(im.height, size)))
    out.alpha_composite(im, ((size - im.width) // 2, (size - im.height) // 2))
    return out


def moved(rows, dx, dy):
    """The same drawing somewhere else, with its paths written out as plain points."""
    out = []
    for row in rows:
        fill, line, width, path = paths.shape(row)
        text = ''.join('M' + 'L'.join(f'{x + dx:.2f} {y + dy:.2f}' for x, y in points) + ('Z' if closed else '')
                       for points, closed in paths.lines(path))
        out.append(row[:len(row) - len(path)] + text)
    return out


def steps(im, low=5):
    """Two frames of somebody who walks: the second leans on the other foot."""
    im = trimmed(im)
    w, h = im.size
    first = Image.new('RGBA', (w + 2, h + 1))
    first.alpha_composite(im, (1, 1))
    second = Image.new('RGBA', (w + 2, h + 1))
    legs = im.crop((0, h - low, w, h)).transpose(Image.Transpose.FLIP_LEFT_RIGHT)
    second.alpha_composite(legs, (1, h - low + 1))
    # One row shorter, so it sinks a little on every step.
    body = im.crop((0, 0, w, h - low))
    middle = body.height // 2
    second.alpha_composite(body.crop((0, 0, w, middle)), (1, 2))
    second.alpha_composite(body.crop((0, middle + 1, w, body.height)), (1, 2 + middle))
    return first, second


def flaps(im):
    """Somebody who flies: up on one frame and down on the next."""
    im = trimmed(im)
    first = Image.new('RGBA', (im.width, im.height + 2))
    first.alpha_composite(im, (0, 0))
    flat = im.resize((im.width, im.height - 2), Image.Resampling.NEAREST)
    second = Image.new('RGBA', first.size)
    second.alpha_composite(flat, (0, 3))
    return first, second


# ---- small things of light, set by hand

def disc(size, bands):
    """Rings of colour from the middle out: (how far, colour)."""
    im = Image.new('RGBA', (size, size))
    for y in range(size):
        for x in range(size):
            away = math.hypot(x - size / 2 + .5, y - size / 2 + .5) / (size / 2)
            for far, colour in bands:
                if away <= far:
                    im.putpixel((x, y), (*paths.colour(colour[:6]), int(colour[6:] or 'FF', 16)))
                    break
    return im


def flame(frame):
    im = disc(20, [(.35, 'FFF6C0'), (.6, 'FFC94A'), (.8, 'FF8A3A'), (.96, 'D9443C')])
    rough = random.Random(frame)
    for _ in range(26):
        a = rough.random() * math.tau
        x, y = 10 + 9 * math.cos(a), 10 + 9 * math.sin(a)
        ImageDraw.Draw(im).rectangle([x - 1, y - 1, x + 1, y], fill=(0, 0, 0, 0))
    return im


def coffee_pool(evolved, size=48):
    rough = random.Random(4 + evolved)
    waves = [(rough.uniform(.03, .08), rough.random() * math.tau, n) for n in (2, 3, 5)]
    dark, mid, light = ('3A1E16', '5A2E1E', '8A5236') if not evolved else ('2A1230', '5A2A5E', 'B06AA0')
    im = Image.new('RGBA', (size, size))
    for y in range(size):
        for x in range(size):
            u, v = (x - size / 2 + .5) / (size / 2), (y - size / 2 + .5) / (size / 2)
            a = math.atan2(v, u)
            edge = .86 + sum(h * math.sin(n * a + q) for h, q, n in waves)
            away = math.hypot(u, v) / edge
            if away > 1:
                continue
            shine = math.hypot(u + .3, v + .35) < .22 or math.hypot(u + .02, v + .5) < .09
            colour = dark if away > .88 else light if shine else mid
            im.putpixel((x, y), (*paths.colour(colour), 235))
    return im


def cloud(evolved):
    """Steam, or the weather it becomes."""
    size = 48
    light, dark = ('E9FBFF', '9FD9E0') if not evolved else ('C8D4F0', '7A88B8')
    im = Image.new('RGBA', (size, size))
    puffs = [(24, 26, 15), (12, 28, 9), (36, 28, 10), (18, 17, 10), (31, 16, 11), (24, 36, 9)]
    for y in range(size):
        for x in range(size):
            if any(math.hypot(x - u + .5, y - v + .5) < r for u, v, r in puffs):
                lit = any(math.hypot(x - u + 2.5, y - v + 3.5) < r - 2 for u, v, r in puffs)
                im.putpixel((x, y), (*paths.colour(light if lit else dark), 210))
    return im


def spit():
    return disc(14, [(.3, 'FFFFFF'), (.62, 'FF7A9A'), (.98, 'D9264A')])


def crumb(size, colours):
    im = Image.new('RGBA', (size, size))
    half = size / 2
    for y in range(size):
        for x in range(size):
            away = abs(x - half + .5) + abs(y - half + .5)
            if away <= half:
                edge = away > half - 1.2
                colour = colours[2] if edge else colours[0] if x + y < size - 1 else colours[1]
                im.putpixel((x, y), (*paths.colour(colour), 255))
    return im


def pointer():
    im = Image.new('RGBA', (15, 13))
    d = ImageDraw.Draw(im)
    d.polygon([(0, 0), (14, 6), (0, 12)], fill=(0x2A, 0x1B, 0x2E, 255))
    d.polygon([(2, 3), (10, 6), (2, 9)], fill=(0xFF, 0xD6, 0x5A, 255))
    return im


def shadow(w, h):
    im = Image.new('RGBA', (w, h))
    ImageDraw.Draw(im).ellipse([0, 0, w - 1, h - 1], fill=(0x12, 0x0A, 0x20, 110))
    return im


# ---- the rooms

def nudge(colour, by):
    return tuple(max(0, min(255, int(c + by))) for c in colour)


def boards(size, colours, seed, long=48, wide=16):
    """Floorboards, with a grain and a nail here and there."""
    rough = random.Random(seed)
    im = Image.new('RGB', size)
    px = im.load()
    for row in range(size[1] // wide):
        start = (row % 2) * long // 2 + (row % 3) * 7
        for n in range(size[0] // long):
            base = nudge(paths.colour(rough.choice(colours)), rough.randint(-4, 4))
            grain = [(rough.randrange(2, wide - 2), rough.randrange(long), rough.randrange(8, 26)) for _ in range(4)]
            for v in range(wide):
                for u in range(long):
                    c = base
                    if v == 0:
                        c = nudge(base, 12)
                    if v == wide - 1 or u == long - 1:
                        c = nudge(base, -26)
                    if any(v == g and a <= u < a + b for g, a, b in grain):
                        c = nudge(base, -9)
                    if v in (3, wide - 4) and u == 2:
                        c = nudge(base, -34)
                    px[(start + n * long + u) % size[0], row * wide + v] = c
    return im


def tiles(size, light, dark, side=24):
    rough = random.Random(3)
    im = Image.new('RGB', size)
    px = im.load()
    for y in range(size[1]):
        for x in range(size[0]):
            u, v = x % side, y % side
            base = paths.colour(light if (x // side + y // side) % 2 else dark)
            if u in (0, side - 1) or v in (0, side - 1):
                base = nudge(base, -20)
            elif u == 1 or v == 1:
                base = nudge(base, 9)
            px[x, y] = base
    d = ImageDraw.Draw(im)
    for _ in range(3):
        x, y = rough.randrange(8, size[0] - 16), rough.randrange(8, size[1] - 16)
        c = nudge(im.getpixel((x, y)), -26)
        d.line([(x, y), (x + 5, y + 3), (x + 4, y + 8)], fill=c)
    return im


def lawn(size):
    rough = random.Random(8)
    im = Image.new('RGB', size, paths.colour('5C9A4A'))
    d = ImageDraw.Draw(im)
    for _ in range(26):
        x, y, w, h = rough.randrange(size[0]), rough.randrange(size[1]), rough.randrange(10, 26), rough.randrange(5, 12)
        for dx in (-size[0], 0, size[0]):
            for dy in (-size[1], 0, size[1]):
                d.ellipse([x + dx, y + dy, x + w + dx, y + h + dy], fill=paths.colour(rough.choice(['64A450', '558F44'])))
    px = im.load()
    for _ in range(230):
        x, y = rough.randrange(size[0]), rough.randrange(size[1])
        c = paths.colour(rough.choice(['7CBC5E', '7CBC5E', '447A3A']))
        for k in range(rough.randrange(2, 4)):
            px[(x + (k == 2)) % size[0], (y - k) % size[1]] = c
    for _ in range(9):
        x, y = rough.randrange(2, size[0] - 3), rough.randrange(2, size[1] - 3)
        petal = paths.colour(rough.choice(['FFF6D8', 'F7B9CB', 'FFD65A']))
        for dx, dy in ((0, -1), (-1, 0), (1, 0), (0, 1)):
            px[x + dx, y + dy] = petal
        px[x, y] = paths.colour('D9843C')
    return im


FLOOR = (192, 192)
ROOMS = {
    'living_room': lambda: boards(FLOOR, ['B8825A', 'B07A54', 'C08C62', 'AC7650'], seed=1),
    'kitchen': lambda: tiles(FLOOR, 'E4E0CC', '8FB8A8'),
    'attic': lambda: boards(FLOOR, ['8E7A6A', '867262', '988472', '7E6C5E'], seed=5, wide=24, long=64),
    'garden': lambda: lawn(FLOOR),
}


def night_of(im):
    """The same place without a light on."""
    a = np.asarray(im.convert('RGBA')).astype(float)
    grey = a[..., :3].mean(-1, keepdims=True)
    a[..., :3] = (a[..., :3] * .7 + grey * .3) * np.array([.46, .41, .66]) + np.array([12, 8, 26])
    return Image.fromarray(a.clip(0, 255).astype(np.uint8))


def rug(wool, pattern, edge):
    w, h = 120, 150
    im = Image.new('RGBA', (w, h))
    d = ImageDraw.Draw(im)
    wool, pattern, edge = map(paths.colour, (wool, pattern, edge))
    for x in range(4, w - 4, 3):
        d.line([(x, 0), (x, h - 1)], fill=(*nudge(pattern, 20), 255))
    d.rectangle([0, 4, w - 1, h - 5], fill=(*edge, 255))
    d.rectangle([3, 7, w - 4, h - 8], fill=(*wool, 255))
    d.rectangle([8, 12, w - 9, h - 13], outline=(*pattern, 255), width=2)
    for x in range(14, w - 14, 8):
        for y in (17, h - 19):
            d.polygon([(x, y), (x + 3, y - 3), (x + 6, y), (x + 3, y + 3)], fill=(*pattern, 255))
    for n, size in enumerate((44, 34, 22, 10)):
        cx, cy = w // 2, h // 2
        c = (edge, pattern, wool, pattern)[n]
        d.polygon([(cx - size * .8, cy), (cx, cy - size * 1.1), (cx + size * .8, cy), (cx, cy + size * 1.1)], fill=(*c, 255))
    for x, y in ((24, 34), (w - 25, 34), (24, h - 35), (w - 25, h - 35)):
        d.polygon([(x - 7, y), (x, y - 8), (x + 7, y), (x, y + 8)], fill=(*pattern, 255))
        d.rectangle([x - 1, y - 1, x + 1, y + 1], fill=(*wool, 255))
    px = im.load()
    for y in range(h):          # the weave
        for x in range(w):
            if (x + y) % 2 == 0 and px[x, y][3]:
                px[x, y] = (*nudge(px[x, y][:3], -7), 255)
    return im


def drawn(rows, size, span):
    return trimmed(paths.pixels(rows, size, span))


DECOR = {
    'living_room': [
        lambda: rug('B8505A', 'F0C890', '7A2E48'), lambda: rug('3F7F88', 'DCEBD8', '245060'),
        lambda: drawn([o('E0A860', 0, 0, 20, 15), p('4F8FC0', at((-12, -4), (-2, -9), (1, -2), (-9, 3)), 1.6), p('D9443C', at((3, 3), (12, -2), (14, 6), (6, 10)), 1.6),
                       p('6DAE7A', at((-8, 6), (-1, 4), (0, 10), (-6, 11)), 1.6)], 34, 50),
        lambda: drawn([p('5B7FC4', at((-22, -10), (12, -16), (18, 10), (-16, 17))), p(WHITE, at((-19, -9), (-2, -12), (3, 11), (-14, 14)), 1.6), p(WHITE, at((-2, -12), (12, -15), (17, 8), (3, 11)), 1.6),
                       s('9A8FB0', 1.6, 'M-14 -5L-4 -7M-13 0L-3 -2M-12 5L-2 3M3 -8L11 -10M4 -3L12 -5')], 34, 50),
    ],
    'kitchen': [
        lambda: drawn([o('6A9AA8', 0, 0, 23, 15), o('A8D4D8', 0, 0, 18, 10.5, 1.6), o('E8F4F0', 0, 0, 11, 5.5, 1.4)], 60, 50),
        lambda: drawn([p('F6F0E4', 'M-18 -8Q-4 -20 8 -12T20 4T4 16T-16 8Z', 1.8), o('F2B84B', 1, 0, 7, 6, 1.6), f('FFE9A8', round_(-1, -2, 2.4))], 32, 50),
        lambda: drawn([s(INK, 7, 'M4 4L20 18'), s('A8704A', 3, 'M4 4L20 18'), o('5B6A8A', -5, -5, 14), o('3A4460', -5, -5, 10, line=1.6), f('8FA0C0', 'M-12 -9Q-9 -13 -4 -13L-6 -10Z')], 36, 50),
        lambda: drawn([p('D9443C', at((-20, -14), (18, -16), (20, 14), (-18, 16)), 2), *[p(WHITE, at((x, y), (x + 8, y), (x + 8, y + 7), (x, y + 7)), .1) for x, y in ((-16, -12), (0, -12), (-8, -4), (8, -4), (-16, 4), (0, 4))]], 50, 50),
    ],
    'attic': [
        lambda: rug('6A5A86', 'B8A8C8', '3E3458'),
        lambda: drawn([s('CFC8DC', 1.4, 'M-24 -24L20 20M-24 0L0 -24M-24 -12L-12 -24M-24 14L14 -24M-24 -24L6 18M-24 -24L20 -4')], 60, 50),
        lambda: drawn([p('8A5A3E', 'M-22 -8Q-22 -18 -12 -18L12 -18Q22 -18 22 -8L22 16L-22 16Z'), s(INK, 2, 'M-22 -4L22 -4'), r('E0B050', -5, -8, 10, 9, 1.8), s('E0B050', 3, 'M-14 -17L-14 15M14 -17L14 15')], 42, 50),
        lambda: drawn([p('A8604A', at((-18, 8), (14, 8), (14, 16), (-18, 16)), 1.8), p('4F7F88', at((-14, 0), (18, 0), (18, 8), (-14, 8)), 1.8), p('C9A050', at((-17, -8), (11, -8), (11, 0), (-17, 0)), 1.8), s(WHITE, 1.4, 'M-14 12L10 12M-10 4L14 4M-13 -4L7 -4')], 34, 50),
    ],
    'garden': [
        lambda: drawn([p('6AB0C8', 'M-22 0Q-20 -14 -2 -13T22 -2T6 14T-22 0Z', 2.4), f('A8DCE8', 'M-14 -4Q-8 -9 0 -8L-4 -5Z'), p('5C9A4A', round_(8, 3, 6, 3), 1.4), o('F7B9CB', 8, 1, 3, 2.4, 1.2)], 90, 50),
        lambda: drawn([p('9A9AAA', 'M-18 10Q-18 -8 -4 -10T18 8L14 13L-14 13Z'), f('C8C8D4', 'M-13 4Q-12 -5 -4 -6L-6 0Z'), f('6A8A4A', 'M4 -8Q12 -6 14 0L6 -2Z')], 34, 50),
        lambda: drawn([s(INK, 5, 'M0 16L0 -2'), s('5E9A3E', 2, 'M0 16L0 -2'), p('5E9A3E', 'M0 10Q-10 10 -13 2Q-4 1 0 10Z', 1.6), *[o('E8708A', 9 * math.cos(a), -8 + 9 * math.sin(a), 5.4, line=1.6) for a in (0, 1.26, 2.51, 3.77, 5.03)], o('F2C14E', 0, -8, 4.6, line=1.6)], 32, 50),
        lambda: drawn([p('C9805A', at((-18, -12), (18, -12), (18, 12), (-18, 12))), *[p('E8A878', at((x, y), (x + 13, y), (x + 13, y + 8), (x, y + 8)), 1.4) for x, y in ((-15, -10), (1, -10), (-15, 2), (1, 2))]], 44, 50),
    ],
}


def put(im, part, x, y):
    im.alpha_composite(part, (0, 0) if x is None else (int(x - part.width / 2), int(y - part.height / 2)))


def card(room, foes):
    """What a night there looks like, for choosing."""
    w, h = 96, 72
    im = Image.new('RGBA', (w, h))
    floor = ROOMS[room]().convert('RGBA')
    im.alpha_composite(floor.crop((0, 0, w, h)))
    put(im, DECOR[room][0]().crop((0, 0, 96, 60)), 46, 40)
    im = night_of(im)
    light = np.asarray(im).astype(float)
    yy, xx = np.mgrid[0:h, 0:w]
    glow = np.clip(1.15 - np.hypot((xx - 48) / 44, (yy - 40) / 34), 0, 1)
    glow = np.floor(glow * 5) / 5
    light[..., :3] = light[..., :3] * (.6 + glow[..., None] * .7) + glow[..., None] * np.array([34, 18, 0])
    im = Image.fromarray(light.clip(0, 255).astype(np.uint8))
    for (name, x, y) in foes:
        put(im, foe(name)[0], x, y)
    return im


FOE_SIZES = {'slow': (28, 41), 'quick': (26, 40), 'heavy': (34, 41), 'zigzag': (28, 44)}
# The middle between the eyes, which is all there is to see of them in the dark.
EYES = {'slow': (0, -7), 'quick': (0, -7), 'heavy': (0, -6), 'zigzag': (0, -4)}
OWN_EYES = {
    'leftovers_slow': (0, 0), 'leftovers_quick': (1, -1), 'leftovers_heavy': (1, 1), 'leftovers_zigzag': (0, -4),
    'crawlers_slow': (11, -16), 'crawlers_quick': (0, -8), 'crawlers_heavy': (15, -6), 'crawlers_zigzag': (10, -1),
}


def foe_drawing(name):
    company, kind = name.split('_')
    art = COMPANIES[company][kind]
    return kind, paths.pixels(FOES.get(art) or OLD[art], *FOE_SIZES[kind])


def foe(name):
    kind, im = foe_drawing(name)
    return flaps(im) if kind == 'zigzag' else steps(im)


def eyes(name):
    kind, im = foe_drawing(name)
    size, span = FOE_SIZES[kind]
    x, y = OWN_EYES.get(name, EYES[kind])
    left, top, _, _ = im.getbbox()
    return round(im.width / 2 + x * size / span) - left + 1, round(im.height / 2 + y * size / span) - top + 1


CARDS = {
    'living_room': [('dust_slow', 16, 24), ('dust_quick', 80, 26), ('ghosts_slow', 20, 56), ('dust_heavy', 76, 56)],
    'kitchen': [('leftovers_slow', 16, 24), ('leftovers_quick', 80, 24), ('leftovers_heavy', 74, 54), ('leftovers_zigzag', 22, 54)],
    'attic': [('ghosts_quick', 16, 24), ('ghosts_slow', 80, 26), ('ghosts_zigzag', 22, 54), ('dust_zigzag', 76, 54)],
    'garden': [('crawlers_slow', 18, 24), ('crawlers_zigzag', 78, 22), ('crawlers_heavy', 74, 54), ('crawlers_quick', 20, 54)],
}


def feet(im, up=0):
    return [(im.width // 2, im.height - up)]


def middle(im):
    return [(im.width // 2, im.height // 2)]


def heroes():
    out = []
    for name, art in HEROES.items():
        span = {'ghost': 52, 'duke': 84, 'landlord': 52}.get(art, 41)
        for frame, im in enumerate(steps(paths.pixels(OLD[art], 34, span))):
            out.append((f'hero_{name}_{frame}', im, feet(im)))
    for frame, step in enumerate((1, 5)):
        im = trimmed(fatima.fatima(step))
        out.append((f'hero_fatima_{frame}', im, feet(im)))
    return out


def sheet():
    out = heroes()
    for company, kinds in COMPANIES.items():
        for kind in kinds:
            for frame, im in enumerate(foe(f'{company}_{kind}')):
                out.append((f'foe_{company}_{kind}_{frame}', im, [*middle(im), eyes(f'{company}_{kind}')]))
    for name in ('big_bun', 'left_sock', 'duke'):
        im = trimmed(paths.pixels(OLD[name], 72, 84 if name == 'duke' else 80))
        out.append((f'boss_{name}', im, middle(im)))
    for name, rows in BOSSES.items():
        im = trimmed(paths.pixels(rows, 78, 92))
        out.append((f'boss_{name}', im, middle(im)))
    im = trimmed(paths.pixels(OLD['duke_asleep'], 72, 84))
    out.append(('duke_asleep', im, middle(im)))
    for group, names in (('weapon', WEAPONS), ('item', ITEMS), ('idea', IDEAS), ('upgrade', UPGRADES)):
        for name, art in names.items():
            im = coffee_pool(False, 28) if art == 'spill' else icon(art)
            out.append((f'{group}_{name}', im, middle(im)))
    for name, art in LOOT.items():
        im = icon(art, 12 if name == 'button' else 26 if name == 'chest' else 20)
        out.append((f'loot_{name}', im, middle(im)))
    for name, art in (('polish', 'item_polish'), ('chest_open', 'chest_open')):
        im = icon(art)
        out.append((name, im, middle(im)))
    for n, art in enumerate(('crate', 'vase', 'lamp')):
        im = trimmed(paths.pixels(THINGS[art], 26, 46))
        out.append((f'box_{n}', im, middle(im)))
    for name, art, size in (('shot_spines', 'spine', 14), ('shot_marbles_0', 'marble_sky', 13), ('shot_marbles_1', 'marble_coral', 13),
                            ('shot_marbles_2', 'marble_leaf', 13), ('shot_toast', 'toast', 19), ('shot_hanger', 'hanger', 24), ('duck', 'duck', 18)):
        im = icon(art, size)
        out.append((name, im, middle(im)))
    # A fork that flies to the right, as everything thrown does before it is turned.
    im = trimmed(paths.pixels(THINGS['fork'], 24, 50)).transpose(Image.Transpose.ROTATE_270)
    out.append(('shot_forks', im, middle(im)))
    im = trimmed(paths.pixels(THINGS['robot'], 28, 50))
    out.append(('robot', im, middle(im)))
    for frame in range(3):
        im = flame(frame)
        out.append((f'flame_{frame}', im, middle(im)))
    for name, evolved in (('pool', False), ('pool_evolved', True)):
        im = coffee_pool(evolved)
        out.append((name, im, middle(im)))
    for name, evolved in (('cloud', False), ('cloud_evolved', True)):
        im = cloud(evolved)
        out.append((name, im, middle(im)))
    im = trimmed(paths.pixels(OLD['gear_crown'], 22, 34))
    out.append(('crown', im, feet(im)))
    crumbs = {'small': (7, ('CFF4FF', '6CC4F0', '2A5A9A')), 'middle': (9, ('D8FFC0', '7CDC6A', '2E7A4A')), 'big': (12, ('FFD0E0', 'FF6A9A', '9A2A5E'))}
    for name, (size, colours) in crumbs.items():
        im = crumb(size, colours)
        out.append((f'crumb_{name}', im, middle(im)))
    for name, im in (('spit', spit()), ('pointer', pointer()), ('shadow', shadow(20, 8)), ('shadow_big', shadow(46, 16))):
        out.append((name, im, middle(im)))
    for room, floor in ROOMS.items():
        day = floor().convert('RGBA')
        out.append((f'floor_{room}_day', day, [(0, 0)]))
        out.append((f'floor_{room}_night', night_of(day), [(0, 0)]))
        for n, draw in enumerate(DECOR[room]):
            im = draw()
            out.append((f'decor_{room}_{n}_day', im, [(0, 0)]))
            out.append((f'decor_{room}_{n}_night', night_of(im), [(0, 0)]))
        out.append((f'card_{room}', card(room, CARDS[room]), [(0, 0)]))
    return out
