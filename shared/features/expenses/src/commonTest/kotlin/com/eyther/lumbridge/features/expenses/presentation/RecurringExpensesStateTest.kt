package com.eyther.lumbridge.features.expenses.presentation

import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.expenses.data.fixtures.ExpenseFormFixture
import com.eyther.lumbridge.features.expenses.data.fixtures.RecurringExpenseFixtureDataSource
import com.eyther.lumbridge.features.expenses.generated.resources.Res
import com.eyther.lumbridge.features.expenses.generated.resources.ui_paused
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.RecurringExpensesState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class RecurringExpensesStateTest {
    private val account = ExpenseFormFixture().account
    private val rent = RecurringExpenseFixtureDataSource().rule.copy(active = true)
    private val state = RecurringExpensesState(
        userId = "you",
        account = account,
        isOpen = true,
        loading = false,
        bills = listOf(
            rent,
            rent.copy(
                id = "water",
                amountMinor = 1001,
                shares = mapOf("you" to 334L, "alex" to 667L),
            ),
        ),
    )

    @Test
    fun theMonthAddsUpWhatRunsAndYourPartOfIt() {
        assertEquals("€40.01", state.monthlyTotal)
        assertEquals("€18.34", state.ownShare)
    }

    @Test
    fun pausedBillsCostNothing() {
        val paused = state.copy(bills = state.bills.map { it.copy(active = false) })

        assertNull(paused.monthlyTotal)
        assertTrue(paused.hasPausedBills)
        assertTrue(paused.rows.all { it.isPaused })
    }

    @Test
    fun aListNobodySeesReportsNothing() {
        val message = TextResource.Resource(Res.string.ui_paused)
        val hidden = state.copy(isOpen = false, refreshing = true, loadError = message)

        assertNull(hidden.displayError)
        assertFalse(hidden.showsRefresh)
        assertEquals(message, hidden.copy(isOpen = true).displayError)
        assertTrue(hidden.copy(isOpen = true).showsRefresh)
    }
}
