package com.eyther.lumbridge.features.expenses.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModelStore
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.expenses.data.fixtures.ExpenseFormFixture
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.ExpenseFormScreenViewModel
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.ExpenseFormScreenViewModelContract.RedirectTo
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
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

/** What a new expense keeps when the system closes the app in the background. */
@OptIn(ExperimentalCoroutinesApi::class)
class ExpenseDraftRestoreTest {
    private val fixture = ExpenseFormFixture()
    private val store = ViewModelStore()
    private val phone = SavedStateHandle()

    @Test
    fun aRateThatNeverArrivedIsAskedForAgainAndThePhotoIsNamedAsMissing() = draftTest {
        val before = open(phone)
        before.onTitleChanged("Fish market")
        before.onAmountChanged("48.00")
        before.onReceiptPicked(byteArrayOf(1, 2, 3))
        runCurrent()
        assertNotNull(before.state.value.receiptPhoto)
        // The app closes before the rate is in.
        before.onEntryCurrencyChanged("GBP")

        val after = open(closeApp())
        assertEquals("Fish market", after.state.value.title)
        assertEquals("1.1546", after.state.value.rate)
        assertNull(after.state.value.receiptPhoto)
        assertNotNull(after.state.value.receiptError)
        after.onSave()
        runCurrent()
        assertEquals(5542L, fixture.saved?.amountMinor)
    }

    @Test
    fun anExpenseThatWasSavedLeavesTheFormInsteadOfStartingAnother() = draftTest {
        val before = open(phone)
        before.onTitleChanged("Fish market")
        before.onAmountChanged("48.00")
        runCurrent()
        before.onSave()
        runCurrent()
        assertNotNull(fixture.saved)

        assertEquals(RedirectTo.Saved, open(closeApp()).state.value.redirectTo)
    }

    private fun closeApp(): SavedStateHandle =
        SavedStateHandle.createHandle(
            restoredState = phone.savedStateProvider().saveState(),
            defaultState = null,
        )

    private fun TestScope.open(savedStateHandle: SavedStateHandle): ExpenseFormScreenViewModel {
        val viewModel = fixture.viewModel(savedStateHandle = savedStateHandle)
        store.put("expense", viewModel)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.state.collect()
        }
        runCurrent()
        return viewModel
    }

    private fun draftTest(test: suspend TestScope.() -> Unit) = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        fixture.accountResult.complete(AppResult.Success(fixture.account))
        fixture.membersResult.complete(AppResult.Success(fixture.members))
        try {
            test()
        } finally {
            store.clear()
            Dispatchers.resetMain()
        }
    }
}
