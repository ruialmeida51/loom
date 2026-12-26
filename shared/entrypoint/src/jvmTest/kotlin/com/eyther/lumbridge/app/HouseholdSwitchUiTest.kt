package com.eyther.lumbridge.app

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runSkikoComposeUiTest
import com.eyther.lumbridge.app.demo.DemoPortalHost
import com.eyther.lumbridge.app.demo.data.DemoHouseholdStore
import com.eyther.lumbridge.app.testutil.awaitLoadedDestination
import com.eyther.lumbridge.core.presentation.theme.LoomTheme
import com.eyther.lumbridge.core.presentation.theme.ThemeMode
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class HouseholdSwitchUiTest {

    /**
     * Screens opened in one household must not come back with that household's data after a
     * switch: every household gets fresh screen state.
     */
    @Test
    fun recurringBillsFollowTheHouseholdAfterSwitching() =
        runSkikoComposeUiTest(size = Size(440f, 900f)) {
            val (nest, flat) = DemoHouseholdStore.households.map { DemoHouseholdStore(it) }
            nest.recurring.value = nest.recurring.value.map { it.copy(title = "Nest internet") }
            flat.recurring.value = flat.recurring.value.map { it.copy(title = "Flat internet") }
            var selected by mutableStateOf(nest.context.id)
            setContent {
                LoomTheme(ThemeMode.LIGHT) {
                    DemoPortalHost(
                        stores = listOf(nest, flat).associateBy { it.context.id },
                        selectedId = selected,
                        onSelect = { selected = it },
                        onSignOut = {},
                    )
                }
            }
            awaitLoadedDestination("home_content")
            openRecurringBills()
            awaitBill("Nest internet")
            runOnIdle { selected = flat.context.id }
            awaitLoadedDestination("home_content")
            openRecurringBills()
            awaitBill("Flat internet")
            onNodeWithTag("recurring_bill_Nest internet").assertDoesNotExist()
        }

    /**
     * The household graph is rebuilt whenever the household's details change, even when its id
     * stays the same. Screens must move to the new graph together, so the ledger and the
     * bills on Money never read different copies of the household.
     */
    @Test
    fun aRebuiltHouseholdGraphResetsEveryScreenTogether() =
        runSkikoComposeUiTest(size = Size(440f, 900f)) {
            val context = DemoHouseholdStore.households.first()
            val before = DemoHouseholdStore(context)
            before.recurring.value = before.recurring.value.map { it.copy(title = "Old internet") }
            val after = DemoHouseholdStore(context)
            after.recurring.value = after.recurring.value.map { it.copy(title = "New internet") }
            var store by mutableStateOf(before)
            setContent {
                LoomTheme(ThemeMode.LIGHT) {
                    DemoPortalHost(
                        stores = mapOf(context.id to store),
                        selectedId = context.id,
                        onSelect = {},
                        onSignOut = {},
                    )
                }
            }
            awaitLoadedDestination("home_content")
            openRecurringBills()
            awaitBill("Old internet")

            runOnIdle { store = after }
            waitForIdle()
            openRecurringBills()
            awaitBill("New internet")
        }

    private fun androidx.compose.ui.test.ComposeUiTest.openRecurringBills() {
        onNodeWithTag("navigation_money").performClick()
        awaitLoadedDestination("expenses_content")
        onNodeWithTag("money_bills").performClick()
    }

    private fun androidx.compose.ui.test.ComposeUiTest.awaitBill(title: String) {
        waitUntil(timeoutMillis = 5_000) {
            onAllNodesWithTag("recurring_bill_$title").fetchSemanticsNodes().isNotEmpty()
        }
    }
}
