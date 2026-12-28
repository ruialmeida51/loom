package com.eyther.lumbridge.app

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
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
import com.eyther.lumbridge.core.presentation.theme.LoomTheme
import com.eyther.lumbridge.core.presentation.theme.ThemeMode
import com.eyther.lumbridge.features.account.domain.model.PaymentHandlesDomain
import com.eyther.lumbridge.features.account.domain.model.PaymentOptionDomain
import com.eyther.lumbridge.features.account.domain.model.PaymentOptionKindDomain
import com.eyther.lumbridge.features.expenses.presentation.components.PayWithSection
import com.eyther.lumbridge.features.expenses.presentation.model.PayOptionsUi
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

            onNodeWithTag("pay_alex-iban")
                .performScrollTo()
                .assertTextContains("PT50 0002 0123 1234 5678 9015 4", substring = true)
                .performClick()

            onNodeWithTag("pay_alex-iban").assertTextContains("IBAN copied")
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

            onNodeWithTag("pay_alex-iban").performScrollTo().performClick()

            onNodeWithTag("pay_alex-iban").assertTextContains("€12.50", substring = true)
            assertEquals("PT50000201231234567890154", clipboard.getText()?.text)
        }

    @Test
    fun changingWhoGetsTheMoneyForgetsTheIbanCopiedBefore() =
        runSkikoComposeUiTest(size = Size(440f, 900f)) {
            var options by mutableStateOf(payOptions(name = "Alex", iban = "PT50000201231234567890154"))
            setContent {
                CompositionLocalProvider(LocalClipboardManager provides clipboard) {
                    LoomTheme(mode = ThemeMode.LIGHT) { PayWithSection(options = options) }
                }
            }
            onNodeWithTag("pay_iban").performClick()
            onNodeWithTag("pay_iban").assertTextContains("€12.50", substring = true)

            options = payOptions(name = "Sam", iban = "DE89370400440532013000")

            onNodeWithTag("pay_iban").assertTextContains("DE89 3704 0044 0532 0130 00").performClick()
            assertEquals("DE89370400440532013000", clipboard.getText()?.text)
        }

    private fun payOptions(name: String, iban: String) =
        PayOptionsUi(
            recipientName = name,
            handles = PaymentHandlesDomain(
                userId = name,
                options = listOf(
                    PaymentOptionDomain(id = "iban", kind = PaymentOptionKindDomain.IBAN, value = iban),
                ),
            ),
            amount = "12.50",
            currency = "EUR",
        )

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
