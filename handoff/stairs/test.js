// Plays the floor with a simple player and takes pictures on the way.
const { chromium } = require('playwright'), http = require('http'), fs = require('fs'), path = require('path'), R = require('./page/rules.js');
(async () => {
  const types = { html: 'text/html', js: 'text/javascript', png: 'image/png', ogg: 'audio/ogg', txt: 'text/plain' }, out = process.argv[2] || '/tmp/stairs'; fs.mkdirSync(out, { recursive: true });
  const srv = http.createServer((q, r) => { const f = q.url === '/battle.ogg' ? __dirname + '/../music/battle.ogg' : __dirname + '/page/' + (q.url === '/' ? 'index.html' : path.basename(q.url)); if (!fs.existsSync(f)) { r.writeHead(404); return r.end(); } r.writeHead(200, { 'content-type': types[f.split('.').pop()] }); r.end(fs.readFileSync(f)); }).listen(0);
  const b = await chromium.launch(), pg = await (await b.newContext({ viewport: { width: 390, height: 780 }, deviceScaleFactor: 1, hasTouch: true, isMobile: true })).newPage(); pg.on('pageerror', e => console.log('ERR', e.message)); pg.on('console', m => m.type() === 'error' && console.log('CON', m.text()));
  await pg.goto(`http://localhost:${srv.address().port}/`); await pg.waitForFunction(() => window.stairs?.s.guard);
  let n = 0; const shot = async name => pg.screenshot({ path: `${out}/${String(n++).padStart(2, '0')}-${name}.png` });
  const run = s => pg.evaluate(async s => { stairs.stop(); for (let i = 0; i < s * 60; i++) { stairs.advance(1 / 60); await new Promise(ok => { const c = new MessageChannel(); c.port1.onmessage = ok; c.port2.postMessage(0); }); } stairs.draw(); }, s), state = () => pg.evaluate(() => { const s = stairs.s; return { phase: s.phase, stair: s.game.stair, life: s.guard?.life, hands: s.game.hands, swaps: s.game.swaps, buttons: s.game.buttons, hint: s.hint, hand: s.hand.map(c => ({ r: c.r, s: c.s })), charms: s.charms.map(c => c.id) }; });
  const until = async (f, most = 25) => { for (let i = 0; i < most * 4; i++) { const s = await state(); if (f(s)) return s; await run(.25); } throw new Error('stuck in ' + (await state()).phase); };
  await run(.9); await shot('guard'); await until(s => s.phase === 'pick'); await run(.5); await shot('first');
  const tap = id => pg.evaluate(id => { stairs.press(id); }, id); let shots = 0;
  for (let turn = 0; turn < 60; turn++) {
    const s = await until(s => ['pick', 'shop', 'over', 'won'].includes(s.phase)); if (s.phase === 'over' || s.phase === 'won') { await run(1); await shot(s.phase); console.log(s.phase, 'stair', s.stair + 1); break; }
    if (s.phase === 'shop') { await run(.9); await shot('shop'); await pg.evaluate(() => { for (const c of [...stairs.s.goods]) stairs.buy(c); }); await run(.7); await shot('bought'); await tap('next'); await run(.3); continue; }
    let best = null; for (let m = 1; m < 256; m++) { const cs = s.hand.filter((_, i) => m >> i & 1); if (cs.length > 5) continue; const v = R.countHand(cs, s.charms, { hands: s.hands - 1 }).total; if (!best || v > best.v) best = { v, m, cs }; }
    const k = R.readHand(best.cs).k; if (s.swaps && ['high', 'pair'].includes(k) && turn) { const keep = R.readHand(best.cs).on; const out = s.hand.map((c, i) => [c, i]).filter(([c]) => !keep.includes(c)).slice(-5).map(([, i]) => i); await pg.evaluate(o => { const h = [...stairs.s.hand]; o.forEach(i => stairs.toggle(h[i])); }, out); await run(.3); await tap('swap'); await run(.2); continue; }
    await pg.evaluate(m => { const h = [...stairs.s.hand]; h.forEach((c, i) => m >> i & 1 && stairs.toggle(c)); }, best.m); await run(.35); if (shots < 2) await shot('picked'); await tap('play'); console.log('stair', s.stair + 1, 'life', s.life, R.readHand(best.cs).name, best.v);
    if (shots++ < 3 || best.v > s.life) { for (const [t, name] of [[.55, 'down'], [.7, 'counting'], [.6, 'more'], [.6, 'later'], [.5, 'end'], [.4, 'hit'], [.35, 'after'], [.6, 'then'], [.5, 'pay']]) { await run(t); if (shots < 4) await shot(name); } }
  }
  await b.close(); srv.close();
})().catch(e => { console.log(e.message); process.exit(1); });
