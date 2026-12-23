# Shared kit
Everything is drawn with paths in code: no image or sound files. The drafts share three files: `nest_draw.js` (the cast: Pip, Moss, Wick, Bram, Big Bun, the Left Sock, Duke Dustin, wearable finds), `props.js` (ducks, toast, moths, keepsakes, coins) and `kit.js` (clock, saving, confetti, number pops, made-in-code notes, panels, buttons).
Size as draft code: 35.6 KB, 10.9 KB zipped. Each game adds 10 to 20 KB zipped.
Rules every game follows: solo, offline, no ads, no purchases, no countdown to come back. Stopping saves where you are. Household sees best scores only. Sound starts off. Reduced motion removes shake, spinning rays, bobbing and most confetti.
Labels: Dust Storm and Up the Stairs are "Older". The rest are "Everyone". Kids mode is per phone and either softens the older two (sunny rooms) or hides them.
Code: `prototypes/`. `*_rules.js` and `colour2gen.js` hold no drawing.

## Modules (user, 23 Dec)
shared/games/common (cast, props, sound, saving, engine, bots), hub, and one module per game. A game depends on common only.

Also in common:
- `guests.txt` holds the themed cast every game may borrow: ghosts, animals, arcade and unexplained visitors. All our own characters, never copies of protected ones.
- `SpriteStamps` draws crowds of hundreds. `FloatingWords` takes an outline colour, for dark boards.
- `DarkPage` in core gives a game its own dark theme, with the phone's bars to match.

## Difficulty (user: pure fun first, no ad thinking, a mix of brain-dead and challenging)
- No fail, only slower: Quiet Colours, Sock Match, Tidy Up, Nest Guard (costs grow faster than income until the next restart).
- Easy to start, hard to master: The Cat Did It. Give jumps a few frames of grace before and after the edge.
- Losable, never wasted: Up the Stairs (about half of climbs won at the first setting, harder settings optional), Dust Storm (something permanent after every night).
- Sawtooth, not a ramp: push, breather, new toy. Introduce each new thing alone first.
- Never: refilling lives, near-miss tricks, countdowns, spikes.
- Difficulty numbers live in one file per game; bots assert the ranges in tests.

## Two more (user, 23 Dec). Own names, cast and art; mechanics only.
- Button Box: match three with swaps in Aunt Odile's sewing box. 4/5 in a row makes scissors (line), pincushion (area), golden thimble (colour); two specials combine. No lives, no moves limit except optional challenge levels; endless mode. After Nest Guard.
- War of the Sheds: Age of War style lane battle, your shed against the neighbour's. Units, turrets, coins + experience, five ages (sticks and buckets, medieval pans, steam kettles, robot hoovers, space gnomes), one special per age. Difficulties, then endless. After Up the Stairs, reuses Nest Guard's combat.
