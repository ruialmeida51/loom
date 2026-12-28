package com.eyther.lumbridge.games.buttonbox.domain

/**
 * The numbers every drawer shares. What a single one asks for is with its drawing in `BoxIdeas`.
 * The bot tests hold both to their promises.
 */
object BoxTuning {
    // One in so many jars is a rest.
    const val CYCLE = 5

    const val DRAWERS_PER_KEEPSAKE = 3

    // Buttons to a jar in the bottomless box. Every jar brings a present.
    const val JAR = 120

    const val POINTS = 10
    const val MOST_MOTHS = 3
    const val MOST_KEYS = 2
    const val MOST_BOSS_KNOTS = 6
    const val MOST_OF_A_KIND = 60

    private const val SIXTH_KIND_JAR = 5
    private const val FEW_KINDS = 5
    private const val ALL_KINDS = 6
    private const val BREATHER = 0
    private const val EASY_SWAPS = 1.6f

    /** Every fifth jar is a rest. */
    fun kindsAfter(jars: Int): Int =
        if (jars >= SIXTH_KIND_JAR && jars % CYCLE != BREATHER) ALL_KINDS else FEW_KINDS

    /** Every third drawer has only so many swaps, and those are the ones with a keepsake. */
    fun isLimited(drawer: Int): Boolean = drawer % DRAWERS_PER_KEEPSAKE == 0

    /** One for finishing, however long it took. */
    fun spools(swaps: Int, par: Int): Int = when {
        swaps <= par -> 3
        swaps <= par * EASY_SWAPS -> 2
        else -> 1
    }
}
