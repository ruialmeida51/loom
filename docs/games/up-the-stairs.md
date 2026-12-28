# Up the Stairs (Older)
Built in `shared/games/upstairs`. Poker hands against a house that is slightly wrong. It works like Balatro, and every name, picture, text and charm in it is our own. Tone: a house full of bad tenants, dry. No gore. The card fights it was before are gone.

- **Every number that sets the difficulty is in `domain/StairsTuning.kt`.** What a charm does is in `domain/CharmCatalogue.kt`, what a treat does in `domain/TreatCatalogue.kt`, and what the house makes harder in `TroubleDomain`. `StairsBalanceTest` plays whole climbs with three bots and fails when they get up too often or too rarely, so run it after changing one.
- `domain/climb/StairsClimb.kt` is a whole climb without a screen. `domain/counting/HandCounter.kt` counts one hand as a list of steps, and the screen only plays those back. All of it runs on seeded luck.
- 52 cards. The suits are Spike, Brenda, Dolores and Bram, each with a colour and a picture. Hold eight, pick up to five, Play or Swap.
- A hand is worth points times multiplier: first what the kind of hand is worth, then its cards from left to right, then cards still held, then the charms from left to right. So whatever multiplies belongs on the right, and a new charm goes there by itself.
- Eight floors of three stairs. Every third stair is big and has a rule. The eight rules of a climb are all different, and the hardest ones wait at the top. After that comes the attic, which asks for more on every floor and never ends.
- Beating a stair pays buttons, one for every hand left, and one for every five in the purse up to five. The ghost's table sells three charms, two treats, two lessons, two parcels and one alteration.
- Between two stairs there is always the floor: its three stairs, what each asks for, and who guards the big one. A small stair can be sneaked past for one of 18 things, which costs its pay and its shop. It counts as climbed.
- Parcels are boosters: cards, treats, lessons, charms or ghost notes, of which one or two can be kept. Treats and ghost notes in them are used at once, on a hand that is dealt for it.
- Alterations last for the whole climb. There are 24 in 12 pairs, a new one for sale on every floor, and the second of a pair comes only after the first.
- Cards can have a trim, a finish and wax. Charms can have a finish too.
- Trouble has eight steps, each on top of those before. A hero who got to the top opens the next one, for that hero alone. From the fourth step on, charms may be stuck, fade or be for rent.
- 103 charms in four rarities, most of them there from the start and the rest for doing things. 24 treats and 14 ghost notes. Three hands are not on the list until somebody makes one.
- Spike is there from the start. Brenda has more swaps and buttons, Dolores room for a sixth charm, Bram a deck without faces. The Duke splits points and multiplier evenly and has to reach twice as much, Number 6 starts with a ghost note and hears from ghosts more often, Lefty has two suits only, and the landlord starts with an alteration and two treats.
- Scores are `WholeNumber`, which has as many digits as it needs. They are written out up to 999,999, then as 1.23M, B and T, then as 1.23e15.
- The best is the number of stairs climbed, as it was before. A whole house is 24.
- Today's stairs use the date as seed, with the hero of the day and every charm, so everybody at home gets the same.
- It saves after every tap that changes something. A save from the card fights keeps its heroes, and the rest is dropped.
- The house is dark in both themes. Everything in it is pixel art on one sheet, `files/pixels/stairs`, which `python3 tools/pixels/make.py stairs` paints from the drawings in `tools/pixels`. A drawing is found by its name, so `charm_candle` is the picture of `CharmDomain.CANDLE`, and `PicturesTest` fails when one is missing.

## Adding a charm
Name it in `CharmDomain`, say what it does in `CharmCatalogue`, give it words in both languages, a drawing in `tools/pixels/belongings.py`, and a row in `CharmsTest`, which fails for a charm without one. Its text takes its numbers from the catalogue.

## On the board
Counting a hand is the show. `CountingGlance` goes through its moments one by one (`CountingBeat`): the cards land, each step is counted a little faster than the last, everything holds its breath, the total slams down, flies into whoever guards the stair and hits. `StairsHostViewModel` keeps the time, so every number on the screen belongs to the same moment.

- `StairsStage` is all that flies about: scraps, words, rings, splinters, the score on its way, the shaking and the heat. It takes frames only while something moves, and `StageEffects` tells it what a moment looks like. `Modifier.stagePlace` tells it where things are.
- Fire starts behind the numbers, and the wall turns red, once a hand takes a good part of what is left.
- Guards say something when they are met, when it hurts and when they are beaten (`text/GuardLines.kt`), and then they break into pieces.
- The first tap on a hand being counted jumps to its total, the second puts it away.

The very first hand holds two pairs (`StairsTuning.FirstHand`), and the climb shows which cards go together and says one thing at a time. Holding a card says what it is, a tap on a charm or a treat does too. Charms are dragged into another order, or moved with the two buttons on their sheet. The hands page is always one tap away, with the deck and what is left of it. A tap skips the counting. A screen reader hears every card, whether it is picked, what the hand is worth, and what it came to.

## What the bots do
The careless one plays the best hand it sees and buys at random. Half its climbs get past stair 6 or 7, and it practically never reaches the top. A sensible one swaps for something better and buys what adds up: 42% of climbs won. A strong one tries every charm on a few hands before buying it, and keeps enough buttons for the interest: 56%. A won climb takes about 41 hands, which is 10 to 15 minutes. All of that is without any trouble.
