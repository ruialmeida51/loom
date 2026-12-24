package com.eyther.lumbridge.games.upstairs.presentation.viewmodel.contracts

import com.eyther.lumbridge.games.upstairs.domain.model.CharmDomain
import com.eyther.lumbridge.games.upstairs.domain.model.CountSourceDomain
import com.eyther.lumbridge.games.upstairs.domain.model.CountStepDomain
import com.eyther.lumbridge.games.upstairs.domain.model.GainDomain
import com.eyther.lumbridge.games.upstairs.domain.model.CountedHandDomain

/**
 * A played hand while it is being counted on the screen. The climb itself is already past it.
 *
 * @param shown how many steps of [counted] have been seen.
 * @param isTotalled points and multiplier have come together.
 */
data class CountingGlance(
    val counted: CountedHandDomain,
    val shown: Int = 0,
    val isTotalled: Boolean = false,
) {
    val step: CountStepDomain? get() = counted.steps.getOrNull(shown - 1)

    // The charm at work right now, and in the end every one that did something.
    val charmGains: Map<CharmDomain, GainDomain>
        get() {
            val steps = if (isTotalled) counted.steps else listOfNotNull(step)
            return steps.mapNotNull { step ->
                when (val source = step.source) {
                    is CountSourceDomain.Charm -> source.charm to step.gain
                    else -> null
                }
            }.toMap()
        }

    val isCounted: Boolean get() = shown == counted.steps.size
}
