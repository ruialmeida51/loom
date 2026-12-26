package com.eyther.lumbridge.features.tasks.presentation

import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.tasks.data.fixtures.TaskBatchFixtureDataSource
import com.eyther.lumbridge.features.tasks.data.fixtures.choreFixture
import com.eyther.lumbridge.features.tasks.generated.resources.Res
import com.eyther.lumbridge.features.tasks.generated.resources.tasks_delete_done_title
import com.eyther.lumbridge.features.tasks.presentation.viewmodel.contracts.TasksState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Instant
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
        get() = doneRows.map { it.task.id }

    @Test
    fun clearAsksForEveryDoneChoreEvenTheOnesNotUnfolded() = runTasksTest(source) { model, _ ->
        assertEquals(3, model.state.value.doneRows.size)
        model.onDoneCleared()
        assertEquals(deleteTitle(count = 4), model.state.value.deleteConfirmation?.title)
        model.onRemoveTaskCancelled()
        runCurrent()
        assertTrue(source.removedIds.isEmpty())

        model.onDoneCleared()
        model.onRemoveTaskConfirmed()
        runCurrent()
        assertEquals(setOf("bulb", "rug", "lamp", "shelf"), source.removedIds.toSet())
        assertTrue(model.state.value.doneRows.isEmpty())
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
        assertTrue(model.state.value.doneRows.isEmpty())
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
        assertTrue(state.hidesDone)
        assertEquals("undated", state.copy(showCompleted = true).doneIds.last())
    }

    private fun deleteTitle(count: Int): TextResource =
        TextResource.Plural(
            res = Res.plurals.tasks_delete_done_title,
            quantity = count,
            args = listOf(count),
        )
}
