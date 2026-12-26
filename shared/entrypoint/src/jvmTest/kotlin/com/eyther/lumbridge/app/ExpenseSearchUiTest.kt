package com.eyther.lumbridge.app

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SkikoComposeUiTest
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.runSkikoComposeUiTest
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.unit.Density
import com.eyther.lumbridge.app.demo.DemoPortalHost
import com.eyther.lumbridge.app.demo.data.DemoHouseholdStore
import com.eyther.lumbridge.app.testutil.awaitLoadedDestination
import com.eyther.lumbridge.core.domain.today
import com.eyther.lumbridge.core.presentation.theme.LoomTheme
import com.eyther.lumbridge.core.presentation.theme.ThemeMode
import com.eyther.lumbridge.features.expenses.domain.model.SettlementDomain
import kotlin.test.Test
import kotlin.test.assertFalse

@OptIn(ExperimentalTestApi::class)
class ExpenseSearchUiTest {

    @Test
    fun anExpenseIsFoundByNameOrPayerAndAPaymentByWhoWasInIt() = searching { _ ->
        onNodeWithTag("expense_search_field").assertIsFocused()
        search("FRIDAY", finds = "Friday night dinner")
        onNodeWithText("Internet").assertDoesNotExist()
        onNodeWithText("The weekly shop").assertDoesNotExist()
        // Alex paid for the internet and made the payment.
        search("alex", finds = "Internet")
        onNodeWithTag("payment_card_payment").assertIsDisplayed()
        onNodeWithText("Friday night dinner").assertDoesNotExist()
        search("sushi", finds = "Nothing found")
        onNodeWithTag("clear_expense_search").performClick()
        waitUntil(timeoutMillis = 5_000) {
            onAllNodesWithText("Nothing found").fetchSemanticsNodes().isEmpty()
        }
        onNodeWithTag("expense_search_field").assertIsFocused()
        onNodeWithTag("clear_expense_search").assertDoesNotExist()
    }

    @Test
    fun comingBackFromAnExpenseKeepsTheSearchAndDropsWhatWasDeleted() = searching { store ->
        search("alex", finds = "Internet")
        val internet = store.expenses.value.single { it.title == "Internet" }
        onNodeWithTag("expense_card_${internet.id}").performClick()
        awaitLoadedDestination("expense_details_content")
        onNodeWithTag("expense_actions").performClick()
        onNodeWithText("Delete").performClick()
        onNodeWithTag("confirm_delete_expense").performClick()
        waitUntil(timeoutMillis = 5_000) {
            onAllNodesWithTag("expense_details_content").fetchSemanticsNodes().isEmpty() &&
                onAllNodesWithTag("expense_card_${internet.id}").fetchSemanticsNodes().isEmpty()
        }
        onNodeWithTag("expense_search_field").assertTextContains("alex")
        onNodeWithTag("payment_card_payment").performClick()
        awaitLoadedDestination("payment_details_content")
    }

    @Test
    fun accentsDoNotMatterAndYouFindsWhatTheReaderPaid() = searching { store ->
        store.expenses.value = store.expenses.value.map { expense ->
            if (expense.title == "Internet") expense.copy(title = "Pão e café") else expense
        }
        search("pao e cafe", finds = "Pão e café")
        onNodeWithText("Friday night dinner").assertDoesNotExist()
        search("fríday", finds = "Friday night dinner")
        search("you", finds = "The weekly shop")
        onNodeWithTag("payment_card_payment").assertIsDisplayed()
        onNodeWithText("Friday night dinner").assertDoesNotExist()
    }

    @Test
    fun pullingShowsTheSkeletonBelowTheFieldAndTheMatchesAfterIt() = searching { _ ->
        search("alex", finds = "Internet")
        val resting = pixels()
        mainClock.autoAdvance = false
        pull()
        onNodeWithTag("refresh_skeleton").assertExists()
        onNodeWithTag("expense_search_field").assertTextContains("alex")
        mainClock.autoAdvance = true
        awaitPullOver(resting = resting)
        onNodeWithText("Internet").assertIsDisplayed()
    }

    @Test
    fun pullingAnEmptySearchLetsGoAgain() = searching { _ ->
        val resting = pixels()
        mainClock.autoAdvance = false
        pull()
        assertFalse(pixels().contentEquals(resting))
        mainClock.autoAdvance = true
        awaitPullOver(resting = resting)
        search("alex", finds = "Internet")
    }

    private fun SkikoComposeUiTest.pull() {
        onNodeWithTag("expense_search_content").performTouchInput {
            swipeDown(startY = 20f, endY = height * 0.8f)
        }
        mainClock.advanceTimeByFrame()
        mainClock.advanceTimeByFrame()
    }

    /** The page looks as it did again, without the skeleton or the pull's round arrow. */
    private fun SkikoComposeUiTest.awaitPullOver(resting: IntArray) {
        waitUntil(timeoutMillis = 5_000) {
            onAllNodesWithTag("refresh_skeleton").fetchSemanticsNodes().isEmpty() &&
                pixels().contentEquals(resting)
        }
    }

    private fun SkikoComposeUiTest.pixels(): IntArray =
        onNodeWithTag("pull_to_refresh").captureToImage().toPixelMap().buffer

    private fun SkikoComposeUiTest.search(text: String, finds: String) {
        onNodeWithTag("expense_search_field").performTextReplacement(text)
        waitUntil(timeoutMillis = 5_000) {
            onAllNodesWithText(finds).fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun searching(block: SkikoComposeUiTest.(store: DemoHouseholdStore) -> Unit) =
        runSkikoComposeUiTest(size = Size(390f, 820f), density = Density(1f, 1.2f)) {
            val store = DemoHouseholdStore(context = DemoHouseholdStore.households.first())
            store.settlements.value = listOf(
                SettlementDomain(
                    id = "payment",
                    from = DemoHouseholdStore.ALEX,
                    to = DemoHouseholdStore.USER,
                    amountMinor = 1250,
                    occurredOn = today(store.context.timeZone),
                    accountId = store.context.id,
                    version = 1,
                    createdBy = DemoHouseholdStore.USER,
                ),
            )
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
            awaitLoadedDestination("home_content")
            onNodeWithTag("navigation_money").performClick()
            awaitLoadedDestination("expenses_content")
            onNodeWithTag("search_expenses").performClick()
            awaitLoadedDestination("expense_search_content")
            block(store)
        }
}
