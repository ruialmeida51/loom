// In real time, with real touches: frame times, a swipe, and the end card.
const { chromium } = require('playwright'), http = require('http'), fs = require('fs'), path = require('path');
(async () => {
  const types = { html: 'text/html', js: 'text/javascript', png: 'image/png', wav: 'audio/wav', txt: 'text/plain' };
  const srv = http.createServer((q, r) => { const f = __dirname + '/page/' + (q.url === '/' ? 'index.html' : path.basename(q.url)); if (!fs.existsSync(f)) { r.writeHead(404); return r.end(); } r.writeHead(200, { 'content-type': types[f.split('.').pop()] }); r.end(fs.readFileSync(f)); }).listen(0);
  const b = await chromium.launch(), c = await b.newContext({ viewport: { width: 390, height: 844 }, deviceScaleFactor: 3, hasTouch: true, isMobile: true }), pg = await c.newPage(), cdp = await c.newCDPSession(pg);
  pg.on('pageerror', e => console.log('ERR', e.message)); await pg.goto(`http://localhost:${srv.address().port}/`); await pg.waitForFunction(() => window.catGame?.run); await pg.waitForTimeout(600);
  const cost = await pg.evaluate(async () => { const t = []; const A = catGame.advance, D = catGame.draw; await catGame.load(1); catGame.stop(); catGame.run.press(); catGame.run.release(); for (let i = 0; i < 600; i++) { const a = performance.now(); A(1 / 60); D(); t.push(performance.now() - a); } t.sort((a, b) => a - b); return [t[300], t[570], t[599]].map(v => v.toFixed(2)); });
  console.log('script ms per frame, median 95% worst', cost.join(' '));
  await pg.reload(); await pg.waitForFunction(() => window.catGame?.run); await pg.waitForTimeout(500);
  const gaps = await pg.evaluate(async () => { await catGame.load(1); catGame.run.press(); catGame.run.release(); const g = []; let was = performance.now(); for (let i = 0; i < 300; i++) { await new Promise(requestAnimationFrame); const n = performance.now(); g.push(n - was); was = n; } g.sort((a, b) => a - b); return [g[150], g[285], g[299]].map(v => v.toFixed(1)); });
  console.log('real time between frames here, no graphics chip: median, 95%, worst', gaps.join(' ')); await pg.reload(); await pg.waitForFunction(() => window.catGame?.run); await pg.waitForTimeout(500);
  const touch = (type, x, y) => cdp.send('Input.dispatchTouchEvent', { type, touchPoints: type === 'touchEnd' ? [] : [{ x, y }] });
  await touch('touchStart', 200, 600); await touch('touchEnd'); await pg.waitForFunction(() => catGame.run.phase === 'run'); await pg.waitForTimeout(500);
  await touch('touchStart', 200, 500); await pg.waitForTimeout(30); await touch('touchMove', 200, 515); await pg.waitForTimeout(16); await touch('touchMove', 201, 545); await touch('touchEnd');
  const seen = await pg.evaluate(async () => { const o = []; for (let i = 0; i < 30; i++) { await new Promise(requestAnimationFrame); const c = catGame.run.cat; o.push(Math.round(c.h) + (c.slides > 0 ? 's' : '')); } return o.join(' '); }); console.log('swipe, height by frame', seen);
  const list = JSON.parse(fs.readFileSync('path1.json')).log;
  await pg.evaluate(async log => { catGame.stop(); await catGame.load(1); catGame.zero(); for (let s = 0; s < 9000 && catGame.run.phase !== 'done'; s++) { for (const [k, i] of log) if (k === s) catGame.run[i](); catGame.advance(1 / 120 + 1e-9); } }, list);
  await pg.waitForTimeout(900); for (const [i, s] of [.8, 1.2, 2.6, 1.4, 1.2].entries()) { await pg.evaluate(s => { for (let i = 0; i < s * 60; i++) catGame.advance(1 / 60); catGame.draw(); }, s); await pg.screenshot({ path: `out/end-${i}.png` }); }
  await b.close(); srv.close();
})();
