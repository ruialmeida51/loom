package com.eyther.lumbridge.features.tasks.presentation

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.tasks.data.fixtures.TaskBatchFixtureDataSource
import com.eyther.lumbridge.features.tasks.data.fixtures.choreFixture
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent

@OptIn(ExperimentalCoroutinesApi::class)
class TaskSwipeTest {
    private val source = TaskBatchFixtureDataSource(
        choreFixture("plants"),
        choreFixture("oven"),
        choreFixture("sheets"),
    )

    @Test
    fun undoBringsTheRowBackWithoutAskingTheServer() = runTasksTest(source) { model, _ ->
        model.onTaskSwiped("oven")
        assertEquals(setOf("plants", "sheets"), model.state.value.shownIds)
        assertNotNull(model.state.value.undoMessage)
        advanceTimeBy(4_900)
        runCurrent()
        model.onUndo()
        assertEquals(setOf("plants", "oven", "sheets"), model.state.value.shownIds)
        assertNull(model.state.value.undoMessage)
        advanceTimeBy(10_000)
        runCurrent()
        assertTrue(source.removedIds.isEmpty())
    }

    @Test
    fun theChoreIsDeletedOnceUndoRunsOutAndNeverFlashesBack() =
        runTasksTest(source) { model, _ ->
            model.onTaskSwiped("oven")
            model.onRefresh()
            advanceTimeBy(400)
            runCurrent()
            assertTrue("oven" !in model.state.value.shownIds)
            assertTrue(source.removedIds.isEmpty())
            val gate = CompletableDeferred<Unit>().also { source.gate = it }
            advanceTimeBy(5_000)
            runCurrent()
            assertEquals(listOf("oven"), source.removedIds)
            assertNull(model.state.value.undoMessage)
            assertTrue("oven" !in model.state.value.shownIds)
            gate.complete(Unit)
            // A read that started before the deletion still carries the chore.
            source.items.value = AppResult.Success(
                listOf(choreFixture("oven"), choreFixture("plants")),
            )
            runCurrent()
            assertEquals(setOf("plants"), model.state.value.shownIds)
        }

    @Test
    fun aSecondSwipeSettlesTheFirstAndGetsItsOwnUndo() = runTasksTest(source) { model, _ ->
        model.onTaskSwiped("oven")
        advanceTimeBy(3_000)
        runCurrent()
        model.onTaskSwiped("sheets")
        runCurrent()
        assertEquals(listOf("oven"), source.removedIds)
        advanceTimeBy(3_000)
        runCurrent()
        assertNotNull(model.state.value.undoMessage)
        model.onUndo()
        advanceTimeBy(6_000)
        runCurrent()
        assertEquals(listOf("oven"), source.removedIds)
        assertEquals(setOf("plants", "sheets"), model.state.value.shownIds)
    }

    @Test
    fun tickingAnotherChoreSettlesTheSwipedOneSoItsMessageShows() =
        runTasksTest(source) { model, _ ->
            model.onTaskSwiped("oven")
            model.onCompleteTask(model.state.value.items.first { it.id == "sheets" })
            runCurrent()
            assertEquals(listOf("oven"), source.removedIds)
            assertNull(model.state.value.undoMessage)
            assertNotNull(model.state.value.successMessage)
        }

    @Test
    fun aConfirmedDeletionSettlesTheSwipedOneToo() = runTasksTest(source) { model, _ ->
        model.onTaskSwiped("oven")
        model.onRemoveTask("sheets")
        assertTrue(source.removedIds.isEmpty())
        model.onRemoveTaskConfirmed()
        runCurrent()
        assertEquals(listOf("oven", "sheets"), source.removedIds)
        assertEquals(setOf("plants"), model.state.value.shownIds)
    }

    @Test
    fun leavingTheScreenDeletesAtOnce() = runTasksTest(source) { model, _ ->
        model.onTaskSwiped("oven")
        model.onDismissUndo()
        runCurrent()
        assertEquals(listOf("oven"), source.removedIds)
        advanceTimeBy(6_000)
        runCurrent()
        assertEquals(1, source.removedIds.size)
    }

    @Test
    fun aClosedScreenStillDeletesAndFinishesTheWrite() = runTasksTest(source) { model, store ->
        val gate = CompletableDeferred<Unit>().also { source.gate = it }
        source.failingIds = setOf("oven")
        model.onTaskSwiped("oven")
        store.clear()
        assertEquals(listOf("oven"), source.removedIds)
        gate.complete(Unit)
        runCurrent()
        // Only a write that ran to its end can report the failure.
        assertNotNull(model.state.value.error)
    }

    @Test
    fun aFailedDeletionBringsTheRowBackWithItsError() = runTasksTest(source) { model, _ ->
        source.failingIds = setOf("oven")
        model.onTaskSwiped("oven")
        advanceTimeBy(5_001)
        runCurrent()
        assertTrue("oven" in model.state.value.shownIds)
        assertNotNull(model.state.value.displayError)
    }
}
