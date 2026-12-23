package com.eyther.lumbridge.games.catrunner.domain

/**
 * Every number that sets how hard The Cat Did It is. Lengths are in points, [METRE] to a metre,
 * and times are in seconds. `RunBalanceTest` runs with them.
 */
internal object RunTuning {
    const val STEP = 1f / 60
    const val METRE = 40f

    const val FIRST_SPEED = 225f
    const val TOP_SPEED = 430f
    const val SPEED_GROWS_OVER = 26_000f
    const val CATNIP_SPEED = 1.35f
    const val HURT_SPEED = 0.7f
    const val HURT_WEARS_OFF = 1.25f

    const val GRAVITY = 2_100f
    const val MOST_FALL = 900f
    const val JUMP = 620f
    const val SECOND_JUMP = 540f
    const val PIGEON_BOUNCE = 533f

    // Held down, a jump falls slower for this long and so goes higher.
    const val HOLD = 0.26f
    const val SECOND_HOLD = 0.13f
    const val HELD_GRAVITY = 0.45f

    // Forgives a jump just after the edge, and one pressed just before landing.
    const val LATE_JUMP = 0.09f
    const val EARLY_JUMP = 0.12f
    const val EDGE_CATCH = 30f

    // A gap is a part of what a full jump clears there, so none of them is impossible.
    const val NARROWEST_GAP = 46f
    const val GAP_FROM = 0.26f
    const val GAP_VARIES = 0.16f
    const val GAP_VARIES_LATER = 0.34f
    const val HARDEST_FROM = 16_000f
    const val APART = 1.22f
    const val ROOM_TO_LAND = 0.62f
    const val ROOM_TO_LEAVE = 0.58f

    const val LIVES = 3
    const val SAFE_AFTER = 1.9f
    const val COMBO_HOLDS = 3f
    const val MOST_COMBO = 20
    const val CLOSE = 16f

    const val SMASH_POINTS = 5
    const val PIGEON_POINTS = 12
    const val CLOSE_POINTS = 10
    const val FISH_POINTS = 2

    const val TUNA_LASTS = 9f
    const val CATNIP_LASTS = 5f
    const val FIRST_POWER = 6_000f
    const val POWERS_APART = 7_000f
    const val POWERS_VARY = 5_000f
}
