// Levels are built from hand-made pieces, written as text. One letter is one beat of 0.2 s, so a piece asks for
// the same presses at the same moments at any speed. The last line is the roof, the lines above it go up from there.
// Roof: # roof, space nothing, / a roof one step up, \ one step down, A an awning that throws the cat up.
// Above: f fish, G a secret golden fish, c cactus (tap), h chimney (hold), w washing (slide), t a crate Fatima throws,
// p pigeon to bounce on, = a ledge, b something to knock over, o a power, 1-4 a sign that says what to do.
const PIECES = {
  tap: ['  1     f c f     ', '         fff      ', '##################'],
  hold: ['  2       h       ', '                  ', '        f   f     ', '         fff      ', '##################'],
  slide: ['  3     ffwffff   ', '##################'],
  pounce: ['  4              ff', '         f   ff    ', '          fff      ', '########     ######'],
  gap: ['               ', '       fff     ', '#######   #####'],

  // tier 1
  a1: ['      f c f           ff', '       fff      fff     ', '################   #####'],
  a2: ['     f c f    f c f   ', '      fff      fff    ', '######################'],
  a3: ['     b b b          c     ', '            fff    fff    ', '############   ###########'],
  a4: ['      ff       ff       ', '     f  f     f         ', '######   /####   \\#####'],
  a5: ['     f h f        c   ', '     f   f       fff  ', '      fff             ', '######################'],
  // tier 2
  b1: ['     c    c    c     ', '    fff  fff  fff    ', '#####################'],
  b2: ['     h      c       ', '    f f    fff    f ', '     f             f', '################   ###'],
  b3: ['     cc        ff  ', '    f  f      f  f ', '     ff            ', '#############   ######'],
  b4: ['      c        c     ', '     fff      fff    ', '#########   ##########'],
  b5: ['                      ', '     fff  fff   fff   ', '#####   ##   ###   ####'],
  // tier 3
  c1: ['     h    c    h     ', '    f f  fff  f f    ', '     f         f     ', '######################'],
  c2: ['    c        cc     ', '   fff      f  f    ', '########   #########   ####'],
  c3: ['     c   c   c   c   ', '    fff fff fff fff  ', '######################'],
  c4: ['    h          c            ', '   f f        fff           ', '########   /########   \\####'],
  // tier 4
  d1: ['    c  c   h    c     ', '   ff ff  f f  fff    ', '######################'],
  d2: ['    cc       h        ', '   f  f     f f       ', '#######   ######   #####'],
  d3: ['                         ', '    fff   fff   fff  fff ', '####   ###   ###   ##   ####'],

  // what a level is about: easy, then harder, then hard
  slide1: ['     ffwfff      c    ', '                fff   ', '######################'],
  slide2: ['     c    ffwfff      ', '    fff               ', '######################'],
  slide3: ['     ffwfff ffwfff    c   ', '                     fff  ', '##########################'],
  slide4: ['    c   ffwff     ffwff   ', '   fff                    ', '############   ###########'],
  pounce1: ['                    ', '       f   ff       ', '        fff         ', '#######     #########'],
  pounce2: ['     c                ff ', '    fff      f   ff      ', '              fff        ', '############     ########'],
  pounce3: ['                          ', '     f   ff      f   ff   ', '      fff         fff     ', '#####     #######     #####'],
  pounce4: ['     h                 c    ', '    f f    f   ff     fff   ', '            fff             ', '###########     ############'],
  pigeon1: ['          p         ', '       ff   ff      ', '         ff         ', '#######       #######'],
  pigeon2: ['         p  p        ', '      ff  ff  ff     ', '######          ######'],
  pigeon3: ['    c         p   p        ', '   fff     ff  fff  ff     ', '###########         #######'],
  pigeon4: ['         p   p   p        ', '      ff  fff fff  ff     ', '#######             ######'],
  awning1: ['                       ', '          f   f        ', '           fff         ', '######  AA     ########'],
  awning2: ['                            ', '       f   f   f   f        ', '        ff      ff          ', '                            ', '#####  AA     AA     #######'],
  awning3: ['     c                         c   ', '    fff      f  f    f  f     fff  ', '              ff      ff           ', '##########  AA     AA     #########'],
  ledge1: ['      ff  c   c   b       ', '       ======             ', '        ffff              ', '##########################'],
  ledge2: ['          c    h   c      ', '     ===  fff             ', '          ======  f       ', '           ffff           ', '##########################'],
  ledge3: ['                         c    ', '     =====   ====   =====     ', '      fff     ff     fff      ', '######                ########'],
  tall1: ['     h       h      ', '    f f     f f     ', '     f       f      ', '####################'],
  tall2: ['    h        h     ff      ', '   f f      f f            ', '##########   /#####   \\####'],
  tall3: ['    h   h     cc   ', '   f f f f   f  f  ', '    f   f     ff   ', '###################'],

  rest1: ['     b  b  b  fff   ', '####################'],
  rest2: ['    ffff  b b b     ', '####################'],
  power: ['     fff            ', '         o          ', '####################'],

  // each has one secret and an easier way past it
  secretA: ['        p             ', '                      ', '          ff          ', '           G          ', '######################'],
  secretB: ['           c           ', '     ===  fff          ', '         ===           ', '          ff  G        ', '#######################'],
  secretC: ['         ffwfff       ', '     ===              ', '      ff   G          ', '######################'],
  secretD: ['                        ', '                        ', '          f  f          ', '              G         ', '#######  AA     ########'],
  secretE: ['     c             c     ', '    fff      p    fff    ', '               f         ', '                G        ', '#########################'],

  chase1: ['     t      t      t    ', '    fff    fff    fff   ', '########################'],
  chase2: ['     t             t    ', '    fff     fff   fff   ', '###########   ##########'],
  chase3: ['     t    t    t    t   ', '    fff  fff  fff  fff  ', '########################'],
  chase4: ['     t         t         t    ', '    fff  fff  fff  fff  fff   ', '#########   /######   \\#######'],
  chase5: ['     t   t   t          t   ', '    fff fff fff   fff  fff  ', '#################   #########'],
};
// Tall ones are drawn the right way up. A row is one step of 36: a tap climbs one, a hold two, an awning three and
// a slammed awning five. # is the top of a house, = a ledge, - a weak one a slam goes through, ^ an awning in the air.
// What stands on something is in the row above it. The first house is where the cat comes from.
const TALL = {
  climb1: ['                 fff   ', '                #######', '         fff           ', '        ########       ', '                       ', '########               '],
  climb2: ['                   ffff       ', '                  ======      ', '           bb           fff   ', '          =====        #######', '      fff    ##########       ', '#############                 '],
  climb3: ['                     fff     ', '            ff     ##########', '          #######            ', '       ff                    ', '########                     '],
  climb4: ['              ffG         ', '             =====        ', '                   fff    ', '           ###############', '        f                 ', '        f                 ', '######  AA                '],
  stairs: ['                fff    ', '               ########', '            ###        ', '         ###           ', '      ###              ', '######                 '],
  high1: ['          ffffff                  ', '         ========    p            ', '     ff          ff       ff      ', '    ====        ====     =====    ', '          c     c    fff   c      ', '##################################'],
  high2: ['              fffff                ', '             =======               ', '      bbb           fff   bbb      ', '     =====        =====  =====     ', '    ff     c        c        fff   ', '#########   #######   #############'],
  high3: ['               ff  ff           ', '              =======           ', '           p         fff        ', '      fff           =====       ', '     =====                 c    ', '         c  c  c      c         ', '################################'],
  hop1: ['     f   f  f   f     ', '                      ', '                      ', '     c   c  c   c     ', '######################'],
  hop2: ['      f    f    f       ', '                        ', '    ff   ff   ff        ', '########   ##   ########'],
  slam: ['   5                      ', '         b     b     b    ', '##########################'],
  under: ['      ff          ff   ', '########------#########', '                       ', '          G            ', '       =======^^       '],
  drop1: ['    ff                ', '#######               ', '          fff         ', '       #######        ', '                 ff   ', '              ########'],
  drop2: ['     fff   p    p     f      ', '########                     ', '           c                 ', '        #######       f      ', '                             ', '               ##############'],
  drop3: ['       fff             ', '######------           ', '       b  b            ', '      ------           ', '       b  b    ff      ', '      #################'],
};
const CLIMBS = ['climb1', 'climb2', 'climb3', 'climb4', 'stairs'], HIGHS = ['high1', 'high2', 'high3', 'hop1', 'hop2'], DROPS = ['drop1', 'drop2', 'drop3'];
const TIERS = [['a1', 'a2', 'a3', 'a4', 'a5'], ['b1', 'b2', 'b3', 'b4', 'b5'], ['c1', 'c2', 'c3', 'c4'], ['d1', 'd2', 'd3']];
const IDEAS = [['ledge1', 'ledge2', 'ledge3'], ['slide1', 'slide2', 'slide3', 'slide4'], ['pigeon1', 'pigeon2', 'pigeon3', 'pigeon4'], ['pounce1', 'pounce2', 'pounce3', 'pounce4'], ['awning1', 'awning2', 'awning3'], ['tall1', 'tall2', 'tall3']];
const SECRETS = ['secretA', 'secretB', 'secretC', 'secretD', 'secretE'];
const CHASES = ['chase1', 'chase2', 'chase3', 'chase4', 'chase5'];
const LOOT = ['vase', 'cake', 'gnome', 'crystal_ball', 'trophy', 'geranium', 'popcorn', 'robot', 'pumpkin', 'cartridges', 'urn'];
const THE = { vase: 'the vase', cake: 'the cake', gnome: 'the gnome', crystal_ball: 'the crystal ball', trophy: 'the trophy', geranium: 'the geranium', popcorn: 'the popcorn', robot: 'the robot', pumpkin: 'the pumpkin', cartridges: 'the games', urn: 'the urn' };
const PLACES = ['rooftops', 'gardens', 'harbour', 'market', 'snow'];
const POWERS = ['magnet', 'shield', 'springs'];
const ROW = 36;
const STEP_UP = 24;

