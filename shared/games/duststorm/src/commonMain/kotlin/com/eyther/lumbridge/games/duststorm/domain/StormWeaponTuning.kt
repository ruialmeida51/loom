package com.eyther.lumbridge.games.duststorm.domain

import com.eyther.lumbridge.games.duststorm.domain.model.StormArmDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormWeaponDomain

/** What each weapon does at each level, and once it has evolved. */
internal object StormWeaponTuning {
    // Half of what the torch lights up, in radians.
    const val TORCH_WIDE = 0.5f

    fun wait(weapon: StormWeaponDomain, arm: StormArmDomain): Float = when (weapon) {
        StormWeaponDomain.SPINES -> if (arm.evolved) 0.13f else 0.92f
        StormWeaponDomain.STEAM -> if (arm.evolved) 1.1f else 1.75f
        StormWeaponDomain.LIGHT -> 0.36f
        StormWeaponDomain.BROOM -> if (arm.level > 3) 1.15f else 1.45f
        StormWeaponDomain.MARBLES -> 2.3f
        StormWeaponDomain.TOAST -> 1.5f
        StormWeaponDomain.FORKS -> if (arm.evolved) 0.12f else 0.85f
        StormWeaponDomain.HANGER -> if (arm.evolved) 1.2f else 1.7f
        StormWeaponDomain.PUDDLE -> 3.4f
        StormWeaponDomain.CUSHION -> if (arm.evolved) 5f else 11f - arm.level
        StormWeaponDomain.ALARM -> if (arm.evolved) 5.5f else 9.5f - arm.level * 0.5f
        StormWeaponDomain.TORCH -> 1.9f
        StormWeaponDomain.DUCKS, StormWeaponDomain.ROBOT -> 0f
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
            StormWeaponDomain.TOAST -> if (arm.evolved) 72f else 19f + level * 8
            StormWeaponDomain.FORKS -> if (arm.evolved) 26f else 9f + level * 3
            StormWeaponDomain.HANGER -> (11f + level * 5) * if (arm.evolved) 1.9f else 1f
            StormWeaponDomain.PUDDLE -> (7f + level * 3) * if (arm.evolved) 2f else 1f
            StormWeaponDomain.ROBOT -> (13f + level * 6) * if (arm.evolved) 1.8f else 1f
            StormWeaponDomain.CUSHION -> (26f + level * 14) * if (arm.evolved) 2.4f else 1f
            StormWeaponDomain.ALARM -> (30f + level * 18) * if (arm.evolved) 1.7f else 1f
            StormWeaponDomain.TORCH -> (9f + level * 5) * if (arm.evolved) 2.2f else 1f
        }
    }

    /** How many at once, before what the hero and the mittens add. */
    fun count(weapon: StormWeaponDomain, arm: StormArmDomain): Int {
        val level = arm.level
        return when (weapon) {
            StormWeaponDomain.SPINES ->
                if (arm.evolved) 4 else 1 + steps(level, 2, 4)
            StormWeaponDomain.STEAM -> 1 + steps(level, 3, 5) + if (arm.evolved) 1 else 0
            StormWeaponDomain.DUCKS -> 2 + steps(level, 3, 5) + if (arm.evolved) 3 else 0
            StormWeaponDomain.MARBLES -> 1 + steps(level, 2, 4)
            StormWeaponDomain.TOAST -> if (arm.evolved) 8 else 1 + steps(level, 2, 4)
            StormWeaponDomain.FORKS -> if (arm.evolved) 1 else 1 + steps(level, 2, 4)
            StormWeaponDomain.HANGER -> 1 + steps(level, 3, 5) + if (arm.evolved) 1 else 0
            StormWeaponDomain.PUDDLE -> 1 + steps(level, 3, 5) + if (arm.evolved) 1 else 0
            StormWeaponDomain.ROBOT -> 1 + steps(level, 4) + if (arm.evolved) 1 else 0
            StormWeaponDomain.CUSHION -> 1 + steps(level, 4) + if (arm.evolved) 1 else 0
            StormWeaponDomain.TORCH -> if (arm.evolved) 4 else 1
            StormWeaponDomain.LIGHT,
            StormWeaponDomain.BROOM,
            StormWeaponDomain.ALARM -> 1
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
            StormWeaponDomain.FORKS -> 7f
            StormWeaponDomain.HANGER -> if (arm.evolved) 23f else 16f
            StormWeaponDomain.PUDDLE ->
                if (arm.evolved) 62f else 36f + steps(level, 2, 4) * 7
            StormWeaponDomain.ROBOT -> 17f
            StormWeaponDomain.CUSHION -> 78f + steps(level, 3) * 14 + if (arm.evolved) 40 else 0
            StormWeaponDomain.ALARM -> 390f
            StormWeaponDomain.TORCH -> 128f + steps(level, 2, 4) * 18
        }
    }

    /** How many a spine or a fork goes through. */
    fun pierces(arm: StormArmDomain): Int = when {
        arm.evolved -> 4
        arm.level > 4 -> 3
        arm.level > 2 -> 2
        else -> 1
    }

    /** How long something stays where it is, or keeps somebody where they are. */
    fun stays(weapon: StormWeaponDomain, arm: StormArmDomain): Float = when (weapon) {
        StormWeaponDomain.MARBLES -> if (arm.level > 4) 4.6f else 3.2f
        StormWeaponDomain.PUDDLE -> 2.8f + arm.level * 0.25f
        StormWeaponDomain.TORCH -> 1.1f + arm.level * 0.2f
        StormWeaponDomain.ALARM -> if (arm.evolved) 1.6f else 0f
        StormWeaponDomain.SPINES,
        StormWeaponDomain.STEAM,
        StormWeaponDomain.LIGHT,
        StormWeaponDomain.BROOM,
        StormWeaponDomain.DUCKS,
        StormWeaponDomain.TOAST,
        StormWeaponDomain.FORKS,
        StormWeaponDomain.HANGER,
        StormWeaponDomain.ROBOT,
        StormWeaponDomain.CUSHION -> 0f
    }

    // One more from each of these levels on.
    private fun steps(level: Int, vararg from: Int): Int = from.count { level >= it }
}
