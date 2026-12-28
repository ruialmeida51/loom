'use strict';
const $c = document.getElementById('c'), g = $c.getContext('2d'), FONT = "'Jersey 10',ui-monospace,monospace";
const GOLD = '#ffcf5c', CREAM = '#fff6e4', INK = '#1a1026', BLUE = '#2f6db3', RED = '#c2503b', LBLUE = '#95cbff', LRED = '#ffa08a';
const rnd = (a = 1, b) => b === undefined ? Math.random() * a : a + Math.random() * (b - a), pick = a => a[Math.floor(rnd(a.length))];
const clamp = (v, a = 0, b = 1) => Math.min(b, Math.max(a, v)), lerp = (a, b, t) => a + (b - a) * t, ease = t => 1 - (1 - t) ** 3;
const fmt = n => Math.round(n).toLocaleString('en');
let W = 390, H = 844, S = 1, OX = 0, img, sprites = {}, white;

// ---- time: everything waits on the game's own clock, so a tap can hurry it and a hit can stop it
let T = 0, real = 0, speed = 1, slow = 1, stop = 0; const waits = [];
const wait = s => new Promise(ok => waits.push({ at: T + s, ok }));

// ---- what is on the board
const spring = (v, k = 260, d = 20) => ({ v, to: v, w: 0, k, d });
const step = (s, dt) => { s.w += ((s.to - s.v) * s.k - s.w * s.d) * dt; s.v += s.w * dt; };
const thing = (x, y, sc = 1.7) => ({ x: spring(x), y: spring(y), z: spring(sc, 420, 18), t: spring(0, 300, 16), seed: rnd(9) });
let game, deck = [], hand = [], table = [], charms = [], goods = [], gone = [];
let guard, boxes, count, bits = [], words = [], comet = null, taught = {}, hurry = false, phase = 'load', sheetOpen = false;
let heat = 0, heatTo = 0, shake = 0, flash = 0, purse = 0, best = 0, bySuit = false, hint = null, banner = null, buttons = [], ghosts = [];
try { taught = JSON.parse(localStorage.stairs || '{}'); } catch { }
const learnt = k => { taught[k] = 1; try { localStorage.stairs = JSON.stringify(taught); } catch { } };
const say = t => { document.getElementById('say').textContent = t; };

const Y = { charm: () => 112, guard: () => 242 + (H - 760) * .3, bar: () => Y.guard() + 108, table: () => H - 306, box: () => H - 236, hand: () => H - 128, buttons: () => H - 40 };

function layoutHand() {
  hand.sort((a, b) => bySuit ? SUITS.indexOf(a.s) - SUITS.indexOf(b.s) || b.r - a.r : b.r - a.r || SUITS.indexOf(a.s) - SUITS.indexOf(b.s));
  const n = hand.length, low = phase === 'count' ? 74 : 0;
  hand.forEach((c, i) => { const m = i - (n - 1) / 2; c.x.to = W / 2 + m * Math.min(45, 318 / n); c.y.to = Y.hand() + m * m * 1.5 + (c.up ? -30 : 0) + low; c.t.to = m * .035; c.z.to = c.up ? 1.72 : 1.6; });
}
const layoutCharms = () => charms.forEach((c, i) => { c.x.to = 41 + i * 77; c.y.to = Y.charm(); c.z.to = 1.4; });
const up = () => hand.filter(c => c.up);

function newDeck() {
  deck = []; for (const s of SUITS) for (let r = 0; r < 13; r++) deck.push({ r, s });
  for (let i = 51; i; i--) { const j = Math.floor(rnd(i + 1)); [deck[i], deck[j]] = [deck[j], deck[i]]; }
  if (!taught.played && game.stair === 0) { const want = [[10, 'wick'], [10, 'pip'], [5, 'moss'], [5, 'bram'], [11, 'moss'], [8, 'bram'], [3, 'pip'], [1, 'wick']]; for (const [r, s] of want) deck.push(...deck.splice(deck.findIndex(c => c.r === r && c.s === s), 1)); }
}
async function deal() {
  while (hand.length < 8 && deck.length) { const c = Object.assign(deck.pop(), thing(W + 50, H - 60, 1.6)); c.up = false; c.t.v = 1; hand.push(c); layoutHand(); Sound.deal(); await wait(.055); }
  await wait(.2);
}
function restart() {
  game = { stair: 0, hands: 5, swaps: 3, buttons: 4, first: true, biggest: null }; purse = 4; charms = []; hand = []; table = []; goods = []; startStair();
}
async function startStair() {
  const st = STAIRS[game.stair]; phase = 'intro'; hand = []; table = []; heatTo = 0; boxes = null; hint = null; Object.assign(game, { hands: 5, swaps: 3, first: true, life: st.life });
  guard = { st, ...thing(W / 2, -140, 2.8), life: st.life, shown: st.life, lag: st.life, white: 0, says: null, mad: 0, dead: false }; guard.y.to = Y.guard(); guard.y.k = 150; guard.y.d = 11;
  Sound.mood(900, .4, 1); await wait(.55); Sound.hit(0); shake = 7; dust(guard.x.to, Y.guard() + 78, 14); await wait(.35); talk(st.hi); if (st.rule) banner = { text: st.rule, at: T, last: 2.6 };
  newDeck(); await wait(.3); await deal(); phase = 'pick'; if (!taught.played) hint = 'pair'; else if (!taught.swap) hint = 'swap?'; layoutHand(); say(`Stair ${st.n}. ${st.name}. ${st.life} to go.`);
}
const talk = (t, last = 2) => { guard.says = { t, at: T, last }; };

