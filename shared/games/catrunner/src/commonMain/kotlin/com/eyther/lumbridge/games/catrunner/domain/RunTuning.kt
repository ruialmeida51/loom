package com.eyther.lumbridge.games.catrunner.domain

/**
 * How the cat moves, what it is worth and how much room it gets. Lengths are in points, [METRE]
 * to a metre, and times are in seconds. [PowerTuning] and [PlaceTuning] hold the rest of what
 * sets how hard The Cat Did It is, and `RunBalanceTest` runs with all of them.
 */
internal object RunTuning {
    // Shorter than any frame, so that no phone shows the same moment twice.
    const val STEP = 1f / 120
    const val METRE = 40f

    const val FIRST_SPEED = 215f
    const val TOP_SPEED = 330f
    const val SPEED_GROWS_OVER = 40_000f
    const val HURT_SPEED = 0.75f
    const val HURT_WEARS_OFF = 1f

    // Up fast, a moment of nothing at the top, and down a little faster than up.
    const val GRAVITY = 2_400f
    const val JUMP = 700f
    const val SECOND_JUMP = 600f
    const val HANGS_BELOW = 130f
    const val HANG_GRAVITY = 0.5f
    const val FALL_GRAVITY = 1.15f
    const val MOST_FALL = 820f

    // Letting go ends a jump early, so a tap is a small one.
    const val CUT_GRAVITY = 2.4f
    const val PIGEON_BOUNCE = 640f

    // Forgives a jump just after the edge, and one pressed just before landing.
    const val LATE_JUMP = 0.09f
    const val EARLY_JUMP = 0.13f
    const val EDGE_CATCH = 26f

    // What the way is written in: one letter of a phrase lasts this long at any speed.
    const val BEAT = 0.2f
    const val ROOF_STEP = 42f
    const val NARROWEST_GAP = 60f

    // A gap is never more than this part of what a full jump clears there.
    const val WIDEST_GAP = 0.84f

    // Two this close together take one jump.
    const val PAIR_BEATS = 1.5f

    const val CHASES = 3
    const val EASIER_CHANCE = 0.35f
    const val GOLDEN_CHANCE = 0.3f

    const val LIVES = 3
    const val SAFE_AFTER = 1.9f

    // After a fall it is carried on to the next roof, without stopping.
    const val CARRIED_ABOVE = 70f
    const val CARRY_PULL = 7f

    const val COMBO_HOLDS = 3f
    const val MOST_COMBO = 20
    const val CLOSE = 16f

    const val SMASH_POINTS = 5
    const val PIGEON_POINTS = 12
    const val CLOSE_POINTS = 10
    const val FISH_POINTS = 2
    const val GOLDEN_WORTH = 5
}
