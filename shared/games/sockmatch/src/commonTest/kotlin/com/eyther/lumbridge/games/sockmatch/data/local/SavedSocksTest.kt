package com.eyther.lumbridge.games.sockmatch.data.local

import com.eyther.lumbridge.games.sockmatch.data.local.mapper.toDomain
import com.eyther.lumbridge.games.sockmatch.data.local.mapper.toSaved
import com.eyther.lumbridge.games.sockmatch.domain.model.RareSockDomain
import com.eyther.lumbridge.games.sockmatch.domain.model.SockProgressDomain
import com.eyther.lumbridge.games.sockmatch.domain.wash.SockGame
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class SavedSocksTest {
    @Test
    fun aHalfDoneWashIsCarriedOnWithAllItsTricks() {
        for (number in listOf(2, 5, 8, 11, 12)) {
            val progress = halfDone(number)

            // What can be undone is not kept.
            val wash = progress.wash?.copy(hung = emptyList())
            assertEquals(progress.copy(wash = wash), progress.saved())
        }
    }

    @Test
    fun aShortLineFromBeforeThereWereAnyStartsAgain() {
        val saved = halfDone(number = 3).toSaved()

        assertNotNull(saved.toDomain().wash)
        assertNull(saved.copy(wash = saved.wash?.copy(edition = 1)).toDomain().wash)
    }

    @Test
    fun theSameOddSockNeverHidesInBothPiles() {
        for (seed in 1..40) {
            val game = SockGame(SockProgressDomain(nextWash = 5))
            game.onOpened(endless = false, fresh = true, seed = seed)
            val first = game.wash?.rare
            game.onOpened(endless = true, fresh = true, seed = seed + 1)
            val second = game.wash?.rare

            if (first != null && second != null) assertEquals(false, first == second)
        }
    }

    private fun halfDone(number: Int): SockProgressDomain {
        val start = SockProgressDomain(nextWash = number, rares = setOf(RareSockDomain.TUXEDO))
        val game = SockGame(start)
        game.onOpened(endless = false, fresh = true, seed = number)
        repeat(times = 2) {
            val wash = checkNotNull(game.wash)
            game.onTaken(wash.pile.first(wash::canTake).id)
        }
        return game.progress
    }

    private fun SockProgressDomain.saved(): SockProgressDomain = toSaved().toDomain()
}
