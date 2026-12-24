# Up the Stairs (Older)
Built in `shared/games/upstairs`. Poker hands against a house that is slightly wrong. It works like Balatro, and every name, picture, text and charm in it is our own. Tone: a house full of bad tenants, dry. No gore. The card fights it was before are gone.

- **Every number that sets the difficulty is in `domain/StairsTuning.kt`.** What a charm does is in `domain/CharmCatalogue.kt`, what a treat does in `domain/TreatCatalogue.kt`. `StairsBalanceTest` plays whole climbs with three bots and fails when they get up too often or too rarely, so run it after changing one.
- `domain/climb/StairsClimb.kt` is a whole climb without a screen. `domain/counting/HandCounter.kt` counts one hand as a list of steps, and the screen only plays those back. All of it runs on seeded luck.
- 52 cards. The suits are Spike, Brenda, Dolores and Bram, each with a colour and a picture. Hold eight, pick up to five, Play or Swap.
- A hand is worth points times multiplier: first what the kind of hand is worth, then its cards from left to right, then cards still held, then the charms from left to right. So whatever multiplies belongs on the right, and a new charm goes there by itself.
- Eight floors of three stairs. Every third stair is big and has a rule. The eight rules of a climb are all different, and the hardest ones wait at the top. After that comes the attic, which asks for more on every floor and never ends.
- Beating a stair pays buttons, one for every hand left, and one for every five in the purse up to five. The ghost's table sells three charms, two treats and two lessons. A small stair can be sneaked past for a reward instead of its pay and its shop, and counts as climbed.
- 72 charms in four rarities, 53 there from the start and the rest for doing things. 18 treats. Three hands are not on the list until somebody makes one.
- Spike is there from the start. Brenda has more swaps and buttons, Dolores room for a sixth charm, Bram a deck without faces.
- Scores are `WholeNumber`, which has as many digits as it needs. They are written out up to 999,999, then as 1.23M, B and T, then as 1.23e15.
- The best is the number of stairs climbed, as it was before. A whole house is 24.
- Today's stairs use the date as seed, with the hero of the day and every charm, so everybody at home gets the same.
- It saves after every tap that changes something. A save from the card fights keeps its heroes, and the rest is dropped.
- The house is dark in both themes. Its drawings are in `files/sprites`, and it shares the cast from `games/common`.

## Adding a charm
Name it in `CharmDomain`, say what it does in `CharmCatalogue`, give it words in both languages, a picture, and a row in `CharmsTest`, which fails for a charm without one. Its text takes its numbers from the catalogue.

## On the board
A first climb shows which cards go together and says one thing at a time. Holding a card says what it is, a tap on a charm or a treat does too. The hands page is always one tap away, with the deck and what is left of it. A tap skips the counting. A screen reader hears every card, whether it is picked, what the hand is worth, and what it came to.

## What the bots do
The careless one plays the best hand it sees and buys at random. Half its climbs get past stair 7 or 8, and it practically never reaches the top. A sensible one swaps for something better and buys what adds up: 33% of climbs won. A strong one tries every charm on a few hands before buying it, and keeps enough buttons for the interest: 61%. A won climb takes 43 to 50 hands, which is 10 to 15 minutes. The charm most often in a won climb, Silver polish, is in just over half of them.
