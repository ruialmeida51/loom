package com.eyther.lumbridge.games.tidyup.domain

import androidx.compose.runtime.getValue
import com.eyther.lumbridge.games.tidyup.domain.cupboard.CupboardFiller
import com.eyther.lumbridge.games.tidyup.domain.cupboard.after
import com.eyther.lumbridge.games.tidyup.domain.cupboard.bestMove
import com.eyther.lumbridge.games.tidyup.domain.model.CupboardDomain
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** A bot tidies, so a change to a number that makes a cupboard impossible fails here. */
class TidyBalanceTest {

    @Test
    fun everyCupboardCanBeTidiedAndTheyGetLongerSlowly() {
        val moves = listOf(1, 2, 3, 6, 14, 30).associateWith { number ->
            val cupboards = List(300) { seed -> tidied(number = number, seed = seed * 7) }
            assertTrue(cupboards.all(CupboardDomain::finished), "Cupboard $number got stuck")
            cupboards.sumOf(CupboardDomain::moves) / cupboards.size
        }

        println("Moves: $moves")
        assertTrue(moves.getValue(1) in 5..12, "The first took ${moves.getValue(1)}")
        assertTrue(moves.getValue(30) in 18..34, "The 30th took ${moves.getValue(30)}")
    }

    @Test
    fun noShelfIsTidyOrTooFullToStartWith() {
        for (seed in 0 until 600) {
            val cupboard = CupboardFiller(seed).fill(number = 1 + seed % 40)

            assertFalse(cupboard.shelves.indices.any(cupboard::isTidy), "Seed $seed")
            assertTrue(
                cupboard.shelves.all { it.things.size <= TidyTuning.MOST_ON_A_SHELF },
                "Seed $seed",
            )
        }
    }

    private fun tidied(number: Int, seed: Int): CupboardDomain {
        var cupboard = CupboardFiller(seed).fill(number)
        repeat(MOST_MOVES) {
            cupboard = cupboard.after(cupboard.bestMove() ?: return cupboard)
        }
        return cupboard
    }

    private companion object {
        const val MOST_MOVES = 200
    }
}
