# Little Nest Guard (Everyone)
Built in `shared/games/nestguard`. A cosy tower defence that mostly plays itself: dust walks to the prize, four heroes stand beside the path. No countdowns, no lives to wait for, and losing never takes anything away.

- **Every number that sets the difficulty is in `domain/NestTuning.kt`.** `NestBalanceTest` plays whole evenings with a bot and prints the times, so run it after changing one.
- `domain/battle/NestBattle.kt` is the whole game without a screen. It moves only in `onFrame`, on seeded luck.
- One saved house per person. While nobody plays, `GetAwayUseCase` pays for up to 8 hours (12 with the bigger jar).
- Drawings are in `files/sprites`: the cast is shared from `games/common`, the rooms and the house are the game's own.

## The stairs behind the wardrobe
- Open once the Duke is asleep. One floor is one wave, with a boss every tenth.
- Six layouts: the three rooms and their mirror images, changing every five floors.
- Each ten floors has one odd rule (coats, wet, lamps, heavy, bedroom, crowd, echo), then they go round again.
- Losing costs one floor, never below the start of that ten. A helper every three floors, kept for the climb. Best floor is the score.
- About every 20 seconds the Duke snores: dust slides back, then a little forward.
- Dust gets quicker the longer one floor takes, which stops stand-offs.

## What the bot does
Finishes the story in 21 to 33 minutes, or 38 when it only looks once a minute. A spring clean takes 25. On the stairs it reaches floor 9 after ten minutes and 39 after an hour.
