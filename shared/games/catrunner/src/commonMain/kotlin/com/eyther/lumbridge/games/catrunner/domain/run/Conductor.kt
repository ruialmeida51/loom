package com.eyther.lumbridge.games.catrunner.domain.run

import com.eyther.lumbridge.games.catrunner.domain.PowerTuning
import com.eyther.lumbridge.games.catrunner.domain.RunTuning
import com.eyther.lumbridge.games.catrunner.domain.model.PlaceDomain
import com.eyther.lumbridge.games.common.domain.chance.Dice

/**
 * Picks what comes next, in the same order every time: something known, something new twice, a
 * rest, what the place is about twice, one more, and then the fishmonger.
 */
internal class Conductor(private val dice: Dice, private val place: PlaceDomain) {
    private val planned = ArrayDeque<RoofPlan>()
    private var nextPower = PowerTuning.FIRST
    private var part = 0

    // How many chases are behind it.
    var section = 0
        private set

    // Two chases at every level, so that there is time to get good at it.
    private val level: Int get() = (section + 1) / 2

    /** @param x where the next roof goes. */
    fun next(x: Float): RoofPlan {
        if (planned.isEmpty()) planned += phrase(x)
        return planned.removeFirst()
    }

    private fun phrase(x: Float): List<RoofPlan> {
        if (x >= nextPower && part < Part.entries.size) {
            nextPower = x + PowerTuning.APART
            return Phrases.power
        }
        if (part == Part.entries.size) {
            part = 0
            section++
        }
        return when (Part.entries[part++]) {
            Part.WARM_UP -> everyday(level - 1)
            Part.NEW -> twice(everyday(level))
            Part.REST -> dice.pick(Phrases.rests)
            Part.SPECIAL -> twice(special())
            Part.LAST -> everyday(level)
            Part.CHASE -> chase()
        }
    }

    private fun everyday(hardest: Int): List<RoofPlan> {
        val easier = if (dice.chance(RunTuning.EASIER_CHANCE)) hardest - 1 else hardest
        return dice.pick(Phrases.everyday[easier.coerceIn(Phrases.everyday.indices)])
    }

    // Once each in order, and after that any but the first.
    private fun special(): List<RoofPlan> {
        val all = Phrases.special.getValue(place)
        return if (section < all.size) all[section] else dice.pick(all.drop(1))
    }

    private fun chase(): List<RoofPlan> {
        val known = Phrases.chases.take(section + 2)
        return List(RunTuning.CHASES) { dice.pick(known) }.flatten()
    }

    // The first time is to see it and the second is to do it well.
    private fun twice(phrase: List<RoofPlan>): List<RoofPlan> = phrase + phrase

    private enum class Part { WARM_UP, NEW, REST, SPECIAL, LAST, CHASE }
}