function preview() {
  const h = readHand(up()); if (!h) { boxes = null; return; }
  const was = boxes?.name; boxes = { name: h.name, p: h.p, m: h.m, ps: spring(1, 500, 16), ms: spring(1, 500, 16), x: 0, in: boxes ? boxes.in : T, ns: spring(1, 500, 16), kind: h.k };
  if (was !== h.name) boxes.ns.w = boxes.ps.w = boxes.ms.w = 5; boxes.on = h.on;
}
function toggle(c) {
  if (!c.up && up().length === 5) { Sound.no(); c.t.w += 4; return; }
  c.up = !c.up; c.up ? Sound.pick(up().length) : Sound.drop(); c.z.w += c.up ? 6 : -3; navigator.vibrate?.(8); layoutHand(); preview();
  if (hint === 'pair' && up().length === 2 && up().every(c => c.r === 10)) hint = 'more'; else if (hint === 'more' && boxes?.kind === 'two') hint = 'play'; else if (hint === 'play' && boxes?.kind !== 'two') hint = 'more';
  if (boxes) say(`${boxes.name}. ${boxes.p} times ${boxes.m}`);
}
async function swap() {
  const out = up(); if (!out.length || !game.swaps || phase !== 'pick') return Sound.no();
  if (hint === 'swap') { hint = null; } learnt('swap'); game.swaps--; phase = 'deal'; boxes = null;
  for (const c of out) { hand.splice(hand.indexOf(c), 1); gone.push(c); c.x.to = -90; c.y.to = H - 200; c.t.to = -2; Sound.deal(); await wait(.05); }
  layoutHand(); await deal(); phase = 'pick'; layoutHand();
}

