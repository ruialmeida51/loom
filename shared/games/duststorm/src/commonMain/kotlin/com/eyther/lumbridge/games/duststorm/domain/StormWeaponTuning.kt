package com.eyther.lumbridge.games.duststorm.domain

import com.eyther.lumbridge.games.duststorm.domain.model.StormArmDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormWeaponDomain

/** What each weapon does at each level, and once it has evolved. */
internal object StormWeaponTuning {
    fun wait(weapon: StormWeaponDomain, arm: StormArmDomain): Float = when (weapon) {
        StormWeaponDomain.SPINES -> if (arm.evolved) 0.13f else 0.92f
        StormWeaponDomain.STEAM -> if (arm.evolved) 1.1f else 1.75f
        StormWeaponDomain.LIGHT -> 0.36f
        StormWeaponDomain.BROOM -> if (arm.level > 3) 1.15f else 1.45f
        StormWeaponDomain.DUCKS -> 0f
        StormWeaponDomain.MARBLES -> 2.3f
        StormWeaponDomain.TOAST -> 1.5f
    }

    fun harm(weapon: StormWeaponDomain, arm: StormArmDomain): Float {
        val level = arm.level
        return when (weapon) {
            StormWeaponDomain.SPINES -> if (arm.evolved) 24f else 9f + level * 3
            StormWeaponDomain.STEAM -> (13f + level * 5) * if (arm.evolved) 2.2f else 1f
            StormWeaponDomain.LIGHT ->
                3f + level * 2 + (if (level > 2) 3 else 0) + if (arm.evolved) 8 else 0
            StormWeaponDomain.BROOM -> (17f + level * 7) * if (arm.evolved) 2f else 1f
            StormWeaponDomain.DUCKS -> (10f + level * 4) * if (arm.evolved) 1.8f else 1f
            StormWeaponDomain.MARBLES ->
                (10f + level * 4 + if (level > 2) 4 else 0) * if (arm.evolved) 1.5f else 1f
            StormWeaponDomain.TOAST -> if (arm.evolved) 52f else 19f + level * 8
        }
    }

    /** How many at once, before what the hero and the mittens add. */
    fun count(weapon: StormWeaponDomain, arm: StormArmDomain): Int {
        val level = arm.level
        return when (weapon) {
            StormWeaponDomain.SPINES ->
                if (arm.evolved) 4 else 1 + steps(level, 2, 4)
            StormWeaponDomain.STEAM -> 1 + steps(level, 3, 5) + if (arm.evolved) 1 else 0
            StormWeaponDomain.LIGHT, StormWeaponDomain.BROOM -> 1
            StormWeaponDomain.DUCKS -> 2 + steps(level, 3, 5) + if (arm.evolved) 3 else 0
            StormWeaponDomain.MARBLES -> 1 + steps(level, 2, 4)
            StormWeaponDomain.TOAST -> if (arm.evolved) 8 else 1 + steps(level, 2, 4)
        }
    }

    /** How far it reaches, or how big it is. */
    fun reach(weapon: StormWeaponDomain, arm: StormArmDomain): Float {
        val level = arm.level
        return when (weapon) {
            StormWeaponDomain.SPINES -> 6f
            StormWeaponDomain.STEAM ->
                if (arm.evolved) 92f else 40f + steps(level, 2) * 8 + steps(level, 5) * 10
            StormWeaponDomain.LIGHT ->
                64f + steps(level, 2) * 10 + steps(level, 4) * 12 + if (arm.evolved) 10 else 0
            StormWeaponDomain.BROOM ->
                if (arm.evolved) 165f else 82f + steps(level, 2, 5) * 14
            StormWeaponDomain.DUCKS -> 72f + steps(level, 4) * 14
            StormWeaponDomain.MARBLES -> 9f
            StormWeaponDomain.TOAST -> if (arm.evolved) 15f else 14f
        }
    }

    /** How many a spine goes through. */
    fun pierces(arm: StormArmDomain): Int = when {
        arm.evolved -> 4
        arm.level > 4 -> 3
        arm.level > 2 -> 2
        else -> 1
    }

    // One more from each of these levels on.
    private fun steps(level: Int, vararg from: Int): Int = from.count { level >= it }
}
