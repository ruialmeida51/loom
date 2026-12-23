# The Cat Did It (Everyone)
Built in `shared/games/catrunner`. Endless runner: a black cat with a stolen fish crosses the rooftops and knocks things off. One thumb: tap to jump, hold to go higher, tap again in the air.

- **Every number that sets the difficulty is in `domain/RunTuning.kt`.** `RunBalanceTest` runs with four kinds of player and prints how far they got, so run it after changing one.
- `domain/run/RoofRun.kt` is one run without a screen, on seeded luck and in fixed steps of 1/60 s. `RoofBuilder` builds the town, `CatMotion` moves the cat and `CatGame` keeps what it earned. 40 points is one metre.
- Speed goes from 225 towards 430 points a second. The picture zooms out as you speed up.
- **Fair by construction**: each gap is 26% to 76% of what one full jump reaches at that speed and height, and obstacles are at least 1.22 s apart. A jump still counts just after the edge, and one pressed just before landing is kept.
- Three lives. A bump or a fall costs one and puts you on the next roof.
- Combo from smashing, close shaves and landing on pigeons, up to ×20, held for 3 s. When it ends the points stay.
- Tuna pulls fish in, catnip makes you unstoppable, the umbrella saves one fall. Catnip never runs out in the middle of a jump, which would then fall short.
- Three small missions at a time, paid in fish. Fish buy nine disguises, which change nothing else.
- Midnight, rain, fog, dawn, noon, golden hour, dusk: a new one every 250 m.
- Every other 200 m is another part of town: haunted, arcade, landing site or film studio. What stands on the roof keeps its size, so only the looks and the loot change. A new one needs an entry in `DistrictDomain` and its drawings.
- Your best hangs in the sky at its distance.

## What the bots do
The careful one only uses single jumps: never caught in 120 km.

| Player | Median of 200 runs |
|---|---|
| Clumsy | 294 m |
| Average | 722 m |
| Good | 2,008 m |
