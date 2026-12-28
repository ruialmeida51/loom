# Handover

Everything another person or agent needs to carry on with Loom's current work. Kept up to date on
the branch `claude/pensive-maxwell-ko358x-handoff`, which is never merged. This repository is
public: no emails, keys or household data belong in here.

Last updated: 28 December 2026, 13:27 UTC.

## Where things are

| What | Branch | State |
| --- | --- | --- |
| Payment options | merged with #77 | Live in tester build **4.0.43**, with its migration and the new privacy wording. |
| Button Box and Sock Match | merged with #78 | Live in tester build **4.0.44**. |
| Workroom, Dust Storm, four hardest pictures, The Cat Did It | `claude/pensive-maxwell-ko358x-storm`, pull request #80 into `main` | Audited (pass). The cat's migration is applied. `main` is merged in; green on its last commit but for `ios-release`, which was still building. |
| Music and volumes | `claude/pensive-maxwell-ko358x-music`, on top of the storm branch | Finished: tests pass and the audit of the final diff says pass. Waits for #80. How it works: `docs/games/shared-kit.md` there. |
| Up the Stairs, the new board in the app | `claude/pensive-maxwell-ko358x-stairs`, on top of music | Built, tests pass. The first audit's findings are fixed. The final diff still needs its second audit. Described under "On the board" in `docs/games/up-the-stairs.md`. |
| Up the Stairs, one floor to try | this branch, `handoff/stairs` | The owner played it: "it was fun". The model for the board. |
| Cat level, music loops, helper scripts | this branch, folder `handoff/` | Reference material, not app code. |

## What to do next, in this order

1. **#80**: wait for green CI on its last commit, then merge it: a merge commit, never a squash, no
   "[skip ci]". A tester build follows by itself, and then a changelog commit on `main`.
2. **Music**: merge `main` in after that changelog commit (in `CHANGELOG.md` keep only the notes that are
   not out yet under Unreleased; together they must stay under 500 characters), open a pull request, merge
   when green.
3. **Up the Stairs**: audit the final diff again, fix what comes up, then the same steps as for music. Send
   the owner pictures. The rules (`HandCounter`, `StairsTuning`) stay as they are.
4. **Then nothing is left of the agreed plan for the games.** Ask the owner to play the tester build on a
   real phone, sound on, and go by what they say. Nothing below is agreed yet, so ask first: more rooms for
   Dust Storm, more of the hardest pictures, more places for the cat. The owner
   also picked four features for later that nobody has started: a shared calendar, home upkeep, receipt
   scanning on the phone, and home screen widgets. Draw each one and get a yes before building it.

## What the owner wants from the games

- Sessions of 5 to 10 minutes. Only the house high scores are shared.
- Less text. Dry and a bit absurd, never childish. Grown-up characters with an edge.
- No blood, swearing, nudity, tobacco, alcohol, drugs or gambling: the age rating stays.
- Cosy pixel art. Outside art and music must be free (CC0 or CC BY) and credited in the app.
- No lives, timers or waiting. A lost level starts again at once with a new layout.
- Show the first of each new thing before making the rest.
- Ask questions with choices to pick from, not in prose.

### Button Box (built)
Hand-made drawers in `BoxIdeas.kt`; every third has few swaps. Drawer 8 is the giant knot, drawer 16
the moth queen, who flies off after each move. Each finished drawer brings one thing back to the shop.
A hint only shows when asked for. `BoxBalanceTest` plays every drawer and prints how hard it is.

### Sock Match (built)
- Every third wash has 6 pegs and no chair. A full line ends it; trying again gives a new pile.
- Tricks come alone first: inside out (wash 2), tied pairs (5), frozen (8), shy (11). Later washes mix two.
- One odd sock without a pair hides in most piles. Twelve to find, kept in the drawer.
- Washes start with 14 sets and grow to 36. `SockBalanceTest` prints how many short lines a careful
  bot wins (now 93% at wash 3, about half later).

### The Cat Did It (built)
Open `handoff/cat/page/index.html` through a small web server to play it. `node check.js pieces` proves
that every piece can be done; `node check.js` plays whole levels.
- One thumb. Tap jumps low, holding jumps higher and keeps jumping on landing. A tap in the air dashes.
  A swipe down slams (breaks weak roofs and pots, awnings throw higher) and slides on the ground.
