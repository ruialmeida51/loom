package com.eyther.lumbridge.app

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.test.swipe
import com.eyther.lumbridge.core.presentation.components.snackbar.SuccessSnackbar
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.core.presentation.theme.LoomTheme
import com.eyther.lumbridge.core.presentation.theme.ThemeMode
import com.eyther.lumbridge.shared.entrypoint.generated.resources.Res
import com.eyther.lumbridge.shared.entrypoint.generated.resources.ui_loom
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class SnackbarUiTest {
    @Test
    fun aSlowSwipeDownDismissesOnceAndATouchDoesNot() = runComposeUiTest {
        var dismissals = 0
        setContent {
            LoomTheme(ThemeMode.LIGHT) {
                SuccessSnackbar(
                    message = TextResource.Resource(Res.string.ui_loom),
                    onDismiss = { dismissals++ },
                )
            }
        }
        val pill = onNodeWithTag("success_snackbar")
        pill.performTouchInput {
            swipe(start = center, end = center + Offset(x = 0f, y = 30f), durationMillis = 100)
        }
        runOnIdle { assertEquals(0, dismissals, "Too short once the touch slop is taken off") }
        pill.performTouchInput {
            swipe(start = center, end = center + Offset(x = 0f, y = 200f), durationMillis = 800)
        }
        runOnIdle { assertEquals(1, dismissals) }
    }

    @Test
    fun theWordsStayWhileThePillLeaves() = runComposeUiTest {
        val message = mutableStateOf<TextResource?>(TextResource.Resource(Res.string.ui_loom))
        setContent { LoomTheme(ThemeMode.LIGHT) { SuccessSnackbar(message = message.value) } }
        waitForIdle()
        mainClock.autoAdvance = false
        message.value = null
        mainClock.advanceTimeByFrame()
        mainClock.advanceTimeByFrame()
        onNodeWithText("Loom").assertExists()
    }
}
