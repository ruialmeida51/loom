package com.eyther.lumbridge.app

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SkikoComposeUiTest
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.runSkikoComposeUiTest
import com.eyther.lumbridge.app.demo.LoomDemoApp
import com.eyther.lumbridge.app.testutil.awaitLoadedDestination
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class PaymentOptionsUiTest {
    @Test
    fun severalWaysAreAddedEachWithItsOwnName() =
        runSkikoComposeUiTest(size = Size(440f, 900f)) {
            openPaymentOptions()
            addPaymentOption(value = "912 345 678")
            addPaymentOption(value = "PT50 0002 0123 1234 5678 9015 4", name = "Joint account")
            addPaymentOption(value = "DE89 3704 0044 0532 0130 00", name = "Mine")

            onNodeWithText("+351 912 345 678").assertIsDisplayed()
            onNodeWithText("IBAN · PT50 0002 0123 1234 5678 9015 4").assertIsDisplayed()
            onNodeWithText("Mine").assertIsDisplayed()
            onNodeWithText("First").assertIsDisplayed()
        }

    @Test
    fun anythingElseIsWrittenAsText() =
        runSkikoComposeUiTest(size = Size(440f, 900f)) {
            openPaymentOptions()
            onNodeWithTag("add_payment_option").performClick()
            awaitTag("payment_option_kind")
            onNodeWithTag("payment_option_kind").performClick()
            onNodeWithText("Other").performClick()
            onNodeWithTag("payment_option_value").performTextInput("Cash, in the kitchen drawer")
            save()
            onNodeWithText("Cash, in the kitchen drawer").assertIsDisplayed()
        }

    @Test
    fun aMistypedIbanIsExplainedAndStaysToBeCorrected() =
        runSkikoComposeUiTest(size = Size(440f, 900f)) {
            openPaymentOptions()
            addPaymentOption(value = "912 345 678")
            onNodeWithTag("add_payment_option").performClick()
            awaitTag("payment_option_value")
            onNodeWithTag("payment_option_value").performTextInput("PT51 0002 0123 1234 5678 9015 4")
            onNodeWithTag("save_payment_option").performClick()
            awaitText("Check your IBAN")
            onNodeWithText("PT51 0002 0123 1234 5678 9015 4").assertExists()
        }

    @Test
    fun aMalformedNumberIsExplained() =
        runSkikoComposeUiTest(size = Size(440f, 900f)) {
            openPaymentOptions()
            onNodeWithTag("add_payment_option").performClick()
            awaitTag("payment_option_value")
            onNodeWithTag("payment_option_value").performTextInput("123")
            onNodeWithTag("save_payment_option").performClick()
            awaitText("country code")
        }

    @Test
    fun oneIsDeletedFromItsOwnDots() =
        runSkikoComposeUiTest(size = Size(440f, 900f)) {
            openPaymentOptions()
            addPaymentOption(value = "912 345 678")
            onNodeWithText("+351 912 345 678").performClick()
            awaitTag("payment_option_value")
            onNodeWithTag("record_menu").performClick()
            onNodeWithText("Delete").performClick()
            awaitTag("confirm_delete_payment_option")
            onNodeWithTag("confirm_delete_payment_option").performClick()
            awaitText("How should people pay you?")
        }

    private fun SkikoComposeUiTest.openPaymentOptions() {
        setContent { LoomDemoApp() }
        awaitLoadedDestination("home_content")
        onNodeWithTag("open_my_account").performClick()
        awaitTag("open_payment_options")
        onNodeWithTag("open_payment_options").performScrollTo().performClick()
        awaitText("How should people pay you?")
    }

    private fun SkikoComposeUiTest.addPaymentOption(value: String, name: String? = null) {
        onNodeWithTag("add_payment_option").performClick()
        awaitTag("payment_option_value")
        onNodeWithTag("payment_option_value").performTextInput(value)
        name?.let { onNodeWithTag("payment_option_name").performTextInput(it) }
        save()
    }

    private fun SkikoComposeUiTest.save() {
        onNodeWithTag("save_payment_option").performClick()
        waitUntil(timeoutMillis = 5_000) {
            onAllNodesWithTag("save_payment_option").fetchSemanticsNodes().isEmpty()
        }
    }

    private fun SkikoComposeUiTest.awaitTag(tag: String) =
        waitUntil(timeoutMillis = 5_000) { onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty() }

    private fun SkikoComposeUiTest.awaitText(text: String) =
        waitUntil(timeoutMillis = 5_000) {
            onAllNodesWithText(text, substring = true).fetchSemanticsNodes().isNotEmpty()
        }
}
