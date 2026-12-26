package com.eyther.lumbridge.features.tasks.presentation

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.tasks.data.fixtures.TaskBatchFixtureDataSource
import com.eyther.lumbridge.features.tasks.data.fixtures.choreFixture
import com.eyther.lumbridge.features.tasks.domain.model.TaskRecurrenceDomain
import com.eyther.lumbridge.features.tasks.presentation.viewmodel.contracts.TasksState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent

@OptIn(ExperimentalCoroutinesApi::class)
class TaskSelectionTest {
    private val source = TaskBatchFixtureDataSource(
        choreFixture("plants", recurrence = TaskRecurrenceDomain.DAILY),
        choreFixture("oven"),
        choreFixture("sheets"),
        choreFixture("lamp", completed = true),
    )

    private val TasksState.chosen: Set<String>
        get() = selectedTasks.map { it.id }.toSet()

    @Test
    fun selectAllTakesWhatIsOnShowAndASecondTapClearsIt() {
        val open = setOf("plants", "oven", "sheets")
        val done = (1..5).map { choreFixture("done$it", completed = true) }
        val crowded = TaskBatchFixtureDataSource(*open.map { choreFixture(it) }.plus(done).toTypedArray())
        runTasksTest(crowded) { model, _ ->
            model.onSelectionStarted("oven")
            assertEquals(setOf("oven"), model.state.value.chosen)
            model.onSelectAllToggled()
            assertEquals(open + setOf("done1", "done2", "done3"), model.state.value.chosen)
            assertTrue(model.state.value.allSelected)
            model.onCompletedVisibilityChanged(true)
            assertFalse(model.state.value.allSelected)
            model.onSelectAllToggled()
            assertEquals(open + done.map { it.id }, model.state.value.chosen)
            model.onSelectAllToggled()
            assertTrue(model.state.value.chosen.isEmpty())
            assertTrue(model.state.value.selecting)
        }
    }

    @Test
    fun selectionCanStartWithNothingChosen() = runTasksTest(source) { model, _ ->
        model.onSelectionStarted(null)
        assertTrue(model.state.value.selecting)
        assertTrue(model.state.value.chosen.isEmpty())
        model.onSelectionCompleted()
        model.onSelectionRemoved()
        runCurrent()
        assertTrue(source.completedIds.isEmpty())
        assertNull(model.state.value.deleteConfirmation)

        model.onRefresh()
        advanceTimeBy(400)
        runCurrent()
        assertTrue(model.state.value.selecting)
        model.onSelectionToggled("sheets")
        assertEquals(setOf("sheets"), model.state.value.chosen)
    }

    @Test
    fun backLeavesWithoutChangingAnything() = runTasksTest(source) { model, _ ->
        model.onSelectionStarted("oven")
        model.onSelectionToggled("sheets")
        model.onSelectionToggled("oven")
        assertEquals(setOf("sheets"), model.state.value.chosen)
        model.onSelectionClosed()
        assertFalse(model.state.value.selecting)
        assertTrue(model.state.value.chosen.isEmpty())
        assertTrue(source.removedIds.isEmpty() && source.completedIds.isEmpty())
    }

    @Test
    fun aRefreshKeepsTheSelectionButDropsChoresThatAreGone() = runTasksTest(source) { model, _ ->
        model.onSelectionStarted("oven")
        model.onSelectionToggled("sheets")
        source.items.value = AppResult.Success(
            listOf(choreFixture("oven"), choreFixture("attic")),
        )
        model.onRefresh()
        advanceTimeBy(400)
        runCurrent()
        assertTrue(model.state.value.selecting)
        assertEquals(setOf("oven"), model.state.value.chosen)
    }

    @Test
    fun deletingAsksFirstAndKeepsOnlyWhatFailedToTryAgain() = runTasksTest(source) { model, _ ->
        source.failingIds = setOf("sheets")
        model.onSelectionStarted("oven")
        model.onSelectionToggled("sheets")
        model.onSelectionToggled("plants")
        model.onSelectionRemoved()
        assertNotNull(model.state.value.deleteConfirmation)
        assertTrue(source.removedIds.isEmpty())
        val gate = CompletableDeferred<Unit>().also { source.gate = it }
        model.onRemoveTaskConfirmed()
        runCurrent()
        model.onRemoveTaskConfirmed()
        model.onRemoveTaskCancelled()
        model.onSelectionClosed()
        model.onSelectionToggled("oven")
        assertTrue(model.state.value.deleting)
        assertEquals(3, model.state.value.selectedTasks.size)
        gate.complete(Unit)
        runCurrent()
        assertEquals(setOf("plants", "oven", "sheets"), source.removedIds.toSet())
        assertEquals(3, source.removedIds.size)
        assertEquals(setOf("sheets"), model.state.value.chosen)
        assertEquals(setOf("sheets"), model.state.value.shownIds)
        assertNotNull(model.state.value.deleteError)
        assertNotNull(model.state.value.deleteConfirmation)
        assertNull(model.state.value.successMessage)

        source.failingIds = emptySet()
        model.onRemoveTaskConfirmed()
        runCurrent()
        assertNull(model.state.value.deleteConfirmation)
        assertFalse(model.state.value.selecting)
        assertNotNull(model.state.value.successMessage)
    }

    @Test
    fun markDoneCompletesOnlyTheOpenOnesAndKeepsWhatFailed() = runTasksTest(source) { model, _ ->
        source.failingIds = setOf("sheets")
        model.onSelectionStarted("lamp")
        assertFalse(model.state.value.canCompleteSelection)
        model.onSelectAllToggled()
        assertTrue(model.state.value.canCompleteSelection)
        model.onSelectionCompleted()
        model.onSelectionCompleted()
        assertTrue(model.state.value.completingSelection)
        runCurrent()
        assertEquals(listOf("plants", "oven", "sheets").sorted(), source.completedIds.sorted())
        assertEquals(setOf("sheets"), model.state.value.chosen)
        assertNotNull(model.state.value.selectionError)
        assertNotNull(model.state.value.successMessage)

        source.failingIds = emptySet()
        model.onSelectionCompleted()
        runCurrent()
        assertFalse(model.state.value.selecting)
        assertTrue(model.state.value.completingIds.isEmpty())
    }

    @Test
    fun choresThatHadAllChangedAreLoadedAgain() = runTasksTest(source) { model, _ ->
        source.changedIds = setOf("oven", "sheets")
        model.onSelectionStarted("oven")
        model.onSelectionToggled("sheets")
        val loadsBefore = source.loads
        model.onSelectionCompleted()
        advanceTimeBy(400)
        runCurrent()
        assertEquals(loadsBefore + 1, source.loads)
        assertNotNull(model.state.value.selectionError)
        assertNull(model.state.value.successMessage)
    }

    @Test
    fun choresThatCouldNotBeWrittenAreNotLoadedAgain() = runTasksTest(source) { model, _ ->
        source.failingIds = setOf("oven")
        model.onSelectionStarted("oven")
        val loadsBefore = source.loads
        model.onSelectionCompleted()
        advanceTimeBy(400)
        runCurrent()
        assertEquals(loadsBefore, source.loads)
    }
}
