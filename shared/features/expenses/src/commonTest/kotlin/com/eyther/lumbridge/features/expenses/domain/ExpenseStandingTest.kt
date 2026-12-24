package com.eyther.lumbridge.features.expenses.domain

import com.eyther.lumbridge.features.expenses.domain.model.ExpenseCategoryDomain
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseDomain
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseSplitDomain
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseStandingDomain
import com.eyther.lumbridge.features.expenses.domain.model.HouseholdLedgerDomain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.datetime.LocalDate

class ExpenseStandingTest {
    @Test
    fun thePayerLentEverythingButTheirOwnShare() {
        val expense = expense(paidBy = "you", shares = ExpenseSplitDomain.equal(8645, EVERYONE))

        // The odd cent of an equal split is somebody's, so the three amounts still add up.
        assertEquals(mapOf("alex" to 2882L, "sam" to 2882L, "you" to 2881L), expense.shares)
        assertEquals(ExpenseStandingDomain.Lent(amountMinor = 5764), expense.standing("you"))
        assertEquals(ExpenseStandingDomain.Owes(amountMinor = 2882), expense.standing("alex"))
    }

    @Test
    fun anUnevenSplitCountsEachPersonsOwnPart() {
        val expense = expense(paidBy = "sam", shares = mapOf("you" to 1L, "alex" to 700, "sam" to 299))

        assertEquals(ExpenseStandingDomain.Owes(amountMinor = 1), expense.standing("you"))
        assertEquals(ExpenseStandingDomain.Owes(amountMinor = 700), expense.standing("alex"))
        assertEquals(ExpenseStandingDomain.Lent(amountMinor = 701), expense.standing("sam"))
    }

    @Test
    fun aPayerWhoTakesNoPartLentAllOfIt() {
        val shares = mapOf("alex" to 600L, "sam" to 400L)

        assertEquals(
            ExpenseStandingDomain.Lent(amountMinor = 1000),
            expense(paidBy = "you", shares = shares).standing("you"),
        )
        assertEquals(
            ExpenseStandingDomain.Lent(amountMinor = 1000),
            expense(paidBy = "you", shares = shares + ("you" to 0L)).standing("you"),
        )
    }

    @Test
    fun payingOnlyForYourselfLendsNothing() {
        val expense = expense(paidBy = "you", shares = mapOf("you" to 1000L, "alex" to 0L))

        assertEquals(ExpenseStandingDomain.OnlyTheirs, expense.standing("you"))
    }

    @Test
    fun someoneLeftOutOrWithAnEmptyShareIsNotInvolved() {
        val expense = expense(paidBy = "you", shares = mapOf("you" to 1000L, "alex" to 0L))

        assertEquals(ExpenseStandingDomain.NotInvolved, expense.standing("alex"))
        assertEquals(ExpenseStandingDomain.NotInvolved, expense.standing("sam"))
    }

    @Test
    fun severalPayersAddUpToTheSameBalancesAsTheLedger() {
        val expenses = listOf(
            expense(paidBy = "you", shares = ExpenseSplitDomain.equal(1000, EVERYONE)),
            expense(paidBy = "alex", shares = mapOf("you" to 250L, "alex" to 750L)),
            expense(paidBy = "sam", shares = mapOf("you" to 333L, "alex" to 67L)),
            expense(paidBy = "sam", shares = mapOf("sam" to 500L)),
        )
        val balances = HouseholdLedgerDomain.balances(expenses, emptyList())

        EVERYONE.forEach { person ->
            assertEquals(balances[person], expenses.sumOf { signed(it.standing(person)) }, person)
        }
    }

    private fun signed(standing: ExpenseStandingDomain): Long =
        when (standing) {
            is ExpenseStandingDomain.Lent -> standing.amountMinor
            is ExpenseStandingDomain.Owes -> -standing.amountMinor
            is ExpenseStandingDomain.OnlyTheirs,
            is ExpenseStandingDomain.NotInvolved,
            -> 0L
        }

    private fun expense(paidBy: String, shares: Map<String, Long>): ExpenseDomain =
        ExpenseDomain(
            id = "expense",
            title = "Expense",
            amountMinor = shares.values.sum(),
            paidBy = paidBy,
            category = ExpenseCategoryDomain.OTHER,
            occurredOn = LocalDate.parse("2026-12-24"),
            shares = shares,
        )

    private companion object {
        val EVERYONE = listOf("alex", "sam", "you")
    }
}
