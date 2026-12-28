# Quiet Colours (Everyone)
**Paintings come first** (user, 24 Dec: no simple kid pictures; landscapes, houses and rooms, 100 to 300 pieces, small enough to need zooming). `tools/paintings` paints them: a scene in `scenes.py`, cut into pieces by `pieces.py`, the dull ones joined until the count is right. The patterns are the last card, for when the pictures run out.
- A picture is 100 to 300 pieces and 20 to 26 colours, close shades on purpose. New ones go in `files/pictures` and `DrawnPicture.kt` (`BigPictures.kt` for the big ones, `HardestPictures.kt` for the hardest), which is in gallery order: keep pictures alike apart. An id is what someone's progress is saved under, so never give one a second meaning, and never cut a published picture again.
- **Big ones** (user, 27 Dec: many more pieces, closer shades): ten pictures of 600 to 950 pieces in 48 colours, first in the gallery under their own heading. They are in `towns.py` and `gardens.py`, painted flat like the others. Then `shades.py` splits every colour into two to four that are nearly the same, along the light for things and across the page for sky and water. Pieces may be 1.7 units from middle to edge instead of 2.3, which is about 15 dp at the closest zoom. A picture counts as big from 500 pieces (`GalleryDomain.BIG_FROM`).
- **The hardest** (user, 28 Dec: smaller pieces and closer shades late on): four pictures of 1,200 to 1,400 pieces in 64 colours, under their own heading after the big ones. They are in `thousands.py`, full of small things. Their shades are 4 apart in lightness instead of 5.5, and pieces may be 1.5 units from middle to edge. A picture counts as one of them from 1,100 pieces (`GalleryDomain.HARDEST_FROM`).
- Twenty-four smaller ones. The first twelve are in `scenes.py`, painted with soft noise and cut into the colours found in them. The next twelve (24 Dec: "Japan landscapes and buildings, flowers, rivers, just interesting and pretty pictures") are in `japan.py`, `rivers.py` and `flowers.py`, painted flat with `brushes.py` from a box of named colours, so what is painted is what is cut. Prefer that way for new ones.
- Anything narrower than 5 units (of 360) is lost in the cutting. Look at `…-pieces.png`, not only at the painting: watch for merged neighbours, slivers and accidental faces.
- The files are 65 to 430 kB each and are read once. A picture's piece map is kept as runs, about a tenth of a map of every point.
- A tap has to land on its piece, give or take 2.5 dp.

New: **never-ending patterns**. A number makes a picture, always the same one, so only the number and your progress are saved.
- Five kinds (bloom, tiles, scales, garden, buttons), 8 palettes of 10 colours, six shown at a time.
- Same format as the drawn pictures: a list of [colour number, path], back to front.
- 160 to 700 pieces to colour. Pieces too small for a finger are filled in already.
- Turning the page keeps anything you began.
- If the hit map stores piece numbers in colours, allow at least 1,000 pieces (the largest of 400 patterns had 961).
