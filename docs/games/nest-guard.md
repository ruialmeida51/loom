# Little Nest Guard (Everyone)
Built in `shared/games/nestguard`. A tower defence you can lose. Dust walks to the prize, and the player decides who stands where, how they grow, when the next wave comes and where the powers land. Reworked on 24 Dec, because the first one played itself and the user found it "straight up not fun".

- **Every number that sets the difficulty is in `domain/*Tuning.kt`**: `NestTuning` (lives, stars, buttons), `HelperTuning`, `DustTuning`, `PowerTuning` and `WaveTuning` (every wave of every level). `NestBalanceTest` plays whole levels with bots, so run it after changing one.
- `domain/battle/NestBattle.kt` is a whole round without a screen. It moves only in `onFrame`, in fixed steps, on seeded luck.
- A round that is left is kept from its last quiet moment. A save of the first game opens as a new game.

## Helpers
| Who | Job | Two ways at the top |
| --- | --- | --- |
| Spike | One at a time, also moths, weak on armour | Needle storm (five at once), Big thorn (far, through armour) |
| Brenda | Splash, not moths | Pressure (huge blasts that stun), Tea rain (never stops, wets moths) |
| Dolores | Slows, and shows sneaks | Lighthouse (a beam that burns), Night light (slows all, hurries the others) |
| Bram | Sweeps back, not moths | Doorstop (holds the path, pricks), Whirl (never stops sweeping) |

Selling gives back 70% of everything paid. Building also works while paused.

## Dust
Socks are fast, crumbs come in crowds, bundles fall apart, clumps are armoured, moths fly over everything on the ground, nurses patch up the others, and sneaks hide until Dolores or a power shows them. The Big Bun drops crumbs, the Left Sock dashes, and the Duke yawns helpers to sleep (tap them to wake them).

Dust that has been around for too long gets quicker, a doorstop breaks, and pushing the same dust works less each time. That is why nothing stands still for good.

## Levels and score
- 12 levels in three rooms, one new thing at a time, with a boss at the end of each room. Three stars for 18 of 20 lives, two for 10.
- Stars buy small upgrades and can always be taken back.
- The stairs behind the wardrobe open after the Duke and never stop growing. **The score is the most waves held there in one go.** The first game reported spring cleans, story waves and floors added together, so a best from before may be higher than anybody can reach now.

## What the bots do
Building all four helpers wins every level, whichever way they go, and at least four of five very different teams do too. Nobody wins everything alone. A careless bot always wins the first level, and loses every level from the ninth on. Levels last 3.1 to 5 minutes at normal speed. On the stairs, teams hold 28 to 39 waves in 13 to 17 minutes.