// ---- the heart of it: one hand, counted
async function play() {
  const cards = up(); if (!cards.length || phase !== 'pick') return Sound.no();
  hint = null; learnt('played'); phase = 'count'; hurry = false; game.hands--; hand = hand.filter(c => !c.up);
  const st = guard.st, res = countHand(cards, charms.map(c => c.id), { hands: game.hands }), n = cards.length;
  table = cards; layoutHand(); boxes.ns.to = 1; Sound.mood(1500, .42, 1);
  for (let i = 0; i < n; i++) {
    const c = cards[i]; c.up = false; c.x.to = W / 2 + (i - (n - 1) / 2) * 73; c.y.to = Y.table(); c.t.to = rnd(-.04, .04); c.z.to = 1.62; c.x.k = c.y.k = 420; c.x.d = c.y.d = 26; c.z.v = 2.3;
    await wait(.09); Sound.slam(i); shake = Math.max(shake, 3); dust(c.x.to, Y.table() + 44, 4); navigator.vibrate?.(12); await wait(.05);
  }
  await wait(.16);
  for (const c of cards) c.off = !res.hand.on.includes(c); for (const c of cards) if (c.off) { c.y.to += 12; c.z.to = 1.45; }
  banner = { text: res.hand.name, at: T, last: 1, big: true }; Sound.slam(-3); shake = 5; await wait(.42);
  let gap = .3, i = 0, lit = false; const life = guard.life, halved = st.halves && game.first;
  const worthNow = () => boxes.p * boxes.m * (halved ? .5 : 1);
  for (const s of res.steps) {
    if (s.again) { const c = charms.find(c => c.id === s.charm); jolt(c, .3); word('Again', c.x.v, c.y.v + 50, GOLD, 21); await wait(gap * .7); continue; }
    const who = s.charm ? charms.find(c => c.id === s.charm) : s.who; jolt(who, .16 + i * .008);
    if (s.charm && s.who) jolt(s.who, .1);
    const at = s.charm ? [who.x.v, who.y.v + 54] : [who.x.v, who.y.v - 62];
    if (s.p) { boxes.p += s.p; boxes.ps.w += 9 + i * .3; word('+' + s.p, at[0], at[1], LBLUE, 27); }
    if (s.m) { boxes.m += s.m; boxes.ms.w += 11 + i * .3; word('+' + s.m, at[0] + (s.p ? 26 : 0), at[1] - (s.p ? 14 : 0), LRED, 30); }
    if (s.x) { boxes.m *= s.x; boxes.ms.w += 22; word('×' + s.x, at[0], at[1], '#ff6a50', 44); Sound.times(); shake = 11; stop = .07; ring(who.x.v, who.y.v, '#ff6a50'); }
    else if (s.m) Sound.mult(i); else Sound.count(i);
    spark(at[0], at[1] + (s.charm ? -40 : 30), s.m || s.x ? LRED : LBLUE, 3 + Math.min(6, i)); shake = Math.max(shake, 1.2 + i * .22); navigator.vibrate?.(10);
    const part = worthNow() / life; heatTo = clamp(part * .55, 0, .5) + (part >= 1 ? .4 + clamp(Math.log10(part) * .35, 0, .5) : 0); Sound.mood(1500 + 9000 * clamp(heatTo), .42 + .2 * heatTo, 1);
    if (part >= 1 && !lit) { lit = true; Sound.light(); guard.mad = 1; talk(st.low, 1.4); shake = 8; }
    i++; gap = Math.max(.085, gap * .9); await wait(gap + (s.x ? .22 : 0));
  }
  // it holds its breath, and then it is one number
  await wait(.12); Sound.hold(); Sound.mood(350, .25, 1, .15); boxes.hold = T; await wait(lit ? .5 : .32);
  let total = res.total; Sound.total(lit ? 4 : 0); shake = lit ? 15 : 7; flash = lit ? .28 : .1; stop = .06; boxes.total = total; boxes.ts = spring(2.4, 420, 19); boxes.ts.to = 1; boxes.hold = 0; ring(W / 2, Y.box(), lit ? GOLD : CREAM); spark(W / 2, Y.box(), GOLD, lit ? 26 : 10); navigator.vibrate?.(30);
  await wait(.5);
  if (halved) { await wait(.1); jolt(guard, .2); talk('Tsk.', 1); boxes.total = total = Math.floor(total / 2); boxes.ts.w = -9; Sound.no(); word('Half', W / 2 + 96, Y.box() - 22, LRED, 28); await wait(.5); }
  say(`${res.hand.name}. ${res.points} times ${res.mult} is ${total}`); if (!game.biggest || total > game.biggest.total) game.biggest = { total, name: res.hand.name };
  Sound.fly(); comet = { at: T, last: .24, total }; boxes.gone = T; await wait(.24); comet = null; await strike(total);
}
async function strike(total) {
  const st = guard.st, k = clamp(total / st.life, .1, 1.6); game.first = false; guard.life = Math.max(0, guard.life - total);
  guard.white = 1; guard.y.w = -260 - 500 * k; guard.t.w = rnd(-1, 1) > 0 ? 7 * k + 2 : -7 * k - 2; guard.z.w = -9 * k; shake = 9 + 13 * k; stop = .05 + .07 * k; flash = .1 + .12 * k; Sound.hit(k); navigator.vibrate?.(60);
  word('-' + fmt(total), W / 2, Y.guard() - 30, '#fff', 40 + 16 * k, 1.3); fur(12 + 26 * k); boxes = null; heatTo = guard.life ? .1 : heatTo;
  if (!guard.life) return beaten(total);
  await wait(.45); guard.says?.at > T - .3 || talk(guard.life < st.life * .35 ? st.low : pick(st.hurt), 1.7); guard.mad = guard.life < st.life * .35 ? .6 : 0; sweep(); await wait(.35);
  if (!game.hands) return lost();
  phase = 'deal'; Sound.mood(guard.mad ? 2600 : 1000, .42, game.hands === 1 ? 1.05 : 1); await deal(); phase = 'pick'; layoutHand();
  if (game.hands === 1) { banner = { text: 'Last hand', at: T, last: 1.3, big: true }; Sound.hold(); }
  if (!taught.swap && !hand.some(c => hand.filter(o => o.r === c.r).length > 1)) hint = 'swap'; else if (!taught.swap) hint = 'swap?';
}
const sweep = () => { table.forEach(c => { c.off = false; c.x.to = -90; c.t.to = -2.4; c.y.to -= 40; gone.push(c); }); table = []; };
async function beaten(total) {
  const st = guard.st, over = total >= st.life; slow = .22; await wait(.16); talk(st.bye, 1.1); guard.t.w = 9; await wait(.12); slow = 1; await wait(.75);
  Sound.burst(); shake = 24; flash = .4; stop = .09; navigator.vibrate?.([50, 40, 90]); shatter(); guard.dead = true; ring(W / 2, Y.guard(), '#fff'); ring(W / 2, Y.guard(), GOLD, .12); sweep(); Sound.mood(12000, .55, 1); heatTo = 0; await wait(.7);
  const pay = [[`Stair ${st.n}`, st.pay]]; if (game.hands) pay.push([game.hands === 1 ? 'A hand left' : `${game.hands} hands left`, game.hands]); if (over) pay.push(['In one hand', 2]);
  banner = { text: over ? 'In one hand!' : 'Up you go', at: T, last: 1.5, big: true }; phase = 'paid'; game.pay = []; hand.forEach(c => { c.x.to = W + 90; gone.push(c); }); hand = [];
  let i = 0; for (const [t, n] of pay) { game.pay.push([t, n]); await wait(.22); for (let k = 0; k < n; k++) { game.buttons++; ghosts.push({ x: 250 + rnd(-10, 10), y: Y.guard() + 14 + game.pay.length * 34, at: T, last: .4 }); Sound.coin(i++); await wait(.09); } }
  await wait(1); game.pay = null; if (game.stair === 2) return won(); openShop();
}
async function lost() {
  phase = 'over'; guard.mad = 0; talk(guard.st.win, 60); Sound.lose(); Sound.mood(260, .3, .94); heatTo = 0; hand.forEach((c, i) => { c.y.to = H + 120; c.t.to = rnd(-1, 1); }); for (let i = 0; i < 3; i++) { guard.y.w = -240; await wait(.22); } say('Out of hands.');
}
async function won() { phase = 'won'; Sound.mood(14000, .55, 1); banner = { text: 'First floor', at: T, last: 99, big: true }; say('You got up the first floor.'); for (let i = 0; i < 16; i++) { spark(rnd(40, 350), rnd(100, 420), pick([GOLD, LBLUE, LRED, '#9bd67e']), 16); Sound.count(i); await wait(.16); } }

// ---- the ghost's table
function openShop() {
  phase = 'shop'; Sound.mood(480, .42, .97); heatTo = 0; guard = null; const ids = Object.keys(CHARMS).filter(id => !charms.some(c => c.id === id)), out = [];
  while (out.length < 3) { const id = ids.splice(Math.floor(rnd(ids.length)), 1)[0]; if (!out.length && !taught.shop && !['mittens', 'wooden_spoon', 'candle'].includes(id)) { ids.unshift(id); continue; } out.push(id); }
  goods = out.map((id, i) => { const c = { id, ...thing(W / 2, -80, 2.1), price: CHARMS[id][3] }; c.x.to = 73 + i * 122; c.y.to = shopY(); c.x.v = c.x.to; c.y.k = 170 - i * 25; c.y.d = 13; return c; });
}
const shopY = () => 292 + (H - 760) * .3;
async function buy(c) {
  if (game.buttons < c.price || charms.length === 5) { c.t.w = 7; return Sound.no(); }
  learnt('shop'); game.buttons -= c.price; goods.splice(goods.indexOf(c), 1); c.z.w = 9; c.x.k = c.y.k = 190; charms.push(c); layoutCharms(); Sound.buy(); spark(c.x.v, c.y.v, GOLD, 22); shake = 4; navigator.vibrate?.(25); say(`${CHARMS[c.id][0]} bought. ${CHARMS[c.id][2]}`);
}