- Being hit lets Fátima get closer. No lives.
- Several paths: the low one can always be finished, the high one holds more fish.
- Levels start and end, and never run out. One place per level. Progress starts fresh.
- Fish buy looks and small upgrades.
- What hurts has one look and a "!" sign. Power-ups are in a blue bubble, fish are gold.
- Numbers to copy: `FEEL` in `run.js`, the pieces in `levels.js`. `handoff/cat/more.py` draws the new
  poses and belongs in `tools/pixels/cat.py`. `LevelTest` is
  `check.js` in Kotlin. `handoff/cat/generate` holds the scripts that wrote the Kotlin pieces.

### Up the Stairs (built)
A clone of Balatro's feel: cards slam down one by one, numbers climb and catch fire, guards react and
shatter, the music builds, and the first hand teaches. The web floor in `handoff/stairs` was the model.

### Dust Storm (built)
Modelled on Vampire Survivors. One speed under a thumb stick that appears where the thumb lands, hits that
shake, hold and send dust flying, and a first night that explains itself. Nothing on the floor blocks the way.

### Quiet Colours (built)
Four pictures of 1,200 to 1,400 pieces in 64 close shades, under "The hardest".

### Music (built)
Seven loops are in `handoff/music`, cut to repeat without a gap. All of them are to be used:

| File | Track and artist | Licence | For |
| --- | --- | --- | --- |
| `battle` | Jazzy Battle Theme, MintoDog | CC0 | Big guards in Up the Stairs |
| `midnight` | Midnight Cruiser, Zane Little Music | CC0 | Cat, rooftops |
| `freeway` | Freeway Fumes, Zane Little Music | CC0 | Cat, daytime |
| `oiled` | Well oiled, shiny Oscillators, Viktor Kraus | CC BY 3.0 | Up the Stairs between guards |
| `wednesday` | Wednesday Night Funk Fusion, Zane Little Music | CC0 | Sock Match and Button Box |
| `urbania` | Urbania, Macro | CC BY 3.0 | Dust Storm |
| `funked` | Funked Up, Joth | CC0 | Menus and shops |

All come from OpenGameArt. The app credits the artists.
Intensity rises with crowds and bosses (Dust Storm), speed and chases (cat), big guards and the last hand
(Up the Stairs), and few tries left (limited levels). Relaxed levels stay calm.

## Rules that are easy to miss

- `AGENTS.md` is binding. Run `./gradlew detekt` and `python3 tools/audit_project.py` before a commit.
- Merging to `main` sends a tester build. Never start a Play Store release.
- A live database change needs the owner's yes first, and always a new migration.
- Pull requests that do not point at `main` run no CI, so push to them as often as you like.
- Strings are always written in English and Portuguese.
- Mock a new screen and get a yes before building it. Home and House look good: leave them as they are.
- The pills for shopping lists and Money accounts stay.

## Checks

- One game: `./gradlew :shared:games:buttonbox:jvmTest detekt` (under a minute once warm).
- Screens: `./gradlew :shared:entrypoint:jvmTest --tests "*.GamesUiTest.sockMatch*"`. Pictures land in
  `build/screenshots`.
- Everything: `./gradlew detekt jvmTest :androidApp:assembleDebug
  :androidApp:compileDebugAndroidTestKotlin :shared:entrypoint:compileKotlinIosSimulatorArm64
  -PloomGalleryCapture=true --continue` (about 18 minutes).
- Database: `python3 tools/test_database.py` (needs Docker).
- Pixel art: `python3 tools/pixels/make.py box shop socks`.
- `handoff/scripts` holds the shortcuts used so far. Their paths belong to the old machine.

## Not checked by anyone yet

A real phone (payment details after a pause, battery, vibration, how the games feel), an iPhone, how
the music sounds, and the Portuguese jokes by a native speaker.

## Waiting for the owner

- Whether to move Home's plus button, which touches "All news" on mid-size phones.
- The data form in the Play Console needs phone number, photos and probably payment details added.
- A lawyer should read the privacy policy before a public launch.
