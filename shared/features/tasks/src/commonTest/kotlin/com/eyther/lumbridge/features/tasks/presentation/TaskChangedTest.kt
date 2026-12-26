package com.eyther.lumbridge.features.tasks.presentation

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.tasks.data.fixtures.TaskBatchFixtureDataSource
import com.eyther.lumbridge.features.tasks.data.fixtures.choreFixture
import com.eyther.lumbridge.features.tasks.domain.errors.TaskError
import com.eyther.lumbridge.features.tasks.generated.resources.Res
import com.eyther.lumbridge.features.tasks.generated.resources.task_error_changed
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runCurrent

@OptIn(ExperimentalCoroutinesApi::class)
class TaskChangedTest {
    private val bins = choreFixture(id = "bins")
    private val source = TaskBatchFixtureDataSource(bins).apply {
        updateError = TaskError.Changed()
    }

    @Test
    fun aRefusedEditKeepsWhatWasTypedAndSaysWhy() = runTasksTest(source) { model, _ ->
        model.onEditRequested(bins)
        model.onTitleChanged("Bins and recycling")
        runCurrent()
        source.items.value = AppResult.Success(listOf(bins.copy(completed = true)))
        model.onSaveTask()
        runCurrent()
        assertTrue(model.state.value.showAdd)
        assertEquals("Bins and recycling", model.state.value.title)
        assertEquals(
            TextResource.Resource(Res.string.task_error_changed),
            model.state.value.formError,
        )
        assertTrue(model.state.value.items.single().completed)
    }

    @Test
    fun aRefusedAssignmentLeavesTheChoreAsItWas() = runTasksTest(source) { model, _ ->
        model.onAssignRequested(bins)
        model.onAssignDraftChanged("alex")
        model.onAssignConfirmed()
        runCurrent()
        assertEquals(
            TextResource.Resource(Res.string.task_error_changed),
            model.state.value.error,
        )
        assertEquals(listOf(bins), model.state.value.items)
    }
}
