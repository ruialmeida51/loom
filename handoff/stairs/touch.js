// Real taps in real time, and what a frame costs.
const { chromium } = require('playwright'), http = require('http'), fs = require('fs'), path = require('path');
(async () => {
  const types = { html: 'text/html', js: 'text/javascript', png: 'image/png', ogg: 'audio/ogg', txt: 'text/plain' };
  const srv = http.createServer((q, r) => { const f = q.url === '/battle.ogg' ? __dirname + '/../music/battle.ogg' : __dirname + '/page/' + (q.url === '/' ? 'index.html' : path.basename(q.url)); if (!fs.existsSync(f)) { r.writeHead(404); return r.end(); } r.writeHead(200, { 'content-type': types[f.split('.').pop()] }); r.end(fs.readFileSync(f)); }).listen(0);
  const b = await chromium.launch(), pg = await (await b.newContext({ viewport: { width: 390, height: 780 }, deviceScaleFactor: 2, hasTouch: true, isMobile: true })).newPage(); pg.on('pageerror', e => console.log('ERR', e.message));
  await pg.goto(`http://localhost:${srv.address().port}/`); await pg.waitForFunction(() => window.stairs?.s.phase === 'pick', null, { timeout: 20000 }); await pg.waitForTimeout(500);
  const spot = r => pg.evaluate(r => stairs.s.hand.filter(c => c.r === r).map(c => [c.x.v - 12, c.y.v]), r);
  for (const r of [10, 5]) for (const p of await spot(r)) { await pg.touchscreen.tap(...p); await pg.waitForTimeout(150); }
  console.log(await pg.evaluate(() => [stairs.s.boxes?.name, stairs.s.hint, Sound.running].join()));
  await pg.screenshot({ path: '/tmp/claude-0/a.png' }); await pg.touchscreen.tap(77, 740); await pg.waitForFunction(() => stairs.s.guard.life < 250, null, { timeout: 20000 }); console.log('life', await pg.evaluate(() => stairs.s.guard.life));
  console.log('ms per frame', await pg.evaluate(() => { const t = []; for (let i = 0; i < 200; i++) { const a = performance.now(); stairs.draw(); t.push(performance.now() - a); } t.sort((a, b) => a - b); return [t[100], t[190]].map(v => v.toFixed(1)).join(' '); }));
  await b.close(); srv.close();
})().catch(e => { console.log(e.message); process.exit(1); });
