package com.eyther.lumbridge.app

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.ClipboardManager
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SkikoComposeUiTest
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.runSkikoComposeUiTest
import androidx.compose.ui.text.AnnotatedString
import com.eyther.lumbridge.app.demo.LoomDemoApp
import com.eyther.lumbridge.app.demo.data.DemoHouseholdStore
import com.eyther.lumbridge.app.testutil.awaitLoadedDestination
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class PayWithIbanUiTest {
    private val clipboard = object : ClipboardManager {
        private var copied: AnnotatedString? = null

        override fun getText(): AnnotatedString? = copied

        override fun setText(annotatedString: AnnotatedString) {
            copied = annotatedString
        }
    }

    @Test
    fun aHousematesProfileCopiesTheirIbanAndSaysSo() =
        runSkikoComposeUiTest(size = Size(440f, 900f)) {
            startApp()
            onNodeWithTag("navigation_house").performClick()
            awaitLoadedDestination("house_content")
            onNodeWithTag("house_person_${DemoHouseholdStore.ALEX}").performClick()
            awaitLoadedDestination("member_profile")
            onNodeWithTag("member_profile").performScrollToNode(hasTestTag("member_payment"))

            onNodeWithTag("pay_iban")
                .performScrollTo()
                .assertTextContains("PT50 0002 0123 1234 5678 9015 4")
                .performClick()

            onNodeWithTag("pay_iban").assertTextContains("IBAN copied")
            assertEquals("PT50000201231234567890154", clipboard.getText()?.text)
        }

    @Test
    fun payingSomeoneBackCopiesTheirIbanAndSaysHowMuchToSend() =
        runSkikoComposeUiTest(size = Size(440f, 900f)) {
            startApp()
            onNodeWithTag("navigation_money").performClick()
            awaitLoadedDestination("expenses_content")
            onNodeWithTag("settle_up").performClick()
            onAllNodesWithTag("record_payment").onFirst().performClick()
            waitUntil(timeoutMillis = 5_000) {
                onAllNodesWithTag("payment_sender").fetchSemanticsNodes().isNotEmpty()
            }
            pick(row = "payment_sender", name = "You")
            pick(row = "payment_recipient", name = "Alex")
            onNodeWithTag("repayment_amount").performTextReplacement("12.50")

            onNodeWithTag("pay_iban").performScrollTo().performClick()

            onNodeWithTag("pay_iban").assertTextContains("€12.50", substring = true)
            assertEquals("PT50000201231234567890154", clipboard.getText()?.text)
        }

    private fun SkikoComposeUiTest.startApp() {
        setContent {
            CompositionLocalProvider(LocalClipboardManager provides clipboard) { LoomDemoApp() }
        }
        awaitLoadedDestination("home_content")
    }

    private fun SkikoComposeUiTest.pick(row: String, name: String) {
        onNodeWithTag(row).performScrollTo().performClick()
        onNode(hasText(name) and hasAnyAncestor(hasTestTag("member_menu"))).performClick()
    }
}