// ---- what flies about
const bit = o => { if (bits.length < 900) bits.push({ g: 700, vx: 0, vy: 0, life: .6, size: 3, ...o, max: o.life ?? .6 }); };
const spark = (x, y, col, n) => { for (let i = 0; i < n; i++) { const a = rnd(7), v = rnd(60, 330); bit({ x, y, vx: Math.cos(a) * v, vy: Math.sin(a) * v - 60, col: rnd() < .3 ? '#fff' : col, life: rnd(.25, .7), size: pick([3, 3, 4.5, 6]) }); } };
const dust = (x, y, n) => { for (let i = 0; i < n; i++) bit({ x: x + rnd(-34, 34), y, vx: rnd(-90, 90), vy: rnd(-50, -5), g: 60, col: '#8fb0ae', life: rnd(.2, .5), size: pick([3, 4.5]), soft: .5 }); };
const ring = (x, y, col, wait = 0) => bit({ x, y, ring: 1, g: 0, col, life: .45 + wait, size: 0 });
const word = (t, x, y, col, size, last = .85) => words.push({ t, x: clamp(x, 26, W - 26), y, col, size, at: T, last, r: rnd(-.09, .09) });
const jolt = (o, a) => { o.z.w += 9 + a * 22; o.t.w += (rnd() < .5 ? -1 : 1) * (3 + a * 14); o.y.w -= 190; };
const COLS = {};
function pixelsOf(name) {
  if (COLS[name]) return COLS[name]; const s = sprites[name], c = new OffscreenCanvas(s.w, s.h), x = c.getContext('2d'); x.drawImage(img, s.x, s.y, s.w, s.h, 0, 0, s.w, s.h); const d = x.getImageData(0, 0, s.w, s.h).data, out = [];
  for (let j = 0; j < s.h; j += 2) for (let i = 0; i < s.w; i += 2) { const k = (j * s.w + i) * 4; if (d[k + 3] > 120) out.push([i - s.ax, j - s.ay, `rgb(${d[k]},${d[k + 1]},${d[k + 2]})`]); } return COLS[name] = out;
}
const fur = n => { const p = pixelsOf(guard.st.guard); for (let i = 0; i < n; i++) { const [x, y, col] = pick(p); bit({ x: guard.x.v + x * 2.8, y: guard.y.v + y * 2.8, vx: rnd(-260, 260), vy: rnd(-330, 60), col, life: rnd(.4, 1), size: 4.7 }); } };
const shatter = () => { for (const [x, y, col] of pixelsOf(guard.st.guard)) if (rnd() < .8) { const a = Math.atan2(y, x), v = rnd(60, 480); bit({ x: guard.x.v + x * 2.8, y: guard.y.v + y * 2.8, vx: Math.cos(a) * v + rnd(-60, 60), vy: Math.sin(a) * v - 170, col, life: rnd(.6, 1.5), size: 4.7 }); } };

function advance(dt) {
  real += dt; if (stop > 0) { stop -= dt; dt *= .04; } dt *= slow * (hurry && phase === 'count' ? 3 : 1); T += dt;
  for (let i = waits.length; i--;) if (waits[i].at <= T) waits.splice(i, 1)[0].ok();
  const all = [...hand, ...table, ...charms, ...goods, ...gone]; if (guard) all.push(guard); const n = Math.max(1, Math.ceil(dt / .009)), d = dt / n;
  for (let k = 0; k < n; k++) for (const o of all) { step(o.x, d); step(o.y, d); step(o.z, d); step(o.t, d); }
  if (boxes) for (let k = 0; k < n; k++) for (const s of [boxes.ps, boxes.ms, boxes.ns, boxes.ts]) if (s) step(s, d);
  gone = gone.filter(c => c.x.v > -80 && c.x.v < W + 80);
  for (const b of bits) { b.vy += b.g * dt; b.x += b.vx * dt; b.y += b.vy * dt; b.life -= dt; } bits = bits.filter(b => b.life > 0); words = words.filter(w => T - w.at < w.last);
  heat += (heatTo - heat) * (1 - Math.exp(-dt * 5)); shake *= Math.exp(-dt * 9); flash = Math.max(0, flash - dt * 2.6); purse += (game.buttons - purse) * (1 - Math.exp(-dt * 12)); ghosts = ghosts.filter(o => T - o.at < o.last);
  if (guard) { guard.white = Math.max(0, guard.white - dt * 7); guard.shown += (guard.life - guard.shown) * (1 - Math.exp(-dt * 14)); guard.lag += (guard.life - guard.lag) * (1 - Math.exp(-dt * 3.2)); }
}

