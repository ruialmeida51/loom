package com.eyther.lumbridge.games.catrunner.domain.run

import com.eyther.lumbridge.games.catrunner.domain.model.PowerDomain
import com.eyther.lumbridge.games.catrunner.domain.model.PowerLeftDomain
import com.eyther.lumbridge.games.catrunner.domain.model.RunGearDomain

/** The powers at work in one run, and how long each has left. */
internal class PowersLeft(private val gear: RunGearDomain) {
    private val left = mutableMapOf<PowerDomain, Float>()

    val all: List<PowerLeftDomain>
        get() = left.map { (power, seconds) ->
            PowerLeftDomain(power = power, left = seconds, lasts = gear.lasts(power))
        }

    fun has(power: PowerDomain): Boolean = power in left

    /** From the beginning again when it was still at work. */
    fun start(power: PowerDomain) {
        left[power] = gear.lasts(power)
    }

    fun stop(power: PowerDomain) {
        left -= power
    }

    fun wearOff(seconds: Float) {
        if (left.isEmpty()) return
        for (power in PowerDomain.entries) {
            val before = left[power] ?: continue
            if (before > seconds) left[power] = before - seconds else left -= power
        }
    }
}
