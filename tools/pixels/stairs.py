"""Up the Stairs: its cards, what is on the shelf, who guards a stair, and the house itself."""
import colorsys
import math
import random
import re
from pathlib import Path

from PIL import Image, ImageDraw

import belongings
import paths

HERE = Path(__file__).resolve().parent
COMMON = HERE.parents[1] / 'shared/games/common/src/commonMain/composeResources/files/sprites'
OLD = {
    **paths.read(COMMON / 'cast.txt'),
    **paths.read(COMMON / 'guests.txt'),
    **paths.read(HERE / 'drawings/stairs.txt'),
}

# Drawn before, by the name they have on their sheet and how much larger they are here.
CHARMS = {
    'wooden_spoon': ('item_spoon', 1.25), 'cactus_flower': ('flower', 1), 'tea_cosy': ('gear_cosy', 1.3),
    'spare_bulb': ('bulb', 1), 'dustpan': ('pan', 1), 'candle': ('candle', 1), 'mittens': ('item_hands', 1.2),
    'servants_bell': ('gear_bell', 2.4), 'stair_rug': ('rug', 1), 'jam': ('jam', 1), 'odd_sock': ('sock', 1.3),
    'slippers': ('item_slippers', 1.2), 'tooth': ('tooth', 1), 'bow_tie': ('gear_bow', 2),
    'thimble': ('gear_thimble', 1.9), 'spring': ('item_spring', 1.2), 'nightcap': ('gear_nightcap', 1.3),
    'parcel': ('parcel', 1), 'fairy_lights': ('item_lights', 1), 'die': ('arc_cream', 1),
    'rabbit': ('zoo_cream', 0.95), 'toast': ('toast', 1.7), 'biscuit': ('item_biscuit', 1.5), 'token': ('token', 1),
    'magnet': ('item_magnet', 1.25), 'paper_clip': ('clip', 1), 'mothball': ('mothball', 1),
    'octopus': ('zoo_plum', 1), 'duck': ('duck', 1.2), 'chick': ('zoo_mustard', 1), 'honey': ('item_honey', 1.2),
    'mug': ('mug', 1), 'key': ('key', 1), 'rubber_band': ('band', 1), 'dust_bunny': ('bunny', 1.1),
    'last_guest': ('boo_leaf', 1), 'pepper': ('pepper', 1.15), 'music_box': ('music', 1),
    'family_portrait': ('photo', 1), 'opera_glasses': ('opera', 1), 'moon': ('boo_mustard', 1),
    'egg_timer': ('timer', 1), 'polish': ('item_polish', 1.3), 'old_coin': ('arc_mustard', 1),
    'jumble_sale': ('tag', 1), 'whale': ('zoo_sky', 1), 'ladder': ('ladder', 1), 'frog': ('zoo_leaf', 1),
    'colour_run': ('washer', 1), 'house_party': ('party', 1), 'sunglasses': ('shades', 1), 'watering_can': ('can', 1),
    'rocket': ('odd_coral', 1), 'bat': ('boo_plum', 1), 'duster': ('item_duster', 1.15), 'clover': ('clover', 1),
    'shoebox': ('shoebox', 1), 'looking_glass': ('glass', 1), 'crown': ('gear_crown', 2), 'two_sheets': ('sheets', 1),
    'knocker': ('knocker', 1), 'banister': ('banister', 1), 'heart': ('arc_coral', 1),
    'candelabra': ('candelabra', 1), 'shield': ('odd_mustard', 1), 'teddy': ('plush', 0.7),
    'cuckoo_clock': ('clock', 1), 'carpet_bag': ('bag', 1), 'sewing_box': ('sewing', 1),
    'sleeping_duke': ('duke_asleep', 0.68), 'lodger': ('odd_leaf', 1), 'large_friend': ('big_bun_calm', 0.68),
}

TREATS = {
    'carbon_paper': ('carbon', 1), 'pedal_bin': ('bin', 1), 'cactus_juice': ('juice', 1), 'cold_tea': ('cold_tea', 1),
    'lamp_oil': ('oil', 1), 'floor_wax': ('wax', 1), 'yeast': ('yeast', 1), 'hand_mirror': ('mirror', 1),
    'starch': ('starch', 1), 'hot_sauce': ('sauce', 1), 'needle_and_thread': ('needle', 1),
    'porcelain_glaze': ('glaze', 1), 'ouija_board': ('ouija', 1), 'gold_leaf': ('gold', 1),
    'woolly_jumper': ('jumper', 1), 'piggy_bank': ('piggy', 1), 'mystery_parcel': ('mystery', 1),
    'second_wind': ('wind', 1),
}

