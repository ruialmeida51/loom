"""The runners of The Cat Did It: one skeleton, six looks, and what they can wear."""
import math

from PIL import Image, ImageDraw

from kit import Sp, hx

W, H, GROUND = 58, 46, 42

LOOKS = {
    'black_cat': dict(fur=('#1f1a35', '#332b54', '#514682'), eye='#ffd34f', scarf=('#8d2550', '#d23a5c', '#ff8a86')),
    'marmalade': dict(fur=('#b9552c', '#e8843a', '#ffbe6b'), eye='#8fe388', stripes='#9c3f26', belly='#ffe6bf'),
    'granny': dict(fur=('#747a96', '#9ea5bd', '#ccd2e0'), eye='#8fd6ff', scarf=('#5b3f86', '#8d68b8', '#c7a6e6'), glasses=True),
    'sausage': dict(fur=('#6b3626', '#9a5534', '#cc8450'), eye='#ffe9b0', longer=9, dog=True),
    'baron': dict(fur=('#b7abc9', '#ece6f0', '#fffdf6'), eye='#5cc3f2', fluffy=True, monocle=True, scarf=('#1f2440', '#3b4474', '#6f7bb8')),
    'grandad': dict(fur=('#6fb7cf', '#a9e3ea', '#e6fffb'), eye='#ffffff', halo=True, ghost=True),
}
RUN = 8

# Every pose, and how many drawings there are of it.
POSES = {'run': RUN, 'rise': 1, 'top': 1, 'fall': 1, 'land': 1, 'hurt': 1, 'slide': 1, 'pounce': 1, 'crouch': 3, 'sit': 2, 'paw': 1, 'push': 1}


def leg(s, hip, paw, bend, width, dark, light=None):
    """Two bones from the hip to the paw, with the knee pushed out by [bend]."""
    (hx0, hy0), (px, py) = hip, paw
    mx, my = (hx0 + px) / 2, (hy0 + py) / 2
    dx, dy = px - hx0, py - hy0
    n = max(1, math.hypot(dx, dy))
    knee = (mx - dy / n * bend, my + dx / n * bend)
    s.taper([hip, knee, paw], width, width * .5, dark)
    if light:
        s.taper([(hx0 + .6, hy0 - .4), (knee[0] + .5, knee[1] - .5)], width * .46, width * .3, light)
    s.ell(px + .8, py + .1, 1.9, 1.35, dark)


def step(turn, reach, lift):
    """Where a paw is at one moment of the gallop, from its hip: along the ground, then through the air."""
    a = turn % 1
    if a < .42:
        t = a / .42
        return reach * (1 - 2 * t), 0
    t = (a - .42) / .58
    return -reach * math.cos(math.pi * t), -lift * math.sin(math.pi * t)


