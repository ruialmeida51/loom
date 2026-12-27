package com.eyther.lumbridge.features.tasks.presentation

import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import com.eyther.lumbridge.features.tasks.domain.model.TaskDomain
import com.eyther.lumbridge.features.tasks.domain.model.TaskRecurrenceDomain
import com.eyther.lumbridge.features.tasks.generated.resources.Res
import com.eyther.lumbridge.features.tasks.generated.resources.task_updated
import com.eyther.lumbridge.features.tasks.presentation.viewmodel.contracts.TasksState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Instant
import kotlinx.datetime.LocalDate

class PlanTest {
    private val tuesday = LocalDate(2026, 12, 22)
    private val state = TasksState(
        items = listOf(
            chore(id = "late", dueAt = "2026-12-20T09:00:00Z"),
            chore(id = "plants", dueAt = "2026-12-22T09:00:00Z", TaskRecurrenceDomain.DAILY),
            chore(id = "bins", dueAt = "2026-12-23T09:00:00Z", TaskRecurrenceDomain.WEEKLY)
                .copy(assigneeId = "alex"),
            chore(id = "shelf", dueAt = null),
        ),
        userId = "you",
        members = listOf(
            MemberDomain("you", "You", "owner"),
            MemberDomain("alex", "Alex", "member"),
        ),
        today = "2026-12-22",
        loading = false,
    )

    @Test
    fun everythingOpenAppearsOnceAroundToday() {
        val plan = state.plan
        assertEquals(listOf("chore-late"), plan.overdue.map { it.key })
        assertEquals(listOf("chore-plants"), plan.onDay.map { it.key })
        assertEquals(listOf("chore-bins"), plan.later.map { it.key })
        assertEquals(listOf("chore-shelf"), plan.anytime.map { it.key })
        assertEquals(tuesday, state.selectedDay)
        assertFalse(state.showsReturnToToday)
    }

    @Test
    fun aLaterDayShowsTheTurnsThatFallOnIt() {
        val plan = state.copy(selectedDay = LocalDate(2026, 12, 30)).plan
        assertEquals(
            listOf("repeat-plants-2026-12-30", "repeat-bins-2026-12-30"),
            plan.onDay.map { it.key },
        )
        // The turns due before that day are not shown again under it.
        assertTrue(plan.later.isEmpty())
    }

    @Test
    fun theMonthDotsChoresButNotEveryDayOfADailyChore() {
        val days = state
            .copy(anchorDay = LocalDate(2027, 1, 10), monthOpen = true)
            .plan
            .calendar
            .weeks
            .flatten()
            .associateBy { it.date }
        assertEquals(1, days[LocalDate(2027, 1, 6)]?.dots)
        assertEquals(0, days[LocalDate(2027, 1, 8)]?.dots)
    }

    @Test
    fun onePersonLeavesOutWhatSomebodyElseOrAnyoneDoes() {
        val lamp = chore(id = "lamp", dueAt = null)
        val everything = state.copy(
            items = state.items + lamp.copy(assigneeId = "you") +
                lamp.copy(id = "bulb", assigneeId = "alex", completed = true) +
                lamp.copy(id = "rug", completed = true),
        )
        assertEquals(listOf("bulb", "rug"), everything.shownDoneRows.map { it.task.id })

        val mine = everything.copy(personId = "you")
        assertTrue(mine.plan.overdue.isEmpty())
        assertTrue(mine.plan.later.isEmpty())
        assertEquals(listOf("chore-lamp"), mine.plan.anytime.map { it.key })
        assertTrue(mine.shownDoneRows.isEmpty())

        val alexs = everything.copy(personId = "alex")
        assertEquals(listOf("chore-bins"), alexs.plan.later.map { it.key })
        assertTrue(alexs.plan.anytime.isEmpty())
        assertEquals(listOf("bulb"), alexs.shownDoneRows.map { it.task.id })
        val dotted = alexs.plan.calendar.weeks.flatten().filter { it.dots > 0 }
        assertEquals(listOf(LocalDate(2026, 12, 23)), dotted.map { it.date })
    }

    @Test
    fun youComeFirstAndSomebodyAloneHasNobodyToPick() {
        val turns = state.copy(members = state.members.reversed())
        assertEquals(listOf("you", "alex"), turns.people.map { it.id })
        assertTrue(state.copy(members = state.members.take(1)).people.isEmpty())
    }

    @Test
    fun onePersonFollowsTheTurnsOfAChoreThatGoesRound() {
        val shared = chore(id = "bins", "2026-12-23T09:00:00Z", TaskRecurrenceDomain.WEEKLY)
            .copy(assigneeId = "alex", rotation = listOf("you", "alex"))
        val mine = state.copy(items = listOf(shared), personId = "you")
        assertTrue(mine.plan.later.isEmpty(), "The current turn is Alex's")
        val nextWeek = mine.copy(selectedDay = LocalDate(2026, 12, 30)).plan
        assertEquals(listOf("repeat-bins-2026-12-30"), nextWeek.onDay.map { it.key })
        assertTrue(mine.copy(selectedDay = LocalDate(2027, 1, 6)).plan.onDay.isEmpty())
    }

    @Test
    fun anEmptyPlanSaysSoOnceItHasLoadedWithoutAProblem() {
        val problem = TextResource.Resource(Res.string.task_updated)
        assertFalse(TasksState(loading = true).showEmpty)
        assertTrue(TasksState(loading = false).showEmpty)
        val failed = TasksState(loading = false, loadError = problem)
        assertFalse(failed.showEmpty)
        assertEquals(problem, failed.displayError)
    }

    @Test
    fun aLateChoreWaitsAsOneRow() {
        val plan = state
            .copy(items = listOf(chore("plants", "2026-12-19T09:00:00Z", TaskRecurrenceDomain.DAILY)))
            .plan
        assertEquals(listOf("chore-plants"), plan.overdue.map { it.key })
        assertTrue(plan.onDay.isEmpty())
    }

    @Test
    fun aPastDayIsFollowedByTodayAndEveryDayAfterIt() {
        val sunday = LocalDate(2026, 12, 20)
        val plan = state.copy(selectedDay = sunday).plan
        assertEquals(
            listOf(sunday, tuesday, LocalDate(2026, 12, 23)),
            plan.days.map { it.day.date },
        )
        assertEquals(listOf("chore-late"), plan.onDay.map { it.key })
        assertTrue(plan.overdue.isEmpty(), "It already shows under its own day")
    }

    @Test
    fun theChosenDayIsNamedEvenWithNothingOnIt() {
        val plan = state.copy(items = state.items.filter { it.id == "bins" }).plan
        assertEquals(listOf(tuesday, LocalDate(2026, 12, 23)), plan.days.map { it.day.date })
        assertTrue(plan.days.first().empty)
        assertFalse(plan.empty)
    }

    @Test
    fun aChoreBeforeTheChosenDayStillLeavesSomethingToDo() {
        val plan = state
            .copy(
                items = listOf(chore("bins", "2026-12-23T09:00:00Z")),
                selectedDay = LocalDate(2026, 12, 29),
            )
            .plan
        assertTrue(plan.days.single().empty)
        assertFalse(plan.empty)
    }

    private fun chore(
        id: String,
        dueAt: String?,
        recurrence: TaskRecurrenceDomain = TaskRecurrenceDomain.NONE,
    ) =
        TaskDomain(
            id = id,
            title = id,
            dueAt = dueAt?.let { Instant.parse(it) },
            recurrence = recurrence,
            completed = false,
        )
}
