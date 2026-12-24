package com.eyther.lumbridge.features.tasks.presentation

import androidx.lifecycle.SavedStateHandle
import com.eyther.lumbridge.core.domain.errors.CommonError
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.tasks.data.fixtures.TaskBatchFixtureDataSource
import com.eyther.lumbridge.features.tasks.data.fixtures.choreFixture
import com.eyther.lumbridge.features.tasks.domain.model.TaskRecurrenceDomain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Instant
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus

/** What the chore form keeps when the system closes the app in the background. */
@OptIn(ExperimentalCoroutinesApi::class)
class TaskDraftRestoreTest {
    private val phone = SavedStateHandle()

    @Test
    fun tryingAgainAddsTheSameChoreAndTheNextOneIsNew() {
        val source = TaskBatchFixtureDataSource()
        source.writesFail = true
        runTasksTest(source = source) { model, _ ->
            model.onAddRequested()
            model.onTitleChanged("Descale the kettle")
            model.onSaveTask()
            runCurrent()
            source.writesFail = false
            model.onTitleChanged("Descale the big kettle")
            model.onSaveTask()
            runCurrent()
            model.onAddRequested()
            model.onTitleChanged("Bins out")
            model.onSaveTask()
            runCurrent()

            val (first, second, other) = source.addedTasks
            assertEquals(first.id, second.id)
            assertEquals("Descale the big kettle", second.title)
            assertNotEquals(first.id, other.id)
        }
    }

    @Test
    fun aNewChoreIsNeverAddedTwice() {
        val source = TaskBatchFixtureDataSource()
        source.writesFail = true
        runTasksTest(source = source, savedStateHandle = phone) { model, _ ->
            model.onAddRequested()
            model.onTitleChanged("Descale the kettle")
            model.onSaveTask()
            runCurrent()
        }
        val sent = source.addedTasks.single()

        val saved = closeApp()
        runTasksTest(source = source, savedStateHandle = saved) { model, _ ->
            assertTrue(model.state.value.showAdd)
            assertEquals("Descale the kettle", model.state.value.title)
            model.onSaveTask()
            runCurrent()
            assertEquals(sent.id, source.addedTasks.last().id)
        }
        source.items.value = AppResult.Success(listOf(sent))
        runTasksTest(source = source, savedStateHandle = closeApp()) { model, _ ->
            assertEquals("Descale the kettle", model.state.value.title)
            assertEquals(sent, model.state.value.editingTask)
            model.onTitleChanged("Descale the big kettle")
            model.onSaveTask()
            runCurrent()
            assertEquals(sent.id, source.updatedTasks.single().id)
            assertEquals(2, source.addedTasks.size)
        }
    }

    @Test
    fun aChoreWithoutADayHoldsNoneToCompare() {
        val source = TaskBatchFixtureDataSource(choreFixture(id = "shelf"))
        runTasksTest(source = source, savedStateHandle = phone) { model, _ ->
            model.onEditRequested(choreFixture(id = "shelf"))
            model.onTitleChanged("Fix the shelf")
            runCurrent()
            // The form offers today, but what it kept would differ from tomorrow's otherwise.
            assertNull(model.state.value.chosenDate)
            assertEquals(LocalDate.parse(model.state.value.today), model.state.value.date)
        }
        runTasksTest(source = source, savedStateHandle = closeApp()) { model, _ ->
            assertEquals("Fix the shelf", model.state.value.title)
            assertNull(model.state.value.formNotice)
        }
    }

    @Test
    fun aChangedRepeatKeepsTheDayItWasChosenWith() {
        val chore = choreFixture(id = "bins").copy(dueAt = Instant.parse("2026-11-20T18:00:00Z"))
        val source = TaskBatchFixtureDataSource(chore)
        runTasksTest(source = source, savedStateHandle = phone) { model, _ ->
            model.onEditRequested(chore)
            model.onRecurrenceChanged(TaskRecurrenceDomain.WEEKLY)
            runCurrent()
        }
        // Somebody takes the day away; repeating needs one.
        source.items.value = AppResult.Success(listOf(chore.copy(title = "Bins", dueAt = null)))
        runTasksTest(source = source, savedStateHandle = closeApp()) { model, _ ->
            assertEquals("Bins", model.state.value.title)
            assertTrue(model.state.value.hasDueDate)
            assertEquals(LocalDate(2026, 11, 20), model.state.value.date)
            assertNotNull(model.state.value.formNotice)
        }
    }

    @Test
    fun aChoreForALaterDayStaysOnThatDay() {
        val source = TaskBatchFixtureDataSource()
        var day: LocalDate? = null
        runTasksTest(source = source, savedStateHandle = phone) { model, _ ->
            val later = LocalDate.parse(model.state.value.today).plus(DatePeriod(days = 3))
            day = later
            model.onDaySelected(later)
            model.onAddRequested()
            model.onTitleChanged("Defrost the freezer")
            runCurrent()
        }
        runTasksTest(source = source, savedStateHandle = closeApp()) { model, _ ->
            assertTrue(model.state.value.hasDueDate)
            assertEquals(day, model.state.value.date)
        }
    }

    @Test
    fun addingBeforeTheListIsThereOpensWhatWaits() {
        val chore = choreFixture(id = "shelf")
        val source = TaskBatchFixtureDataSource(chore)
        runTasksTest(source = source, savedStateHandle = phone) { model, _ ->
            model.onAddRequested()
            model.onTitleChanged("Descale the kettle")
            runCurrent()
        }
        source.items.value = AppResult.Failure(CommonError.NoConnection())
        runTasksTest(source = source, savedStateHandle = closeApp()) { model, _ ->
            model.onAddRequested()
            runCurrent()
            assertEquals("Descale the kettle", model.state.value.title)
            source.items.value = AppResult.Success(listOf(chore))
            model.onTitleChanged("Descale the big kettle")
            runCurrent()
            assertEquals("Descale the big kettle", model.state.value.title)
        }
    }

    @Test
    fun addingBeforeTheListIsThereKeepsAnEditWaiting() {
        val chore = choreFixture(id = "shelf")
        val source = TaskBatchFixtureDataSource(chore)
        runTasksTest(source = source, savedStateHandle = phone) { model, _ ->
            model.onEditRequested(chore)
            model.onTitleChanged("Fix the shelf")
            runCurrent()
        }
        source.items.value = AppResult.Failure(CommonError.NoConnection())
        runTasksTest(source = source, savedStateHandle = closeApp()) { model, _ ->
            model.onAddRequested()
            runCurrent()
            assertFalse(model.state.value.showAdd)
            source.items.value = AppResult.Success(listOf(chore))
            advanceTimeBy(301)
            runCurrent()
            assertEquals("Fix the shelf", model.state.value.title)
            assertEquals(chore, model.state.value.editingTask)
        }
    }

    private fun closeApp(): SavedStateHandle =
        SavedStateHandle.createHandle(
            restoredState = phone.savedStateProvider().saveState(),
            defaultState = null,
        )
}
