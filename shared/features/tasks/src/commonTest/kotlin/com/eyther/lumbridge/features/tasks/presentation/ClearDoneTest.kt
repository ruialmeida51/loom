package com.eyther.lumbridge.features.tasks.presentation

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.tasks.data.fixtures.TaskBatchFixtureDataSource
import com.eyther.lumbridge.features.tasks.data.fixtures.choreFixture
import com.eyther.lumbridge.features.tasks.generated.resources.Res
import com.eyther.lumbridge.features.tasks.generated.resources.tasks_delete_done_title
import com.eyther.lumbridge.features.tasks.generated.resources.tasks_deleted
import com.eyther.lumbridge.features.tasks.presentation.viewmodel.contracts.TasksState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Instant
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runCurrent

@OptIn(ExperimentalCoroutinesApi::class)
class ClearDoneTest {
    private val source = TaskBatchFixtureDataSource(
        choreFixture("oven"),
        choreFixture("bulb", completed = true).copy(assigneeId = "alex"),
        choreFixture("rug", completed = true).copy(assigneeId = "alex"),
        choreFixture("lamp", completed = true).copy(assigneeId = "you"),
        choreFixture("shelf", completed = true),
    )

    private val TasksState.doneIds: List<String>
        get() = shownDoneRows.map { it.task.id }

    @Test
    fun clearAsksForEveryDoneChoreEvenTheOnesNotUnfolded() = runTasksTest(source) { model, _ ->
        assertEquals(3, model.state.value.shownDoneRows.size)
        model.onDoneCleared()
        assertEquals(deleteTitle(count = 4), model.state.value.deleteConfirmation?.title)
        model.onRemoveTaskCancelled()
        runCurrent()
        assertTrue(source.removedIds.isEmpty())

        model.onDoneCleared()
        model.onRemoveTaskConfirmed()
        runCurrent()
        assertEquals(setOf("bulb", "rug", "lamp", "shelf"), source.removedIds.toSet())
        assertTrue(model.state.value.shownDoneRows.isEmpty())
        assertEquals(setOf("oven"), model.state.value.shownIds)
        assertNotNull(model.state.value.successMessage)
    }

    @Test
    fun withAPersonChosenOnlyTheirDoneChoresGo() = runTasksTest(source) { model, _ ->
        model.onPersonSelected("alex")
        model.onDoneCleared()
        assertEquals(deleteTitle(count = 2), model.state.value.deleteConfirmation?.title)
        model.onRemoveTaskConfirmed()
        runCurrent()
        assertEquals(setOf("bulb", "rug"), source.removedIds.toSet())
        model.onPersonSelected(null)
        assertEquals(setOf("lamp", "shelf"), model.state.value.doneIds.toSet())
    }

    @Test
    fun whatCouldNotBeClearedStaysInTheQuestionToTryAgain() = runTasksTest(source) { model, _ ->
        source.failingIds = setOf("rug")
        model.onDoneCleared()
        model.onRemoveTaskConfirmed()
        runCurrent()
        assertEquals(listOf("rug"), model.state.value.doneIds)
        assertNotNull(model.state.value.deleteError)
        assertNull(model.state.value.successMessage)

        source.failingIds = emptySet()
        model.onRemoveTaskConfirmed()
        runCurrent()
        assertNull(model.state.value.deleteConfirmation)
        assertTrue(model.state.value.shownDoneRows.isEmpty())
    }

    @Test
    fun aChoreReopenedMeanwhileStaysAndIsNotCounted() = runTasksTest(source) { model, _ ->
        source.changedIds = setOf("rug", "lamp")
        source.gate = CompletableDeferred()
        model.onDoneCleared()
        model.onRemoveTaskConfirmed()
        runCurrent()
        val loads = source.loads
        source.items.value = AppResult.Success(
            listOf(choreFixture("oven"), choreFixture("rug"), choreFixture("lamp")),
        )
        source.gate?.complete(Unit)
        runCurrent()

        assertEquals(setOf("bulb", "rug", "lamp", "shelf"), source.clearedIds.toSet())
        assertNull(model.state.value.deleteConfirmation)
        assertEquals(setOf("oven", "rug", "lamp"), model.state.value.shownIds)
        assertEquals(deletedMessage(count = 2), model.state.value.successMessage)
        assertNull(model.state.value.displayError)
        assertEquals(loads + 1, source.loads)
    }

    @Test
    fun whenAllWereReopenedNothingIsSaidToBeDeleted() = runTasksTest(source) { model, _ ->
        source.changedIds = setOf("bulb", "rug", "lamp", "shelf")
        model.onDoneCleared()
        model.onRemoveTaskConfirmed()
        runCurrent()
        assertNull(model.state.value.deleteConfirmation)
        assertNull(model.state.value.successMessage)
        assertNotNull(model.state.value.displayError)
        assertEquals(2, source.loads)
    }

    @Test
    fun doneChoresPickedByHandAreDeletedWhateverHappenedToThem() =
        runTasksTest(source) { model, _ ->
            model.onSelectionStarted("bulb")
            model.onSelectionRemoved()
            model.onRemoveTaskConfirmed()
            runCurrent()
            assertEquals(listOf("bulb"), source.removedIds)
            assertTrue(source.clearedIds.isEmpty())
        }

    @Test
    fun aSwipedAwayChoreIsNotCountedAndIsStillDeleted() = runTasksTest(source) { model, _ ->
        model.onTaskSwiped("shelf")
        model.onDoneCleared()
        assertEquals(deleteTitle(count = 3), model.state.value.deleteConfirmation?.title)
        model.onRemoveTaskConfirmed()
        runCurrent()
        assertEquals(setOf("bulb", "rug", "lamp", "shelf"), source.removedIds.toSet())
        assertEquals(4, source.removedIds.size)
    }

    @Test
    fun theLatestDoneChoresShowFirst() {
        val done = (1..5).map { day ->
            choreFixture("day$day", completed = true)
                .copy(dueAt = Instant.parse("2026-12-0${day}T10:00:00Z"))
        }
        val state = TasksState(items = done + choreFixture("undated", completed = true))
        assertEquals(listOf("day5", "day4", "day3"), state.doneIds)
        assertTrue(state.hasMoreDone)
        assertEquals("undated", state.copy(showAllDone = true).doneIds.last())
    }

    private fun deletedMessage(count: Int): TextResource =
        TextResource.Plural(
            res = Res.plurals.tasks_deleted,
            quantity = count,
            args = listOf(count),
        )

    private fun deleteTitle(count: Int): TextResource =
        TextResource.Plural(
            res = Res.plurals.tasks_delete_done_title,
            quantity = count,
            args = listOf(count),
        )
}
