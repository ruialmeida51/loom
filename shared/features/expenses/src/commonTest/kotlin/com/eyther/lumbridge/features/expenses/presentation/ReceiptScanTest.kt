package com.eyther.lumbridge.features.expenses.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModelStore
import com.eyther.lumbridge.core.domain.errors.CommonError
import com.eyther.lumbridge.core.domain.today
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.expenses.data.fixtures.ExpenseFormFixture
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseCategoryDomain
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.ExpenseFormScreenViewModelContract
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.ExpenseFormScreenViewModelContract.RedirectTo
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
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.minus

@OptIn(ExperimentalCoroutinesApi::class)
class ReceiptScanTest {
    private val yesterday = today("UTC").minus(value = 1, unit = DateTimeUnit.DAY)
    private val market = listOf(
        "MERCADO DA VILA",
        "$yesterday",
        "PAO MISTURA 1,95",
        "OVOS SOLO M 2,49",
        "CHOC LEITE 0,99",
        "TOTAL A PAGAR 23,47",
    )

    @Test
    fun aPhotoFillsTheFormAndSavingTicksTheList() = scanTest {
        fixture.shopping.put("Eggs", "Pão", "Leite", "Sal")
        fixture.reader.rows = market
        val model = open()
        pick(model)

        assertEquals("Mercado da Vila", model.state.value.title)
        assertEquals("23.47", model.state.value.amount)
        assertEquals(yesterday, model.state.value.occurredOn)
        assertEquals(ExpenseCategoryDomain.GROCERIES, model.state.value.category)
        val scan = assertNotNull(model.state.value.scan)
        assertEquals("Groceries", scan.listName)
        assertEquals(setOf("Eggs", "Pão"), scan.tickedIds)
        assertEquals(setOf("Eggs", "Pão", "Leite"), scan.items.map { it.item.id }.toSet())

        model.onBoughtItemToggled("Leite")
        model.onBoughtItemToggled("Eggs")
        save(model)

        assertEquals(listOf("Pão", "Leite"), fixture.shopping.ticked())
        assertEquals(1, fixture.receipts.saveCalls)
        val saved = assertNotNull(model.state.value.redirectTo as RedirectTo.Saved?)
        assertEquals(2, saved.ticked)
        assertEquals(model.state.value.saveAmount, saved.amount)
    }

    @Test
    fun whatWasTypedStaysAndTheNextPhotoReplacesTheOneBefore() = scanTest {
        fixture.reader.rows = market
        val model = open()
        model.onTitleChanged("Sunday lunch")
        pick(model)
        assertEquals("Sunday lunch", model.state.value.title)
        assertEquals("23.47", model.state.value.amount)

        fixture.reader.rows = listOf("PADARIA CENTRAL", "TOTAL 4,20")
        pick(model)
        assertEquals("Sunday lunch", model.state.value.title)
        assertEquals("4.20", model.state.value.amount)
        assertEquals(today("UTC"), model.state.value.occurredOn)

        model.onAmountChanged("5.00")
        fixture.reader.rows = market
        pick(model)
        assertEquals("5.00", model.state.value.amount)
    }

    @Test
    fun aReceiptThatCannotBeReadIsKeptAsAPhoto() = scanTest {
        val model = open()
        pick(model)
        assertNotNull(model.state.value.scanNotice)
        assertNotNull(model.state.value.receiptPhoto)

        model.onTitleChanged("Bakery")
        model.onAmountChanged("3.00")
        runCurrent()
        assertNull(model.state.value.scanNotice)
        save(model)
        assertEquals(1, fixture.receipts.saveCalls)
        assertEquals(0, fixture.shopping.saveCalls)
    }

    @Test
    fun cancellingTheReadingLeavesTheFormAsItWas() = scanTest {
        fixture.reader.rows = market
        val gate = CompletableDeferred<Unit>()
        fixture.reader.gate = gate
        val model = open()
        pick(model)
        assertTrue(model.state.value.readingReceipt)
        assertFalse(model.state.value.canSave)

        model.onReadingCancelled()
        gate.complete(Unit)
        runCurrent()
        assertNull(model.state.value.scan)
        assertNull(model.state.value.receiptPhoto)
        assertEquals("", model.state.value.amount)
        model.onTitleChanged("Bus")
        model.onAmountChanged("2.00")
        runCurrent()
        assertTrue(model.state.value.canSave)
    }

    @Test
    fun cancellingTheNextPhotoKeepsTheOneBefore() = scanTest {
        fixture.shopping.put("Ovos")
        fixture.reader.rows = market
        val model = open()
        pick(model)
        val photo = assertNotNull(model.state.value.receiptPhoto)
        val scan = assertNotNull(model.state.value.scan)

        fixture.reader.gate = CompletableDeferred()
        pick(model)
        assertTrue(model.state.value.readingReceipt)
        model.onReadingCancelled()
        runCurrent()

        assertFalse(model.state.value.readingReceipt)
        assertEquals(photo, model.state.value.receiptPhoto)
        assertEquals(scan, model.state.value.scan)
        assertEquals("23.47", model.state.value.amount)
    }

