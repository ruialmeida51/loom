"""Draws the pixel art of the games and packs it into one sheet per file.

    python3 tools/pixels/make.py [cat] [stairs] [storm] [socks] [box] [shop] [workroom]

A sheet is a picture and a list of what is where in it: name, x, y, width, height, and the point of
the sprite that goes where it is put. A cat has one more, for whatever is on its head.
"""
import sys
from pathlib import Path

from PIL import Image

import cat
import fatima
import laundry
import places
import sewing
import shop
import stairs
import storm
import things
import workroom

GAMES = Path(__file__).resolve().parents[2] / 'shared' / 'games'
CAT_FILES = GAMES / 'catrunner/src/commonMain/composeResources/files/pixels'
STAIRS_FILES = GAMES / 'upstairs/src/commonMain/composeResources/files/pixels'
STORM_FILES = GAMES / 'duststorm/src/commonMain/composeResources/files/pixels'
SOCK_FILES = GAMES / 'sockmatch/src/commonMain/composeResources/files/pixels'
BOX_FILES = GAMES / 'buttonbox/src/commonMain/composeResources/files/pixels'
EDGE = 1


def pack(sprites, width=512):
    """@param sprites (name, picture, points), from which the tallest go down first."""
    spots, x, y, row = {}, 0, 0, 0
    for name, im, _ in sorted(sprites, key=lambda s: (-s[1].height, s[0])):
        if x + im.width + EDGE > width:
            x, y, row = 0, y + row, 0
        spots[name] = (x, y)
        x += im.width + EDGE
        row = max(row, im.height + EDGE)
    sheet = Image.new('RGBA', (width, y + row), (0, 0, 0, 0))
    lines = []
    for name, im, points in sprites:
        sheet.paste(im, spots[name])
        numbers = [*spots[name], im.width, im.height, *(n for p in points for n in p)]
        lines.append(' '.join([name, *map(str, numbers)]))
    return sheet, lines


def save(folder, name, sprites, width=512):
    folder.mkdir(parents=True, exist_ok=True)
    sheet, lines = pack(sprites, width)
    few = sheet.quantize(256, method=Image.Quantize.FASTOCTREE, dither=Image.Dither.NONE) if name != 'cat' else sheet
    exact = few.convert('RGBA').tobytes() == sheet.tobytes()
    (few if exact else sheet).save(folder / f'{name}.png', optimize=True)
    (folder / f'{name}.txt').write_text('\n'.join(lines) + '\n')
    print(f"{name}: {len(sprites)} sprites, {sheet.size}, {(folder / f'{name}.png').stat().st_size // 1024} KB")


