# The Cat Did It (Everyone)
Endless runner. A black cat with a stolen fish crosses the rooftops and knocks things off. One thumb: tap to jump, hold to go higher, tap again in the air.
- Rules in `prototypes/run_rules.js`, seeded, fixed steps of 1/60 s. 40 points is one metre.
- Speed 225 to 430 points a second. The picture zooms out as you speed up; at top speed you see about 0.9 s ahead.
- **Fair by construction**: each gap is 26% to 76% of what one full jump reaches at that speed and height, and obstacles are at least 1.22 s apart.
- Three lives. A bump or a fall costs one and puts you on the next roof.
- Combo from smashing, close shaves and landing on pigeons, up to ×20, held for 3 s. When it ends the points stay.
- Tuna pulls fish in, catnip makes you unstoppable, the umbrella saves one fall.
- Three small missions at a time, paid in fish. Fish buy disguises, which change nothing else.
- Midnight, rain, fog, dawn, noon, golden hour, dusk: a new one every 250 m. Household bests hang in the sky at their distance.

## Bot
A planner that may only use single jumps, on 120 seeds of 3,000 m: never caught in 360 km.
| Player | Median | Best of 200 |
|---|---|---|
| Clumsy | 259 m, 40 s | 1,019 m |
| Average | 708 m, 93 s | 3,860 m |
| Good | 2,071 m, 230 s | 9,965 m |