    @Test
    fun listsThatCannotBeLoadedAreSaidSoAndTriedAgain() = scanTest {
        fixture.shopping.put("Ovos")
        fixture.shopping.loadFailure = AppResult.Failure(CommonError.NoConnection())
        fixture.reader.rows = market
        val model = open()
        pick(model)
        assertEquals("23.47", model.state.value.amount)
        assertEquals(true, model.state.value.scan?.listsUnread)

        // Chosen after the reading, so trying again leaves it alone.
        model.onDateChanged(today("UTC"))
        model.onCategoryChanged(ExpenseCategoryDomain.OTHER)
        fixture.shopping.loadFailure = null
        model.onListsRetried()
        runCurrent()
        assertEquals(false, model.state.value.scan?.listsUnread)
        assertEquals(setOf("Ovos"), model.state.value.scan?.tickedIds)
        assertEquals(today("UTC"), model.state.value.occurredOn)
        assertEquals(ExpenseCategoryDomain.OTHER, model.state.value.category)
    }

    @Test
    fun aPhotoNobodyNeedsIsNotMissedAfterTheAppWasClosed() = scanTest {
        listOf(false to emptyList(), true to listOf("Ovos")).forEach { (missed, onTheList) ->
            fixture.shopping.put(*onTheList.toTypedArray())
            fixture.reader.rows = market
            val handle = SavedStateHandle()
            val model = open(handle = handle)
            pick(model)
            model.onKeepsPhotoChanged(false)
            // Another photo is no more to be kept than the one before.
            pick(model)

            val after = open(handle = handle.closeApp())
            assertEquals(missed, after.state.value.photoNotKept)
        }
    }

    @Test
    fun aPhotoNobodyKeepsIsNotUploaded() = scanTest {
        fixture.shopping.put("Ovos")
        fixture.reader.rows = market
        val model = open()
        pick(model)
        model.onKeepsPhotoChanged(false)
        save(model)

        assertEquals(0, fixture.receipts.saveCalls)
        assertEquals(listOf("Ovos"), fixture.shopping.ticked())
    }

    @Test
    fun tryingTheTicksAgainRepeatsNeitherTheExpenseNorThePhoto() = scanTest {
        fixture.shopping.put("Ovos")
        fixture.shopping.saveFailure = AppResult.Failure(CommonError.NoConnection())
        fixture.reader.rows = market
        val model = open()
        pick(model)
        save(model)
        assertTrue(model.state.value.receiptPending)
        assertNotNull(model.state.value.receiptError)
        assertNull(model.state.value.redirectTo)

        fixture.shopping.saveFailure = null
        save(model)
        assertEquals(1, fixture.saveCalls)
        assertEquals(1, fixture.receipts.saveCalls)
        assertEquals(listOf("Ovos"), fixture.shopping.ticked())
        assertFalse(model.state.value.receiptPending)
        assertNotNull(model.state.value.redirectTo)
    }

    @Test
    fun scanningOpensTheCameraOnceAndNotAgainAfterTheAppWasClosed() = scanTest {
        val handle = SavedStateHandle()
        val model = open(handle = handle, scans = true)
        assertEquals(RedirectTo.TakeReceiptPhoto, model.state.value.redirectTo)
        model.onNavigationHandled()
        model.onReceiptPickerCancelled()
        runCurrent()
        assertNull(model.state.value.redirectTo)

        val after = open(handle = handle.closeApp(), scans = true)
        assertNull(after.state.value.redirectTo)
    }

    private fun SavedStateHandle.closeApp(): SavedStateHandle =
        SavedStateHandle.createHandle(savedStateProvider().saveState(), null)

    private class Scan(val test: TestScope) {
        val fixture = ExpenseFormFixture()
        val store = ViewModelStore()
        private var opened = 0

        fun open(
            handle: SavedStateHandle = SavedStateHandle(),
            scans: Boolean = false,
        ): ExpenseFormScreenViewModelContract {
            val model = fixture.viewModel(savedStateHandle = handle, scans = scans)
            store.put("form${opened++}", model)
            test.backgroundScope.launch(UnconfinedTestDispatcher(test.testScheduler)) {
                model.state.collect()
            }
            test.runCurrent()
            return model
        }

        fun pick(model: ExpenseFormScreenViewModelContract) {
            model.onReceiptPicked(byteArrayOf(1, 2, 3))
            test.runCurrent()
        }

        fun save(model: ExpenseFormScreenViewModelContract) {
            test.runCurrent()
            model.onSave()
            test.runCurrent()
        }

        fun runCurrent() = test.runCurrent()
    }

    private fun scanTest(body: suspend Scan.() -> Unit) = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val scan = Scan(test = this)
        scan.fixture.accountResult.complete(AppResult.Success(scan.fixture.account))
        scan.fixture.membersResult.complete(AppResult.Success(scan.fixture.members))
        try {
            scan.body()
        } finally {
            scan.store.clear()
            Dispatchers.resetMain()
        }
    }
}
