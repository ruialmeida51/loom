package com.eyther.lumbridge.features.tasks.domain

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import com.eyther.lumbridge.features.tasks.data.fixtures.TaskCreationFixtureDataSource
import com.eyther.lumbridge.features.tasks.domain.errors.TaskError
import com.eyther.lumbridge.features.tasks.domain.model.TaskDomain
import com.eyther.lumbridge.features.tasks.domain.model.TaskRecurrenceDomain
import com.eyther.lumbridge.features.tasks.domain.usecase.AddTaskUseCase
import com.eyther.lumbridge.features.tasks.domain.usecase.UpdateTaskUseCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

class TaskTurnsTest {
    private val context = HouseholdContextDomain(
        id = "home",
        userId = "you",
        name = "Home",
        currency = "EUR",
        timeZone = "UTC",
    )
    private val bins =
        TaskDomain(
            id = "bins",
            title = "Bins out",
            dueAt = null,
            recurrence = TaskRecurrenceDomain.WEEKLY,
            completed = false,
            assigneeId = "alex",
            rotation = listOf("you", "alex", "sam"),
        )

    @Test
    fun turnsGoRoundInOrderAndSkipPeopleWhoLeft() {
        assertEquals("sam", bins.nextAssignee(setOf("you", "alex", "sam")))
        assertEquals("you", bins.copy(assigneeId = "sam").nextAssignee(setOf("you", "alex", "sam")))
        assertEquals("you", bins.nextAssignee(setOf("you", "alex")))
        assertNull(bins.copy(rotation = emptyList()).nextAssignee(setOf("you", "alex")))
    }

    @Test
    fun everyoneTakesTurnsStartingWithTheChosenPerson() {
        assertEquals(
            listOf("you", "alex", "sam"),
            TaskDomain.rotationFor("sam", takesTurns = true, memberIds = listOf("you", "alex", "sam")),
        )
        assertEquals(
            emptyList(),
            TaskDomain.rotationFor(null, takesTurns = true, memberIds = listOf("you", "alex")),
        )
    }

    @Test
    fun turnsStayAsTheyAreWhileTheirPersonIsNotAMember() = runTest {
        val source = TaskCreationFixtureDataSource()
        // Nobody has loaded yet, and then the person whose turn it is has left.
        listOf(emptyList(), listOf("you", "sam")).forEach { memberIds ->
            val result = update(source, assigneeId = "alex", memberIds = memberIds)
            assertEquals(
                bins.rotation,
                assertIs<AppResult.Success<TaskDomain>>(result).value.rotation,
            )
        }
    }

    @Test
    fun onlyRepeatingTasksTakeTurns() = runTest {
        val source = TaskCreationFixtureDataSource()
        val add = AddTaskUseCase(taskDataSource = source, context = context)
        val once =
            add(
                id = "chore",
                title = "Fix shelf",
                date = LocalDate(2026, 11, 26),
                time = LocalTime(18, 0),
                recurrence = TaskRecurrenceDomain.NONE,
                assigneeId = "alex",
                takesTurns = true,
                memberIds = listOf("you", "alex"),
            )
        assertIs<TaskError.InvalidAssignee>(assertIs<AppResult.Failure>(once).error)
        val weekly =
            add(
                id = "chore",
                title = "Bins out",
                date = LocalDate(2026, 11, 26),
                time = LocalTime(18, 0),
                recurrence = TaskRecurrenceDomain.WEEKLY,
                assigneeId = "alex",
                takesTurns = true,
                memberIds = listOf("you", "alex"),
            )
        assertEquals(listOf("you", "alex"), assertIs<AppResult.Success<TaskDomain>>(weekly).value.rotation)

        val assigned = update(source, assigneeId = null, memberIds = listOf("you"))
        val task = assertIs<AppResult.Success<TaskDomain>>(assigned).value
        assertNull(task.assigneeId)
        assertEquals(emptyList(), task.rotation)
    }

    /** Saves the bins as a chore everyone takes turns with. */
    private suspend fun update(
        source: TaskCreationFixtureDataSource,
        assigneeId: String?,
        memberIds: List<String>,
    ): AppResult<TaskDomain> =
        UpdateTaskUseCase(taskDataSource = source, context = context)(
            task = bins,
            title = bins.title,
            date = LocalDate(2026, 11, 26),
            time = LocalTime(18, 0),
            recurrence = bins.recurrence,
            notificationEnabled = false,
            assigneeId = assigneeId,
            takesTurns = true,
            memberIds = memberIds,
        )
}
