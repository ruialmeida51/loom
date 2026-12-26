package com.eyther.lumbridge.app

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SkikoComposeUiTest
import androidx.compose.ui.test.assertIsDisplayed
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
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.runSkikoComposeUiTest
import androidx.compose.ui.unit.Density
import com.eyther.lumbridge.app.demo.LoomDemoApp
import com.eyther.lumbridge.app.demo.data.DemoHouseholdStore
import com.eyther.lumbridge.app.testutil.awaitLoadedDestination
import com.eyther.lumbridge.app.testutil.capture
import com.eyther.lumbridge.core.domain.AppLanguage
import com.eyther.lumbridge.features.settings.data.local.LanguagePreferences
import com.eyther.lumbridge.features.settings.data.local.ThemePreferences
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.runBlocking

@OptIn(ExperimentalTestApi::class)
class SafetyAndDetailsUiTest {
    @Test
    fun signOutOnlyHappensAfterConfirmationAndTheThemeMenuAnchorsAtItsCaret() =
        runSkikoComposeUiTest(size = Size(440f, 800f)) {
            startApp()
            onNodeWithTag("open_my_account").performClick()
            awaitLoadedDestination("account_content")
            onNodeWithTag("appearance_preference").performScrollTo().performClick()
            val anchor =
                onNodeWithTag("appearance_menu_anchor", useUnmergedTree = true)
                    .fetchSemanticsNode()
                    .boundsInWindow
            val menu = onNodeWithTag("appearance_menu").fetchSemanticsNode().boundsInWindow
            assertTrue(menu.right >= anchor.left, "The menu should reach the caret it belongs to")
            assertTrue(
                menu.left > 100f,
                "The right-side selector should not open at the screen's left gutter",
            )
            capture("theme-menu-anchored-light")
            onNodeWithText("Dark", useUnmergedTree = true).performClick()
            onNodeWithTag("account_content").performScrollToNode(hasTestTag("sign_out"))
            onNodeWithTag("sign_out").performClick()
            onNodeWithTag("confirm_sign_out").assertIsDisplayed()
            capture("sign-out-confirmation-dark")
            onNodeWithText("Stay").performClick()
            onNodeWithTag("account_content").assertIsDisplayed()
            onNodeWithTag("confirm_sign_out").assertDoesNotExist()
            onNodeWithTag("sign_out").performClick()
            onNodeWithTag("confirm_sign_out").performClick()
            onNodeWithTag("account_content").assertDoesNotExist()
            onNodeWithTag("home_content").assertDoesNotExist()
        }

    @Test
    fun deletingARecurringTaskIsExplicitAndCancelKeepsTheTask() =
        runSkikoComposeUiTest(size = Size(360f, 740f), density = Density(1f, 1.3f)) {
            startApp(theme = "DARK")
            onNodeWithTag("navigation_plan").performClick()
            awaitLoadedDestination("tasks_content")
            onNodeWithContentDescription("Chore options: Water the plants")
                .performScrollTo()
                .performClick()
            onNodeWithText("Delete").performClick()
            onNodeWithText("Delete chore?").assertIsDisplayed()
            onNodeWithText("Future repetitions will also stop.", substring = true).assertExists()
            capture("task-delete-confirmation-dark-narrow")
            onNodeWithText("Cancel").performClick()
            onNodeWithContentDescription("Water the plants").assertExists()
            onNodeWithContentDescription("Chore options: Water the plants")
                .performScrollTo()
                .performClick()
            onNodeWithText("Delete").performClick()
            onNodeWithTag("confirm_delete_task").performClick()
            onNodeWithTag("confirm_delete_task").assertDoesNotExist()
            onNodeWithContentDescription("Water the plants").assertDoesNotExist()
            onNodeWithText("Chore deleted").assertExists()
        }

    @Test
    fun householdDetailsAndInvitationRevocationKeepTheCodeUntilConfirmed() =
        runSkikoComposeUiTest(size = Size(440f, 800f)) {
            startApp()
            onNodeWithTag("navigation_house").performClick()
            awaitLoadedDestination("house_content")
            onNodeWithTag("house_menu").performClick()
            onNodeWithText("Household details").performClick()
            awaitLoadedDestination("household_details_content")
            onNodeWithText("EUR, Lisbon time").assertIsDisplayed()
            onNodeWithText("Owner").assertExists()
            capture("household-details-light")
            onNodeWithTag("create_invitation").performScrollTo().performClick()
            waitUntil(timeoutMillis = 5_000) {
                onAllNodesWithTag("active_invitation_code").fetchSemanticsNodes().isNotEmpty()
            }
            onNodeWithText("ABC 234").assertExists()
            capture("household-invitation-light")
            onNodeWithTag("revoke_invitation").performScrollTo().performClick()
            onNodeWithTag("confirm_household_action").assertIsDisplayed()
            onNodeWithText("Keep code").performClick()
            onNodeWithText("ABC 234").assertExists()
            onNodeWithTag("revoke_invitation").performScrollTo().performClick()
            onNodeWithTag("confirm_household_action").performClick()
            waitUntil(timeoutMillis = 5_000) {
                onAllNodesWithTag("modal_sheet").fetchSemanticsNodes().isEmpty() &&
                    onAllNodesWithTag("active_invitation_code").fetchSemanticsNodes().isEmpty()
            }
            onNodeWithTag("household_details_content").assertIsDisplayed()
        }

