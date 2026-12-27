package com.eyther.lumbridge.features.tasks.presentation

import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import com.eyther.lumbridge.features.tasks.data.fixtures.MemberFixtureDataSource
import com.eyther.lumbridge.features.tasks.data.fixtures.TaskBatchFixtureDataSource
import com.eyther.lumbridge.features.tasks.data.fixtures.choreFixture
import com.eyther.lumbridge.features.tasks.domain.model.TaskRecurrenceDomain
import com.eyther.lumbridge.features.tasks.presentation.components.offeredDays
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runCurrent
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

/** What the chore form offers beside Save: its dots, its days and its turns. */
@OptIn(ExperimentalCoroutinesApi::class)
class TaskFormActionsTest {
    private val oven = choreFixture("oven")
    private val source = TaskBatchFixtureDataSource(oven, choreFixture("sheets"))

    @Test
    fun markingDoneClosesTheFormAndTicksTheChoreAsItWas() = runTasksTest(source) { model, _ ->
        model.onEditRequested(oven)
        model.onTitleChanged("Not saved")
        model.onEditedTaskCompleted()
        runCurrent()
        assertFalse(model.state.value.showAdd)
        assertNull(model.state.value.editingTask)
        assertEquals(listOf("oven"), source.completedIds)
        assertTrue(source.updatedTasks.isEmpty())
        assertNotNull(model.state.value.successMessage)
    }

    @Test
    fun selectingMoreStartsWithTheChoreOfTheForm() = runTasksTest(source) { model, _ ->
        model.onEditRequested(oven)
        model.onEditedTaskSelected()
        runCurrent()
        assertFalse(model.state.value.showAdd)
        assertTrue(model.state.value.selecting)
        assertEquals(setOf("oven"), model.state.value.selectedIds.toSet())
    }

    @Test
    fun deletingFromTheFormStillAsksFirst() = runTasksTest(source) { model, _ ->
        model.onEditRequested(oven)
        model.onEditedTaskRemoved()
        runCurrent()
        assertFalse(model.state.value.showAdd)
        assertTrue(source.removedIds.isEmpty())
        assertNotNull(model.state.value.deleteConfirmation)
        model.onRemoveTaskConfirmed()
        runCurrent()
        assertEquals(listOf("oven"), source.removedIds)
    }

    @Test
    fun aNewChoreHasNothingToActOn() = runTasksTest(source) { model, _ ->
        model.onAddRequested()
        model.onEditedTaskCompleted()
        model.onEditedTaskRemoved()
        runCurrent()
        assertTrue(model.state.value.showAdd)
        assertTrue(source.completedIds.isEmpty())
        assertNull(model.state.value.deleteConfirmation)
    }

    @Test
    fun turnsStartWithTheUserUnlessSomebodyWasChosen() {
        val home = MemberFixtureDataSource(
            members = listOf(
                MemberDomain("you", "You", "owner"),
                MemberDomain("alex", "Alex", "member"),
            ),
        )
        runTasksTest(source, members = home) { model, _ ->
            model.onAddRequested()
            model.onRecurrenceChanged(TaskRecurrenceDomain.WEEKLY)
            model.onTakesTurnsChanged(true)
            runCurrent()
            assertEquals("you", model.state.value.assigneeId)

            model.onAssigneeChanged("alex")
            model.onTakesTurnsChanged(false)
            model.onTakesTurnsChanged(true)
            runCurrent()
            assertEquals("alex", model.state.value.assigneeId)
        }
    }

    @Test
    fun aReminderPicksADayAndCanBeTakenAway() = runTasksTest(source) { model, _ ->
        model.onAddRequested()
        model.onReminderChanged(LocalTime(18, 0))
        runCurrent()
        assertTrue(model.state.value.hasDueDate)
        assertTrue(model.state.value.notificationEnabled)
        assertEquals(LocalTime(18, 0), model.state.value.time)

        model.onReminderChanged(null)
        runCurrent()
        assertTrue(model.state.value.hasDueDate)
        assertFalse(model.state.value.notificationEnabled)
    }

    @Test
    fun theDayAlreadyChosenIsAmongThoseOffered() {
        val today = LocalDate(2026, 12, 22)
        val usual = offeredDays(today = today, chosen = null)
        val nextWeek = LocalDate(2026, 12, 30)
        assertEquals(usual, offeredDays(today = today, chosen = today))
        assertEquals(usual + nextWeek, offeredDays(today = today, chosen = nextWeek))
    }
}
