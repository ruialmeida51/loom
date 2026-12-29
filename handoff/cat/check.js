// Proves that every level can be finished and measures how fair it is. node check.js [levels]
const { PIECES, TALL, plan, build } = require('./page/levels.js'), { Run, STEP } = require('./page/run.js');
const BIN = 2;
function clone(r) { const c = Object.create(Run.prototype); Object.assign(c, r); c.cat = { ...r.cat }; c.her = { ...r.her }; c.gone = new Set(r.gone); c.secrets = new Set(r.secrets); c.news = []; c.saved = r.saved; return c; }
// What a thumb can do from the ground. Each is a list of [seconds, input].
const MOVES = { tap: [[0, 'press'], [.05, 'release']], half: [[0, 'press'], [.2, 'release']], hold: [[0, 'press'], [.46, 'release']], slide: [[0, 'press'], [.07, 'swipe'], [.15, 'release']],
  ...Object.fromEntries([.15, .25, .35, .45, .55].map(t => ['pounce' + t, [[0, 'press'], [t - .04, 'release'], [t, 'press'], [t + .1, 'release']]])),
  ...Object.fromEntries([.2, .35, .5].map(t => ['slam' + t, [[0, 'press'], [t - .04, 'release'], [t, 'press'], [t + .05, 'swipe'], [t + .1, 'release']]])) };
