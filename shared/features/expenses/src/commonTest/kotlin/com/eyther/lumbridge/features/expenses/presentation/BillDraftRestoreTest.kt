package com.eyther.lumbridge.features.expenses.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModelStore
import com.eyther.lumbridge.core.domain.errors.CommonError
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.features.analytics.domain.usecase.TrackAnalyticsEventUseCase
import com.eyther.lumbridge.features.expenses.data.fixtures.ExpenseFormFixture
import com.eyther.lumbridge.features.expenses.data.fixtures.RecurringExpenseFixtureDataSource
import com.eyther.lumbridge.features.expenses.domain.errors.RecurringExpenseError
import com.eyther.lumbridge.features.expenses.domain.usecase.ControlRecurringExpenseUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.DeleteRecurringExpenseUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.GetRecurringExpenseFormUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.SaveRecurringExpenseUseCase
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.RecurringExpenseFormScreenViewModel
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.RecurringExpenseFormScreenViewModelContract
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.RecurringExpenseFormScreenViewModelContract.RedirectTo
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
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalDate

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

    @Test
    fun resumingKeepsWhatWasTypedAndFollowsTheNewDay() = draftTest {
        val before = open(phone)
        before.onAmountChanged("40")
        source.controlResult = AppResult.Success(
            source.rule.copy(active = true, nextOn = LocalDate(2030, 3, 31), version = 8),
        )
        before.onPauseToggled()
        runCurrent()
        assertFalse(before.state.value.isPaused)
        assertEquals("40", before.state.value.amount)
        assertEquals(LocalDate(2030, 3, 31), before.state.value.nextOn)

        source.rule = (source.controlResult as AppResult.Success).value
        val after = open(closeApp())
        assertEquals("40", after.state.value.amount)
        assertEquals(LocalDate(2030, 3, 31), after.state.value.nextOn)
        after.onSave()
        runCurrent()
        assertEquals(8, source.saves.single().version)
    }

    @Test
    fun pausingABillSomebodyElseChangedDoesNotWriteTheirChangeBack() = draftTest {
        val form = open(phone)
        form.onTitleChanged("Flat")
        source.controlResult = AppResult.Success(
            source.rule.copy(
                amountMinor = 5000,
                shares = mapOf("you" to 2500L, "alex" to 2500L),
                version = 9,
            ),
        )
        form.onPauseToggled()
        runCurrent()
        assertEquals("50.00", form.state.value.amount)
        form.onSave()
        runCurrent()
        assertEquals("Flat", source.saves.single().title)
        assertEquals(5000, source.saves.single().amountMinor)
        assertEquals(9, source.saves.single().version)
    }

    @Test
    fun aBillSomebodyElseChangedCanBeSavedOrDeletedOnTheNextTry() = draftTest {
        val form = open(phone)
        form.onAmountChanged("40")
        runCurrent()
        source.rule = source.rule.copy(title = "Rent and water", version = 8)
        source.saveResult = AppResult.Failure(RecurringExpenseError.Changed())
        form.onSave()
        runCurrent()
        assertNotNull(form.state.value.error)
        assertEquals("Rent and water", form.state.value.title)
        assertEquals("40", form.state.value.amount)

        source.rule = source.rule.copy(version = 9)
        source.deleteResult = AppResult.Failure(RecurringExpenseError.Changed())
        form.onDeleteRequested()
        form.onDeleteConfirmed()
        runCurrent()
        assertEquals(8, source.deletions.last().version)
        assertNotNull(form.state.value.deleteError)
        form.onDeleteConfirmed()
        runCurrent()
        assertEquals(9, source.deletions.last().version)
    }

    @Test
    fun somebodyWhoLeftTheBillMeanwhileIsNoLongerInTheTypedSplit() = draftTest {
        source.rule = source.rule.copy(
            shares = mapOf("you" to 1000L, "alex" to 1000L, "guest" to 1000L),
        )
        val form = open(phone)
        form.onAmountChanged("40")
        runCurrent()
        source.rule = source.rule.copy(
            shares = mapOf("you" to 1500L, "alex" to 1500L),
            version = 8,
        )
        source.saveResult = AppResult.Failure(RecurringExpenseError.Changed())
        form.onSave()
        runCurrent()
        assertEquals("40", form.state.value.amount)
        assertEquals(setOf("you", "alex"), form.state.value.split.participants)
        assertNotNull(form.state.value.notice)
    }

    @Test
    fun aFailedPauseLeavesTheBillAsItWas() = draftTest {
        source.controlResult = AppResult.Failure(CommonError.NoConnection())
        val form = open(phone)
        form.onPauseToggled()
        runCurrent()
        assertNotNull(form.state.value.error)
        assertTrue(form.state.value.isPaused)
        assertFalse(form.state.value.busy)
    }

    @Test
    fun deletingABillIsConfirmedAndAFailureCanBeTriedAgain() = draftTest {
        source.deleteResult = AppResult.Failure(CommonError.NoConnection())
        val form = open(phone)
        form.onDeleteConfirmed()
        runCurrent()
        assertTrue(source.deletions.isEmpty())
        form.onDeleteRequested()
        form.onDeleteConfirmed()
        runCurrent()
        assertNotNull(form.state.value.deleteError)
        assertNotNull(form.state.value.deleteConfirmation)
        assertNull(form.state.value.redirectTo)

        source.deleteResult = AppResult.Success(Unit)
        form.onDeleteConfirmed()
        runCurrent()
        assertNull(form.state.value.deleteConfirmation)
        assertEquals(RedirectTo.Deleted, form.state.value.redirectTo)
        assertEquals(2, source.deletions.size)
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
            controlRecurringExpenseUseCase = ControlRecurringExpenseUseCase(source),
            deleteRecurringExpenseUseCase = DeleteRecurringExpenseUseCase(source),
            trackAnalyticsEventUseCase = TrackAnalyticsEventUseCase(references.analytics),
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
