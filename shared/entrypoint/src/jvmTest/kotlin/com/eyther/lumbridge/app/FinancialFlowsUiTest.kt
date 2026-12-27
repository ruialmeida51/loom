package com.eyther.lumbridge.app

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.SkikoComposeUiTest
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.runSkikoComposeUiTest
import androidx.compose.ui.unit.Density
import com.eyther.lumbridge.app.demo.LoomDemoApp
import com.eyther.lumbridge.app.testutil.awaitLoadedDestination
import com.eyther.lumbridge.app.testutil.capture
import com.eyther.lumbridge.features.settings.data.local.ThemePreferences
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class FinancialFlowsUiTest {
    @Test
    fun tripSpendingUsesItsOwnCurrencyAndWeightedRepayments() =
        runSkikoComposeUiTest(size = Size(440f, 760f)) {
            startApp()
            onNodeWithTag("navigation_money").performClick()
            awaitLoadedDestination(tag = "expenses_content")
            onNodeWithTag("balances_actions").performClick()
            onNodeWithText("All accounts").performClick()
            onNodeWithText("New trip or event").performClick()
            onNodeWithTag("account_name").performTextInput("Lisbon weekend")
            onNodeWithTag("account_currency").performScrollTo().performClick()
            onNodeWithText("GBP").performClick()
            onNodeWithTag("save_expense_account").performClick()
            waitUntil(timeoutMillis = 5000) {
                onAllNodesWithText("Lisbon weekend").fetchSemanticsNodes().isNotEmpty()
            }
            awaitLoadedDestination(tag = "expenses_content")
            onNodeWithTag("add_expense").performClick()
            onNodeWithTag("expense_title").performTextInput("Beach groceries")
            onNodeWithTag("expense_amount").performTextInput("30.00")
            onNodeWithTag("split_method_pill").performScrollTo().performClick()
            onNodeWithTag("split_method_shares").performClick()
            onNodeWithContentDescription("Share for You").performTextReplacement("2")
            capture("split-shares-light")
            onNodeWithTag("confirm_expense_split").performClick()
            onNodeWithTag("save_expense").performClick()
            waitUntil(timeoutMillis = 5000) {
                onAllNodesWithText("Beach groceries").fetchSemanticsNodes().isNotEmpty()
            }
            selectAccount("Everyday")
            onNodeWithText("Beach groceries").assertDoesNotExist()
            selectAccount("Lisbon weekend")
            onNodeWithText("Beach groceries").assertExists()
            onNodeWithTag("see_balances").performClick()
            capture("trip-balances-light")
            onAllNodesWithTag("record_payment").onFirst().performClick()
            waitUntil(timeoutMillis = 5_000) {
                onAllNodesWithTag("repayment_amount").fetchSemanticsNodes().isNotEmpty()
            }
            onNodeWithTag("repayment_amount").assertTextContains("7.50")
            capture("repayment-light")
            onNodeWithTag("record_repayment_submit").performClick()
            waitUntil(timeoutMillis = 5000) {
                onAllNodesWithTag("record_repayment_submit").fetchSemanticsNodes().isEmpty()
            }
            onNodeWithContentDescription("Back").performClick()
            onNodeWithTag("balances_actions").performClick()
            onNodeWithText("All accounts").performClick()
            capture("trip-accounts-light")
        }

    @Test
    fun expenseDetailsEditAndDeleteReturnToTheSameAccount() =
        runSkikoComposeUiTest(size = Size(440f, 760f)) {
            startApp()
            onNodeWithTag("home_add_expense").performScrollTo().performClick()
            onNodeWithTag("expense_title").performTextInput("Electrician")
            onNodeWithTag("expense_amount").performTextInput("12.00")
            onNodeWithTag("save_expense").performClick()
            waitUntil(timeoutMillis = 5000) {
                onAllNodesWithTag("home_content").fetchSemanticsNodes().isNotEmpty() &&
                    onAllNodesWithTag("loading_rows").fetchSemanticsNodes().isEmpty()
            }
            onNodeWithTag("navigation_money").performClick()
            awaitLoadedDestination(tag = "expenses_content")
            onNodeWithTag("expenses_content").performScrollToNode(hasText("Electrician"))
            onNodeWithText("Electrician").performClick()
            awaitLoadedDestination(tag = "expense_details_content")
            onNodeWithText("Expense").assertIsDisplayed()
            onNodeWithTag("record_menu").performClick()
            onNodeWithText("Share").assertIsDisplayed()
            capture("expense-details-share")
            onNodeWithText("Edit").performClick()
            onNodeWithTag("expense_title").performTextReplacement("Electrician final")
            onNodeWithTag("expense_amount").performTextReplacement("18.00")
            onNodeWithTag("save_expense").performClick()
            waitUntil(timeoutMillis = 5000) {
                onAllNodesWithTag("expense_details_content").fetchSemanticsNodes().isNotEmpty()
            }
            awaitLoadedDestination(tag = "expense_details_content")
            onNodeWithText("Electrician final").assertExists()
            onNodeWithText("€18.00").assertExists()
            capture("expense-details-light")
            onNodeWithTag("record_menu").performClick()
            onNodeWithText("Delete").performClick()
            onNodeWithTag("confirm_delete_expense").performClick()
            waitUntil(timeoutMillis = 5000) {
                onAllNodesWithTag("expense_details_content").fetchSemanticsNodes().isEmpty()
            }
            onNodeWithTag("expenses_content").assertIsDisplayed()
            onNodeWithText("Electrician final").assertDoesNotExist()
            onNodeWithContentDescription("Back").assertDoesNotExist()
        }

    @Test
    fun anExpenseStartsAndStopsRepeatingFromItsOwnForm() =
        runSkikoComposeUiTest(size = Size(440f, 860f)) {
            startApp()
            onNodeWithTag("navigation_money").performClick()
            editExpense(title = "Friday night dinner")
            onNodeWithTag("expense_bill").assertDoesNotExist()
            onNodeWithTag("expense_recurring").performScrollTo().assertTextContains("Never")
            chooseRepeat(option = "Every month")
            onNodeWithTag("expense_recurring").assertTextContains("on day", substring = true)
            onNodeWithText("Edit expense").assertExists()
            capture("expense-repeat-start")
            saveExpense()

            // From now on it has a bill, which can also be paused on its own page.
            editExpense(title = null)
            onNodeWithTag("expense_recurring").performScrollTo().assertTextContains("Every month")
            chooseRepeat(option = "Never")
            onNodeWithTag("expense_recurring").assertTextContains("Pauses", substring = true)
            capture("expense-repeat-stop")
            chooseRepeat(option = "Every month")
            onNodeWithTag("expense_bill").performScrollTo().performClick()
            awaitLoadedDestination(tag = "recurring_form_content")
            onNodeWithTag("record_menu").performClick()
            onNodeWithText("Pause").performClick()
            waitUntil(timeoutMillis = 5_000) {
                onAllNodesWithText("Paused").fetchSemanticsNodes().isNotEmpty()
            }
            onNodeWithContentDescription("Back").performClick()
            waitUntil(timeoutMillis = 5_000) {
                onAllNodes(hasTestTag("expense_recurring") and hasText("Never"))
                    .fetchSemanticsNodes()
                    .isNotEmpty()
            }

            chooseRepeat(option = "Every month")
            onNodeWithTag("expense_recurring").assertTextContains("Continues", substring = true)
            saveExpense()
            onNodeWithContentDescription("Back").performClick()
            awaitLoadedDestination(tag = "expenses_content")
            onNodeWithTag("money_bills").performClick()
            onNodeWithTag("recurring_bill_Friday night dinner").assertExists()
            onNodeWithText("Paused").assertDoesNotExist()
        }

    /** @param title The expense to open first; null when it is open. */
    private fun SkikoComposeUiTest.editExpense(title: String?) {
        if (title != null) {
            awaitLoadedDestination(tag = "expenses_content")
            onNodeWithTag("expenses_content").performScrollToNode(hasText(title))
            onNodeWithText(title).performClick()
        }
        awaitLoadedDestination(tag = "expense_details_content")
        onNodeWithTag("record_menu").performClick()
        onNodeWithText("Edit").performClick()
        waitUntil(timeoutMillis = 5_000) {
            onAllNodesWithTag("expense_recurring").fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun SkikoComposeUiTest.chooseRepeat(option: String) {
        onNodeWithTag("expense_recurring").performScrollTo().performClick()
        onNode(hasText(option) and hasTestTag("expense_recurring").not()).performClick()
    }

    private fun SkikoComposeUiTest.saveExpense() {
        onNodeWithTag("save_expense").performClick()
        waitUntil(timeoutMillis = 5_000) {
            onAllNodesWithTag("save_expense").fetchSemanticsNodes().isEmpty()
        }
    }

    @Test
    fun percentagesAndExactAmountsHaveFocusedEditorsAndPreserveTheDraft() =
        runSkikoComposeUiTest(size = Size(440f, 760f)) {
            startApp()
            onNodeWithTag("home_add_expense").performScrollTo().performClick()
            onNodeWithTag("expense_title").performTextInput("Shared dinner")
            onNodeWithTag("expense_amount").performTextInput("12.00")
            onNodeWithTag("split_method_pill").performScrollTo().performClick()
            onNodeWithTag("split_method_percentages").performClick()
            onNodeWithContentDescription("Share for You").performTextReplacement("60")
            onNodeWithContentDescription("Share for Alex").performTextReplacement("40")
            onNodeWithContentDescription("Share for Sam").performTextReplacement("0")
            onNodeWithTag("confirm_expense_split").performClick()
            onNodeWithText("Split by percentages").assertExists()
            onNodeWithTag("split_method_pill").performScrollTo().performClick()
            onNodeWithText("€7.20").assertExists()
            onNodeWithContentDescription("Share for You").assertTextContains("60")
            onNodeWithTag("split_method_amounts").performClick()
            onNodeWithContentDescription("Share for You").performTextReplacement("6.00")
            onNodeWithContentDescription("Share for Alex").performTextReplacement("6.00")
            onNodeWithContentDescription("Share for Sam").performTextReplacement("0.00")
            onNodeWithTag("confirm_expense_split").performClick()
            onNodeWithTag("expense_title").assertTextContains("Shared dinner")
            onNodeWithTag("expense_category_picker").assertExists()
            onNodeWithTag("expense_date").performScrollTo().performClick()
            onNodeWithTag("pick_day").performClick()
            onNodeWithTag("form_sheet").assertIsDisplayed()
            capture("expense-date-light")
            onNodeWithTag("confirm_expense_date").performClick()
            onNodeWithTag("expense_amount").assertTextContains("12.00")
        }

    @Test
    fun splitControlsAndFooterStayReachableOnANarrowScreenWithLargerText() =
        runSkikoComposeUiTest(size = Size(360f, 640f), density = Density(1f, 1.4f)) {
            startApp()
            // Reading on to the news lifts the tiles clear of the floating button.
            onNodeWithTag("home_content").performScrollToNode(hasTestTag("home_feed_preview"))
            onNodeWithTag("home_add_expense").performScrollTo().performClick()
            onNodeWithTag("expense_amount").performTextInput("30.00")
            onNodeWithTag("expense_title").performTextInput("Weekend food")
            onNodeWithTag("split_method_pill").performScrollTo().performClick()
            onNodeWithTag("split_method_shares").performClick()
            onNodeWithContentDescription("Share for You")
                .performScrollTo()
                .performTextReplacement("2")
            onNodeWithTag("confirm_expense_split").assertIsDisplayed()
            capture("split-shares-narrow")
            onNodeWithTag("confirm_expense_split").performClick()
            onNodeWithTag("expense_title").assertTextContains("Weekend food")
            onNodeWithTag("save_expense").assertIsDisplayed()
        }

    @Test
    fun pausedTripBillsCanBeEditedResumedAndDeletedWithoutChangingPastExpenses() =
        runSkikoComposeUiTest(size = Size(440f, 760f)) {
            startApp()
            onNodeWithTag("navigation_money").performClick()
            awaitLoadedDestination(tag = "expenses_content")
            onNodeWithTag("balances_actions").performClick()
            onNodeWithText("All accounts").performClick()
            onNodeWithText("New trip or event").performClick()
            onNodeWithTag("account_name").performTextInput("Summer rental")
            onNodeWithTag("account_currency").performScrollTo().performClick()
            onNodeWithText("GBP").performClick()
            onNodeWithTag("save_expense_account").performClick()
            waitUntil(timeoutMillis = 5000) {
                onAllNodesWithText("Summer rental").fetchSemanticsNodes().isNotEmpty()
            }
            awaitLoadedDestination(tag = "expenses_content")
            onNodeWithTag("add_expense").performClick()
            onNodeWithTag("expense_title").performTextInput("Cottage rent")
            onNodeWithTag("expense_amount").performTextInput("90.00")
            onNodeWithTag("expense_category_picker").assertExists()
            onNodeWithTag("expense_recurring").performScrollTo().performClick()
            onNodeWithText("Every month").performClick()
            onNodeWithTag("save_expense").performClick()
            waitUntil(timeoutMillis = 5000) {
                onAllNodesWithText("Cottage rent").fetchSemanticsNodes().isNotEmpty()
            }
            onNodeWithTag("money_bills").performClick()
            waitUntil(timeoutMillis = 5000) {
                onAllNodesWithText("£90.00", substring = true).fetchSemanticsNodes().isNotEmpty()
            }
            onNodeWithTag("bills_monthly_total").assertTextContains("£90.00 a month", substring = true)
            onNodeWithTag("recurring_bill_Cottage rent").performScrollTo().performClick()
            awaitLoadedDestination(tag = "recurring_form_content")
            onNodeWithTag("record_menu").performClick()
            onNodeWithText("Pause").performClick()
            waitUntil(timeoutMillis = 5000) {
                onAllNodesWithText("Paused").fetchSemanticsNodes().isNotEmpty()
            }
            onNodeWithTag("expense_amount").performTextReplacement("100.00")
            capture("recurring-edit-paused-light")
            onNodeWithTag("save_recurring").performClick()
            awaitLoadedDestination(tag = "expenses_content")
            onNodeWithText("Paused").assertExists()
            onNodeWithText("£100.00", substring = true).assertExists()
            onNodeWithTag("recurring_bill_Cottage rent").performScrollTo().performClick()
            awaitLoadedDestination(tag = "recurring_form_content")
            onNodeWithTag("record_menu").performClick()
            onNodeWithText("Resume").performClick()
            waitUntil(timeoutMillis = 5000) {
                onAllNodesWithText("Paused").fetchSemanticsNodes().isEmpty()
            }
            onNodeWithContentDescription("Back").performClick()
            awaitLoadedDestination(tag = "expenses_content")
            onNodeWithText("Paused").assertDoesNotExist()
            onNodeWithTag("recurring_next_Cottage rent", useUnmergedTree = true).assertExists()
            capture("trip-recurring-light")
            onNodeWithTag("recurring_bill_Cottage rent").performScrollTo().performClick()
            awaitLoadedDestination(tag = "recurring_form_content")
            onNodeWithTag("record_menu").performClick()
            onNodeWithText("Delete").performClick()
            onNodeWithText("Cancel").performClick()
            onNodeWithTag("record_menu").performClick()
            onNodeWithText("Delete").performClick()
            onNodeWithTag("confirm_delete_recurring").performClick()
            awaitLoadedDestination(tag = "expenses_content")
            onNodeWithTag("recurring_bill_Cottage rent").assertDoesNotExist()
            onNodeWithTag("money_expenses").performClick()
            onNodeWithText("Cottage rent").assertExists()
            onNodeWithText("You paid £90.00", substring = true).assertExists()
            selectAccount("Everyday")
            onNodeWithText("Cottage rent").assertDoesNotExist()
        }

    private fun ComposeUiTest.startApp() {
        ThemePreferences.set("LIGHT")
        setContent { Box(Modifier.fillMaxSize().testTag("loom_app")) { LoomDemoApp() } }
        waitUntil(timeoutMillis = 10000) {
            onAllNodesWithTag("home_content").fetchSemanticsNodes().isNotEmpty() &&
                onAllNodesWithTag("loading_rows").fetchSemanticsNodes().isEmpty()
        }
    }

    private fun ComposeUiTest.selectAccount(name: String) {
        onNodeWithTag("balances_actions").performClick()
        onNodeWithText("All accounts").performClick()
        onNode(hasText(name) and hasAnyAncestor(hasTestTag("modal_sheet"))).performClick()
        waitUntil(timeoutMillis = 5000) {
            onAllNodesWithText("Expense accounts").fetchSemanticsNodes().isEmpty()
        }
        awaitLoadedDestination(tag = "expenses_content")
    }

}
