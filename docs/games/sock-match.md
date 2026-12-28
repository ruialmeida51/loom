# Sock Match (Everyone)
Built in `shared/games/sockmatch`. The launderette at 3 am. Tap socks on top of the pile; three the same fold themselves.

- **Every number that sets the difficulty is in `domain/SockTuning.kt`.** `SockBalanceTest` plays with a bot and prints how it went, so run it after changing one.
- `domain/wash/SockWash.kt` is one pile without a screen, on seeded luck. `SockGame.kt` keeps the numbered washes and the endless pile, which each remember where you were.
- 14 patterns: ghosts, bats, pumpkins, cats, frogs, ducks, hearts, aliens, saucers, pirates, fish, eggs, popcorn and one with stripes. 7 pegs.
- Streak never falls. Multiplier is 1 + streak ÷ 4, up to ×9. A set within 3 socks counts double for the streak ("Neat"). Gold socks × 5, an empty line × 2.
- **Short line**: every third wash has 6 pegs and no chair. A full line comes down, and trying again gives a new pile at once.
- **Tricks** come alone first: inside out (wash 2), tied in pairs (5), frozen (8), shy (11). Later washes mix two.
- **Odd ones**: most piles hide one sock without a pair. There are twelve, kept in the drawer.
- Washes start at 14 sets and grow to 36.
- **The Chair**: on the other washes a full line is not a loss. Three socks move to the chair and still count towards sets.
- Helpers (Any sock, Tumble, Drum ball): one each to start, another every 5 folds. Undo is free.
- Only the end of a wash earns the long tune. Neat sets climb five notes and start again, a gold one has its own sound, and any other set is just put down.
- A cat sleeps on part of the pile and leaves after 4 folds.
- Five folds of a kind gives it a name. Buttons buy decorations only.
- The endless pile opens after wash 3 and refills for ever. Best is sets folded.

## Art
`tools/pixels/laundry.py` draws everything into one sheet (`python3 tools/pixels/make.py socks`). One pixel is 1.3 of the board. `PicturesTest` looks for every name.

## What the bot does
Run `SockBalanceTest`; it prints full lines for each wash and how many short lines a careful player wins: nearly all at wash 3, about half from wash 6 on. Random taps finish every other wash. The endless pile never gets stuck.
