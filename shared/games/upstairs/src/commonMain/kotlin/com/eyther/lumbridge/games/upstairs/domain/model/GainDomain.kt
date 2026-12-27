package com.eyther.lumbridge.games.upstairs.domain.model


internal const val WHOLE = 100

/**
 * What a card or a charm adds to a hand.
 *
 * @param times what the multiplier is multiplied by, in hundredths, so 150 is one and a half.
 */
data class GainDomain(
    val points: Int = 0,
    val multiplier: Int = 0,
    val times: Int = WHOLE,
    val buttons: Int = 0,
) {
    val isNothing: Boolean get() = this == Nothing

    /** As if it happened [count] times over, with the part above one of [times] adding up. */
    fun many(count: Int): GainDomain = GainDomain(
        points = points * count,
        multiplier = multiplier * count,
        times = WHOLE + (times - WHOLE) * count,
        buttons = buttons * count,
    )

    private companion object {
        val Nothing = GainDomain()
    }
}
