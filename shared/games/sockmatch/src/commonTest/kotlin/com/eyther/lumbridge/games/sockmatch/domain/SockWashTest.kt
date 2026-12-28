package com.eyther.lumbridge.games.sockmatch.domain

import com.eyther.lumbridge.games.sockmatch.domain.model.RareSockDomain
import com.eyther.lumbridge.games.sockmatch.domain.model.SockDomain
import com.eyther.lumbridge.games.sockmatch.domain.model.SockHelperDomain
import com.eyther.lumbridge.games.sockmatch.domain.model.SockKindDomain
import com.eyther.lumbridge.games.sockmatch.domain.model.SockNewsDomain
import com.eyther.lumbridge.games.sockmatch.domain.model.SockProgressDomain
import com.eyther.lumbridge.games.sockmatch.domain.model.WashDomain
import com.eyther.lumbridge.games.sockmatch.domain.wash.SockGame
import com.eyther.lumbridge.games.sockmatch.domain.wash.SockWash
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SockWashTest {

    @Test
    fun aCoveredSockStaysWhereItIs() {
        val wash = SockWash(
            wash(pile = listOf(sock(id = 1, layer = 0), sock(id = 2, layer = 1))),
        )

        assertFalse(wash.onTaken(1))
        assertTrue(wash.onTaken(2))
        assertTrue(wash.onTaken(1))
    }

    @Test
    fun threeOfAKindFoldAndAnEmptyLineCountsTwice() {
        val wash = SockWash(wash(pile = List(3) { sock(id = it, x = it * 60f) }))

        repeat(3) { wash.onTaken(it) }

        assertEquals(1, wash.wash.folds)
        assertEquals(SockTuning.POINTS * SockTuning.EMPTY_LINE_TIMES, wash.wash.points)
        assertTrue(wash.wash.finished)
    }

    @Test
    fun aFullLineSendsThreeToTheChairWhereTheyStillCount() {
        val kinds = SockKindDomain.entries.take(SockTuning.PEGS)
        val pile = (kinds + kinds.first() + kinds.first()).mapIndexed { index, kind ->
            sock(id = index, kind = kind, x = index * 60f)
        }
        val wash = SockWash(wash(pile = pile))

        repeat(SockTuning.PEGS) { wash.onTaken(it) }
        assertEquals(SockTuning.TO_THE_CHAIR, wash.wash.chair.size)
        assertTrue(wash.wash.chair.any { it.kind == kinds.first() })

        wash.onTaken(SockTuning.PEGS)
        wash.onTaken(SockTuning.PEGS + 1)
        assertEquals(1, wash.wash.folds)
    }

    @Test
    fun undoLaysTheLastSockBackOnTop() {
        val wash = SockWash(wash(pile = listOf(sock(id = 1), sock(id = 2, x = 200f))))
        wash.onTaken(1)

        assertTrue(wash.onUndo())
        assertFalse(wash.onUndo())
        assertEquals(setOf(1, 2), wash.wash.pile.map(SockDomain::id).toSet())
    }

    @Test
    fun everyHelperWorksOnceAndNeverLosesASock() {
        for (helper in SockHelperDomain.entries) {
            val wash = SockWash(WashDomain(number = 5, endless = false, seed = 3))
            wash.onTaken(wash.wash.pile.first { it.id !in wash.wash.covered }.id)
            val before = socksIn(wash.wash)

            assertTrue(wash.onHelper(helper), "$helper did nothing")
            assertFalse(wash.onHelper(helper), "$helper worked twice")
            assertEquals(before, socksIn(wash.wash))
        }
    }

    @Test
    fun fiveSetsOfAKindGiveItAName() {
        val almost = mapOf(SockKindDomain.FISH to SockTuning.FOLDS_FOR_A_NAME - 1)
        val pile = List(3) { sock(id = it, kind = SockKindDomain.FISH, x = it * 60f) }
        val game = SockGame(SockProgressDomain(drawer = almost, wash = wash(pile = pile)))
        game.onOpened(endless = false, fresh = false, seed = 1)

        repeat(3) { game.onTaken(it) }

        assertTrue(SockNewsDomain.Named(SockKindDomain.FISH) in game.takeNews())
        assertEquals(2, game.progress.nextWash)
        assertEquals(null, game.progress.wash)
    }

    @Test
    fun twoThatAreTiedComeTogetherAndWaitForEachOther() {
        val pile = listOf(
            sock(id = 1).copy(tiedTo = 2),
            sock(id = 2, x = 60f).copy(tiedTo = 1),
            sock(id = 3, x = 80f, layer = 1, kind = SockKindDomain.BATS),
        )
        val wash = SockWash(wash(pile = pile))

        assertFalse(wash.onTaken(1))
        wash.onTaken(3)
        assertTrue(wash.onTaken(1))
        assertEquals(setOf(1, 2, 3), wash.wash.line.map(SockDomain::id).toSet())
    }

    @Test
    fun aTiedPairLeavesTheFourthForTheNextSet() {
        val tied = listOf(
            sock(id = 3, x = 200f).copy(tiedTo = 4),
            sock(id = 4, x = 260f).copy(tiedTo = 3),
        )
        val rest = List(2) { sock(id = 5 + it, x = 400f + it * 60) }
        val wash = SockWash(wash(pile = List(2) { sock(id = it, x = it * 60f) } + tied + rest))

        listOf(0, 1, 3).forEach { wash.onTaken(it) }
        assertEquals(1, wash.wash.line.size)
        listOf(5, 6).forEach { wash.onTaken(it) }

        assertTrue(wash.wash.finished)
    }

    @Test
    fun aFrozenSockThawsWithTheFolding() {
        val frozen = sock(id = 9, x = 900f, kind = SockKindDomain.BATS).copy(ice = 1)
        val others = List(2) {
            sock(id = 10 + it, x = 1_000f + it * 60, kind = SockKindDomain.BATS)
        }
        val wash = SockWash(wash(pile = List(3) { sock(id = it, x = it * 60f) } + frozen + others))

        assertFalse(wash.onTaken(9))
        repeat(3) { wash.onTaken(it) }
        assertTrue(wash.onTaken(9))
    }

    @Test
    fun nothingButIceMeltsAtOnce() {
        val pile = listOf(sock(id = 1), sock(id = 2, x = 200f).copy(ice = SockTuning.ICE_FOLDS))
        val wash = SockWash(wash(pile = pile))

        wash.onTaken(1)
        assertTrue(wash.onTaken(2))
    }

    @Test
    fun aFullShortLineIsTheEndOfIt() {
        val kinds = SockKindDomain.entries.take(SockTuning.LIMITED_PEGS + 1)
        val pile = kinds.mapIndexed { index, kind ->
            sock(id = index, kind = kind, x = index * 60f)
        }
        val limited = wash(pile = pile).copy(number = SockTuning.LIMITED_EVERY)
        val game = SockGame(SockProgressDomain(wash = limited))
        game.onOpened(endless = false, fresh = false, seed = 1)

        repeat(SockTuning.LIMITED_PEGS) { game.onTaken(it) }

        assertTrue(SockNewsDomain.LineFell in game.takeNews())
        assertFalse(game.onTaken(SockTuning.LIMITED_PEGS))
        assertFalse(game.onUndo())
        assertEquals(null, game.progress.wash)
        assertEquals(1, game.progress.nextWash)
    }

    @Test
    fun anOddSockGoesToTheDrawerAndNotToTheLine() {
        val rare = sock(id = 1).copy(rare = RareSockDomain.BEE)
        val pile = listOf(rare, sock(id = 2, x = 200f))
        val game = SockGame(SockProgressDomain(wash = wash(pile = pile)))
        game.onOpened(endless = false, fresh = false, seed = 1)

        assertTrue(game.onTaken(1))

        assertEquals(setOf(RareSockDomain.BEE), game.progress.rares)
        assertEquals(emptyList(), game.wash?.line)
    }

    private fun socksIn(wash: WashDomain): Int =
        wash.pile.size + wash.line.size + wash.chair.size + wash.folds * SockTuning.SET

    private fun wash(pile: List<SockDomain>) =
        WashDomain(number = 1, endless = false, seed = 1, pile = pile, loads = 1)

    private fun sock(
        id: Int,
        kind: SockKindDomain = SockKindDomain.DUCKS,
        x: Float = 0f,
        layer: Int = 0,
    ) = SockDomain(id = id, kind = kind, gold = false, x = x, y = 0f, layer = layer, turn = 0f)
}