// ---- drawing
function put(name, x = 0, y = 0, sc = 1, tint) { const s = sprites[name]; if (!s) return; g.drawImage(tint ? white : img, s.x, s.y, s.w, s.h, x - s.ax * sc, y - s.ay * sc, s.w * sc, s.h * sc); }
function text(t, x, y, size, col = CREAM, { align = 'center', line = 4, sc = 1, rot = 0, a = 1 } = {}) {
  g.save(); g.translate(x, y); g.rotate(rot); g.scale(sc, sc); g.globalAlpha *= a; g.font = `400 ${size}px ${FONT}`; g.textAlign = align; g.textBaseline = 'middle'; g.lineJoin = 'round';
  if (line) { g.strokeStyle = INK; g.lineWidth = line; g.strokeText(t, 0, 0); g.strokeText(t, 0, line * .6); } g.fillStyle = col; g.fillText(t, 0, 0); g.restore();
}
const pane = (x, y, w, h, r, col) => { g.fillStyle = col; g.beginPath(); g.roundRect(x, y, w, h, r); g.fill(); };
let swirl, sw, sctx, sdata, polar;
function wall() {
  const w = 65, h = Math.round(65 * H / W); if (!swirl || sw !== h) { sw = h; swirl = document.createElement('canvas'); swirl.width = w; swirl.height = h; sctx = swirl.getContext('2d'); sdata = sctx.createImageData(w, h); polar = new Float32Array(w * h * 2); for (let j = 0; j < h; j++) for (let i = 0; i < w; i++) { const x = (i - w / 2) / w, y = (j - h * .36) / w; polar[(j * w + i) * 2] = Math.hypot(x, y); polar[(j * w + i) * 2 + 1] = Math.atan2(y, x); } }
  const t = real * (.16 + heat * .5), k = clamp(heat), calm = phase === 'shop' ? [[44, 27, 62], [64, 38, 84], [92, 54, 104]] : [[14, 35, 43], [21, 52, 60], [33, 77, 84]], hot = [[60, 18, 24], [128, 36, 28], [226, 98, 40]], P = calm.map((c, i) => c.map((v, j) => lerp(v, hot[i][j], k))), d = sdata.data;
  for (let i = 0, n = w * h; i < n; i++) { const r = polar[i * 2], a = polar[i * 2 + 1] + 1.9 / (r + .35) + t * .5, x = Math.cos(a) * r * 5, y = Math.sin(a) * r * 5, v = Math.sin(x + Math.sin(y * 1.3 + t) * 1.4) + Math.sin(y * 1.1 - t * 1.2 + Math.cos(x * .8)); const p = P[v < -.35 ? 0 : v < .75 ? 1 : 2], q = i * 4, s = 1 - r * .42; d[q] = p[0] * s; d[q + 1] = p[1] * s; d[q + 2] = p[2] * s; d[q + 3] = 255; }
  sctx.putImageData(sdata, 0, 0); g.imageSmoothingEnabled = false; g.drawImage(swirl, -OX - 12, -12, $c.width / S + 24, H + 24);
}
function flames(x, y, w, h, k) {
  const cell = 6, n = Math.floor(w / cell); for (let i = 0; i < n; i++) { const e = Math.sin(Math.PI * (i + .5) / n), v = (Math.sin(i * 1.7 + real * 11) + Math.sin(i * .6 - real * 7.3) + 2.4) / 4.4, high = h * k * (.35 + .65 * e) * v;
    for (const [col, p] of [['#c8321f', 1], ['#ff7a2f', .68], ['#ffd34f', .36]]) { const q = Math.round(high * p / cell) * cell; g.fillStyle = col; g.fillRect(x + i * cell, y - q, cell + .5, q); } }
}
function card(c, dim) {
  const wob = phase === 'count' ? .3 : 1, sc = c.z.v; g.save(); g.translate(c.x.v, c.y.v + Math.sin(real * 1.7 + c.seed) * 1.6 * wob); g.rotate(c.t.v + clamp(c.x.w * .0007, -.5, .5) + Math.sin(real * 1.3 + c.seed * 2) * .012 * wob); g.scale(sc, sc);
  g.fillStyle = 'rgba(8,8,20,.35)'; g.fillRect(-19 + 2, -27 + 4 + (sc - 1.6) * 8, 40, 56); if (c.up) put('card_ring', -20, -28); g.translate(-20, -28);
  put('paper'); put(`face_${RANKS[c.r]}_${c.s}`); put(`letter_${LETTERS[c.r]}_${c.s}`, 4, 4); if (dim) { g.fillStyle = 'rgba(18,20,34,.5)'; g.fillRect(1, 1, 38, 54); } g.restore();
}
function charm(c, tag, price) {
  g.save(); g.translate(c.x.v, c.y.v + Math.sin(real * 1.5 + c.seed) * 1.5); g.rotate(c.t.v + Math.sin(real * 1.2 + c.seed) * .015); g.scale(c.z.v, c.z.v); g.fillStyle = 'rgba(8,8,20,.35)'; g.fillRect(-18, -19, 40, 46); g.translate(-20, -23); const s = sprites['charm_' + c.id]; g.drawImage(img, s.x, s.y, s.w, s.h, 0, 0, s.w, s.h); g.restore();
}
const BUTTON = {};
function button(id, label, x, y, w, h, col, dark, on, act, sub) {
  const b = BUTTON[id] ??= { z: spring(1, 500, 18) }; Object.assign(b, { x, y, w, h, act, on }); buttons.push(b); step(b.z, .012); g.save(); g.translate(x + w / 2, y + h / 2); g.scale(b.z.v, b.z.v); g.globalAlpha *= on ? 1 : .45; pane(-w / 2, -h / 2 + 5, w, h, 13, dark); const down = b.down ? 4 : 0; pane(-w / 2, -h / 2 + down, w, h, 13, col); text(label, 0, down - (sub ? 8 : 0), sub ? 30 : 32, col === '#ffcf5c' ? INK : '#fff', { line: 0 }); if (sub) text(sub, 0, down + 15, 19, col === '#ffcf5c' ? '#5a3c1c' : 'rgba(255,255,255,.8)', { line: 0 }); g.restore();
}
function bubble(t, x, y, a) { g.save(); g.font = `400 25px ${FONT}`; const w = g.measureText(t).width + 26; x = clamp(x, w / 2 + 8, W - w / 2 - 8); g.translate(x, y); g.scale(a, a); pane(-w / 2, -19, w, 38, 10, INK); pane(-w / 2 + 3, -16, w - 6, 32, 8, CREAM); g.fillStyle = CREAM; g.beginPath(); g.moveTo(-9, 15); g.lineTo(9, 15); g.lineTo(-2, 28); g.fill(); text(t, 0, 0, 25, INK, { line: 0 }); g.restore(); }
function finger(x, y) { const b = Math.abs(Math.sin(real * 4)) * 12; g.fillStyle = INK; g.beginPath(); g.moveTo(x - 17, y - 29 - b); g.lineTo(x + 17, y - 29 - b); g.lineTo(x, y - 3 - b); g.fill(); g.fillStyle = GOLD; g.beginPath(); g.moveTo(x - 11, y - 26 - b); g.lineTo(x + 11, y - 26 - b); g.lineTo(x, y - 9 - b); g.fill(); }

