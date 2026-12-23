package com.eyther.lumbridge.games.tidyup.presentation.board

import com.eyther.lumbridge.games.tidyup.domain.TidyTuning
import com.eyther.lumbridge.games.tidyup.domain.model.StoodThingDomain

private const val MIDDLE = 195f
private const val ROOM_ON_SHELF = 322f
private const val APART = 3f
private const val FIRST_FLOOR = 86f
private const val THREE_APART = 204f
private const val FOUR_APART = 157f
private const val BELOW_FLOOR = 14f

/** Where shelves are, and where everything on one stands. They crowd together to fit. */
internal class ShelfPlaces(private val shelves: Int) {
    val apart: Float = if (shelves == TidyTuning.FIRST_SHELVES) THREE_APART else FOUR_APART

    fun floor(shelf: Int): Float =
        FIRST_FLOOR + apart * (shelf + 1) - if (shelves == TidyTuning.FIRST_SHELVES) 0 else 4

    fun shelfAt(y: Float): Int = ((y - BELOW_FLOOR - FIRST_FLOOR) / apart).toInt()
        .coerceIn(0, shelves - 1)

    /** @param gap the place kept free for a thing [gapWidth] wide, or null. */
    fun across(
        things: List<StoodThingDomain>,
        gap: Int? = null,
        gapWidth: Float = 0f,
    ): List<Float> {
        val widths = things.map { it.width + APART }
        val free = if (gap == null) 0f else gapWidth + APART
        val squeeze = (ROOM_ON_SHELF / (widths.sum() + free)).coerceAtMost(1f)
        var x = MIDDLE - (widths.sum() + free) * squeeze / 2
        return widths.mapIndexed { index, width ->
            if (index == gap) x += free * squeeze
            val middle = x + width * squeeze / 2
            x += width * squeeze
            middle
        }
    }
}
