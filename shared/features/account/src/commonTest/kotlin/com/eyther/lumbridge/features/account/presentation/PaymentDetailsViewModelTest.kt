package com.eyther.lumbridge.features.account.presentation

import androidx.lifecycle.ViewModelStore
import com.eyther.lumbridge.core.domain.errors.CommonError
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.account.data.fixtures.AccountViewModelFixture
import com.eyther.lumbridge.features.account.data.fixtures.FakePaymentHandlesDataSource
import com.eyther.lumbridge.features.account.domain.model.PaymentHandlesDomain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class PaymentDetailsViewModelTest {
    private val saved = PaymentHandlesDomain(
        userId = "member",
        mbwayPhone = "+351912345678",
        revolutUsername = "sample",
    )

    @Test
    fun whatCouldNotLoadIsNeverWrittenOver() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val handles = FakePaymentHandlesDataSource(stored = saved)
        handles.loadFailure = AppResult.Failure(CommonError.NoConnection())
        val store = ViewModelStore()
        val viewModel = AccountViewModelFixture(paymentHandles = handles).viewModel()
        store.put("account", viewModel)
        try {
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
                viewModel.state.collect {}
            }
            viewModel.onEditPaymentDetails()
            runCurrent()
            assertFalse(viewModel.state.value.paymentDetailsReady)
            assertNotNull(viewModel.state.value.paymentError)
            viewModel.onPaypalUsernameChanged("Sample")
            viewModel.onSavePaymentDetails()
            runCurrent()
            assertEquals(0, handles.saveCalls)
            assertEquals(saved, handles.stored)

            handles.loadFailure = null
            viewModel.onRetryPaymentDetails()
            runCurrent()
            assertTrue(viewModel.state.value.paymentDetailsReady)
            assertNull(viewModel.state.value.paymentError)
            assertEquals("+351912345678", viewModel.state.value.mbwayPhone)
            viewModel.onPaypalUsernameChanged("Sample")
            viewModel.onSavePaymentDetails()
            runCurrent()
            assertEquals(saved.copy(paypalUsername = "Sample"), handles.stored)
            assertFalse(viewModel.state.value.showPaymentDetails)
        } finally {
            store.clear()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun openingAgainShowsWhatIsStoredByThen() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val handles = FakePaymentHandlesDataSource(stored = null)
        val store = ViewModelStore()
        val viewModel = AccountViewModelFixture(paymentHandles = handles).viewModel()
        store.put("account", viewModel)
        try {
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
                viewModel.state.collect {}
            }
            viewModel.onEditPaymentDetails()
            runCurrent()
            assertTrue(viewModel.state.value.paymentDetailsReady)
            viewModel.onRevolutUsernameChanged("thrown.away")
            viewModel.onClosePaymentDetails()
            // Meanwhile another phone saves them.
            handles.stored = saved
            viewModel.onEditPaymentDetails()
            runCurrent()
            assertEquals("+351912345678", viewModel.state.value.mbwayPhone)
            assertEquals("sample", viewModel.state.value.revolutUsername)
        } finally {
            store.clear()
            Dispatchers.resetMain()
        }
    }
}
