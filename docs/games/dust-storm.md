# Dust Storm (Older)
Survivor game. The bulb went at midnight. You only walk; everything fires by itself. Night lasts 600 s, shown as midnight to 6 am. Tone: dark living room, eyes first, deadpan jokes, no blood.

## Most things alive at once
| Thing | Limit |
|---|---|
| Enemies | 180 in the night, 220 in endless |
| Player shots | 140 |
| Crumbs (experience) | 150, extras merge into an old one |
| Damage numbers | 70 |
| Confetti | 260 (kill puffs stop at 120) |

First version used 270/320 enemies, 220 shots, 230 crumbs. Bot results were the same with the lower limits and the screen still looks full, so there is no reason to go back. Enemy count aims for 12 + 19 per minute, up to the limit.

## Rules
- 7 weapons of 5 levels, each evolving with its matching item, 8 items, 8 permanent upgrades bought with buttons found in play, 4 heroes and 6 things that unlock by doing something.
- Up to 5 weapons and 5 items a night. Level needs `5 + 6.5L + 0.8L²`, steeper after 22.
- Enemy life × `(1 + 1.1m + 0.36m²) × 1.32^max(0, m − 10)`, m in minutes.
- A big one with a chest every 70 s (42 s in endless). Bosses at 3, 6 and 10 minutes. Chests give 1, 3 or 5 things. Chests come only from playing.
- After dawn: stay for endless, a boss every 2 minutes, best time kept.

## Who is out there
The night changes company every 150 s: dust, then ghosts, then whatever came out of the old console, then the visitors. After dawn everybody stays. They only look different: each company has the same four kinds (slow, quick, heavy, zigzag), so new company needs four sprites and nothing else.

## Lights on
A switch on the menu for smaller players: a sunny room, no dark, no eyes. The rules are the same.

## How it is built
- `domain/night` plays a night without a screen. `StormNight` is the way in, `StormCrowd` walks the enemies, `StormArms` fires, `StormBag` decides what is offered.
- Numbers are in `StormTuning` and `StormWeaponTuning` only.
- The crowd is drawn with `SpriteStamps` (games/common), which turns each drawing into a small picture once.
- A night is saved every five seconds, and carried on with fresh enemies.

## Tuning found by the bot
`StormBalanceTest` plays whole nights with `StormWalker`, the same steps "Walk for me" takes. It dodges better than people do.

| Start | Lasts (s) |
|---|---|
| Nothing bought, Spike | 94, 122, 210, 274, and twice past dawn |
| A few upgrades, Spike | past dawn every time |
| Half of the upgrades, Dolores | 237, otherwise past dawn |
| Half of the upgrades, Bram | 223, 233, otherwise past dawn |

A bad first night still pays about 30 buttons, enough for the first upgrade together with the 60 everybody starts with.
