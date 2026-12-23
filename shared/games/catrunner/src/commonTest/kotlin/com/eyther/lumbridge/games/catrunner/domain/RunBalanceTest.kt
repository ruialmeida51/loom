package com.eyther.lumbridge.games.catrunner.domain

import com.eyther.lumbridge.games.catrunner.domain.run.RoofRun
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Bots run, so a change to a number that makes the roofs unfair fails here. */
class RunBalanceTest {

    // It never uses the jump in the air, so every roof can be crossed without it.
    @Test
    fun aCarefulCatIsNeverCaught() {
        val caught = List(CAREFUL_RUNS) { seed ->
            val run = RoofRun(seed * 131 + 7)
            val bot = CarefulBot(run)
            while (!run.over && run.counts.metres < CAREFUL_METRES) bot.step()
            RunTuning.LIVES - run.lives
        }

        println("Careful: caught ${caught.sum()} times in ${CAREFUL_RUNS * CAREFUL_METRES} m")
        assertEquals(0, caught.sum())
    }

    @Test
    fun peopleGetFurtherAsTheyGetBetter() {
        val clumsy = median(misses = 0.12f, late = 0.09f)
        val average = median(misses = 0.05f, late = 0.06f)
        val good = median(misses = 0.015f, late = 0.035f)

        println("Median metres: clumsy $clumsy, average $average, good $good")
        assertTrue(clumsy in 150..450, "Clumsy got $clumsy m")
        assertTrue(average in 450..1_200, "Average got $average m")
        assertTrue(good in 1_300..3_600, "Good got $good m")
    }

    private fun median(misses: Float, late: Float): Int = List(PEOPLE) { seed ->
        val run = RoofRun(seed * 77 + 5)
        val bot = PersonBot(run = run, seed = seed, misses = misses, late = late)
        while (!run.over && run.counts.metres < MOST_METRES) bot.step()
        run.counts.metres
    }.sorted()[PEOPLE / 2]

    private companion object {
        const val CAREFUL_RUNS = 40
        const val CAREFUL_METRES = 3_000
        const val PEOPLE = 200
        const val MOST_METRES = 12_000
    }
}