GUARDS = {
    'dust': ('bunny', 2), 'sock': ('sock', 2), 'clump': ('clump', 2), 'moth': ('moth', 1.8),
    'sheet': ('boo_cream', 1.5), 'something_large': ('big_bun', 1),
}

RULES = {
    'suit_ignored': ('picture', 1), 'first_hand_halved': ('duke', 1), 'faces_hidden': ('odd_cream', 1.5),
    'no_kind_twice': ('cabinet', 1), 'one_kind_only': ('left_sock', 1), 'five_cards_only': ('bulbs_0', 1),
    'no_swaps': ('coffin', 1.5), 'two_hands': ('boo_coral', 1.4), 'smaller_hand': ('under', 1), 'toll': ('purse', 1),
    'half_value': ('steam', 1.6), 'cards_taken': ('odd_plum', 1.4), 'small_cards_asleep': ('nanny', 1),
    'kinds_forgotten': ('eye', 1.6), 'more_points': ('big_bun', 1.25), 'charm_naps': ('ghost', 1),
    'suit_changes': ('landlord', 1), 'charms_nap': ('boo_cream', 1.7), 'double_points': ('stair', 1),
}

HEROES = {
    'moss': 'moss', 'pip': 'pip', 'wick': 'wick', 'bram': 'bram', 'duke': 'duke', 'ghost': 'ghost',
    'sock': 'left_sock', 'landlord': 'landlord',
}

GHOSTLY = {
    'possession', 'fading_photo', 'bonfire', 'masquerade', 'family_reunion', 'matching_coats', 'last_will',
    'penthouse_key', 'long_night', 'seance', 'gold_wax', 'red_wax', 'blue_wax', 'purple_wax', 'good_varnish',
}

# Two of them share a drawing, because the second one is more of the first.
PAIRS = [
    ('longer_table', 'longest_table'), ('sale_sign', 'clearance_sign'), ('revolving_door', 'motor'),
    ('varnish', 'more_varnish'), ('deep_pockets', 'chimney_letterbox'), ('handrail', 'second_handrail'),
    ('laundry_chute', 'dumb_waiter'), ('savings_jar', 'wall_safe'), ('blank_wall', 'false_wall'),
    ('card_table', 'banquet_table'), ('basement', 'cellar'), ('complaints_box', 'tenants_union'),
]
RULES_OF_CHARMS = HERE.parents[1] / 'shared/games/upstairs/src/commonMain/kotlin/com/eyther/lumbridge/games/upstairs'


def rarities():
    """How rare each charm is, which is the colour of its frame."""
    text = (RULES_OF_CHARMS / 'domain/CharmCatalogue.kt').read_text()
    return {name.lower(): rarity for name, rarity in re.findall(r'CharmDomain\.(\w+) ->\s+(common|uncommon|rare|odd)\(', text)}


INK = (0x1E, 0x14, 0x26)
CARD = (40, 56)
CHARM = (40, 46)


def hx(word):
    return paths.colour(word.lstrip('#'))


def old(name, size, scale=1.0, span=50):
    return paths.pixels(OLD[name], size, span / scale)


def new(rows, size):
    return paths.pixels(rows, size, 50)


# ---- cards

