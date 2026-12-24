package com.eyther.lumbridge.games.upstairs.presentation.board

// The part of a card that is not under the next one has to be this wide for a thumb.
private const val THUMB = 44f
private const val GAP = 5f
private const val TURN = 2.1f
private const val ARC = 1.5f

// How high a picked card comes up.
internal const val LIFT = 22f

/**
 * Lays [count] cards out over [width]: in one fan when a thumb fits on every card, and in two rows
 * on a narrow phone.
 */
internal class HandFan(count: Int, width: Float, cardWidth: Float, cardHeight: Float) {
    val places: List<FanPlace>
    val height: Float

    init {
        val step = stepOf(count = count, width = width, cardWidth = cardWidth)
        if (step >= THUMB) {
            val left = (width - cardWidth - step * (count - 1)) / 2
            places = List(count) { index ->
                val aside = index - (count - 1) / 2f
                FanPlace(
                    x = left + step * index,
                    y = LIFT + aside * aside * ARC,
                    turn = aside * TURN,
                )
            }
        } else {
            val first = (count + 1) / 2
            places = row(count = first, width = width, cardWidth = cardWidth, y = LIFT) +
                row(
                    count = count - first,
                    width = width,
                    cardWidth = cardWidth,
                    y = LIFT + THUMB + GAP,
                )
        }
        height = (places.maxOfOrNull { it.y } ?: LIFT) + cardHeight + GAP
    }

    private fun row(count: Int, width: Float, cardWidth: Float, y: Float): List<FanPlace> {
        val step = stepOf(count = count, width = width, cardWidth = cardWidth)
        val left = (width - cardWidth - step * (count - 1)) / 2
        return List(count) { index -> FanPlace(x = left + step * index, y = y, turn = 0f) }
    }

    private fun stepOf(count: Int, width: Float, cardWidth: Float): Float {
        if (count < 2) return cardWidth
        return ((width - cardWidth) / (count - 1)).coerceAtMost(cardWidth + GAP)
    }
}
