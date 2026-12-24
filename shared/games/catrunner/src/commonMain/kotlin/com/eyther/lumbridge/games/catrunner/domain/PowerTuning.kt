package com.eyther.lumbridge.games.catrunner.domain

import com.eyther.lumbridge.games.catrunner.domain.model.PowerDomain

/** How often a power turns up, how long it lasts and how strong it is. */
internal object PowerTuning {
    // The first is there within ten seconds, and never two at once.
    const val FIRST = 1_900f
    const val APART = 3_600f
    const val VARY = 2_600f

    // Seconds around one in which there is nothing it could hide.
    const val ROOM = 0.7f

    const val MAGNET_REACH = 250f
    const val MAGNET_PULL = 900f
    const val DASH_REACH = 120f
    const val DASH_SPEED = 1.75f
    const val SPRING_JUMPS = 2

    // A dash only ends where there is this much roof left, and nothing hurts right after it.
    const val DASH_NEEDS = 0.55f
    const val SAFE_AFTER_DASH = 0.9f

    const val HEAD_START_METRES = 40
    const val HEAD_START_SPEED = 3f

    fun lasts(power: PowerDomain, level: Int): Float = when (power) {
        PowerDomain.MAGNET -> 7f + level * 1.5f
        PowerDomain.SHIELD -> 10f + level * 3f
        PowerDomain.SPRINGS -> 8f + level * 1.5f
        PowerDomain.DASH -> 3f + level * 0.6f
    }
}
