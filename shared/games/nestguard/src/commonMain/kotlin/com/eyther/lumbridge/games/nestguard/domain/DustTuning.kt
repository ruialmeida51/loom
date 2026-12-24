package com.eyther.lumbridge.games.nestguard.domain

import com.eyther.lumbridge.games.nestguard.domain.battle.DustStats
import com.eyther.lumbridge.games.nestguard.domain.model.DustDomain
import com.eyther.lumbridge.games.nestguard.domain.model.TouchDomain

/** How tough each kind of dust is, and what its trick does. */
object DustTuning {
    const val CRUMBS_IN_A_BUNDLE = 4

    // Nurse Lint patches up this part of everyone close to her.
    const val NURSE_EVERY = 2.2f
    const val NURSE_PART = 0.1f
    const val NURSE_REACH = 62f

    // How much quicker dust gets once it has been about for too long.
    const val PATIENCE_SECONDS = 80f
    const val HURRY_PER_SECOND = 0.03f

    // Bosses mind slowing, pushing and fright less than the rest.
    const val BOSS_MINDS = 0.35f

    // Big Bun drops crumbs each time this part of him is gone.
    const val SHED_PART = 0.2f
    const val SHED_CRUMBS = 6

    // The Left Sock dashes, and nothing slows it down while it does.
    const val DASH_EVERY = 7f
    const val DASH_SECONDS = 1.6f
    const val DASH_SPEED = 3.2f

    // The Duke yawns, and whoever stands closest nods off.
    const val YAWN_EVERY = 8f
    const val YAWN_REACH = 170f
    const val YAWN_HELPERS = 2
    const val SLEEP_SECONDS = 6f

    fun stats(dust: DustDomain): DustStats = when (dust) {
        DustDomain.BUNNY -> DustStats(health = 32f, speed = 44f, reward = 7)
        DustDomain.CRUMB -> DustStats(health = 12f, speed = 54f, reward = 3, size = 8f)
        DustDomain.SOCK -> DustStats(health = 26f, speed = 84f, reward = 7)
        DustDomain.BUNDLE -> DustStats(health = 95f, speed = 34f, reward = 10, size = 16f)
        DustDomain.CLUMP -> DustStats(health = 80f, speed = 35f, reward = 14)
        DustDomain.MOTH -> DustStats(health = 38f, speed = 50f, reward = 9)
        DustDomain.NURSE -> DustStats(health = 85f, speed = 40f, reward = 15)
        DustDomain.SNEAK -> DustStats(health = 52f, speed = 48f, reward = 11)
        DustDomain.BIG_BUN -> boss(health = 1_000f, speed = 25f)
        DustDomain.LEFT_SOCK -> boss(health = 900f, speed = 24f)
        DustDomain.DUKE -> boss(health = 1_900f, speed = 23f)
    }

    /** How much of a hit gets through armour. */
    fun throughArmour(touch: TouchDomain): Float = when (touch) {
        TouchDomain.PRICK -> 0.28f
        TouchDomain.HEAT -> 0.75f
        TouchDomain.LIGHT -> 1f
    }

    private fun boss(health: Float, speed: Float) =
        DustStats(health = health, speed = speed, reward = 100, size = 30f, lives = 10, bite = 70f)
}
