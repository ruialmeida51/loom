# Shared kit
Every game but Quiet Colours, which paints pictures of its own, is in pixel art (user, 27 Dec: "Fields of Mistria type"). `tools/pixels` draws it in Python with one palette and packs it into sheets, each a small picture and a text that says where everything is (`composeResources/files/pixels`). A game loads one with `rememberPixelSheet` and draws from it with `drawPixels`, `drawPixelPart` and `drawPixelTiles`. Never edit a sheet by hand: change `tools/pixels` and run `python3 tools/pixels/make.py`. The shapes many of them start from are paths in small text files (`tools/pixels/drawings`).
Sounds are recordings that are free for any use (CC0), made ready by `tools/sounds/make.py`, which names the page each comes from. `GameSoundDomain` names the sounds and says which can be felt too. `LocalGameSounds` plays one, and each game says which event makes which noise in one `…Sounds.kt`. A noise that keeps coming climbs a scale.
Music (`GameMusicDomain`, with its makers and licences) is cut by `tools/sounds/loops.py`. A file holds half a second more than one round, so any stretch as long as the loop joins up with itself and nobody hears a seam. Where a round begins is counted in samples (`MusicLoop`), from behind the silence that the encoder puts in front.
- **Which tune**: the menus and shops of a game have one that `GamesHost` gives them. A page or board that wants its own says so with `GameTune`, and with a `pace` for places that should sound a little different.
- **How intense**: `GameTune(intensity = …)` or `LocalGameMusic.current.changeIntensity(…)`, from 0 to 1 in fifths. Menus are in between. A calm moment is quieter and muffled, as if it played next door. Crowds and bosses (Dust Storm), chases (the cat), big guards and the last hand (Up the Stairs) and running out of tries (Sock Match, Button Box) open it up.
- It stops when the app is left, waits while a game ends, and says nothing while the phone plays music of its own.
`SoundControl` is the last thing in the top bar of every game and every page around one. It opens the volumes (`SoundBottomSheet` in the hub): one switch for everything, a slider for the music, one for the effects, and whose music it is. Boards stand still under it (`LocalBoardHeld`). Vibration is not part of it.
Each game keeps one number as its best with `KeepBestUseCase`. It is kept on the phone, sent to the home while Games is open, and never goes down.
Rules every game follows: solo, offline, no ads, no purchases, no countdown to come back. Stopping saves where you are.
Dust Storm and Up the Stairs say "For older players" on their card. The rest are for everyone.
Not built yet: a filter for small children, and less movement for people who ask their phone for it.

## Modules (user, 23 Dec)
shared/games/common (pixel art, sound, saving, engine, bots), hub, and one module per game. A game depends on common only.

`tools/pixels/drawings/guests.txt` holds the themed cast any game may borrow: ghosts, animals, arcade and unexplained visitors. All our own characters, never copies of protected ones.

Also in common:
- `drawPixels` draws from one `PixelSheet`, and is quick enough for crowds of hundreds. `FloatingWords` takes an outline colour, for dark boards.
- `DarkPage` in core gives a game its own dark theme, with the phone's bars to match.

## Cast and tone (user, 24 Dec: "cute but not childish", "more edge", no blood)
Grown-up characters in a colourful house. They have debts, exes and opinions, and the jokes are dry.

| Who | Is | Key in code |
| --- | --- | --- |
| Spike | A cactus in a leather jacket who owes everybody | `moss` |
| Brenda | A kettle who has not had her tea yet and is about to boil | `pip` |
| Dolores | A lamp and former star, with the lighting to prove it | `wick` |
| Bram | A broom who works the door | `bram` |
| Duke Dustin | A rabbit made of dust, in velvet, with a gold tooth and unpaid rent | `duke` |
| Big Bun, the Left Sock | His muscle, and a divorced sock who still carries the photograph | `big_bun`, `left_sock` |
| The ghost of room 6 | Died on stage and still does two shows a night | `ghost` |
| Fátima | The fishmonger, with a cleaver, in good boots | `monger` |

The keys are older than the names and stay, because saves use them.

**We do**: sarcasm, petty grudges, insults between equals, mild innuendo. Villains who enjoy it. Half-closed eyes, clothes, props and a pose that says something. Bright places. Somebody who is annoyed rather than sad.

**We never do**: blood or injuries, swearing, nudity or sex, tobacco, alcohol or other drugs, anything that looks like betting for money, real people, other people's characters, or jokes about what somebody is instead of what they did.

- Outlines are dark plum (`2A1B2E`), never black. No blush, no dots for eyes with a little smile under them.
- A face has to work at 40 dp: eyes, brows and one prop first, everything else after.
- One joke to a line, and the line still says what the thing does. Portuguese jokes are written, not translated.
- Button Box, Sock Match and Quiet Colours stay calm. Things in them may look unimpressed, but nobody shouts.

## Battery
A frame that is drawn costs battery, so a board only asks for the ones it needs. `GameBoard` draws sixty a second, or the next number up that a faster screen can show evenly (ninety on a screen of ninety), and none while `running` is false or the app is away.
- A scene says in `restsFor` how long nothing will move: nothing at all (`Duration.INFINITE`) or only decoration (`GameScene.DRIFT`, thirty frames a second). A finger, or a change of any Compose state read there, wakes it at once. Read what comes from outside before anything else in it.
- Decoration outside a board (a breathing guard) moves with `rememberDriftSeconds`, not with an infinite transition.
- `StillPicture` paints a backdrop once and copies it after that. Brushes, paths and measured text are kept, never made again for every frame.
- `GameBoardUiTest` counts the frames. A new game with a board that can be still gets a test that it is.

## Difficulty (user: pure fun first, no ad thinking, a mix of brain-dead and challenging)
- No fail, only slower: Quiet Colours.
- Calm, with a limit every third level that starts again at once: Button Box, Sock Match.
- Easy to start, hard to master: The Cat Did It. Give jumps a few frames of grace before and after the edge.
- Losable, never wasted: Up the Stairs (somebody sensible gets to the top a little under half the time, and every loss unlocks something), Dust Storm (something permanent after every night).
- Sawtooth, not a ramp: push, breather, new toy. Introduce each new thing alone first.
- Never: refilling lives, near-miss tricks, countdowns, spikes.
- Difficulty numbers live in the game's tuning files (one drawer of Button Box has its own in `BoxIdeas.kt`); bots assert the ranges in tests.

## One more (user, 23 Dec). Own names, cast and art; mechanics only.
- Button Box: match three with swaps in Aunt Odile's sewing box. 4/5 in a row makes scissors (line), pincushion (area), golden thimble (colour); two specials combine. No lives; every third drawer has only so many swaps; endless mode.
