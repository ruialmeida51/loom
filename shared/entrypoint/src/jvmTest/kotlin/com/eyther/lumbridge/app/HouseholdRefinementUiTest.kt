package com.eyther.lumbridge.app

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SkikoComposeUiTest
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.runSkikoComposeUiTest
import androidx.compose.ui.unit.Density
import com.eyther.lumbridge.app.demo.LoomDemoApp
import com.eyther.lumbridge.app.testutil.awaitLoadedDestination
import com.eyther.lumbridge.app.testutil.capture
import com.eyther.lumbridge.features.settings.data.local.ThemePreferences
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class HouseholdRefinementUiTest {
    @Test
    fun theBasketShowsProgressAndClearsAfterConfirmation() =
        runSkikoComposeUiTest(size = Size(440f, 860f)) {
            startApp()
            onNodeWithTag("navigation_shopping").performClick()
            awaitLoadedDestination("shopping_content")
            onNodeWithText("1 in the basket").assertExists()
            onNodeWithTag("check_Avocados").performClick()
            onNodeWithText("2 in the basket").assertExists()
            onNodeWithText("Clear").performScrollTo().performClick()
            onNodeWithText("Clear the basket?").assertExists()
            capture("shopping-clear-basket")
            onNodeWithTag("confirm_clear_basket").performClick()
            waitUntil(timeoutMillis = 5_000) {
                onAllNodesWithText("Basket cleared").fetchSemanticsNodes().isNotEmpty()
            }
            onNodeWithTag("check_Avocados").assertDoesNotExist()
            onNodeWithTag("check_Coffee beans").assertDoesNotExist()
            onNodeWithTag("edit_Cherry tomatoes").assertExists()
        }

    @Test
    fun aListWithNothingLeftSaysSoAndStillTakesTheNextItem() =
        runSkikoComposeUiTest(size = Size(440f, 860f)) {
            startApp()
            onNodeWithTag("navigation_shopping").performClick()
            awaitLoadedDestination("shopping_content")
            onNodeWithTag("shopping_to_buy").assertTextEquals("5 to buy")
            rowNames().filter { it != "Coffee beans" }.forEach { name ->
                onNodeWithTag("check_$name").performClick()
                waitForIdle()
            }
            onNodeWithTag("shopping_to_buy").assertDoesNotExist()
            onNodeWithTag("shopping_all_bought").assertIsDisplayed()
            onNodeWithTag("shopping_inline_input").assertIsDisplayed()
            capture("shopping-all-bought")
        }

    @Test
    fun itemsAreDraggedIntoOrderAndAddedBelowTheOneBeingEdited() =
        runSkikoComposeUiTest(size = Size(440f, 860f)) {
            startApp()
            onNodeWithTag("navigation_shopping").performClick()
            awaitLoadedDestination("shopping_content")
            val row = onNodeWithTag("edit_Avocados").fetchSemanticsNode().size.height.toFloat()
            onNodeWithTag("reorder_Avocados").performTouchInput {
                down(center)
                repeat(times = 20) { moveBy(Offset(x = 0f, y = row * 2.2f / 20)) }
            }
            capture("shopping-dragging")
            onNodeWithTag("reorder_Avocados").performTouchInput { up() }
            waitForIdle()
            assertEquals(
                listOf("Cherry tomatoes", "Sourdough bread", "Avocados", "Oat milk"),
                rowNames().take(4),
            )
            onNodeWithTag("reorder_Avocados")
                .fetchSemanticsNode()
                .config[SemanticsActions.CustomActions]
                .first { it.label == "Move up" }
                .let { action -> runOnIdle { action.action() } }
            waitForIdle()
            assertEquals(
                listOf("Cherry tomatoes", "Avocados", "Sourdough bread", "Oat milk"),
                rowNames().take(4),
            )
            // A line left in the add field is saved by the drag that takes the focus away from it.
            onNodeWithTag("shopping_inline_input").performClick().performTextInput("Tea")
            onNodeWithTag("reorder_Avocados").performTouchInput {
                down(center)
                repeat(times = 20) { moveBy(Offset(x = 0f, y = row * 1.2f / 20)) }
                up()
            }
            waitForIdle()
            assertEquals(
                listOf("Cherry tomatoes", "Sourdough bread", "Avocados", "Oat milk"),
                rowNames().take(4),
            )
            onNodeWithTag("shopping_content").performScrollToNode(hasTestTag("edit_Tea"))
            onNodeWithTag("shopping_content").performScrollToNode(hasTestTag("edit_Avocados"))
            onNodeWithTag("edit_Avocados").performClick()
            onNodeWithTag("add_below_Avocados").performClick()
            onNodeWithTag("shopping_draft_input").assertIsFocused().performTextInput("Limes")
            onNodeWithTag("add_below_draft").performClick()
            waitUntil(timeoutMillis = 5_000) {
                onAllNodesWithTag("edit_Limes").fetchSemanticsNodes().isNotEmpty()
            }
            assertEquals(
                listOf("Cherry tomatoes", "Sourdough bread", "Avocados", "Limes"),
                rowNames().take(4),
            )
        }

    private fun SkikoComposeUiTest.rowNames(): List<String> =
        onAllNodes(
            SemanticsMatcher("has a row tag") { node ->
                node.config.getOrNull(SemanticsProperties.TestTag)?.startsWith("edit_") == true
            },
        )
            .fetchSemanticsNodes()
            .sortedBy { it.boundsInWindow.top }
            .map { it.config[SemanticsProperties.TestTag].removePrefix("edit_") }

    @Test
    fun shoppingPreviewOpensTheExistingRootAndProfileGroupsHaveSeparateLayouts() =
        runSkikoComposeUiTest(size = Size(440f, 760f)) {
            startApp()
            awaitLoadedDestination(tag = "home_content")
            onNodeWithTag("home_shopping_card").performScrollTo().performClick()
            awaitLoadedDestination("shopping_content")
            onNodeWithContentDescription("Back").assertDoesNotExist()
            onNodeWithTag("navigation_home").performClick()
            onNodeWithTag("open_my_account").performClick()
            awaitLoadedDestination("account_content")
            val profileBottom =
                onNodeWithTag("edit_nickname").fetchSemanticsNode().boundsInRoot.bottom
            val preferencesTop = onNodeWithText("Loom on this phone").fetchSemanticsNode().boundsInRoot.top
            kotlin.test.assertTrue(preferencesTop > profileBottom)
            capture("account-group-spacing")
        }

    @Test
    fun completingARecurringTaskAcknowledgesTheOccurrenceOnANarrowScreen() =
        runSkikoComposeUiTest(size = Size(360f, 740f), density = Density(1f, fontScale = 1.2f)) {
            startApp()
            onNodeWithTag("navigation_plan").performClick()
            awaitLoadedDestination("tasks_content")
            onAllNodes(isToggleable())[0].performClick()
            waitUntil(timeoutMillis = 5_000) {
                onAllNodesWithText("Water the plants completed").fetchSemanticsNodes().isNotEmpty()
            }
            onNodeWithText("Water the plants", substring = false).assertExists()
            onNodeWithTag("success_snackbar").assertIsDisplayed()
            capture("task-completion-narrow")
        }

    private fun SkikoComposeUiTest.startApp() {
        ThemePreferences.set("LIGHT")
        setContent { LoomDemoApp() }
        awaitLoadedDestination("home_content")
    }

}
