package com.eyther.lumbridge.app

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SkikoComposeUiTest
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.runSkikoComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.app.demo.LoomDemoApp
import com.eyther.lumbridge.app.demo.data.DemoHouseholdStore
import com.eyther.lumbridge.app.testutil.awaitLoadedDestination
import com.eyther.lumbridge.app.testutil.capture
import com.eyther.lumbridge.features.settings.data.local.ThemePreferences
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class HouseUiTest {

    @Test
    fun facesSayWhoOwesYouAndTheNameSwitchesHousehold() =
        runSkikoComposeUiTest(size = Size(440f, 860f)) {
            openHouse()
            onNodeWithTag("house_person_${DemoHouseholdStore.ALEX}")
                .assertTextContains("Owes €20.22")
            onNodeWithText("Owner").assertIsDisplayed()
            onNodeWithTag("house_switch").performClick()
            waitUntil(timeoutMillis = 5_000) {
                onAllNodesWithTag("household_choice_The little nest")
                    .fetchSemanticsNodes()
                    .isNotEmpty()
            }
        }

    @Test
    fun theInvitationOpensOverHouseAndKeepsItsCodeInView() =
        runSkikoComposeUiTest(size = Size(440f, 860f)) {
            openHouse()
            onNodeWithTag("house_invite").performClick()
            waitUntil(timeoutMillis = 5_000) {
                onAllNodesWithTag("active_invitation_code").fetchSemanticsNodes().isNotEmpty()
            }
            onNodeWithTag("active_invitation_code").assertTextEquals("ABC 234")
            onNodeWithText("Household updated.").assertDoesNotExist()
            onNodeWithTag("copy_invitation").performClick()
            onNodeWithTag("copy_invitation").assertTextEquals("Copied")
            // Backing out of a new code returns to the one still in use.
            onNodeWithTag("replace_invitation").performClick()
            onNodeWithTag("confirm_household_action").assertIsDisplayed()
            onNodeWithText("Cancel").performClick()
            waitUntil(timeoutMillis = 5_000) {
                onAllNodesWithTag("active_invitation_code").fetchSemanticsNodes().isNotEmpty()
            }
            onNodeWithTag("revoke_invitation").performClick()
            onNodeWithTag("confirm_household_action").performClick()
            waitUntil(timeoutMillis = 5_000) {
                onAllNodesWithTag("modal_sheet").fetchSemanticsNodes().isEmpty()
            }
            onNodeWithTag("success_snackbar").assertIsDisplayed()
        }

    @Test
    fun yourOwnFaceOpensYourPageAndSomeoneElsesOpensTheirs() =
        runSkikoComposeUiTest(size = Size(440f, 860f)) {
            openHouse()
            onNodeWithTag("house_person_${DemoHouseholdStore.USER}").performClick()
            awaitLoadedDestination("account_content")
            onNodeWithContentDescription("Back").performClick()
            awaitLoadedDestination("house_content")
            onNodeWithTag("house_person_${DemoHouseholdStore.ALEX}").performClick()
            awaitLoadedDestination("member_profile")
        }

    @Test
    fun everyOtherTabHasYourPictureInItsHeading() =
        runSkikoComposeUiTest(size = Size(320f, 740f), density = Density(1f, fontScale = 1.6f)) {
            openHouse()
            listOf(
                "shopping" to "shopping_content",
                "plan" to "tasks_content",
                "money" to "expenses_content",
            ).forEach { (tab, content) ->
                onNodeWithTag("navigation_$tab").performClick()
                awaitLoadedDestination(content)
                onNodeWithTag("open_my_account")
                    .assertIsDisplayed()
                    .assertWidthIsAtLeast(48.dp)
                    .performClick()
                awaitLoadedDestination("account_content")
                onNodeWithContentDescription("Back").performClick()
                awaitLoadedDestination(content)
            }
        }

    @Test
    fun houseHoldsUpOnANarrowPhoneWithLargeText() =
        runSkikoComposeUiTest(size = Size(360f, 740f), density = Density(1f, fontScale = 1.3f)) {
            openHouse()
            capture("house-narrow")
            onNodeWithTag("house_invite").performScrollTo().performClick()
            waitUntil(timeoutMillis = 5_000) {
                onAllNodesWithTag("active_invitation_code").fetchSemanticsNodes().isNotEmpty()
            }
            capture("house-invitation-narrow")
        }

    private fun SkikoComposeUiTest.openHouse() {
        ThemePreferences.set("LIGHT")
        setContent { LoomDemoApp() }
        awaitLoadedDestination("home_content")
        onNodeWithTag("navigation_house").performClick()
        awaitLoadedDestination("house_content")
    }
}