const SLAMS = [.1, .3, .5, .7];
const AIRS = [null, ...Array.from({ length: 18 }, (_, i) => .04 + i * .05)];
const bad = r => r.phase === 'lost' || r.her.close > 0;
function go(r, inputs, stop) { let t = 0, i = 0, left = false; for (;;) { while (i < inputs.length && t >= inputs[i][0]) r[inputs[i++][1]](); r.news = []; r.step(); t += STEP; if (bad(r)) return null; if (r.phase === 'run' && !r.cat.on && r.news.some(n => n.what === 'awning' || n.what === 'pigeon')) return r; if (r.phase !== 'run') return r; if (!r.cat.on) left = true; if (stop?.(r)) return r; if (i === inputs.length && r.cat.on && r.cat.slides <= 0 && t > .1) return r; if (t > 6) return null; } }
/** Every place on the way from which there is a way on, and whether [goal] can be had. */
function explore(L, start, want) {
  let stack = [start], seen = new Map(), won = false, edges = [], golden = new Set();
  const key = r => Math.round(r.cat.x / BIN) + ':' + (r.cat.on ? '' : 'a') + (r.cat.ledge ? r.cat.ledge.h + 'l' : Math.round(r.cat.h)) ;
  while (stack.length) {
    const r = stack.pop(), k = key(r); if (seen.has(k)) continue; seen.set(k, r.cat.x);
    const nexts = [];
    if (!r.cat.on) { AIRS.forEach((a, i) => { const n = go(clone(r), a == null ? [] : [[a, 'press'], [a + .15, 'release']]); if (n) nexts.push([a == null ? 'walk' : 'air' + i, n]); });
      for (const a of SLAMS) { const n = go(clone(r), [[a, 'swipe'], [a + .05, 'release']]); if (n) nexts.push(['air0', n]); } }
    else { const wait = clone(r); let ok = true; for (let i = 0; i < 4 && ok; i++) { wait.step(); if (bad(wait)) ok = false; }
    if (ok && wait.phase === 'run' && !wait.cat.on) { // walked off, or thrown up: may pounce on the way
      for (const a of AIRS) { const n = go(clone(wait), a == null ? [] : [[a, 'press'], [a + .15, 'release']]); if (n) nexts.push(['walk', n]); }
      for (const a of SLAMS) { const n = go(clone(wait), [[a, 'swipe'], [a + .05, 'release']]); if (n) nexts.push(['walk', n]); }
    } else if (ok) nexts.push(['walk', wait]);
    for (const [name, m] of Object.entries(MOVES)) { const n = go(clone(r), m); if (n) nexts.push([name, n]); } }
    for (const [name, n] of nexts) {
      n.secrets.forEach(s => golden.add(s));
      if (n.phase !== 'run' || n.cat.x > L.end) { won = true; edges.push([k, 'END', name]); continue; }
      edges.push([k, key(n), name]); stack.push(n);
    }
  }
  return { won, seen, edges, golden };
}
/** How many ms there are to press in, at the tightest thing on the way that is best at each point. */
function windows(L, e) {
  const back = new Map(), good = new Set(['END']), q = ['END'];
  for (const [a, b] of e.edges) (back.get(b) ?? back.set(b, []).get(b)).push(a);
  while (q.length) for (const a of back.get(q.pop()) ?? []) if (!good.has(a)) { good.add(a); q.push(a); }
  // Widest path: the best worst window. From the ground, a move is as wide as the run of places it also works from.
  const by = {}; for (const [a, b, m] of e.edges) if (good.has(b) && m !== 'walk') (by[m] ??= new Set()).add(a);
  const wide = (k, m) => { const [x, h] = k.split(':'); let n = 0; for (const s of [-1, 1]) for (let i = s === 1 ? 1 : 0; by[m].has(+x + s * i + ':' + h); i++) n++; return n * BIN / L.speed * 1000; };
  const airWide = (k, i) => { let n = 1; for (const s of [-1, 1]) for (let j = i + s; by['air' + j]?.has(k); j += s) n++; return n * 50; };
  const out = new Map(); for (const [a, b, m] of e.edges) if (good.has(b)) (out.get(a) ?? out.set(a, []).get(a)).push([b, m === 'walk' ? 1e4 : m.startsWith('air') ? airWide(a, +m.slice(3)) : wide(a, m)]);
  const best = new Map([['END', 1e4]]); let again = true;
  while (again) { again = false; for (const [a, l] of [...out].reverse()) { const v = Math.max(...l.map(([b, w]) => Math.min(w, best.get(b) ?? 0))); if (v > (best.get(a) ?? 0)) { best.set(a, v); again = true; } } }
  return best.get([...e.seen.keys()][0]);
}
function warned(L) { // seconds each danger is on the board, or marked, before it arrives, on the narrowest board
  const ahead = 260 - 82; let least = 9;
  for (const t of L.things) if (['cactus', 'chimney', 'washing'].includes(t.k)) least = Math.min(least, (ahead) / (L.speed * 1.12)); else if (t.k === 'crate') least = Math.min(least, (1.55 - .55) * 1);
  return least;
}
module.exports = { clone, explore, windows, go, MOVES, build };
if (require.main === module) {
  let fine = true; const what = process.argv[2] || 'pieces';
  if (what === 'pieces') for (const name of Object.keys({ ...PIECES, ...TALL })) for (const n of [1, 30]) {
    try { const L = build(n, [name]); const r = new Run(L); r.phase = 'run'; r.her.state = 'runs'; r.her.gap = 150; r.cat = r.fresh(0); const e = explore(L, r); const w = e.won ? Math.round(windows(L, e)) : 0;
      if (!e.won || w < 110 || e.golden.size < L.secrets) { fine = false; console.log(name, 'level', n, e.won ? '' : 'CANNOT', w + 'ms', 'secrets', e.golden.size, 'of', L.secrets); } } catch (x) { fine = false; console.log(name, x.message); }
  }
  else {
    const [a, b] = what.split('-').map(Number);
    for (let n = a; n <= (b || a); n++) {
      const L = build(n), r = new Run(L); r.press(); while (r.phase !== 'run') r.step();
      const e = explore(L, r), w = e.won ? Math.round(windows(L, e)) : 0, s = L.edge / L.speed;
      if (!e.won || w < 100 || e.golden.size < L.secrets || warned(L) < .9) fine = false;
      console.log(`level ${n} ${L.place} ${L.loot} ${Math.round(s)}s speed ${Math.round(L.speed)} ${e.won ? 'can be finished' : 'CANNOT'}, tightest press ${w}ms, secrets ${e.golden.size}/${L.secrets}, ${L.fish} fish, lanterns ${L.checks.length}, dangers seen ${warned(L).toFixed(2)}s before`);
    }
  }
  console.log(fine ? 'all fine fine' : 'look at these');
}
