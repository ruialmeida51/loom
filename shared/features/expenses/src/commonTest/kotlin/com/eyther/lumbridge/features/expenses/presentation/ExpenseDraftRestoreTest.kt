package com.eyther.lumbridge.features.expenses.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModelStore
import com.eyther.lumbridge.core.domain.errors.CommonError
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.expenses.data.fixtures.ExpenseFormFixture
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseCategoryDomain
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseDomain
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseSplitMethodDomain
import com.eyther.lumbridge.features.expenses.domain.model.OriginalAmountDomain
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.ExpenseFormScreenViewModel
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.ExpenseFormScreenViewModelContract.RedirectTo
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.CompletableDeferred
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

/** What an expense form keeps when the system closes the app in the background. */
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
        assertTrue(after.state.value.photoNotKept)
        // There is nothing to try again: the photo has to be added again.
        assertNull(after.state.value.receiptError)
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

    @Test
    fun anExpenseWhoseAnswerNeverCameIsDoneOnceItIsFound() = draftTest {
        val before = open(phone)
        before.onTitleChanged("Fish market ")
        before.onAmountChanged("48")
        runCurrent()
        fixture.saveResult = AppResult.Failure(CommonError.NoConnection())
        before.onSave()
        runCurrent()
        assertNull(before.state.value.redirectTo)

        // It never arrived: still a new expense, as it was typed.
        val stillNew = open(closeApp())
        assertNull(stillNew.state.value.redirectTo)
        assertEquals("Fish market ", stillNew.state.value.title)
        assertFalse(stillNew.state.value.editing)

        fixture.loadedExpense = fixture.saved?.copy(title = "Fish market", version = 1)
        assertEquals(RedirectTo.Saved, open(closeApp()).state.value.redirectTo)
    }

    @Test
    fun anExpenseSavedWithoutItsPhotoComesBackToSaySo() = draftTest {
        val before = open(phone)
        before.onTitleChanged("Fish market")
        before.onAmountChanged("48.00")
        before.onReceiptPicked(byteArrayOf(1, 2, 3))
        runCurrent()
        fixture.receipts.saveError = CommonError.NoConnection()
        before.onSave()
        runCurrent()
        assertTrue(before.state.value.receiptPending)

        fixture.loadedExpense = fixture.saved?.copy(version = 1)
        val after = open(closeApp())
        assertNull(after.state.value.redirectTo)
        assertTrue(after.state.value.photoNotKept)
        assertTrue(after.state.value.receiptReady)
        fixture.receipts.saveError = null
        after.onReceiptPicked(byteArrayOf(1, 2, 3))
        runCurrent()
        assertFalse(after.state.value.photoNotKept)
        after.onSave()
        runCurrent()
        assertEquals(1, fixture.saved?.version, "It corrects the saved expense")
        assertEquals(fixture.saved?.id, fixture.receipts.receipt?.expenseId)
        assertEquals(RedirectTo.Saved, after.state.value.redirectTo)
    }

    @Test
    fun aTypedAmountKeepsTheCurrencyItWasTypedIn() = draftTest {
        fixture.loadedExpense = dinner
        open(phone, expenseId = dinner.id).onAmountChanged("12")
        runCurrent()

        fixture.loadedExpense = dinner.copy(
            title = "Theirs",
            amountMinor = 1150,
            original = OriginalAmountDomain(currency = "GBP", amountMinor = 1000, rate = "1.15"),
            shares = mapOf("you" to 575L, "alex" to 575L),
            version = 2,
        )
        val after = open(closeApp(), expenseId = dinner.id)
        assertEquals("Theirs", after.state.value.title)
        assertEquals("12", after.state.value.amount)
        assertNull(after.state.value.entryCurrency)
        assertNotNull(after.state.value.notice)
        after.onSave()
        runCurrent()
        assertEquals(1200L, fixture.saved?.amountMinor)
        assertNull(fixture.saved?.original)
        assertEquals(2, fixture.saved?.version)
    }

    @Test
    fun anEditThatDidArriveIsDoneWithoutANotice() = draftTest {
        fixture.loadedExpense = dinner
        val before = open(phone, expenseId = dinner.id)
        before.onTitleChanged("Dinner out")
        runCurrent()
        fixture.saveResult = AppResult.Failure(CommonError.NoConnection())
        before.onSave()
        runCurrent()

        fixture.loadedExpense = fixture.saved?.copy(version = 2)
        val after = open(closeApp(), expenseId = dinner.id)
        assertEquals(RedirectTo.Saved, after.state.value.redirectTo)
        assertNull(after.state.value.notice)
    }

    @Test
    fun aSplitNobodyTouchedIncludesWhoJoinedSince() = draftTest {
        open(phone).onTitleChanged("Fish market")
        runCurrent()

        fixture.live(people = listOf("you", "alex", "sam"))
        val after = open(closeApp())
        assertEquals("Fish market", after.state.value.title)
        assertEquals(setOf("you", "alex", "sam"), after.state.value.split.participants)
        assertNull(after.state.value.notice)
    }

    @Test
    fun whoeverLeftTheAccountLeavesTheSplitAndThePersonIsTold() = draftTest {
        fixture.live(people = listOf("you", "alex", "sam"))
        val before = open(phone)
        before.onSplitParticipantToggled("alex")
        before.onPayerChanged("sam")
        runCurrent()

        fixture.live(people = listOf("you", "alex"))
        val after = open(closeApp())
        assertEquals(setOf("you"), after.state.value.split.participants)
        assertEquals("you", after.state.value.paidBy)
        assertNotNull(after.state.value.notice)
    }

    private val dinner = ExpenseDomain(
        id = "dinner",
        title = "Dinner",
        amountMinor = 1000,
        paidBy = "you",
        category = ExpenseCategoryDomain.OTHER,
        occurredOn = LocalDate(2026, 11, 18),
        shares = mapOf("you" to 500L, "alex" to 500L),
        accountId = "home",
        version = 1,
        createdBy = "you",
        splitMethod = ExpenseSplitMethodDomain.EQUAL,
    )

    private fun ExpenseFormFixture.live(people: List<String>) {
        val names = people.toSet()
        accountResult = CompletableDeferred(
            AppResult.Success(account.copy(memberIds = names)),
        )
        membersResult = CompletableDeferred(
            AppResult.Success(people.map { MemberDomain(id = it, name = it, role = "member") }),
        )
    }

    private fun closeApp(): SavedStateHandle =
        SavedStateHandle.createHandle(
            restoredState = phone.savedStateProvider().saveState(),
            defaultState = null,
        )

    private fun TestScope.open(
        savedStateHandle: SavedStateHandle,
        expenseId: String? = null,
    ): ExpenseFormScreenViewModel {
        val viewModel = fixture.viewModel(
            savedStateHandle = savedStateHandle,
            expenseId = expenseId,
        )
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
