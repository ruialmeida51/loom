package com.eyther.lumbridge.games.upstairs.presentation.viewmodel.contracts

import com.eyther.lumbridge.games.upstairs.domain.climb.here
import com.eyther.lumbridge.games.upstairs.domain.model.CharmDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.CountSourceDomain
import com.eyther.lumbridge.games.upstairs.domain.model.CountStepDomain
import com.eyther.lumbridge.games.upstairs.domain.model.CountedHandDomain
import com.eyther.lumbridge.games.upstairs.domain.model.GainDomain
import com.eyther.lumbridge.games.upstairs.domain.number.WholeNumber

/**
 * A played hand while it is being counted on the screen. The climb itself is already past it.
 *
 * @param isBeaten whether the stair is done with it. Rarely, that takes less than the target.
 * @param pace how long everything takes, 1 being as long as it usually does.
 * @param landed how many of its cards lie on the table.
 * @param shown how many steps of [counted] have been seen.
 */
data class CountingGlance(
    val counted: CountedHandDomain,
    val isBeaten: Boolean,
    val pace: Float = 1f,
    val beat: CountingBeat = CountingBeat.LANDING,
    val landed: Int = 0,
    val shown: Int = 0,
) {
    val step: CountStepDomain? get() = counted.steps.getOrNull(shown - 1)

    // Something in the house said no, and it came to nothing.
    val isRefused: Boolean get() = counted.score == WholeNumber.Zero

    private val worth: WholeNumber
        get() = if (isTotalled) counted.score else step?.worth ?: WholeNumber.Zero

    val isTotalled: Boolean get() = beat >= CountingBeat.TOTALLED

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

    /** How much of the target of [climb] is reached if the hand ends now, with those before it. */
    fun shareOfStair(climb: ClimbDomain): Float =
        (climb.score + worth).partOf(climb.here.target)

    /** How much of what is still left of the target this hand takes. From 1 on, all of it. */
    fun shareOfRest(climb: ClimbDomain): Float = worth.partOf(climb.here.target - climb.score)

    /** What comes next, or null when all of it has been seen. */
    fun next(): CountingGlance? = when (beat) {
        CountingBeat.LANDING if landed < counted.cards.size -> copy(landed = landed + 1)
        CountingBeat.LANDING, CountingBeat.COUNTING -> if (shown < counted.steps.size) {
            copy(beat = CountingBeat.COUNTING, shown = shown + 1)
        } else {
            copy(beat = CountingBeat.HELD)
        }
        CountingBeat.HELD -> copy(beat = CountingBeat.TOTALLED)
        // A hand that comes to nothing hurts nobody, unless the stair is done with it all the same.
        CountingBeat.TOTALLED -> if (isRefused && !isBeaten) {
            null
        } else {
            copy(beat = CountingBeat.FLYING)
        }
        CountingBeat.FLYING -> copy(beat = CountingBeat.HIT)
        CountingBeat.HIT -> null
    }

    /** Skips to the score. */
    fun totalled(): CountingGlance = copy(
        beat = CountingBeat.TOTALLED,
        landed = counted.cards.size,
        shown = counted.steps.size,
    )
}
