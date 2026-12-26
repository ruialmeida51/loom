package com.eyther.lumbridge.features.tasks.presentation

import com.eyther.lumbridge.core.domain.todayIso
import com.eyther.lumbridge.core.presentation.components.calendar.model.CalendarMarkUi
import com.eyther.lumbridge.core.presentation.theme.LoomTone
import com.eyther.lumbridge.features.dinner.domain.model.DinnerBookDomain
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import com.eyther.lumbridge.features.tasks.data.fixtures.PlanExtrasFixture
import com.eyther.lumbridge.features.tasks.data.fixtures.TaskBatchFixtureDataSource
import com.eyther.lumbridge.features.tasks.data.fixtures.billFixture
import com.eyther.lumbridge.features.tasks.data.fixtures.choreFixture
import com.eyther.lumbridge.features.tasks.data.fixtures.dinnerFixture
import com.eyther.lumbridge.features.tasks.presentation.model.PlanItemUi
import com.eyther.lumbridge.features.tasks.presentation.viewmodel.contracts.TasksState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Instant
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus

@OptIn(ExperimentalCoroutinesApi::class)
class PlanExtrasTest {
    private val tuesday = LocalDate(2026, 12, 22)
    private val state = TasksState(
        items = listOf(
            choreFixture("oven").copy(dueAt = Instant.parse("2026-12-22T09:00:00Z")),
            choreFixture("bins")
                .copy(dueAt = Instant.parse("2026-12-24T09:00:00Z"), assigneeId = "alex"),
        ),
        dinnerBook = DinnerBookDomain(
            days = listOf(
                dinnerFixture(day = LocalDate(2026, 12, 21), cookId = "you"),
                dinnerFixture(day = tuesday, cookId = "alex"),
                dinnerFixture(day = LocalDate(2026, 12, 23), cookId = "you"),
                dinnerFixture(day = LocalDate(2026, 12, 24), cookId = null),
            ),
        ),
        bills = listOf(
            billFixture(id = "rent", nextOn = tuesday),
            billFixture(id = "internet", nextOn = LocalDate(2026, 12, 24)),
            billFixture(id = "water", nextOn = LocalDate(2026, 12, 30)),
        ),
        userId = "you",
        members = listOf(
            MemberDomain("you", "You", "owner"),
            MemberDomain("alex", "Alex", "member"),
        ),
        today = tuesday.toString(),
        loading = false,
    )

    private val List<PlanItemUi>.keys: List<String>
        get() = map { it.key }

    @Test
    fun dinnersAndBillsFollowTheChoresOfTheirDay() {
        assertEquals(
            listOf("chore-oven", "dinner-2026-12-22", "bill-rent-2026-12-22"),
            state.plan.onDay.keys,
        )
        // Yesterday's dinner is over, and the water bill is more than a week away.
        assertEquals(
            listOf(
                "dinner-2026-12-23",
                "chore-bins",
                "dinner-2026-12-24",
                "bill-internet-2026-12-24",
            ),
            state.plan.comingUp.keys,
        )
        assertTrue(state.plan.overdue.isEmpty())
    }

    @Test
    fun onASundayComingUpStillReachesIntoTheNextWeek() {
        val sunday = LocalDate(2026, 12, 27)
        val dinners = listOf(28, 29).map { dinnerFixture(LocalDate(2026, 12, it), cookId = "you") } +
            listOf(3, 4).map { dinnerFixture(LocalDate(2027, 1, it), cookId = "you") }
        val weekend = state.copy(
            items = emptyList(),
            dinnerBook = DinnerBookDomain(days = dinners),
            bills = listOf(
                billFixture(id = "rent", nextOn = LocalDate(2026, 12, 28)),
                billFixture(id = "water", nextOn = LocalDate(2027, 1, 4)),
            ),
            today = sunday.toString(),
            selectedDay = sunday,
            anchorDay = sunday,
        )
        val weekAhead = listOf(
            "dinner-2026-12-28",
            "bill-rent-2026-12-28",
            "dinner-2026-12-29",
            "dinner-2027-01-03",
        )
        assertEquals(sunday, weekend.plan.calendar.weeks.single().last().date)
        assertEquals(LocalDate(2026, 12, 21), weekend.planDates.loaded.start)
        assertEquals(LocalDate(2027, 1, 3), weekend.planDates.loaded.endInclusive)
        assertEquals(weekAhead, weekend.plan.comingUp.keys)

        // Looking back a month takes nothing away from it.
        val november = weekend.copy(anchorDay = LocalDate(2026, 11, 10))
        assertEquals(LocalDate(2027, 1, 3), november.planDates.loaded.endInclusive)
        assertEquals(weekAhead, november.plan.comingUp.keys)
    }