FONT = {
    '2': ['.####..', '##..##.', '....##.', '...##..', '..##...', '.##....', '######.'],
    '3': ['#####..', '....##.', '....##.', '.####..', '....##.', '....##.', '#####..'],
    '4': ['...###.', '..####.', '.##.##.', '##..##.', '#######', '....##.', '....##.'],
    '5': ['######.', '##.....', '#####..', '....##.', '....##.', '##..##.', '.####..'],
    '6': ['..###..', '.##....', '##.....', '#####..', '##..##.', '##..##.', '.####..'],
    '7': ['######.', '....##.', '...##..', '...##..', '..##...', '..##...', '..##...'],
    '8': ['.####..', '##..##.', '##..##.', '.####..', '##..##.', '##..##.', '.####..'],
    '9': ['.####..', '##..##.', '##..##.', '.#####.', '....##.', '...##..', '.###...'],
    '10': ['##..###.', '##.##.##', '##.##.##', '##.##.##', '##.##.##', '##.##.##', '##..###.'],
    'A': ['..###..', '.##.##.', '##...##', '##...##', '#######', '##...##', '##...##'],
    'K': ['##..##.', '##.##..', '####...', '###....', '####...', '##.##..', '##..##.'],
    'Q': ['.####..', '##..##.', '##..##.', '##..##.', '##.###.', '##..##.', '.###.##'],
    'J': ['...###.', '....##.', '....##.', '....##.', '....##.', '##..##.', '.####..'],
    'V': ['##...##', '##...##', '##...##', '.##.##.', '.##.##.', '..###..', '...#...'],
    'D': ['#####..', '##..##.', '##...##', '##...##', '##...##', '##..##.', '#####..'],
    'R': ['#####..', '##..##.', '##..##.', '#####..', '####...', '##.##..', '##..##.'],
}
PIPS = {
    'moss': ['...##...', '...##...', '#..##...', '#..##..#', '#####..#', '...#####', '...##...', '...##...'],
    'pip': ['...##...', '..####..', '.######.', '.######.', '########', '........', '########', '########'],
    'wick': ['..####..', '.######.', '########', '########', '.######.', '..####..', '........', '..####..'],
    'bram': ['......##', '.....##.', '....##..', '..###...', '.####...', '######..', '#####...', '#.#.#...'],
}
SUITS = {        # what the letters are, the lighter colour beside it, and what a face stands in front of
    'moss': ('#2f7a38', '#58ab55', '#cfe8b4', '#8fc27a'), 'pip': ('#14707c', '#2fa0a6', '#c4ece6', '#74c4c0'),
    'wick': ('#a8620c', '#e09a24', '#ffe9b0', '#f0c060'), 'bram': ('#ad3226', '#dc5c44', '#fbd0bc', '#ee9a80'),
}
SPOTS = {
    2: [(1, 0), (1, 6)], 3: [(1, 0), (1, 3), (1, 6)], 4: [(0, 0), (2, 0), (0, 6), (2, 6)],
    5: [(0, 0), (2, 0), (1, 3), (0, 6), (2, 6)], 6: [(0, 0), (2, 0), (0, 3), (2, 3), (0, 6), (2, 6)],
    7: [(0, 0), (2, 0), (0, 3), (2, 3), (0, 6), (2, 6), (1, 1.5)],
    8: [(0, 0), (2, 0), (0, 3), (2, 3), (0, 6), (2, 6), (1, 1.5), (1, 4.5)],
    9: [(0, 0), (2, 0), (0, 2), (2, 2), (0, 4), (2, 4), (0, 6), (2, 6), (1, 3)],
    10: [(0, 0), (2, 0), (0, 2), (2, 2), (0, 4), (2, 4), (0, 6), (2, 6), (1, 1), (1, 5)],
}
NUMBERS = dict(zip(['two', 'three', 'four', 'five', 'six', 'seven', 'eight', 'nine', 'ten'], range(2, 11)))
# How far down over the head each of them is worn.
HATS = {'jack': 5, 'queen': 4, 'king': 3}


def bits(rows, colour):
    im = Image.new('RGBA', (max(map(len, rows)), len(rows)))
    for y, row in enumerate(rows):
        for x, c in enumerate(row):
            if c == '#':
                im.putpixel((x, y), (*colour, 255))
    return im


def pip(suit):
    dark, light = hx(SUITS[suit][0]), hx(SUITS[suit][1])
    im = bits(PIPS[suit], light)
    for y in range(8):
        for x in range(8):
            if im.getpixel((x, y))[3] and (y == 7 or x == 7 or not im.getpixel((x, y + 1))[3] or not im.getpixel((x + 1, y))[3]):
                im.putpixel((x, y), (*dark, 255))
    return im


def plate(size, colour, edge=INK, round_=3):
    """A rounded card with a light rim at the top left and a dark one at the bottom right."""
    w, h = size
    im = Image.new('RGBA', size)
    cut = [round_ - n for n in range(1, round_)] + [0]
    corner = lambda x, y: min(y, h - 1 - y) < len(cut) and min(x, w - 1 - x) < cut[min(y, h - 1 - y)] - (min(y, h - 1 - y) > 0)
    inside = lambda x, y: 0 <= x < w and 0 <= y < h and not corner(x, y)
    for y in range(h):
        for x in range(w):
            if not inside(x, y):
                continue
            near = [inside(x + a, y + b) for a, b in ((-1, 0), (1, 0), (0, -1), (0, 1))]
            if not all(near):
                c = edge
            elif not inside(x + 2, y) or not inside(x, y + 2):
                c = paths.shaded(colour)
            elif not inside(x - 2, y) or not inside(x, y - 2):
                c = paths.lit(colour)
            else:
                c = colour
            im.putpixel((x, y), (*c, 255))
    return im


def paste(im, part, x, y):
    im.alpha_composite(part, (int(x), int(y)))