function dice(seed) {
  let a = seed >>> 0;
  return n => { a = (a + 0x6D2B79F5) >>> 0; let t = Math.imul(a ^ a >>> 15, 1 | a); t = t + Math.imul(t ^ t >>> 7, 61 | t) ^ t; return ((t ^ t >>> 14) >>> 0) % n; };
}

/** The names of the pieces of level n, in order. '|' is a checkpoint and '!' is where the chase starts. */
function plan(n) {
  if (n === 1) return ['tap', 'hold', 'climb1', 'hop1', '|', 'slide', 'gap', 'drop1', 'high1', '|', 'pounce', 'power', 'climb2', 'high2', 'slam', '|', 'climb4', 'under', 'drop2', 'drop3', '|', '!', 'chase1', 'chase2'];
  const d = dice(n * 7919), used = new Set();
  const from = list => { let free = list.filter(x => !used.has(x)); if (!free.length) free = list; const got = free[d(free.length)]; used.add(got); return got; };
  const top = Math.min(3, Math.floor((n - 1) / 3)), known = () => from(TIERS[Math.max(0, top - d(2))]), hard = () => from(TIERS[top]);
  const idea = IDEAS[(n - 2) % IDEAS.length], more = Math.min(2, Math.floor((n - 2) / 6));
  const at = i => idea[Math.min(idea.length - 1, i + more)], other = IDEAS[(n + d(3)) % IDEAS.length];
  const chase = () => from(CHASES.slice(0, Math.min(CHASES.length, 2 + Math.floor(n / 3))));
  // Every level climbs twice and comes down twice, with a high road and a low one between.
  return [known(), at(0), from(CLIMBS), from(HIGHS), '|', from(['rest1', 'rest2']), at(1), from(SECRETS), from(CLIMBS), '|', 'power', hard(), from(HIGHS), from(DROPS), at(2), from(SECRETS),
    ...(n > 5 ? [other[Math.min(other.length - 1, more)]] : []), '|', from(DROPS), known(), '!', chase(), chase(), ...(n > 8 ? [chase()] : [])];
}
const speedOf = n => 118 + 38 * (1 - Math.exp(-(n - 1) / 12));

