package com.eyther.lumbridge.app

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SkikoComposeUiTest
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithTag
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
import com.eyther.lumbridge.core.domain.today
import com.eyther.lumbridge.features.expenses.domain.model.MonthlyRecurrenceDomain
import com.eyther.lumbridge.features.settings.data.local.ThemePreferences
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class TasksUiTest {
    @Test
    fun titleOnlyQuickAddStaysOnHomeAndTasksCanBeCompletedAndReopened() =
        runSkikoComposeUiTest(size = Size(440f, 800f)) {
            startApp()
            onNodeWithTag("home_add_task").performClick()
            onNodeWithTag("task_title").performTextInput("Fix hallway lamp")
            capture("task-quick-add-light")
            onNodeWithTag("save_task").performClick()
            awaitSheetDismissed()
            onNodeWithTag("home_content").assertIsDisplayed()
            onNodeWithText("Chore added").assertExists()
            onNodeWithContentDescription("Back").assertDoesNotExist()
            onNodeWithTag("navigation_plan").performClick()
            awaitLoadedDestination("tasks_content")
            onNodeWithTag("tasks_content").performScrollToNode(hasText("Fix hallway lamp"))
            onNodeWithContentDescription("Fix hallway lamp").performClick()
            onNodeWithText("Fix hallway lamp completed").assertExists()
            // The completion snackbar can sit over the done chores; let it clear first.
            waitUntil(timeoutMillis = 6_000) {
                onAllNodesWithTag("success_snackbar").fetchSemanticsNodes().isEmpty()
            }
            onNodeWithTag("tasks_content").performScrollToNode(hasTestTag("tasks_done"))
            // Done rows are lazy: scroll the list until the finished task is composed.
            onNodeWithTag("tasks_content")
                .performScrollToNode(hasContentDescription("Fix hallway lamp"))
            onNodeWithContentDescription("Fix hallway lamp").performClick()
            onNodeWithText("Fix hallway lamp reopened").assertExists()
            onNodeWithTag("tasks_done").assertDoesNotExist()
            onNodeWithTag("tasks_content").performScrollToNode(hasText("Fix hallway lamp"))
            onNodeWithContentDescription("Fix hallway lamp").assertIsDisplayed()
            capture("tasks-light")
        }

    @Test
    fun dateRepeatAndNotificationAreOptionalAndCanBeRemovedBeforeSaving() =
        runSkikoComposeUiTest(size = Size(440f, 800f)) {
            startApp()
            onNodeWithTag("navigation_plan").performClick()
            awaitLoadedDestination("tasks_content")
            onNodeWithTag("add_task").performClick()
            onNodeWithTag("task_title").performTextInput("Water balcony plants")
            onNodeWithTag("task_when").performClick()
            capture("task-when")
            onNodeWithTag("task_reminder_none").assertDoesNotExist()
            onNodeWithTag("task_date").performClick()
            val saveBounds = onNodeWithTag("confirm_task_date").fetchSemanticsNode().boundsInRoot
            val cancelBounds = onNodeWithTag("dialog_dismiss").fetchSemanticsNode().boundsInRoot
            assertTrue(abs(saveBounds.width - cancelBounds.width) < 1f)
            capture("task-calendar-equal-actions")
            onNodeWithTag("confirm_task_date").performClick()
            onNodeWithTag("task_repeat").performClick()
            onNodeWithText("Every day").performClick()
            onNodeWithTag("task_when").performClick()
            onNodeWithTag("task_reminder").performClick()
            onNodeWithTag("confirm_task_time").performClick()
            onNodeWithText("Reminds everyone").assertExists()
            capture("task-schedule-light")
            onNodeWithTag("task_when").performClick()
            onNodeWithTag("task_anytime").performClick()
            onNodeWithText("Reminds everyone").assertDoesNotExist()
            onNodeWithText("Never").assertExists()
            onNodeWithTag("save_task").performClick()
            awaitSheetDismissed()
            onNodeWithTag("tasks_content").performScrollToNode(hasText("Water balcony plants"))
            onNodeWithContentDescription("Water balcony plants").assertIsDisplayed()
        }

    @Test
    fun taskActionsAndFiveTabsFitANarrowViewportWithLargeText() =
        runSkikoComposeUiTest(size = Size(360f, 640f), density = Density(1f, 1.3f)) {
            startApp(theme = "DARK")
            onNodeWithTag("navigation_plan").performClick()
            awaitLoadedDestination("tasks_content")
            onNodeWithTag("navigation_money").assertIsDisplayed()
            onNodeWithTag("navigation_house").assertIsDisplayed()
            onNodeWithContentDescription("Back").assertDoesNotExist()
            capture("tasks-dark-narrow")
            onNodeWithTag("add_task").performClick()
            onNodeWithTag("task_title").performTextInput("Book a boiler service")
            onNodeWithTag("save_task").assertIsDisplayed()
            capture("task-sheet-dark-narrow")
            onNodeWithTag("save_task").performClick()
            awaitSheetDismissed()
            onNodeWithTag("tasks_content").performScrollToNode(hasText("Book a boiler service"))
            onNodeWithContentDescription("Book a boiler service").assertIsDisplayed()
        }

    @Test
    fun theWeekOpensIntoAMonthAndTheWayBackToTodayIsOneTap() =
        runSkikoComposeUiTest(size = Size(440f, 900f)) {
            startApp()
            onNodeWithTag("navigation_plan").performClick()
            awaitLoadedDestination("tasks_content")
            onNodeWithTag("calendar_today").assertDoesNotExist()
            onNodeWithTag("calendar_toggle").performClick()
            capture("plan-month")
            // Two months on: the first week of the next one can still be this week.
            onNodeWithTag("calendar_next").performClick()
            onNodeWithTag("calendar_next").performClick()
            onNodeWithTag("calendar_today").assertDoesNotExist()
            onNodeWithTag("calendar_toggle").performClick()
            onNodeWithTag("calendar_next").assertDoesNotExist()
            onNodeWithTag("calendar_today").performClick()
            onNodeWithTag("calendar_today").assertDoesNotExist()
        }

    @Test
    fun planAlsoTellsTheDinnerOfTheDayAndOpensIt() =
        runSkikoComposeUiTest(size = Size(440f, 1800f)) {
            startApp()
            onNodeWithTag("navigation_plan").performClick()
            awaitLoadedDestination("tasks_content")
            val dinner = "plan_dinner_${today("Europe/Lisbon")}"
            onNodeWithTag(dinner).assertIsDisplayed()
            onNodeWithText("Alex cooks", substring = true).assertExists()
            capture("plan-dinner")

            choosePerson("You")
            onNodeWithTag(dinner).assertDoesNotExist()
            choosePerson("Alex")
            startSelecting()
            onNodeWithTag(dinner).assertIsNotEnabled()
            onNodeWithTag("tasks_selection_close").performClick()

            onNodeWithTag(dinner).performClick()
            awaitLoadedDestination("dinner_content")
        }

    @Test
    fun aBillShowsOnTheDayItIsDueAndOpensMoneysBills() =
        runSkikoComposeUiTest(size = Size(440f, 1400f)) {
            startApp()
            onNodeWithTag("navigation_plan").performClick()
            awaitLoadedDestination("tasks_content")
            // The sample bill comes a month from today.
            val today = today("Europe/Lisbon")
            val due = MonthlyRecurrenceDomain.nextAfter(date = today, anchorDay = today.day)
            onNodeWithTag("calendar_toggle").performClick()
            onNodeWithTag("calendar_next").performClick()
            onNodeWithTag("calendar_day_$due").performClick()
            onNodeWithTag("plan_bill_Internet").assertIsDisplayed()
            onNodeWithText("Internet, €39.90").assertExists()
            capture("plan-bill")

            choosePerson("Alex")
            onNodeWithTag("plan_bill_Internet").assertDoesNotExist()
            choosePerson("no_person")
            onNodeWithTag("plan_bill_Internet").performClick()
            awaitLoadedDestination("expenses_content")
            onNodeWithTag("money_bills").assertIsSelected()
        }

    private fun SkikoComposeUiTest.startApp(theme: String = "LIGHT") {
        ThemePreferences.set(theme)
        setContent { LoomDemoApp() }
        awaitLoadedDestination("home_content")
    }

    private fun SkikoComposeUiTest.awaitSheetDismissed() {
        waitUntil(timeoutMillis = 5_000) {
            onAllNodesWithTag("modal_sheet").fetchSemanticsNodes().isEmpty()
        }
    }

}