def on(im, x, y, w, h, draw):
    """Colours what is there already, where [draw] gives a colour."""
    for v in range(y, y + h):
        for u in range(x, x + w):
            c = draw(u, v)
            if c and im.getpixel((u, v))[3]:
                im.putpixel((u, v), (*c, 255))


def paper(trim=None):
    base = {'starched': '#d3e6f8', 'spiced': '#ffd2b0', 'patchwork': '#f6dcea', 'porcelain': '#f7fbff',
            'haunted': '#dccdf2', 'gilded': '#ffdc78', 'cosy': '#c2e6da'}.get(trim, '#fbf1dc')
    im = plate(CARD, hx(base))
    w, h = CARD
    dice = random.Random(5)
    if trim == 'starched':
        on(im, 3, 3, w - 6, h - 6, lambda x, y: hx('#ffffff') if (x - y) % 14 in (0, 1, 2) else hx('#bcd6ee') if (x - y) % 14 == 7 else None)
    if trim == 'spiced':
        for _ in range(26):
            x, y = dice.randrange(4, w - 5), dice.randrange(4, h - 5)
            on(im, x, y, 2, 1, lambda *_: hx(dice.choice(['#f07a48', '#e8483f', '#f2a53a'])))
    if trim == 'patchwork':
        cloth = ['#f6b8d0', '#ffe3a0', '#b8dcf0', '#c8e6b0', '#e2c8f0', '#ffd0b0']
        on(im, 2, 2, w - 4, h - 4, lambda x, y: hx('#a8708c') if (x % 12 == 1 and y % 3) or (y % 13 == 1 and x % 3) else hx(cloth[(x // 12 * 2 + y // 13 * 5) % 6]))
    if trim == 'porcelain':
        on(im, 3, 3, w - 6, h - 6, lambda x, y: hx('#3f6fc0') if x in (4, w - 5) or y in (4, h - 5) else hx('#a9c4ee') if min(x - 4, w - 5 - x) == 2 and y % 4 < 2 or min(y - 4, h - 5 - y) == 2 and x % 4 < 2 else None)
        d = ImageDraw.Draw(im)
        d.line([(w - 3, 20), (w - 9, 24), (w - 8, 29), (w - 14, 33)], fill=(*hx('#7d8fb0'), 255))
    if trim == 'haunted':
        on(im, 3, 3, w - 6, h - 6, lambda x, y: hx('#c3aee6') if math.sin(x * .5 + math.sin(y * .21) * 3) > .55 else hx('#efe6fb') if math.sin(x * .5 + math.sin(y * .21) * 3) < -.86 else None)
    if trim == 'gilded':
        on(im, 3, 3, w - 6, h - 6, lambda x, y: hx('#fff6c8') if (x + y) % 23 in (0, 1, 2, 3) else hx('#f0b83e') if (x + y) % 23 in (9, 13) else None)
    if trim == 'cosy':
        on(im, 3, 3, w - 6, h - 6, lambda x, y: hx('#8fcfbc') if (y + (x % 6 if x % 6 < 3 else 6 - x % 6)) % 5 == 0 else hx('#e8f7f0') if (y + (x % 6 if x % 6 < 3 else 6 - x % 6)) % 5 == 2 else None)
    return im


def halo(im, colour):
    """A ring of one pixel, so that a mark stands out on any paper."""
    out = Image.new('RGBA', (im.width + 2, im.height + 2))
    for y in range(im.height):
        for x in range(im.width):
            if im.getpixel((x, y))[3]:
                for a, b in ((0, 1), (2, 1), (1, 0), (1, 2)):
                    out.putpixel((x + a, y + b), (*colour, 255))
    out.alpha_composite(im, (1, 1))
    return out


def hat(rank):
    if rank == 'king':
        im = old('gear_crown', 19, 1.9)
    elif rank == 'queen':
        silver = {'F2C14E': 'E4ECF4', 'C99216': '9FB0C8'}
        im = new([' '.join(silver.get(word, word) for word in row.split(' ')) for row in belongings.CHARMS['tiara']], 17)
    else:
        im = old('gear_bow', 13, 1.8)
    return im.crop(im.getbbox())


def face(rank, suit):
    """What is on a card beside its letter, on nothing, so that any paper can be under it."""
    im = Image.new('RGBA', CARD)
    dark, light, pale, back = (hx(c) for c in SUITS[suit])
    mark = pip(suit)
    white = hx('#fffaf0')
    if rank in NUMBERS:
        n = NUMBERS[rank]
        gap = 38 / 6
        for column, row in SPOTS[n]:
            one = halo(mark, white)
            paste(im, one, 12 + column * 8, 4 + round(row * gap))
    elif rank == 'ace':
        d = ImageDraw.Draw(im)
        for n in range(12):
            q = n * math.pi / 6
            d.line([(25 + 11 * math.cos(q), 30 + 11 * math.sin(q)), (25 + 15 * math.cos(q), 30 + 15 * math.sin(q))], fill=(*light, 255))
        big = new(belongings.SUITS[suit], 24)
        paste(im, halo(big, white), 12, 17)
    else:
        d = ImageDraw.Draw(im)
        d.rectangle([12, 5, 36, 50], fill=(*pale, 255), outline=(*dark, 255))
        for y in range(6, 50):
            for x in range(13, 36):
                if (x + y) % 6 == 0 and (x - y) % 6 == 0 or y > 40:
                    im.putpixel((x, y), (*back, 255))
        body = old(suit, 30, 1.0)
        # Whoever is on it stays inside the picture.
        paste(im, body.crop((4, 0, 27, 30)), 13, 20)
        worn = hat(rank)
        top = min(y for y in range(30) for x in range(8, 22) if body.getpixel((x, y))[3])
        paste(im, worn, 24 - worn.width // 2, max(20 + top - worn.height + HATS[rank], 7))
        paste(im, halo(mark, white), 27, 41)
    paste(im, mark, 3, 13)
    return im


def back():
    im = plate(CARD, hx('#35356b'))
    on(im, 4, 4, 32, 48, lambda x, y: hx('#e8a94a') if x in (4, 35) or y in (4, 51) else hx('#4b4b8c') if (x + y) % 8 < 2 or (x - y) % 8 < 2 else None)
    paste(im, halo(old('eye', 24, 1.3), hx('#e8a94a')), 7, 15)
    return im


def ring(size, colour='#ffd766'):
    w, h = size
    outer = plate((w + 4, h + 4), hx(colour), hx('#7a4a1c'), 4)
    hole = plate((w, h), hx('#000000'), hx('#000000'), 3)
    for y in range(h):
        for x in range(w):
            if hole.getpixel((x, y))[3]:
                outer.putpixel((x + 2, y + 2), (0, 0, 0, 0))
    return outer


def veil(size):
    im = plate(size, (0x12, 0x1A, 0x26), (0x12, 0x1A, 0x26))
    im.putalpha(im.getchannel('A').point(lambda v: v * 6 // 10))
    return im


# ---- finishes, which move

FRAMES = 6


def finish(kind, size, frame):
    w, h = size
    shape = plate(size, (0, 0, 0), INK)
    im = Image.new('RGBA', size)
    dice = random.Random(3)
    glints = [(dice.randrange(2, w - 2), dice.randrange(2, h - 2), dice.randrange(FRAMES), dice.choice(['#ffffff', '#ffe08a', '#f7a6d8', '#8fe6ff'])) for _ in range(26)]
    for y in range(1, h - 1):
        for x in range(1, w - 1):
            if not shape.getpixel((x, y))[3]:
                continue
            t = (x + y * .55) / (w + h * .55)
            if kind == 'lacquered':
                k = (t * 2 - frame / FRAMES) % 1
                c = (*hx('#dff4ff'), 175) if k < .07 or .12 < k < .15 else (*hx('#5fb4ff'), 74)
            elif kind == 'rainbow':
                r, g, b = colorsys.hsv_to_rgb((t * 1.3 - frame / FRAMES) % 1, .75, 1)
                c = (int(r * 255), int(g * 255), int(b * 255), 84 if (x + y) % 2 else 58)
            else:
                c = (*hx('#ff86c8'), 34)
            im.putpixel((x, y), c)
    if kind == 'glitter':
        for x, y, n, colour in glints:
            age = (frame + n) % FRAMES
            if age < 3:
                im.putpixel((x, y), (*hx(colour), 255))
            if age == 1:
                for a, b in ((-1, 0), (1, 0), (0, -1), (0, 1)):
                    if 0 < x + a < w - 1 and 0 < y + b < h - 1:
                        im.putpixel((x + a, y + b), (*hx(colour), 200))
    return im


def see_through(size):
    """Only its edge is still there."""
    w, h = size
    edge = plate(size, (1, 1, 1), hx('#ffffff'))
    im = Image.new('RGBA', size)
    for y in range(h):
        for x in range(w):
            p = edge.getpixel((x, y))
            if p[:3] == (255, 255, 255) and (x + y) % 6 < 3:
                im.putpixel((x, y), (*hx('#e6fbff'), 255))
    return im


# ---- what lies on the table

FRAMES_OF = {
    'common': ('#5f8fa0', '#9fd0d8', '#dff2ea'), 'uncommon': ('#4f9a5a', '#a4d88a', '#eaf6cf'),
    'rare': ('#c2503b', '#f59a7c', '#ffe3cc'), 'odd': ('#7a5bc2', '#c3a2f0', '#efe2ff'),
}


def picture_card(art, colours, size=CHARM, rays=False):
    dark, light, pale = (hx(c) for c in colours)
    w, h = size
    im = plate(size, dark)
    inner = Image.new('RGBA', (w - 8, h - 8))
    for y in range(h - 8):
        for x in range(w - 8):
            q = y / (h - 8) + ((x + y) % 2) * .06
            c = pale if q < .55 else light
            if rays and int((math.atan2(y - (h - 8) / 2, x - (w - 8) / 2) + math.pi) * 6 / math.pi) % 2:
                c = paths.mix(c, light, .5)
            inner.putpixel((x, y), (*c, 255))
    for x, y in ((0, 0), (w - 9, 0), (0, h - 9), (w - 9, h - 9)):
        inner.putpixel((x, y), (*dark, 255))
    paste(im, inner, 4, 4)
    paste(im, art, (w - art.width) // 2, (h - art.height) // 2)
    return im


def tarot(art):
    im = picture_card(art, ('#6b4a8f', '#b89ad8', '#f0e2ff'), rays=True)
    d = ImageDraw.Draw(im)
    for x, y in ((3, 3), (36, 3), (3, 42), (36, 42)):
        d.point((x, y), fill=(*hx('#ffd766'), 255))
    return im


def ticket(art, more):
    im = picture_card(art, ('#9a6430', '#f0c98a', '#fff0cc') if not more else ('#a8621c', '#ffc75a', '#fff2b8'))
    for y in range(6, CHARM[1] - 5, 6):
        for x in (0, CHARM[0] - 1):
            for a in range(2):
                im.putpixel((x if a == 0 else (1 if x == 0 else x - 1), y), (0, 0, 0, 0) if a == 0 else (*INK, 255))
    if more:
        paste(im, new([belongings.o('E8483F', 0, 0, 20), belongings.s('FFFFFF', 7, 'M0 -11L0 11M-11 0L11 0')], 13), 26, 1)
    return im


def seal(colour):
    return new([belongings.p(colour, belongings.star(0, 0, 23, .82, 9)), belongings.f('FFFFFF', belongings.round_(-6, -7, 5, 4)),
                belongings.s(belongings.INK, 4, 'M-6 6Q0 11 7 5')], 12)


STICKERS = {
    'stuck': [belongings.p('9AD86A', 'M-20 -4Q-18 -20 -4 -17Q8 -24 16 -10Q24 2 14 8L14 18L8 18L8 9L0 10L0 21L-7 21L-7 8Q-20 10 -20 -4Z', 3), belongings.f('E6FFC8', belongings.round_(-7, -9, 5, 3))],
    'fading': [belongings.r('B87A46', -15, -21, 30, 7, 3), belongings.r('B87A46', -15, 14, 30, 7, 3), belongings.p('DDEFF6', 'M-11 -14L11 -14L2 0L11 14L-11 14L-2 0Z', 3), belongings.f('F2C14E', 'M-8 13L0 5L8 13Z')],
    'rented': [belongings.p('F2C14E', 'M-20 -8L-6 -20L19 -14L20 14L-14 19Z', 3), belongings.f(belongings.INK, belongings.round_(-9, -8, 3.4)), belongings.s('C2503B', 5, 'M-1 8L12 6M-2 -1L12 -3')],
}


# ---- the house

def wallpaper():
    """Goes on in every direction."""
    w, h = 32, 40
    im = Image.new('RGB', (w, h), hx('#1c3f4a'))
    d = ImageDraw.Draw(im)
    for x in (0, 1, 16, 17):
        d.line([(x, 0), (x, h)], fill=hx('#214852'))
    for x, y in ((8, 10), (24, 30)):
        d.polygon([(x, y - 7), (x + 4, y), (x, y + 7), (x - 4, y)], fill=hx('#255058'))
        d.polygon([(x, y - 4), (x + 2, y), (x, y + 4), (x - 2, y)], fill=hx('#1c3f4a'))
        d.point([(x, y), (x, y - 9), (x, y + 9), (x - 6, y), (x + 6, y)], fill=hx('#3a6a68'))
    return im.convert('RGBA')


def scene():
    """The bottom of the stairs, at night."""
    w, h = 220, 104
    im = Image.new('RGBA', (w, h))
    paper_ = wallpaper()
    for y in range(0, h, 40):
        for x in range(0, w, 32):
            im.paste(paper_, (x, y))
    d = ImageDraw.Draw(im)
    # A window with the moon in it.
    d.rectangle([16, 10, 56, 58], fill=hx('#2a1b2e'))
    for y in range(12, 57):
        for x in range(18, 55):
            t = (y - 12) / 45 + ((x + y) % 2) * .05
            im.putpixel((x, y), (*(hx('#1b2350') if t < .35 else hx('#2e3a7a') if t < .7 else hx('#55509c')), 255))
    d.ellipse([33, 17, 47, 31], fill=hx('#fff0c0'))
    d.ellipse([36, 20, 39, 23], fill=hx('#e8cf98'))
    d.ellipse([41, 25, 43, 27], fill=hx('#e8cf98'))
    for x, y in ((22, 18), (27, 34), (50, 40), (24, 46), (44, 47)):
        im.putpixel((x, y), (*hx('#ffffff'), 255))
    for box in ([35, 12, 37, 56], [18, 33, 54, 35], [14, 57, 58, 60]):
        d.rectangle(box, fill=hx('#7b4a3a'))
        d.line([(box[0], box[1]), (box[2], box[1])], fill=hx('#b0704c'))
    for x, side in ((10, 1), (52, -1)):
        d.polygon([(x, 6), (x + 11, 6), (x + (6 if side > 0 else 9), 34), (x + (4 if side > 0 else 11), 64), (x, 64)] if side > 0 else
                  [(x, 6), (x + 11, 6), (x + 11, 64), (x + 6, 64), (x + 4, 34)], fill=hx('#a03a48'))
        for k in (3, 7):
            d.line([(x + k, 7), (x + k + side, 60)], fill=hx('#7c2a40'))
    d.rectangle([6, 4, 66, 6], fill=hx('#e8b04a'))
    # The skirting and the floor.
    d.rectangle([0, 82, w, 88], fill=hx('#3a2432'))
    d.line([(0, 82), (w, 82)], fill=hx('#6b4250'))
    for y in range(89, h):
        for x in range(w):
            board = (y - 89) // 5
            seam = (x + board * 37) % 46 == 0 or (y - 89) % 5 == 4
            im.putpixel((x, y), (*hx('#4a2c30' if seam else '#6e4238' if (x * 7 + board * 13) % 9 else '#7d4c3e'), 255))
    # Pictures on the way up, a lamp, and the stairs.
    for x, y, who in ((86, 24, 'duke'), (116, 12, 'picture')):
        d.rectangle([x - 1, y - 1, x + 21, y + 23], fill=hx('#2a1b2e'))
        d.rectangle([x, y, x + 20, y + 22], fill=hx('#c98f3a'))
        d.rectangle([x + 2, y + 2, x + 18, y + 20], fill=hx('#3f5a5e'))
        paste(im, old(who, 17, 1.1, 60), x + 2, y + 4)
    steps = 9
    for n in range(steps):
        x, y = 104 + n * 13, 90 - n * 9
        d.rectangle([x, y, w, h], fill=hx('#5a3230'))
        d.rectangle([x, y, w, y + 2], fill=hx('#c07a52'))
        d.line([(x, y + 3), (w, y + 3)], fill=hx('#3e2028'))
        d.rectangle([x + 3, y, x + 11, y + 2], fill=hx('#b83a48'))
        d.rectangle([x, y + 4, x + 12, y + 8], fill=hx('#7a4638'))
        d.rectangle([x + 3, y + 4, x + 11, y + 8], fill=hx('#8e2c40'))
    for n in range(steps):
        x, y = 104 + n * 13, 90 - n * 9
        d.rectangle([x + 1, y - 21, x + 2, y - 1], fill=hx('#e8d3b0'))
        d.line([(x + 3, y - 20), (x + 3, y - 1)], fill=hx('#8a6a58'))
    for k in range(4):
        d.line([(100, 72 + k), (w + 6, -10 + k)], fill=hx('#c98a5a' if k == 0 else '#8a4e38' if k < 3 else '#3e2028'))
    d.rectangle([98, 66, 103, 92], fill=hx('#8a4e38'))
    d.line([(98, 66), (98, 92)], fill=hx('#c98a5a'))
    d.ellipse([96, 58, 105, 67], fill=hx('#e8b04a'), outline=hx('#6b3a28'))
    # The dark at the top, and what is in it.
    for y in range(h):
        for x in range(150, w):
            far = math.hypot(x - 214, (y + 4) * 1.5) / 62
            if far < 1 and (far < .68 or (x + y) % 2):
                im.putpixel((x, y), (*hx('#140c1e'), 255))
    for x in (196, 206):
        d.ellipse([x, 8, x + 4, 14], fill=hx('#ffcf5c'))
        d.line([(x + 2, 9), (x + 2, 13)], fill=hx('#2a1b2e'))
    return im


# ---- everything on one sheet

def middle(im):
    return [(im.width // 2, im.height // 2)]


def sheet():
    out = []
    add = lambda name, im, point=None: out.append((name, im, point or middle(im)))
    corner = [(0, 0)]
    for trim in (None, 'starched', 'spiced', 'patchwork', 'porcelain', 'haunted', 'gilded', 'cosy'):
        add('paper' + (f'_{trim}' if trim else ''), paper(trim), corner)
    for suit in SUITS:
        for rank in [*NUMBERS, *HATS, 'ace']:
            add(f'face_{rank}_{suit}', face(rank, suit), corner)
        for letter, rows in FONT.items():
            add(f'letter_{letter.lower()}_{suit}', bits(rows, hx(SUITS[suit][0])), corner)
        add(f'suit_{suit}', new(belongings.SUITS[suit], 32))
        add(f'pip_{suit}', pip(suit))
    add('back', back(), corner)
    for shape, size in (('card', CARD), ('charm', CHARM)):
        add(f'{shape}_ring', ring(size), [(2, 2)])
        add(f'{shape}_veil', veil(size), corner)
        for kind in ('lacquered', 'glitter', 'rainbow'):
            for frame in range(FRAMES):
                add(f'{shape}_{kind}_{frame}', finish(kind, size, frame), corner)
        add(f'{shape}_see_through', see_through(size), corner)
    rarity = rarities()
    for name, (sprite, scale) in CHARMS.items():
        add(f'charm_{name}', picture_card(old(sprite, 32, scale), FRAMES_OF[rarity[name]], rays=rarity[name] in ('rare', 'odd')), corner)
    for name, rows in belongings.CHARMS.items():
        add(f'charm_{name}', picture_card(new(rows, 32), FRAMES_OF[rarity[name]], rays=rarity[name] in ('rare', 'odd')), corner)
    for name, (sprite, scale) in TREATS.items():
        add(f'treat_{name}', tarot(old(sprite, 32, scale)), corner)
    for name, rows in belongings.TREATS.items():
        ghostly = name in GHOSTLY
        art = new(rows, 32)
        add(f'treat_{name}', picture_card(art, ('#2c5a5c', '#5f9e96', '#bff0dc'), rays=True) if ghostly else tarot(art), corner)
    names = list(belongings.ALTERATIONS.values())
    for (first, second), rows in zip(PAIRS, names):
        add(f'alteration_{first}', ticket(new(rows, 32), False), corner)
        add(f'alteration_{second}', ticket(new(rows, 32), True), corner)
    add('lesson', picture_card(new(belongings.TREATS['evening_class'], 32), ('#2f6db3', '#8fc0ec', '#def0ff')), corner)
    for kind, rows in belongings.PARCELS.items():
        for size, pixels in (('small', 28), ('large', 34), ('huge', 42)):
            add(f'parcel_{kind}_{size}', new(rows, pixels))
    for name, colour in (('gold', 'F2B93A'), ('red', 'D93A3A'), ('blue', '3E7FD6'), ('purple', '9A5BC2')):
        add(f'wax_{name}', seal(colour))
    for name, rows in STICKERS.items():
        add(f'sticker_{name}', new(rows, 13))
    for name, (sprite, scale) in GUARDS.items():
        add(f'guard_{name}', old(sprite, 72, scale, 100))
    for name, (sprite, scale) in RULES.items():
        add(f'rule_{name}', old(sprite, 72, scale, 100))
    for name, sprite in HEROES.items():
        add(f'hero_{name}', old(sprite, 40, 1, 62))
    add('candle', old('candle', 32))
    add('button', old('button', 12, 1, 22))
    add('locked', new([belongings.s(belongings.INK, 7, 'M-9 -2L-9 -10Q-9 -19 0 -19Q9 -19 9 -10L9 -2'), belongings.s('C9D3DB', 3, 'M-9 -2L-9 -10Q-9 -19 0 -19Q9 -19 9 -10L9 -2'),
                       belongings.r('F2C14E', -15, -3, 30, 23), belongings.f(belongings.INK, belongings.round_(0, 6, 3.4)), belongings.f(belongings.INK, 'M-1.6 6L1.6 6L2.4 14L-2.4 14Z')], 24))
    add('wall', wallpaper(), corner)
    add('scene', scene(), corner)
    return out