function draw() {
  g.setTransform(1, 0, 0, 1, 0, 0); g.setTransform(S, 0, 0, S, OX * S, 0); g.globalAlpha = 1; g.imageSmoothingEnabled = false; buttons = [];
  const sx = Math.sin(real * 71) * shake, sy = Math.cos(real * 63) * shake; g.translate(sx, sy); wall(); if (!game) return;
  // charms and their places
  for (let i = 0; i < 5; i++) { g.strokeStyle = 'rgba(255,246,228,.16)'; g.lineWidth = 2; g.setLineDash([5, 5]); g.beginPath(); g.roundRect(41 + i * 77 - 28, Y.charm() - 32, 56, 64, 6); g.stroke(); g.setLineDash([]); }
  // the guard
  if (guard) {
    const st = guard.st, mad = guard.mad * (heat > .4 ? 1.8 : 1), gx = guard.x.v + rnd(-1, 1) * mad * 1.6, gy = guard.y.v + Math.sin(real * 2) * 3;
    if (!guard.dead) {
      g.fillStyle = 'rgba(5,8,16,.35)'; g.beginPath(); g.ellipse(W / 2, Y.guard() + 80, 62, 9, 0, 0, 7); g.fill();
      g.save(); g.translate(gx, gy + 70); g.rotate(guard.t.v * .5); const q = clamp(1 + (guard.z.v - 2.8) * .35, .6, 1.4), br = 1 + Math.sin(real * 2.6) * .015; g.scale(2.8 * (2 - q), 2.8 * q * br); g.translate(0, -70 / 2.8); put(st.guard, 0, 0, 1); if (guard.white > 0) { g.globalAlpha = guard.white; put(st.guard, 0, 0, 1, true); } g.restore();
      const by = Y.bar(), w = 270, x = W / 2 - w / 2; pane(x - 4, by - 17, w + 8, 34, 11, INK); pane(x, by - 13, w, 26, 8, '#0b1a1c'); g.save(); g.beginPath(); g.roundRect(x, by - 13, w, 26, 8); g.clip(); g.fillStyle = '#fff'; g.fillRect(x, by - 13, w * guard.lag / st.life, 26); g.fillStyle = '#e8573f'; g.fillRect(x, by - 13, w * guard.shown / st.life, 26); g.fillStyle = 'rgba(255,255,255,.22)'; g.fillRect(x, by - 13, w * guard.shown / st.life, 7);
      if (boxes && phase === 'count' && !comet && !boxes.gone) { const hit = Math.min(guard.life, (boxes.total ?? boxes.p * boxes.m) * (boxes.total === undefined && st.halves && game.first ? .5 : 1)); g.fillStyle = `rgba(255,211,79,${.65 + Math.sin(real * 14) * .25})`; g.fillRect(x + w * (guard.life - hit) / st.life, by - 13, w * hit / st.life, 26); } g.restore(); text(fmt(guard.shown), W / 2, by, 27, '#fff', { line: 5 });
    }
    if (guard.says && T - guard.says.at < guard.says.last && !guard.dead) { const a = T - guard.says.at; bubble(guard.says.t, W / 2 + 62, Y.guard() - 92, ease(clamp(a * 7)) * (1 + Math.sin(a * 22) * .06 * Math.exp(-a * 6)) * clamp((guard.says.last - a) * 8)); }
  }
  // the numbers, and what burns behind them
  if (boxes && !boxes.gone) {
    const y = Y.box(), a = ease(clamp((T - boxes.in) * 9)), held = boxes.hold ? clamp((T - boxes.hold) * 3) : 0, jit = held * rnd(-2, 2), k = clamp(heat * 1.15, 0, 1.3), dx = 73 - held * 22; g.save(); g.globalAlpha = a;
    if (boxes.total === undefined) {
      if (phase === 'count' && k > .1) flames(W / 2 - 138, y + 12, 276, 128, k);
      if (phase !== 'count') text(boxes.name, W / 2, y - 47, 38, GOLD, { sc: boxes.ns.v, line: 6 });
      for (const [v, s, x, col, dark] of [[boxes.p, boxes.ps, -dx, BLUE, '#173a66'], [boxes.m, boxes.ms, dx, RED, '#6b2419']]) { g.save(); g.translate(W / 2 + x + jit, y); g.scale(s.v, s.v); pane(-60, -23, 120, 52, 12, INK); pane(-57, -20, 114, 46, 10, dark); pane(-57, -20, 114, 41, 10, col); text(fmt(v), 0, 0, 43, '#fff', { line: 4 }); g.restore(); }
      text('×', W / 2 + jit, y, 34);
    } else { if (k > .5) flames(W / 2 - 150, y + 34, 300, 150, k); text(fmt(boxes.total), W / 2, y, 78, k > .5 ? '#fff' : GOLD, { sc: boxes.ts.v, line: 9 }); } g.restore();
  }
  for (const c of gone) card(c); for (const c of hand) card(c, phase === 'count'); for (const c of table) card(c, c.off);
  charms.forEach(c => { charm(c); if (phase !== 'count' || !words.length) text(CHARMS[c.id][1], c.x.v, c.y.v + 42, CHARMS[c.id][1].length > 9 ? 15 : 17, CREAM, { line: 4, a: clamp(1 - Math.abs(c.y.v - Y.charm()) / 30) }); });
  if (phase === 'shop') drawShop();
  // on top
  if (comet) { const t = clamp((T - comet.at) / comet.last), y = lerp(Y.box(), Y.guard(), t * t); spark(W / 2 + rnd(-20, 20), y + 20, GOLD, 3); text(fmt(comet.total), W / 2, y, 78, '#fff', { sc: 1 - t * .35, line: 9 }); }
  for (const b of bits) { const a = clamp(b.life / b.max * 1.6); if (b.ring) { const t = 1 - b.life / b.max; g.globalAlpha = 1 - t; g.strokeStyle = b.col; g.lineWidth = 10 * (1 - t) + 1; g.beginPath(); g.arc(b.x, b.y, 14 + ease(t) * 190, 0, 7); g.stroke(); } else { g.globalAlpha = a * (b.soft || 1); g.fillStyle = b.col; const z = Math.max(1.5, b.size * (.4 + a * .6)); g.fillRect(b.x - z / 2, b.y - z / 2, z, z); } } g.globalAlpha = 1;
  for (const w of words) { const t = T - w.at; text(w.t, w.x, w.y - ease(clamp(t * 2)) * 16, w.size, w.col, { sc: 1 + 1.1 * Math.exp(-t * 16), a: clamp((w.last - t) * 6), rot: w.r, line: 6 }); }
  // top and bottom stay still
  g.setTransform(S, 0, 0, S, OX * S, 0); const st = STAIRS[game.stair]; text(phase === 'shop' ? "The ghost's table" : `Stair ${st.n} of 3`, 14, 27, 32, CREAM, { align: 'left', line: 5 }); if (phase !== 'shop') text(st.name, 14, 51, 20, 'rgba(255,246,228,.85)', { align: 'left', line: 3 });
  put('button', W - 118, 24, 1.7); text(Math.round(purse), W - 102, 28, 32, GOLD, { line: 5, align: 'left' }); for (const o of ghosts) { const t = ease((T - o.at) / o.last); put('button', lerp(o.x, W - 108, t), lerp(o.y, 28, t) - Math.sin(t * 3.1) * 40, 1.6); }
  button('sound', Sound.on ? '♪' : '×', W - 46, 8, 38, 36, 'rgba(255,246,228,.14)', 'rgba(0,0,0,0)', true, () => Sound.toggle());
  if (game.pay) game.pay.forEach(([t, n], i) => { const y = Y.guard() + 14 + (i + 1) * 34; text(t, W / 2 - 110, y, 29, CREAM, { align: 'left', line: 5 }); text('+' + n, W / 2 + 110, y, 32, GOLD, { align: 'right', line: 5 }); });
  if (banner && T - banner.at < banner.last) { const t = T - banner.at, y = phase === 'won' ? 250 : banner.big ? Y.table() - 78 : Y.bar() + 40; text(banner.text, W / 2, y, banner.big ? 56 : 27, banner.big ? GOLD : CREAM, { sc: 1 + 1.4 * Math.exp(-t * 15), a: clamp((banner.last - t) * 6), line: banner.big ? 9 : 5, rot: banner.big ? -.025 : 0 }); }
  const by = Y.buttons() - 26, n = up().length;
  if (phase === 'pick' || phase === 'deal') { g.save(); g.globalAlpha = phase === 'pick' ? 1 : .6; button('play', 'Play', 10, by, 134, 54, GOLD, '#b9822b', n > 0 && phase === 'pick', play, `${game.hands} ${game.hands === 1 ? 'hand' : 'hands'} left`); button('sort', bySuit ? '9 8 7' : 'Suits', 152, by + 4, 86, 46, '#2c5b62', '#173a40', phase === 'pick', () => { bySuit = !bySuit; Sound.deal(); layoutHand(); }, null); button('swap', 'Swap', 246, by, 134, 54, '#e8674a', '#93351f', n > 0 && game.swaps > 0 && phase === 'pick', swap, `${game.swaps} left`); g.restore(); }
  if (phase === 'shop') button('next', 'Next stair', 60, by, 270, 54, GOLD, '#b9822b', true, () => { goods.forEach(c => { c.y.to = -120; gone.push(); }); goods = []; game.stair++; startStair(); }, STAIRS[game.stair + 1].name);
  if (phase === 'over' || phase === 'won') { if (phase === 'over') text('Out of hands', W / 2, Y.bar() + 54, 52, GOLD, { line: 9 }); if (game.biggest) { text('Your best hand', W / 2, Y.table() - 4, 26, CREAM); text(fmt(game.biggest.total), W / 2, Y.table() + 40, 62, GOLD, { line: 8 }); text(game.biggest.name, W / 2, Y.table() + 80, 28); } text('Music: Jazzy Battle Theme by MintoDog', W / 2, by - 22, 19, 'rgba(255,246,228,.75)', { line: 3 }); button('again', 'Once more', 60, by, 270, 54, GOLD, '#b9822b', true, restart); }
  drawHints(); if (flash > 0) { g.globalAlpha = flash; g.fillStyle = '#fff'; g.fillRect(-OX, 0, $c.width / S, H); g.globalAlpha = 1; }
}
function drawHints() {
  if (phase !== 'pick' || !hint) return; const line = t => text(t, W / 2, Y.table() - 6, 31, GOLD, { line: 6, sc: 1 + Math.sin(real * 4) * .015 });
  const point = r => hand.filter(c => c.r === r && !c.up).forEach(c => finger(c.x.v - 8, c.y.v - 48));
  if (hint === 'pair') { line('Two alike are a pair. Tap them'); point(10); } else if (hint === 'more') { line('And another pair'); point(5); } else if (hint === 'play') { line('Points times multiplier. Play it'); finger(77, Y.buttons() - 30); }
  else if (hint === 'swap') { line('Nothing good? Pick what you do not want'); if (up().length) finger(313, Y.buttons() - 30); }
}
function drawShop() {
  const y = shopY(); if (!taught.shop) text('A charm helps with every hand', W / 2, y - 92, 29, GOLD, { line: 6 });
  goods.forEach((c, i) => { charm(c); const [name, , what] = CHARMS[c.id], can = game.buttons >= c.price && charms.length < 5; g.save(); g.globalAlpha = clamp(1 - Math.abs(c.y.v - c.y.to) / 60); text(name, c.x.v, y + 66, 25, CREAM, { line: 5 }); let l = '', k = 0; for (const w of [...what.split(' '), null]) { if (w === null || (l + w).length > 15) { text(l.trim(), c.x.v, y + 92 + k++ * 20, 20, 'rgba(255,246,228,.9)', { line: 3 }); l = ''; } l += w + ' '; } button('buy' + i, String(c.price), c.x.v - 40, y + 158, 80, 46, can ? GOLD : '#6b5a7c', can ? '#b9822b' : '#3f3350', can, () => buy(c)); put('button', c.x.v + 11, y + 172, 1.3); g.restore(); });
  if (!goods.length) text('Sold out. Even the table', W / 2, y, 30);
}

