// ---- the rules. No drawing in here, so the pacing can be played thousands of times by script.
const CELL = 54, COLS = 7, ROWS_N = 10, OX = 6, OY = 128, WAVES = 10;
const HEROES = {
  kettle: { name: 'Pip', job: 'Steams a whole group', dmg: 7, rate: 1.2, reach: 112, cost: 12, move: 'Boil over', moveIs: 'Hits everything at once', charge: 24, colour: '#2A7C7C' },
  cactus: { name: 'Moss', job: 'Quick and prickly, one at a time', dmg: 5.5, rate: 0.45, reach: 132, cost: 10, move: 'Spine storm', moveIs: 'Fourteen spines, no aiming', charge: 20, colour: '#3B7737' },
  lamp: { name: 'Wick', job: 'Slows whatever it lights up', dmg: 3, rate: 0.75, reach: 118, cost: 14, move: 'Lights on', moveIs: 'Everything slows right down', charge: 26, colour: '#8A6210' },
  broom: { name: 'Bram', job: 'Sweeps dust back up the path', dmg: 13, rate: 1.35, reach: 92, cost: 18, move: 'Big sweep', moveIs: 'Sends everyone back a bit', charge: 24, colour: '#9A3A31' },
};
const KINDS = Object.keys(HEROES), GATES = [3, 6, 10];
// Three either/or picks per hero. Swap them whenever you like, it is always free.
const SKILLS = {
  kettle: [[['Rolling boil', 'Steam covers 40% more floor'], ['Whistle', 'Every third puff stops dust for a moment']], [['Double spout', 'A second puff on another foe'], ['Scalding', 'Steam keeps burning for 3 seconds']], [['Tea for everyone', 'The other three are 20% quicker'], ['Full kettle', 'Boil over hits twice as hard']]],
  cactus: [[['Two spines', 'Hits two at once'], ['Long spines', 'Reaches 35% further']], [['Prickly', 'Anything hit takes 20% more from all'], ['Growth spurt', '35% quicker']], [['Sharp eye', 'One in five hits is triple'], ['In bloom', 'Hits bosses twice as hard']]],
  lamp: [[['Warm glow', 'Slows a lot more'], ['Wide shade', 'Lights three more at once']], [['Night light', 'Slowed dust takes 30% more from all'], ['Bright spark', 'Triple damage']], [['Fairy lights', 'Slowness lasts twice as long'], ['Spotlight', 'Bosses slow down fully too']]],
  broom: [[['Long sweep', 'Pushes twice as far'], ['Stiff bristles', '50% more damage']], [['Dustpan', 'Swept dust is worth 50% more'], ['Quick feet', '35% quicker']], [['Clean sweep', 'Every fifth sweep hits everything'], ['Team player', 'The other three hit 20% harder']]],
};
const GEAR = {
  thimble: { slot: 'head', name: 'Thimble helmet', does: '25% more damage', from: 'Kitchen, wave 5' },
  cosy: { slot: 'head', name: 'Tea cosy', does: 'Reaches 20% further', from: 'Kitchen, boss' },
  bell: { slot: 'charm', name: 'Little bell', does: '15% quicker', from: 'Living room, wave 5' },
  bow: { slot: 'charm', name: 'Bow tie', does: '50% more to bosses', from: 'Living room, boss' },
  crown: { slot: 'head', name: 'Paper crown', does: 'Everyone earns 20% more', from: 'Attic, wave 5' },
  sock: { slot: 'charm', name: 'Lucky sock', does: 'One hit in five counts twice', from: 'Attic, wave 8' },
  nightcap: { slot: 'head', name: 'Duke’s nightcap', does: 'Big move ready twice as fast', from: 'Attic, boss' },
};
const DROPS = { '0:5': 'thimble', '0:10': 'cosy', '1:5': 'bell', '1:10': 'bow', '2:5': 'crown', '2:8': 'sock', '2:10': 'nightcap' };
const HOUSE = [
  [['jar', 'Bigger button jar', 'Fills for 12 hours while you are out, not 8'], ['floor', 'Squeaky floorboard', 'Dust moves 10% slower in every room']],
  [['radiator', 'Warm radiator', 'Everyone is 12% quicker'], ['cushion', 'Good cushion', 'Everyone hits 15% harder']],
  [['window', 'Open window', 'Everything earns 25% more'], ['photos', 'Photo wall', 'Big moves are ready 30% faster']],
];
const TWISTS = { windy: ['Windy week', 'Dust is quicker, buttons count double'], heavy: ['Heavy dust', 'Half as many, twice as tough, big moves come faster'] };
const CARDS = {
  steam: ['Bigger steam', 'Pip covers 25% more floor', 'kettle'], spine: ['Extra spine', 'Moss hits one more', 'cactus'], glow: ['Brighter bulb', 'Wick slows more', 'lamp'], push: ['Heavy broom', 'Bram pushes further', 'broom'],
  lunch: ['Good breakfast', 'Everyone hits 20% harder'], music: ['Loud music', 'Everyone is 15% quicker'], pocket: ['Deep pockets', '25% more buttons'], wind: ['Second wind', 'Big moves 25% faster'], mat: ['Sticky mat', 'Dust is 12% slower'], boss: ['A proper plan', '35% more to bosses'],
};
const ROOMS = [
  { name: 'Kitchen', guard: 'the biscuit jar', boss: 'Big Bun', path: [[1, -3], [1, 1], [5, 1], [5, 3], [1, 3], [1, 5], [5, 5], [5, 7], [3, 7], [3, 9]] },
  { name: 'Living room', guard: 'the good cushion', boss: 'the Left Sock', path: [[5, -3], [5, 2], [1, 2], [1, 5], [3, 5], [3, 4], [5, 4], [5, 7], [1, 7], [1, 9], [3, 9]] },
  { name: 'Attic', guard: 'the photo box', boss: 'Duke Dustin', path: [[3, -3], [3, 0], [0, 0], [0, 2], [6, 2], [6, 5], [1, 5], [1, 7], [4, 7], [4, 9]] },
];
// The stairs behind the wardrobe: the endless part. Each landing has one odd thing about it, and they go round for ever.
const LANDINGS = [
  { name: 'Coats', is: 'Dust hides in the coats. Reach is a bit shorter', reach: 0.85 }, { name: 'The wet landing', is: 'Slippery. Dust is quicker, buttons count half as much again', pace: 1.2, gold: 1.5 }, { name: 'Lamps, all of them', is: 'Bright. Everyone is a quarter quicker', rate: 1.25 },
  { name: 'The heavy landing', is: 'Half as many, twice as big', half: 1 }, { name: 'Nobody’s bedroom', is: 'Big moves are ready twice as often', charge: 2 }, { name: 'More coats', is: 'A crowd. More dust, all of it weaker', crowd: 1 }, { name: 'The long echo', is: 'Every tenth hit counts four times', echo: 1 },
];
const SNORE = 20;
const FOES = { bunny: { hp: 15, v: 34, gold: 1, r: 15 }, sock: { hp: 11, v: 56, gold: 1, r: 14 }, clump: { hp: 42, v: 24, gold: 2.4, r: 17 }, boss: { hp: 330, v: 15, gold: 26, r: 30 } };
const fresh = () => ({ buttons: 0, lvl: { kettle: 1, cactus: 1, lamp: 1, broom: 1 }, skill: { kettle: [], cactus: [], lamp: [], broom: [] }, gear: { kettle: {}, cactus: {}, lamp: {}, broom: {} }, own: [], team: ['kettle', 'cactus'], room: 0, wave: 1, house: [], clean: 0, twist: null, cards: [], offer: null, scene: 'open', fix: null, spots: {}, seen: {}, end: false });
const clip = (v, a, b) => Math.min(b, Math.max(a, v));
class Nest {
  constructor(s) { this.s = s; this.news = []; this.t = 0; this.charge = {}; this.enter(); }
  enter() {
    const T = this.up(), src = ROOMS[T ? (Math.floor((T.floor - 1) / 5) * 2 + 2) % 3 : this.s.room], flip = T && Math.floor((T.floor - 1) / 5) % 2; const R = flip ? { ...src, path: src.path.map(([c, r]) => [6 - c, r]) } : src; this.map = R; this.look = ROOMS.indexOf(src); this.spotKey = T ? 't' + this.look + (flip ? 'f' : '') : this.s.room; this.pts = R.path.map(([c, r]) => [OX + c * CELL + CELL / 2, OY + r * CELL + CELL / 2]); this.seg = []; this.len = 0; for (let i = 1; i < this.pts.length; i++) { const d = Math.hypot(this.pts[i][0] - this.pts[i - 1][0], this.pts[i][1] - this.pts[i - 1][1]); this.seg.push(d); this.len += d; }
    this.road = new Set(); for (let i = 1; i < R.path.length; i++) { let [c, r] = R.path[i - 1]; const [c2, r2] = R.path[i]; for (;;) { this.road.add(c + ',' + r); if (c === c2 && r === r2) break; c += Math.sign(c2 - c); r += Math.sign(r2 - r); } }
    this.heroes = []; this.s.team.forEach((k) => this.stand(k)); this.calm(1.6);
  }
  up() { return this.s.tower && this.s.tower.on ? this.s.tower : null; }
  land() { const T = this.up(); return T ? LANDINGS[Math.floor((T.floor - 1) / 10) % LANDINGS.length] : null; }
  // Going up and coming down. Your floor waits for you, and leaving costs nothing.
  climb(on) { const s = this.s; s.tower = s.tower || { floor: 1, best: 0, on: false, cards: [] }; const had = s.cards; if (on === s.tower.on) return; s.tower.on = on; s.cards = on ? s.tower.cards : []; if (!on) s.tower.cards = had; s.offer = null; if (on) s.scene = s.tower.best ? null : 'tower'; this.enter(); }
  // On the stairs the dust gets quicker with height, and impatient if a floor drags on. Nobody wants a stand-off.
  rush() { const T = this.up(); return T ? (1 + 0.012 * Math.min(T.floor, 60)) * (1 + Math.max(0, this.t - (this.since || 0) - 32) * 0.05) : 1; }
  calm(wait) { this.foes = []; this.shots = []; this.puffs = []; this.queue = []; this.gap = wait; this.lives = 10; this.fight = false; }
  at(d) { for (let i = 0; i < this.seg.length; i++) { if (d <= this.seg[i] || i === this.seg.length - 1) { const k = Math.min(1, d / this.seg[i]), a = this.pts[i], b = this.pts[i + 1]; return [a[0] + (b[0] - a[0]) * k, a[1] + (b[1] - a[1]) * k]; } d -= this.seg[i]; } }
  xy(h) { return [OX + h.c * CELL + CELL / 2, OY + h.r * CELL + CELL / 2]; }
  free(c, r) { return c >= 0 && r >= 0 && c < COLS && r < ROWS_N && !this.road.has(c + ',' + r) && !this.heroes.some((h) => h.c === c && h.r === r); }
  // Heroes find a good spot by themselves; you can always move them.
  stand(k) {
    const kept = (this.s.spots[this.spotKey] || {})[k]; let best = null; if (kept && this.free(kept[0], kept[1])) best = [0, ...kept]; else for (let c = 0; c < COLS; c++) for (let r = 0; r < ROWS_N - 1; r++) if (this.free(c, r)) { let n = 0; const [x, y] = this.xy({ c, r }); for (let d = 150; d < this.len; d += 9) { const p = this.at(d); if (Math.hypot(p[0] - x, p[1] - y) < HEROES[k].reach) n += k === 'lamp' || k === 'broom' ? 1.3 - Math.abs(d / this.len - 0.6) : 1; } this.heroes.forEach((h) => { const q = Math.abs(h.c - c) + Math.abs(h.r - r); if (q < 3) n *= 0.55 + q * 0.12; }); if (!best || n > best[0]) best = [n, c, r]; }
    this.heroes.push({ id: k, kind: k, c: best[1], r: best[2], wait: 0, kick: 0, n: 0 }); if (this.charge[k] == null) this.charge[k] = 0;
  }
  put(h, c, r) { const o = this.heroes.find((q) => q.c === c && q.r === r); if (o && o !== h) { o.c = h.c; o.r = h.r; } else if (!this.free(c, r)) return false; h.c = c; h.r = r; const m = (this.s.spots[this.spotKey] = {}); this.heroes.forEach((q) => { m[q.kind] = [q.c, q.r]; }); return true; }
  has(k, tier, side) { return this.s.team.includes(k) && this.s.skill[k][tier] === side; }
  wears(k, g) { const w = this.s.gear[k]; return w.head === g || w.charm === g; }
  cards(id) { return this.s.cards.filter((c) => c === id).length; }
  home(id) { return this.s.house.includes(id); }
  stats(k) {
    const s = this.s, H = HEROES[k], q = this.cards; let dmg = H.dmg * Math.pow(1.3, s.lvl[k] - 1) * (1 + 0.4 * s.clean) * Math.pow(1.2, this.cards('lunch')) * (this.home('cushion') ? 1.15 : 1), rate = H.rate / Math.pow(1.15, this.cards('music')) / (this.home('radiator') ? 1.12 : 1), reach = H.reach;
    if (this.wears(k, 'thimble')) dmg *= 1.25; if (this.wears(k, 'cosy')) reach *= 1.2; if (this.wears(k, 'bell')) rate /= 1.15; if (k !== 'kettle' && this.has('kettle', 2, 0)) rate /= 1.2; if (k !== 'broom' && this.has('broom', 2, 1)) dmg *= 1.2;
    if (k === 'cactus') { if (this.has(k, 0, 1)) reach *= 1.35; if (this.has(k, 1, 1)) rate /= 1.35; } if (k === 'lamp' && this.has(k, 1, 1)) dmg *= 3; if (k === 'broom') { if (this.has(k, 0, 1)) dmg *= 1.5; if (this.has(k, 1, 1)) rate /= 1.35; }
    const A = this.land(); if (A) { reach *= A.reach || 1; rate /= A.rate || 1; } return { dmg, rate, reach };
  }
  cost(k) { return Math.round(HEROES[k].cost * Math.pow(1.38, this.s.lvl[k] - 1)); }
  level(k) { const c = this.cost(k); if (this.s.buttons < c) return false; this.s.buttons -= c; this.s.lvl[k]++; const h = this.heroes.find((q) => q.kind === k); if (h) { const p = this.xy(h); this.puff(p[0], p[1], '#F2C14E', 12); h.kick = 1; } return true; }
  open(k) { return GATES.findIndex((g, i) => this.s.lvl[k] >= g && this.s.skill[k][i] == null); }
  stage() { const T = this.up(); if (T) return 30 + T.floor; return this.s.room * WAVES + this.s.wave; }
  tough() { const T = this.up(), n = T ? 29 : this.stage() - 1, up = T ? 0.5 * Math.pow(1.165, T.floor) : 1; return up * Math.pow(1.25, Math.min(n, 10)) * Math.pow(1.33, clip(n - 10, 0, 10)) * Math.pow(1.36, Math.max(0, n - 20)); }
  worth() { const A = this.land(); return (A && A.gold ? A.gold : 1) * Math.pow(1.17, this.stage() - 1) * Math.pow(1.25, this.cards('pocket')) * (this.home('window') ? 1.25 : 1) * (KINDS.some((k) => this.wears(k, 'crown')) ? 1.2 : 1) * (this.s.twist === 'windy' ? 2 : 1); }
  perMinute() { return 9 * this.worth(); }
  idle() { return this.perMinute() * 0.05; }
  hours() { return this.home('jar') ? 12 : 8; }
  away(min) { return Math.round(Math.min(min, this.hours() * 60) * this.idle()); }
  begin() {
    const T = this.up(), A = this.land() || {}, w = T ? ((T.floor - 1) % 10) + 1 : this.s.wave, boss = w === WAVES, q = []; let n = boss ? 6 : 6 + Math.floor(w * 0.9); if (T) n += Math.min(8, Math.floor(T.floor / 12)); if (A.half) n = Math.ceil(n / 2); if (A.crowd) n = Math.ceil(n * 1.7); this.breath = SNORE * 0.6; this.since = this.t; if (this.s.twist === 'heavy') n = Math.ceil(n / 2);
    for (let i = 0; i < n; i++) q.push((w >= 4 || this.s.room) && i % 4 === 3 ? 'clump' : (w >= 2 || this.s.room) && i % 3 === 1 ? 'sock' : 'bunny'); if (boss) q.splice(3, 0, 'boss');
    this.queue = q.map((k, i) => ({ k, at: this.t + 0.2 + i * (A.crowd ? 0.65 : T ? 0.9 : 1.05) })); this.fight = true;
  }
  hurt(f, n, k) { if (f.hp <= 0) return; if ((this.land() || {}).echo && (this.hits = (this.hits || 0) + 1) % 10 === 0) { n *= 4; f.star = 0.4; } if (f.k === 'boss') { n *= Math.pow(1.35, this.cards('boss')); if (k && this.wears(k, 'bow')) n *= 1.5; if (k === 'cactus' && this.has('cactus', 2, 1)) n *= 2; } if (f.slow > 0 && this.has('lamp', 1, 0)) n *= 1.3; if (f.mark > 0) n *= 1.2; if (k && this.wears(k, 'sock') && Math.random() < 0.2) n *= 2; if (k === 'cactus' && this.has('cactus', 2, 0) && Math.random() < 0.2) { n *= 3; f.star = 0.4; } f.hp -= n; f.hit = 0.12; }
  puff(x, y, c, n) { for (let i = 0; i < n; i++) { const a = Math.random() * 6.3, v = 20 + Math.random() * 50; this.puffs.push({ x, y, vx: Math.cos(a) * v, vy: Math.sin(a) * v - 20, life: 0.6, c }); } }
  need(k) { return (HEROES[k].charge / Math.pow(1.25, this.cards('wind')) / (this.home('photos') ? 1.3 : 1) / (this.s.twist === 'heavy' ? 1.5 : 1) / ((this.land() || {}).charge || 1)) * (this.wears(k, 'nightcap') ? 0.5 : 1); }
  ready(k) { return this.charge[k] >= this.need(k); }
  // Big moves fire by themselves after a moment. Tapping first makes them half as strong again.
  big(k, mine) {
    if (!this.ready(k) || !this.foes.length) return false; this.charge[k] = 0; const p = mine ? 1.5 : 1, d = this.stats(k).dmg * p, h = this.heroes.find((q) => q.kind === k), [x, y] = this.xy(h); h.kick = 1; this.shout = { k, t: 1.1, mine };
    if (k === 'kettle') { const m = d * 3.2 * (this.has(k, 2, 1) ? 2 : 1); this.foes.forEach((f) => { const q = this.at(f.d); this.hurt(f, m, k); this.shots.push({ x, y, x2: q[0], y2: q[1], life: 0.5, k: 'steam', R: 34 }); }); }
    if (k === 'cactus') for (let i = 0; i < 14; i++) { const f = this.foes[Math.floor(Math.random() * this.foes.length)], q = this.at(f.d); this.hurt(f, d * 1.6, k); this.shots.push({ x, y, x2: q[0], y2: q[1], life: 0.1 + i * 0.03, k: 'spine' }); }
    if (k === 'lamp') { this.lit = 4 * p; this.foes.forEach((f) => { f.slow = Math.max(f.slow, 4 * p); this.hurt(f, d * 2, k); }); }
    if (k === 'broom') { this.foes.forEach((f) => { this.hurt(f, d * 1.6, k); f.d = Math.max(112, f.d - ((f.k === 'boss' ? 25 : 90) * p) / this.rush() ** 2); }); this.shots.push({ x, y, life: 0.4, k: 'sweep', R: 220 }); }
    return true;
  }
  deal() { const pool = Object.keys(CARDS).filter((c) => !CARDS[c][2] || this.s.team.includes(CARDS[c][2])), out = []; while (out.length < 3) { const c = pool.splice(Math.floor(Math.random() * pool.length), 1)[0]; out.push(c); } this.s.offer = out; }
  take(c) { this.s.cards.push(c); this.s.offer = null; }
  won() {
    const T = this.up(); if (T) { this.s.buttons += Math.round(4 * this.worth()); this.fight = false; this.gap = 1.1; this.lives = 10; const top = T.floor > T.best; if (top) T.best = T.floor; if (T.floor % 3 === 0 && !this.s.offer) this.deal(); if (T.floor % 10 === 0) this.news.push({ t: 'landing', n: T.floor + 1 }); T.floor++; if ((T.floor - 1) % 5 === 0) this.enter(); return; }
    const s = this.s, w = s.wave, key = s.room + ':' + w; s.buttons += Math.round(4 * this.worth()); this.fight = false; this.gap = 1.5; this.lives = 10; if (DROPS[key] && !s.own.includes(DROPS[key])) { s.own.push(DROPS[key]); this.news.push({ t: 'gear', id: DROPS[key] }); }
    if (!s.room && w === 2 && !s.team.includes('lamp')) { s.team.push('lamp'); this.stand('lamp'); this.news.push({ t: 'join', k: 'lamp' }); } if (!s.room && w === 4 && !s.team.includes('broom')) { s.team.push('broom'); this.stand('broom'); this.news.push({ t: 'join', k: 'broom' }); }
    if (w === WAVES) { s.scene = 'after' + s.room; s.fix = s.room; return; } if (w % 2 === 1 && !s.offer) this.deal(); s.wave++; if (s.wave === WAVES) s.scene = 'boss' + s.room;
  }
  repair(id) { const s = this.s; s.house.push(id); s.fix = null; s.cards = []; s.offer = null; if (s.room === 2) { s.end = true; return; } s.room++; s.wave = 1; s.scene = 'room' + s.room; this.enter(); }
  spring(twist) { const s = this.s; s.clean++; if (s.tower) s.tower.on = false; s.twist = twist; s.end = false; s.room = 0; s.wave = 1; s.cards = []; s.offer = null; KINDS.forEach((k) => { s.lvl[k] = 3; }); s.buttons = 0; s.house = []; s.scene = 'again'; this.enter(); }
  lost() { const s = this.s, T = this.up(); this.calm(2.2); if (T) { const base = Math.floor((T.floor - 1) / 10) * 10 + 1; T.floor = Math.max(base, T.floor - 1); this.news.push({ t: 'lost' }); this.enter(); this.gap = 2.2; return; } s.wave = Math.max(1, s.wave - 1); this.news.push({ t: 'lost' }); }
  held() { const s = this.s; return !!(s.scene || s.fix != null || (s.end && !this.up())); }
  tick(dt) {
    if (this.held()) return; this.t += dt; this.lit = Math.max(0, (this.lit || 0) - dt); if (this.shout && (this.shout.t -= dt) <= 0) this.shout = null;
    if (!this.fight) { this.gap -= dt; if (this.gap <= 0) this.begin(); }
    while (this.queue.length && this.queue[0].at <= this.t) { const { k } = this.queue.shift(), hp = FOES[k].hp * this.tough() * (this.s.twist === 'heavy' ? 2 : 1) * (this.up() && k === 'boss' ? 0.75 : 1) * ((this.land() || {}).half ? 2 : (this.land() || {}).crowd ? 0.6 : 1) * (1 + 0.55 * this.s.clean); this.foes.push({ id: Math.random(), k, hp, max: hp, d: 118, slow: 0, hit: 0, mark: 0, burn: 0, stop: 0, wob: Math.random() * 6 }); }
    const glow = (this.has('lamp', 0, 0) ? 0.42 : 0.6) * Math.pow(0.88, this.cards('glow')), pace = Math.pow(0.88, this.cards('mat')) * (this.home('floor') ? 0.9 : 1) * (this.s.twist === 'windy' ? 1.25 : 1) * ((this.land() || {}).pace || 1) * this.rush();
    // The Duke sleeps at the bottom of the stairs. In: all the dust slides back. Out: it slides on a little.
    let gust = 0; if (this.up() && this.fight && this.foes.length) { this.breath -= dt; if (this.breath < 3.2) { gust = this.breath > 1.9 ? -52 : this.breath < 1.1 ? 26 : 0; if (this.breath <= 0) this.breath = SNORE; } } this.gust = gust;
    for (const f of this.foes) { for (const q of ['slow', 'hit', 'mark', 'stop', 'star']) f[q] = Math.max(0, (f[q] || 0) - dt); if (f.burn > 0) { f.burn -= dt; f.hp -= f.heat * dt; } const boss = f.k === 'boss', sl = f.slow > 0 ? (boss && !this.has('lamp', 2, 1) ? Math.sqrt(glow) : glow) : 1; f.d += FOES[f.k].v * dt * pace * sl * (f.stop > 0 ? (boss ? 0.6 : 0) : 1); if (gust && f.k !== 'boss') f.d = Math.max(112, f.d + gust * dt); if (f.d >= this.len - 8) { f.gone = true; this.lives -= boss ? 10 : 1; } }
    this.foes = this.foes.filter((f) => !f.gone);
    for (const h of this.heroes) {
      const k = h.kind; h.kick = Math.max(0, h.kick - dt * 5); this.charge[k] = Math.min(this.need(k) + 9, this.charge[k] + (this.fight ? dt : 0)); if (this.charge[k] >= this.need(k) + 2.5 && (this.foes.length > 2 || this.foes.some((f) => f.k === 'boss'))) this.big(k, false);
      h.wait -= dt; if (h.wait > 0) continue; const [x, y] = this.xy(h), S = this.stats(k), near = this.foes.filter((f) => f.hp > 0).map((f) => { const p = this.at(f.d); return { f, p, q: Math.hypot(p[0] - x, p[1] - y) }; }).filter((o) => o.q <= S.reach).sort((a, b) => b.f.d - a.f.d); if (!near.length) continue; h.wait = S.rate; h.kick = 1; h.n++;
      if (k === 'cactus') near.slice(0, 1 + (this.has(k, 0, 0) ? 1 : 0) + this.cards('spine')).forEach((o) => { this.hurt(o.f, S.dmg, k); if (this.has(k, 1, 0)) o.f.mark = 2; this.shots.push({ x, y, x2: o.p[0], y2: o.p[1], life: 0.14, k: 'spine' }); });
      if (k === 'kettle') { const R = 40 * (this.has(k, 0, 0) ? 1.4 : 1) * Math.pow(1.25, this.cards('steam')), aims = [near[0]]; if (this.has(k, 1, 0) && near.length > 1) aims.push(near[near.length - 1]); aims.forEach((o) => { this.foes.forEach((f) => { const p = this.at(f.d); if (Math.hypot(p[0] - o.p[0], p[1] - o.p[1]) < R) { this.hurt(f, S.dmg, k); if (this.has(k, 0, 1) && h.n % 3 === 0) f.stop = 0.7; if (this.has(k, 1, 1)) { f.burn = 3; f.heat = S.dmg * 0.3; } } }); this.shots.push({ x, y, x2: o.p[0], y2: o.p[1], life: 0.32, k: 'steam', R }); }); }
      if (k === 'lamp') { near.slice(0, 3 + (this.has(k, 0, 1) ? 3 : 0)).forEach((o) => { this.hurt(o.f, S.dmg, k); o.f.slow = Math.max(o.f.slow, 1.4 * (this.has(k, 2, 0) ? 2 : 1)); }); this.shots.push({ x, y, x2: near[0].p[0], y2: near[0].p[1], life: 0.3, k: 'beam' }); }
      if (k === 'broom') { const all = this.has(k, 2, 0) && h.n % 5 === 0; (all ? this.foes.map((f) => ({ f })) : near).forEach((o) => { this.hurt(o.f, S.dmg, k); o.f.swept = true; o.f.d = Math.max(112, o.f.d - (o.f.k === 'boss' ? 3 : 13) * (this.has(k, 0, 0) ? 2 : 1) * Math.pow(1.4, this.cards('push')) / this.rush() ** 2); }); this.shots.push({ x, y, life: 0.25, k: 'sweep', R: all ? 200 : S.reach }); }
    }
    for (const f of this.foes) if (f.hp <= 0) { const p = this.at(f.d), g = FOES[f.k].gold * this.worth() * (f.swept && this.has('broom', 1, 0) ? 1.5 : 1); this.s.buttons += g; this.puff(p[0], p[1], f.k === 'clump' ? '#9CC3D5' : '#B9B2A6', f.k === 'boss' ? 26 : 6); this.shots.push({ x: p[0], y: p[1], life: 0.7, k: 'coin' }); }
    this.foes = this.foes.filter((f) => f.hp > 0); this.shots = this.shots.filter((s) => (s.life -= dt) > 0); this.puffs = this.puffs.filter((p) => { p.x += p.vx * dt; p.y += p.vy * dt; return (p.life -= dt) > 0; });
    if (this.lives <= 0) { this.lost(); return; } if (this.fight && !this.queue.length && !this.foes.length) this.won();
  }
  // One next goal, always. The first thing on this list that is true.
  goal() {
    const s = this.s, spare = s.own.find((g) => !KINDS.some((k) => this.wears(k, g))); if (s.offer) return { text: (this.up() ? 'Pick a helper for the climb' : 'Pick a helper for this room'), go: 'offer', part: 1 }; if (spare && s.team.some((k) => !s.gear[k][GEAR[spare].slot])) return { text: 'Try on the ' + GEAR[spare].name.replace(/^[A-Z](?=[a-z]+ )/, (c) => c.toLowerCase()).replace('duke', 'Duke'), go: 'gear', k: s.team.find((k) => !s.gear[k][GEAR[spare].slot]), part: 1 }; const pick = s.team.find((k) => this.open(k) >= 0); if (pick) return { text: HEROES[pick].name + ' can learn something', go: 'skill', k: pick, part: 1 };
    const T = this.up(); if (T) { const b = Math.ceil(T.floor / 10) * 10; return T.floor > T.best && T.best > 0 ? { text: 'New best floor. Keep going', go: null, part: ((T.floor - 1) % 10) / 10 } : { text: 'Something big waits on floor ' + b + (T.best ? '. Best ' + T.best : ''), go: null, part: ((T.floor - 1) % 10) / 10 }; } if (s.wave >= 8) return { text: 'Beat ' + ROOMS[s.room].boss + ' at wave 10', go: null, part: (s.wave - 1) / 10 };
    let best = null; s.team.forEach((k) => { const g = GATES.find((q) => q > s.lvl[k]); if (g && (!best || g - s.lvl[k] < best.n)) best = { k, g, n: g - s.lvl[k] }; }); if (best) return { text: HEROES[best.k].name + ' to level ' + best.g + ' for a new trick', go: null, part: 1 - best.n / (best.g - (GATES[GATES.indexOf(best.g) - 1] || 1)) }; return { text: 'Beat ' + ROOMS[s.room].boss + ' at wave 10', go: null, part: (s.wave - 1) / 10 };
  }
}
