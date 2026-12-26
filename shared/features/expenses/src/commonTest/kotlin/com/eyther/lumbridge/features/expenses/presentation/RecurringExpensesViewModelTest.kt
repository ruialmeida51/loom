package com.eyther.lumbridge.features.expenses.presentation

import androidx.lifecycle.viewModelScope
import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.features.analytics.domain.usecase.TrackAnalyticsEventUseCase
import com.eyther.lumbridge.features.expenses.data.fixtures.ExpenseFormFixture
import com.eyther.lumbridge.features.expenses.data.fixtures.RecurringExpenseFixtureDataSource
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseAccountDomain
import com.eyther.lumbridge.features.expenses.domain.usecase.ControlRecurringExpenseUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.DeleteRecurringExpenseUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.GetRecurringExpensesStreamUseCase
import com.eyther.lumbridge.features.expenses.presentation.model.MoneySectionUi
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.RecurringExpensesViewModel
import com.eyther.lumbridge.features.household.domain.datasource.HouseholdDataSource
import com.eyther.lumbridge.features.household.domain.usecase.GetMembersStreamUseCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class RecurringExpensesViewModelTest {
    private val references = ExpenseFormFixture()
    private val home = references.account
    private val trip = home.copy(id = "trip", isDefault = false)
    private val bills = RecurringExpenseFixtureDataSource().apply {
        rules = listOf(
            rule.copy(id = "gym"),
            rule.copy(id = "rent", active = true),
            rule.copy(id = "villa", active = true, accountId = "trip"),
        )
    }

    @Test
    fun theNextBillComesFirstAndPausedOnesLast() = shown { viewModel ->
        assertEquals(listOf("rent", "gym"), viewModel.state.value.rows.map { it.bill.id })
    }

    @Test
    fun anotherAccountNeverShowsTheBillsOfTheOneBefore() = shown { viewModel ->
        viewModel.onPageShown(account = trip, section = MoneySectionUi.BILLS)
        assertTrue(viewModel.state.value.loading)
        assertTrue(viewModel.state.value.rows.isEmpty())
        assertEquals("trip", viewModel.state.value.newBillAccountId)

        settle()
        assertEquals(listOf("villa"), viewModel.state.value.rows.map { it.bill.id })
    }

    @Test
    fun aDismissedFailureOffersToTryAgainInsteadOfLoadingForEver() = shown { viewModel ->
        bills.failingAccounts += "trip"
        viewModel.onPageShown(account = trip, section = MoneySectionUi.BILLS)
        settle()
        assertNotNull(viewModel.state.value.displayError)
        assertFalse(viewModel.state.value.showsLoadFailed)

        viewModel.onDismissError()
        assertNull(viewModel.state.value.displayError)
        assertFalse(viewModel.state.value.loading)
        assertFalse(viewModel.state.value.showsEmpty)
        assertTrue(viewModel.state.value.showsLoadFailed)
        assertEquals("trip", viewModel.state.value.newBillAccountId)

        bills.failingAccounts.clear()
        viewModel.onRetry()
        settle()
        assertFalse(viewModel.state.value.showsLoadFailed)
        assertEquals(listOf("villa"), viewModel.state.value.rows.map { it.bill.id })
    }

    @Test
    fun aFailureStaysWithItsOwnAccount() = shown { viewModel ->
        bills.failingAccounts += "trip"
        viewModel.onPageShown(account = trip, section = MoneySectionUi.BILLS)
        settle()
        viewModel.onPageShown(account = home, section = MoneySectionUi.BILLS)
        assertNull(viewModel.state.value.displayError)
        settle()
        assertEquals(2, viewModel.state.value.rows.size)
    }

    @Test
    fun tryingAgainWithoutAnAccountLeavesNothingLoading() = shown(account = null) { viewModel ->
        viewModel.onRetry()
        settle()
        assertFalse(viewModel.state.value.showsRefresh)

        viewModel.onPageShown(account = home, section = MoneySectionUi.BILLS)
        settle()
        assertEquals(2, viewModel.state.value.rows.size)
    }

    private fun TestScope.settle() = advanceTimeBy(1_000)

    private fun shown(
        account: ExpenseAccountDomain? = home,
        block: suspend TestScope.(RecurringExpensesViewModel) -> Unit,
    ) = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val viewModel = viewModel()
        try {
            backgroundScope.launch { viewModel.state.collect {} }
            viewModel.onPageShown(account = account, section = MoneySectionUi.BILLS)
            settle()
            block(viewModel)
        } finally {
            viewModel.viewModelScope.cancel()
            Dispatchers.resetMain()
        }
    }

    private fun viewModel(): RecurringExpensesViewModel {
        val household = object : HouseholdDataSource by references.household {
            override fun streamMemberHistory(householdId: String) = emptyFlow<Nothing>()
        }
        return RecurringExpensesViewModel(
            getRecurringExpensesStreamUseCase = GetRecurringExpensesStreamUseCase(bills),
            controlRecurringExpenseUseCase = ControlRecurringExpenseUseCase(bills),
            getMembersStreamUseCase = GetMembersStreamUseCase(household),
            deleteRecurringExpenseUseCase = DeleteRecurringExpenseUseCase(bills),
            context = references.context,
            trackAnalyticsEventUseCase = TrackAnalyticsEventUseCase(references.analytics),
            logManager = LogManager(),
        )
    }
}
