# Little Nest Guard (Everyone)
Story and rooms as before. New: **the stairs behind the wardrobe**, open once the Duke is asleep.
- Rules in `prototypes/nest_sim.js`: LANDINGS, `up`, `climb`, `rush`, `won`, `lost`.
- One floor is one wave. Boss every 10th floor. Six layouts: the three rooms and their mirror images, changing every 5 floors.
- Each ten floors has one odd rule (coats, wet landing, too many lamps, heavy, bedroom, crowd, echo), then they go round again.
- Losing costs one floor, never below the start of that ten. A helper every 3 floors, kept for the climb. Best floor is the score.
- About every 20 s the Duke snores: dust slides back, then a little forward.
- Dust life × `0.5 × 1.165^floor` on top of the end-of-story level. Speed + 1.2% a floor, and + 5% a second after 32 s on one floor, which stops stand-offs.

## Bot
Best floor every 10 minutes: 8, 9, 19, 29, 38, 39, 43, 58, 76. Checking once a minute: 39 after 90 minutes. Before the "impatient dust" rule, floors took up to 5 minutes. Bosses were then made 25% weaker.
Story still ends in 24 to 39 minutes.
Watch: the random hits here are not seeded.
