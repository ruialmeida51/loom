# Quiet Colours (Everyone)
**Paintings come first** (user, 24 Dec: no simple kid pictures; landscapes, houses and rooms, 100 to 300 pieces, small enough to need zooming). `tools/paintings` paints them: a scene in `scenes.py`, cut into pieces by `pieces.py`, the dull ones joined until the count is right. The patterns are the last card, for when the pictures run out.
- A picture is 100 to 300 pieces and 20 to 26 colours, close shades on purpose. New ones go in `scenes.py`, `files/pictures` and `DrawnPicture.kt`.
- A tap has to land on its piece, give or take 2.5 dp.

New: **never-ending patterns**. A number makes a picture, always the same one, so only the number and your progress are saved.
- Five kinds (bloom, tiles, scales, garden, buttons), 8 palettes of 10 colours, six shown at a time.
- Same format as the drawn pictures: a list of [colour number, path], back to front.
- 160 to 700 pieces to colour. Pieces too small for a finger are filled in already.
- Turning the page keeps anything you began.
- If the hit map stores piece numbers in colours, allow at least 1,000 pieces (the largest of 400 patterns had 961).
