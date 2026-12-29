package com.eyther.lumbridge.app

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.runSkikoComposeUiTest
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.unit.Density
import com.eyther.lumbridge.app.demo.DemoPortalHost
import com.eyther.lumbridge.app.demo.data.DemoHouseholdStore
import com.eyther.lumbridge.app.testutil.awaitLoadedDestination
import com.eyther.lumbridge.app.testutil.capture
import com.eyther.lumbridge.core.data.local.PlatformStorage
import com.eyther.lumbridge.core.domain.today
import com.eyther.lumbridge.core.presentation.theme.LoomTheme
import com.eyther.lumbridge.core.presentation.theme.ThemeMode
import com.eyther.lumbridge.features.expenses.domain.model.SettlementDomain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class HouseholdPolishUiTest {
    @Test
    fun reimbursementsAndPurchasesAreCorrectedAndDeletedFromTheirOwnScreen() =
        runSkikoComposeUiTest(size = Size(390f, 820f), density = Density(1f, 1.2f)) {
            val store = DemoHouseholdStore(DemoHouseholdStore.households.first())
            store.settlements.value =
                listOf(
                    SettlementDomain(
                        id = "payment",
                        from = DemoHouseholdStore.ALEX,
                        to = DemoHouseholdStore.USER,
                        amountMinor = 1250,
                        occurredOn = today(store.context.timeZone),
                        accountId = store.context.id,
                        createdBy = DemoHouseholdStore.ALEX,
                        version = 1,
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
            openPayment()
            onNodeWithTag("record_menu").performClick()
            capture("payment-card-menu-light")
            onNodeWithText("Edit").performClick()
            onNodeWithText("Edit payment").assertIsDisplayed()
            waitUntil(timeoutMillis = 5_000) {
                onAllNodesWithTag("repayment_amount").fetchSemanticsNodes().isNotEmpty()
            }
            onNodeWithTag("repayment_amount").performTextClearance()
            onNodeWithTag("repayment_amount").performTextInput("20.00")
            capture("payment-edit-light-narrow")
            onNodeWithTag("record_repayment_submit").performClick()
            waitUntil(timeoutMillis = 5_000) {
                store.settlements.value.single().amountMinor == 2000L
            }
            waitUntil(timeoutMillis = 5_000) {
                onAllNodesWithTag("record_repayment_submit").fetchSemanticsNodes().isEmpty()
            }
            awaitLoadedDestination("payment_details_content")
            onNodeWithTag("record_menu").performClick()
            onNodeWithText("Delete").performClick()
            onNodeWithTag("confirm_delete_payment_details").assertIsDisplayed()
            onNodeWithText("Cancel").performClick()
            assertEquals(1, store.settlements.value.size)
            onNodeWithTag("record_menu").performClick()
            onNodeWithText("Delete").performClick()
            onNodeWithTag("confirm_delete_payment_details").performClick()
            waitUntil(timeoutMillis = 5_000) { store.settlements.value.isEmpty() }
            // Back on the overview, which says what happened.
            waitUntil(timeoutMillis = 5_000) {
                onAllNodesWithText("Payment deleted").fetchSemanticsNodes().isNotEmpty()
            }
            awaitLoadedDestination("expenses_content")
            // It covers the row tapped next when the sample expenses fall on two days, as they do
            // until three in the morning.
            waitUntil(timeoutMillis = 5_000) {
                onAllNodesWithTag("success_snackbar").fetchSemanticsNodes().isEmpty()
            }
            val expense = store.expenses.value.first()
            onNodeWithTag("expenses_content")
                .performScrollToNode(hasTestTag("expense_card_${expense.id}"))
            onNodeWithTag("expense_card_${expense.id}").performClick()
            awaitLoadedDestination("expense_details_content")
            onNodeWithTag("record_menu").performClick()
            onNodeWithText("Edit").assertIsDisplayed()
            onNodeWithText("Delete").performClick()
            onNodeWithText("Cancel").performClick()
            assertTrue(store.expenses.value.any { it.id == expense.id })
        }

    @Test
    fun moreUsesIconsAndPrivacyChoicesRemainReadableWithStackedActions() =
        runSkikoComposeUiTest(size = Size(360f, 800f), density = Density(1f, 1.3f)) {
            val previous = PlatformStorage.get("usage-data-consent-v1")
            val store = DemoHouseholdStore(DemoHouseholdStore.households.first())
            try {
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
                onNodeWithTag("navigation_house").performClick()
                onNodeWithTag("house_content").assertIsDisplayed()
                capture("more-icons-dark")
                onNodeWithTag("navigation_home").performClick()
                awaitLoadedDestination("home_content")
                onNodeWithTag("open_my_account").performClick()
                awaitLoadedDestination("account_content")
                onNodeWithTag("account_content")
                    .performScrollToNode(hasTestTag("usage_data_settings"))
                onNodeWithTag("usage_data_settings").performClick()
                waitUntil(timeoutMillis = 5_000) {
                    onAllNodesWithTag("usage_data_consent").fetchSemanticsNodes().isNotEmpty()
                }
                onNodeWithTag("consent_allow_all").assertIsDisplayed()
                onNodeWithTag("consent_save").assertIsDisplayed()
                val allow = onNodeWithTag("consent_allow_all").fetchSemanticsNode().boundsInWindow
                val save = onNodeWithTag("consent_save").fetchSemanticsNode().boundsInWindow
                assertTrue(allow.top >= save.bottom, "Consent actions must stack vertically")
                capture("privacy-choices-dark-large-text")
                onNodeWithTag("consent_save").performClick()
                waitUntil(timeoutMillis = 5_000) {
                    onAllNodesWithTag("usage_data_consent").fetchSemanticsNodes().isEmpty()
                }
                onNodeWithTag("account_content").assertIsDisplayed()
            } finally {
                PlatformStorage.put("usage-data-consent-v1", previous)
            }
        }


    /** The payment is the last row: lift it above the Add expense button, then open it. */
    private fun ComposeUiTest.openPayment() {
        onNodeWithTag("expenses_content").performScrollToNode(hasTestTag("payment_card_payment"))
        onNodeWithTag("expenses_content").performTouchInput { swipeUp() }
        onNodeWithTag("payment_card_payment").performClick()
        awaitLoadedDestination("payment_details_content")
    }
}
