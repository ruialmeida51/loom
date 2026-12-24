package com.eyther.lumbridge.features.expenses.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.eyther.lumbridge.core.domain.errors.CommonError
import com.eyther.lumbridge.features.expenses.data.fixtures.MoneyOverviewFixture
import com.eyther.lumbridge.features.expenses.presentation.model.MoneySectionUi
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.ExpensesScreenViewModel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.CompletableDeferred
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
class MoneySettlementTest {

    @Test
    fun theOpenListStaysWhenAnotherAccountIsChosen() = settling { _, viewModel ->
        assertEquals(MoneySectionUi.EXPENSES, viewModel.state.value.section)
        viewModel.onSectionSelected(MoneySectionUi.BILLS)
        viewModel.onAccountSelected("trip")
        runCurrent()
        assertEquals(MoneySectionUi.BILLS, viewModel.state.value.section)
    }

    @Test
    fun aRepaymentCountsOnceWhenTheReloadBeatsTheReply() = settling { fixture, viewModel ->
        settle(viewModel)
        assertEquals(mapOf("you" to 0L, "alex" to 0L), viewModel.state.value.balances)
        assertTrue(viewModel.state.value.ownRepayments.isEmpty())
        assertEquals(1, fixture.payments.records)
    }

    @Test
    fun aRepaymentShowsAsSettledBeforeTheReloadArrives() = settling { fixture, viewModel ->
        val balancesGate = CompletableDeferred<Unit>()
        fixture.ledger.balancesGate = balancesGate
        settle(viewModel)
        // The new history has answered by now and the balances have not.
        assertEquals(mapOf("you" to 0L, "alex" to 0L), viewModel.state.value.balances)
        assertNotNull(viewModel.state.value.undoPayment)
        balancesGate.complete(Unit)
        runCurrent()
        assertEquals(mapOf("you" to 0L, "alex" to 0L), viewModel.state.value.balances)
        assertEquals(1, viewModel.state.value.settlements.size)
    }

    @Test
    fun tryingAgainAfterAFailureSendsTheSamePayment() = settling { fixture, viewModel ->
        fixture.payments.mutationError = CommonError.NoConnection()
        settle(viewModel)
        assertNotNull(viewModel.state.value.error)
        assertEquals(1, viewModel.state.value.ownRepayments.size)
        fixture.payments.mutationError = null
        settle(viewModel)
        assertEquals(1, fixture.payments.savedPayments.map { it.id }.distinct().size)
    }

    @Test
    fun aFailureWithSomeoneElseDoesNotForgetTheFirstPayment() = settling { fixture, viewModel ->
        fixture.ledger.write { balances = mapOf("you" to 2000L, "alex" to -1250L, "sam" to -750L) }
        runCurrent()
        fixture.payments.mutationError = CommonError.NoConnection()
        settle(viewModel, from = "alex")
        settle(viewModel, from = "sam")
        settle(viewModel, from = "alex")
        val alexPayments = fixture.payments.savedPayments.filter { it.from == "alex" }
        assertEquals(2, alexPayments.size)
        assertEquals(1, alexPayments.map { it.id }.distinct().size)
    }

    @Test
    fun aPaymentWhoseReplyWasLostShowsAsSettledAfterTryingAgain() =
        settling { fixture, viewModel ->
            loseTheReply(fixture = fixture, viewModel = viewModel)
            assertTrue(viewModel.state.value.ownRepayments.isEmpty())
            assertNull(viewModel.state.value.error)
        }

    @Test
    fun anEqualDebtAfterALostReplyIsANewPayment() = settling { fixture, viewModel ->
        loseTheReply(fixture = fixture, viewModel = viewModel)
        fixture.ledger.write { balances = mapOf("you" to 1250L, "alex" to -1250L) }
        runCurrent()
        settle(viewModel)
        assertEquals(2, fixture.payments.savedPayments.map { it.id }.distinct().size)
    }

    @Test
    fun aDebtBackAfterItsPaymentWasDeletedIsPaidAgain() = settling { fixture, viewModel ->
        loseTheReply(fixture = fixture, viewModel = viewModel)
        fixture.ledger.write {
            settlements = emptyList()
            balances = mapOf("you" to 1250L, "alex" to -1250L)
        }
        runCurrent()
        settle(viewModel)
        assertEquals(2, fixture.payments.savedPayments.map { it.id }.distinct().size)
    }

    @Test
    fun undoRemovesThePaymentAndBringsTheDebtBack() = settling { fixture, viewModel ->
        settle(viewModel)
        viewModel.onUndoSettle()
        advanceTimeBy(350)
        runCurrent()
        assertEquals(1, fixture.payments.removals)
        assertEquals(1, viewModel.state.value.ownRepayments.size)
        assertNull(viewModel.state.value.undoPayment)
    }

    @Test
    fun undoIsOnlyOfferedForAFewSeconds() = settling { fixture, viewModel ->
        settle(viewModel)
        advanceTimeBy(6_000)
        runCurrent()
        assertNull(viewModel.state.value.undoPayment)
        viewModel.onUndoSettle()
        runCurrent()
        assertEquals(0, fixture.payments.removals)
    }

    @Test
    fun aPaymentDeletedOnItsOwnScreenIsConfirmedForAMomentWithoutUndo() =
        settling { _, viewModel ->
            viewModel.onPaymentDeleted()
            runCurrent()
            assertNotNull(viewModel.state.value.successMessage)
            assertNull(viewModel.state.value.undoPayment)
            advanceTimeBy(3_000)
            runCurrent()
            assertNull(viewModel.state.value.successMessage)
        }

    @Test
    fun theChosenListOutlivesTheApp() {
        val phone = SavedStateHandle()
        settling(savedStateHandle = phone) { _, viewModel ->
            assertEquals(MoneySectionUi.EXPENSES, viewModel.state.value.section)
            viewModel.onSectionSelected(MoneySectionUi.BILLS)
        }
        val saved = SavedStateHandle.createHandle(
            restoredState = phone.savedStateProvider().saveState(),
            defaultState = null,
        )
        settling(savedStateHandle = saved) { _, viewModel ->
            assertEquals(MoneySectionUi.BILLS, viewModel.state.value.section)
        }
    }

    private fun TestScope.loseTheReply(
        fixture: MoneyOverviewFixture,
        viewModel: ExpensesScreenViewModel,
    ) {
        fixture.payments.mutationError = CommonError.NoConnection()
        fixture.savesDespiteFailure = true
        settle(viewModel)
        fixture.payments.mutationError = null
        fixture.savesDespiteFailure = false
        viewModel.onRefresh()
        advanceTimeBy(350)
        runCurrent()
    }

    private fun TestScope.settle(viewModel: ExpensesScreenViewModel, from: String = "alex") {
        viewModel.onSettle(
            viewModel.state.value.ownRepayments
                .map { it.settlement }
                .single { it.from == from },
        )
        runCurrent()
    }

    private fun settling(
        savedStateHandle: SavedStateHandle = SavedStateHandle(),
        block: suspend TestScope.(MoneyOverviewFixture, ExpensesScreenViewModel) -> Unit,
    ) = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val fixture = MoneyOverviewFixture()
        fixture.ledger.balances = mapOf("you" to 1250L, "alex" to -1250L)
        val viewModel = fixture.viewModel(savedStateHandle = savedStateHandle)
        try {
            backgroundScope.launch { viewModel.state.collect {} }
            advanceTimeBy(350)
            runCurrent()
            block(fixture, viewModel)
        } finally {
            viewModel.viewModelScope.cancel()
            Dispatchers.resetMain()
        }
    }
}
