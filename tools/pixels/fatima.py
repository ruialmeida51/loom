"""Fátima, who sells fish, climbs well and does not let go."""
import math

from PIL import ImageDraw

from kit import Sp, hx

W, H, GROUND = 66, 78, 75
RUN = 8
SKIN, SHADE = '#f4b48c', '#d98a70'
HAIR, HAIR2 = '#3a1c46', '#6b3568'
DRESS, DRESS2, DRESS3 = '#8d2550', '#c93f58', '#ee6a68'
APRON, APRON2 = '#2d857f', '#55b8a4'


def limb(s, a, b, bend, w0, w1, colour, shine=None):
    mx, my = (a[0] + b[0]) / 2, (a[1] + b[1]) / 2
    n = max(1, math.hypot(b[0] - a[0], b[1] - a[1]))
    k = (mx - (b[1] - a[1]) / n * bend, my + (b[0] - a[0]) / n * bend)
    s.taper([a, k, b], w0, w1, colour)
    if shine:
        s.taper([(a[0] + .8, a[1]), (k[0] + .8, k[1])], w0 * .4, w0 * .3, shine)
    return k


def fatima(frame, throws=False):
    s = Sp(W, H)
    p = frame / RUN * 2 * math.pi
    up = abs(math.sin(p)) * 2.4
    x, hip, chest, top = 27, 50 - up, 34 - up, 20 - up
    # legs: boots, the good ones
    for side, dark in ((math.pi, True), (0, False)):
        a = p + side
        foot = (x + 2 + math.sin(a) * 13, GROUND - 3 - max(0, math.cos(a)) * 11)
        limb(s, (x + 1, hip), foot, -4.4 if math.cos(a) > -.3 else -1, 7, 5, SHADE if dark else SKIN)
        s.taper([(foot[0] - 1, foot[1] - 7), foot], 6, 6, '#7a3b2c' if dark else '#a8553a')
        s.poly([(foot[0] - 3, foot[1]), (foot[0] + 3, foot[1] - 1.4), (foot[0] + 7.4, foot[1] + 1.6), (foot[0] + 7, foot[1] + 3.2), (foot[0] - 3, foot[1] + 3.2)], '#5b2a2a' if dark else '#8a4030')
    # the arm behind
    limb(s, (x + 1, chest + 1), (x + 9 + math.sin(p) * 6, chest + 11), 3, 5, 3.6, SHADE)
    # skirt and apron
    sway = math.sin(p) * 2.4
    s.poly([(x - 5, chest + 10), (x + 6, chest + 10), (x + 11 + sway, hip + 12), (x + 3, hip + 14), (x - 7, hip + 13), (x - 13 - sway, hip + 9)], DRESS2)
    s.poly([(x - 5, chest + 10), (x - 1, chest + 11), (x - 5, hip + 13), (x - 13 - sway, hip + 9)], DRESS, clip=[DRESS2])
    s.poly([(x + 1, chest + 10), (x + 7, chest + 10), (x + 12 + sway, hip + 9), (x + 5, hip + 10.6)], APRON2)
    s.poly([(x + 1, chest + 10), (x + 3.4, chest + 10), (x + 7, hip + 10.4), (x + 5, hip + 10.6)], APRON)
    # body
    s.poly([(x - 6, chest), (x, chest - 3), (x + 6, chest - .6), (x + 7, chest + 6), (x + 6, chest + 12), (x - 5, chest + 12), (x - 6, chest + 6)], DRESS2)
    s.poly([(x - 6, chest), (x - 3, chest - 2), (x - 2, chest + 12), (x - 5, chest + 12)], DRESS, clip=[DRESS2])
    s.poly([(x + 2, chest + 3), (x + 6.8, chest + 3), (x + 6.4, chest + 12), (x + 1, chest + 12)], APRON2)
    s.line([(x + 1, chest - 2), (x + 3.4, chest + 4)], 1.4, APRON, False)
    s.box(x - 5, chest + 10, 12, 2, APRON)
    # ribbons of the apron
    s.taper([(x - 5, chest + 11), (x - 11, chest + 10 + sway), (x - 16, chest + 13 - sway)], 2, 1, APRON2)
    # neck and head
    s.taper([(x + 1, chest - 2), (x + 2.6, top + 8)], 4.4, 4.2, SHADE)
    hx0, hy = x + 4, top + 4
    s.taper([(hx0 - 5, hy + 2), (hx0 - 12, hy + 5 + sway * .5), (hx0 - 17, hy + 3 - sway * .6)], 7, 2, HAIR)     # hair in the wind
    s.taper([(hx0 - 6, hy + 1), (hx0 - 12, hy + 3.4 + sway * .5)], 2.4, 1.2, HAIR2)
    s.ell(hx0 - 1, hy, 8, 8.4, HAIR)
    s.poly([(hx0 - 1, hy - 5), (hx0 + 6.4, hy - 4), (hx0 + 7.4, hy + 1), (hx0 + 6.6, hy + 5), (hx0 + 3.4, hy + 8), (hx0 - 1, hy + 6), (hx0 - 3, hy)], SKIN)
    s.poly([(hx0 - 1, hy - 5), (hx0 + 1, hy - 4), (hx0 - .4, hy + 1), (hx0 + 1.4, hy + 7), (hx0 - 1.4, hy + 6), (hx0 - 3, hy)], SHADE, clip=[SKIN])
    s.poly([(hx0 + 7, hy + .2), (hx0 + 9, hy + 2.4), (hx0 + 6.8, hy + 3)], SKIN, False)
    s.ell(hx0 - 2.4, hy + 1.6, 1.7, 2.2, SKIN)
    s.poly([(hx0 - 9, hy - 1), (hx0 - 7, hy - 8), (hx0 + 1, hy - 10.6), (hx0 + 6.6, hy - 7), (hx0 + 7.4, hy - 3.2), (hx0 - 1, hy - 4)], '#2f9a92')
    s.poly([(hx0 - 3, hy - 8.4), (hx0 + 1, hy - 9.8), (hx0 + 5.6, hy - 7), (hx0 + 1, hy - 7)], '#86dcc0', clip=['#2f9a92'])
    s.poly([(hx0 - 8, hy - 3), (hx0 - 14, hy - 5 - sway * .5), (hx0 - 13, hy - 1 - sway * .4), (hx0 - 8, hy)], '#23707a')
    # the arm in front, and what is in it
    shoulder = (x + 1.4, chest + 1.4)
    if throws:
        hand = (x + 17, chest - 6)
    else:
        hand = (x + 18 - math.sin(p) * 1.6, chest - 7 + math.sin(p) * 2.4)
    s.taper([shoulder, (x + 4, chest + 4)], 7, 6, DRESS3)
    limb(s, (x + 4, chest + 4), hand, 3.4, 5, 3.6, SKIN)
    s.ell(hand[0], hand[1], 2.6, 2.5, SKIN)
    if not throws:
        a = .42 + math.sin(p) * .22
        ux, uy = math.sin(a), -math.cos(a)
        rx, ry = -uy, ux
        P = lambda f, r: (hand[0] + ux * f + rx * r, hand[1] + uy * f + ry * r)
        s.line([P(-2.6, 0), P(5, 0)], 2.2, '#8a4a2c', False)
        s.poly([P(4, -2), P(4, 6), P(13.6, 7), P(14.6, -2)], '#aebdd8', False)
        s.poly([P(4, 3.4), P(4, 6), P(13.6, 7), P(14, 4)], '#f4faff', False)
        s.ell(*P(12, .4), 1, 1, '#4b5578')
    im = s.bake('#2a1230', .5)
    d = ImageDraw.Draw(im)
    D = lambda pts, c: [d.point((round(hx0) + a, round(hy) + b), fill=hx(c)) for a, b in pts]
    D([(2, -3), (3, -2), (4, -2), (5, -2), (6, -3)], HAIR)
    D([(3, 0), (4, 0), (5, 0)], '#2a1230'); D([(3, 1), (5, 1)], '#fff8ee'); D([(4, 1)], '#8a4a1c')
    D([(3, 3), (4, 3)], '#ee8a7a')
    D([(3, 5), (4, 5), (5, 5), (6, 4)] if not throws else [(4, 5), (5, 5), (4, 6), (5, 6)], '#9c2f4a')
    D([(-3, 4), (-3, 5), (-2, 5)], '#ffd34f')
    for a, b in ((-4, -5), (0, -7), (3, -5), (-1, -4)):
        D([(a, b)], '#ffe7a8')
    return im
