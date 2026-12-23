package com.eyther.lumbridge.games.quietcolours.domain.pattern

import com.eyther.lumbridge.games.quietcolours.domain.model.PieceDomain

/** One kind of pattern. The same [Dice] always make the same pieces. */
internal fun interface PatternMaker {
    fun make(dice: Dice): List<PieceDomain>
}

internal const val GROUND = 1
internal const val DARK = 2
internal const val LIGHT = 3
internal const val FIRST_BRIGHT = 4
internal const val LAST_COLOUR = 10

/** The whole sheet in the ground colour, for a pattern to sit on. */
internal fun groundPiece(): PieceDomain =
    PieceDomain(
        colour = GROUND,
        outline = Outlines.rectangle(x = 0.0, y = 0.0, width = 360.0, height = 640.0),
    )

/** Dice for one repeated part of a pattern, so every copy of that part comes out alike. */
internal fun Dice.forPart(part: Int): Dice = Dice(seed * 31 + part)
