# Dust Storm (Older)
Survivor game, with everything that makes Vampire Survivors work, under our own names. You only walk; everything fires by itself. A night lasts 600 s, shown as midnight to 6 am. Tone: a dark house, eyes first, deadpan jokes, no blood.

## What there is
| Thing | How many | Notes |
|---|---|---|
| Weapons | 14 | Five levels. Each evolves in a chest once its **mate** is in the bag |
| Things for the bag | 14 | Six weapons and six things fit in one night |
| Heroes | 8 | One weapon to start with and one trick each |
| Rooms | 4 | Own company, bosses, last boss, floor and pay (×1, 1.2, 1.4, 1.6) |
| Bosses | 6 | At 3, 6 and 10 minutes. The last one of a room ends the night. Nobody can walk away from one: left behind, it turns up ahead |
| Bad ideas | 12 | Choose one of three at 0, 200 and 400 s, once found. They change the rules for the night |
| Upgrades | 15 | Bought with buttons between nights, and given back in full at any time |
| Things to find | 18 | For having done something, never for waiting |

- **Lying about**: every room has things in fixed places, a long walk away. An arrow at the edge shows the way. They fit in a full bag.
- **Boxes** turn up every 7 s, at most six. They hold buttons, a purse, a biscuit, a magnet, a duster, a clock (stops everybody for 6 s) or a chilli (fire for 8 s).
- **Swap, never, skip**: at a new level the picks can be swapped, one can be sent away for the rest of the night, or all skipped for buttons.
- **Stampedes and rings** come between the waves: runners go straight across, a ring closes slowly.
- **Wild nights** open in a room that has seen the dawn: 25% quicker, and buttons pay ×1.5.
- **After dawn** somebody can close the curtains and stay for as long as they last.

## How it feels
- **One speed under the thumb**: put a finger anywhere, and any pull goes at full speed at once. Letting go stops at once. The stick is short, so turning back is a small move, and it follows a thumb that wanders off.
- **Nothing on the floor is in the way.** Rugs and furniture are only drawn, so a way that looks free is free.
- **Hits land**: whoever is hit flashes and swells, whoever is beaten flies back and tips over. A crown, a boss or a hit on the hero stops everything for a moment and shakes the room. Combos climb the scale.
- **The first night explains itself**, one line at a time: walk, keep away, pick up crumbs. The next line waits until the last one is done (`StormGuide`). It never shows again once a night has been played.

## Rules
- A level needs `5 + 6.5L + 1.6L²` crumbs, steeper after 22, so that a full night stops to ask about 50 times.
- Enemy life × `(1 + 1.1m + 0.36m²) × 1.32^max(0, m − 10)`, m in minutes, × what the room adds (1, 1.35, 1.8, 2.4).
- A big one with a chest every 70 s (42 s after dawn). Chests give 1, 3 or 5 things. They come only from playing.
- At most 230 enemies (280 after dawn), 170 shots and 160 crumbs, which merge into old ones after that.

## Lights on
A switch on the menu for smaller players: a sunny room, no dark, no eyes. The rules are the same.

## How it is built
- `domain/night` plays a night without a screen. `StormNight` is the way in, `StormCrowd` walks the enemies and `StormBosses` their bosses, `StormArms` fires (`StormThrown` what flies, `StormHelpers` what stays), `StormFloor` keeps what lies about, `StormCalendar` decides when who comes, `StormBag` decides what is offered.
- How long a night takes, who comes and what things are worth is in `StormTuning`, weapons are in `StormWeaponTuning` and what items and upgrades add in `StormRules`. How somebody moves and strikes stays with them, in `StormBosses`, `StormCrowd` and `StormHelpers`.
- `tools/pixels/storm.py` draws everything into one sheet (`python3 tools/pixels/make.py storm`). `StormSprites` looks it all up once when a night starts. One pixel is 1.5 of the board. `PicturesTest` looks for every name.
- What hurts from afar is always red and round. What helps is never red.
- A night is saved every five seconds, and carried on with fresh enemies. Saves from before the rooms open in the living room.

## Tuning found by the bot
`StormBalanceTest` plays whole nights with `StormWalker`, the same steps "Walk for me" takes. It dodges better than people do.

| Start | Lasts (s) |
|---|---|
| Nothing bought, Spike | 188, 202, 221, and once past dawn |
| A few upgrades, Spike | past dawn every time |
| Half of the upgrades, the other heroes | 150 to 360 in about four of ten nights, otherwise past dawn |
| All upgrades, every room | past dawn every time, at level 43 to 55 |

A bad first night still pays about 40 buttons, enough for the first upgrade together with the 60 everybody starts with.
