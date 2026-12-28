# Button Box (Everyone)
Built in `shared/games/buttonbox`. Match three by swapping, in Aunt Odile's sewing box. No lives, no limit on swaps, nothing to lose.

- **Every number that sets the difficulty is in `domain/BoxTuning.kt`.** `BoxBalanceTest` plays forty drawers with a careful and a careless bot and prints how long they took, so run it after changing one.
- `domain/play/BoxPlay.kt` plays one move out to the end and returns the steps. The board shows them in its own time, so the rules never wait for a drawing.
- A drawer comes from its number: always the same one, and they never run out. The order goes easy, two in the middle, a push, a breather.

## Tools
| Match | Tool | Alone |
|---|---|---|
| Four in a row | Scissors | cut a row or a column |
| A square | Needle | flies to something the drawer still asks for |
| Lines that cross | Pincushion | everything around it |
| Five in a row | Thimble | every button of one kind |

Tap a tool or swap it to set it off. Two together do more than both alone.

## Drawers
- Goals: collect a kind, unpick patches, untie knots, catch moths. Each new one comes alone the first time (3, 6 and 9).
- A knot comes undone when something beside it goes. Moths hop after every swap.
- One to three spools for how few swaps it took. Finishing always earns one.
- The buttons change looks every three drawers: sewing, spooky, animals, arcade, unexplained. They play the same. A new look is a theme in `BoxThemeDomain` and six drawings in `tools/pixels/drawings/guests.txt`.
- Every third drawer has a keepsake at the back, twelve in all.
- The bulb in the bar shakes a good move. Nothing is shown to somebody who did not ask.
- The bottomless box never ends. Each jar of 120 buttons brings a tool and the next look.

## Art
`tools/pixels/sewing.py` draws everything into one sheet (`python3 tools/pixels/make.py box`). One pixel is 1.3 of the board. `PicturesTest` looks for every name.

## What the bots do
The needle and the easier knots came from the first run: the last patch of a drawer could take 230 swaps. Now careful play earns about 2.6 spools a drawer, and swapping anything at all still finishes in 10 to 60 swaps.
