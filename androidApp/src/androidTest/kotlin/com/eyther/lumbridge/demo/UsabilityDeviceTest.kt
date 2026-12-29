package com.eyther.lumbridge.demo

import android.content.ContentValues
import android.content.res.Configuration
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import androidx.compose.ui.text.AnnotatedString
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Lifecycle
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import com.eyther.lumbridge.app.demo.data.loadDemoReceiptBytes
import com.eyther.lumbridge.core.domain.AppLanguage
import com.eyther.lumbridge.features.settings.data.local.LanguagePreferences
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.Locale
import java.util.regex.Pattern
import kotlin.math.abs
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TestWatcher
import org.junit.runner.Description

/** These checks exercise Android's actual window/IME and Back dispatch, not desktop substitutes. */
class UsabilityDeviceTest {
    @get:Rule(order = 0) val compose = createAndroidComposeRule<UsabilityTestActivity>()
    private val device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())

    @get:Rule(order = 1)
    val failureEvidence =
        object : TestWatcher() {
            override fun failed(error: Throwable, description: Description) {
                runCatching { capture(name = "failure-${description.methodName}") }
                    .onFailure { Log.e("LoomTestFailure", "Failure capture unavailable", it) }
                runCatching {
                    val hierarchy = ByteArrayOutputStream()
                    device.dumpWindowHierarchy(hierarchy)
                    hierarchy.toString(Charsets.UTF_8.name()).chunked(3000).forEach {
                        Log.e("LoomTestFailure", it)
                    }
                }
            }
        }

    @Before
    fun awaitHome() {
        compose.waitUntil(timeoutMillis = 15_000) {
            compose.onAllNodesWithTag("home_content").fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test
    fun continuousEntryStaysFocusedAndAboveTheRealKeyboardOnALongList() {
        compose.onNodeWithTag("navigation_shopping").performClick()
        compose.waitUntil(timeoutMillis = 5_000) {
            compose.onAllNodesWithTag("shopping_inline_input").fetchSemanticsNodes().isNotEmpty()
        }
        repeat(30) { index ->
            val input = compose.onNodeWithTag("shopping_inline_input")
            input.performScrollTo().performClick().performTextInput("Checklist item $index")
            if (index % 2 == 0) input.performImeAction() else device.pressEnter()
            compose.waitForIdle()
        }
        val input = compose.onNodeWithTag("shopping_inline_input")
        input
            .assertIsFocused()
            .assertIsDisplayed()
            .assert(
                SemanticsMatcher.expectValue(SemanticsProperties.EditableText, AnnotatedString("")),
            )
        compose.runOnUiThread {
            val decor = compose.activity.window.decorView
            val insets = requireNotNull(ViewCompat.getRootWindowInsets(decor))
            assertTrue(
                "Enter must retain the keyboard",
                insets.isVisible(WindowInsetsCompat.Type.ime()),
            )
        }
        compose.onNodeWithText("Checklist item 29").assertIsDisplayed()
        capture(name = "shopping-keyboard")
        val inputBottom = input.fetchSemanticsNode().boundsInWindow.bottom
        compose.runOnUiThread {
            val decor = compose.activity.window.decorView
            val keyboard =
                requireNotNull(ViewCompat.getRootWindowInsets(decor))
                    .getInsets(WindowInsetsCompat.Type.ime())
                    .bottom
            assertTrue(
                "The next entry must remain above the keyboard",
                inputBottom <= decor.height - keyboard + 2f,
            )
        }
        pressSystemBack() // The keyboard consumes the first Back.
        compose.waitUntil(timeoutMillis = 5_000) { !keyboardVisible() }
        device.waitForIdle()
        awaitDestination(tag = "shopping_content")
        pressSystemBack() // Then the peer tab returns Home.
        awaitDestination(tag = "home_content")
    }

    @Test
    fun cancellingSplitAndBackgroundingRetainTheExpenseDraftThenBackReturnsToBalances() {
        compose.onNodeWithTag("navigation_money").performClick()
        compose.waitUntil(timeoutMillis = 5_000) {
            compose.onAllNodesWithTag("add_expense").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithTag("add_expense").performClick()
        compose.onNodeWithTag("expense_title").performTextInput("Holiday groceries")
        compose.onNodeWithTag("expense_amount").performTextInput("30.00")
        hideKeyboard()
        compose.onNodeWithTag("split_method_pill").performScrollTo().performClick()
        compose.onNodeWithTag("split_method_shares").performClick()
        compose.onNodeWithContentDescription("Increase share for You").performClick()
        compose.onNodeWithContentDescription("Share for You").assertTextContains("2")
        compose.onNodeWithContentDescription("Decrease share for You").performClick()
        compose.onNodeWithContentDescription("Share for You").assertTextContains("1")
        capture(name = "expense-split-sheet")
        pressSystemBack()
        compose.waitUntil(timeoutMillis = 5_000) {
            compose.onAllNodesWithTag("modal_sheet").fetchSemanticsNodes().isEmpty()
        }
        compose.onNodeWithTag("expense_title").assertTextContains("Holiday groceries")
        compose.activityRule.scenario.moveToState(Lifecycle.State.CREATED)
        compose.activityRule.scenario.moveToState(Lifecycle.State.RESUMED)
        awaitActivityWindowFocus()
        compose.onNodeWithTag("expense_amount").assertTextContains("30.00")
        hideKeyboard()
        pressSystemBack()
        awaitDestination(tag = "expenses_content")
        compose.onNodeWithTag("expense_title").assertDoesNotExist()
        pressSystemBack()
        awaitDestination(tag = "home_content")
    }

    @Test
    fun pausedRecurringBillEditRetainsDraftAboveKeyboardAndAcrossResume() {
        compose.onNodeWithTag("navigation_money").performClick()
        awaitDestination(tag = "expenses_content")
        compose.onNodeWithTag("money_bills").performClick()
        awaitDestination(tag = "expenses_content")
        // On a small screen the row is not composed until the list scrolls to it.
        compose.onNodeWithTag("expenses_content")
            .performScrollToNode(hasTestTag("recurring_bill_Internet"))
        compose.onNodeWithTag("recurring_bill_Internet").performClick()
        compose.waitUntil(timeoutMillis = 5_000) {
            compose.onAllNodesWithTag("expense_amount").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithTag("record_menu").performClick()
        compose.onNodeWithText("Pause").performClick()
        compose.waitUntil(timeoutMillis = 5_000) {
            compose.onAllNodesWithText("Paused").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithTag("expense_amount").performTextClearance()
        compose.onNodeWithTag("expense_amount").performTextInput("42.00")
        compose.waitUntil(timeoutMillis = 5_000) { keyboardVisible() }
        val submitBottom =
            compose.onNodeWithTag("save_recurring").fetchSemanticsNode().boundsInWindow.bottom
        compose.runOnIdle {
            val decor = compose.activity.window.decorView
            val keyboard =
                ViewCompat.getRootWindowInsets(decor)
                    ?.getInsets(WindowInsetsCompat.Type.ime())
                    ?.bottom ?: 0
            assertTrue(
                "Recurring Save must stay above the keyboard",
                submitBottom <= decor.height - keyboard + 2f,
            )
        }
        capture(name = "recurring-form-keyboard")
        compose.activityRule.scenario.moveToState(Lifecycle.State.CREATED)
        compose.activityRule.scenario.moveToState(Lifecycle.State.RESUMED)
        awaitActivityWindowFocus()
        compose.onNodeWithTag("expense_amount").assertTextContains("42.00")
        hideKeyboard()
        compose.onNodeWithTag("save_recurring").performClick()
        awaitDestination(tag = "expenses_content")
        compose.onNodeWithTag("money_bills").assertIsSelected()
        compose.onNodeWithText("Paused").assertExists()
        compose.onNodeWithText("42.00", substring = true).assertExists()
        capture(name = "recurring-saved-paused")
        pressSystemBack()
        awaitDestination(tag = "home_content")
    }

    @Test
    fun paymentFormKeepsItsDraftAcrossDateBackAndResumeThenOpensConsistentDetails() {
        compose.onNodeWithTag("navigation_money").performClick()
        awaitDestination(tag = "expenses_content")
        compose.waitUntil(timeoutMillis = 5_000) {
            compose.onAllNodesWithTag("loading_rows").fetchSemanticsNodes().isEmpty()
        }
        compose.onNodeWithTag("see_balances").performClick()
        compose.waitUntil(timeoutMillis = 5_000) {
            compose.onAllNodesWithTag("record_payment").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onAllNodesWithTag("record_payment")[0].performScrollTo().performClick()
        compose.waitUntil(timeoutMillis = 5_000) {
            compose.onAllNodesWithTag("repayment_amount").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithTag("modal_sheet").assertDoesNotExist()
        compose.onNodeWithTag("repayment_amount").performClick()
        compose.onNodeWithTag("repayment_amount").performTextClearance()
        compose.onNodeWithTag("repayment_amount").performTextInput("1.00")
        compose.waitUntil(timeoutMillis = 5_000) { keyboardVisible() }
        val submitBottom =
            compose
                .onNodeWithTag("record_repayment_submit")
                .fetchSemanticsNode()
                .boundsInWindow
                .bottom
        compose.runOnUiThread {
            val decor = compose.activity.window.decorView
            val keyboard =
                requireNotNull(ViewCompat.getRootWindowInsets(decor))
                    .getInsets(WindowInsetsCompat.Type.ime())
                    .bottom
            assertTrue(
                "Payment Save must stay above the keyboard",
                submitBottom <= decor.height - keyboard + 2f,
            )
        }
        capture(name = "payment-form-keyboard")
        hideKeyboard()
        compose.onNodeWithTag("repayment_date").performScrollTo().performClick()
        compose.onNodeWithTag("pick_day").performClick()
        compose.onNodeWithTag("form_sheet").assertIsDisplayed()
        pressSystemBack()
        compose.waitUntil(timeoutMillis = 5_000) {
            compose.onAllNodesWithTag("modal_sheet").fetchSemanticsNodes().isEmpty()
        }
        compose.onNodeWithTag("repayment_amount").assertTextContains("1.00")
        compose.activityRule.scenario.moveToState(Lifecycle.State.CREATED)
        compose.activityRule.scenario.moveToState(Lifecycle.State.RESUMED)
        awaitActivityWindowFocus()
        hideKeyboard()
        compose.onNodeWithTag("repayment_amount").assertTextContains("1.00")
        compose.onNodeWithTag("record_repayment_submit").performClick()
        awaitDestination(tag = "balances_content")
        compose.onNodeWithContentDescription("Back").performClick()
        awaitDestination(tag = "expenses_content")
        val paymentCard =
            SemanticsMatcher("Recorded payment card") { node ->
                node.config.getOrNull(SemanticsProperties.TestTag)?.startsWith("payment_card_") ==
                    true
            }
        compose.onNodeWithTag("expenses_content").performScrollToNode(paymentCard)
        compose.onNode(paymentCard).performTouchInput {
            click(Offset(x = width * .1f, y = height / 2f))
        }
        awaitDestination(tag = "payment_details_content")
        compose.onNodeWithText("€1.00").assertIsDisplayed()
        compose.onNodeWithTag("record_menu").performClick()
        compose.onNodeWithText("Edit").performClick()
        compose.waitUntil(timeoutMillis = 5_000) {
            compose.onAllNodesWithTag("repayment_amount").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithTag("repayment_amount").performClick()
        compose.onNodeWithTag("repayment_amount").performTextClearance()
        compose.onNodeWithTag("repayment_amount").performTextInput("2.00")
        hideKeyboard()
        compose.onNodeWithTag("record_repayment_submit").performClick()
        awaitDestination(tag = "payment_details_content")
        compose.waitUntil(timeoutMillis = 5_000) {
            compose.onAllNodesWithText("€2.00").fetchSemanticsNodes().isNotEmpty()
        }
        capture(name = "payment-details")
        pressSystemBack()
        awaitDestination(tag = "expenses_content")
        pressSystemBack()
        awaitDestination(tag = "home_content")
    }

    @Test
    fun checkboxGeometryAndDraftSurviveSavingAndPullToRefresh() {
        compose.onNodeWithTag("navigation_shopping").performClick()
        compose.waitUntil(timeoutMillis = 5_000) {
            compose.onAllNodesWithTag("shopping_inline_input").fetchSemanticsNodes().isNotEmpty()
        }
        val input = compose.onNodeWithTag("shopping_inline_input")
        input.performScrollTo().performClick().performTextInput("Aligned grocery")
        val inputLeft = input.fetchSemanticsNode().boundsInWindow.left
        val checkboxCenter =
            compose
                .onNodeWithTag("shopping_entry_checkbox")
                .fetchSemanticsNode()
                .boundsInWindow
                .center
                .x
        input.performImeAction()
        compose.waitUntil(timeoutMillis = 5_000) {
            compose.onAllNodesWithTag("check_Aligned grocery").fetchSemanticsNodes().isNotEmpty()
        }
        val savedCenter =
            compose
                .onNodeWithTag("check_Aligned grocery")
                .fetchSemanticsNode()
                .boundsInWindow
                .center
                .x
        val savedLeft =
            compose.onNodeWithTag("edit_Aligned grocery").fetchSemanticsNode().boundsInWindow.left
        assertTrue(
            "Saving must not move the checkbox column",
            abs(savedCenter - checkboxCenter) <= 2f,
        )
        assertTrue("Saving must not move the text column", abs(savedLeft - inputLeft) <= 2f)
        input.performTextInput("Next grocery draft")
        hideKeyboard()
        compose.onNodeWithTag("shopping_content").performScrollToIndex(0)
        compose.onNodeWithTag("shopping_content").performTouchInput {
            swipeDown(startY = height * .15f, endY = height * .8f, durationMillis = 600)
        }
        compose.waitForIdle()
        compose.waitUntil(timeoutMillis = 5_000) {
            compose.onAllNodesWithTag("refresh_skeleton").fetchSemanticsNodes().isEmpty() &&
                compose.onAllNodesWithTag("loading_rows").fetchSemanticsNodes().isEmpty()
        }
        assertTrue(
            "The short refresh transition finishes and restores the checklist",
            compose.onAllNodesWithTag("loading_rows").fetchSemanticsNodes().isEmpty(),
        )
        capture(name = "shopping-refresh-retains-content")
        compose
            .onNodeWithTag("shopping_inline_input")
            .performScrollTo()
            .assertTextContains("Next grocery draft")
    }

    @Test
    fun systemBackFromFeedManagementReturnsThroughNewsAndHome() {
        // The feed lives on Home now that More became House.
        awaitDestination(tag = "home_content")
        compose.onNodeWithTag("home_content").performScrollToNode(hasTestTag("home_feed_preview"))
        compose.waitUntil(timeoutMillis = 5_000) {
            compose.onAllNodesWithText("All news").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("All news").performClick()
        compose.waitUntil(timeoutMillis = 5_000) {
            compose.onAllNodesWithTag("feed_menu").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithTag("feed_menu").performClick()
        compose.onNodeWithText("News sources").performClick()
        awaitDestination(tag = "feed_subscriptions")
        pressSystemBack()
        awaitDestination(tag = "feed_menu")
        compose.onNodeWithTag("feed_menu").assertIsDisplayed()
        pressSystemBack()
        awaitDestination(tag = "home_content")
    }

    @Test
    fun titleOnlyTaskSavesFromHomeAndSystemBackFromTasksReturnsHome() {
        val taskTitle = "Check hallway smoke alarm"
        awaitDestination(tag = "home_content")
        compose.onNodeWithTag("home_add_task").performClick()
        compose.onNodeWithTag("task_title").performTextInput(taskTitle)
        // The sheet footer remains usable while its own window holds the IME.
        compose.onNodeWithTag("save_task").assertIsDisplayed().performClick()
        compose.waitUntil(timeoutMillis = 5_000) {
            compose.onAllNodesWithTag("modal_sheet").fetchSemanticsNodes().isEmpty()
        }
        awaitDestination(tag = "home_content")
        compose.onNodeWithTag("navigation_plan").performClick()
        awaitDestination(tag = "tasks_content")
        compose.waitUntil(timeoutMillis = 5_000) {
            compose.onAllNodesWithTag("loading_rows").fetchSemanticsNodes().isEmpty()
        }
        compose.onNodeWithTag("tasks_content").performScrollToNode(hasContentDescription(taskTitle))
        compose.onNodeWithContentDescription(taskTitle).performClick()
        compose.waitUntil(timeoutMillis = 5_000) {
            compose.onAllNodesWithText("$taskTitle completed").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("$taskTitle completed").assertIsDisplayed()
        // The completion snackbar sits over the done chores.
        compose.waitUntil(timeoutMillis = 6_000) {
            compose.onAllNodesWithTag("success_snackbar").fetchSemanticsNodes().isEmpty()
        }
        // Done chores are lazy rows below the open ones; on a small screen they are not composed
        // until the list scrolls to them, so scroll the list rather than the node.
        compose.onNodeWithTag("tasks_content").performScrollToNode(hasTestTag("tasks_done"))
        compose.onNodeWithTag("tasks_content").performScrollToNode(hasContentDescription(taskTitle))
        compose.onNodeWithContentDescription(taskTitle).assertIsDisplayed()
        capture(name = "tasks-completed")
        pressSystemBack()
        awaitDestination(tag = "home_content")
    }

    @Test
    fun taskFabKeepsSubmitReachableWithTheRealKeyboardAndReturnsToTheList() {
        val title = "Book an annual boiler inspection"
        compose.onNodeWithTag("navigation_plan").performClick()
        awaitDestination(tag = "tasks_content")
        compose.onNodeWithTag("add_task").assertIsDisplayed().performClick()
        compose.onNodeWithTag("task_title").performClick().performTextInput(title)
        compose.waitUntil(timeoutMillis = 5_000) { keyboardVisible() }
        val submit = compose.onNodeWithTag("save_task").assertIsDisplayed()
        val submitBottom = submit.fetchSemanticsNode().boundsInWindow.bottom
        compose.runOnUiThread {
            val decor = compose.activity.window.decorView
            val keyboard =
                requireNotNull(ViewCompat.getRootWindowInsets(decor))
                    .getInsets(WindowInsetsCompat.Type.ime())
                    .bottom
            assertTrue(
                "Save stays above the keyboard",
                submitBottom <= decor.height - keyboard + 2f,
            )
        }
        capture(name = "task-fab-keyboard")
        submit.performClick()
        compose.waitUntil(timeoutMillis = 5_000) {
            compose.onAllNodesWithTag("modal_sheet").fetchSemanticsNodes().isEmpty()
        }
        hideKeyboard()
        awaitDestination(tag = "tasks_content")
        compose.onNodeWithTag("tasks_content").performScrollToNode(hasContentDescription(title))
        compose.onNodeWithContentDescription(title).assertIsDisplayed()
        compose.onNodeWithTag("add_task").assertIsDisplayed()
        pressSystemBack()
        awaitDestination(tag = "home_content")
    }

    @Test
    fun languageSwitchesThroughAppCompatWithoutLeavingTheScreen() {
        try {
            startingActivity = System.identityHashCode(compose.activity)
            compose.onNodeWithTag("open_my_account").performClick()
            awaitDestination(tag = "account_content")
            pickLanguage(label = "Português")
            // AppCompat recreates the activity in the new language; the screen comes back.
            awaitText(text = "O Loom neste telemóvel")
            compose.onNodeWithTag("account_content").assertIsDisplayed()
            capture(name = "language-portuguese")
            pickLanguage(label = "Como o telemóvel")
            awaitText(text = "Loom on this phone")
            compose.onNodeWithTag("account_content").assertIsDisplayed()
        } finally {
            runBlocking { LanguagePreferences.set(AppLanguage.SYSTEM) }
        }
    }

    @Test
    fun turningThePhoneKeepsTheActivityAndWhatWasTyped() {
        compose.onNodeWithTag("navigation_money").performClick()
        awaitDestination(tag = "expenses_content")
        compose.onNodeWithTag("add_expense").performClick()
        compose.onNodeWithTag("expense_title").performTextInput("Holiday groceries")
        hideKeyboard()
        val before = compose.activity
        try {
            device.setOrientationLeft()
            awaitOrientation(Configuration.ORIENTATION_LANDSCAPE)
            assertSame("Turning must not start the activity again", before, compose.activity)
            compose.onNodeWithTag("expense_title").assertTextContains("Holiday groceries")
            capture(name = "expense-turned")
            device.setOrientationNatural()
            awaitOrientation(Configuration.ORIENTATION_PORTRAIT)
            assertSame("Turning back must not either", before, compose.activity)
        } finally {
            device.setOrientationNatural()
            device.unfreezeRotation()
        }
    }

    // The page is laid out for the new size, not only told about it.
    private fun awaitOrientation(orientation: Int) {
        compose.waitUntil(timeoutMillis = 10_000) {
            var turned = false
            compose.runOnUiThread {
                val decor = compose.activity.window.decorView
                val isWide = decor.width > decor.height
                turned = compose.activity.resources.configuration.orientation == orientation &&
                    isWide == (orientation == Configuration.ORIENTATION_LANDSCAPE)
            }
            turned
        }
        compose.waitForIdle()
    }

    // The Appearance row can show the same word ("Como o telemóvel"), so pick inside the language menu.
    private fun pickLanguage(label: String) {
        val choice = hasText(label) and hasAnyAncestor(hasTestTag("language_menu"))
        // Right after a language change the activity is still being recreated and can drop a
        // tap, so tap the row until its menu opens.
        compose.waitUntil(
            conditionDescription =
                "\"$label\" in the language menu; menu nodes " +
                    "${compose.onAllNodesWithTag("language_menu", useUnmergedTree = true)
                        .fetchSemanticsNodes().size}, shows ${languageMenuTexts()}; " +
                    localeState(),
            timeoutMillis = 10_000,
        ) {
            val open =
                compose.onAllNodes(choice, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
            if (!open) runCatching {
                compose.onNodeWithTag("language").performScrollTo().performClick()
            }
            open
        }
        compose.onNode(choice, useUnmergedTree = true).performClick()
    }

    private fun languageMenuTexts(): List<String> =
        compose
            .onAllNodes(hasAnyAncestor(hasTestTag("language_menu")), useUnmergedTree = true)
            .fetchSemanticsNodes()
            .flatMap { node ->
                node.config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text }
            }

    private var startingActivity = 0

    private fun localeState(): String =
        "app locales ${AppCompatDelegate.getApplicationLocales().toLanguageTags()}, default " +
            "${Locale.getDefault().toLanguageTag()}, picked ${LanguagePreferences.language.value}" +
            ", activity ${if (System.identityHashCode(compose.activity) == startingActivity)
                "the same" else "recreated"}"

    private fun awaitText(text: String) {
        compose.waitUntil(
            conditionDescription = "\"$text\" shown; ${localeState()}",
            timeoutMillis = 10_000,
        ) {
            compose.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test
    fun systemBackCancelsDangerousActionsWithoutLeavingTheCurrentScreen() {
        compose.onNodeWithTag("navigation_plan").performClick()
        awaitDestination(tag = "tasks_content")
        compose.waitUntil(timeoutMillis = 5_000) {
            compose.onAllNodesWithTag("loading_rows").fetchSemanticsNodes().isEmpty()
        }
        compose.onNodeWithTag("tasks_content")
            .performScrollToNode(hasText("Water the plants"))
        compose.onNodeWithText("Water the plants").performClick()
        compose.waitUntil(timeoutMillis = 5_000) {
            compose.onAllNodesWithTag("task_menu").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithTag("task_menu").performClick()
        compose.onNodeWithText("Delete").performClick()
        compose.onNodeWithTag("confirm_delete_task").assertIsDisplayed()
        capture(name = "task-delete-confirmation")
        pressSystemBack()
        compose.waitUntil(timeoutMillis = 5_000) {
            compose.onAllNodesWithTag("confirm_delete_task").fetchSemanticsNodes().isEmpty()
        }
        compose.onNodeWithContentDescription("Water the plants").assertIsDisplayed()
        compose.onNodeWithTag("navigation_home").performClick()
        awaitDestination(tag = "home_content")
        compose.onNodeWithTag("open_my_account").performClick()
        compose.onNodeWithTag("account_content").performScrollToNode(hasTestTag("sign_out"))
        compose.onNodeWithTag("sign_out").performClick()
        compose.onNodeWithTag("confirm_sign_out").assertIsDisplayed()
        pressSystemBack()
        compose.waitUntil(timeoutMillis = 5_000) {
            compose.onAllNodesWithTag("confirm_sign_out").fetchSemanticsNodes().isEmpty()
        }
        compose.onNodeWithTag("account_content").assertIsDisplayed()
    }

    @Test
    fun groupingUsesTheRealSwipeGestureAndOutdentKeepsTheChecklistAligned() {
        compose.onNodeWithTag("navigation_shopping").performClick()
        awaitDestination(tag = "shopping_content")
        compose.waitUntil(timeoutMillis = 5_000) {
            compose.onAllNodesWithTag("loading_rows").fetchSemanticsNodes().isEmpty()
        }
        compose.onNodeWithTag("edit_Cherry tomatoes").performTouchInput { swipeRight() }
        compose.waitUntil(timeoutMillis = 5_000) {
            compose
                .onNodeWithTag("check_Cherry tomatoes")
                .fetchSemanticsNode()
                .boundsInWindow
                .left >
                compose.onNodeWithTag("check_Avocados").fetchSemanticsNode().boundsInWindow.left +
                    20f
        }
        capture(name = "shopping-nested")
        compose.onNodeWithTag("edit_Cherry tomatoes").performTouchInput { swipeLeft() }
        compose.waitUntil(timeoutMillis = 5_000) {
            abs(
                compose
                    .onNodeWithTag("check_Cherry tomatoes")
                    .fetchSemanticsNode()
                    .boundsInWindow
                    .left -
                    compose
                        .onNodeWithTag("check_Avocados")
                        .fetchSemanticsNode()
                        .boundsInWindow
                        .left,
            ) < 2f
        }
        compose.onNodeWithTag("shopping_inline_input").assertIsDisplayed()
    }

    @Test
    fun systemPhotoPickerKeepsTheExpenseDraftAndTheSavedPhotoOpensInItsViewer() {
        val resolver = compose.activity.contentResolver
        val values =
            ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, "Loom receipt fixture.jpg")
                put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                put(
                    MediaStore.Images.Media.RELATIVE_PATH,
                    "${Environment.DIRECTORY_PICTURES}/Loom-receipt-test",
                )
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
        val uri =
            requireNotNull(resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values))
        try {
            resolver.openOutputStream(uri).use { output ->
                requireNotNull(output).write(runBlocking { loadDemoReceiptBytes() })
            }
            resolver.update(
                uri,
                ContentValues().apply { put(MediaStore.Images.Media.IS_PENDING, 0) },
                null,
                null,
            )
            val title = "Receipt through gallery"
            compose.onNodeWithTag("home_content")
                .performScrollToNode(hasTestTag("home_balance_card"))
            compose.onNodeWithTag("home_add_expense").performClick()
            compose.onNodeWithTag("expense_title").performTextInput(title)
            compose.onNodeWithTag("expense_amount").performTextInput("8.40")
            hideKeyboard()
            compose.onNodeWithTag("scan_receipt").performScrollTo().performClick()
            compose.onNodeWithText("Choose photo").performClick()
            val thumbnail =
                device.wait(
                    Until.findObject(By.res(Pattern.compile(".*:id/icon_thumbnail"))),
                    15_000,
                )
            requireNotNull(thumbnail) { "The Android photo picker did not show the test image" }
                .click()
            device.findObject(By.text(Pattern.compile("Add|Add [(]1[)]")))?.click()
            compose.waitUntil(timeoutMillis = 10_000) {
                compose.onAllNodesWithTag("keep_receipt_photo").fetchSemanticsNodes().isNotEmpty()
            }
            compose.onNodeWithTag("expense_title").assertTextContains(title)
            compose.onNodeWithTag("expense_amount").assertTextContains("8.40")
            hideKeyboard()
            capture(name = "expense-receipt-draft")
            compose.onNodeWithTag("save_expense").performClick()
            awaitDestination(tag = "home_content")
            compose.onNodeWithTag("navigation_money").performClick()
            awaitDestination(tag = "expenses_content")
            compose.waitUntil(timeoutMillis = 5_000) {
                compose.onAllNodesWithTag("loading_rows").fetchSemanticsNodes().isEmpty()
            }
            compose.onNodeWithText(title).performScrollTo().performClick()
            awaitDestination(tag = "expense_details_content")
            compose.waitUntil(timeoutMillis = 5_000) {
                compose.onAllNodesWithText("Tap to see the photo").fetchSemanticsNodes().isNotEmpty()
            }
            compose.onNodeWithTag("expense_receipt").performScrollTo().performClick()
            compose.waitUntil(timeoutMillis = 10_000) {
                compose.onAllNodesWithTag("receipt_zoom_reset").fetchSemanticsNodes().isNotEmpty()
            }
            compose.waitUntil(timeoutMillis = 5_000) {
                compose
                    .onAllNodesWithContentDescription("Receipt photo")
                    .fetchSemanticsNodes()
                    .isNotEmpty()
            }
            compose.onNodeWithContentDescription("Receipt photo").assertIsDisplayed()
            capture(name = "receipt-gallery-viewer")
            pressSystemBack()
            awaitDestination(tag = "expense_details_content")
        } finally {
            resolver.delete(uri, null, null)
        }
    }

    private fun capture(name: String) {
        compose.waitForIdle()
        val file = File(compose.activity.cacheDir, "$name.png")
        check(device.takeScreenshot(file)) { "The device could not capture the current screen" }
        // Gradle uninstalls the test app after a run. Shared test media survives until collection.
        val resolver = compose.activity.contentResolver
        val values =
            ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, "$name.png")
                put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                put(
                    MediaStore.Images.Media.RELATIVE_PATH,
                    "${Environment.DIRECTORY_PICTURES}/Loom-usability",
                )
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
        val uri =
            requireNotNull(resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values))
        resolver.openOutputStream(uri).use { output ->
            file.inputStream().use { input -> input.copyTo(requireNotNull(output)) }
        }
        values.clear()
        values.put(MediaStore.Images.Media.IS_PENDING, 0)
        resolver.update(uri, values, null, null)
        file.delete()
    }

    private fun pressSystemBack() {
        Log.d("LoomUsabilityBack", "Pressing Back; foreground=${device.currentPackageName}")
        device.pressBack()
    }

    private fun awaitDestination(tag: String) {
        compose.waitUntil(timeoutMillis = 5_000) {
            compose.onNodeWithTag(tag).isDisplayed() &&
                compose
                    .onAllNodes(hasTestTag("loading_rows") and hasAnyAncestor(hasTestTag(tag)))
                    .fetchSemanticsNodes()
                    .isEmpty()
        }
        compose.waitForIdle()
    }

    private fun awaitActivityWindowFocus() {
        // RESUMED can arrive before Android returns input focus from the scenario's helper window.
        compose.waitUntil(timeoutMillis = 5_000) {
            var focused = false
            compose.runOnUiThread { focused = compose.activity.hasWindowFocus() }
            focused
        }
    }

    private fun keyboardVisible(): Boolean {
        var visible = false
        compose.runOnUiThread {
            visible =
                ViewCompat.getRootWindowInsets(compose.activity.window.decorView)
                    ?.isVisible(WindowInsetsCompat.Type.ime()) == true
        }
        return visible
    }

    private fun hideKeyboard() {
        // Android's IME can restore after resume, independently of Compose's idle clock.
        device.waitForIdle()
        compose.runOnUiThread {
            val window = compose.activity.window
            WindowCompat.getInsetsController(window, window.decorView)
                .hide(WindowInsetsCompat.Type.ime())
        }
        compose.waitUntil(timeoutMillis = 5_000) { !keyboardVisible() }
        device.waitForIdle()
        compose.waitForIdle()
    }
}
