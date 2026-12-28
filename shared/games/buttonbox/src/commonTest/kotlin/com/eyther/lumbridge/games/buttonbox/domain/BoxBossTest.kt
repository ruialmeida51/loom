package com.eyther.lumbridge.games.buttonbox.domain

import com.eyther.lumbridge.games.buttonbox.domain.model.BoxGoalDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxPieceDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxRoundDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxWrapDomain
import com.eyther.lumbridge.games.buttonbox.domain.play.BoxDrawers
import com.eyther.lumbridge.games.buttonbox.domain.play.boss
import com.eyther.lumbridge.games.buttonbox.domain.play.wraps
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

private const val KNOT_DRAWER = 8
private const val QUEEN_DRAWER = 16

class BoxBossTest {
    @Test
    fun aBossIsWholeUntilItIsBeatenAndThenLeaves() {
        for (number in listOf(KNOT_DRAWER, QUEEN_DRAWER)) {
            var round = BoxDrawers.open(number = number, luck = 1)
            while (!round.finished) {
                round = BoxBot.play(round, careful = true, swaps = round.swaps + 1)
                val beaten = round.bossHitsLeft == 0
                if (beaten) assertNull(round.board.boss) else assertWhole(round)
            }
        }
    }

    @Test
    fun theGiantKnotStaysAndTiesUpButtons() {
        val opened = BoxDrawers.open(number = KNOT_DRAWER, luck = 1)

        val next = BoxBot.play(opened, careful = false, swaps = 3)

        assertEquals(opened.bossPlaces, next.bossPlaces)
        assertTrue(next.board.wraps(BoxWrapDomain.KNOT) > 0)
    }

    @Test
    fun theMothQueenIsSomewhereElseAfterAMove() {
        val opened = BoxDrawers.open(number = QUEEN_DRAWER, luck = 1)

        val next = BoxBot.play(opened, careful = false, swaps = 1)

        assertNotEquals(opened.bossPlaces, next.bossPlaces)
    }

    private fun assertWhole(round: BoxRoundDomain) {
        val boss = checkNotNull(round.board.boss)
        val places = round.bossPlaces
        val corner = checkNotNull(places.minByOrNull { it.row * boss.size + it.column })
        assertEquals(boss.size * boss.size, places.size)
        assertTrue(places.all { it.column - corner.column in 0 until boss.size })
        assertTrue(places.all { it.row - corner.row in 0 until boss.size })
        val parts = places.map { cell -> (round.board[cell] as BoxPieceDomain.Boss).part }
        assertEquals(parts.indices.toList(), parts)
    }

    private val BoxRoundDomain.bossPlaces get() = board.shape.cells.filter(board::isBoss)

    private val BoxRoundDomain.bossHitsLeft: Int
        get() = left[checkNotNull(drawer).goals.indexOfFirst { it is BoxGoalDomain.Beat }]
}
