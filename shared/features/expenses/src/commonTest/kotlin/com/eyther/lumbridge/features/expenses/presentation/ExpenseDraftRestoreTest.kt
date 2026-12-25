package com.eyther.lumbridge.features.expenses.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModelStore
import com.eyther.lumbridge.core.domain.errors.CommonError
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.expenses.data.fixtures.ExpenseFormFixture
import com.eyther.lumbridge.features.expenses.domain.errors.ReceiptError
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseCategoryDomain
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseDomain
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseReceiptDomain
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseSplitMethodDomain
import com.eyther.lumbridge.features.expenses.domain.model.OriginalAmountDomain
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.ExpenseFormScreenViewModel
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.ExpenseFormScreenViewModelContract.RedirectTo
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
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

        val restored = closeApp()
        assertTrue(open(restored).state.value.photoNotKept)
        // Closed a second time without having added it again.
        val after = open(
            SavedStateHandle.createHandle(
                restoredState = restored.savedStateProvider().saveState(),
                defaultState = null,
            ),
        )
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
    fun aPhotoTakenWhileTheAppWasClosedWaitsForItsForm() = draftTest {
        for (editing in listOf(false, true)) {
            val id = if (editing) dinner.id else null
            val handle = SavedStateHandle()
            fixture.loadedExpense = if (editing) dinner else null
            val before = open(handle, expenseId = id)
            before.onTitleChanged("Fish market")
            before.onAmountChanged("48.00")
            before.onReceiptPickerOpened()
            runCurrent()

            // The camera answers before the form has loaded.
            fixture.accountResult = CompletableDeferred()
            val after = open(closeApp(handle), expenseId = id)
            after.onReceiptPicked(byteArrayOf(1, 2, 3))
            runCurrent()
            assertFalse(after.state.value.readyForInput)
            fixture.accountResult.complete(AppResult.Success(fixture.account))
            runCurrent()
            assertNotNull(after.state.value.receiptPhoto)
            assertFalse(after.state.value.photoNotKept)
            val savedPhotos = fixture.receipts.saveCalls
            after.onSave()
            runCurrent()
            assertEquals(RedirectTo.Saved, after.state.value.redirectTo)
            assertEquals(savedPhotos + 1, fixture.receipts.saveCalls)
        }
    }

    @Test
    fun aHeldPhotoCanBeSavedOnceItsReceiptLoadsAgain() = draftTest {
        fixture.loadedExpense = dinner
        val before = open(phone, expenseId = dinner.id)
        before.onReceiptPickerOpened()
        runCurrent()

        fixture.receipts.readGate =
            CompletableDeferred(AppResult.Failure(CommonError.NoConnection()))
        val after = open(closeApp(), expenseId = dinner.id)
        assertNotNull(after.state.value.receiptError)
        after.onReceiptPicked(byteArrayOf(1, 2, 3))
        runCurrent()
        assertNotNull(after.state.value.receiptPhoto)
        assertFalse(after.state.value.canSave)
        assertNotNull(after.state.value.receiptError, "It is what can be tried again")

        fixture.receipts.readGate = null
        after.onReceiptRetry()
        runCurrent()
        assertNull(after.state.value.receiptError)
        after.onSave()
        runCurrent()
        assertEquals(RedirectTo.Saved, after.state.value.redirectTo)
        assertNotNull(fixture.receipts.photo)
    }

    @Test
    fun aHeldPhotoNeverReplacesAReceiptNobodySaw() = draftTest {
        fixture.loadedExpense = dinner
        val theirs = ExpenseReceiptDomain(
            expenseId = dinner.id,
            accountId = dinner.accountId,
            objectPath = "first",
            version = 1,
        )
        fixture.receipts.receipt = theirs
        val before = open(phone, expenseId = dinner.id)
        before.onReceiptPickerOpened()
        runCurrent()

        fixture.receipts.receipt = theirs.copy(objectPath = "second", version = 2)
        val after = open(closeApp(), expenseId = dinner.id)
        after.onReceiptPicked(byteArrayOf(1, 2, 3))
        runCurrent()
        // Looking for another photo doesn't show the newer receipt either.
        after.onReceiptPickerOpened()
        after.onReceiptPickerCancelled()
        after.onSave()
        runCurrent()
        assertTrue(after.state.value.receiptPending)
        assertNotNull(after.state.value.receiptError)
        assertEquals("second", fixture.receipts.receipt?.objectPath)
    }

    @Test
    fun aChosenPhotoMovesWithItsExpenseToAnotherAccount() = draftTest {
        fixture.otherAccount = fixture.account.copy(id = "trip", name = "Trip")
        val model = open(phone)
        model.onTitleChanged("Fish market")
        model.onAmountChanged("48.00")
        model.onReceiptPicked(byteArrayOf(1, 2, 3))
        runCurrent()
        model.onAccountChanged("trip")
        runCurrent()
        model.onSave()
        runCurrent()
        assertEquals("trip", fixture.saved?.accountId)
        assertEquals("trip", fixture.receipts.receipt?.accountId)
    }

    @Test
    fun aPhotoThatNeverComesBackIsNamedAndACancelledOneIsNot() = draftTest {
        val before = open(phone)
        before.onTitleChanged("Fish market")
        before.onReceiptPickerOpened()
        runCurrent()
        val after = open(closeApp())
        assertTrue(after.state.value.photoNotKept)
        after.onReceiptPickerCancelled()
        assertFalse(after.state.value.photoNotKept)
    }

    @Test
    fun aPhotoThatCannotBeReadWhileLoadingIsNamed() = draftTest {
        val before = open(phone)
        before.onTitleChanged("Fish market")
        before.onReceiptPickerOpened()
        runCurrent()
        fixture.accountResult = CompletableDeferred()
        val after = open(closeApp())
        fixture.receipts.prepareError = ReceiptError.InvalidPhoto()
        after.onReceiptPicked(byteArrayOf(1))
        runCurrent()
        fixture.accountResult.complete(AppResult.Success(fixture.account))
        runCurrent()
        assertTrue(after.state.value.photoNotKept)
        assertNotNull(after.state.value.receiptError)
    }

    @Test
    fun aPhotoForAnExpenseThatHadBeenSavedIsNamedThere() = draftTest {
        val before = open(phone)
        before.onTitleChanged("Fish market")
        before.onAmountChanged("48.00")
        runCurrent()
        fixture.saveResult = AppResult.Failure(CommonError.NoConnection())
        before.onSave()
        runCurrent()
        before.onReceiptPickerOpened()
        runCurrent()

        fixture.loadedExpense = fixture.saved?.copy(version = 1)
        fixture.accountResult = CompletableDeferred()
        val after = open(closeApp())
        after.onReceiptPicked(byteArrayOf(1, 2, 3))
        runCurrent()
        fixture.accountResult.complete(AppResult.Success(fixture.account))
        runCurrent()
        val redirect = after.state.value.redirectTo
        assertTrue(assertIs<RedirectTo.AlreadySaved>(redirect).photoMayBeMissing)
    }

    @Test
    fun anExpenseThatHadBeenSavedOpensInsteadOfItsForm() = draftTest {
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
        val after = open(closeApp())
        val id = fixture.saved?.id.orEmpty()
        assertEquals(
            RedirectTo.AlreadySaved(accountId = "home", expenseId = id, photoMayBeMissing = false),
            after.state.value.redirectTo,
        )
        after.onNavigationHandled()
        runCurrent()
        assertNull(after.state.value.redirectTo)
    }

    @Test
    fun anExpenseSavedWithoutItsPhotoSaysSo() = draftTest {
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
        val redirect = open(closeApp()).state.value.redirectTo
        assertTrue(assertIs<RedirectTo.AlreadySaved>(redirect).photoMayBeMissing)
    }

    @Test
    fun aSavedExpenseClosesItsFormOnce() = draftTest {
        val before = open(phone)
        before.onTitleChanged("Fish market")
        before.onAmountChanged("48.00")
        runCurrent()
        before.onSave()
        runCurrent()

        fixture.loadedExpense = fixture.saved?.copy(version = 1)
        val after = fixture.viewModel(savedStateHandle = closeApp())
        store.put("after", after)
        assertEquals(RedirectTo.Saved, after.state.value.redirectTo)
        after.onNavigationHandled()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { after.state.collect() }
        runCurrent()
        assertNull(after.state.value.redirectTo)
    }

    @Test
    fun aKeptExpenseWaitsForItsPeopleBeforeItCanBeChanged() = draftTest {
        open(phone).onTitleChanged("Fish market")
        runCurrent()

        fixture.accountResult =
            CompletableDeferred(AppResult.Failure(CommonError.NoConnection()))
        val waiting = closeApp()
        val offline = open(waiting)
        assertFalse(offline.state.value.readyForInput)
        assertNotNull(offline.state.value.error)
        // Closed again before it could load: it is still there.
        val closedAgain = SavedStateHandle.createHandle(
            restoredState = waiting.savedStateProvider().saveState(),
            defaultState = null,
        )
        fixture.accountResult = CompletableDeferred(AppResult.Success(fixture.account))
        val after = open(closedAgain)
        assertTrue(after.state.value.readyForInput)
        assertEquals("Fish market", after.state.value.title)
    }

    @Test
    fun whatIsTypedWhileThePeopleLoadIsKeptToo() = draftTest {
        fixture.accountResult = CompletableDeferred()
        val before = open(phone)
        assertTrue(before.state.value.readyForInput)
        before.onTitleChanged("Fish market")
        runCurrent()
        val saved = closeApp()
        fixture.accountResult.complete(AppResult.Success(fixture.account))
        runCurrent()
        assertEquals("Fish market", before.state.value.title)
        assertEquals(setOf("you", "alex"), before.state.value.split.participants)

        val after = open(saved)
        assertEquals("Fish market", after.state.value.title)
        assertEquals(setOf("you", "alex"), after.state.value.split.participants)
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
    fun anEditComesBackEvenIfItDidArrive() = draftTest {
        fixture.loadedExpense = dinner
        val before = open(phone, expenseId = dinner.id)
        before.onTitleChanged("Dinner out")
        runCurrent()
        fixture.saveResult = AppResult.Failure(CommonError.NoConnection())
        before.onSave()
        runCurrent()

        fixture.loadedExpense = fixture.saved?.copy(version = 2)
        val after = open(closeApp(), expenseId = dinner.id)
        assertNull(after.state.value.redirectTo)
        assertEquals("Dinner out", after.state.value.title)
        fixture.saveResult = AppResult.Success(Unit)
        after.onSave()
        runCurrent()
        assertEquals(2, fixture.saved?.version)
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

    private fun closeApp(handle: SavedStateHandle = phone): SavedStateHandle =
        SavedStateHandle.createHandle(
            restoredState = handle.savedStateProvider().saveState(),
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
