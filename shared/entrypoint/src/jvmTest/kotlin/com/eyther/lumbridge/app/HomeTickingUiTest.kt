package com.eyther.lumbridge.app

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SkikoComposeUiTest
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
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

/** Home is where the day gets ticked off, without opening Tasks or Shopping. */
@OptIn(ExperimentalTestApi::class)
class HomeTickingUiTest {

    @Test
    fun aTaskIsTickedOffOnTheTodayCard() =
        runSkikoComposeUiTest(size = Size(440f, 900f)) {
            startHome()
            onNodeWithText("Water the plants").performClick()
            awaitText("Water the plants completed")
            onNodeWithTag("home_content").assertIsDisplayed()
            capture("home-task-ticked")
        }

    @Test
    fun anItemGoesInTheBasketAndUndoBringsItBack() =
        runSkikoComposeUiTest(size = Size(440f, 900f)) {
            startHome()
            onNodeWithTag("home_content").performScrollToNode(hasTestTag("home_shopping_card"))
            onNodeWithText("All 5").assertExists()
            onNodeWithText("Avocados").performClick()
            awaitText("Avocados is in the basket")
            onNodeWithText("Avocados").assertDoesNotExist()
            onNodeWithText("All 4").assertExists()
            capture("home-item-ticked")
            onNodeWithTag("snackbar_action").performClick()
            awaitText("Avocados")
            onNodeWithText("All 5").assertExists()
            onNodeWithTag("success_snackbar").assertDoesNotExist()
        }

    @Test
    fun anItemIsAddedFromHomeAndHomeConfirmsIt() =
        runSkikoComposeUiTest(size = Size(440f, 900f)) {
            startHome()
            onNodeWithTag("home_content").performScrollToNode(hasTestTag("home_add_item"))
            onNodeWithTag("home_add_item").performClick()
            waitUntil(timeoutMillis = 5_000) {
                onAllNodesWithTag("shopping_item_name").fetchSemanticsNodes().isNotEmpty()
            }
            onNodeWithTag("shopping_item_name").performTextInput("Dish soap")
            onNodeWithTag("save_shopping_item").performClick()
            awaitText("Added to the list")
            onNodeWithTag("home_content").performScrollToNode(hasText("All 6"))
            onNodeWithText("All 6").assertIsDisplayed()
        }

    @Test
    fun largeTextOnANarrowPhoneKeepsEveryQuickAddReachable() =
        runSkikoComposeUiTest(
            size = Size(360f, 900f),
            density = Density(density = 1f, fontScale = 1.5f),
        ) {
            startHome()
            listOf("home_add_expense", "home_add_task", "home_add_item").forEach { tag ->
                onNodeWithTag("home_content").performScrollToNode(hasTestTag(tag))
                onNodeWithTag(tag).assertIsDisplayed()
            }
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