/** Everything in level n. Heights go up from 0, one is one pixel of the drawings. */
function build(n, only) {
  const speed = speedOf(n), B = speed * .2, d = dice(n * 31 + 5);
  const L = { n, speed, B, roofs: [], ledges: [], things: [], signs: [], checks: [], zones: [], loot: LOOT[(n - 1) % LOOT.length], place: PLACES[Math.floor((n - 1) / 3) % PLACES.length], power: POWERS[(n - 1) % 3], secrets: 0 };
  L.the = THE[L.loot];
  let x = only ? -200 : -260, h = 0, roof = { x, end: x, h, kind: 'roof', seed: d(3) };
  L.roofs.push(roof);
  const open = kind => { roof = { x, end: x, h, kind, seed: (L.roofs.length + d(2) + 1) % 3 }; if (L.roofs.at(-1).seed === roof.seed) roof.seed = (roof.seed + 1) % 3; L.roofs.push(roof); };
  roof.end = x = only ? 60 : 250;
  let chaseFrom = null;
  for (const name of only || plan(n)) {
    if (name === '|') { L.checks.push(x + 10); roof.end = x += B * 2; continue; }
    if (name === '!') { chaseFrom = x; continue; }
    const tall = TALL[name], rows = tall || PIECES[name], start = x, from = h;
    // Row 0 of a flat piece is what stands on the roof; a tall one is the right way up.
    const zero = tall ? tall.findIndex(r => r[0] === '#') : 0, level = r => tall ? zero - 1 - r : r;
    const ground = tall ? [...tall[0]].map((_, i) => tall.map(r => r[i]).find(c => c === '#' || c === 'A') ?? ' ').join('') : rows.at(-1);
    const top = i => from + ROW * (zero - tall.findIndex(r => r[i] === '#' || r[i] === 'A'));
    let inside = true, kind = 'roof';
    const heights = [];
    for (let i = 0; i < ground.length; i++) {
      const c = ground[i];
      if (c === ' ') { inside = false; heights.push(h); x += B; continue; }
      if (c === '/') h += STEP_UP;
      if (c === '\\') h -= STEP_UP;
      const k = c === 'A' ? 'awning' : 'roof';
      const was = h; if (tall) h = top(i);
      if (!inside || k !== kind || tall && h !== was) { open(k); inside = true; kind = k; }
      x += B; roof.end = x; heights.push(h);
    }
    if (kind !== 'roof' || !inside) throw Error(name + ' ends in the air');
    (tall || rows.slice(0, -1)).forEach((row, r) => {
      if (row.length > ground.length && tall) throw Error(name + ' row ' + r + ' too long');
      for (let i = 0; i < row.length; i++) {
        const c = row[i], at = start + (i + .5) * B;
        if (tall && (c === '#' || c === 'A')) continue;
        if (c === ' ' || i >= ground.length && c !== '=') { if (c !== ' ') throw Error(name + ' row ' + r + ' too long'); continue; }
        const up = (tall ? from : heights[i]) + ROW * level(r);
        if ('=-^'.includes(c)) { const up = (tall ? from + ROW : heights[i]) + ROW * level(r), weak = c === '-', kind = c === '^' ? 'awning' : 'ledge', last = L.ledges.at(-1); if (last && last.h === up && last.weak === weak && last.kind === kind && Math.abs(last.end - (start + i * B)) < 1) last.end += B; else L.ledges.push({ x: start + i * B, end: start + (i + 1) * B, h: up, weak, kind }); continue; }
        if ('12345'.includes(c)) { L.signs.push({ x: at, h: up, says: +c }); continue; }
        const t = { id: L.things.length, k: { f: 'fish', G: 'golden', c: 'cactus', h: 'chimney', w: 'washing', t: 'crate', p: 'pigeon', b: 'pot', o: 'power' }[c], x: at, h: up };
        if (c === 'f' || c === 'G' || c === 'o') t.h += 13;
        if (c === 'G') L.secrets++;
        if (c === 'b') t.look = LOOT.filter(l => l !== L.loot)[(t.id * 5 + n) % (LOOT.length - 1)];
        L.things.push(t);
      }
    });
  }
  L.length = x;
  if (chaseFrom != null) L.zones.push({ x: chaseFrom, end: x + B * 3 });
  const sorted = () => L.things.sort((a, b) => a.x - b.x).forEach((t, i) => { t.id = i; });
  if (only) { sorted(); roof.end = x += 400; L.end = x - 200; return L; }
  // Down to the street the cat lives in.
  while (h > 0) { h = Math.max(0, h - 72); open('roof'); roof.end = x += B * 5; }
  // The way out: one last awning, a very long jump, and home.
  roof.end = x += B * 5; L.edge = x;
  x += B * .6; open('awning'); L.last = roof; roof.end = x += B * 2;
  x += B * 8.5; h = 0; open('roof'); L.home = x; roof.end = x += 178; L.spot = L.home + 116; L.shelf = roof.end - 15; L.end = L.spot;
  sorted();
  L.fish = L.things.filter(t => t.k === 'fish').length + L.things.filter(t => t.k === 'pot').length * 3;
  return L;
}
if (typeof module !== 'undefined') module.exports = { TALL, CLIMBS, HIGHS, DROPS, PIECES, plan, build, speedOf, TIERS, IDEAS, SECRETS, CHASES };
