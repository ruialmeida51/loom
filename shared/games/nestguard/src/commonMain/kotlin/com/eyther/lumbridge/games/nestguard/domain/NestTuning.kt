package com.eyther.lumbridge.games.nestguard.domain

/**
 * What every level has in common. The other numbers that set the difficulty are next door:
 * `HelperTuning`, `DustTuning`, `PowerTuning` and `WaveTuning`.
 */
object NestTuning {
    const val STEP_SECONDS = 1f / 60

    const val LIVES = 20
    const val LIVES_FOR_THREE_STARS = 18
    const val LIVES_FOR_TWO_STARS = 10
    const val MOST_STARS = 3

    // Selling gives back this part of everything a helper cost.
    const val SOLD_PART = 0.7f

    const val HIGHEST_LEVEL = 3

    // How long a wave has the path to itself, and what each second that is skipped pays.
    const val WAVE_SECONDS = 25f
    const val BUTTONS_PER_SECOND_EARLY = 1f

    // Every wave that comes in pays a little, and each one a little more.
    const val WAVE_BUTTONS = 30
    const val MORE_WAVE_BUTTONS = 9

    // Each rank of an upgrade costs one star more than the last.
    const val HIGHEST_RANK = 3
    const val JAR_BUTTONS = 15

    fun starsFor(rank: Int): Int = rank * (rank + 1) / 2

    fun stars(lives: Int): Int = when {
        lives >= LIVES_FOR_THREE_STARS -> 3
        lives >= LIVES_FOR_TWO_STARS -> 2
        else -> 1
    }
}