// ---- touch
const at = e => { const b = $c.getBoundingClientRect(); return [(e.clientX - b.left) * $c.width / b.width / S - OX, (e.clientY - b.top) * $c.height / b.height / S]; };
let pressed = null;
$c.addEventListener('pointerdown', e => {
  e.preventDefault(); Sound.start(); if (!game) return; const [x, y] = at(e); pressed = buttons.findLast(b => x > b.x - 4 && x < b.x + b.w + 4 && y > b.y - 4 && y < b.y + b.h + 6); if (pressed) { pressed.down = true; pressed.z.w = -3; return; }
  if (phase === 'count') { hurry = true; return; } if (phase !== 'pick') return; const c = hand.findLast(c => Math.abs(x - c.x.v) < 33 && Math.abs(y - c.y.v) < 48); if (c) toggle(c);
}, { passive: false });
addEventListener('pointerup', e => { if (!pressed) return; const b = pressed, [x, y] = at(e); pressed = null; b.down = false; b.z.w = 5; if (x > b.x - 14 && x < b.x + b.w + 14 && y > b.y - 14 && y < b.y + b.h + 14) b.on ? b.act() : Sound.no(); });
addEventListener('pointercancel', () => { if (pressed) pressed.down = false; pressed = null; });
addEventListener('keydown', e => { if (!game) return; Sound.start(); if (phase === 'pick') { const i = +e.key - 1; if (i >= 0 && hand[i]) toggle(hand[i]); if (e.key === 'Enter') play(); if (e.key === 's') swap(); } else if (e.key === 'Enter') (BUTTON[{ shop: 'next', over: 'again', won: 'again' }[phase]])?.act(); });
function size() { const d = Math.min(3, devicePixelRatio || 1), w = innerWidth, h = innerHeight; $c.width = w * d; $c.height = h * d; const s = Math.min(w / 390, h / 690); S = s * d; W = 390; H = h / s; OX = (w / s - 390) / 2; if (game) { layoutHand(); layoutCharms(); if (guard) guard.y.to = Y.guard(); table.forEach(c => c.y.to = Y.table()); } }
addEventListener('resize', size); let last = 0, auto = true;
function frame(t) { if (auto) { advance(Math.min(.05, (t - last) / 1000 || 0)); draw(); } last = t; requestAnimationFrame(frame); }
(async () => {
  size(); g.fillStyle = '#12232b'; g.fillRect(0, 0, $c.width, $c.height);
  try {
    const txt = await (await fetch('stairs.txt')).text(); for (const l of txt.trim().split('\n')) { const [n, x, y, w, h, ax, ay] = l.split(' '); sprites[n] = { x: +x, y: +y, w: +w, h: +h, ax: +ax, ay: +ay }; }
    img = new Image(); img.src = 'stairs.png'; await img.decode(); white = document.createElement('canvas'); white.width = img.width; white.height = img.height; const x = white.getContext('2d'); x.drawImage(img, 0, 0); x.globalCompositeOperation = 'source-in'; x.fillStyle = '#fff'; x.fillRect(0, 0, img.width, img.height);
    await Promise.race([document.fonts?.load(`400 20px 'Jersey 10'`).catch(() => { }), new Promise(ok => setTimeout(ok, 1500))]);
  } catch { g.fillStyle = CREAM; g.font = '24px monospace'; g.fillText('It did not load. Reload the page.', 20, 200); return; }
  restart(); requestAnimationFrame(frame);
})();
window.stairs = { advance, draw, get s() { return { phase, hand, charms, goods, guard, game, boxes, heat, hint, up: up(), T }; }, toggle, play, swap, buy, stop() { auto = false; }, press: id => BUTTON[id].act(), reset() { taught = {}; restart(); } };
