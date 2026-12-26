# Quiet Colours (Everyone)
**Paintings come first** (user, 24 Dec: no simple kid pictures; landscapes, houses and rooms, 100 to 300 pieces, small enough to need zooming). `tools/paintings` paints them: a scene in `scenes.py`, cut into pieces by `pieces.py`, the dull ones joined until the count is right. The patterns are the last card, for when the pictures run out.
- A picture is 100 to 300 pieces and 20 to 26 colours, close shades on purpose. New ones go in `files/pictures` and `DrawnPicture.kt`, which is in gallery order: keep pictures alike apart. An id is what someone's progress is saved under, so never give one a second meaning, and never cut a published picture again.
- Twenty-four so far. The first twelve are in `scenes.py`, painted with soft noise and cut into the colours found in them. The next twelve (24 Dec: "Japan landscapes and buildings, flowers, rivers, just interesting and pretty pictures") are in `japan.py`, `rivers.py` and `flowers.py`, painted flat with `brushes.py` from a box of named colours, so what is painted is what is cut. Prefer that way for new ones.
- Anything narrower than 5 units (of 360) is lost in the cutting. Look at `…-pieces.png`, not only at the painting: watch for merged neighbours, slivers and accidental faces.
- The files are 65 to 190 kB each and are read once. A picture's piece map is kept as runs, about a tenth of a map of every point.
- A tap has to land on its piece, give or take 2.5 dp.

New: **never-ending patterns**. A number makes a picture, always the same one, so only the number and your progress are saved.
- Five kinds (bloom, tiles, scales, garden, buttons), 8 palettes of 10 colours, six shown at a time.
- Same format as the drawn pictures: a list of [colour number, path], back to front.
- 160 to 700 pieces to colour. Pieces too small for a finger are filled in already.
- Turning the page keeps anything you began.
- If the hit map stores piece numbers in colours, allow at least 1,000 pieces (the largest of 400 patterns had 961).
