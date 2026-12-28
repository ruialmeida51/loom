package com.eyther.lumbridge.games.upstairs.domain.model

import com.eyther.lumbridge.games.upstairs.domain.counting.worth
import com.eyther.lumbridge.games.upstairs.domain.number.WholeNumber

/**
 * One moment of a hand being counted.
 *
 * @param points what they are after it.
 * @param multiplier what it is after it, in hundredths.
 */
data class CountStepDomain(
    val source: CountSourceDomain,
    val gain: GainDomain,
    val points: WholeNumber,
    val multiplier: WholeNumber,
) {
    // If the hand ended here.
    val worth: WholeNumber get() = worth(points = points, multiplier = multiplier)
}