def cat(look, pose='run', frame=0):
    """@return the picture, and where the top of the head is."""
    k = LOOKS[look]
    dark, mid, light = k['fur']
    s = Sp(W, H)
    longer = k.get('longer', 0)
    p = frame / RUN
    x0 = 12 - longer * .55
    x1 = 33 + longer * .45
    lean = 0
    if pose == 'run':
        up = math.sin(p * 2 * math.pi) * 1.3
        bow = math.cos(p * 2 * math.pi)            # +1 gathered under itself, -1 stretched out
        back = [step(p + .04, 9.5, 6), step(p + .16, 9.5, 6)]
        front = [step(p + .52, 9.5, 6.5), step(p + .64, 9.5, 6.5)]
        hips = 27 + up * .6
        chest = 27 - up * .6
        feet = GROUND - 1.5
        back = [(x0 + 3 + a, feet + b) for a, b in back]
        front = [(x1 + 2 + a, feet + b) for a, b in front]
        arch = 2.0 * bow
        tail = math.sin(p * 2 * math.pi + 1.2) * 2.4
    elif pose == 'rise':
        hips, chest, arch, tail = 29, 22, -1, 4
        back = [(x0 - 9, 38), (x0 - 5, 41)]
        front = [(x1 + 12, 23), (x1 + 13, 28)]
    elif pose == 'top':
        hips, chest, arch, tail = 26, 25, 1.4, 0
        back = [(x0 - 6, 33), (x0 - 1, 36)]
        front = [(x1 + 12, 31), (x1 + 9, 34)]
    elif pose == 'fall':
        hips, chest, arch, tail = 22, 27, .4, -6
        back = [(x0 - 5, 31), (x0 + 1, 34)]
        front = [(x1 + 9, 38), (x1 + 5, 41)]
    elif pose == 'land':
        hips, chest, arch, tail = 31, 31, 1.5, -3
        back = [(x0 - 1, GROUND - 1.5), (x0 + 5, GROUND - 1.5)]
        front = [(x1 + 8, GROUND - 1.5), (x1 + 3, GROUND - 1.5)]
    elif pose == 'slide':
        hips, chest, arch, tail = 37, 38, .6, -9
        back = [(x0 - 9, 41), (x0 - 5, 41)]
        front = [(x1 + 14, 40), (x1 + 11, 41)]
    elif pose == 'pounce':
        hips, chest, arch, tail = 25, 27, -1.2, -7
        back = [(x0 - 11, 26), (x0 - 9, 30)]
        front = [(x1 + 14, 27), (x1 + 13, 32)]
    elif pose == 'crouch':
        hips, chest, arch, tail = 32, 35, .5, math.sin(frame) * 3
        back = [(x0 + 2, 40.5), (x0 + 6, 40.5)]
        front = [(x1 + 6, 40.5), (x1 + 3, 40.5)]
    elif pose in ('sit', 'paw', 'push'):
        x0, x1 = 15, 25
        hips, chest, arch, tail = 35, 25, 0, -1 + frame * 2
        back = [(x0 + 7, 40.5), (x0 + 11, 40.5)]
        reach = {'sit': (4, 40.5), 'paw': (11, 29), 'push': (16, 33)}[pose]
        front = [(x1 + reach[0], reach[1]), (x1 + 1, 40.5)]
    else:  # hurt: a ball with a surprised face
        hips, chest, arch, tail = 27, 27, 3, 5
        back = [(x0 + 11, 38), (x0 + 6, 38)]
        front = [(x1 - 2, 37), (x1 - 6, 38)]
    hip, shoulder = (x0 + 3, hips), (x1 + 1, chest)
    # the far legs
    leg(s, (hip[0] + 1.5, hip[1]), back[1], -2.4, 4.8, dark)
    leg(s, (shoulder[0] + 1.5, shoulder[1]), front[1], 1.4, 4.2, dark)
    # tail
    ty = hips - 3
    if k.get('fluffy'):
        s.taper([(x0 + 1, ty), (x0 - 5, ty - 2 + tail * .3), (x0 - 8, ty - 9 + tail * .4), (x0 - 4, ty - 15 + tail * .3)], 5, 7, dark)
        s.taper([(x0 - 3, ty - 2 + tail * .3), (x0 - 7, ty - 9 + tail * .4), (x0 - 4, ty - 14 + tail * .3)], 3, 5, mid)
        s.taper([(x0 - 7, ty - 9 + tail * .4), (x0 - 4.4, ty - 14 + tail * .3)], 1.5, 2.6, light)
    elif k.get('dog'):
        s.taper([(x0 + 1, ty), (x0 - 4, ty - 3 + tail * .4), (x0 - 8, ty - 7 + tail)], 3.2, 1.6, dark)
    else:
        s.taper([(x0 + 1, ty + 1), (x0 - 5, ty - 1 + tail * .3), (x0 - 8, ty - 7 + tail * .5), (x0 - 5, ty - 12 + tail * .4), (x0 - 2, ty - 14 + tail * .2)], 3.8, 2.3, dark)
        s.taper([(x0 - 3.6, ty - 1.4 + tail * .3), (x0 - 7.4, ty - 7 + tail * .5), (x0 - 4.8, ty - 12 + tail * .4)], 1.7, 1, mid)
    # body
    mx = (x0 + x1) / 2
    my = (hips + chest) / 2 - arch
    body = [(x0 - 1, hips - 1), (x0 + 3, hips - 4.8), (mx, my - 4), (x1, chest - 4.8), (x1 + 4.4, chest - 1),
            (x1 + 3, chest + 3.6), (mx, my + 3.6), (x0 + 5, hips + 3.8), (x0, hips + 3)]
    s.poly(body, dark)
    s.poly([(x0 + 1, hips - 1.6), (x0 + 4, hips - 4.6), (mx, my - 3.8), (x1, chest - 4.6), (x1 + 3.6, chest - 2), (x1, chest), (mx, my), (x0 + 5, hips + .4)], mid, clip=[dark])
    s.poly([(x0 + 3, hips - 3.2), (x0 + 6, hips - 4.6), (mx, my - 4), (x1 - 1, chest - 4.6), (x1 + 1, chest - 3.4), (mx, my - 2.4)], light, clip=[dark, mid])
    if k.get('belly'):
        s.poly([(x0 + 8, hips + 3), (mx, my + 2.2), (x1 - 1, chest + 2.4), (x1 + 1, chest + 4.4), (mx, my + 4.4)], k['belly'], clip=[dark, mid])
    if k.get('stripes'):
        for i in range(4):
            x = x0 + 4 + i * 5
            s.line([(x + .8, my - 6), (x - .6, my + .4)], 1.3, k['stripes'], False, clip=[dark, mid, light])
    # the near legs
    leg(s, hip, back[0], -2.8, 5.8, dark, mid)
    leg(s, shoulder, front[0], 1.6, 4.8, dark, mid)
    # head
    cx, cy = x1 + 7.6, chest - 9
    if pose == 'hurt':
        cx, cy = x1 + 4, chest - 5
    elif pose == 'slide':
        cx, cy = x1 + 9, chest - 6
    elif pose == 'pounce':
        cx, cy = x1 + 8.5, chest - 6
    if k.get('dog'):
        s.poly([(cx - 5, cy - 1), (cx - 2, cy - 5.4), (cx + 3, cy - 5.4), (cx + 6, cy - 2), (cx + 11.6, cy + .6), (cx + 11.6, cy + 3.4), (cx + 5, cy + 5), (cx - 2, cy + 5)], dark)
        s.poly([(cx - 4, cy - 1), (cx - 1, cy - 4.8), (cx + 3, cy - 4.8), (cx + 6, cy - 1.4), (cx + 11, cy + 1), (cx + 5, cy + 1.6), (cx, cy + 1.6)], mid, clip=[dark])
        s.poly([(cx - 1, cy - 4), (cx + 3, cy - 4.6), (cx + 5, cy - 2), (cx, cy - 2)], light, clip=[dark, mid])
        flap = 0 if pose in ('land', 'top') else (math.sin(p * 2 * math.pi) if pose == 'run' else -2)
        s.poly([(cx - 4, cy - 4), (cx - .6, cy - 2.6), (cx - 2, cy + 4 + flap), (cx - 5, cy + 5.4 + flap), (cx - 6.6, cy + 1)], '#4a2119')
        s.box(cx + 10.4, cy + .4, 2, 1.8, '#1b1020')
        # ears of paper, so that nobody notices
        for ex in (-1.4, 3):
            s.poly([(cx + ex - 1.6, cy - 4.6), (cx + ex + .6, cy - 10), (cx + ex + 2.8, cy - 4.8)], '#fff3dc', False)
            s.poly([(cx + ex + .6, cy - 10), (cx + ex + 2.8, cy - 4.8), (cx + ex + 1, cy - 4.8)], '#e2c4a8', False)
        top = cy - 8
    else:
        back_ear = 1.5 if pose in ('fall', 'hurt', 'slide', 'pounce') else 0
        s.poly([(cx - 5, cy - 1), (cx - 5.6 - back_ear, cy - 9.2 + back_ear), (cx - .4, cy - 4.6)], dark, False)
        s.poly([(cx + 2, cy - 4.6), (cx + 6 - back_ear, cy - 9.4 + back_ear), (cx + 7, cy - 1)], dark, False)
        s.poly([(cx + 3.6, cy - 4.4), (cx + 5.8 - back_ear, cy - 7.6 + back_ear), (cx + 6.2, cy - 3)], '#e07a92', False)
        s.poly([(cx - 6, cy), (cx - 4, cy - 4), (cx + 1, cy - 5.6), (cx + 6, cy - 4), (cx + 8.2, cy), (cx + 7, cy + 4), (cx + 2, cy + 6), (cx - 4, cy + 4.6)], dark)
        s.poly([(cx - 4.6, cy - .8), (cx - 2.6, cy - 4), (cx + 1.4, cy - 5), (cx + 5.6, cy - 3.6), (cx + 7.4, cy - .6), (cx + 2, cy - 1.2)], mid, clip=[dark])
        s.poly([(cx - 1, cy - 4), (cx + 1.6, cy - 5), (cx + 5, cy - 3.8), (cx + 3, cy - 3)], light, clip=[dark, mid])
        if k.get('belly'):
            s.ell(cx + 5.8, cy + 3, 2.6, 2.2, k['belly'], clip=[dark, mid])
        if k.get('fluffy'):
            s.poly([(cx - 7.6, cy + 1), (cx - 5, cy + .6), (cx - 2, cy + 5), (cx - 5.4, cy + 7)], mid)
        if k.get('stripes'):
            for i in range(3):
                s.line([(cx - 1 + i * 2, cy - 6), (cx - .6 + i * 2, cy - 3)], .9, k['stripes'], False, clip=[dark, mid, light])
        top = cy - 5.5
    im = s.bake('#120c26' if not k.get('ghost') else '#3f8fae', .4 if not k.get('ghost') else .35)
    d = ImageDraw.Draw(im)

    def dots(points, colour):
        for x, y in points:
            if 0 <= x < W and 0 <= y < H:
                d.point((x, y), fill=hx(colour))
    ex, ey = round(cx), round(cy)
    line = '#120c26' if not k.get('ghost') else '#2b6d8f'
    if k.get('dog'):
        dots([(ex + 2, ey - 2), (ex + 3, ey - 2), (ex + 2, ey - 1), (ex + 3, ey - 1)], k['eye'])
        dots([(ex + 3, ey - 1), (ex + 1, ey - 3), (ex + 2, ey - 3), (ex + 3, ey - 3)], '#1b1020')
    elif pose == 'hurt':
        for q in (0, 5):
            dots([(ex + q, ey - 1), (ex + q + 2, ey - 1), (ex + q + 1, ey), (ex + q, ey + 1), (ex + q + 2, ey + 1)], k['eye'])
    else:
        # half shut: unbothered
        dots([(ex, ey - 1), (ex + 1, ey - 1), (ex + 2, ey - 1), (ex + 3, ey - 1)], line)
        dots([(ex, ey), (ex + 1, ey), (ex + 2, ey), (ex + 3, ey), (ex + 1, ey + 1), (ex + 2, ey + 1)], k['eye'])
        dots([(ex + 2, ey), (ex + 2, ey + 1)], '#231334')
        dots([(ex + 6, ey - 1), (ex + 7, ey - 1)], line)
        dots([(ex + 6, ey), (ex + 6, ey + 1), (ex + 7, ey)], k['eye'])
        dots([(ex + 7, ey)], '#231334')
        dots([(ex + 5, ey + 2), (ex + 6, ey + 2)], '#e07a92')
    if k.get('glasses') and pose != 'hurt':
        ring = '#f4c95d'
        dots([(ex - 1, ey - 1), (ex - 1, ey), (ex - 1, ey + 1), (ex + 4, ey - 1), (ex + 4, ey), (ex + 4, ey + 1), (ex, ey - 2), (ex + 1, ey - 2), (ex + 2, ey - 2), (ex + 3, ey - 2),
              (ex, ey + 2), (ex + 1, ey + 2), (ex + 2, ey + 2), (ex + 3, ey + 2), (ex + 5, ey - 1), (ex + 6, ey - 2), (ex + 7, ey - 2), (ex + 8, ey - 1), (ex + 8, ey), (ex - 2, ey - 1), (ex - 3, ey - 2)], ring)
    if k.get('monocle') and pose != 'hurt':
        dots([(ex - 1, ey - 1), (ex - 1, ey), (ex - 1, ey + 1), (ex + 4, ey - 1), (ex + 4, ey), (ex + 4, ey + 1), (ex, ey - 2), (ex + 1, ey - 2), (ex + 2, ey - 2), (ex + 3, ey - 2),
              (ex, ey + 2), (ex + 1, ey + 2), (ex + 2, ey + 2), (ex + 3, ey + 2), (ex - 1, ey + 3), (ex - 1, ey + 4), (ex - 2, ey + 5), (ex - 2, ey + 6)], '#d99a2b')
    if k.get('scarf'):
        a, b, c = k['scarf']
        nx, ny = round(x1 + 3), round(chest - 5)
        wave = round(math.sin(p * 4 * math.pi)) if pose == 'run' else (2 if pose == 'fall' else -1)
        wave = -wave if pose == 'fall' else wave
        band = [(nx - 2, ny - 1, b), (nx - 1, ny, b), (nx, ny + 1, c), (nx + 1, ny + 1, c), (nx + 2, ny + 2, c), (nx + 3, ny + 2, b), (nx + 4, ny + 2, b), (nx + 5, ny + 2, b),
                (nx - 2, ny, a), (nx - 1, ny + 1, a), (nx, ny + 2, b), (nx + 1, ny + 2, b), (nx + 2, ny + 3, a), (nx + 3, ny + 3, a), (nx + 4, ny + 3, a)]
        for i in range(8):
            y = ny - 1 + round(math.sin(i * .8 + p * 4 * math.pi) * .7) - (i // 4) * (1 if wave >= 0 else -1)
            band += [(nx - 3 - i, y, c if i % 3 else b), (nx - 3 - i, y + 1, b if i < 6 else a)]
        for i in range(5):
            band += [(nx - 3 - i, ny + 2 + i // 2 + (wave > 0), b if i % 2 else a)]
        for x, y, colour in band:
            dots([(x, y)], colour)
    if k.get('halo'):
        dots([(ex + i, ey - 10) for i in range(-2, 6)] + [(ex - 3, ey - 9), (ex + 6, ey - 9)] + [(ex + i, ey - 8) for i in range(-2, 6)], '#ffe98a')
        dots([(ex + i, ey - 10) for i in range(0, 3)], '#fffbe0')
    if k.get('ghost'):
        im.putalpha(im.getchannel('A').point(lambda v: int(v * .82)))
    return im, (ex + 1, round(top))
