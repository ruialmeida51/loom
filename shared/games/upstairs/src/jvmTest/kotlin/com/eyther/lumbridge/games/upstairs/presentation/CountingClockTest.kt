package com.eyther.lumbridge.games.upstairs.presentation

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.runComposeUiTest
import com.eyther.lumbridge.games.common.presentation.board.LocalBoardHeld
import com.eyther.lumbridge.games.upstairs.presentation.components.CountingClock
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class CountingClockTest {
    private var isHeld by mutableStateOf(true)
    private var passed = 0f

    @Test
    fun aHandWaitsWhileSomethingLiesOverTheGame() = runComposeUiTest {
        mainClock.autoAdvance = false
        setContent {
            CompositionLocalProvider(LocalBoardHeld provides isHeld) {
                CountingClock(running = true) { seconds -> passed += seconds }
            }
        }
        mainClock.advanceTimeBy(1_000)
        assertEquals(0f, passed)

        isHeld = false
        mainClock.advanceTimeBy(1_000)
        assertTrue(passed > 0.5f, "$passed")
    }
}
