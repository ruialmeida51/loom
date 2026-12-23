const INKC = '#2B2723';
function oval(g, x, y, a, b, c, line) { g.beginPath(); g.ellipse(x, y, a, b, 0, 0, 6.2832); g.fillStyle = c; g.fill(); if (line) { g.strokeStyle = line; g.stroke(); } }
function shape(g, c, f, line = INKC) { g.beginPath(); f(); g.fillStyle = c; g.fill(); if (line) { g.strokeStyle = line; g.stroke(); } }
function face(g, x, y, s, mood) {
  oval(g, x - 5 * s, y, 1.7 * s, 2.3 * s, INKC); oval(g, x + 5 * s, y, 1.7 * s, 2.3 * s, INKC);
  oval(g, x - 4.5 * s, y - 0.8 * s, 0.6 * s, 0.7 * s, '#fff'); oval(g, x + 5.5 * s, y - 0.8 * s, 0.6 * s, 0.7 * s, '#fff');
  g.beginPath(); g.strokeStyle = INKC; if (mood === 'mean') { g.moveTo(x - 8 * s, y - 5 * s); g.lineTo(x - 2.5 * s, y - 3 * s); g.moveTo(x + 8 * s, y - 5 * s); g.lineTo(x + 2.5 * s, y - 3 * s); g.moveTo(x - 3 * s, y + 5.5 * s); g.quadraticCurveTo(x, y + 3 * s, x + 3 * s, y + 5.5 * s); } else g.arc(x, y + 2 * s, 2.6 * s, 0.3, 2.84); g.stroke();
  if (mood !== 'mean') { g.globalAlpha *= 0.55; oval(g, x - 8.5 * s, y + 3 * s, 2 * s, 1.3 * s, '#E8836B'); oval(g, x + 8.5 * s, y + 3 * s, 2 * s, 1.3 * s, '#E8836B'); g.globalAlpha /= 0.55; }
}
// Anything you find is drawn on the hero who wears it. y is where it sits: the brim of a hat, the middle of a charm.
function drawGear(g, id, x, y, s) {
  g.save(); g.translate(x, y); g.scale(s, s); g.lineWidth = 1.5; g.lineJoin = g.lineCap = 'round';
  if (id === 'thimble') { shape(g, '#C9D0D6', () => { g.moveTo(-8, 1); g.lineTo(-6, -10); g.quadraticCurveTo(0, -14, 6, -10); g.lineTo(8, 1); g.closePath(); }); shape(g, '#E3E8EB', () => g.roundRect(-9.5, -1.5, 19, 4, 2)); g.fillStyle = '#7F8A92'; for (const [a, b] of [[-4, -8], [0, -9], [4, -8], [-4.5, -4.5], [0, -5], [4.5, -4.5]]) { g.beginPath(); g.arc(a, b, 0.9, 0, 6.3); g.fill(); } }
  if (id === 'cosy') { shape(g, '#D9594C', () => { g.moveTo(-12, 2); g.quadraticCurveTo(-13, -13, 0, -13); g.quadraticCurveTo(13, -13, 12, 2); g.closePath(); }); g.strokeStyle = '#F7E3D4'; g.lineWidth = 2.2; g.beginPath(); for (let i = -10; i <= 10; i += 4) { g.moveTo(i, -5); g.lineTo(i + 2, -7.5); g.lineTo(i + 4 > 11 ? 11 : i + 4, -5); } g.stroke(); g.lineWidth = 1.5; shape(g, '#F7E3D4', () => g.roundRect(-13.5, -0.5, 27, 4.5, 2.2)); oval(g, 0, -15, 4, 4, '#F7E3D4', INKC); }
  if (id === 'crown') { shape(g, '#F2C14E', () => { g.moveTo(-9, 2); g.lineTo(-10, -9); g.lineTo(-5, -4); g.lineTo(0, -11); g.lineTo(5, -4); g.lineTo(10, -9); g.lineTo(9, 2); g.closePath(); }); oval(g, -4.5, -1, 1.2, 1.2, '#D9594C'); oval(g, 0, -1.5, 1.2, 1.2, '#2A7C7C'); oval(g, 4.5, -1, 1.2, 1.2, '#D9594C'); }
  if (id === 'nightcap') { shape(g, '#6D86C9', () => { g.moveTo(-9, 1); g.quadraticCurveTo(-6, -17, 7, -13); g.quadraticCurveTo(18, -9, 17, 3); g.quadraticCurveTo(12, -5, 9, 1); g.closePath(); }); shape(g, '#E9EDF9', () => g.roundRect(-11, -1, 21, 4.5, 2.2)); oval(g, 17, 5, 3.2, 3.2, '#E9EDF9', INKC); g.strokeStyle = '#E9EDF9'; g.beginPath(); g.moveTo(-3, -6); g.lineTo(-1, -9); g.moveTo(4, -5); g.lineTo(6, -9); g.stroke(); }
  if (id === 'bell') { shape(g, '#F2C14E', () => { g.moveTo(-6, 4); g.quadraticCurveTo(-4.500, 3, -4.5, -1); g.quadraticCurveTo(-4, -6, 0, -6); g.quadraticCurveTo(4, -6, 4.5, -1); g.quadraticCurveTo(4.5, 3, 6, 4); g.closePath(); }); oval(g, 0, 5.4, 1.7, 1.7, '#8A6210'); }
  if (id === 'bow') { shape(g, '#C2483E', () => { g.moveTo(0, 0); g.lineTo(-9, -5); g.lineTo(-9, 5); g.closePath(); }); shape(g, '#C2483E', () => { g.moveTo(0, 0); g.lineTo(9, -5); g.lineTo(9, 5); g.closePath(); }); oval(g, 0, 0, 2.4, 2.8, '#8E2F27', INKC); }
  if (id === 'sock') { shape(g, '#8C7BC0', () => { g.moveTo(-4, -6); g.lineTo(2.5, -6); g.lineTo(2.500, 1); g.quadraticCurveTo(8, 2, 7.5, 5); g.quadraticCurveTo(6, 7.5, 1, 7); g.lineTo(-2, 7); g.quadraticCurveTo(-5, 6, -4, 1); g.closePath(); }); g.fillStyle = '#fff'; g.fillRect(-3.4, -4.6, 5.3, 2); }
  g.restore();
}
// The three who cause all the trouble.
function drawVillain(g, who, x, y, s, o = {}) {
  g.save(); g.translate(x, y); g.scale(s, s); g.lineWidth = 1.5; g.lineJoin = g.lineCap = 'round';
  if (who === 'bun') {
    const c = o.hit ? '#fff' : '#B9B2A6', d = '#7C7468'; for (const a of [-1, 1]) { shape(g, c, () => g.ellipse(a * 9, -25, 5, 13, a * 0.3, 0, 6.29), d); shape(g, '#E9B9B0', () => g.ellipse(a * 9, -24, 2.2, 8, a * 0.3, 0, 6.29), null); }
    for (let i = 0; i < 12; i++) oval(g, Math.cos(i * 0.524) * 17, Math.sin(i * 0.524) * 14, 7, 7, c, d); oval(g, 0, 0, 20, 17, c); shape(g, '#C8693F', () => g.roundRect(-17, -21, 34, 7, 3)); shape(g, '#E8A56B', () => g.roundRect(-5, -26, 10, 6, 3)); face(g, 0, -3, 1.35, o.calm ? '' : 'mean'); oval(g, 0, 10, 6, 4, '#E4DFD6', d);
  }
  if (who === 'leftsock') {
    const c = o.hit ? '#fff' : '#E07A5F'; shape(g, c, () => { g.moveTo(-14, -34); g.lineTo(10, -34); g.lineTo(10, -2); g.quadraticCurveTo(30, 2, 28, 14); g.quadraticCurveTo(25, 22, 8, 20); g.lineTo(-6, 20); g.quadraticCurveTo(-16, 18, -14, 2); g.closePath(); }); g.fillStyle = '#FFF3E4'; g.fillRect(-13, -32.500, 22, 6); g.fillRect(-13, -21, 22, 4); shape(g, '#C2483E', () => { g.moveTo(17, 20); g.quadraticCurveTo(29, 21, 28, 12); g.quadraticCurveTo(20, 10, 17, 20); }); face(g, -2, -8, 1.3, o.calm ? '' : 'mean'); g.strokeStyle = '#6DA7C9'; g.lineWidth = 2; g.beginPath(); g.moveTo(6.5, -3); g.quadraticCurveTo(8, 1, 6.5, 2); g.stroke();
  }
  if (who === 'duke') {
    const c = o.hit ? '#fff' : '#9D958A', d = '#5F594F'; for (let i = 0; i < 14; i++) oval(g, Math.cos(i * 0.449) * 20, 2 + Math.sin(i * 0.449) * 18, 7.5, 7.5, c, d); oval(g, 0, 2, 23, 21, c);
    for (const a of [-1, 1]) { oval(g, a * 8, -5, 5.6, 5.6, '#fff', INKC); if (!o.sleep) oval(g, a * 7.4, -3.4, 2.2, 2.4, INKC); shape(g, '#837B70', () => { g.arc(a * 8, -5, 5.7, o.sleep ? 0 : 3.3, o.sleep ? 6.29 : 6.12); g.closePath(); }); g.strokeStyle = '#7A6A86'; g.beginPath(); g.arc(a * 8, 0, 4, 0.5, 2.6); g.stroke(); }
    shape(g, '#F4F1EA', () => { g.moveTo(0, 5); g.quadraticCurveTo(-9, 2, -17, 9); g.quadraticCurveTo(-20, 5, -21, 2); g.quadraticCurveTo(-21, 15, -9, 13); g.quadraticCurveTo(-3, 12, 0, 8); g.quadraticCurveTo(3, 12, 9, 13); g.quadraticCurveTo(21, 15, 21, 2); g.quadraticCurveTo(20, 5, 17, 9); g.quadraticCurveTo(9, 2, 0, 5); }); oval(g, 0, 3, 3, 2.4, '#C98B86', INKC); if (o.sleep) oval(g, 0, 14, 2.4, 3, '#5B3B3B'); else { g.strokeStyle = INKC; g.beginPath(); g.moveTo(-3, 15); g.lineTo(3, 14.500); g.stroke(); }
    drawGear(g, 'nightcap', 0, -17, 1.45);
  }
  g.restore();
}
function drawHero(g, kind, x, y, s, wear = {}, kick = 0) {
  g.save(); g.translate(x, y); g.scale(s, s); g.rotate(kick * (kind === 'broom' ? 0.5 : -0.1)); g.lineWidth = 1.6; g.lineJoin = g.lineCap = 'round';
  g.globalAlpha = 0.16; oval(g, 0, 17, 15, 4, '#000'); g.globalAlpha = 1;
  if (kind === 'kettle') {
    g.lineWidth = 4; g.strokeStyle = INKC; g.beginPath(); g.arc(0, -7, 11, 3.5, 5.93); g.stroke(); g.lineWidth = 1.6;
    shape(g, '#2A7C7C', () => { g.moveTo(11, 4); g.quadraticCurveTo(19, 2, 20, -8); g.lineTo(24, -7); g.quadraticCurveTo(23, 9, 12, 13); g.closePath(); });
    shape(g, '#3FA7A3', () => { g.moveTo(-15, 14); g.quadraticCurveTo(-17, -7, 0, -8); g.quadraticCurveTo(17, -7, 15, 14); g.quadraticCurveTo(0, 19, -15, 14); });
    shape(g, '#2A7C7C', () => g.ellipse(0, -8, 8, 3, 0, 0, 6.29)); oval(g, 0, -12, 2.5, 2.5, '#F2C14E', INKC); face(g, 0, 4, 1);
  }
  if (kind === 'cactus') {
    shape(g, '#5DA257', () => { g.roundRect(-17, -7, 8, 14, 4); }); shape(g, '#5DA257', () => { g.roundRect(9, -11, 8, 15, 4); });
    shape(g, '#6DB565', () => g.roundRect(-10, -19, 20, 32, 10));
    g.strokeStyle = '#3B7737'; for (const [a, b] of [[-6, -13], [5, -14], [-13, -2], [13, -6], [-7, 7], [7, 6]]) { g.beginPath(); g.moveTo(a - 1.5, b); g.lineTo(a + 1.5, b - 1.5); g.stroke(); }
    for (let i = 0; i < 5; i++) oval(g, Math.cos(i * 1.257) * 3.4, -20 + Math.sin(i * 1.257) * 3.4, 2.4, 2.4, '#E8739A'); oval(g, 0, -20, 2, 2, '#F7D56B');
    face(g, 0, -5, 0.8); shape(g, '#C8693F', () => { g.moveTo(-12, 9); g.lineTo(12, 9); g.lineTo(9, 19); g.lineTo(-9, 19); g.closePath(); }); shape(g, '#DA7D50', () => g.roundRect(-13, 7, 26, 5, 2));
  }
  if (kind === 'lamp') {
    g.globalAlpha = 0.35; oval(g, 0, -2, 22, 20, '#FFE58F'); g.globalAlpha = 1;
    shape(g, '#7A5A3A', () => g.roundRect(-2, 6, 4, 10, 1)); shape(g, '#7A5A3A', () => g.ellipse(0, 17, 10, 3, 0, 0, 6.29));
    shape(g, '#F6C344', () => { g.moveTo(-9, -18); g.lineTo(9, -18); g.lineTo(17, 8); g.quadraticCurveTo(0, 12, -17, 8); g.closePath(); }); g.strokeStyle = '#C98E12'; g.beginPath(); g.moveTo(-9.6, -15); g.lineTo(9.6, -15); g.moveTo(-16, 5); g.quadraticCurveTo(0, 9, 16, 5); g.stroke(); face(g, 0, -4, 0.95);
  }
  if (kind === 'broom') {
    shape(g, '#B9824E', () => g.roundRect(-2.2, -26, 4.4, 24, 2)); shape(g, '#E9C46A', () => { g.moveTo(-7, -7); g.lineTo(7, -7); g.quadraticCurveTo(12, 8, 15, 17); g.lineTo(-15, 17); g.quadraticCurveTo(-12, 8, -7, -7); });
    g.strokeStyle = '#B98F35'; for (const a of [-9, -4.5, 0, 4.5, 9]) { g.beginPath(); g.moveTo(a * 0.8, 10); g.lineTo(a * 1.05, 16.5); g.stroke(); }
    shape(g, '#C2483E', () => g.roundRect(-9, -9, 18, 5, 2)); face(g, 0, 2, 0.8);
  }
  const at = { kettle: [0, -13, 0, 13], cactus: [0, -20, 0, 4], lamp: [0, -18, 0, 8], broom: [0, -26, 0, -6] }[kind]; if (wear.head) drawGear(g, wear.head, at[0], at[1], 1); if (wear.charm) drawGear(g, wear.charm, at[2], at[3], 0.8);
  g.restore();
}
function drawFoe(g, f, x, y, t) {
  const big = f.k === 'boss', s = big ? 1.75 : 1, hop = Math.abs(Math.sin(t * (f.k === 'sock' ? 9 : 5) + f.wob)) * 3;
  g.save(); g.translate(x, y); g.lineWidth = 1.5; g.lineJoin = g.lineCap = 'round'; g.globalAlpha = 0.15; oval(g, 0, 11 * s, 11 * s, 3 * s, '#000'); g.globalAlpha = 1; g.translate(0, -hop);
  if (f.k === 'boss') { g.scale(1.15, 1.15); drawVillain(g, f.who, 0, 0, 1, { hit: f.hit }); }
  if (f.k === 'bunny') {
    const c = f.hit ? '#fff' : big ? '#8F877B' : '#B9B2A6', d = big ? '#6E675C' : '#8F877B'; g.scale(s, s);
    shape(g, c, () => g.ellipse(-5, -13, 3.2, 8, -0.25, 0, 6.29), d); shape(g, c, () => g.ellipse(5, -13, 3.2, 8, 0.25, 0, 6.29), d);
    for (let i = 0; i < 9; i++) oval(g, Math.cos(i * 0.698) * 8.5, Math.sin(i * 0.698) * 7.5, 4.6, 4.6, c, d); oval(g, 0, 0, 10, 9, c); face(g, 0, -1, 0.8, 'mean');
    if (big) shape(g, '#F2C14E', () => { g.moveTo(-8, -10); g.lineTo(-9, -19); g.lineTo(-4, -14); g.lineTo(0, -21); g.lineTo(4, -14); g.lineTo(9, -19); g.lineTo(8, -10); g.closePath(); }, '#8A6210');
  }
  if (f.k === 'sock') { const c = f.hit ? '#fff' : '#E07A5F'; shape(g, c, () => { g.moveTo(-6, -14); g.lineTo(5, -14); g.lineTo(5, 0); g.quadraticCurveTo(14, 2, 13, 8); g.quadraticCurveTo(12, 12, 4, 11); g.lineTo(-2, 11); g.quadraticCurveTo(-7, 10, -6, 2); g.closePath(); }); g.fillStyle = '#FFF3E4'; g.fillRect(-5.3, -13, 9.6, 3); g.fillRect(-5.3, -7.5, 9.6, 2.4); face(g, 0.2, -1, 0.62, 'mean'); }
  if (f.k === 'clump') { shape(g, f.hit ? '#fff' : '#A9CFDF', () => { [[-13, 9], [-14, -3], [-7, -12], [2, -10], [9, -13], [14, -2], [12, 10]].forEach((p, i) => (i ? g.lineTo(...p) : g.moveTo(...p))); g.closePath(); }, '#5F8EA3'); g.strokeStyle = '#D8EEF6'; g.beginPath(); g.moveTo(-9, -5); g.lineTo(-5, -9); g.moveTo(7, 6); g.lineTo(10, 1); g.stroke(); face(g, 0, 0, 0.85, 'mean'); }
  g.restore();
  if (f.slow) { g.globalAlpha = 0.5; oval(g, x, y + 11 * s, 9 * s, 2.5 * s, '#F6C344'); g.globalAlpha = 1; }
  if (f.star) { g.fillStyle = '#C2483E'; g.font = '700 15px Inter, sans-serif'; g.textAlign = 'center'; g.fillText('Ouch!', x, y - 34); }
  if (f.hp < f.max && f.max) { const w = big ? 50 : 24, yy = y - (big ? 48 : 27); g.fillStyle = 'rgba(43,39,35,.3)'; g.beginPath(); g.roundRect(x - w / 2, yy, w, 4, 2); g.fill(); g.fillStyle = big ? '#C2483E' : '#1E6B57'; g.beginPath(); g.roundRect(x - w / 2, yy, w * Math.max(0, f.hp / f.max), 4, 2); g.fill(); }
}
