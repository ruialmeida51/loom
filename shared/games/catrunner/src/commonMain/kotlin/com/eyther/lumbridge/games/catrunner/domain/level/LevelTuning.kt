package com.eyther.lumbridge.games.catrunner.domain.level

import com.eyther.lumbridge.games.catrunner.domain.model.PlaceDomain
import kotlin.math.exp

/** What sets how fast a level is, where it is and what it asks for. */
internal object LevelTuning {
    // Seconds to one letter of a piece.
    const val BEAT = 0.2f

    private const val LEVELS_TO_A_PLACE = 3
    const val FISH_IN_A_POT = 3

    // From here on a level has a second idea in it, and a third stretch of chase.
    const val SECOND_IDEA_FROM = 6
    const val LONG_CHASE_FROM = 9
    const val LEVELS_TO_A_CHASE = 3

    // One row of a piece. A tap climbs one, a longer press two, an awning three, and a slam on
    // one five.
    const val ROW = 36f
    const val STEP = 24f

    private const val SLOWEST = 118f
    private const val FASTER = 38f
    private const val GETS_FAST_OVER = 12f

    private const val LEVELS_TO_A_TIER = 3
    private const val LEVELS_TO_HARDER_IDEAS = 6

    /** Quicker with every level, and less and less so. */
    fun speedOf(level: Int): Float =
        SLOWEST + FASTER * (1 - exp(-(level - 1) / GETS_FAST_OVER))

    fun placeOf(level: Int): PlaceDomain {
        val places = PlaceDomain.entries
        return places[(level - 1) / LEVELS_TO_A_PLACE % places.size]
    }

    fun tierOf(level: Int): Int =
        ((level - 1) / LEVELS_TO_A_TIER).coerceAtMost(KnownPieces.tiers.lastIndex)

    /** How far into an idea a level starts. */
    fun ideaFrom(level: Int): Int = ((level - 2) / LEVELS_TO_HARDER_IDEAS).coerceAtMost(2)
}
