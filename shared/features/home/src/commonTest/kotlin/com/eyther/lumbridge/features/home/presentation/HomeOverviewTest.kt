package com.eyther.lumbridge.features.home.presentation

import com.eyther.lumbridge.features.expenses.domain.model.ExpenseCategoryDomain
import com.eyther.lumbridge.features.expenses.domain.model.RecurringExpenseDomain
import com.eyther.lumbridge.features.feed.domain.model.ArticleDomain
import com.eyther.lumbridge.features.home.domain.model.HomeShoppingDomain
import com.eyther.lumbridge.features.home.presentation.model.HomeBalanceStatusUi
import com.eyther.lumbridge.features.home.presentation.model.HomeFirstStepUi
import com.eyther.lumbridge.features.home.presentation.model.HomeNextRowUi
import com.eyther.lumbridge.features.home.presentation.viewmodel.contracts.HomeState
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import com.eyther.lumbridge.features.tasks.domain.model.TaskDomain
import com.eyther.lumbridge.features.tasks.domain.model.TaskRecurrenceDomain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Instant
import kotlinx.datetime.LocalDate

class HomeOverviewTest {

    @Test
    fun todayIsKeptApartFromChoresAndBillsStillToCome() {
        val home = home(
            tasks = listOf(
                task(id = "late", dueAt = "2026-12-20T10:00:00Z"),
                task(id = "tomorrow", dueAt = "2026-12-23T08:00:00Z"),
                task(id = "next week", dueAt = "2026-12-29T09:00:00Z"),
                task(id = "any time", dueAt = null),
            ),
            nextBill = bill(nextOn = "2026-12-23"),
        )

        assertEquals(listOf("late"), home.next.dueToday.map { it.name() })
        assertEquals(
            listOf("tomorrow", "Internet", "next week"),
            home.next.comingUp.map { it.name() },
        )
        assertEquals(1, home.choresLeft)
    }

    @Test
    fun aDayWithNothingToDoHasNoTodaySection() {
        val home = home(tasks = listOf(task(id = "tomorrow", dueAt = "2026-12-23T08:00:00Z")))

        assertEquals(0, home.next.dueToday.size)
        assertEquals(0, home.choresLeft)
    }

    @Test
    fun aBusyDayKeepsRoomForTheBillThatIsDue() {
        val home = home(
            tasks = List(6) { index -> task(id = "$index", dueAt = "2026-12-22T1$index:00:00Z") },
            nextBill = bill(nextOn = "2026-12-22"),
        )

        assertEquals(listOf("0", "1", "2", "Internet"), home.next.dueToday.map { it.name() })
    }

    @Test
    fun aBillMoreThanAWeekAwayStaysInMoney() {
        assertEquals(1, home(nextBill = bill(nextOn = "2026-12-29")).next.comingUp.size)
        assertEquals(0, home(nextBill = bill(nextOn = "2026-12-30")).next.comingUp.size)
    }

    @Test
    fun aBusyDayStopsAtFourRowsButCountsEveryChoreOfTheDay() {
        val home = home(
            tasks = List(6) { index -> task(id = "$index", dueAt = "2026-12-22T1$index:00:00Z") },
        )

        assertEquals(4, home.next.dueToday.size)
        assertEquals(6, home.choresLeft)
    }

    @Test
    fun theBalanceNamesEveryoneItSettlesWith() {
        val owed = home(balances = mapOf("rui" to 3_000L, "alex" to -2_000L, "sam" to -1_000L))
        assertEquals(HomeBalanceStatusUi.OWED, owed.balance?.status)
        assertEquals(setOf<String?>("Alex", "Sam"), owed.balance?.people?.toSet())

        val owes = home(balances = mapOf("rui" to -500L, "gone" to 500L))
        assertEquals(HomeBalanceStatusUi.OWES, owes.balance?.status)
        assertEquals(listOf<String?>(null), owes.balance?.people?.toList())
    }

    @Test
    fun anUntouchedHouseholdGetsItsFirstSteps() {
        val alone = home(members = listOf(member("rui")))

        assertEquals(HomeFirstStepUi.entries.toList(), alone.firstSteps.toList())
        assertEquals(
            listOf(HomeFirstStepUi.SHOPPING, HomeFirstStepUi.EXPENSE),
            home().firstSteps.toList(),
        )
    }

    @Test
    fun anythingInTheHouseholdEndsTheFirstDay() {
        assertEquals(0, home(tasks = listOf(task(id = "bins", dueAt = null))).firstSteps.size)
        assertEquals(0, home(balances = mapOf("rui" to 0L)).firstSteps.size)
        assertEquals(0, home(nextBill = bill(nextOn = "2027-01-30")).firstSteps.size)
        assertEquals(
            0,
            home(shopping = HomeShoppingDomain(items = emptyList(), started = true))
                .firstSteps
                .size,
        )
        assertEquals(0, home(tasks = null).firstSteps.size)
    }

    @Test
    fun homeShowsTheSixNewestStories() {
        val stories = List(8) { index ->
            ArticleDomain(
                id = "$index",
                title = "Story $index",
                summary = "",
                url = "https://example.com/$index",
                source = "Paper",
                publishedAt = Instant.parse("2026-12-22T08:00:00Z"),
                subscriptionId = "paper",
            )
        }

        val home = HomeState(timeZone = "UTC", today = "2026-12-22", feedItems = stories)

        assertEquals(List(6) { "$it" }, home.articles.map { it.id })
        assertTrue(home.copy(feedItems = null).articles.isEmpty())
    }

    private fun HomeNextRowUi.name(): String =
        when (this) {
            is HomeNextRowUi.Chore -> task.title
            is HomeNextRowUi.Bill -> title
            is HomeNextRowUi.Dinner -> title
        }

    private fun home(
        tasks: List<TaskDomain>? = emptyList(),
        shopping: HomeShoppingDomain = HomeShoppingDomain(items = emptyList(), started = false),
        balances: Map<String, Long> = emptyMap(),
        nextBill: RecurringExpenseDomain? = null,
        members: List<MemberDomain> = listOf(member("rui"), member("alex"), member("sam")),
    ): HomeState =
        HomeState(
            today = "2026-12-22",
            timeZone = "UTC",
            userId = "rui",
            taskItems = tasks,
            shoppingPreview = shopping,
            balances = balances,
            nextBill = nextBill,
            billLoading = false,
            members = members,
        )

    private fun member(id: String): MemberDomain =
        MemberDomain(id = id, name = id.replaceFirstChar { it.uppercase() }, role = "member")

    private fun bill(nextOn: String): RecurringExpenseDomain =
        RecurringExpenseDomain(
            id = "internet",
            title = "Internet",
            amountMinor = 3_990,
            paidBy = "rui",
            category = ExpenseCategoryDomain.entries.first(),
            nextOn = LocalDate.parse(nextOn),
            anchorDay = 1,
            active = true,
            cancelled = false,
            createdBy = "rui",
            version = 1,
            shares = emptyMap(),
        )

    private fun task(id: String, dueAt: String?): TaskDomain =
        TaskDomain(
            id = id,
            title = id,
            dueAt = dueAt?.let(Instant::parse),
            recurrence = TaskRecurrenceDomain.NONE,
            completed = false,
        )
}
