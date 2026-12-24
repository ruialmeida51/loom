package com.eyther.lumbridge.games.nestguard.domain

import com.eyther.lumbridge.games.nestguard.domain.model.PowerDomain

/** What the player can do by hand. */
object PowerTuning {
    const val QUICKER_PER_RANK = 0.07f

    const val STEAM_DAMAGE = 55f

    // Steam keeps up with dust that gets tougher, up to this many times.
    const val STEAM_GROWS_TO = 6f
    const val SCARED_SECONDS = 3.2f
    const val SCARED_SPEED = 1.15f
    const val HONEY_SECONDS = 9f
    const val HONEY_SLOW = 0.35f

    // Whatever was touched by a power can be seen for a while.
    const val SHOWN_SECONDS = 4f

    fun readyAfter(power: PowerDomain): Float = when (power) {
        PowerDomain.STEAM -> 26f
        PowerDomain.SCARE -> 42f
        PowerDomain.HONEY -> 34f
    }

    fun radius(power: PowerDomain): Float = when (power) {
        PowerDomain.STEAM -> 60f
        PowerDomain.SCARE -> 72f
        PowerDomain.HONEY -> 52f
    }
}
