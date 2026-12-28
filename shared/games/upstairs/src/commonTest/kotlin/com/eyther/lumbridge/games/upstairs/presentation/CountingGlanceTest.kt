package com.eyther.lumbridge.games.upstairs.presentation

import com.eyther.lumbridge.games.upstairs.domain.climb.here
import com.eyther.lumbridge.games.upstairs.domain.climbWith
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.RuleDomain
import com.eyther.lumbridge.games.upstairs.domain.number.WholeNumber
import com.eyther.lumbridge.games.upstairs.domain.playedFirst
import com.eyther.lumbridge.games.upstairs.domain.under
import com.eyther.lumbridge.games.upstairs.presentation.viewmodel.contracts.CountingBeat
import com.eyther.lumbridge.games.upstairs.presentation.viewmodel.contracts.CountingGlance
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CountingGlanceTest {

    private val pair = climbWith(plays = "8M 8P")

    @Test
    fun aHandThatComesToNothingHurtsNobody() {
        val counting = pair.under(RuleDomain.FIVE_CARDS_ONLY).counted()

        assertTrue(counting.isRefused)
        assertNull(counting.copy(beat = CountingBeat.TOTALLED).next())
    }

    // Teddy can end a stair with a hand that is worth nothing.
    @Test
    fun whoeverIsBeatenIsHitWhateverTheHandIsWorth() {
        val counting = pair.under(RuleDomain.FIVE_CARDS_ONLY).counted()
            .copy(beat = CountingBeat.TOTALLED, isBeaten = true)

        assertEquals(CountingBeat.FLYING, counting.next()?.beat)
    }

    @Test
    fun aHandIsWorthMoreOfTheRestThanOfTheWholeStair() {
        val counting = pair.counted().totalled()
        val later = pair.copy(score = pair.here.target / 2)

        val share = counting.shareOfStair(pair)
        assertEquals(share, counting.shareOfRest(pair), 0.01f)
        assertEquals(share + 0.5f, counting.shareOfStair(later), 0.01f)
        assertEquals(share * 2, counting.shareOfRest(later), 0.01f)
    }

    @Test
    fun theLastStepIsWorthTheScore() {
        val counting = pair.counted().totalled()

        assertEquals(counting.counted.score, counting.step?.worth)
        assertTrue(counting.counted.score > WholeNumber.Zero)
    }

    private fun ClimbDomain.counted() =
        CountingGlance(counted = playedFirst(2).second, isBeaten = false)
}
