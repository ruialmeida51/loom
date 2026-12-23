# War of the Sheds
Built in `shared/games/shedwar`. The neighbour borrowed your ladder forty thousand years ago. Two sheds, one lawn, five ages. Tone: petty.

- **Every number that sets the difficulty is in `domain/ShedTuning.kt`.** `ShedWarBalanceTest` plays 60 wars for each setting with a bot that thinks and with one that taps whatever it can afford, and prints how they went. Run it after changing a number.
- `domain/battle/ShedBattle.kt` is a whole war without a screen. It runs on seeded luck.
- Ages, each its own world: stone, haunted, the realm of paws, the arcade, the stars. Everybody in them is our own. They nod at a genre and never at somebody else's character.
- Each age has the same three roles. Quick beats far, far beats big, big beats quick, for half as much again. Big ones hit two at a time.
- Coins come in by themselves and from whoever you knock over. Experience comes from both sides falling, so losing a crowd still gets you to the next age.
- An age makes the shed stronger and changes who you send. Fighters already out stay who they are.
- Turrets sit on a shelf with up to three places. A full shelf swaps its oldest turret for one of this age.
- One special an age, on a clock: boulders, midnight, a tea break, turbo, an abduction.
- After six minutes both sheds give way by themselves, so no war goes on for ever. Whoever did more damage wins.
- Three neighbours: a squabble, a feud, a war. The first win opens the street, which never ends. Your age, coins and turrets come along, and each neighbour is a little worse than the last.
- A war lives in memory and waits while you are on the menu. Records and the way down the street are saved.
- Its drawings are in `files/sprites`, with Bram borrowed from the shared cast.

## On the board
The view follows the fighting. A finger can look elsewhere, and it goes back after three seconds. A screen reader hears both sheds, their ages and how many are out, and every control says what it costs.

## What the bot does
A bot that thinks wins 97% of squabbles, 77% of feuds and 22% of wars. One that only taps wins 83% of squabbles. A war takes 3 to 6 minutes on average, the longest took 11. Down the street the median is 5 neighbours, the best 8.
