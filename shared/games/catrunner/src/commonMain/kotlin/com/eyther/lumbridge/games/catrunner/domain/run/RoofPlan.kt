package com.eyther.lumbridge.games.catrunner.domain.run

import com.eyther.lumbridge.games.catrunner.domain.model.RoofKindDomain

/**
 * One roof as it is written in a phrase.
 *
 * @param gap how many beats of nothing there are before it.
 * @param step how many steps higher it is than the roof before it. Negative is lower.
 * @param marks what is on it, a letter for each beat. See [Phrases].
 * @param chased the fishmonger throws things on to it.
 */
internal data class RoofPlan(
    val gap: Int,
    val step: Int,
    val marks: String,
    val chased: Boolean = false,
) {
    val kind: RoofKindDomain
        get() = when {
            Phrases.AWNING in marks -> RoofKindDomain.AWNING
            Phrases.LIFT in marks -> RoofKindDomain.LIFT
            Phrases.ICE in marks -> RoofKindDomain.ICE
            else -> RoofKindDomain.ROOF
        }
}
