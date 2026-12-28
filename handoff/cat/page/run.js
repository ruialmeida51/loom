// One run without a screen, in fixed steps. The player only presses, lets go and swipes down.
const STEP = 1 / 120;
const FEEL = {
  // Up while held, up after letting go, and down. Down is much the heaviest, so a landing is where you aimed it.
  RISE: 1000, CUT: 2500, FALL: 2300, JUMP: 440, LEAST_HELD: .07, MOST_FALL: 640,
  LATE: .09, EARLY: .13, EDGE: 15,
  DASH_UP: 50, DASH_FASTER: 2.1, DASH_FOR: .2, DASH_PULL: 260,
  SLIDE_FOR: .6, SLIDE_MOST: 1.1, SLIDE_FASTER: 1.12, SLAM: 760, SLAM_REACH: 44, THROUGH: 260, TAKE_BACK: .2,
  CLIMB: 460, GRABS: 40, WALL: 110, PIGEON: 420, AWNING: 500, AWNING_SLAMMED: 640, BUMP_SPEED: .55, SAFE: 1.3, CLOSE_FOR: 4.5,
  THROWN: 1.55, FLIES: .55,
};
const BOX = { cactus: [7, 22], chimney: [7, 32], crate: [9, 21], washing: [21, 0] };
const WASHING_AT = 22, CAT_HALF = 11, CAT_HIGH = 26, CAT_LOW = 13;

class Run {
  constructor(level) {
    this.level = level; this.news = []; this.gone = new Set(); this.phase = 'ready'; this.time = 0; this.freeze = 0;
    this.fish = 0; this.secrets = new Set(); this.tries = 1; this.check = -1;
    this.cat = this.fresh(0); this.her = { gap: -104, close: 0, h: 0, state: 'asleep', x: 104 };
    this.keep();
  }
  fresh(x) { return { x, h: this.floor(x)?.h ?? 0, v: 0, on: true, air: 0, held: false, jumped: false, wants: 0, slam: false, swiped: false, slides: 0, slideWants: 0, pounce: 0, pounces: 1, pressed: 9, safe: 0, slow: 0, climb: null, landed: 9, rising: 0, power: null, left: 0, shield: false }; }
  keep() { this.saved = { fish: this.fish, secrets: new Set(this.secrets), gone: new Set(this.gone) }; }
  say(what, more) { this.news.push({ what, ...more }); }
  roofAt(x) { return this.level.roofs.find(r => x + CAT_HALF - 3 > r.x && x - CAT_HALF + 3 < r.end); }
  floor(x) { return this.level.roofs.find(r => x > r.x && x < r.end); }

