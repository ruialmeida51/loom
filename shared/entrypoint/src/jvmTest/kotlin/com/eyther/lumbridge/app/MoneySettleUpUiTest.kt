package com.eyther.lumbridge.app

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SkikoComposeUiTest
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.runSkikoComposeUiTest
import androidx.compose.ui.unit.Density
import com.eyther.lumbridge.app.demo.DemoPortalHost
import com.eyther.lumbridge.app.demo.LoomDemoApp
import com.eyther.lumbridge.app.demo.data.DemoHouseholdStore
import com.eyther.lumbridge.app.testutil.awaitLoadedDestination
import com.eyther.lumbridge.app.testutil.capture
import com.eyther.lumbridge.core.presentation.theme.LoomTheme
import com.eyther.lumbridge.core.presentation.theme.ThemeMode
import com.eyther.lumbridge.features.settings.data.local.ThemePreferences
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class MoneySettleUpUiTest {

    @Test
    fun oneTapRecordsTheWholeRepaymentAndUndoTakesItBack() =
        runSkikoComposeUiTest(size = Size(440f, 860f)) {
            openMoney()
            capture("money-overview")
            onNodeWithTag("settle_up").performClick()
            onNodeWithTag("settle_Alex").assertTextContains("Alex paid me")
            capture("settle-up")

            onNodeWithTag("settle_Alex").performClick()
            awaitText("Payment saved")
            onNodeWithTag("settle_Alex").assertDoesNotExist()
            capture("settle-up-saved")

            onNodeWithText("Undo").performClick()
            awaitText("Payment deleted")
            onNodeWithTag("settle_Alex").assertIsDisplayed()
        }

    @Test
    fun settlingEverythingSaysSoAndTheOverviewFollows() =
        runSkikoComposeUiTest(size = Size(440f, 860f)) {
            openMoney()
            onNodeWithTag("settle_up").performClick()
            val people = onAllNodesWithTag("record_payment").fetchSemanticsNodes().size
            repeat(people) { index ->
                onAllNodesWithText("paid me", substring = true)[0].performClick()
                waitUntil(timeoutMillis = 5_000) {
                    onAllNodesWithTag("record_payment").fetchSemanticsNodes().size ==
                        people - index - 1
                }
            }
            onNodeWithTag("settle_up_done").assertIsDisplayed()
            capture("settle-up-done")
            onNodeWithContentDescription("Back").performClick()
            onNodeWithTag("own_balance", useUnmergedTree = true)
                .assertTextEquals("You’re settled up")
            onNodeWithTag("settle_up").assertDoesNotExist()
            assertEquals(1, onAllNodesWithTag("see_balances").fetchSemanticsNodes().size)
            capture("money-settled")
        }

    @Test
    fun theBalanceCardOpensBalancesWithTheMonthAndRegularBills() =
        runSkikoComposeUiTest(size = Size(440f, 860f)) {
            openMoney()
            onNodeWithTag("month_spending").assertDoesNotExist()
            onNodeWithTag("see_balances").assertHasClickAction().performClick()
            awaitLoadedDestination("balances_content")
            onNodeWithTag("month_spending").assertIsDisplayed()
            onNodeWithTag("balances_content")
                .performScrollToNode(hasTestTag("recurring_bills_row"))
            capture("balances-month-and-bills")
            onNodeWithTag("recurring_bills_row").performClick()
            awaitLoadedDestination("recurring_content")
            onNodeWithContentDescription("Back").performClick()
            onNodeWithTag("balances_content").assertIsDisplayed()
        }

    @Test
    fun eachExpenseSaysWhatItMeansForTheReader() =
        runSkikoComposeUiTest(size = Size(440f, 860f)) {
            openMoney()
            onNodeWithText("Friday night dinner")
                .assertTextContains("Sam paid €54.00", substring = true)
                .assertTextContains("you owe")
                .assertTextContains("€18.00")
            onNodeWithText("The weekly shop")
                .assertTextContains("You paid €86.45", substring = true)
                .assertTextContains("you lent")
                .assertTextContains("€57.63")
        }

    @Test
    fun expensesThatOweNothingStayQuietWhileALargeDebtStaysReadable() =
        runSkikoComposeUiTest(size = Size(390f, 820f), density = Density(1f, 1.2f)) {
            val store = DemoHouseholdStore(DemoHouseholdStore.households.first())
            val template = store.expenses.value.first()
            fun expense(title: String, paidBy: String, shares: Map<String, Long>) =
                template.copy(
                    id = title,
                    title = title,
                    paidBy = paidBy,
                    amountMinor = shares.values.sum(),
                    shares = shares,
                )
            store.settlements.value = emptyList()
            store.expenses.value = listOf(
                expense(
                    title = "New roof",
                    paidBy = DemoHouseholdStore.SAM,
                    shares = mapOf(
                        DemoHouseholdStore.USER to 1_234_567L,
                        DemoHouseholdStore.SAM to 1_234_567L,
                    ),
                ),
                expense(
                    title = "Running shoes",
                    paidBy = DemoHouseholdStore.USER,
                    shares = mapOf(DemoHouseholdStore.USER to 9_000L),
                ),
                expense(
                    title = "Concert tickets",
                    paidBy = DemoHouseholdStore.SAM,
                    shares = mapOf(DemoHouseholdStore.ALEX to 7_000L),
                ),
            )
            setContent {
                LoomTheme(ThemeMode.DARK) {
                    DemoPortalHost(
                        stores = mapOf(store.context.id to store),
                        selectedId = store.context.id,
                        onSelect = {},
                        onSignOut = {},
                    )
                }
            }
            awaitLoadedDestination("home_content")
            onNodeWithTag("navigation_money").performClick()
            awaitLoadedDestination("expenses_content")
            onNodeWithTag("expense_card_New roof").assertTextContains("you owe")
            onNodeWithTag("expense_card_Running shoes").assertTextContains("just for you")
            onNodeWithTag("expense_card_Concert tickets").assertTextContains("not yours")
            capture("money-standings-dark")
        }

    @Test
    fun moneyStaysReadableWithLargeTextOnANarrowPhone() =
        runSkikoComposeUiTest(size = Size(360f, 740f), density = Density(1f, fontScale = 1.3f)) {
            openMoney()
            capture("money-large-text")
            onNodeWithTag("settle_up").performClick()
            capture("settle-up-large-text")
        }

    private fun SkikoComposeUiTest.awaitText(text: String) = waitUntil(timeoutMillis = 5_000) {
        onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
    }

    private fun SkikoComposeUiTest.openMoney() {
        ThemePreferences.set("LIGHT")
        setContent { LoomDemoApp() }
        awaitLoadedDestination("home_content")
        onNodeWithTag("navigation_money").performClick()
        awaitLoadedDestination("expenses_content")
    }
}
