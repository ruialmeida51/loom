package com.eyther.lumbridge.games.buttonbox.domain

import com.eyther.lumbridge.games.buttonbox.domain.model.BoxGoalDomain
import kotlin.math.roundToInt

/** Every number that sets how a drawer feels. The bot tests hold these to their promises. */
object BoxTuning {
    // Drawers come in fives: an easy one, two in the middle, a push, and a breather.
    const val CYCLE = 5

    const val DRAWERS_PER_KEEPSAKE = 3

    // Buttons to a jar in the bottomless box. Every jar brings a present.
    const val JAR = 120

    const val POINTS = 10
    const val MOST_MOTHS = 3
    const val PATCH_DRAWER = 3
    const val KNOT_DRAWER = 6
    const val MOTH_DRAWER = 9
    const val SHAPE_DRAWER = 4

    // From here on the push drawers use all six kinds, which makes matches rarer.
    private const val SIXTH_KIND_DRAWER = 14
    private const val SIXTH_KIND_JAR = 5
    private const val FEW_KINDS = 5
    private const val ALL_KINDS = 6
    private const val BREATHER = 0
    private const val PUSH = 4
    private const val LEAST_PAR = 6
    private const val EASY_SWAPS = 1.6f

    fun kinds(drawer: Int): Int =
        if (drawer >= SIXTH_KIND_DRAWER && drawer % CYCLE == PUSH) ALL_KINDS else FEW_KINDS

    /** Every fifth jar is a rest. */
    fun kindsAfter(jars: Int): Int =
        if (jars >= SIXTH_KIND_JAR && jars % CYCLE != BREATHER) ALL_KINDS else FEW_KINDS

    /** How much a drawer asks for, from 0 at the start to 1 a long way in. */
    fun weight(drawer: Int): Float {
        val far = drawer / (drawer + 30f)
        val place = when (drawer % CYCLE) {
            1 -> 0.6f
            BREATHER -> 0.5f
            PUSH -> 1f
            else -> 0.8f
        }
        return far * place
    }

    fun par(goals: List<BoxGoalDomain>, kinds: Int): Int {
        val swaps = goals.maxOf { goal ->
            when (goal) {
                is BoxGoalDomain.Collect -> goal.count * kinds / 9.5f
                is BoxGoalDomain.Unpick -> goal.count * 0.75f + 3
                is BoxGoalDomain.Untie -> goal.count * 0.7f + 3
                is BoxGoalDomain.CatchMoths -> goal.count * 2.4f + 1
            }
        }
        val together = 1 + (goals.size - 1) * 0.12f
        return (swaps * together).roundToInt().coerceAtLeast(LEAST_PAR)
    }

    /** One for finishing, however long it took. */
    fun spools(swaps: Int, par: Int): Int = when {
        swaps <= par -> 3
        swaps <= par * EASY_SWAPS -> 2
        else -> 1
    }
}
