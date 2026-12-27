package com.eyther.lumbridge.features.expenses.presentation

import androidx.lifecycle.ViewModelStore
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.expenses.data.fixtures.ExpenseFormFixture
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseCategoryDomain
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseDomain
import com.eyther.lumbridge.features.expenses.domain.model.OriginalAmountDomain
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.ExpenseFormScreenViewModel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalDate

@OptIn(ExperimentalCoroutinesApi::class)
class ExpenseRepeatFormTest {
    private val rent = ExpenseDomain(
        id = "rent",
        title = "Rent",
        amountMinor = 1000,
        paidBy = "you",
        category = ExpenseCategoryDomain.BILLS,
        occurredOn = LocalDate.parse("2026-05-31"),
        shares = mapOf("you" to 500L, "alex" to 500L),
        accountId = "home",
        createdBy = "you",
        version = 1,
    )
    private val bill = rent.copy(recurring = true, billId = "rule", repeats = true)

    @Test
    fun aOneOffExpenseCanStartRepeating() = edit(expense = rent) { fixture, viewModel ->
        assertFalse(viewModel.state.value.repeats)
        viewModel.onRepeatsChanged(true)
        runCurrent()
        assertNotNull(viewModel.state.value.repeatNote)
        viewModel.onSave()
        runCurrent()
        assertEquals(true, fixture.savedRepeats)
        assertEquals(false, fixture.saved?.recurring)
    }

    @Test
    fun anExpenseFromABillCanStopRepeating() = edit(expense = bill) { fixture, viewModel ->
        assertTrue(viewModel.state.value.repeats)
        assertNull(viewModel.state.value.repeatNote)
        viewModel.onRepeatsChanged(false)
        runCurrent()
        assertNotNull(viewModel.state.value.repeatNote)
        // Bills stay in the account's currency, paused ones too.
        assertFalse(viewModel.state.value.canChooseCurrency)
        viewModel.onSave()
        runCurrent()
        assertEquals(false, fixture.savedRepeats)
    }

    @Test
    fun somebodyElsesBillStaysAsItIs() =
        edit(expense = bill.copy(managesBill = false)) { fixture, viewModel ->
            assertFalse(viewModel.state.value.canRepeat)
            assertNotNull(viewModel.state.value.repeatNote)
            viewModel.onRepeatsChanged(false)
            viewModel.onTitleChanged("Rent and garage")
            viewModel.onSave()
            runCurrent()
            assertEquals("Rent and garage", fixture.saved?.title)
            assertNull(fixture.savedRepeats)
        }

    @Test
    fun anyOtherEditLeavesTheBillAlone() = edit(expense = bill) { fixture, viewModel ->
        viewModel.onTitleChanged("Rent and garage")
        viewModel.onSave()
        runCurrent()
        assertEquals("Rent and garage", fixture.saved?.title)
        assertEquals(true, fixture.saved?.recurring)
        assertNull(fixture.savedRepeats)
    }

    @Test
    fun pausingTheBillOnItsOwnPageShowsHereAndKeepsTheDraft() =
        edit(expense = bill) { fixture, viewModel ->
            viewModel.onTitleChanged("Rent and garage")
            fixture.loadedExpense = bill.copy(repeats = false)
            viewModel.onContentChanged()
            runCurrent()
            assertFalse(viewModel.state.value.repeats)
            assertEquals("Rent and garage", viewModel.state.value.title)

            fixture.loadedExpense = bill.copy(billId = null, repeats = false)
            viewModel.onContentChanged()
            runCurrent()
            assertNull(viewModel.state.value.billId)
        }

    /** The save went through but its answer was lost, so the next one has to say the same. */
    @Test
    fun aBillThatAppearsMeanwhileIsKnownWhenSaving() =
        edit(expense = rent) { fixture, viewModel ->
            viewModel.onRepeatsChanged(true)
            fixture.loadedExpense = bill
            viewModel.onContentChanged()
            runCurrent()
            viewModel.onSave()
            runCurrent()
            assertEquals(true, fixture.saved?.recurring)
            assertNull(fixture.savedRepeats)
        }

    @Test
    fun oneThatWasPaidInAnotherCurrencyStaysAsItIs() {
        val taxi = rent.copy(original = OriginalAmountDomain("GBP", 866, "1.1546"))
        edit(expense = taxi) { _, viewModel ->
            assertFalse(viewModel.state.value.canRepeat)
            assertNotNull(viewModel.state.value.repeatNote)
            viewModel.onRepeatsChanged(true)
            runCurrent()
            assertFalse(viewModel.state.value.repeats)
        }
    }

    private fun edit(
        expense: ExpenseDomain,
        check: suspend TestScope.(
            fixture: ExpenseFormFixture,
            viewModel: ExpenseFormScreenViewModel,
        ) -> Unit,
    ) = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val fixture = ExpenseFormFixture().apply { loadedExpense = expense }
        val store = ViewModelStore()
        val viewModel = fixture.viewModel(expenseId = expense.id).also { store.put("expense", it) }
        try {
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
                viewModel.state.collect()
            }
            fixture.accountResult.complete(AppResult.Success(fixture.account))
            fixture.membersResult.complete(AppResult.Success(fixture.members))
            runCurrent()
            check(fixture, viewModel)
        } finally {
            store.clear()
            Dispatchers.resetMain()
        }
    }
}
