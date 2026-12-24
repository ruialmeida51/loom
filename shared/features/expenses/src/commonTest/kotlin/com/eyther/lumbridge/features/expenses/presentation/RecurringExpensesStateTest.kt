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
        loading = false,
        rules = listOf(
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
        assertEquals("€18.34", state.monthlyPart)
    }

    @Test
    fun pausedBillsCostNothing() {
        val paused = state.copy(rules = state.rules.map { it.copy(active = false) })

        assertNull(paused.monthlyTotal)
        assertTrue(paused.rows.all { it.isPaused })
    }

    @Test
    fun afterASwitchTheOtherAccountsBillsNeverShow() {
        assertEquals(state, state.forAccount(account.id))

        val switched = state.forAccount("trip")
        assertTrue(switched.loading)
        assertTrue(switched.rows.isEmpty())
        assertNull(switched.newBillAccountId)

        val failed = state.copy(loadError = TextResource.Resource(Res.string.ui_paused))
        assertFalse(failed.forAccount("trip").loading)
        assertFalse(failed.forAccount("trip").showEmpty)
    }
}
