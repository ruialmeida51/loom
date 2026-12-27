package com.eyther.lumbridge.games.common.presentation.board

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

class BoardClockTest {
    @Test
    fun movesOnEveryFrameOfAnOrdinaryScreen() {
        val moves = play(displayPerSecond = 60, rest = Duration.ZERO)

        assertEquals(expected = 60, actual = moves.size)
        assertTrue(moves.sum() in 980..1_000, "The time that went by was ${moves.sum()} ms")
    }

    @Test
    fun everyMoveTakesAsLongAsTheNextOnAFastScreen() {
        val expected = mapOf(90 to 90, 120 to 60, 144 to 72)
        for ((displayPerSecond, wanted) in expected) {
            val moves = play(displayPerSecond = displayPerSecond, rest = Duration.ZERO)
            // The first few show how fast the screen is.
            val steady = moves.drop(3)

            assertTrue(moves.size in wanted - 2..wanted, "$displayPerSecond gave ${moves.size}")
            assertTrue(steady.max() - steady.min() <= 1, "$displayPerSecond a second gave $steady")
            assertTrue(moves.sum() in 960..1_010, "The time that went by was ${moves.sum()} ms")
        }
    }

    @Test
    fun decorationTakesHalfTheFrames() {
        for (displayPerSecond in listOf(60, 120)) {
            val moves = play(displayPerSecond = displayPerSecond, rest = GameScene.DRIFT)

            assertTrue(moves.size in 29..31, "$displayPerSecond a second gave ${moves.size}")
        }
    }

    @Test
    fun sleepsThroughTheFramesOfAFastScreenItDoesNotNeed() {
        val clock = BoardClock()
        clock.onFrame(1_000.milliseconds)
        clock.plan(Duration.ZERO)
        // The first frame that comes too early shows how fast the screen is.
        assertEquals(expected = null, actual = clock.onFrame(1_008.milliseconds))
        clock.onFrame(1_016.milliseconds)

        assertTrue(clock.plan(Duration.ZERO) > 8.milliseconds)
    }

    @Test
    fun aFingerEndsARestOnTheVeryNextFrameWithoutAJump() {
        val clock = BoardClock()
        clock.onFrame(1_000.milliseconds)
        clock.onRested(length = null)

        assertEquals(expected = 16, actual = clock.onFrame(4_000.milliseconds))
        clock.plan(Duration.ZERO)
        assertEquals(expected = 17, actual = clock.onFrame(4_017.milliseconds))
    }

    @Test
    fun aRestThatWasSleptOutCountsInFull() {
        val clock = BoardClock()
        clock.onFrame(1_000.milliseconds)
        clock.onRested(length = 6.seconds)

        assertEquals(expected = 6_000, actual = clock.onFrame(7_010.milliseconds))
    }

    @Test
    fun aBusyPhoneNeverMakesALongFrame() {
        val clock = BoardClock()
        clock.onFrame(1_000.milliseconds)
        clock.plan(Duration.ZERO)

        assertEquals(expected = 50, actual = clock.onFrame(1_900.milliseconds))
    }

    @Test
    fun hurriesWhenSomethingHappensDuringAShortRest() {
        val clock = BoardClock()
        clock.onFrame(1_000.milliseconds)
        clock.plan(GameScene.DRIFT)
        clock.hurry()

        assertEquals(expected = 17, actual = clock.onFrame(1_017.milliseconds))
    }

    /** One second on a screen, with only the frames that the clock asks for. */
    private fun play(displayPerSecond: Int, rest: Duration): List<Int> {
        val clock = BoardClock()
        val moves = mutableListOf<Int>()
        var wakesAt = Duration.ZERO
        repeat(displayPerSecond) { frame ->
            val at = 1.seconds + (1.seconds / displayPerSecond) * frame
            if (at < wakesAt) return@repeat
            val passed = clock.onFrame(at) ?: return@repeat
            moves += passed
            wakesAt = at + clock.plan(rest)
        }
        return moves
    }
}
