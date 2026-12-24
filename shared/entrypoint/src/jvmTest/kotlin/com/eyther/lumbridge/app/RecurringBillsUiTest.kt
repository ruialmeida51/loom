package com.eyther.lumbridge.app

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.runSkikoComposeUiTest
import com.eyther.lumbridge.app.demo.LoomDemoApp
import com.eyther.lumbridge.app.testutil.awaitLoadedDestination
import com.eyther.lumbridge.app.testutil.capture
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class RecurringBillsUiTest {
    @Test
    fun anExpenseStartedFromHomeNamesItsAccountAndCanMoveToATrip() =
        runSkikoComposeUiTest(size = Size(440f, 900f)) {
            startApp()
            onNodeWithTag("home_add_expense").performScrollTo().performClick()
            waitUntil(timeoutMillis = 5000) {
                onAllNodesWithTag("expense_account_picker").fetchSemanticsNodes().isNotEmpty()
            }
            onNodeWithText("Account").assertExists()
            onNodeWithTag("expense_account_picker").performClick()
            onNodeWithTag("expense_account_Porto weekend").performClick()
            waitUntil(timeoutMillis = 5000) {
                onAllNodesWithText("Porto weekend").fetchSemanticsNodes().isNotEmpty()
            }
            onNodeWithTag("expense_title").performTextInput("Port tasting")
            onNodeWithTag("expense_amount").performTextInput("30.00")
            onNodeWithTag("save_expense").performClick()
            waitUntil(timeoutMillis = 5000) {
                onAllNodesWithTag("save_expense").fetchSemanticsNodes().isEmpty()
            }
            onNodeWithTag("navigation_money").performClick()
            awaitLoadedDestination(tag = "expenses_content")
            onNodeWithTag("account_chip_Porto weekend").performClick()
            waitUntil(timeoutMillis = 5000) {
                onAllNodesWithText("Port tasting").fetchSemanticsNodes().isNotEmpty()
            }
        }

    @Test
    fun recurringBillsOpenFromBalancesAndNewOnesStartRepeating() =
        runSkikoComposeUiTest(size = Size(440f, 900f)) {
            startApp()
            onNodeWithTag("navigation_money").performClick()
            awaitLoadedDestination(tag = "expenses_content")
            onNodeWithTag("see_balances").performClick()
            awaitLoadedDestination(tag = "balances_content")
            onNodeWithTag("balances_content")
                .performScrollToNode(hasTestTag("recurring_bills_row"))
            onNodeWithText("Next: Internet", substring = true).assertExists()
            onNodeWithTag("recurring_bills_row").performClick()
            awaitLoadedDestination(tag = "recurring_content")
            // The bill the summary names is listed on the screen it opens.
            waitUntil(timeoutMillis = 5000) {
                onAllNodesWithTag("recurring_bill_Internet").fetchSemanticsNodes().isNotEmpty()
            }
            capture("recurring-bills-light")
            onNodeWithTag("new_recurring_bill").performClick()
            waitUntil(timeoutMillis = 5000) {
                onAllNodesWithTag("expense_recurring").fetchSemanticsNodes().isNotEmpty()
            }
            onNodeWithTag("expense_recurring").performScrollTo().assertIsSelected()
            onNodeWithTag("expense_repeat_day").assertExists()
        }

    private fun ComposeUiTest.startApp() {
        setContent { LoomDemoApp() }
        waitUntil(timeoutMillis = 10_000) {
            onAllNodesWithTag("home_content").fetchSemanticsNodes().isNotEmpty() &&
                onAllNodesWithTag("loading_rows").fetchSemanticsNodes().isEmpty()
        }
    }
}
