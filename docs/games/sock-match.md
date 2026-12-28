# Sock Match (Everyone)
Built in `shared/games/sockmatch`. The launderette at 3 am. Tap socks on top of the pile; three the same fold themselves.

- **Every number that sets the difficulty is in `domain/SockTuning.kt`.** `SockBalanceTest` plays with a bot and prints how it went, so run it after changing one.
- `domain/wash/SockWash.kt` is one pile without a screen, on seeded luck. `SockGame.kt` keeps the numbered washes and the endless pile, which each remember where you were.
- 14 patterns: ghosts, bats, pumpkins, cats, frogs, ducks, hearts, aliens, saucers, pirates, fish, eggs, popcorn and one with stripes. 7 pegs.
- Streak never falls. Multiplier is 1 + streak ÷ 4, up to ×9. A set within 3 socks counts double for the streak ("Neat"). Gold socks × 5, an empty line × 2.
- **The Chair**: a full line is not a loss. Three socks move to the chair and still count towards sets.
- Helpers (Any sock, Tumble, Drum ball): one each to start, another every 5 folds. Undo is free.
- Only the end of a wash earns the long tune. Neat sets climb five notes and start again, a gold one has its own sound, and any other set is just put down.
- A cat sleeps on part of the pile and leaves after 4 folds. Inside-out socks hide their pattern.
- Five folds of a kind gives it a name. Buttons buy decorations only.
- The endless pile opens after wash 3 and refills for ever. Best is sets folded.

## Art
`tools/pixels/laundry.py` draws everything into one sheet (`python3 tools/pixels/make.py socks`). One pixel is 1.3 of the board. `PicturesTest` looks for every name.

## What the bot does
200 washes tapped at random all finish, with about 10 full lines each. Played with care, wash 1 and 3 have none and wash 20 has three. Endless, 20,000 taps: never stuck, at most 52 socks in the pile and 9 on the chair.
