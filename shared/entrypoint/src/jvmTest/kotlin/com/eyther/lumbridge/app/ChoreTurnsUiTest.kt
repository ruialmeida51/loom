package com.eyther.lumbridge.app

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.runSkikoComposeUiTest
import com.eyther.lumbridge.app.demo.LoomDemoApp
import com.eyther.lumbridge.app.testutil.awaitLoadedDestination
import com.eyther.lumbridge.app.testutil.capture
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class ChoreTurnsUiTest {
    @Test
    fun aRotatingChoreShowsWhoseTurnItIsAndPassesItOn() =
        runSkikoComposeUiTest(size = Size(440f, 900f)) {
            startTasks()
            onNode(isTurnOf("Alex")).assertExists()
            onNodeWithText("Take the recycling out").performClick()
            onNodeWithText("Takes turns, Alex is next").assertExists()
            capture("task-edit-turns")
            onNodeWithText("Cancel").performClick()
            waitUntil(timeoutMillis = 5000) {
                onAllNodesWithTag("modal_sheet").fetchSemanticsNodes().isEmpty()
            }
            onNodeWithContentDescription("Take the recycling out").performClick()
            waitUntil(timeoutMillis = 5000) {
                onAllNodes(isTurnOf("Sam")).fetchSemanticsNodes().isNotEmpty()
            }
        }

    @Test
    fun aNewChoreCanTakeTurnsAndTheMenuShowsOnePersonsChores() =
        runSkikoComposeUiTest(size = Size(440f, 900f)) {
            startTasks()
            onNodeWithTag("add_task").performClick()
            onNodeWithTag("task_title").performTextInput("Clean the bathroom")
            onNodeWithTag("task_who").performClick()
            onNodeWithTag("task_take_turns").assertDoesNotExist()
            onNodeWithTag("task_assignee_You").performClick()
            onNodeWithTag("task_repeat").performClick()
            onNodeWithText("Every week").performClick()
            onNodeWithTag("task_who").performClick()
            capture("task-who-menu")
            onNodeWithTag("task_take_turns").performClick()
            onNodeWithText("Takes turns, you go first").assertExists()
            capture("task-form-turns")
            onNodeWithTag("save_task").performClick()
            waitUntil(timeoutMillis = 5000) {
                onAllNodesWithText("Every week, takes turns").fetchSemanticsNodes().isNotEmpty()
            }
            choosePerson("You")
            waitUntil(timeoutMillis = 5000) {
                onAllNodesWithText("Take the recycling out").fetchSemanticsNodes().isEmpty()
            }
            onNodeWithText("Clean the bathroom").assertExists()
            capture("plan-person")
            choosePerson("Alex")
            onNodeWithText("Take the recycling out").assertExists()
            onNodeWithText("Clean the bathroom").assertDoesNotExist()
            choosePerson("no_person")
            onNodeWithText("Clean the bathroom").assertExists()
        }

    @Test
    fun aTaskCanBeEditedAfterItIsCreated() =
        runSkikoComposeUiTest(size = Size(440f, 900f)) {
            startTasks()
            onNodeWithText("Take the recycling out").performClick()
            onNodeWithText("Edit chore").assertExists()
            onNodeWithTag("task_title").performTextReplacement("Take the recycling and glass out")
            capture("task-edit-light")
            onNodeWithTag("save_task").performClick()
            waitUntil(timeoutMillis = 5000) {
                onAllNodesWithText("Take the recycling and glass out").fetchSemanticsNodes().isNotEmpty()
            }
            // Still the same chore: its turns carry over rather than starting a new task.
            onNodeWithText("takes turns", substring = true).assertExists()
            onAllNodesWithText("Take the recycling out").fetchSemanticsNodes().isEmpty().let(::check)
        }

    private fun isTurnOf(name: String): SemanticsMatcher =
        hasText("Take the recycling out") and hasContentDescription(name)

    private fun ComposeUiTest.startTasks() {
        setContent { LoomDemoApp() }
        waitUntil(timeoutMillis = 10_000) {
            onAllNodesWithTag("home_content").fetchSemanticsNodes().isNotEmpty()
        }
        onNodeWithTag("navigation_plan").performClick()
        awaitLoadedDestination(tag = "tasks_content")
        waitUntil(timeoutMillis = 5000) {
            onAllNodesWithText("takes turns", substring = true).fetchSemanticsNodes().isNotEmpty()
        }
    }
}