def feet(im, up=0):
    return [(im.width // 2, im.height - up)]


def middle(im):
    return [(im.width // 2, im.height // 2)]


def cat_sheet():
    out = []
    for look in cat.LOOKS:
        poses = [('run', f) for f in range(cat.RUN)] + [(p, 0) for p in ('rise', 'top', 'fall', 'land', 'hurt')]
        for pose, frame in poses:
            im, head = cat.cat(look, pose, frame)
            if look == 'black_cat':       # or it would be lost at night
                im = things.ringed(im, '#8d7cc8')
                head = (head[0] + 2, head[1] + 2)
                at = (32, cat.GROUND + 2)
            else:
                at = (30, cat.GROUND)
            out.append((f"{look}_{pose}{frame if pose == 'run' else ''}", im, [at, head]))
    for frame in range(fatima.RUN):
        im = fatima.fatima(frame)
        out.append((f'fatima_{frame}', im, [(28, fatima.GROUND + 1)]))
        im = fatima.fatima(frame, True)
        out.append((f'fatima_throws_{frame}', im, [(28, fatima.GROUND + 1)]))
    for name, draw in (('cactus', things.cactus), ('chimney', things.chimney), ('crate', things.crate)):
        for state, ring in (('', things.DANGER), ('_lit', '#ffd0d8')):
            im = draw(ring)
            out.append((name + state, im, feet(im, 1)))
    for state, ring in (('', things.DANGER), ('_lit', '#ffd0d8')):
        im = things.washing(ring)
        out.append(('washing' + state, im, [(im.width // 2, 0)]))
    im = things.washing_posts()
    out.append(('washing_posts', im, feet(im)))
    for frame in range(4):
        im = things.pigeon(frame)
        out.append((f'pigeon_{frame}', im, feet(im)))
    for frame in range(2):
        im = things.fish(frame)
        out.append((f'fish_{frame}', im, middle(im)))
    im = things.golden()
    out.append(('golden', im, middle(im)))
    for name in ('magnet', 'shield', 'springs', 'dash'):
        im = things.power(name)
        out.append((f'power_{name}', im, middle(im)))
    im = things.bubble(60)
    im.putalpha(im.getchannel('A').point(lambda v: v * 3 // 10))
    out.append(('around', things.ringed(im, '#e6fbff'), middle(im)))
    im = things.warn()
    out.append(('warn', im, middle(im)))
    for name, full in (('life', True), ('life_gone', False)):
        im = things.life(full)
        out.append((name, im, middle(im)))
    im = things.coil()
    out.append(('coil', im, feet(im)))
    for frame in range(3):
        im = things.flame(frame)
        out.append((f'flame_{frame}', im, [(im.width, im.height // 2)]))
        im = things.dust(frame)
        out.append((f'dust_{frame}', im, feet(im)))
    for name in things.LOOT:
        im = things.loot(name)
        out.append((f'loot_{name}', im, feet(im)))
    for name in things.WORN:
        im, on = things.wearing(name)
        out.append((f'worn_{name}', im, [on]))
    for frame in range(2):
        im = things.awning(frame)
        out.append((f'awning_{frame}', im, [(0, 3)]))
    im = things.lift()
    out.append(('lift', im, [(0, 0)]))
    im = things.sign()
    out.append(('sign', im, [(im.width // 2, 0)]))
    return out


# A look at each place, to choose from: how far along it and how high up it is.
CARDS = {'rooftops': (150, 205), 'gardens': (30, 262), 'market': (180, 330), 'harbour': (40, 222), 'snow': (120, 262)}
CARD_W, CARD_H = 96, 72


def card(name, parts):
    x, y = CARDS[name]
    im = Image.new('RGBA', (CARD_W, CARD_H))
    for k in range(0, CARD_W, places.SKY_W):
        im.alpha_composite(parts['sky'].crop((0, y - places.SKY_TOP, places.SKY_W, y - places.SKY_TOP + CARD_H)), (k, 0))
    sun = parts['sun']
    im.alpha_composite(sun, (62 - sun.width // 2, 6))
    for strip, top in (('far', places.FAR_TOP), ('town', places.TOWN_TOP)):
        whole = Image.new('RGBA', (CARD_W, 900))
        whole.alpha_composite(parts[strip].crop((x, 0, x + CARD_W, parts[strip].height)), (0, top))
        im.alpha_composite(whole.crop((0, y, CARD_W, y + CARD_H)))
    return im


def place_sheet(draw):
    parts = draw()
    out = [(name, im, [(0, 0)]) for name, im in parts.items() if im is not None and name != 'roofs']
    return out + [(f'roof_{n}', im, [(0, 0)]) for n, im in enumerate(parts['roofs'])]


def all_of_cat():
    cards = [(f'card_{place}', card(place, draw()), [(0, 0)]) for place, draw in places.PLACES.items()]
    save(CAT_FILES, 'cat', cat_sheet() + cards)
    for place, draw in places.PLACES.items():
        save(CAT_FILES, place, place_sheet(draw), width=560)


SHEETS = {
    'cat': all_of_cat,
    'stairs': lambda: save(STAIRS_FILES, 'stairs', stairs.sheet(), width=1024),
    'storm': lambda: save(STORM_FILES, 'storm', storm.sheet(), width=1024),
    'socks': lambda: save(SOCK_FILES, 'socks', laundry.sheet(), width=1024),
    'box': lambda: save(BOX_FILES, 'box', sewing.sheet(), width=1024),
    'shop': lambda: save(BOX_FILES, 'shop', shop.sheet(), width=512),
    'workroom': lambda: save(BOX_FILES, 'workroom', workroom.sheet(), width=512),
}

if __name__ == '__main__':
    for name in sys.argv[1:] or SHEETS:
        SHEETS[name]()