    @Test
    fun tappingAHousemateOpensTheirProfileWithPaymentDetailsBalanceAndTasks() =
        runSkikoComposeUiTest(size = Size(440f, 900f)) {
            startApp()
            onNodeWithTag("navigation_house").performClick()
            awaitLoadedDestination("house_content")
            onNodeWithTag("house_person_${DemoHouseholdStore.ALEX}").performClick()
            awaitLoadedDestination("member_profile")
            onNodeWithTag("member_profile_picture").assertIsDisplayed()
            onNodeWithTag("member_balance").assertExists()
            onNodeWithTag("member_profile")
                .performScrollToNode(hasTestTag("member_payment"))
            onNodeWithTag("pay_mbway").assertExists()
            onNodeWithTag("pay_paypal").assertExists()
            onNodeWithText("Alex’s chores").assertExists()
            capture("member-profile-light")
        }

    @Test
    fun aProfileWithNothingInItStillHasACardForEverySection() =
        runSkikoComposeUiTest(size = Size(440f, 900f)) {
            startApp()
            onNodeWithTag("navigation_house").performClick()
            awaitLoadedDestination("house_content")
            onNodeWithTag("house_person_${DemoHouseholdStore.SAM}").performClick()
            awaitLoadedDestination("member_profile")
            val cards = listOf("member_balance", "member_no_payment", "member_tasks")
                .map { onNodeWithTag(it).fetchSemanticsNode().boundsInRoot }
            assertEquals(1, cards.map { it.left to it.right }.distinct().size)
            assertEquals(
                cards[1].top - cards[0].bottom,
                cards[2].top - cards[1].bottom,
                absoluteTolerance = 1f,
            )
            capture("member-profile-empty")
            onNodeWithText("No chores").performClick()
            awaitLoadedDestination("tasks_content")
        }

    @Test
    fun aHousematesProfileReadsInTheDarkTheme() =
        runSkikoComposeUiTest(size = Size(440f, 900f)) {
            startApp(theme = "DARK")
            onNodeWithTag("navigation_house").performClick()
            awaitLoadedDestination("house_content")
            onNodeWithTag("house_person_${DemoHouseholdStore.ALEX}").performClick()
            awaitLoadedDestination("member_profile")
            capture("member-profile-dark")
        }

    @Test
    fun splitUsesStackedFullWidthActionsAndAMenuBesideTheMethod() =
        runSkikoComposeUiTest(size = Size(360f, 740f), density = Density(1f, 1.3f)) {
            startApp()
            // Clear of the floating button, which covers the tiles on a screen this small.
            onNodeWithTag("home_content").performScrollToNode(hasTestTag("home_feed_preview"))
            onNodeWithTag("home_add_expense").performClick()
            awaitLoadedDestination("expense_title")
            onNodeWithTag("expense_title").performTextInput("Dinner together")
            onNodeWithTag("expense_amount").performTextInput("30.00")
            onNodeWithTag("split_method_pill").performScrollTo().performClick()
            val save =
                onNodeWithTag("confirm_expense_split")
                    .assertIsDisplayed()
                    .fetchSemanticsNode()
                    .boundsInWindow
            val cancel =
                onNode(hasText("Cancel") and hasAnyAncestor(hasTestTag("form_sheet")))
                    .assertIsDisplayed()
                    .fetchSemanticsNode()
                    .boundsInWindow
            assertTrue(save.bottom < cancel.top, "Save should be above Cancel with space between")
            assertTrue(
                abs(save.width - cancel.width) < 2f,
                "Both stacked actions should use the same full width",
            )
            assertTrue(save.width > 300f, "Stacked actions should fill the narrow sheet")
            // The four methods fit side by side on a narrow phone.
            onNodeWithTag("split_method_percentages").assertIsDisplayed()
            capture("split-method-tabs-narrow")
            onNodeWithTag("split_method_shares").performClick()
            capture("split-actions-modern-narrow")
            onNodeWithTag("confirm_expense_split").performClick()
            onNodeWithTag("expense_title").assertIsDisplayed()
        }

    @Test
    fun languageSwitchesInPlaceAndBackToTheDevice() =
        runSkikoComposeUiTest(size = Size(440f, 800f)) {
            try {
                startApp()
                onNodeWithTag("open_my_account").performClick()
                awaitLoadedDestination("account_content")
                onNodeWithText("Loom on this phone").assertExists()
                onNodeWithTag("language_preference").performScrollTo().performClick()
                onNodeWithText("Português", useUnmergedTree = true).performClick()
                // The same screen, now in Portuguese: the switch keeps navigation where it was.
                waitUntil(timeoutMillis = 5_000) {
                    onAllNodesWithText("O Loom neste telemóvel").fetchSemanticsNodes().isNotEmpty()
                }
                onNodeWithTag("account_content").assertIsDisplayed()
                onNodeWithText("Loom on this phone").assertDoesNotExist()
                capture("language-portuguese")
                onNodeWithTag("language_preference").performScrollTo().performClick()
                onNode(
                    hasText("Como o telemóvel") and hasAnyAncestor(hasTestTag("language_menu")),
                    useUnmergedTree = true,
                )
                    .performClick()
                waitUntil(timeoutMillis = 5_000) {
                    onAllNodesWithText("Loom on this phone").fetchSemanticsNodes().isNotEmpty()
                }
                onNodeWithTag("account_content").assertIsDisplayed()
            } finally {
                runBlocking { LanguagePreferences.set(AppLanguage.SYSTEM) }
            }
        }

    private fun SkikoComposeUiTest.startApp(theme: String = "LIGHT") {
        ThemePreferences.set(theme)
        setContent { LoomDemoApp() }
        awaitLoadedDestination("home_content")
    }

}
