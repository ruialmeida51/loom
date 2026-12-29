{
const $ = id => document.getElementById(id), canvas = $('board'), g = canvas.getContext('2d', { alpha: false });
const calm = matchMedia('(prefers-reduced-motion:reduce)');
const SKY = { rooftops: ['#3d3a78', '#c99dc2'], gardens: ['#4f9fd6', '#9cc7a2'], market: ['#141638', '#523471'], harbour: ['#2f6f8f', '#87b2b4'], snow: ['#5a5fa8', '#cbcaea'] };
const DEEP = { rooftops: '#24143c', gardens: '#14352f', market: '#0d0f2a', harbour: '#0f2a3a', snow: '#2a2d60' };
const FONT = "'Jersey 10',ui-monospace,monospace", EAVES = 44;
const mod = (a, b) => (a % b + b) % b, lerp = (a, b, k) => a + (b - a) * k, clamp = (v, a, b) => Math.max(a, Math.min(b, v));

// Pictures: a sheet and a list of what is where on it.
const sheets = {};
async function sheet(name) {
  if (sheets[name]) return sheets[name];
  const [img, list] = await Promise.all([new Promise((ok, no) => { const i = new Image(); i.onload = () => ok(i); i.onerror = no; i.src = name + '.png'; }), fetch(name + '.txt').then(r => r.text())]);
  const at = {}; for (const l of list.trim().split('\n')) { const [n, ...v] = l.split(' '); at[n] = v.map(Number); }
  return sheets[name] = { img, at };
}

// Sounds: a handful, made on the first press.
let audio, loud = true, bank = {};
const store = { get(k, d) { try { return JSON.parse(localStorage.getItem('catdidit.' + k)) ?? d; } catch { return d; } }, set(k, v) { try { localStorage.setItem('catdidit.' + k, JSON.stringify(v)); } catch {} } };
loud = store.get('loud', true);
function wake() {
  if (audio) { if (audio.state === 'suspended') audio.resume(); return; }
  try { audio = new (window.AudioContext || window.webkitAudioContext)(); } catch { return; }
  for (const s of ['chime', 'coin', 'crash', 'jump', 'land', 'meow', 'ouch', 'pop', 'sparkle', 'swish', 'thump']) fetch(s + '.wav').then(r => r.arrayBuffer()).then(b => audio.decodeAudioData(b)).then(b => { bank[s] = b; }).catch(() => {});
}
function play(name, volume = .5, pitch = 1) {
  if (!loud || !audio || !bank[name]) return;
  const s = audio.createBufferSource(), v = audio.createGain(); s.buffer = bank[name]; s.playbackRate.value = pitch; v.gain.value = volume; s.connect(v).connect(audio.destination); s.start();
}

let S = 4, W = 292, H = 633, base = 392, dpr = 1, run, level, place, things, more, bits = [], paused = false, ready = false;
let camH = 0, camHWas = 0, streetH = 0, stood = 0;
let cam = 0, camWas = 0, catWas = { x: 0, h: 0 }, herWas = 0, left = 0, last = 0, jolt = 0, wipe = 0, squash = 0, squashV = 0, ghosts = [], shift = 0, clock = 0, combo = 0, comboLeft = 0, flung = null, shown = 0, heap = [], pushes = 0, awningAt = null, lit = -1, clean = true;
let best = store.get('best', {}), open = store.get('open', 1), n = Math.min(store.get('level', 1), open);

function size() {
  dpr = window.devicePixelRatio || 1; const w = Math.round(innerWidth * dpr), h = Math.round(innerHeight * dpr);
  S = Math.max(1, Math.floor(Math.min(w / 250, h / 400))); canvas.width = w; canvas.height = h; W = w / S; H = h / S; base = Math.round(H * (H > W ? .7 : .7)); g.imageSmoothingEnabled = false;
}
const catAt = () => Math.min(82 + Math.max(0, W - 292) * .2, 170);
const X = x => Math.round((x - cam + shift) * S), Y = h => Math.round((base - h + camH) * S + (jolt > 0 && !calm.matches ? Math.sin(jolt * 95) * jolt * 14 * S : 0));
/** A sprite with its own point on (x, h). */
function put(sh, name, x, h, o = {}) {
  const a = sh.at[name]; if (!a) return; const [sx, sy, w, hh, ax, ay] = a, k = o.k ?? 1; let px = X(x), py = Y(h);
  if (px < -90 * S * k || px > canvas.width + 90 * S * k) return;
  if (o.alpha != null) g.globalAlpha = o.alpha;
  if (o.turn || o.wide || o.flip) { g.save(); g.translate(px, py); if (o.turn) g.rotate(o.turn); g.scale((o.wide ?? 1) * (o.flip ? -1 : 1), o.high ?? 1); g.drawImage(sh.img, sx, sy, w, hh, -ax * S * k, -ay * S * k, w * S * k, hh * S * k); g.restore(); }
  else g.drawImage(sh.img, sx, sy, w, hh, px - ax * S * k, py - ay * S * k, w * S * k, hh * S * k);
  g.globalAlpha = 1;
}
function strip(name, from, y) {
  const [sx, sy, w, h] = place.at[name], ws = w * S; let x = -Math.round(mod(from, w) * S);
  for (; x < canvas.width; x += ws) g.drawImage(place.img, sx, sy, w, h, x, Math.round(y * S), ws, h * S);
}
const box = (x, h, w, hh, c) => { g.fillStyle = c; g.fillRect(X(x), Y(h), Math.ceil(w * S), Math.ceil(hh * S)); };
function write(text, px, py, size, colour, align = 'left', edge = '#2a1f45') {
  g.font = `400 ${Math.round(size * 1.35 * S)}px ${FONT}`; g.textAlign = align; g.textBaseline = 'middle';
  if (edge) { g.fillStyle = edge; for (const [a, b] of [[-1, 0], [1, 0], [0, -1], [0, 1], [0, 2]]) g.fillText(text, (px + a) * S, (py + b) * S); }
  g.fillStyle = colour; g.fillText(text, px * S, py * S);
}

function behind() {
  const [top, bottom] = SKY[level.place], at = place.at;
  g.fillStyle = top; g.fillRect(0, 0, canvas.width, canvas.height); strip('sky', 0, base - 440);
  if (at.stars) strip('stars', 0, Math.max(0, base - 420));
  const sun = at.sun; g.drawImage(place.img, sun[0], sun[1], sun[2], sun[3], Math.round(W * .6) * S, Math.round(base - 225 - sun[3] / 2) * S, sun[2] * S, sun[3] * S);
  [[235, 96, 3], [30, 150, 3], [330, 40, 3]].forEach(([x, y, v], i) => { const [sx, sy, w, h] = at['cloud_' + (i + 1)], apart = Math.max(380, W + w); g.drawImage(place.img, sx, sy, w, h, Math.round((mod(x - cam * .02 - clock * v + w, apart) - w) * S), Math.round((base - 415 + y) * S), w * S, h * S); });
  strip('far', cam * .05, base - 205 + camH * .06); strip('town', cam * .17, base - 165 + camH * .16);
  const end = base + 235 + camH * .06; if (H > end) { g.fillStyle = bottom; g.fillRect(0, end * S, canvas.width, canvas.height); }
  // Down between the houses it gets dark, so that a gap reads as a gap.
  const down = base - streetH + camH - 6, dark = g.createLinearGradient(0, down * S, 0, (down + 176) * S); dark.addColorStop(0, DEEP[level.place] + '00'); dark.addColorStop(.35, DEEP[level.place] + '99'); dark.addColorStop(1, DEEP[level.place] + 'ee');
  g.fillStyle = dark; g.fillRect(0, down * S, canvas.width, canvas.height);
}
function house(r) {
  const x0 = X(r.x), x1 = X(r.end); if (x1 < 0 || x0 > canvas.width) return;
  const all = Math.round(r.end - r.x), y = Y(r.h);
  // A long roof is a row of houses.
  for (let part = 0, i = 0; part < all; i++) { const rest = all - part, len = rest < 420 ? rest : 288; wall(x0 + part * S, y, len, place.at['roof_' + (r.seed + i) % 3]); part += len; }
}
function wall(x0, y, whole, [sx, sy, w, h]) {
  if (x0 > canvas.width || x0 + whole * S < 0) return;
  for (let from = 0; from < whole; from += w) {
    const len = Math.min(w, whole - from), px = x0 + from * S; if (px > canvas.width || px + len * S < 0) continue;
    g.drawImage(place.img, sx, sy, len, EAVES, px, y, len * S, EAVES * S);
    const a = from ? 0 : 3, b = from + len >= whole ? len - 3 : len; if (b <= a) continue;
    for (let yy = y + EAVES * S; yy < canvas.height; yy += (h - EAVES) * S) g.drawImage(place.img, sx + a, sy + EAVES, b - a, h - EAVES, px + a * S, yy, (b - a) * S, (h - EAVES) * S);
  }
}
function awning(r) {
  const t = things.at[awningAt?.roof === r && clock - awningAt.at < .22 ? 'awning_1' : 'awning_0'], w = r.end - r.x;
  box(r.x + 4, r.h - 4, 3, 400, '#4a3550'); box(r.end - 7, r.h - 4, 3, 400, '#4a3550');
  g.drawImage(things.img, t[0], t[1], t[2], 26, X(r.x), Y(r.h) - 3 * S, Math.round(w * S), 26 * S);
}
function ledge(l) {
  if (run.gone.has(l)) return;
  const w = Math.round(l.end - l.x), t = things.at.lift; if (X(l.end) < 0 || X(l.x) > canvas.width) return;
  if (l.kind === 'awning') {
    const t = things.at[awningAt?.roof === l && clock - awningAt.at < .22 ? 'awning_1' : 'awning_0'], roof = run.floor(l.x + 8);
    for (const x of [l.x + 4, l.end - 7]) box(x, l.h - 4, 3, roof ? Math.max(0, l.h - 4 - roof.h) : 400, '#4a3550');
    g.drawImage(things.img, t[0], t[1], t[2], 26, X(l.x), Y(l.h) - 3 * S, Math.round(w * S), 26 * S); return;
  }
  if (l.weak) {
    // Loose planks with gaps between them: a slam goes through.
    const shake = Math.abs(run.cat.x - (l.x + l.end) / 2) < w / 2 + 40 ? Math.round(Math.sin(clock * 26)) : 0;
    for (let i = 0, k = 0; i < w - 2; i += 13, k++) { const at = l.x + i, long = Math.min(11, w - i), drop = k % 3 === 1 ? 1 : 0; box(at, l.h - drop, long, 11, '#3a2230'); box(at + 1, l.h - 1 - drop, long - 2, 9, k % 2 ? '#e8b06a' : '#c97f4a'); box(at + 1, l.h - 7 - drop, long - 2, 3, k % 2 ? '#b8743f' : '#9c5a38'); box(at + 1, l.h - 1 - drop, long - 2, 1, '#ffe0a3'); box(at + 3 + k % 3, l.h - 2 - drop, 1, 6, '#3a2230'); box(at + 4 + k % 3, l.h - 4 - drop, 2, 1, '#3a2230'); if (shake && k % 2) box(at + 4, l.h - 9 - (clock * 40 + k * 7) % 16, 1, 2, '#d79a5b'); }
    return;
  }
  for (const x of [l.x + 5, l.end - 8]) { const roof = run.floor(x); const tall = l.h - (roof?.h ?? -300) - 6; if (tall > 0) box(x, l.h - 6, 3, tall, '#4a3550'); }
  for (let i = 0; i < w; i += t[2]) g.drawImage(things.img, t[0], t[1], Math.min(t[2], w - i), 13, X(l.x + i), Y(l.h), Math.min(t[2], w - i) * S, 13 * S);
}
function lantern(x, on) {
  const h = run.floor(x)?.h ?? 0;
  if (on) { g.globalAlpha = .28 + Math.sin(clock * 5) * .04; g.fillStyle = '#ffd97a'; g.beginPath(); g.arc(X(x), Y(h + 38), 17 * S, 0, 7); g.fill(); g.globalAlpha = 1; }
  box(x - 1, h + 31, 3, 31, '#4a3550'); box(x - 4, h + 3, 9, 3, '#4a3550'); box(x - 5, h + 45, 11, 14, '#2f2040'); box(x - 3, h + 43, 7, 10, on ? '#ffd34f' : '#6d5d86'); if (on) box(x - 1, h + 41, 3, 6, '#fff7cf'); box(x - 3, h + 48, 7, 3, '#4a3550');
}
const DANGER = new Set(['cactus', 'chimney', 'washing', 'crate']);
function thing(t) {
  if (run.gone.has(t.id)) return; const bob = Math.sin(clock * 4 + t.x * .05) * 1.5;
  if (t.x < cam - shift - 60 || t.x > cam - shift + W + 60) return;
  const look = t.id === lit && Math.floor(clock * 9) % 2 ? '_lit' : '';
  if (t.k === 'fish') { const c = run.cat; let x = t.x, h = t.h + bob; if (c.power === 'magnet') { const d = Math.hypot(c.x - x, c.h + 14 - h), k = clamp(1 - (d - 60) / 60, 0, .8); x = lerp(x, c.x, k); h = lerp(h, c.h + 14, k); } put(things, 'fish_' + Math.floor(clock * 4 + t.id) % 2, x, h); }
  else if (t.k === 'golden') { put(things, 'golden', t.x, t.h + bob); if (Math.sin(clock * 3 + t.id) > .6) box(t.x + 9, t.h + 9 + bob, 2, 6, '#fff7cf'), box(t.x + 7, t.h + 7 + bob, 6, 2, '#fff7cf'); }
  else if (t.k === 'power') put(things, 'power_' + level.power, t.x, t.h + bob * 2 + 4);
  else if (t.k === 'pot') put(things, 'loot_' + t.look, t.x, t.h);
  else if (t.k === 'pigeon') put(things, 'pigeon_' + (run.floor(t.x) && t.h === run.floor(t.x).h ? Math.floor(clock * 2 + t.id) % 2 : 2 + Math.floor(clock * 8 + t.id) % 2), t.x, t.h + (run.floor(t.x) && t.h === run.floor(t.x).h ? 0 : bob));
  else if (t.k === 'washing') { put(things, 'washing_posts', t.x, t.h); put(things, 'washing' + look, t.x + Math.sin(clock * 2 + t.id), t.h + WASHING_AT + 54); }
  else if (t.k === 'crate') {
    const k = run.thrown(t); if (k == null) return;
    if (k === 1) return put(things, 'crate' + look, t.x, t.h);
    if (Math.floor(clock * 12) % 2 === 0) put(things, 'warn', t.x, t.h + 34, { k: 2 });
    const x0 = Math.max(run.her.x, cam - shift - 20); put(things, 'crate', lerp(x0, t.x, k), lerp(run.her.h + 60, t.h + 12, k) + 300 * k * (1 - k), { turn: k * 6.28 });
  } else put(things, t.k + look, t.x, t.h);
}
// What is about to come into view and hurts.
function warnings() {
  const right = cam - shift + W, t = level.things.find(t => DANGER.has(t.k) && t.k !== 'crate' && t.x > right + 8 && t.x < right + level.speed * .8 && !run.gone.has(t.id));
  if (t && Math.floor(clock * 6) % 3 && run.phase === 'run') put(things, 'warn', right - 15, t.h + (t.k === 'washing' ? 48 : 18), { k: 2 });
}
function pose(c) {
  if (run.phase === 'ready') return 'c_crouch' + Math.floor(clock * 2.4) % 3;
  if (run.phase === 'done') {
    const a = run.at - tale().paw;
    if (a < 0 || a > 2.7) return 'c_sit' + (Math.sin(clock * 2.2) > 0 ? 1 : 0);
    return a < .22 || a > .9 && a < 1.12 ? 'c_paw0' : a > 2 && a < 2.45 ? 'c_push0' : 'c_sit0';
  }
  if (run.phase === 'lost') return 'c_hurt0';
  if (c.slow > .25) return 'c_hurt0';
  if (c.climb) return 'c_rise0';
  if (c.slides > 0) return 'c_slide0';
  if (c.slam) return 'c_land0';
  if (c.pounce > 0) return 'c_pounce0';
  if (!c.on) return c.v > 130 ? 'c_rise0' : c.v > -130 ? 'c_top0' : 'c_fall0';
  if (c.landed < .06) return 'c_land0';
  return 'c_run' + Math.floor(mod(c.x / 6.5, 8));
}
let bob = 0, bobV = 0;
function cat(x, h) {
  const c = run.cat, name = pose(c), a = more.at[name], carries = !flung && !(run.phase === 'ready' || run.phase === 'grab');
  if (c.safe > 0 && c.safe < 1.2 && run.phase === 'run' && Math.floor(clock * 14) % 2) return;
  const wide = c.slam ? .78 : 1 + squash * .28, high = c.slam ? 1.28 : 1 - squash * .28;
  if (c.slam) for (let i = 1; i < 5; i++) for (const s of [-11, 0, 10]) box(x + s + (i % 2), h + 26 + i * 13 + (s ? 0 : 8), 2, 9, i < 3 ? '#fff6e4' : '#fff6e477');
  if (c.pounce > 0) ghosts.forEach((q, i) => put(more, 'c_pounce0', q.x, q.h, { alpha: .12 + i * .07 }));
  if (carries && !(run.phase === 'done' && run.at > .35)) { const mx = (a[6] - 32 + 13) * wide, my = (44 - a[7] - 24) * high; put(things, 'loot_' + level.loot, x + mx, h + my + bob, { turn: bob * .035 }); }
  put(more, name, x, h, { wide, high });
  if (c.shield) put(things, 'around', x + 3, h + 17, { alpha: .9 });
  if (c.power && (c.left > 1.6 || Math.floor(clock * 10) % 2)) { if (c.power === 'springs') for (const f of [-13, 13]) put(things, 'coil', x + f, h - 3); else put(things, 'power_magnet', x - 6, h + 52, { alpha: .95 }); }
}
function her(x) {
  const q = run.her, busy = q.state === 'angry';
  let name = 'fatima_0', h = q.h;
  if (q.state === 'runs') name = 'fatima_' + Math.floor(mod(q.x / 9, 8)); else if (busy) { name = 'fatima_throws_' + (Math.floor(clock * 7) % 2 ? 0 : 3); h = (run.roofAt(level.edge - 40)?.h ?? 0) + Math.abs(Math.sin(clock * 11)) * 5; }
  if (run.phase === 'lost' && run.how === 'caught') name = 'fatima_throws_2';
  if (q.state === 'asleep') h += Math.sin(clock * 2) > .3 ? 0 : 0;
  put(things, name, x, h);
  if (q.state === 'wakes' || busy && run.at < 1.2) put(things, 'warn', x + 6, h + 92 + Math.abs(Math.sin(clock * 9)) * 5, { k: 2 });
}
const tale = () => { const per = Math.min(.03, 1.5 / Math.max(1, run.fish)), gold = .5 + per * run.fish; return { per, gold, paw: gold + .45 * level.secrets + .5 }; };
const HEAP = (() => { const out = []; for (let row = 0; row < 9; row++) for (let i = 0; i < 9 - row; i++) out.push([(i - (8 - row) / 2) * 10 + (row % 2 ? 1 : -1), row * 5 + 3]); return out; })();
function homeScene() {
  if (cam - shift + W < level.home) return; const x = level.spot - 72, t = tale(), at = run.phase === 'done' ? run.at : -1;
  const each = Math.max(1, Math.ceil(run.fish / HEAP.length)), down = clamp(Math.floor((at - .5) / t.per), 0, run.fish), seen = Math.ceil(down / each);
  for (let i = 0; i < seen; i++) put(things, 'fish_' + i % 2, x + HEAP[i][0], HEAP[i][1]);
  if (at > .5 && down < run.fish) for (let i = 0; i < 4; i++) { const k = mod(clock * 3 + i / 4, 1); put(things, 'fish_0', lerp(level.spot, x, k), 20 + 160 * k * (1 - k) - k * 8, { turn: k * 5 }); }
  if (at > .4) write(String(down), x - cam + shift, base - 62 + camH, 14, '#ffd34f', 'center');
  for (let i = 0; i < level.secrets; i++) { const has = i < run.secrets.size, when = at - t.gold - i * .45, xx = x + (i - (level.secrets - 1) / 2) * 36, pop = clamp(1.4 - when * 3, 1, 1.4); if (when > 0) put(things, 'golden', xx, 88, has ? { wide: pop, high: pop } : { alpha: .22 }); }
  if (at > .35) {
    const a = at - t.paw, moved = a < .1 ? 0 : a < 1 ? 3 : 6;
    if (!flung) put(things, 'loot_' + level.loot, level.shelf - 6 + moved, 0, { turn: a > 0 && a < .3 || a > .95 && a < 1.2 ? Math.sin(clock * 40) * .06 : 0 });
  }
}
function hud() {
  if (run.phase === 'ready' || run.phase === 'done') return;
  const pad = 12, y = Math.min(24, H * .06) + (H > W ? 4 : 0);
  const f = things.at.fish_0; g.drawImage(things.img, f[0], f[1], f[2], f[3], pad * S, (y - 6) * S, f[2] * 2 * S, f[3] * 2 * S); write(String(run.fish), pad + 27, y, 13, '#fff6e4');
  for (let i = 0; i < level.secrets; i++) { const a = things.at.golden; g.globalAlpha = i < run.secrets.size ? 1 : .3; g.drawImage(things.img, a[0], a[1], a[2], a[3], (pad + 66 + i * 32) * S, Math.round((y - 12) * S), a[2] * S, a[3] * S); g.globalAlpha = 1; }
  // How far it is: lanterns on the way and home at the end.
  const w = Math.min(W - 24, 420), x0 = Math.round((W - w) / 2), yy = Math.round(y + 24), k = clamp(run.cat.x / level.home, 0, 1), bar = (x, wd, c) => { g.fillStyle = c; g.fillRect(Math.round(x * S), yy * S, Math.round(wd * S), 3 * S); };
  g.fillStyle = '#2a1f4588'; g.fillRect((x0 - 2) * S, (yy - 2) * S, (w + 4) * S, 7 * S); bar(x0, w, '#fff6e455'); bar(x0, w * k, '#ffd34f');
  level.checks.forEach((c, i) => { g.fillStyle = i <= run.check ? '#ffd34f' : '#fff6e4'; g.fillRect(Math.round(x0 + w * c / level.home) * S, (yy - 3) * S, 3 * S, 9 * S); });
  const m = things.at.life; g.drawImage(things.img, m[0], m[1], m[2], m[3], Math.round((x0 + w * k - 11) * S), (yy - 8) * S, m[2] * 2 * S, m[3] * 2 * S);
}

// Small things that fly about.
function burst(x, h, colours, many, fast = 90, big = 2) { for (let i = 0; i < many; i++) { const a = Math.random() * 6.28, v = fast * (.4 + Math.random() * .8); bits.push({ x, h, vx: Math.cos(a) * v, vh: Math.sin(a) * v + 50, life: .35 + Math.random() * .35, c: colours[i % colours.length], s: big + (Math.random() < .3 ? 1 : 0) }); } }
const puff = (x, h, v = 0) => bits.push({ x, h, vx: v, vh: 6, life: .3, whole: .3, dust: true });
const fling = (name, x, h, vx = 150, vh = 190) => bits.push({ x, h, vx, vh, life: 1.6, sprite: name, spin: 8, turn: 0 });
function drawBits() { for (const b of bits) { if (b.dust) put(things, 'dust_' + Math.min(2, Math.floor((1 - b.life / b.whole) * 3)), b.x, b.h); else if (b.sprite) put(things, b.sprite, b.x, b.h, { turn: b.turn || .001 }); else if (b.text) write(b.text, b.x - cam + shift, base - b.h + camH, 11, b.c, 'center'); else box(b.x, b.h, b.s, b.s, b.c); } }
const FEATHERS = ['#cfd6e6', '#9aa3bd', '#eef2fa'], SPARK = ['#ffd34f', '#fff7cf', '#ffb03a'];
function hear(list) {
  const c = run.cat, press = v => { squash = v; squashV = 0; };
  for (const e of list) switch (e.what) {
    case 'leap': play('swish', .5); hide(); break;
    case 'grabbed': play('pop', .7); play('meow', .45); burst(c.x + 8, 34, SPARK, 10); press(-.6); break;
    case 'jump': play('jump', .35, .95 + Math.random() * .1); press(-.75); puff(c.x - 10, c.h); break;
    case 'pounce': play('swish', .55, 1.15); press(-.35); ghosts = []; puff(c.x - 16, c.h + 4, -40); bobV += 60; break;
    case 'slam': play('swish', .5, .7); break;
    case 'slammed': press(1); jolt = .2; play('thump', .6, 1.1); for (const s of [-1, 1]) { puff(c.x + s * 14, c.h, s * 90); puff(c.x + s * 24, c.h, s * 60); puff(c.x + s * 8, c.h + 3, s * 40); } burst(c.x, c.h + 3, ['#fff6e4', '#f3c583'], 10, 120); bobV -= 120; break;
    case 'through': jolt = .16; play('crash', .4, 1.2); for (let i = e.ledge.x; i < e.ledge.end; i += 13) bits.push({ x: i, h: e.ledge.h, vx: Math.random() * 90 - 45, vh: 40 + Math.random() * 120, life: 1.2, s: 6, c: i % 2 ? '#d79a5b' : '#8a5a3c' }); break;
    case 'broke': play('crash', .4); burst(e.t.x, e.t.h + 12, ['#d79a5b', '#8a5a3c', '#f3c583'], 16, 150, 3); break;
    case 'climb': play('swish', .25, 1.4); press(-.4); puff(c.x + 8, c.h + 6, -20); break;
    case 'slide': play('swish', .35, .8); press(.35); puff(c.x - 14, c.h); break;
    case 'land': if (e.hard > 60) { press(clamp(e.hard / 420, .25, .9)); puff(c.x - 12, c.h, -30); puff(c.x + 14, c.h, 30); play('land', clamp(e.hard / 900, .08, .4)); } bobV -= e.hard * .25; break;
    case 'fish': combo = comboLeft > 0 ? combo + 1 : 0; comboLeft = .7; play('coin', .22, 1 + Math.min(combo, 12) * .045); burst(e.t.x, e.t.h, SPARK, 4, 50, 1); break;
    case 'golden': play('chime', .6); burst(e.t.x, e.t.h, SPARK, 22, 130); bits.push({ x: e.t.x, h: e.t.h + 22, vx: level.speed, vh: 30, life: 1.1, text: 'Secret!', c: '#ffd34f', float: true }); break;
    case 'power': play('sparkle', .6); burst(e.t.x, e.t.h, ['#6fd0f5', '#e6fbff'], 14, 110); break;
    case 'smash': play('crash', .35, .95 + Math.random() * .2); fling('loot_' + e.t.look, e.t.x, e.t.h + 10, 130 + Math.random() * 60, 170 + Math.random() * 60); burst(e.t.x, e.t.h + 12, SPARK, 9); break;
    case 'pigeon': play('pop', .5, 1.2); burst(e.t.x, e.t.h + 10, FEATHERS, 12, 80); press(-.7); break;
    case 'shoo': burst(e.t.x, e.t.h + 10, FEATHERS, 6, 60); fling('pigeon_2', e.t.x, e.t.h + 6, 70, 260); break;
    case 'awning': awningAt = { roof: e.roof, at: clock }; play('jump', .6, e.slam ? .55 : .75); press(-1); if (e.slam) { jolt = .12; burst(c.x, c.h, SPARK, 14, 150); } break;
    case 'check': play('sparkle', .3, 1.2); burst(level.checks[run.check], (run.floor(level.checks[run.check])?.h ?? 0) + 40, SPARK, 12, 70); break;
    case 'saved': play('pop', .7, .8); burst(c.x, c.h + 16, ['#6fd0f5', '#e6fbff'], 20, 140); if (e.t.k !== 'washing') fling(e.t.k, e.t.x, e.t.h + 10); break;
    case 'bump': play('ouch', .6); play('thump', .5); jolt = .22; clean = false; press(.7); if (e.t.k !== 'washing') fling(e.t.k, e.t.x, e.t.h + 10, 210, 200); burst(e.t.x, e.t.h + 16, ['#fff6e4', '#ff5b6e'], 10); break;
    case 'caught': play('ouch', .6); play('thump', .6); jolt = .26; clean = false; break;
    case 'fell': play('swish', .5, .6); clean = false; break;
    case 'again': stood = c.h; camH = camHWas = c.h; cam = camWas = c.x; catWas = { x: c.x, h: c.h }; ghosts = []; bits = []; flung = null; break;
    case 'escape': play('meow', .5, 1.15); break;
    case 'home': finish(); break;
  }
}
function finish() {
  open = Math.max(open, n + 1); const was = best[n] || { fish: 0, secrets: 0 }; best[n] = { fish: Math.max(was.fish, run.fish), secrets: Math.max(was.secrets, run.secrets.size) };
  store.set('open', open); store.set('best', best); store.set('level', n + 1); heap = []; shown = 0; pushes = 0;
}
function ending() {
  if (run.phase !== 'done') return; if (run.at > .7 && $('end').hidden) $('end').hidden = false; const t = tale(), a = run.at - t.paw, count = clamp(Math.floor((run.at - .5) / t.per), 0, run.fish);
  if (count > shown) { if (Math.floor(clock * 14) !== Math.floor((clock - 1 / 60) * 14)) play('coin', .25, .9 + .6 * count / run.fish); shown = count; }
  const gold = clamp(Math.floor((run.at - t.gold) / .45 + 1), 0, level.secrets); if (gold > heap.length) { heap.push(1); if (heap.length <= run.secrets.size) { play('chime', .5, 1 + heap.length * .12); burst(level.spot - 72, 88, SPARK, 14); } }
  if (a > 0 && pushes === 0 || a > .9 && pushes === 1) { pushes++; play('thump', .25, 1.5); }
  if (a > 2.1 && !flung) { flung = { x: level.shelf + 4, h: 0, at: clock }; bits.push({ x: level.shelf + 6, h: 0, vx: 34, vh: 40, life: 3, sprite: 'loot_' + level.loot, spin: 3, turn: 0, falls: true }); play('swish', .25, .7); }
  if (flung && !flung.done && clock - flung.at > 1) { flung.done = clock; play('crash', .7, .85); jolt = .16; }
}

function tick(now) {
  requestAnimationFrame(tick); const dt = Math.min(.1, (now - last) / 1000 || 0); last = now; if (!ready || paused) return;
  advance(dt); draw(dt);
}
function advance(dt) {
  clock += dt; left += dt;
  while (left >= STEP) {
    left -= STEP; catWas = { x: run.cat.x, h: run.cat.h }; herWas = run.her.x; camWas = cam; camHWas = camH; run.step();
    follow();
    const c = run.cat; if (run.freeze <= 0 && run.phase !== 'ready') { const before = c.x - catWas.x; cam += before; if (run.phase === 'run') { if (c.pounce > 0) cam -= level.speed * .5 * STEP; const off = (c.x - cam); cam += off * Math.min(1, 3.6 * STEP); } else cam = lerp(cam, c.x, .03); }
    if (run.news.length) { const list = run.news; run.news = []; hear(list); }
  }
  const slow = 1 - Math.exp(-dt * 3), home = run.phase === 'home' || run.phase === 'done' || run.phase === 'escape'; const want = home ? W * .6 : catAt(); shift = shift ? lerp(shift, want, slow) : want;
  squashV += (-squash * 420 - squashV * 24) * dt; squash = clamp(squash + squashV * dt, -1, 1); bobV += (-bob * 300 - bobV * 14) * dt; bob = clamp(bob + bobV * dt, -5, 5);
  jolt = Math.max(0, jolt - dt); comboLeft -= dt; ghosts.push({ x: run.cat.x, h: run.cat.h }); if (ghosts.length > 5) ghosts.shift();
  for (const b of bits) { b.life -= dt; b.x += b.vx * dt; b.h += b.vh * dt; if (!b.dust && !b.float) b.vh -= (b.falls ? 420 : 520) * dt; if (b.spin) b.turn += b.spin * dt; } bits = bits.filter(b => b.life > 0);
  if (run.phase === 'run' && run.cat.slides > 0 && Math.random() < dt * 30) puff(run.cat.x - 18, run.cat.h, -20);
  const d = run.phase === 'run' && level.things.find(t => DANGER.has(t.k) && t.x > run.cat.x + 4 && !run.gone.has(t.id)); lit = d && d.x - run.cat.x < level.speed * .6 ? d.id : -1;
  wipe = run.phase === 'lost' ? clamp((run.at - .22) / .3, 0, 1) : Math.max(0, wipe - dt * 4); ending();
}
// The street stays at the same height on the screen; the board only climbs as far as the cat needs it to.
function follow() {
  const c = run.cat, roof = run.floor(c.x + 30) || run.floor(c.x) || run.level.roofs.find(r => r.x > c.x), ground = roof ? roof.h : stood; streetH += (ground - streetH) * Math.min(1, 5 * STEP);
  if (c.on || c.climb) stood = c.h; const room = base - 170, high = Math.max(ground, stood - room * .45, c.h - room * .8), want = c.h < ground - 40 ? Math.min(ground, c.h + 40) : high;
  if (run.phase !== 'lost') camH += (want - camH) * Math.min(1, (want < camH ? 7 : 4.5) * STEP);
}
function draw() {
  const k = left / STEP, was = cam, wasH = camH, c = run.cat; cam = lerp(camWas, cam, k); camH = lerp(camHWas, camH, k); const x = lerp(catWas.x, c.x, k), h = lerp(catWas.h, c.h, k);
  behind(); for (const r of level.roofs) r.kind === 'awning' ? awning(r) : house(r);
  for (const s of level.signs) { put(things, 'sign', s.x, run.floor(s.x).h - 46); write(['', 'Tap', 'Hold', 'Swipe down', 'Tap, tap', 'Slam'][s.says], s.x - cam + shift, base - run.floor(s.x).h + camH + 46 + 14, 13, '#4a2f38', 'center', null); }
  level.ledges.forEach(ledge); level.checks.forEach((q, i) => lantern(q, i <= run.check));
  if (run.phase === 'ready' || run.phase === 'grab') { box(38, 14, 34, 4, '#b8763f'); box(38, 14, 34, 1, '#e8a861'); box(42, 10, 3, 10, '#4a3550'); box(65, 10, 3, 10, '#4a3550'); put(things, 'loot_' + level.loot, 55, 14); }
  her(lerp(herWas, run.her.x, k)); level.things.forEach(thing); homeScene(); cat(x, h); drawBits(); warnings();
  if (flung?.done && clock - flung.done < 2.5) { const up = clamp((clock - flung.done) * 6, 0, 1); put(things, 'warn', level.shelf + 34, base + camH - H + 40 * up + Math.abs(Math.sin(clock * 7)) * 4, { k: 3 }); }
  hud();
  if (wipe > 0) { const r = (1 - wipe) * Math.hypot(W, H) * .8; g.fillStyle = '#1d1535'; if (calm.matches) { g.globalAlpha = wipe; g.fillRect(0, 0, canvas.width, canvas.height); g.globalAlpha = 1; } else { g.beginPath(); g.rect(0, 0, canvas.width, canvas.height); const wx = X(x), wy = clamp(Y(h + 14), 0, canvas.height); g.moveTo(wx + r * S, wy); g.arc(wx, wy, r * S, 0, Math.PI * 2, true); g.fill('evenodd'); } }
  cam = was; camH = wasH;
}

function hide() { $('title').hidden = $('start').hidden = true; }
async function load(to) {
  n = to; ready = false; level = build(n); place = await sheet(level.place); run = new Run(level); cam = camWas = 0; catWas = { x: 0, h: 0 }; herWas = run.her.x; shift = camH = camHWas = streetH = stood = 0; bits = []; ghosts = []; flung = null; clean = true; left = 0; squash = 0; clock = 0; heap = []; shown = pushes = 0; wipe = wipe > .5 ? 1 : 0;
  $('level').textContent = 'Level ' + n; $('goal').textContent = `Steal ${level.the}.`; $('prev').disabled = n < 2; $('next').disabled = n >= open; $('start').textContent = 'Tap to start'; $('title').hidden = $('start').hidden = false; $('end').hidden = true; ready = true;
}

// One thumb.
let from = null;
const pad = $('game');
pad.addEventListener('pointerdown', e => { wake(); if (e.target.closest('button') || !ready) return; e.preventDefault(); if (paused) { paused = false; $('start').hidden = true; return; } if (from) return; from = { id: e.pointerId, x: e.clientX, y: e.clientY, done: false }; try { pad.setPointerCapture(e.pointerId); } catch {} run.press(); });
pad.addEventListener('pointermove', e => { if (!from || from.id !== e.pointerId) return; const dy = e.clientY - from.y; if (!from.done && dy > 18 && dy > Math.abs(e.clientX - from.x)) { from.done = true; run.swipe(); } });
const up = e => { if (from?.id === e.pointerId) { from = null; run.release(); } }; pad.addEventListener('pointerup', up); pad.addEventListener('pointercancel', up);
addEventListener('keydown', e => { if (e.target.closest?.('button') && (e.code === 'Space' || e.code === 'Enter')) return; const jump = ['Space', 'ArrowUp', 'KeyW'].includes(e.code), down = ['ArrowDown', 'KeyS'].includes(e.code); if (!jump && !down || !ready) return; e.preventDefault(); wake(); if (e.repeat) return; if (paused) { paused = false; $('start').hidden = true; } else if (jump && run.phase === 'done' && !$('end').hidden) load(n + 1); else jump ? run.press() : run.swipe(); });
addEventListener('keyup', e => { if (['Space', 'ArrowUp', 'KeyW', 'ArrowDown', 'KeyS'].includes(e.code) && run) run.release(); });
addEventListener('contextmenu', e => e.preventDefault());
document.addEventListener('visibilitychange', () => { if (document.hidden && run && !['ready', 'done'].includes(run.phase)) { paused = true; run.release(); from = null; $('start').textContent = 'Tap to go on'; $('start').hidden = false; } });
$('prev').onclick = () => load(n - 1); $('next').onclick = () => load(n + 1); $('again').onclick = () => load(n); $('on').onclick = () => load(n + 1);
const mute = () => { $('mute').setAttribute('aria-pressed', loud); $('mute').innerHTML = `<svg viewBox="0 0 14 14" fill="#fff6e4" shape-rendering="crispEdges"><path d="M1 5h3v4H1zM4 4h1v6H4zM5 3h1v8H5zM6 2h2v10H6z"/>${loud ? '<path d="M10 5h1v4h-1zM12 3h1v8h-1z"/>' : '<path d="M9 5h1v1H9zM10 6h1v2h-1zM11 5h1v1h-1zM9 8h1v1H9zM11 8h1v1h-1z"/>'}</svg>`; };
$('mute').onclick = () => { loud = !loud; store.set('loud', loud); mute(); if (loud) play('pop'); }; mute();
addEventListener('resize', () => { size(); if (ready) draw(); }); size();
window.catGame = { zero() { left = 0; }, get bits() { return bits.length; }, get run() { return run; }, get level() { return level; }, load, advance, draw, stop() { paused = true; }, get S() { return [S, W, H, base]; } };
const boot = async was => { try { if (was?.n) n = Math.min(was.n, Math.max(open, was.n)); [things, more] = await Promise.all([sheet('cat'), sheet('more'), Promise.race([document.fonts?.load(`400 20px ${FONT}`).catch(() => {}), new Promise(ok => setTimeout(ok, 1500))])]); await load(n); } catch { $('start').textContent = 'It did not load. Reload the page to try again.'; } };
window.claude?.hot?.snapshot?.(() => ({ n })); window.claude?.hot?.ready ? window.claude.hot.ready(boot) : boot(window.claude?.hot?.data);
requestAnimationFrame(tick);
}
