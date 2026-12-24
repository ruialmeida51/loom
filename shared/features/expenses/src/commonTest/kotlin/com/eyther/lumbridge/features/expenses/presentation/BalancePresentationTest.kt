package com.eyther.lumbridge.features.expenses.presentation

import com.eyther.lumbridge.features.expenses.data.fixtures.ExpenseFormFixture
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseCategoryDomain
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseDomain
import com.eyther.lumbridge.features.expenses.domain.model.MonthSpendingDomain
import com.eyther.lumbridge.features.expenses.domain.model.SettlementDomain
import com.eyther.lumbridge.features.expenses.presentation.model.ExpenseHistoryItemUi
import com.eyther.lumbridge.features.expenses.presentation.model.ExpenseStandingUi
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.ExpensesState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.datetime.LocalDate

class BalancePresentationTest {
    @Test
    fun theLedgerListsRecordsInTheOrderTheyWereAddedNewestFirst() {
        val fixture = ExpenseFormFixture()
        fun expense(id: String, occurredOn: String, createdAt: String) =
            ExpenseDomain(
                id = id,
                title = id,
                amountMinor = 100,
                paidBy = "you",
                category = ExpenseCategoryDomain.OTHER,
                occurredOn = LocalDate.parse(occurredOn),
                shares = mapOf("you" to 100L),
                createdAt = createdAt,
            )
        val state =
            ExpensesState(
                userId = "you",
                account = fixture.account,
                members = fixture.members,
                expenses =
                    listOf(
                        expense("first", "2026-11-20", "2026-11-20T09:00:00Z"),
                        expense("backdated", "2026-11-01", "2026-11-20T11:00:00Z"),
                        expense("second", "2026-11-20", "2026-11-20T10:00:00Z"),
                    ),
                settlements =
                    listOf(
                        SettlementDomain(
                            id = "paid",
                            from = "alex",
                            to = "you",
                            amountMinor = 100,
                            occurredOn = LocalDate.parse("2026-11-19"),
                            createdAt = "2026-11-20T12:00:00Z",
                        ),
                    ),
            )
        assertEquals(
            listOf("settlement-paid", "expense-backdated", "expense-second", "expense-first"),
            state.history.map { it.key },
        )
        assertEquals(
            listOf(LocalDate.parse("2026-11-20") to 4),
            state.historyDays.map { it.day to it.items.size },
            "Rows sit under the day they were added, a backdated one included",
        )
    }

    @Test
    fun oneTransferShowsTheCounterpartyAndKeepsTheActualPaymentDirection() {
        val fixture = ExpenseFormFixture()
        val state =
            ExpensesState(
                userId = "you",
                account = fixture.account,
                members = fixture.members,
                balances = mapOf("you" to 1875L, "alex" to -1875L),
                loading = false,
            )
        assertEquals(state.suggestedRepayments, state.ownRepayments)
        val repayment = state.suggestedRepayments.single()
        assertEquals("alex", repayment.settlement.from)
        assertEquals("you", repayment.settlement.to)
        assertEquals(1875L, repayment.settlement.amountMinor)
        assertTrue(repayment.isCurrentUserRecipient)
        assertTrue(repayment.canRecord)
        val busyRepayment = state.copy(busy = true).suggestedRepayments.single()
        assertTrue(busyRepayment.canRecord, "Pending writes must not remove the row's action label")
        assertFalse(busyRepayment.recordEnabled)
        assertEquals(repayment.amount, busyRepayment.amount)
    }

    @Test
    fun severalCounterpartiesKeepAnAggregatePersonalPosition() {
        val fixture = ExpenseFormFixture()
        val state =
            ExpensesState(
                userId = "you",
                account = fixture.account,
                members = fixture.members,
                balances = mapOf("you" to 3000L, "alex" to -1000L, "sam" to -2000L),
            )
        assertEquals(2, state.ownRepayments.size)
        assertEquals(3000L, state.ownBalance.money.minorUnits)
        assertEquals(2, state.suggestedRepayments.size)
        assertTrue(state.suggestedRepayments.all { it.settlement.to == "you" })
    }

    @Test
    fun aSettledUserSeesTheirStatusWithoutAnActionToRecordOtherPeoplesPayment() {
        val fixture = ExpenseFormFixture()
        val state =
            ExpensesState(
                userId = "you",
                account = fixture.account,
                members = fixture.members,
                balances = mapOf("you" to 0L, "alex" to 1000L, "sam" to -1000L),
            )
        assertTrue(state.ownRepayments.isEmpty())
        assertTrue(state.ownBalance.isSettled)
        assertFalse(state.suggestedRepayments.single().canRecord)
    }

    @Test
    fun eachExpenseSaysWhatItMeansForTheReader() {
        val fixture = ExpenseFormFixture()
        fun expense(id: String, paidBy: String, shares: Map<String, Long>) =
            ExpenseDomain(
                id = id,
                title = id,
                amountMinor = shares.values.sum(),
                paidBy = paidBy,
                category = ExpenseCategoryDomain.OTHER,
                occurredOn = LocalDate.parse("2026-11-20"),
                shares = shares,
            )
        val state = ExpensesState(
            userId = "you",
            account = fixture.account,
            members = fixture.members,
            expenses = listOf(
                expense(id = "lent", paidBy = "you", shares = mapOf("you" to 334L, "alex" to 666L)),
                expense(id = "owed", paidBy = "alex", shares = mapOf("you" to 1L, "alex" to 999L)),
                expense(id = "own", paidBy = "you", shares = mapOf("you" to 500L)),
                expense(id = "theirs", paidBy = "alex", shares = mapOf("sam" to 500L)),
            ),
        )
        val standings = state.history
            .filterIsInstance<ExpenseHistoryItemUi.Purchase>()
            .associate { it.expense.id to it.standing }

        assertEquals(
            mapOf(
                "lent" to ExpenseStandingUi.Lent(amount = "€6.66"),
                "owed" to ExpenseStandingUi.Owes(amount = "€0.01"),
                "own" to ExpenseStandingUi.OnlyYours,
                "theirs" to ExpenseStandingUi.NotInvolved,
            ),
            standings,
        )
    }

    @Test
    fun anArchivedAccountWithoutBillsOffersNone() {
        val account = ExpenseFormFixture().account

        assertNotNull(ExpensesState(account = account).recurringSummary)
        assertNull(ExpensesState(account = account.copy(archived = true)).recurringSummary)
    }

    @Test
    fun aNewMonthNeverShowsWhatTheLastOneSpent() {
        val december = ExpensesState(
            today = LocalDate(2026, 12, 30),
            monthSpending = MonthSpendingDomain(shares = mapOf("me" to 800L)),
        )
        val lastDay = december.onDay(LocalDate(2026, 12, 31))

        assertNotNull(lastDay.monthSummary)
        assertNull(lastDay.onDay(LocalDate(2027, 1, 1)).monthSummary)
    }
}
