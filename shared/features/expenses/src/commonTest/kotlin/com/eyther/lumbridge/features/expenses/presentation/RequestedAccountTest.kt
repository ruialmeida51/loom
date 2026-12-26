package com.eyther.lumbridge.features.expenses.presentation

import androidx.lifecycle.viewModelScope
import com.eyther.lumbridge.core.domain.errors.CommonError
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.expenses.data.fixtures.MoneyOverviewFixture
import com.eyther.lumbridge.features.expenses.presentation.model.MoneySectionUi
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.BalancesHostViewModel
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.BalancesHostState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class RequestedAccountTest {

    @Test
    fun aNotifiedAccountOpensOnceTheArchivingEnds() = overview { fixture, viewModel ->
        viewModel.onArchiveAccount(fixture.trip)
        viewModel.onAccountRequested("trip")
        settleDown()
        assertEquals("home", viewModel.state.value.account?.id)

        fixture.archiveResult.complete(AppResult.Success(fixture.trip))
        settleDown()
        assertEquals("trip", viewModel.state.value.account?.id)
        assertFalse(viewModel.state.value.loading)
        assertNull(viewModel.state.value.error)
    }

    @Test
    fun aFailedArchivingStillSaysSoOverTheNotifiedAccount() = overview { fixture, viewModel ->
        viewModel.onArchiveAccount(fixture.trip)
        viewModel.onAccountRequested("trip")
        fixture.archiveResult.complete(AppResult.Failure(CommonError.NoConnection()))
        settleDown()
        assertEquals("trip", viewModel.state.value.account?.id)
        assertNotNull(viewModel.state.value.error)
    }

    @Test
    fun movingAnAccountKeepsTheOneBeingShown() = overview { _, viewModel ->
        assertEquals(listOf("home", "trip"), viewModel.state.value.activeAccounts.map { it.id })

        viewModel.onReorderAccounts(listOf("trip", "home"))
        settleDown()

        assertEquals(listOf("trip", "home"), viewModel.state.value.activeAccounts.map { it.id })
        assertEquals("home", viewModel.state.value.account?.id)
    }

    @Test
    fun aNotifiedAccountOpensAtOnceWhenNothingIsBeingSaved() = overview { _, viewModel ->
        viewModel.onAccountRequested("trip")
        assertEquals("trip", viewModel.state.value.account?.id)
    }

    @Test
    fun accountsCannotBeManagedWhileOneIsBeingSaved() = overview { fixture, viewModel ->
        assertTrue(viewModel.state.value.canManageAccounts)
        viewModel.onArchiveAccount(fixture.trip)
        assertFalse(viewModel.state.value.canManageAccounts)

        fixture.archiveResult.complete(AppResult.Success(fixture.trip))
        settleDown()
        assertTrue(viewModel.state.value.canManageAccounts)
    }

    @Test
    fun theEndOfTheBillsLoadsNoOlderExpenses() {
        val state = BalancesHostState(hasMoreHistory = true, loading = false)
        assertTrue(state.paginationFor(section = MoneySectionUi.EXPENSES).canLoadMore)
        assertFalse(state.paginationFor(section = MoneySectionUi.BILLS).canLoadMore)
    }

    private fun TestScope.settleDown() {
        advanceTimeBy(350)
        runCurrent()
    }

    private fun overview(
        block: suspend TestScope.(MoneyOverviewFixture, BalancesHostViewModel) -> Unit,
    ) = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val fixture = MoneyOverviewFixture()
        val viewModel = fixture.viewModel()
        try {
            backgroundScope.launch { viewModel.state.collect {} }
            settleDown()
            block(fixture, viewModel)
        } finally {
            viewModel.viewModelScope.cancel()
            Dispatchers.resetMain()
        }
    }
}
