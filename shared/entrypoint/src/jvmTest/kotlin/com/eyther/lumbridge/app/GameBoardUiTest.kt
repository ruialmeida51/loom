package com.eyther.lumbridge.app

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SkikoComposeUiTest
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.runSkikoComposeUiTest
import com.eyther.lumbridge.games.common.presentation.board.BoardTouch
import com.eyther.lumbridge.games.common.presentation.board.GameBoard
import com.eyther.lumbridge.games.common.presentation.board.GameScene
import com.eyther.lumbridge.games.common.presentation.board.PlayArea
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

/** A board costs battery with every frame it asks for, so these count them. */
@OptIn(ExperimentalTestApi::class)
class GameBoardUiTest {
    private val counted = CountingScene()
    private var running by mutableStateOf(true)

    @Test
    fun aBoardThatMovesIsDrawnSixtyTimesASecond() = onBoard {
        assertTrue(framesInASecond() in 58..63)
    }

    @Test
    fun decorationIsDrawnHalfAsOften() = onBoard {
        counted.rests = GameScene.DRIFT
        framesInASecond()

        assertTrue(framesInASecond() in 28..32)
    }

    @Test
    fun aBoardAtRestIsNotDrawnAtAll() = onBoard {
        counted.rests = Duration.INFINITE
        framesInASecond()

        assertEquals(expected = 0, actual = framesInASecond())
    }

    @Test
    fun aRestEndsByItselfAndCountsInFull() = onBoard {
        counted.rests = 3.seconds
        framesInASecond()
        framesInASecond()
        val before = counted.played
        repeat(2) { framesInASecond() }

        assertTrue(counted.played - before in 2.9f..3.1f, "Played ${counted.played - before}")
    }

    @Test
    fun aFingerIsSeenOnTheNextFrame() = onBoard {
        counted.rests = Duration.INFINITE
        framesInASecond()
        val before = counted.moved
        val playedBefore = counted.played
        onNodeWithTag("board").performTouchInput { down(center) }
        repeat(2) { mainClock.advanceTimeByFrame() }

        assertTrue(counted.moved > before)
        // The time it rested is not made up for in one jump.
        assertTrue(counted.played - playedBefore < 0.1f)
    }

    @Test
    fun aChangeFromOutsideWakesTheBoard() = onBoard {
        counted.rests = Duration.INFINITE
        framesInASecond()
        counted.rests = Duration.ZERO

        assertTrue(framesInASecond() > 50)
    }

    @Test
    fun aPageOnTopHoldsTheBoardStill() = onBoard {
        running = false
        framesInASecond()
        val moved = counted.moved
        assertEquals(expected = 0, actual = framesInASecond())
        assertEquals(expected = moved, actual = counted.moved)

        running = true
        assertTrue(framesInASecond() > 50)
    }

    private fun onBoard(act: SkikoComposeUiTest.() -> Unit) =
        runSkikoComposeUiTest(size = Size(400f, 800f)) {
            setContent {
                GameBoard(
                    modifier = Modifier.fillMaxSize().testTag("board"),
                    scene = counted,
                    playArea = PlayArea(top = 0f, bottom = 700f),
                    running = running,
                    touch = counted,
                )
            }
            mainClock.autoAdvance = false
            mainClock.advanceTimeBy(500)
            act()
        }

    private fun SkikoComposeUiTest.framesInASecond(): Int {
        val before = counted.moved
        mainClock.advanceTimeBy(1_000)
        return counted.moved - before
    }

    private class CountingScene : GameScene, BoardTouch {
        var rests by mutableStateOf(Duration.ZERO)
        var moved = 0
            private set
        var played = 0f
            private set

        override val restsFor: Duration get() = rests

        override fun onFrame(seconds: Float) {
            moved++
            played += seconds
        }

        override fun DrawScope.draw(area: Rect) =
            drawRect(color = Color.Black, topLeft = area.topLeft, size = area.size)

        override fun onDown(at: Offset) = Unit
    }
}
