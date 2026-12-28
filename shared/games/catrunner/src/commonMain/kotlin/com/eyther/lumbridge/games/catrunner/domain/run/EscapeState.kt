package com.eyther.lumbridge.games.catrunner.domain.run

import com.eyther.lumbridge.games.catrunner.domain.model.PowerDomain
import com.eyther.lumbridge.games.catrunner.domain.model.level.EscapeNewsDomain
import com.eyther.lumbridge.games.catrunner.domain.model.level.LevelDomain
import com.eyther.lumbridge.games.catrunner.domain.model.level.RunPhaseDomain
import com.eyther.lumbridge.games.catrunner.domain.model.level.StandDomain

/**
 * Everything in a level that changes. The parts of the run share it.
 *
 * @param pause how much longer everything stands still, so that a hit is felt.
 * @param gone indexes of the things that were taken or broken.
 * @param broken planks a slam went through.
 * @param lantern the last one that was reached, from 0. Before the first it is -1.
 */
internal class EscapeState(val level: LevelDomain, val gear: EscapeGear) {
    var phase = RunPhaseDomain.READY
    var phaseSeconds = 0f
    var seconds = 0f
    var pause = 0f
    var cat = EscapingCat(x = 0f, height = level.heightAt(0f))
    var chaser = Chaser.asleep()
    var fish = 0
    var tries = 1
    var lantern = -1
    var caught = false
    var clean = true
    val gone = mutableSetOf<Int>()
    val secrets = mutableSetOf<Int>()
    val broken = mutableSetOf<StandDomain>()
    val news = mutableListOf<EscapeNewsDomain>()

    fun goTo(phase: RunPhaseDomain) {
        this.phase = phase
        phaseSeconds = 0f
    }

    fun lose(news: EscapeNewsDomain) {
        goTo(RunPhaseDomain.LOST)
        clean = false
        caught = news == EscapeNewsDomain.Caught
        pause = LOST_PAUSE
        this.news += news
    }

    fun refillDashes() {
        cat.dashes = if (cat.power == PowerDomain.SPRINGS) SPRING_DASHES else 1
    }

    fun houseUnder(x: Float): StandDomain? = level.houses.firstOrNull { house ->
        x + FEET > house.x && x - FEET < house.end
    }

    /** The lower of the house the cat is over and the one before it. */
    fun lowestNear(x: Float): Float {
        val next = level.houses.indexOfFirst { it.end > x }
        val heights = listOfNotNull(level.houses.getOrNull(next), level.houses.getOrNull(next - 1))
        return heights.minOfOrNull(StandDomain::height) ?: 0f
    }

    /** A second one that goes its own way from here. */
    fun copy(): EscapeState {
        val from = this
        return EscapeState(level = level, gear = gear).apply {
            phase = from.phase
            phaseSeconds = from.phaseSeconds
            seconds = from.seconds
            pause = from.pause
            cat = from.cat.copy()
            chaser = from.chaser.copy()
            fish = from.fish
            tries = from.tries
            lantern = from.lantern
            caught = from.caught
            clean = from.clean
            gone += from.gone
            secrets += from.secrets
            broken += from.broken
        }
    }

    private companion object {
        const val FEET = 8f
        const val LOST_PAUSE = 0.12f
        const val SPRING_DASHES = 2
    }
}

internal fun LevelDomain.heightAt(x: Float): Float =
    houses.firstOrNull { it.isUnder(x) }?.height ?: 0f
