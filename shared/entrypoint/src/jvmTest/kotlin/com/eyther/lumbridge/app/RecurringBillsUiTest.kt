package com.eyther.lumbridge.app

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.runSkikoComposeUiTest
import androidx.compose.ui.unit.Density
import com.eyther.lumbridge.app.demo.DemoPortalHost
import com.eyther.lumbridge.app.demo.LoomDemoApp
import com.eyther.lumbridge.app.demo.data.DemoHouseholdStore
import com.eyther.lumbridge.app.testutil.awaitLoadedDestination
import com.eyther.lumbridge.app.testutil.capture
import com.eyther.lumbridge.core.presentation.theme.LoomTheme
import com.eyther.lumbridge.core.presentation.theme.ThemeMode
import java.util.Locale
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.minus
import kotlinx.datetime.plus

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
    fun billsAreOneTapAwayOnMoneyAndNewOnesStartRepeating() =
        runSkikoComposeUiTest(size = Size(440f, 900f)) {
            startApp()
            openBills()
            onNodeWithTag("money_bills").assertIsSelected()
            onNodeWithTag("add_expense").assertDoesNotExist()
            onNodeWithText("The weekly shop").assertDoesNotExist()
            onNodeWithText("Every month, Alex pays", useUnmergedTree = true).assertExists()
            onNodeWithTag("bills_monthly_total")
                .assertTextEquals("€39.90 a month, your share €13.30")
            capture("recurring-bills-light")
            onNodeWithTag("new_recurring_bill").performClick()
            waitUntil(timeoutMillis = 5000) {
                onAllNodesWithTag("expense_recurring").fetchSemanticsNodes().isNotEmpty()
            }
            onNodeWithText("Add bill").assertIsDisplayed()
            onNodeWithTag("expense_recurring")
                .performScrollTo()
                .assertTextContains("Every month")
                .assertTextContains("on day", substring = true)
            onNodeWithContentDescription("Back").performClick()
            awaitLoadedDestination(tag = "expenses_content")
            onNodeWithTag("money_bills").assertIsSelected()
        }

    @Test
    fun theChoiceStaysOnOtherAccountsAndTabs() =
        runSkikoComposeUiTest(size = Size(440f, 900f)) {
            startApp()
            openBills()
            onNodeWithTag("account_chip_Porto weekend").performClick()
            waitUntil(timeoutMillis = 5000) {
                onAllNodesWithText("No regular bills yet.").fetchSemanticsNodes().isNotEmpty()
            }
            onNodeWithTag("recurring_bill_Internet").assertDoesNotExist()
            capture("money-bills-empty")
            onNodeWithTag("navigation_plan").performClick()
            awaitLoadedDestination(tag = "tasks_content")
            onNodeWithTag("navigation_money").performClick()
            awaitLoadedDestination(tag = "expenses_content")
            onNodeWithTag("money_bills").assertIsSelected()
            onNodeWithTag("money_expenses").performClick()
            onNodeWithText("Guesthouse").assertExists()
            onNodeWithTag("add_expense").assertExists()
        }

    @Test
    fun severalBillsComeInOrderWithPausedOnesLast() = billsTest(
        size = Size(824f, 1720f),
        density = Density(2f),
        picture = "money-bills",
    )

    @Test
    fun billsFitASmallPhoneWithLargeTextInPortuguese() {
        val original = Locale.getDefault()
        Locale.setDefault(Locale.forLanguageTag("pt-PT"))
        try {
            billsTest(
                size = Size(640f, 2300f),
                density = Density(density = 2f, fontScale = 1.3f),
                picture = "money-bills-small-pt",
            )
        } finally {
            Locale.setDefault(original)
        }
    }

    private fun billsTest(size: Size, density: Density, picture: String) =
        runSkikoComposeUiTest(size = size, density = density) {
            val store = DemoHouseholdStore(DemoHouseholdStore.households.first())
            val bill = store.recurring.value.single()
            val rent = bill.copy(
                id = "rent",
                title = "Rent",
                amountMinor = 90_000,
                paidBy = DemoHouseholdStore.USER,
                nextOn = bill.nextOn.plus(DatePeriod(days = 3)),
                shares = mapOf(
                    DemoHouseholdStore.USER to 30_000L,
                    DemoHouseholdStore.ALEX to 60_000L,
                ),
            )
            val gym = bill.copy(
                id = "gym",
                title = "Gym",
                active = false,
                nextOn = bill.nextOn.minus(DatePeriod(months = 2)),
            )
            store.recurring.value = listOf(gym, rent, bill)
            setContent {
                LoomTheme(ThemeMode.LIGHT) {
                    DemoPortalHost(
                        stores = mapOf(store.context.id to store),
                        selectedId = store.context.id,
                        onSelect = {},
                        onSignOut = {},
                    )
                }
            }
            awaitLoadedDestination(tag = "home_content")
            openBills()
            capture(picture)
            val places = listOf("Internet", "Rent", "Gym").map { title ->
                onNodeWithTag("recurring_bill_$title").fetchSemanticsNode().positionInRoot.y
            }
            assertEquals(places.sorted(), places)
            onNodeWithTag("recurring_next_Gym", useUnmergedTree = true).assertDoesNotExist()
        }

    private fun ComposeUiTest.openBills() {
        onNodeWithTag("navigation_money").performClick()
        awaitLoadedDestination(tag = "expenses_content")
        onNodeWithTag("money_bills").performClick()
        waitUntil(timeoutMillis = 5000) {
            onAllNodesWithTag("recurring_bill_Internet").fetchSemanticsNodes().isNotEmpty()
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
