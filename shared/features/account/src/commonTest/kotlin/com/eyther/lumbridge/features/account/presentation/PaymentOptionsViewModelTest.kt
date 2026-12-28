package com.eyther.lumbridge.features.account.presentation

import androidx.lifecycle.ViewModelStore
import com.eyther.lumbridge.core.domain.errors.CommonError
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.features.account.data.fixtures.FakePaymentHandlesDataSource
import com.eyther.lumbridge.features.account.domain.model.PaymentHandlesDomain
import com.eyther.lumbridge.features.account.domain.model.PaymentOptionDomain
import com.eyther.lumbridge.features.account.domain.model.PaymentOptionKindDomain
import com.eyther.lumbridge.features.account.domain.usecase.GetPaymentHandlesUseCase
import com.eyther.lumbridge.features.account.domain.usecase.SavePaymentHandlesUseCase
import com.eyther.lumbridge.features.account.presentation.viewmodel.PaymentOptionsScreenViewModel
import com.eyther.lumbridge.features.account.presentation.viewmodel.contracts.PaymentOptionsScreenViewModelContract
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class PaymentOptionsViewModelTest {
    private val phone =
        PaymentOptionDomain(id = "phone", kind = PaymentOptionKindDomain.MB_WAY, value = "+351912345678")
    private val iban =
        PaymentOptionDomain(
            id = "iban",
            kind = PaymentOptionKindDomain.IBAN,
            value = "PT50000201231234567890154",
            name = "Joint account",
        )
    private val handles =
        FakePaymentHandlesDataSource(
            stored = PaymentHandlesDomain(userId = "you", options = listOf(phone, iban)),
        )

    @Test
    fun whatCouldNotLoadIsNeverWrittenOver() = runTest {
        handles.loadFailure = AppResult.Failure(CommonError.NoConnection())
        onScreen { viewModel ->
            assertNotNull(viewModel.state.value.loadError)
            assertFalse(viewModel.state.value.canAdd)
            viewModel.onAdd()
            viewModel.onReorder(ids = listOf("iban", "phone"))
            runCurrent()
            assertNull(viewModel.state.value.form)
            assertEquals(0, handles.saveCalls)

            handles.loadFailure = null
            viewModel.onRefresh()
            advanceTimeBy(1_000)
            assertNull(viewModel.state.value.loadError)
            assertEquals(listOf(phone, iban), viewModel.state.value.shown.toList())
        }
    }

    @Test
    fun aSecondIbanGoesLastAndLeavesTheOthersAlone() = runTest {
        onScreen { viewModel ->
            viewModel.onAdd()
            runCurrent()
            assertTrue(viewModel.state.value.isNew)
            // They have a phone number already, so an IBAN is offered first.
            assertEquals(PaymentOptionKindDomain.IBAN, viewModel.state.value.form?.kind)
            assertFalse(viewModel.state.value.canSave)
            viewModel.onValueChanged("DE89 3704 0044 0532 0130 00")
            runCurrent()
            viewModel.onSave()
            runCurrent()

            val stored = handles.stored?.options.orEmpty()
            assertEquals(listOf(phone, iban), stored.take(2))
            assertEquals("DE89370400440532013000", stored.last().value)
            assertNull(stored.last().name)
            assertNull(viewModel.state.value.form)
            assertEquals(stored, viewModel.state.value.shown.toList())
            assertNotNull(viewModel.state.value.feedback)
        }
    }

    @Test
    fun aMistypedIbanStaysInTheFieldToBeCorrected() = runTest {
        onScreen { viewModel ->
            viewModel.onEdit(option = iban)
            viewModel.onValueChanged("PT51 0002 0123 1234 5678 9015 4")
            runCurrent()
            viewModel.onSave()
            runCurrent()
            assertEquals(0, handles.saveCalls)
            assertNotNull(viewModel.state.value.formError)
            assertEquals("PT51 0002 0123 1234 5678 9015 4", viewModel.state.value.form?.value)
            assertEquals(listOf(phone, iban), viewModel.state.value.shown.toList())
        }
    }

    @Test
    fun anotherTypeStartsWithAnEmptyFieldAndKeepsTheName() = runTest {
        onScreen { viewModel ->
            viewModel.onEdit(option = iban)
            viewModel.onKindChanged(PaymentOptionKindDomain.OTHER)
            runCurrent()
            assertEquals("", viewModel.state.value.form?.value)
            assertEquals("Joint account", viewModel.state.value.form?.name)
        }
    }

    @Test
    fun aFavouriteThatCouldNotBeSavedGoesBackToItsPlace() = runTest {
        onScreen { viewModel ->
            viewModel.onReorder(ids = listOf("iban", "phone"))
            assertEquals(listOf(iban, phone), viewModel.state.value.shown.toList())
            runCurrent()
            assertEquals(listOf(iban, phone), handles.stored?.options)

            handles.saveFailure = AppResult.Failure(CommonError.NoConnection())
            viewModel.onReorder(ids = listOf("phone", "iban"))
            runCurrent()
            assertEquals(listOf(iban, phone), viewModel.state.value.shown.toList())
            assertNotNull(viewModel.state.value.orderError)
        }
    }

    @Test
    fun aReadFromBeforeASaveNeverBringsTheOldListBack() = runTest {
        onScreen { viewModel ->
            val gate = CompletableDeferred<Unit>()
            handles.readGate = gate
            viewModel.onRefresh()
            runCurrent()
            viewModel.onReorder(ids = listOf("iban", "phone"))
            runCurrent()
            handles.readGate = null
            gate.complete(Unit)
            advanceTimeBy(1_000)

            assertEquals(listOf(iban, phone), viewModel.state.value.shown.toList())
            assertEquals(listOf(iban, phone), handles.stored?.options)
            assertFalse(viewModel.state.value.refreshing)
        }
    }

    @Test
    fun whatAnotherDeviceAddedIsKeptWhenOneIsAddedHere() = runTest {
        onScreen { viewModel ->
            val elsewhere = phone.copy(id = "elsewhere", value = "+447700900123")
            handles.stored = PaymentHandlesDomain(
                userId = "you",
                options = listOf(phone, iban, elsewhere),
            )
            viewModel.onAdd()
            viewModel.onValueChanged("DE89 3704 0044 0532 0130 00")
            runCurrent()
            viewModel.onSave()
            runCurrent()

            assertEquals(4, handles.stored?.options?.size)
            assertTrue(elsewhere in handles.stored?.options.orEmpty())
        }
    }

    @Test
    fun deletingAsksFirstAndCanBeTriedAgain() = runTest {
        onScreen { viewModel ->
            viewModel.onEdit(option = iban)
            runCurrent()
            viewModel.onDelete()
            assertNotNull(viewModel.state.value.deleteConfirmation)
            assertEquals(0, handles.saveCalls)

            handles.saveFailure = AppResult.Failure(CommonError.NoConnection())
            viewModel.onConfirmDelete()
            runCurrent()
            assertNotNull(viewModel.state.value.deleteError)
            assertEquals(iban, viewModel.state.value.deleting)

            handles.saveFailure = null
            viewModel.onConfirmDelete()
            runCurrent()
            assertNull(viewModel.state.value.deleting)
            assertNull(viewModel.state.value.form)
            assertEquals(listOf(phone), handles.stored?.options)
        }
    }

    private suspend fun TestScope.onScreen(
        block: suspend (viewModel: PaymentOptionsScreenViewModelContract) -> Unit,
    ) {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val store = ViewModelStore()
        val viewModel =
            PaymentOptionsScreenViewModel(
                params = PaymentOptionsScreenViewModelContract.Params(userId = "you"),
                getPaymentHandlesUseCase = GetPaymentHandlesUseCase(handles),
                savePaymentHandlesUseCase = SavePaymentHandlesUseCase(handles),
                logManager = LogManager(),
            )
        store.put("payment options", viewModel)
        try {
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.state.collect {} }
            advanceTimeBy(1_000)
            block(viewModel)
        } finally {
            store.clear()
            Dispatchers.resetMain()
        }
    }
}
