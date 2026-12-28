# The Cat Did It (Everyone)
Built in `shared/games/catrunner`. Side-on levels over the rooftops: a black cat steals something, Fátima the fishmonger wants it back, and at the end of every level the cat gets home and pushes the thing off a shelf anyway. One thumb.

| Press | On the ground | In the air |
|---|---|---|
| Tap | A small jump | A dash straight ahead, once |
| Hold | A higher jump, and another as soon as it lands | |
| Swipe down | A slide | A slam: harder on an awning, and through loose planks |

## A level
Levels never run out. Each takes about a minute and a half, has a start and an end, and is the same every time it is played. `domain/level/LevelBuilder.kt` puts it together from the pieces in `domain/level`: something known, what the level is about, a climb, a high road, a drop, twice over, and then a chase home.

- **Pieces are written, not random.** One is a few rows of text, one letter to a beat of 0.2 s and one row to 36 pixels of height. `LevelPiece` says what each letter is. They get longer with speed, so a piece asks for the same presses at the same moments at any speed.
- **There is nearly always more than one way.** The high road takes a climb and has more fish, and golden fish hang off the easy way. Falling off it lands you on the low one.
- To add a piece, write it and run `LevelTest`. `LevelExplorer` tries every move from everywhere it gets to: the first twelve levels have to be finishable with every golden fish and without a scratch, and every piece at the slowest and the fastest speed.
- Three levels in a row share a place: the old town, the back gardens, the night market, the harbour, Winter Street, and round again.

## When it goes wrong
There are no lives. A bump brings Fátima close for a few seconds, and only another one while she is close ends it. A gap always does. The cat then goes on at the last lantern it lit, at once, with the fish it had.

Only five things hurt, and they look the same everywhere: a cactus (tap), a chimney (hold), washing (slide), the crates Fátima throws in the chase, and the gaps. Running into the side of a house well below its top counts as a bump too. **Each thing has a red line around it, a red nothing else has.** It shows a “!” at the edge of the board before it comes into view, and blinks when it is next. Pigeons never hurt: land on one to bounce.

## How it feels
- How the cat and Fátima move is in `domain/FeelTuning.kt`, and pace, places and what gets harder in `LevelTuning.kt`. How near counts as a hit is at the top of `CatHits.kt`.
- `domain/run/EscapeRun.kt` is one run without a screen, in fixed steps of 1/120 s. What is drawn is `seen`, between the last two steps, so no frame shows the same moment twice.
- Everybody started again when the levels came: older saves, with their fish, cats and looks, are not read.
- A jump goes up fast and comes down faster. It still counts just after the edge, and one pressed just before landing is kept. A cat that hits a wall near its top pulls itself up.
- The board stays with the cat along the way. It goes up with it slowly and never for a jump on the spot.

## Powers
One kind in each level, always in a blue bubble: a magnet that draws fish, a bubble that forgives one mistake, and springs for a second dash. Each shows on the cat and blinks before it ends.

## The shop
Fish buy five upgrades (longer powers, Fátima gives up sooner, more fish, a bubble to start with), five other cats and nine disguises. Cats and disguises are only looks. Prices stay with what they buy, in `UpgradeDomain`, `RunnerDomain` and `DisguiseDomain`. A level pays 100 to 200 fish.

The high score is how many levels are finished. It counts under `cat-runner-levels`, because the old endless roof counted metres.

## The drawings
Pixel art made by `python3 tools/pixels/make.py cat`: one sheet with the cats and things, and one for each place. A sheet is a picture and a list of what is where on it. The board is 270 of these pixels across, so one is exactly 4 pixels on most phones. They are images on the graphics chip and not paths, which is what keeps it smooth.
