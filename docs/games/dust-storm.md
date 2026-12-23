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
- Tables in `prototypes/storm.js`: WEAP (7 weapons, 5 levels, each evolves with its matching item), ITEM (8), SHOP (8 permanent upgrades, bought with buttons found in play), WHO (4 heroes), DEEDS (6 unlocks from doing things), KIND (enemy numbers).
- Up to 5 weapons and 5 items a night. Level needs `5 + 6.5L + 0.8L²`, steeper after 22.
- Enemy life × `(1 + 1.1m + 0.36m²) × 1.32^max(0, m − 10)`, m in minutes.
- A big one with a chest every 70 s (42 s in endless). Bosses at 3, 6 and 10 minutes. Chests give 1, 3 or 5 things. Chests come only from playing.
- After dawn: stay for endless, a boss every 2 minutes, best time kept.

## Tuning found by the bot
| Start | Result with final limits |
|---|---|
| Nothing bought, Moss | dies at 3.3 min |
| Nothing bought, Pip | reached dawn, 19.9 min |
| Some upgrades, Moss | dawn, 25 min |
| Some upgrades, Bram | dies at 4.8 min |
| All upgrades, Pip | dawn, 22.6 min |

One run each, so read these as a rough spread. The bot dodges better than people do. Watch: Bram looks weak early.
Randomness is not seeded in this draft.
