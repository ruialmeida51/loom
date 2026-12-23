package com.eyther.lumbridge.app

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SkikoComposeUiTest
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.runSkikoComposeUiTest
import androidx.compose.ui.unit.Density
import com.eyther.lumbridge.app.demo.LoomDemoApp
import com.eyther.lumbridge.app.testutil.awaitLoadedDestination
import com.eyther.lumbridge.app.testutil.capture
import com.eyther.lumbridge.features.settings.data.local.ThemePreferences
import kotlin.test.Test

/** Home only informs, but adding something never needs a trip to another tab. */
@OptIn(ExperimentalTestApi::class)
class HomeAddingUiTest {

    @Test
    fun readingHomeOpensTheTabInsteadOfTickingAnythingOff() =
        runSkikoComposeUiTest(size = Size(440f, 900f)) {
            startHome()
            onAllNodes(isToggleable()).assertCountEquals(0)
            onNodeWithText("Water the plants").performClick()
            awaitLoadedDestination("tasks_content")
            onNodeWithContentDescription("Water the plants").assertExists()
        }

    @Test
    fun anItemIsAddedFromHomeAndHomeConfirmsIt() =
        runSkikoComposeUiTest(size = Size(440f, 900f)) {
            startHome()
            onNodeWithTag("home_content").performScrollToNode(hasTestTag("home_shopping_card"))
            onNodeWithTag("home_add_item").performClick()
            waitUntil(timeoutMillis = 5_000) {
                onAllNodesWithTag("shopping_item_name").fetchSemanticsNodes().isNotEmpty()
            }
            onNodeWithTag("shopping_item_name").performTextInput("Dish soap")
            onNodeWithTag("save_shopping_item").performClick()
            awaitText("Added to the list")
            awaitText("6 to buy")
            onNodeWithTag("home_content").performScrollToNode(hasText("All news"))
            onNodeWithText("All news").performClick()
            awaitLoadedDestination("feed_content")
            onNodeWithContentDescription("Back").performClick()
            awaitLoadedDestination("home_content")
            waitForIdle()
            onNodeWithTag("shopping_item_name").assertDoesNotExist()
        }

    @Test
    fun largeTextOnANarrowPhoneKeepsEveryQuickAddReachable() =
        runSkikoComposeUiTest(
            size = Size(360f, 900f),
            density = Density(density = 1f, fontScale = 1.5f),
        ) {
            startHome()
            onNodeWithTag("home_add_task").assertIsDisplayed()
            onNodeWithTag("home_content").performScrollToNode(hasTestTag("home_shopping_card"))
            onNodeWithTag("home_add_item").assertIsDisplayed()
            onNodeWithTag("home_add_expense").assertIsDisplayed()
            capture("home-narrow-large-text")
        }

    private fun SkikoComposeUiTest.startHome() {
        ThemePreferences.set("LIGHT")
        setContent { LoomDemoApp() }
        awaitLoadedDestination("home_content")
    }

    private fun SkikoComposeUiTest.awaitText(text: String) =
        waitUntil(timeoutMillis = 5_000) {
            onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
        }
}
