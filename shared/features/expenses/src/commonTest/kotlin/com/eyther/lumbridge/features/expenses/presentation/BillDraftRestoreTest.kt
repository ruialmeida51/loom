package com.eyther.lumbridge.features.expenses.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModelStore
import com.eyther.lumbridge.core.domain.errors.CommonError
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.features.expenses.data.fixtures.ExpenseFormFixture
import com.eyther.lumbridge.features.expenses.data.fixtures.RecurringExpenseFixtureDataSource
import com.eyther.lumbridge.features.expenses.domain.usecase.GetRecurringExpenseFormUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.SaveRecurringExpenseUseCase
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.RecurringExpenseFormScreenViewModel
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.RecurringExpenseFormScreenViewModelContract
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.RecurringExpenseFormScreenViewModelContract.RedirectTo
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

/** What a bill's form keeps when the system closes the app in the background. */
@OptIn(ExperimentalCoroutinesApi::class)
class BillDraftRestoreTest {
    private val references = ExpenseFormFixture().apply {
        accountResult.complete(AppResult.Success(account))
        membersResult.complete(AppResult.Success(members))
    }
    private val source = RecurringExpenseFixtureDataSource()
    private val store = ViewModelStore()
    private val phone = SavedStateHandle()

    @Test
    fun aTypedAmountKeepsTheSplitItWasTypedWith() = draftTest {
        open(phone).onAmountChanged("40")
        runCurrent()

        source.rule = source.rule.copy(
            title = "Rent and water",
            amountMinor = 5000,
            shares = mapOf("alex" to 5000L),
            version = 8,
        )
        val after = open(closeApp())
        assertEquals("Rent and water", after.state.value.title)
        assertEquals("40", after.state.value.amount)
        assertEquals(setOf("you", "alex"), after.state.value.split.participants)
        assertNotNull(after.state.value.notice)
    }

    @Test
    fun anEditComesBackEvenIfItDidArrive() = draftTest {
        source.saveResult = AppResult.Failure(CommonError.NoConnection())
        val before = open(phone)
        before.onAmountChanged("40")
        runCurrent()
        before.onSave()
        runCurrent()
        assertNull(before.state.value.redirectTo)

        source.rule = source.saves.single().copy(version = 8)
        val after = open(closeApp())
        assertNull(after.state.value.redirectTo)
        assertEquals("40", after.state.value.amount)
        source.saveResult = null
        after.onSave()
        runCurrent()
        assertEquals(8, source.saves.last().version)
        assertEquals(RedirectTo.Saved, after.state.value.redirectTo)
    }

    private fun closeApp(): SavedStateHandle =
        SavedStateHandle.createHandle(
            restoredState = phone.savedStateProvider().saveState(),
            defaultState = null,
        )

    private fun TestScope.open(
        savedStateHandle: SavedStateHandle,
    ): RecurringExpenseFormScreenViewModel {
        val viewModel = RecurringExpenseFormScreenViewModel(
            params = RecurringExpenseFormScreenViewModelContract.Params(
                accountId = "home",
                ruleId = "rule",
            ),
            getRecurringExpenseFormUseCase = GetRecurringExpenseFormUseCase(
                recurringExpenseDataSource = source,
                expenseAccountDataSource = references.accounts,
                householdDataSource = references.household,
                context = references.context,
            ),
            saveRecurringExpenseUseCase = SaveRecurringExpenseUseCase(source),
            context = references.context,
            logManager = LogManager(),
            savedStateHandle = savedStateHandle,
        )
        store.put("bill", viewModel)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.state.collect()
        }
        advanceTimeBy(FIRST_LOAD)
        runCurrent()
        return viewModel
    }

    private fun draftTest(test: suspend TestScope.() -> Unit) = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            test()
        } finally {
            store.clear()
            Dispatchers.resetMain()
        }
    }

    private companion object {
        const val FIRST_LOAD = 300L
    }
}
