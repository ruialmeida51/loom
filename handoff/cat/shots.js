const { chromium } = require('playwright'), fs = require('fs'), http = require('http'), path = require('path');
(async () => {
  const [, , n = '1', times = '', w = '390', h = '844', dpr = '3', tag = ''] = process.argv, p = JSON.parse(fs.readFileSync(process.env.P||`path${n}.json`));
  const types = { html: 'text/html', js: 'text/javascript', png: 'image/png', wav: 'audio/wav', txt: 'text/plain' };
  const srv = http.createServer((q, r) => { const f = __dirname + '/page/' + (q.url === '/' ? 'index.html' : path.basename(q.url)); if (!fs.existsSync(f)) { r.writeHead(404); return r.end(); } r.writeHead(200, { 'content-type': types[f.split('.').pop()] }); r.end(fs.readFileSync(f)); }).listen(0);
  const b = await chromium.launch(), pg = await b.newPage({ viewport: { width: +w, height: +h }, deviceScaleFactor: +dpr, hasTouch: true });
  pg.on('pageerror', e => console.log('ERR', e.message)); pg.on('console', m => m.type() === 'error' && console.log('CON', m.text()));
  await pg.goto(`http://localhost:${srv.address().port}/`); await pg.waitForFunction(() => window.catGame?.run); await pg.waitForTimeout(400);
  await pg.evaluate(async n => { catGame.stop(); await catGame.load(n); catGame.stop(); catGame.advance(.5); catGame.zero(); catGame.draw(); }, +n);
  fs.mkdirSync('out', { recursive: true }); await pg.screenshot({ path: `out/${tag}${n}-start.png` });
  let at = 0; const list = times === 'auto' ? Array.from({ length: Math.ceil(p.steps / 120 / 3) + 1 }, (_, i) => i * 3 + 1.5) : times.split(',').filter(Boolean).map(Number);
  for (const t of list) {
    const to = Math.round(t * 120);
    await pg.evaluate(([log, at, to]) => { for (let s = at; s < to; s++) { for (const [k, i] of log) if (k === s) catGame.run[i](); catGame.advance(1 / 120 + 1e-9); } catGame.draw(); }, [p.log.filter(l => l[0] >= at && l[0] < to), at, to]); at = to;
    await pg.waitForTimeout(times === 'auto' ? 0 : 20); await pg.screenshot({ path: `out/${tag}${n}-${t}.png` });
  }
  console.log(await pg.evaluate(() => [catGame.run.phase, catGame.run.fish, catGame.run.secrets.size, catGame.S.join()].join(' ')));
  await b.close(); srv.close();
})();
