package com.eyther.lumbridge.app

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SkikoComposeUiTest
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.runSkikoComposeUiTest
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.unit.Density
import androidx.navigationevent.DirectNavigationEventInput
import androidx.navigationevent.NavigationEventDispatcher
import androidx.navigationevent.NavigationEventDispatcherOwner
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import com.eyther.lumbridge.app.demo.LoomDemoApp
import com.eyther.lumbridge.app.testutil.awaitLoadedDestination
import com.eyther.lumbridge.app.testutil.capture
import com.eyther.lumbridge.features.settings.data.local.ThemePreferences
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class TasksSelectionUiTest {
    private val systemBack = DirectNavigationEventInput()
    private val backOwner = object : NavigationEventDispatcherOwner {
        override val navigationEventDispatcher =
            NavigationEventDispatcher().apply { addInput(systemBack) }
    }

    @Test
    fun swipingAChoreDeletesItAndUndoBringsItBack() =
        runSkikoComposeUiTest(size = Size(440f, 900f)) {
            startPlan()
            // A short pull shows what would happen and does nothing.
            val recycling = "Take the recycling out"
            onNodeWithContentDescription(recycling).performTouchInput {
                down(center)
                repeat(8) { moveBy(Offset(x = -15f, y = 0f)) }
            }
            capture("tasks-swipe")
            onNodeWithContentDescription(recycling).performTouchInput { up() }
            waitForIdle()
            onNodeWithContentDescription(recycling).assertIsDisplayed()

            val shelf = "Fix the kitchen shelf"
            swipeAway(shelf)
            onNodeWithText("Chore deleted").assertIsDisplayed()
            capture("tasks-swipe-undo")
            onNodeWithTag("snackbar_action").performClick()
            onNodeWithTag("tasks_content").performScrollToNode(hasContentDescription(shelf))
            onNodeWithContentDescription(shelf).assertIsDisplayed()

            // Leaving the tab settles it: the chore is gone for good.
            swipeAway(shelf)
            onNodeWithTag("navigation_home").performClick()
            awaitLoadedDestination("home_content")
            onNodeWithTag("navigation_plan").performClick()
            awaitLoadedDestination("tasks_content")
            onNodeWithContentDescription(shelf).assertDoesNotExist()
            onNodeWithTag("snackbar_action").assertDoesNotExist()
        }

    @Test
    fun holdingAChoreSelectsSeveralToDeleteTogether() =
        runSkikoComposeUiTest(size = Size(440f, 900f)) {
            startPlan()
            onNodeWithContentDescription("Take the recycling out")
                .performTouchInput { longClick() }
            onNodeWithText("1 selected").assertIsDisplayed()
            onNodeWithContentDescription("Take the recycling out").assertIsOn()
            onNodeWithTag("add_task").assertDoesNotExist()
            onNodeWithTag("calendar_toggle").assertDoesNotExist()
            onNodeWithContentDescription("Water the plants").assertIsOff().performClick()
            onNodeWithText("2 selected").assertIsDisplayed()
            capture("tasks-selection")

            // Back leaves the selection, not the tab.
            runOnIdle { systemBack.backCompleted() }
            onNodeWithTag("tasks_selection_close").assertDoesNotExist()
            onNodeWithTag("add_task").assertIsDisplayed()
            onNodeWithContentDescription("Water the plants").assertIsOff()
                .performTouchInput { longClick() }

            onNodeWithTag("tasks_select_all").performClick()
            onNodeWithText("4 selected").assertIsDisplayed()
            onNodeWithContentDescription("Water the plants").performClick()
            onNodeWithText("Delete 3").performClick()
            onNodeWithText("Delete 3 chores?").assertIsDisplayed()
            capture("tasks-selection-delete")
            onNodeWithTag("confirm_delete_task").performClick()
            onNodeWithText("3 chores deleted").assertIsDisplayed()
            onNodeWithTag("tasks_selection_close").assertDoesNotExist()
            onNodeWithContentDescription("Water the plants").assertIsOff()
            onNodeWithContentDescription("Take the recycling out").assertDoesNotExist()
        }

    @Test
    fun theMenuAlsoSelectsAndMarkDoneFitsLargeTextInTheDark() =
        runSkikoComposeUiTest(size = Size(360f, 640f), density = Density(1f, 1.5f)) {
            startPlan(theme = "DARK")
            // To the very end, where the add button leaves room for the last row.
            onNodeWithTag("tasks_content").performTouchInput { swipeUp() }
            onNodeWithContentDescription("Chore options: Fix the kitchen shelf").performClick()
            onNodeWithText("Select chores").performClick()
            onNodeWithText("1 selected").assertIsDisplayed()
            capture("tasks-selection-dark-large")
            onNodeWithContentDescription("Fix the kitchen shelf").performClick()
            onNodeWithTag("tasks_mark_done").assertIsNotEnabled()
            onNodeWithTag("tasks_delete_selected").assertIsNotEnabled()
            onNodeWithContentDescription("Fix the kitchen shelf").performClick()
            onNodeWithTag("tasks_mark_done").performClick()
            onNodeWithText("1 chore completed").assertIsDisplayed()
            onNodeWithTag("tasks_selection_close").assertDoesNotExist()
            onNodeWithTag("tasks_content").performScrollToNode(hasTestTag("tasks_done"))
            onNodeWithTag("tasks_done").assertIsDisplayed()
        }

    @Test
    fun theSelectButtonStartsEmptyAndClearRemovesWhatIsDone() =
        runSkikoComposeUiTest(size = Size(440f, 1000f)) {
            startPlan()
            onNodeWithTag("tasks_select").performClick()
            onNodeWithText("Select chores").assertIsDisplayed()
            onNodeWithTag("tasks_mark_done").assertIsNotEnabled()
            onNodeWithTag("tasks_delete_selected").assertIsNotEnabled()
            capture("tasks-selection-none")
            onNodeWithContentDescription("Book the boiler service").performClick()
            onNodeWithContentDescription("Fix the kitchen shelf").performClick()
            onNodeWithText("2 selected").assertIsDisplayed()
            onNodeWithTag("tasks_mark_done").performClick()
            onNodeWithText("2 chores completed").assertIsDisplayed()

            waitUntil(timeoutMillis = 6_000) {
                onAllNodesWithTag("success_snackbar").fetchSemanticsNodes().isEmpty()
            }
            onNodeWithTag("tasks_content").performScrollToNode(hasTestTag("tasks_done"))
            capture("tasks-done")
            onNodeWithTag("tasks_done_clear").performClick()
            onNodeWithText("Delete 2 done chores?").assertIsDisplayed()
            capture("tasks-done-clear")
            onNodeWithTag("confirm_delete_task").performClick()
            onNodeWithText("2 chores deleted").assertIsDisplayed()
            onNodeWithTag("tasks_done").assertDoesNotExist()
            onNodeWithContentDescription("Water the plants").assertIsOff()
        }

    private fun SkikoComposeUiTest.swipeAway(title: String) {
        onNodeWithTag("tasks_content").performScrollToNode(hasContentDescription(title))
        onNodeWithContentDescription(title).performTouchInput {
            down(center)
            repeat(15) { moveBy(Offset(x = -20f, y = 0f)) }
            up()
        }
        waitUntil(timeoutMillis = 3_000) {
            onAllNodesWithContentDescription(title).fetchSemanticsNodes().isEmpty()
        }
    }

    private fun SkikoComposeUiTest.startPlan(theme: String = "LIGHT") {
        ThemePreferences.set(theme)
        setContent {
            CompositionLocalProvider(LocalNavigationEventDispatcherOwner provides backOwner) {
                LoomDemoApp()
            }
        }
        awaitLoadedDestination("home_content")
        onNodeWithTag("navigation_plan").performClick()
        awaitLoadedDestination("tasks_content")
        onNodeWithTag("tasks_content").performScrollToNode(hasText("Water the plants"))
    }
}