  press() {
    if (this.phase === 'ready') { this.phase = 'grab'; this.at = 0; this.say('leap'); return; }
    if (this.phase !== 'run') return;
    const c = this.cat; c.held = true; c.swiped = false; c.wants = FEEL.EARLY; c.pressed = 0; c.before = { pounces: c.pounces, on: c.on };
  }
  release() { this.cat.held = false; }
  swipe() {
    if (this.phase !== 'run') return;
    const c = this.cat;
    // The press that began this swipe may already have become a jump or a pounce: take it back.
    if (c.pressed < FEEL.TAKE_BACK) { c.wants = 0; c.jumped = false; if (c.before && !c.before.on) c.pounces = c.before.pounces; }
    c.pounce = 0; c.slideWants = .4; c.held = c.swiped = true;
    if (!c.on && !c.slam) { c.slam = true; c.v = -FEEL.SLAM; this.say('slam'); }
  }
  boxHits(t) {
    const c = this.cat, low = c.slides > 0 ? CAT_LOW : CAT_HIGH, [w, high] = BOX[t.k];
    if (Math.abs(t.x - c.x) > w + CAT_HALF - 2) return false;
    if (t.k === 'washing') return c.h + low > t.h + WASHING_AT && c.h < t.h + 74;
    return c.h < t.h + high && c.h + low > t.h;
  }
  /** Where a crate is: null before it is thrown, 0..1 in the air, 1 when it is down. */
  thrown(t) {
    const since = (this.cat.x - (t.x - this.level.speed * FEEL.THROWN)) / this.level.speed;
    return since < 0 ? null : Math.min(1, since / FEEL.FLIES);
  }
  step() {
    if (this.freeze > 0) { this.freeze -= STEP; return; }
    this.time += STEP;
    this[this.phase]?.();
  }
  ready() {}
  grab() {
    const c = this.cat; this.at += STEP;
    const k = Math.min(1, this.at / .3); c.on = false; c.x = k * 44; c.h = 14 * k + 90 * k * (1 - k); c.v = 90 - 180 * k;
    if (k === 1) { this.phase = 'run'; this.freeze = .14; this.say('grabbed'); c.v = 120; c.h = 14; c.jumped = false; this.her.state = 'wakes'; this.her.wakes = .55; }
  }
  run() {
    const L = this.level, c = this.cat, F = FEEL;
    if (c.climb) return this.scramble();
    c.wants -= STEP; c.slideWants -= STEP; c.pressed += STEP; c.safe -= STEP; c.landed += STEP; c.slow = Math.max(0, c.slow - STEP);
    if (c.left > 0 && (c.left -= STEP) <= 0) { c.power = null; this.say('worn'); }
    // Held down, the cat jumps again as soon as it lands.
    if (c.on && c.held && !c.swiped && c.landed < STEP * 2) c.wants = STEP * 2;
    if (c.wants > 0) {
      if (c.on || c.air < F.LATE && !c.jumped) { c.v = F.JUMP; c.on = false; c.jumped = true; c.rising = 0; c.air = 9; c.wants = 0; c.slides = 0; this.say('jump'); }
      else if (c.pounces > 0 && c.pressed < STEP * 2) { c.v = F.DASH_UP; c.pounce = F.DASH_FOR; c.pounces--; c.jumped = c.slam = false; c.wants = 0; this.say('pounce'); }
    }
    if (c.on && c.slideWants > 0) { c.slides = F.SLIDE_FOR; c.slid = 0; c.slideWants = 0; this.say('slide'); }
    if (c.slides > 0) {
      c.slides -= STEP; c.slid += STEP;
      const under = L.things.some(t => t.k === 'washing' && !this.gone.has(t.id) && Math.abs(t.x - c.x) < BOX.washing[0] + CAT_HALF + 3);
      if (c.slides <= STEP && (under || c.held && c.slid < F.SLIDE_MOST)) c.slides = STEP * 2;
      if (!c.on) c.slides = 0;
    }
    let v = L.speed; if (c.pounce > 0) v *= F.DASH_FASTER; else if (c.slides > 0) v *= F.SLIDE_FASTER;
    if (c.slow > 0) v *= F.BUMP_SPEED + (1 - F.BUMP_SPEED) * (1 - c.slow / .5);
    c.x += v * STEP; c.pounce = Math.max(0, c.pounce - STEP);
    this.fall();
    if (this.phase !== 'run') return;
    this.touch(); this.chase();
    const next = L.checks[this.check + 1];
    if (next != null && c.x > next) { this.check++; this.keep(); this.say('check'); }
  }
  fall() {
    const c = this.cat, L = this.level, F = FEEL, was = c.h;
    if (c.on) {
      const stand = c.ledge && c.x > c.ledge.x - 6 && c.x < c.ledge.end + 6 ? c.ledge : c.ledge ? null : this.roofAt(c.x);
      if (stand && Math.abs(stand.h - c.h) < 2) { if (stand.kind === 'awning') this.fling(stand); return; }
      c.on = false; c.air = 0; c.jumped = false; c.ledge = null; c.v = 0;
    }
    c.air += STEP;
    c.rising += STEP;
    let g = F.RISE;
    if (c.pounce > 0) g = F.DASH_PULL; else if (c.v <= 0) g = F.FALL; else if (c.jumped && !c.held && c.rising > F.LEAST_HELD) g = F.CUT;
    const v = c.slam ? -F.SLAM : Math.max(-F.MOST_FALL, c.v - g * STEP); c.h += (c.v + v) / 2 * STEP; c.v = v;
    const wall = this.roofAt(c.x);
    if (wall?.kind === 'roof' && c.h < wall.h - F.EDGE && was < wall.h - F.EDGE && c.x < wall.x + CAT_HALF) return this.meet(wall);
    if (v > 0) return;
    const ledge = L.ledges.find(l => !this.gone.has(l) && c.x > l.x - 8 && c.x < l.end + 8 && was >= l.h - 1 && c.h <= l.h);
    const roof = this.roofAt(c.x), down = ledge || (roof && c.h <= roof.h && was >= roof.h - (roof.kind === 'awning' ? 44 : F.EDGE) ? roof : null);
    if (down) {
      const hard = -v, slam = c.slam;
      if (slam && ledge?.weak) { this.gone.add(ledge); c.h = ledge.h - 1; c.slam = false; c.v = -F.THROUGH; this.freeze = .05; this.say('through', { ledge }); return; }
      c.slam = false; c.h = down.h; c.v = 0; c.ledge = ledge || null; c.jumped = false; c.air = 0; c.pounces = c.power === 'springs' ? 2 : 1; c.pounce = 0;
      if (down.kind === 'awning') return this.fling(down, slam);
      c.on = true; c.landed = 0; this.say(slam ? 'slammed' : 'land', { hard });
      if (slam) this.quake();
    } else if (c.h < this.lowest() - 170) this.fail('fell');
  }
  /** A wall. Close to the top the cat gets hold of it; further down that costs time, and too far down it falls. */
  meet(wall) {
    const c = this.cat, deep = wall.h - c.h, next = this.level.roofs.some(r => Math.abs(r.end - wall.x) < 1 && r.kind === 'roof');
    if (deep > FEEL.GRABS && !(next && deep < FEEL.WALL)) { if (c.h < this.lowest() - 170) this.fail('fell'); return; }
    if (deep > FEEL.GRABS && c.safe <= 0) {
      if (c.shield) { c.shield = false; this.say('saved', { t: { k: 'washing', x: c.x, h: c.h } }); }
      else if (this.her.close > 0) return this.fail('caught');
      else { this.her.close = FEEL.CLOSE_FOR; c.safe = FEEL.SAFE; this.say('bump', { t: { k: 'washing', x: c.x, h: c.h } }); }
    }
    c.climb = wall; c.v = 0; c.slam = false; c.pounce = 0; c.x = Math.min(c.x, wall.x - 2); this.say('climb');
  }
  scramble() {
    const c = this.cat; c.pressed += STEP; c.wants -= STEP; c.h += FEEL.CLIMB * STEP;
    if (c.h >= c.climb.h) { c.h = c.climb.h; c.x = Math.max(c.x, c.climb.x + 1); c.climb = null; c.on = true; c.landed = 0; c.jumped = false; c.pounces = c.power === 'springs' ? 2 : 1; }
    this.chase();
  }
  lowest() { const x = this.cat.x, r = this.level.roofs, i = r.findIndex(q => q.end > x); return Math.min(r[i]?.h ?? 0, r[i - 1]?.h ?? 1e9); }
  /** A slam knocks over what can be knocked over near where it lands. */
  quake() {
    const c = this.cat; this.freeze = .045;
    for (const t of this.level.things) if (Math.abs(t.x - c.x) < FEEL.SLAM_REACH && Math.abs(t.h - c.h) < 20 && !this.gone.has(t.id)) {
      if (t.k === 'pot') { this.gone.add(t.id); this.fish += 3; this.say('smash', { t }); }
      else if (t.k === 'crate' && this.thrown(t) === 1) { this.gone.add(t.id); this.say('broke', { t }); }
    }
  }
  fling(roof, slam) {
    const c = this.cat; c.on = false; c.ledge = null; c.slides = 0; c.jumped = false; c.air = 9; c.pounces = c.power === 'springs' ? 2 : 1;
    c.slam = false; this.say('awning', { roof, slam });
    if (roof === this.level.last) { this.phase = 'escape'; this.from = c.x; this.at = 0; c.pounce = 0; this.her.state = 'angry'; this.her.x = this.level.edge - 46; this.say('escape'); return; }
    c.v = slam ? FEEL.AWNING_SLAMMED : FEEL.AWNING;
  }
  touch() {
    const L = this.level, c = this.cat, mid = c.h + 14;
    for (const t of L.things) {
      if (t.x < c.x - 90) continue;
      if (t.x > c.x + 90) break;
      if (this.gone.has(t.id)) continue;
      const dx = Math.abs(t.x - c.x), dy = Math.abs(t.h - mid);
      if (t.k === 'fish') { if (dx < 19 && dy < 21 || c.power === 'magnet' && Math.hypot(dx, dy) < 74) { this.gone.add(t.id); this.fish++; this.say('fish', { t }); } }
      else if (t.k === 'golden') { if (dx < 21 && dy < 24) { this.gone.add(t.id); this.secrets.add(t.id); this.say('golden', { t }); } }
      else if (t.k === 'power') { if (dx < 22 && dy < 26) { this.gone.add(t.id); if (L.power === 'shield') c.shield = true; else { c.power = L.power; c.left = 8; } this.say('power', { t }); } }
      else if (t.k === 'pot') { if (dx < 20 && c.h < t.h + 24 && c.h > t.h - 20) { this.gone.add(t.id); this.fish += 3; this.freeze = .025; this.say('smash', { t }); } }
      else if (t.k === 'pigeon') {
        if (dx > 23) continue;
        const over = c.h - t.h;
        if (!c.on && c.v < 40 && over > -6 && over < 24) { this.gone.add(t.id); c.v = FEEL.PIGEON; c.jumped = c.slam = false; c.pounce = 0; c.pounces = c.power === 'springs' ? 2 : 1; this.freeze = .03; this.say('pigeon', { t }); }
        else if (dx < 14 && over > -30 && over <= -6 || c.on && dx < 16) { this.gone.add(t.id); this.say('shoo', { t }); }
      } else if (t.k === 'crate' && this.thrown(t) !== 1) continue;
      else if (c.safe <= 0 && this.boxHits(t)) {
        this.gone.add(t.id);
        if (c.shield) { c.shield = false; c.safe = .6; this.freeze = .06; this.say('saved', { t }); }
        else if (this.her.close > 0) return this.fail('caught', t);
        else { this.her.close = FEEL.CLOSE_FOR; c.safe = FEEL.SAFE; c.slow = .5; this.freeze = .1; this.say('bump', { t }); }
      }
    }
  }
  chase() {
    const her = this.her, c = this.cat, L = this.level;
    her.close = Math.max(0, her.close - STEP);
    if (her.state === 'wakes') { if ((her.wakes -= STEP) <= 0) { her.state = 'runs'; her.gap = c.x - her.x; her.shy = 0; } return; }
    const wants = her.close > 0 ? 50 : L.zones.some(z => c.x > z.x && c.x < z.end) ? 74 : 150;
    her.gap += (wants - her.gap) * (wants < her.gap ? 3.2 : .8) * STEP;
    her.x = c.x - her.gap; her.h += (this.way(her.x) - her.h) * Math.min(1, 16 * STEP);
  }
  // Along the roofs, with a hop over every gap.
  way(x) {
    const roofs = this.level.roofs.filter(r => r.kind === 'roof'), on = roofs.find(r => x >= r.x && x <= r.end);
    if (on) return on.h;
    const i = roofs.findIndex(r => r.x > x); if (i < 1) return 0;
    const a = roofs[i - 1], b = roofs[i], k = (x - a.end) / (b.x - a.end);
    return a.h + (b.h - a.h) * k + 130 * k * (1 - k);
  }
  fail(how, t) { this.phase = 'lost'; this.at = 0; this.how = how; this.freeze = .12; this.say(how, { t }); }
  lost() {
    const c = this.cat; this.at += STEP;
    if (this.how === 'caught') { this.her.gap += (16 - this.her.gap) * 10 * STEP; this.her.x = c.x - this.her.gap; c.h += (40 - c.h + this.way(c.x)) * 9 * STEP; }
    else c.h -= 420 * STEP;
    if (this.at >= .55) this.again();
  }
  /** Straight back to the last lantern, as often as it takes. */
  again() {
    const s = this.saved; this.fish = s.fish; this.secrets = new Set(s.secrets); this.gone = new Set(s.gone); this.tries++;
    const x = this.check < 0 ? 140 : this.level.checks[this.check];
    this.cat = this.fresh(x + 1); this.her = { gap: 150, close: 0, h: 0, x: x - 150, state: 'runs' };
    this.phase = 'run'; this.news.push({ what: 'again' });
  }
  escape() {
    const c = this.cat, L = this.level, to = L.home + 26; this.at += STEP;
    const T = (to - this.from) / L.speed, k = Math.min(1, this.at / T), from = L.last.h;
    c.x = this.from + (to - this.from) * k; c.h = from * (1 - k) + 4 * 132 * k * (1 - k); c.v = 200 * (1 - 2 * k);
    if (k === 1) { c.h = 0; c.v = 0; c.on = true; c.landed = 0; this.phase = 'home'; this.at = 0; this.say('land', { hard: 300 }); }
  }
  home() {
    const c = this.cat, L = this.level; this.at += STEP;
    const left = L.spot - c.x; if (left > .5) { c.x += Math.min(L.speed, left * 5 + 14) * STEP; return; }
    c.x = L.spot; this.phase = 'done'; this.at = 0; this.say('home');
  }
  done() { this.at += STEP; }
}
if (typeof module !== 'undefined') module.exports = { Run, FEEL, STEP, CAT_HALF };
