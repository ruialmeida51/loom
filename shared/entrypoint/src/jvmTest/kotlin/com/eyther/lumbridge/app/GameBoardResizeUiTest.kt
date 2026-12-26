package com.eyther.lumbridge.app

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.runSkikoComposeUiTest
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.games.common.presentation.board.GameBoard
import com.eyther.lumbridge.games.common.presentation.board.GameScene
import com.eyther.lumbridge.games.common.presentation.board.PlayArea
import kotlin.test.Test
import kotlin.test.assertTrue
import kotlin.time.Duration

/** Turning the phone gives a board another size without starting it again. */
@OptIn(ExperimentalTestApi::class)
class GameBoardResizeUiTest {
    @Test
    fun aRestingBoardIsDrawnForItsNewSize() = isDrawnWideAfterTurning(running = true)

    @Test
    fun aPausedBoardIsDrawnForItsNewSize() = isDrawnWideAfterTurning(running = false)

    private fun isDrawnWideAfterTurning(running: Boolean) = runSkikoComposeUiTest {
        val scene = StillScene()
        var size by mutableStateOf(DpSize(width = 300.dp, height = 600.dp))
        setContent {
            Box(Modifier.size(size)) {
                GameBoard(
                    scene = scene,
                    playArea = PlayArea(top = 0f, bottom = 700f),
                    modifier = Modifier.fillMaxSize(),
                    running = running,
                )
            }
        }
        waitForIdle()
        captureToImage()
        assertTrue(scene.drawn.height > scene.drawn.width, "Drawn as ${scene.drawn}")

        size = DpSize(width = 600.dp, height = 300.dp)
        waitForIdle()
        captureToImage()
        assertTrue(scene.drawn.width > scene.drawn.height, "Still drawn as ${scene.drawn}")
    }

    private class StillScene : GameScene {
        var drawn = Rect.Zero
        override val restsFor = Duration.INFINITE

        override fun onFrame(seconds: Float) = Unit

        override fun DrawScope.draw(area: Rect) {
            drawn = area
        }
    }
}
