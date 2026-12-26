package com.eyther.lumbridge.features.expenses.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModelStore
import com.eyther.lumbridge.core.domain.errors.CommonError
import com.eyther.lumbridge.features.expenses.data.fixtures.PaymentWorkflowFixture
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.PaymentFormScreenViewModel
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.PaymentFormScreenViewModelContract.RedirectTo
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

/** What a payment form keeps when the system closes the app in the background. */
@OptIn(ExperimentalCoroutinesApi::class)
class PaymentDraftRestoreTest {
    private val fixture = PaymentWorkflowFixture()
    private val store = ViewModelStore()
    private val phone = SavedStateHandle()

    @Test
    fun aPaymentThatHadBeenSavedOpensInsteadOfItsForm() = draftTest {
        fixture.source.payment = null
        fixture.source.mutationError = CommonError.NoConnection()
        val before = open(phone, editing = false)
        before.onAmountChanged("4.2")
        runCurrent()
        before.onSave()
        runCurrent()
        assertNotNull(before.state.value.error)

        val stillNew = open(closeApp(), editing = false)
        assertNull(stillNew.state.value.redirectTo)
        assertEquals("4.2", stillNew.state.value.amount)

        val sent = fixture.source.savedPayments.single()
        fixture.source.payment = sent.copy(version = 1)
        assertEquals(
            RedirectTo.AlreadySaved(accountId = sent.accountId, paymentId = sent.id),
            open(closeApp(), editing = false).state.value.redirectTo,
        )
    }

    @Test
    fun aSavedPaymentClosesItsFormOnce() = draftTest {
        fixture.source.payment = null
        val before = open(phone, editing = false)
        before.onAmountChanged("4.20")
        runCurrent()
        before.onSave()
        runCurrent()

        val after = fixture.form(editing = false, savedStateHandle = closeApp())
        store.put("after", after)
        assertEquals(RedirectTo.Saved, after.state.value.redirectTo)
        after.onNavigationHandled()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { after.state.collect() }
        advanceTimeBy(FIRST_LOAD)
        runCurrent()
        assertNull(after.state.value.redirectTo)
    }

    @Test
    fun aTypedAmountKeepsWhoItWasFor() = draftTest {
        open(phone, editing = true).onAmountChanged("20.00")
        runCurrent()

        fixture.source.payment = fixture.payment.copy(from = "alex", to = "you", version = 4)
        val after = open(closeApp(), editing = true)
        assertEquals("20.00", after.state.value.amount)
        assertEquals("you", after.state.value.from)
        assertEquals("alex", after.state.value.to)
        assertNotNull(after.state.value.notice)
    }

    private fun closeApp(): SavedStateHandle =
        SavedStateHandle.createHandle(
            restoredState = phone.savedStateProvider().saveState(),
            defaultState = null,
        )

    private fun TestScope.open(
        savedStateHandle: SavedStateHandle,
        editing: Boolean,
    ): PaymentFormScreenViewModel {
        val viewModel = fixture.form(editing = editing, savedStateHandle = savedStateHandle)
        store.put("payment", viewModel)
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
