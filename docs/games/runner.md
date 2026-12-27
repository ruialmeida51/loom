# The Cat Did It (Everyone)
Built in `shared/games/catrunner`. Side-on endless runner: a black cat with a stolen fish crosses the rooftops and knocks things off, and Fátima the fishmonger wants it back. One thumb: tap to jump, hold to go higher, tap again in the air.

- **Every number that sets the difficulty is in `domain/RunTuning.kt`, `PlaceTuning.kt` and `PowerTuning.kt`.** Prices stay with what they buy, in `UpgradeDomain`, `RunnerDomain` and `DisguiseDomain`. `RunBalanceTest` prints how far bots get, so run it after changing one.
- `domain/run/RoofRun.kt` is one run without a screen, on seeded luck and in fixed steps of 1/120 s. What is drawn is `seen`, between the last two steps, so no frame shows the same moment twice. 40 points is one metre.
- The camera never zooms and never follows the cat up or down. The cat stays at the same spot, so a jump always looks the same.
- A jump goes up fast, hangs a moment at the top and comes down a little faster. Letting go ends it early. A jump still counts just after the edge, and one pressed just before landing is kept.
- Three lives. A bump or a fall costs one. After a fall the cat is carried on to the next roof without the picture ever jumping.
- Combo from smashing, close shaves and landing on pigeons, up to ×20, held for 3 s. When it ends the points stay.
- The trail of fish is the good line: up the arc of the right jump and down where to land. Golden ones hang where it takes a second jump, and are worth 5.
- Three small missions at a time, paid in fish. Your best hangs in the sky at its distance.

## What hurts
Only four things and the gaps, and they look the same in every place: a cactus (tap), a chimney (hold), washing (run under it) and the crates Fátima throws. **Each has a red line around it, a red nothing else has.** It shows a “!” at the edge of the board before it comes into view, and blinks when it is next. Pigeons never hurt: land on one to bounce, or it just flies off.

Powers are always in a blue bubble and fish are always gold.

## The way is written, not random
`domain/run/Phrases.kt` holds short pieces of the way as text, one letter to a beat of 0.2 s. They get longer with speed, so the same piece asks for the same presses at the same moments at any speed. The file says what each letter is.

`Conductor` puts them in the same order every time: something known, something new twice, a rest, what the place is about twice, one more, then a chase. After every second chase the next level of pieces joins in. The first piece of a place only shows what it is about.

To add a piece, write a line and run `RunBalanceTest`: a careful bot that only uses single jumps, and never needs to let go at an exact moment, has to get through.

## Places
You choose one before the run, and it stays the same to the end. They open with the furthest you have been anywhere.

| Place | Opens at | Plays with |
|---|---|---|
| The old town | 0 m | Chimneys to jump |
| The back gardens | 250 m | Washing to run under, so the reflex to jump is wrong |
| The night market | 500 m | Awnings that throw you on to the next |
| The harbour | 900 m | Pallets on cranes that go up and down |
| Winter Street | 1,400 m | Ice that carries you off faster than you meant |

In a chase Fátima runs behind you with her cleaver and throws crates to jump, each with a mark where it lands. Getting away pays 20 to 60 fish, double without a mistake.

## Powers
One every 90 metres or so, the first within ten seconds. All four come before any comes twice, on a roof with nothing else on it. Each shows on the cat while it lasts and blinks before it ends.

| Power | Does | Lasts |
|---|---|---|
| Magnet | Draws every fish nearby | 7 s, up to 14.5 |
| Bubble | Forgives one mistake | 10 s, up to 25 |
| Springs | A third jump | 8 s, up to 15.5 |
| Chilli | Runs through everything and over gaps | 3 s, up to 6 |

The chilli never runs out in the middle of a jump or right before an edge.

## The drawings
Pixel art made by `python3 tools/pixels/make.py`: one sheet with the cats and things, and one for each place. A sheet is a picture and a list of what is where on it. The board is 270 of these pixels across, so one is exactly 4 pixels on most phones. They are images on the graphics chip and not paths, which is what keeps it smooth.

## The shop
Fish buy five upgrades (longer powers and a head start), five other cats and nine disguises. Most cats and all disguises have a small perk. Saves from before the shop open with everything they had.

## What the bots do
The careful one is never caught in 359 km, in every place.

| Player | Median of 200 runs |
|---|---|
| Clumsy | 410 m |
| Average | 872 m |
| Good | 1,551 m |
| Good, everything bought | 1,718 m |

A first upgrade takes one run, three at the slowest. An average run pays about 340 fish and everything costs 109,290, so about 320 runs.
