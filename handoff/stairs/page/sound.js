'use strict';
// Everything but the music is made here, so that each card can sound a little higher than the last.
const Sound = (() => {
  let ac, out, music, low, gain, on = true, noiseBuf, want = [900, .5, 1];
  const SCALE = [0, 2, 4, 7, 9];
  const note = i => 261.6 * 2 ** ((SCALE[((i % 5) + 5) % 5] + 12 * Math.floor(i / 5)) / 12);
  async function start() {
    if (ac) { if (ac.state !== 'running') ac.resume(); return; }
    ac = new (window.AudioContext || window.webkitAudioContext)(); out = ac.createDynamicsCompressor(); out.connect(ac.destination);
    noiseBuf = ac.createBuffer(1, ac.sampleRate / 2, ac.sampleRate); const d = noiseBuf.getChannelData(0); for (let i = 0; i < d.length; i++) d[i] = Math.random() * 2 - 1;
    low = ac.createBiquadFilter(); low.type = 'lowpass'; low.Q.value = .8; low.frequency.value = 300; gain = ac.createGain(); gain.gain.value = 0; low.connect(gain); gain.connect(out);
    try { const b = await ac.decodeAudioData(await (await fetch('battle.ogg')).arrayBuffer()); music = ac.createBufferSource(); music.buffer = b; music.loop = true; music.connect(low); music.start(); mood(...want); } catch { }
  }
  /** How open the music is, how loud and how fast. */
  function mood(freq, vol, rate = 1, over = .5) {
    want = [freq, vol, rate]; if (!music) return; const t = ac.currentTime;
    low.frequency.setTargetAtTime(freq, t, over / 3); gain.gain.setTargetAtTime(on ? vol : 0, t, over / 3); music.playbackRate.setTargetAtTime(rate, t, over / 2);
  }
  function tone(f, len, vol, type = 'triangle', to = f, at = 0) {
    if (!ac || !on) return; const t = ac.currentTime + at, o = ac.createOscillator(), g = ac.createGain();
    o.type = type; o.frequency.setValueAtTime(f, t); if (to !== f) o.frequency.exponentialRampToValueAtTime(to, t + len);
    g.gain.setValueAtTime(0, t); g.gain.linearRampToValueAtTime(vol, t + .004); g.gain.exponentialRampToValueAtTime(.0008, t + len); o.connect(g); g.connect(out); o.start(t); o.stop(t + len + .02);
  }
  function hiss(len, vol, freq, q = 1, type = 'bandpass', to = freq, at = 0) {
    if (!ac || !on) return; const t = ac.currentTime + at, s = ac.createBufferSource(), f = ac.createBiquadFilter(), g = ac.createGain();
    s.buffer = noiseBuf; s.loop = true; f.type = type; f.Q.value = q; f.frequency.setValueAtTime(freq, t); f.frequency.exponentialRampToValueAtTime(to, t + len);
    g.gain.setValueAtTime(vol, t); g.gain.exponentialRampToValueAtTime(.0008, t + len); s.connect(f); f.connect(g); g.connect(out); s.start(t, Math.random() * .3); s.stop(t + len);
  }
  return {
    start, mood, get on() { return on; }, toggle() { on = !on; mood(...want); return on; }, get running() { return ac?.state; },
    pick(i) { hiss(.05, .25, 2600, 1.2); tone(note(i + 2), .1, .1); },
    drop() { hiss(.05, .2, 1500, 1.2); tone(180, .07, .12); },
    deal() { hiss(.06, .16, 3200 + Math.random() * 900, .9); },
    slam(i) { hiss(.09, .5, 900, .7, 'lowpass', 200); tone(150 - i * 4, .16, .5, 'sine', 48); },
    count(i) { const f = note(i + 2); tone(f, .34, .24); tone(f * 2, .2, .08, 'sine'); tone(f * 4, .06, .05, 'square'); hiss(.03, .12, 5000); },
    mult(i) { const f = note(i) / 2; tone(f, .3, .17, 'square'); tone(f * 1.5, .3, .09, 'square'); tone(f * 4, .2, .07, 'sine'); hiss(.05, .25, 1200, .8); },
    times() { for (const k of [0, 1, 2, 4]) tone(note(k + 3) / 2, .5, .12, 'sawtooth', note(k + 3) / 2, k * .03); hiss(.2, .3, 700, .6, 'lowpass', 3000); },
    light() { hiss(.6, .35, 300, .7, 'bandpass', 1800); },
    hold() { tone(70, .4, .3, 'sine', 140); },
    total(k) { tone(90, .5, .7, 'sine', 30); hiss(.35, .55, 2400, .5, 'lowpass', 120); for (const i of [0, 2, 4]) tone(note(i + k), .7, .11); },
    fly() { hiss(.22, .3, 500, 1, 'bandpass', 3500); },
    hit(k) { tone(190, .3, .8, 'sine', 36); hiss(.2 + k * .15, .7, 1800, .5, 'lowpass', 90); tone(95, .12, .3, 'square', 45); },
    burst() { tone(260, .9, .7, 'sine', 24); hiss(1.1, .7, 3500, .4, 'lowpass', 80); [0, 2, 4, 5, 7, 9].forEach((k, i) => tone(note(k + 5), .5, .12, 'triangle', note(k + 5), .12 + i * .07)); },
    coin(i) { tone(note(i + 9), .08, .1, 'square'); tone(note(i + 11), .25, .09, 'square', note(i + 11), .06); },
    buy() { [0, 3, 5].forEach((k, i) => tone(note(k + 4), .25, .16, 'triangle', note(k + 4), i * .06)); hiss(.08, .3, 3000); },
    no() { tone(160, .14, .2, 'square', 110); },
    lose() { [6, 4, 2, 0].forEach((k, i) => tone(note(k) / 2, .4, .2, 'triangle', note(k) / 2, i * .17)); },
    tick() { tone(1200, .02, .04, 'square'); },
  };
})();
