package com.eyther.lumbridge.app

import androidx.compose.runtime.CompositionLocalProvider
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
    fun theFormsDotsMarkDoneSelectAndDeleteTheChore() =
        runSkikoComposeUiTest(size = Size(440f, 900f)) {
            startPlan()
            val shelf = "Fix the kitchen shelf"
            openForm(shelf)
            onNodeWithTag("task_menu").performClick()
            capture("task-edit-menu")
            onNodeWithText("Select more").performClick()
            onNodeWithText("1 selected").assertIsDisplayed()
            onNodeWithTag("tasks_selection_close").performClick()

            openForm(shelf)
            onNodeWithTag("task_menu").performClick()
            onNodeWithText("Delete").performClick()
            onNodeWithTag("confirm_delete_task").performClick()
            onNodeWithText("Chore deleted").assertIsDisplayed()
            onNodeWithText(shelf).assertDoesNotExist()

            openForm("Water the plants")
            onNodeWithTag("task_menu").performClick()
            onNodeWithText("Mark done").performClick()
            onNodeWithText("Water the plants completed", substring = true).assertIsDisplayed()
        }

    @Test
    fun holdingAChoreSelectsSeveralToDeleteTogether() =
        runSkikoComposeUiTest(size = Size(440f, 900f)) {
            startPlan()
            onNodeWithText("Take the recycling out").performTouchInput { longClick() }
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
            onNodeWithText("Water the plants").performTouchInput { longClick() }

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
    fun selectingAndMarkDoneFitLargeTextInTheDark() =
        runSkikoComposeUiTest(size = Size(360f, 640f), density = Density(1f, 1.5f)) {
            startPlan(theme = "DARK")
            // To the very end, where the add button leaves room for the last row.
            onNodeWithTag("tasks_content").performTouchInput { swipeUp() }
            onNodeWithText("Fix the kitchen shelf").performTouchInput { longClick() }
            onNodeWithText("1 selected").assertIsDisplayed()
            capture("tasks-selection-dark-large")
            // The bars of the selection take room of their own from so small a screen.
            onNodeWithTag("tasks_content")
                .performScrollToNode(hasContentDescription("Fix the kitchen shelf"))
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
    fun selectingFromTheDotsStartsEmptyAndClearRemovesWhatIsDone() =
        runSkikoComposeUiTest(size = Size(440f, 1000f)) {
            startPlan()
            startSelecting()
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

    private fun SkikoComposeUiTest.openForm(title: String) {
        onNodeWithTag("tasks_content").performScrollToNode(hasText(title))
        onNodeWithText(title).performClick()
        onNodeWithTag("task_title").assertIsDisplayed()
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
