# Button Box (Everyone)
Built in `shared/games/buttonbox`. Match three by swapping, in Aunt Odile's sewing box. No lives and no waiting. Every third drawer has only so many swaps, and starts again at once with a new layout.

- **The numbers every drawer shares are in `domain/BoxTuning.kt`, and what one drawer asks for is with its drawing in `domain/play/BoxIdeas.kt`.** `BoxBalanceTest` plays forty drawers with a careful and a careless bot and prints how long they took and how many limited drawers were won, so run it after changing one.
- `domain/play/BoxPlay.kt` plays one move out to the end and returns the steps. The board shows them in its own time, so the rules never wait for a drawing.
- A drawer comes from its number: always the same one, and they never run out. The first ones are made by hand in `BoxIdeas.kt`, each around one idea.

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
- Every third drawer, the limited one, has a keepsake at the back, twelve in all.
- Two have a boss: the giant knot, undone by matches beside it, and the moth queen, who flies off after each move (`MoveBoss.kt`).
- Each finished drawer brings one thing back (`ShopPieceDomain`): twelve for the shop, then twelve for the workroom behind it, which opens when the shop is full. `tools/pixels/shop.py` and `workroom.py` draw them.
- The bulb in the bar shakes a good move. Nothing is shown to somebody who did not ask.
- The bottomless box never ends. Each jar of 120 buttons brings a tool and the next look.

## Art
`tools/pixels/sewing.py` draws the board into one sheet, and `shop.py` and `workroom.py` the two rooms (`python3 tools/pixels/make.py box shop workroom`). One pixel is 1.3 of the board. `PicturesTest` looks for every name.

## What the bots do
The needle and the easier knots came from the first run: the last patch of a drawer could take 230 swaps. Now careful play earns about 2.7 spools a drawer and wins 40 to 90% of the limited ones. Swapping anything at all still finishes the others.