    @Test
    fun aPersonSeesTheDinnersTheyCookAndNoBills() {
        val you = state.copy(personId = "you").plan
        assertTrue(you.onDay.isEmpty())
        assertEquals(listOf("dinner-2026-12-23"), you.comingUp.keys)
        assertEquals(listOf("dinner-2026-12-22"), state.copy(personId = "alex").plan.onDay.keys)
    }

    @Test
    fun aDayHasAtMostOneDotForAllOfThem() {
        val marks = state.plan.calendar.weeks.flatten().associate { it.date to it.marks.toList() }
        assertEquals(listOf(CalendarMarkUi.Kind(LoomTone.MINT), CalendarMarkUi.Other), marks[tuesday])
        assertEquals(listOf(CalendarMarkUi.Other), marks[LocalDate(2026, 12, 23)])
        assertEquals(
            listOf(CalendarMarkUi.Person("alex"), CalendarMarkUi.Other),
            marks[LocalDate(2026, 12, 24)],
        )
    }

    @Test
    fun aBillShowsAgainInLaterMonthsButOnlyOnceInComingUp() {
        val february = state.copy(anchorDay = LocalDate(2027, 2, 10), monthOpen = true).plan
        val days = february.calendar.weeks.flatten().filter { it.marks.isNotEmpty() }.map { it.date }
        assertTrue(LocalDate(2027, 2, 22) in days)
        val later = state.copy(selectedDay = LocalDate(2027, 2, 22)).plan
        assertEquals(listOf("bill-rent-2027-02-22"), later.onDay.keys)

        // December's page of the calendar runs on to 3 January, so it holds the 2nd twice.
        val first = LocalDate(2026, 12, 1)
        val december = state.copy(
            today = first.toString(),
            selectedDay = first,
            anchorDay = first,
            monthOpen = true,
            bills = listOf(billFixture(id = "gym", nextOn = LocalDate(2026, 12, 2))),
        )
        assertEquals(
            listOf("bill-gym-2026-12-02"),
            december.plan.comingUp.keys.filter { it.startsWith("bill") },
        )
    }

    @Test
    fun noneOfThemCanBeChosenOrTicked() {
        val choosing = state.copy(selecting = true)
        assertEquals(setOf("oven", "bins"), choosing.selectableIds.toSet())
    }

    @Test
    fun theyLoadOnlyOnPlanAndOnlyForTheDaysOnShow() {
        val today = LocalDate.parse(todayIso("UTC"))
        val extras = PlanExtrasFixture(
            dinners = listOf(dinnerFixture(day = today, cookId = "you")),
            bills = listOf(billFixture(id = "rent", nextOn = today)),
        )
        runTasksTest(TaskBatchFixtureDataSource(), extras = extras) { model, _ ->
            assertTrue(extras.askedDates.isEmpty())
            assertEquals(0, extras.billLoads)

            model.onPlanShown()
            runCurrent()
            val week = model.state.value.plan.calendar.weeks.single()
            assertEquals(
                listOf(week.first().date to today.plus(DatePeriod(days = 7))),
                extras.askedDates.map { it?.start to it?.endInclusive },
            )
            assertEquals(
                listOf("dinner-$today", "bill-rent-$today"),
                model.state.value.plan.onDay.keys,
            )

            model.onCalendarMoved(forward = true)
            runCurrent()
            assertEquals(2, extras.askedDates.size)
            assertEquals(today, extras.askedDates.last()?.start)
            assertEquals(1, extras.billLoads)

            model.onRefresh()
            advanceTimeBy(400)
            runCurrent()
            assertEquals(3, extras.askedDates.size)
            assertEquals(2, extras.billLoads)
        }
    }

    @Test
    fun oneThatFailsLeavesTheChoresAndTheOtherAlone() {
        val today = LocalDate.parse(todayIso("UTC"))
        val extras = PlanExtrasFixture(
            dinners = listOf(dinnerFixture(day = today, cookId = "you")),
            bills = listOf(billFixture(id = "rent", nextOn = today)),
            dinnersFail = true,
        )
        runTasksTest(TaskBatchFixtureDataSource(choreFixture("oven")), extras = extras) { model, _ ->
            model.onPlanShown()
            runCurrent()
            assertEquals(listOf("bill-rent-$today"), model.state.value.plan.onDay.keys)
            assertEquals(setOf("oven"), model.state.value.shownIds)
            assertNull(model.state.value.displayError)

            extras.dinnersFail = false
            extras.billsFail = true
            model.onRefresh()
            advanceTimeBy(400)
            runCurrent()
            assertEquals(
                listOf("dinner-$today", "bill-rent-$today"),
                model.state.value.plan.onDay.keys,
            )
            assertNull(model.state.value.displayError)
        }
    }
}
