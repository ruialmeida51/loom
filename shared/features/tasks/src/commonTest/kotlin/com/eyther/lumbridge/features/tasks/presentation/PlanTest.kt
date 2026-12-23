package com.eyther.lumbridge.features.tasks.presentation

import com.eyther.lumbridge.core.presentation.components.calendar.model.CalendarMarkUi
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.core.presentation.theme.LoomTone
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import com.eyther.lumbridge.features.tasks.data.fixtures.billFixture
import com.eyther.lumbridge.features.tasks.domain.model.TaskDomain
import com.eyther.lumbridge.features.tasks.domain.model.TaskRecurrenceDomain
import com.eyther.lumbridge.features.tasks.generated.resources.Res
import com.eyther.lumbridge.features.tasks.generated.resources.task_updated
import com.eyther.lumbridge.features.tasks.presentation.model.PlanItemUi
import com.eyther.lumbridge.features.tasks.presentation.model.PlanKindUi
import com.eyther.lumbridge.features.tasks.presentation.viewmodel.contracts.TasksState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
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
        bills = listOf(billFixture(id = "internet", nextOn = LocalDate(2026, 12, 24))),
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
        assertEquals(
            listOf("chore-bins", "bill-internet-2026-12-24"),
            plan.comingUp.map { it.key },
        )
        assertEquals(listOf("chore-shelf"), plan.anytime.map { it.key })
        assertFalse(state.showsReturnToToday)
    }

    @Test
    fun aLaterDayShowsTheTurnsThatFallOnIt() {
        val plan = state.copy(selectedDay = LocalDate(2026, 12, 30)).plan
        assertEquals(
            listOf("repeat-plants-2026-12-30", "repeat-bins-2026-12-30"),
            plan.onDay.map { it.key },
        )
        assertTrue(plan.comingUp.any { it.key == "chore-plants" })
    }

    @Test
    fun theMonthDotsChoresAndBillsButNotEveryDayOfADailyChore() {
        val days = state
            .copy(anchorDay = LocalDate(2027, 1, 10), monthOpen = true)
            .plan
            .calendar
            .weeks
            .flatten()
            .associateBy { it.date }
        assertEquals(listOf(CalendarMarkUi.Person(memberId = "alex")), days[LocalDate(2027, 1, 6)]?.marks?.toList())
        assertEquals(listOf(CalendarMarkUi.Kind(tone = LoomTone.SKY)), days[LocalDate(2027, 1, 24)]?.marks?.toList())
        assertEquals(emptyList(), days[LocalDate(2027, 1, 8)]?.marks?.toList())
    }

    @Test
    fun filtersNarrowWhatIsShown() {
        val bills = state.copy(kind = PlanKindUi.BILLS).plan
        assertEquals(listOf("bill-internet-2026-12-24"), bills.comingUp.map { it.key })
        assertTrue(bills.overdue.isEmpty() && bills.onDay.isEmpty() && bills.anytime.isEmpty())

        val mine = state.copy(onlyMine = true).plan
        assertTrue(mine.comingUp.all { it is PlanItemUi.Bill })
        assertTrue(mine.anytime.isEmpty())
    }

    @Test
    fun onlyMineFollowsTheTurnsOfAChoreThatGoesRound() {
        val shared = chore(id = "bins", "2026-12-23T09:00:00Z", TaskRecurrenceDomain.WEEKLY)
            .copy(assigneeId = "alex", rotation = listOf("you", "alex"))
        val mine = state.copy(items = listOf(shared), bills = emptyList(), onlyMine = true)
        assertTrue(mine.plan.comingUp.isEmpty(), "The current turn is Alex's")
        val nextWeek = mine.copy(selectedDay = LocalDate(2026, 12, 30)).plan
        assertEquals(listOf("repeat-bins-2026-12-30"), nextWeek.onDay.map { it.key })
        assertTrue(mine.copy(selectedDay = LocalDate(2027, 1, 6)).plan.onDay.isEmpty())
    }

    @Test
    fun anEmptyPlanWaitsForTheBillsBeforeItSaysSo() {
        val offline = TextResource.Resource(Res.string.task_updated)
        val empty = TasksState(loading = false)
        assertFalse(empty.showEmpty)
        assertTrue(empty.copy(billsLoaded = true).showEmpty)
        val failed = empty.copy(billsError = offline)
        assertFalse(failed.showEmpty)
        assertEquals(offline, failed.displayError)
        assertNull(state.copy(billsError = offline).displayError)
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
    fun withNoBillsThereIsNothingToFilterByKind() {
        assertTrue(state.showsKinds)
        assertFalse(state.copy(bills = emptyList()).showsKinds)
        assertEquals(tuesday, state.selectedDay)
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
