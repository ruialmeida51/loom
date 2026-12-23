# Tidy Up (Everyone)
Built in `shared/games/tidyup`. Aunt Odile left you the house. She did not leave it tidy.

- **Every number that sets the difficulty is in `domain/TidyTuning.kt`.** `TidyBalanceTest` tidies hundreds of cupboards and prints the moves, so run it after changing one.
- `domain/cupboard` is the game without a screen: `CupboardFiller` fills and messes up, `CupboardMoves` moves, `BestMove` knows what helps most, `TidyGame` keeps score.
- 3 shelves, 4 from cupboard 3. Each shelf has one idea of tidy: by colour, height, how full, size, how burnt, facing the same way, or straight. A brass plate says which.
- Each thing belongs to one idea (`ThingDomain`), so a new thing never needs a new rule.
- Seven rooms take turns: kitchen, toy cupboard, Aunt Odile's cabinet, a witch's larder, an old arcade, the study and the spare room.
- Either direction counts. Some things start on the wrong shelf (1 to 5).
- Every move that helps adds to the chain (5 points × chain, up to 12). A bad move does not break it. A tidy shelf is 50 points, a ripple and candlelight.
- "Ask Bram" does three moves, as often as you like.
- One of 12 finds is hidden behind something in each cupboard. Touch that thing and it comes out.
- Finished: the doors close, then slide between before and after, or mess it up again.
- The long wall opens after cupboard 3 and is endless: one cupboard after another. Best is cupboards in a row.

## What the bot does
1,800 cupboards: none gets stuck. 6 moves for the first, 12 for the third and 20 for the 30th.
