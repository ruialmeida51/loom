package com.eyther.lumbridge.app

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.runSkikoComposeUiTest
import com.eyther.lumbridge.app.demo.LoomDemoApp
import com.eyther.lumbridge.app.testutil.awaitLoadedDestination
import com.eyther.lumbridge.app.testutil.capture
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class AccountGuestsUiTest {
    @Test
    fun aTripGuestShowsInBalancesWithTheGuestTag() =
        runSkikoComposeUiTest(size = Size(440f, 900f)) {
            startApp()
            onNodeWithTag("navigation_money").performClick()
            awaitLoadedDestination(tag = "expenses_content")
            onNodeWithTag("account_chip_Porto weekend").performClick()
            waitUntil(timeoutMillis = 5000) {
                onAllNodesWithText("Guesthouse").fetchSemanticsNodes().isNotEmpty()
            }
            onNodeWithTag("see_balances").performClick()
            waitUntil(timeoutMillis = 5000) {
                onAllNodesWithText("Marta").fetchSemanticsNodes().isNotEmpty()
            }
            onAllNodesWithText("Guest, owes").fetchSemanticsNodes().isNotEmpty().let(::check)
        }

    @Test
    fun balancesAndShoppingListsOfferToShareThemAsText() =
        runSkikoComposeUiTest(size = Size(440f, 900f)) {
            startApp()
            onNodeWithTag("navigation_money").performClick()
            awaitLoadedDestination(tag = "expenses_content")
            onNodeWithTag("balances_actions").performClick()
            onNodeWithText("Share balances").assertIsDisplayed()
            capture("money-menu-light")
            // Tapping outside closes the menu without choosing anything.
            onNodeWithTag("expenses_content").performTouchInput { click(bottomLeft) }
            onNodeWithTag("see_balances").performClick()
            onNodeWithTag("record_menu").performClick()
            onNodeWithText("Share").assertIsDisplayed()
            capture("share-balances-light")
            onNodeWithTag("balances_content").performTouchInput { click(bottomLeft) }
            onNodeWithContentDescription("Back").performClick()
            onNodeWithTag("navigation_shopping").performClick()
            awaitLoadedDestination(tag = "shopping_content")
            onNodeWithTag("shopping_actions").performClick()
            onNodeWithText("Share list").assertIsDisplayed()
            capture("share-shopping-light")
        }

    @Test
    fun theHeaderMenuActsOnTheSelectedAccountAndChipsOnlySelect() =
        runSkikoComposeUiTest(size = Size(440f, 900f)) {
            startApp()
            onNodeWithTag("navigation_money").performClick()
            awaitLoadedDestination(tag = "expenses_content")
            // Tapping the selected chip again opens nothing.
            onNodeWithTag("expense_accounts").performClick()
            onAllNodesWithTag("modal_sheet").fetchSemanticsNodes().isEmpty().let(::check)
            // Everyday can't be edited, archived or deleted, so its menu offers neither.
            onNodeWithTag("balances_actions").performClick()
            onAllNodesWithText("Archive").fetchSemanticsNodes().isEmpty().let(::check)
            onNodeWithText("All accounts").performClick()
            onNode(hasText("Porto weekend") and hasAnyAncestor(hasTestTag("modal_sheet"))).performClick()
            waitUntil(timeoutMillis = 5000) {
                onAllNodesWithText("Guesthouse").fetchSemanticsNodes().isNotEmpty()
            }
            onNodeWithTag("balances_actions").performClick()
            onNodeWithText("Edit account").assertExists()
            onNodeWithText("Archive").assertExists()
            onNodeWithText("Delete").assertExists()
            capture("money-account-menu-light")
        }

    @Test
    fun anExpenseSplitWithAGuestSaves() =
        runSkikoComposeUiTest(size = Size(440f, 900f)) {
            startApp()
            onNodeWithTag("navigation_money").performClick()
            awaitLoadedDestination(tag = "expenses_content")
            onNodeWithTag("account_chip_Porto weekend").performClick()
            waitUntil(timeoutMillis = 5000) {
                onAllNodesWithText("Guesthouse").fetchSemanticsNodes().isNotEmpty()
            }
            onNodeWithTag("add_expense").performClick()
            onNodeWithTag("expense_title").performTextInput("Port tasting")
            onNodeWithTag("expense_amount").performTextInput("30.00")
            onNodeWithTag("split_person_Marta").assertExists()
            onNodeWithText("€10.00 each").assertExists()
            onNodeWithTag("save_expense").performClick()
            waitUntil(timeoutMillis = 5000) {
                onAllNodesWithText("Port tasting").fetchSemanticsNodes().isNotEmpty() &&
                    onAllNodesWithTag("save_expense").fetchSemanticsNodes().isEmpty()
            }
        }

    @Test
    fun guestsAddedWhileCreatingATripAreSavedWithIt() =
        runSkikoComposeUiTest(size = Size(440f, 900f)) {
            startApp()
            onNodeWithTag("navigation_money").performClick()
            awaitLoadedDestination(tag = "expenses_content")
            onNodeWithTag("balances_actions").performClick()
            onNodeWithText("All accounts").performClick()
            onNodeWithText("New trip or event").performClick()
            onNodeWithTag("account_name").performTextInput("Lisbon")
            onNodeWithTag("add_account_guest").performScrollTo().performClick()
            onNodeWithTag("guest_name_field").performTextInput("Joana")
            onNodeWithTag("confirm_guest_name").performClick()
            onNodeWithTag("guest_Joana").performScrollTo().performClick()
            onNodeWithText("Rename").performClick()
            onNodeWithTag("guest_name_field").performTextReplacement("Joana Reis")
            onNodeWithTag("confirm_guest_name").performClick()
            onNodeWithTag("guest_Joana").assertDoesNotExist()
            onNodeWithTag("add_account_guest").performScrollTo().performClick()
            onNodeWithTag("guest_name_field").performTextInput("Nuno")
            onNodeWithTag("confirm_guest_name").performClick()
            onNodeWithTag("guest_Nuno").performScrollTo().performClick()
            onNodeWithText("Remove").performClick()
            onNodeWithTag("guest_Nuno").assertDoesNotExist()
            onNodeWithTag("save_expense_account").performClick()
            waitUntil(timeoutMillis = 5000) {
                onAllNodesWithTag("save_expense_account").fetchSemanticsNodes().isEmpty()
            }
            awaitLoadedDestination(tag = "expenses_content")
            onNodeWithTag("see_balances").performClick()
            waitUntil(timeoutMillis = 5000) {
                onAllNodesWithText("Joana Reis").fetchSemanticsNodes().isNotEmpty()
            }
        }

    private fun ComposeUiTest.startApp() {
        setContent { LoomDemoApp() }
        waitUntil(timeoutMillis = 10_000) {
            onAllNodesWithTag("home_content").fetchSemanticsNodes().isNotEmpty() &&
                onAllNodesWithTag("loading_rows").fetchSemanticsNodes().isEmpty()
        }
    }
}
