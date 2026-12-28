package com.eyther.lumbridge.app.expenses

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.test.waitUntilExactlyOneExists
import com.eyther.lumbridge.app.expenses.data.ExpenseFormFixtureViewModel
import com.eyther.lumbridge.app.expenses.data.ReceiptScanForm
import com.eyther.lumbridge.app.expenses.data.scannedReceipt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

@OptIn(ExperimentalTestApi::class)
class ReceiptScanUiTest {
    private val viewModel = ExpenseFormFixtureViewModel(initial = scannedReceipt())

    @Test
    fun whatTheReceiptTicksCanBeChangedBeforeSaving() = runComposeUiTest {
        setContent { ReceiptScanForm(viewModel = viewModel) }
        onNodeWithText("Ticks off 4 things").performClick()
        waitUntilExactlyOneExists(hasTestTag("bought_Leite"))
        onNodeWithText("CHOC LEITE AVELA. Is this it?").assertExists()
        onNodeWithTag("bought_Leite").assertIsOff().performClick().assertIsOn()
        onNodeWithTag("bought_items_close").performClick()
        onNodeWithText("Ticks off 5 things").assertExists()
        assertEquals(5, viewModel.state.value.scan?.tickedIds?.size)
    }

    @Test
    fun thePhotoInTheCornerCanBeChangedOrDiscarded() = runComposeUiTest {
        setContent { ReceiptScanForm(viewModel = viewModel) }
        onNodeWithContentDescription("Change the receipt photo").performClick()
        onNodeWithText("Choose photo").assertExists()
        onNodeWithText("Discard").performClick()
        assertNull(viewModel.state.value.scan)
        onNodeWithTag("receipt_ticks").assertDoesNotExist()
        onNodeWithContentDescription("Add from a receipt").assertExists()
    }

    @Test
    fun readingCanBeStopped() = runComposeUiTest {
        viewModel.state.value = scannedReceipt(reading = true)
        mainClock.autoAdvance = false
        setContent { ReceiptScanForm(viewModel = viewModel) }
        mainClock.advanceTimeByFrame()
        onNodeWithTag("save_expense").assertDoesNotExist()
        onNodeWithTag("cancel_reading").performClick()
        mainClock.advanceTimeByFrame()
        onNodeWithTag("save_expense").assertExists()
    }
}
