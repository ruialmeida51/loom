package com.eyther.lumbridge.app

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.runSkikoComposeUiTest
import com.eyther.lumbridge.app.demo.LoomDemoApp
import com.eyther.lumbridge.app.demo.data.DemoHouseholdStore
import com.eyther.lumbridge.app.testutil.awaitLoadedDestination
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class HouseholdManagementUiTest {
    @Test
    fun promotionKeepsBothOwnersAndRemovalShowsBalancesBeforeConfirmation() =
        runSkikoComposeUiTest(size = Size(440f, 800f)) {
            openHousehold()
            onNodeWithTag("member_${DemoHouseholdStore.ALEX}").performScrollTo().performClick()
            awaitLoadedDestination("member_profile")
            onNodeWithTag("member_menu").performClick()
            onNodeWithText("Make owner").performClick()
            onNodeWithTag("confirm_household_action").performClick()
            waitUntil(timeoutMillis = 5_000) {
                onAllNodesWithTag("modal_sheet").fetchSemanticsNodes().isEmpty() &&
                    onAllNodesWithText("Owner").fetchSemanticsNodes().isNotEmpty()
            }
            onNodeWithContentDescription("Back").performClick()
            awaitLoadedDestination("household_details_content")
            onAllNodesWithText("Owner").assertCountEquals(2)
            onNodeWithTag("member_${DemoHouseholdStore.ALEX}").performClick()
            awaitLoadedDestination("member_profile")
            onNodeWithTag("member_menu").performClick()
            onNodeWithText("Remove").performClick()
            awaitLoadedDestination("departure_balances")
            onNodeWithText("Current balances by account").assertExists()
            onNodeWithText("Everyday").assertExists()
            onNodeWithTag("confirm_household_action").assertIsEnabled().performClick()
            // The profile closes with them, back to the household they are no longer in.
            awaitLoadedDestination("household_details_content")
            waitUntil(timeoutMillis = 5_000) {
                onAllNodesWithTag("modal_sheet").fetchSemanticsNodes().isEmpty() &&
                    onAllNodesWithTag("member_${DemoHouseholdStore.ALEX}")
                        .fetchSemanticsNodes()
                        .isEmpty()
            }
            onNodeWithText("Owner").assertExists()
        }

    @Test
    fun householdDeletionRequiresItsExactNameAndReturnsToRemainingHouseholds() =
        runSkikoComposeUiTest(size = Size(440f, 800f)) {
            openHousehold()
            onNodeWithTag("household_details_content").performScrollToNode(hasTestTag("delete_household"))
            onNodeWithTag("delete_household").performClick()
            onNodeWithTag("confirm_household_action").assertIsNotEnabled()
            onNodeWithTag("household_confirmation_name").performTextInput("The little nest")
            onNodeWithTag("confirm_household_action").assertIsEnabled().performClick()
            waitUntil(timeoutMillis = 5_000) {
                onAllNodesWithText("The city flat").fetchSemanticsNodes().isNotEmpty() &&
                    onAllNodesWithTag("modal_sheet").fetchSemanticsNodes().isEmpty()
            }
            onNodeWithText("The little nest").assertDoesNotExist()
            onNodeWithText("The city flat").performClick()
            awaitLoadedDestination("home_content")
        }

    private fun ComposeUiTest.openHousehold() {
        setContent { LoomDemoApp() }
        awaitLoadedDestination("home_content")
        onNodeWithTag("navigation_house").performClick()
        awaitLoadedDestination("house_content")
        onNodeWithTag("house_menu").performClick()
        onNodeWithText("Household details").performClick()
        awaitLoadedDestination("household_details_content")
    }
}
