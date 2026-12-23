package com.eyther.lumbridge.games.tidyup.domain

import com.eyther.lumbridge.games.tidyup.data.local.mapper.toDomain
import com.eyther.lumbridge.games.tidyup.data.local.mapper.toSaved
import com.eyther.lumbridge.games.tidyup.domain.cupboard.CupboardFiller
import com.eyther.lumbridge.games.tidyup.domain.cupboard.TidyGame
import com.eyther.lumbridge.games.tidyup.domain.model.ShelfDomain
import com.eyther.lumbridge.games.tidyup.domain.model.StoodThingDomain
import com.eyther.lumbridge.games.tidyup.domain.model.TidyMoveDomain
import com.eyther.lumbridge.games.tidyup.domain.model.TidyProgressDomain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class TidyGameTest {

    @Test
    fun eitherWayRoundIsTidy() {
        val cupboard = CupboardFiller(seed = 3).fill(number = 1)
        val index = cupboard.shelves.indexOfFirst { !it.idea.isTurned }
        val things = cupboard.shelves.flatMap(ShelfDomain::things)
            .filter { it.home == index }
            .sortedBy(StoodThingDomain::rank)

        for (order in listOf(things, things.reversed())) {
            val shelves = cupboard.shelves.mapIndexed { place, shelf ->
                if (place == index) shelf.copy(things = order) else shelf
            }
            assertTrue(cupboard.copy(shelves = shelves).isTidy(index))
        }
    }

    @Test
    fun aBadMoveDoesNotBreakTheChain() {
        val game = TidyGame(TidyProgressDomain())
        game.onOpened(wall = false, seed = 5)
        game.onAskedBram()
        val chain = game.cupboard?.chain
        val current = checkNotNull(game.cupboard)
        val moved = current.shelves.first { !it.idea.isTurned }.things.last()
        val elsewhere = (moved.home + 1) % current.shelves.size

        game.onMove(TidyMoveDomain.Stand(thing = moved.id, shelf = elsewhere, place = 0))

        assertEquals(chain, game.cupboard?.chain)
    }

    @Test
    fun finishingOpensTheNextAndKeepsWhatWasHidden() {
        val game = TidyGame(TidyProgressDomain())
        game.onOpened(wall = false, seed = 5)
        val hidden = checkNotNull(game.cupboard).hidden
        assertFalse(game.onFindTaken())
        // Twice, so it stands where it did.
        repeat(2) { game.onMove(TidyMoveDomain.Turn(hidden.behind)) }
        repeat(60) { game.onAskedBram() }

        assertTrue(checkNotNull(game.cupboard).finished)
        assertEquals(2, game.progress.nextCupboard)
        assertEquals(null, game.progress.cupboard)
    }

    @Test
    fun theLongWallCountsOnAndKeepsItsPlace() {
        val game = TidyGame(TidyProgressDomain(nextCupboard = 4))

        repeat(3) { round ->
            game.onOpened(wall = true, seed = round)
            repeat(60) { game.onAskedBram() }
        }
        game.onOpened(wall = true, seed = 9)

        assertEquals(3, game.progress.wallLength)
        assertEquals(4, game.progress.nextCupboard)
        assertEquals(game.cupboard, game.progress.wallCupboard)
    }

    @Test
    fun aHalfTidiedCupboardIsTheSameAfterASave() {
        val game = TidyGame(TidyProgressDomain())
        game.onOpened(wall = false, seed = 11)
        game.onAskedBram()

        assertEquals(game.progress, game.progress.toSaved().toDomain())
    }
}
