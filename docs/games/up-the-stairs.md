# Up the Stairs (Older)
Built in `shared/games/upstairs`. A card climb through a house that is slightly wrong. Tone: polite horror. No gore.

- **Every number that sets the difficulty is in `domain/StairsTuning.kt`.** Cards are in `domain/CardEffects.kt`, foes and what they plan in `domain/FoePlans.kt`. `StairsBalanceTest` plays 200 climbs for each hero with a bot and prints how they went, so run it after changing one.
- `domain/fight/StairsFight.kt` is a whole fight without a screen, and `domain/climb/StairsClimb.kt` everything around it. All of it runs on seeded luck.
- Life 70, 3 steam, 5 cards a turn. The multiplier starts at ×1 each turn, and cards of the same colour in a row raise it.
- Each floor: four rows of three doors, then a boss. You may move one door left or right. Tea heals 32%, a boss win heals 35%.
- Three floors is the story. After that the attic never ends: life × 1.4 and hits × 1.2 per floor.
- Today's stairs use the date as seed. Leaving a fight starts that fight again, nothing else is lost.
- Unlocks come from doing things: beat a boss (Pip), ×8 (Wick), 40 beaten (Bram), and four keepsakes. Winning opens the creaks, five harder settings.
- The house is dark in both themes. It has its own drawings in `files/sprites`, and shares the cast from `games/common`.

## On the board
One tap lifts a card, a second plays it. A card can also be dragged onto whoever it is for. A screen reader hears the whole fight and can play every card from the list of actions.

## What the bot does
Wins: Moss 54%, Pip 36%, Wick 58%, Bram 42%. Median 14 to 17 stairs, best 39 to 44. Biggest hit 1,764. With one, three and five creaks Moss wins 39%, 24% and 10%.
