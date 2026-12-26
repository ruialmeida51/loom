# The Cat Did It (Everyone)
Built in `shared/games/catrunner`. Endless runner: a black cat with a stolen fish crosses the rooftops and knocks things off, and Fátima the fishmonger wants it back. One thumb: tap to jump, hold to go higher, tap again in the air.

- **Every number that sets the difficulty is in `domain/RunTuning.kt`, `PlaceTuning.kt` and `PowerTuning.kt`.** Prices stay with what they buy, in `UpgradeDomain`, `RunnerDomain` and `DisguiseDomain`. `RunBalanceTest` prints how far bots get, so run it after changing one.
- `domain/run/RoofRun.kt` is one run without a screen, on seeded luck and in fixed steps of 1/60 s. `RoofBuilder` builds the town, `RoofFurnisher` and `FishTrails` fill it, `CatMotion` moves the cat and `CatGame` keeps what it earned. 40 points is one metre.
- Speed goes from 230 towards 430 points a second. The picture zooms out as you speed up.
- **Fair by construction**: each gap is 26% to 76% of what one full jump reaches at that speed and height, and obstacles are at least 1.22 s apart. A jump still counts just after the edge, and one pressed just before landing is kept.
- Three lives. A bump or a fall costs one and puts you on the next roof.
- Combo from smashing, close shaves and landing on pigeons, up to ×20, held for 3 s. When it ends the points stay.
- The trail of fish is the good line: over the roofs, up the arc of the right jump and down where to land. Golden ones hang where it takes a second jump, and are worth 5.
- Three small missions at a time, paid in fish. Your best hangs in the sky at its distance.

## Places
A new one every 240 m, in this order and then round again, faster and with obstacles in pairs. Each brings one thing of its own, shown alone the first time.

| Place | Plays with | Second time round |
|---|---|---|
| Rooftops | Chimneys to jump | Film studio |
| Back gardens | Washing to run under, so the reflex to jump is wrong | Haunted |
| Night market | Awnings that throw you on to the next | Arcade |
| Harbour | Crates on cranes that go up and down | Landing site |
| Winter Street | Ice that carries you off faster than you meant | Winter Street |

- The last 65 m of a place are a chase. Fátima runs behind you with her cleaver and throws crates to jump, each with a mark where it lands. Getting away pays 20 to 60 fish, double without a mistake.
- What stands on a roof keeps its size in every district, so only the looks and the loot change there. A new one needs an entry in `DistrictDomain` and `DistrictLook` and its drawings.

## Powers
One every 3,600 to 6,200 points, the first within ten seconds. All four come before any comes twice, and nothing stands within 0.7 s of one.

| Power | Does | Lasts |
|---|---|---|
| Magnet | Draws every fish nearby | 7 s, up to 14.5 |
| Bubble | Forgives one mistake | 10 s, up to 25 |
| Springs | A third jump | 8 s, up to 15.5 |
| Chilli | Runs through everything and over gaps | 3 s, up to 6 |

The chilli never runs out in the middle of a jump or right before an edge.

## The shop
Fish buy five upgrades (longer powers and a head start), five other cats and nine disguises. Most cats and all disguises have a small perk. Saves from before the shop open with everything they had.

## What the bots do
The careful one only uses single jumps and no powers: never caught in 359 km, in every place, three times round.

| Player | Median of 200 runs |
|---|---|
| Clumsy | 355 m |
| Average | 891 m |
| Good | 2,899 m |
| Good, everything bought | 4,161 m |

A first upgrade takes one run, two at the slowest. An average run pays 641 fish and everything costs 109,290, so about 170 runs.
