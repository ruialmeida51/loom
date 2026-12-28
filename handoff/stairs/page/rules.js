'use strict';
// The rules of the app, for one floor.
const SUITS = ['moss', 'pip', 'wick', 'bram'], SUIT_NAMES = { moss: 'Spike', pip: 'Brenda', wick: 'Dolores', bram: 'Bram' };
const RANKS = ['two', 'three', 'four', 'five', 'six', 'seven', 'eight', 'nine', 'ten', 'jack', 'queen', 'king', 'ace'];
const LETTERS = ['2', '3', '4', '5', '6', '7', '8', '9', '10', 'j', 'q', 'k', 'a'];
const worth = c => c.r === 12 ? 11 : c.r > 7 ? 10 : c.r + 2;
const isFace = c => c.r > 8 && c.r < 12;
const KINDS = {
  high: ['High card', 5, 1], pair: ['Pair', 10, 2], two: ['Two pair', 20, 2], three: ['Three alike', 30, 3], straight: ['Straight', 35, 4],
  flush: ['Flush', 35, 4], full: ['Full house', 40, 5], four: ['Four alike', 60, 7], sflush: ['Straight flush', 100, 9],
};
const ORDER = ['sflush', 'four', 'full', 'flush', 'straight', 'three', 'two', 'pair', 'high'];
function readHand(cards) {
  if (!cards.length) return null;
  const by = {}; for (const c of cards) (by[c.r] ??= []).push(c);
  const g = Object.values(by).sort((a, b) => b.length - a.length || b[0].r - a[0].r), n = g[0].length;
  const five = cards.length === 5, flush = five && cards.every(c => c.s === cards[0].s);
  const rs = [...new Set(cards.map(c => c.r))].sort((a, b) => a - b);
  const straight = five && rs.length === 5 && (rs[4] - rs[0] === 4 || rs.join() === '0,1,2,3,12');
  let k = 'high', on = [cards.reduce((a, b) => b.r > a.r ? b : a)];
  if (flush && straight) k = 'sflush', on = cards; else if (n === 4) k = 'four', on = g[0];
  else if (n === 3 && g[1]?.length === 2) k = 'full', on = cards; else if (flush) k = 'flush', on = cards; else if (straight) k = 'straight', on = cards;
  else if (n === 3) k = 'three', on = g[0]; else if (n === 2 && g[1]?.length === 2) k = 'two', on = [...g[0], ...g[1]]; else if (n === 2) k = 'pair', on = g[0];
  return { k, name: KINDS[k][0], p: KINDS[k][1], m: KINDS[k][2], on: cards.filter(c => on.includes(c)), alike: n };
}
const pairIn = h => h.alike > 1;
// each: for a card that counts. hand: once, at the end. Both give points p, multiplier m or times x.
const CHARMS = {
  wooden_spoon: ['Wooden spoon', '+4', 'Multiplier +4', 4, { hand: () => ({ m: 4 }) }],
  candle: ['Black candle', 'Pairs +50', '50 points for a pair', 4, { hand: h => pairIn(h) && { p: 50 } }],
  mittens: ['Mittens', 'Pairs +8', 'Multiplier +8 for a pair', 5, { hand: h => pairIn(h) && { m: 8 } }],
  servants_bell: ["Servants' bell", '3 alike +14', 'Multiplier +14 for three alike', 5, { hand: h => h.alike > 2 && { m: 14 } }],
  jam: ['Jam', 'Flush +90', '90 points for a flush', 4, { hand: h => /flush/.test(h.k) && { p: 90 } }],
  stair_rug: ['Stair rug', 'Straight +110', '110 points for a straight', 4, { hand: h => /^s(traight|flush)$/.test(h.k) && { p: 110 } }],
  cactus_flower: ['Cactus flower', 'Spike +3', 'Multiplier +3 for every Spike', 5, { each: c => c.s === 'moss' && { m: 3 } }],
  tea_cosy: ['Tea cosy', 'Brenda +3', 'Multiplier +3 for every Brenda', 5, { each: c => c.s === 'pip' && { m: 3 } }],
  spare_bulb: ['Spare bulb', 'Dolores +3', 'Multiplier +3 for every Dolores', 5, { each: c => c.s === 'wick' && { m: 3 } }],
  dustpan: ['Dustpan', 'Bram +3', 'Multiplier +3 for every Bram', 5, { each: c => c.s === 'bram' && { m: 3 } }],
  slippers: ['Slippers', 'Even +4', 'Multiplier +4 for every even card', 6, { each: c => c.r < 9 && c.r % 2 === 0 && { m: 4 } }],
  odd_sock: ['Odd sock', 'Odd +30', '30 points for every odd card', 5, { each: c => (c.r === 12 || c.r < 9 && c.r % 2 === 1) && { p: 30 } }],
  bow_tie: ['Bow tie', 'Faces +30', '30 points for every face', 5, { each: c => isFace(c) && { p: 30 } }],
  tooth: ['Tooth', 'Aces +20 +5', '20 points and +5 for every ace', 5, { each: c => c.r === 12 && { p: 20, m: 5 } }],
  thimble: ['Thimble', '3 cards +18', 'Multiplier +18 for three cards or fewer', 6, { hand: (h, g) => g.count < 4 && { m: 18 } }],
  key: ['Skeleton key', 'Faces again', 'Jacks, queens and kings count twice', 7, { again: isFace }],
  pepper: ['Chilli', 'Last hand ×3', 'Your last hand counts three times', 7, { hand: (h, g) => g.hands === 0 && { x: 3 } }],
};
const STAIRS = [
  { n: 1, guard: 'guard_dust', name: 'Dust, armed', life: 250, pay: 3, hi: 'Nobody goes up.', hurt: ['Ow.', 'Rude.', 'That was my good side.'], low: 'Can we talk?', bye: 'I was sweeping up anyway.', win: 'Down you go.' },
  { n: 2, guard: 'guard_sock', name: 'A sock. Recently single', life: 375, pay: 4, hi: 'She took the other shoe.', hurt: ['I have felt worse.', 'Hit me. She did.', 'Fine. Unravel me.'], low: 'Tell her I was brave.', bye: 'Finally. The drawer.', win: 'Everybody leaves me.' },
  { n: 3, guard: 'rule_first_hand_halved', name: 'The Duke, badly slept', life: 500, pay: 5, rule: 'Half your first hand counts', halves: true, hi: 'Do you know what time it is?', hurt: ['My dressing gown!', 'I know people.', 'How common.'], low: 'I shall write a letter.', bye: 'To bed, then. To bed.', win: 'And use the back stairs.' },
];
/** Every step of counting [cards], in the order it is shown. */
function countHand(cards, charms, game) {
  const h = readHand(cards), steps = []; let p = h.p, m = h.m;
  const add = (who, g, charm) => { if (!g) return; p += g.p || 0; m += g.m || 0; if (g.x) m *= g.x; steps.push({ who, charm, ...g, points: p, mult: m }); };
  const info = { ...game, count: cards.length };
  for (const c of h.on) {
    const times = 1 + charms.filter(id => CHARMS[id][4].again?.(c)).length;
    for (let i = 0; i < times; i++) {
      if (i) steps.push({ who: null, charm: 'key', again: true, points: p, mult: m });
      add(c, { p: worth(c) });
      for (const id of charms) add(c, CHARMS[id][4].each?.(c), id);
    }
  }
  for (const id of charms) add(null, CHARMS[id][4].hand?.(h, info), id);
  return { hand: h, steps, points: p, mult: m, total: p * m };
}
if (typeof module !== 'undefined') module.exports = { readHand, countHand, CHARMS, STAIRS, SUITS };
