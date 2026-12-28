package com.eyther.lumbridge.app

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import com.eyther.lumbridge.core.presentation.theme.LoomTheme
import com.eyther.lumbridge.features.account.domain.model.PaymentHandlesDomain
import com.eyther.lumbridge.features.account.domain.model.PaymentOptionDomain
import com.eyther.lumbridge.features.account.domain.model.PaymentOptionKindDomain
import com.eyther.lumbridge.features.expenses.presentation.components.PayWithSection
import com.eyther.lumbridge.features.expenses.presentation.model.PayOptionsUi
import com.eyther.lumbridge.core.presentation.theme.ThemeMode
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class PayLinksUiTest {
    @Test
    fun aPhoneThatCannotOpenALinkKeepsTheScreen() = runComposeUiTest {
        var tries = 0
        val noBrowser = object : UriHandler {
            override fun openUri(uri: String) {
                tries++
                throw IllegalArgumentException("Nothing opens $uri")
            }
        }
        val handles = PaymentHandlesDomain(
            userId = "alex",
            options = listOf(
                PaymentOptionDomain(id = "mbway", kind = PaymentOptionKindDomain.MB_WAY, value = "+351912345678"),
                PaymentOptionDomain(id = "revolut", kind = PaymentOptionKindDomain.REVOLUT, value = "alex"),
                PaymentOptionDomain(id = "paypal", kind = PaymentOptionKindDomain.PAYPAL, value = "alex"),
            ),
        )
        setContent {
            CompositionLocalProvider(LocalUriHandler provides noBrowser) {
                LoomTheme(ThemeMode.LIGHT) {
                    PayWithSection(
                        options = PayOptionsUi(
                            recipientName = "Alex",
                            handles = handles,
                            amount = "12.50",
                            currency = "EUR",
                        ),
                    )
                }
            }
        }
        val ways = listOf("pay_mbway", "pay_revolut", "pay_paypal")
        ways.forEach { way -> onNodeWithTag(way).performClick() }
        ways.forEach { way -> onNodeWithTag(way).assertIsDisplayed() }
        runOnIdle { assertEquals(ways.size, tries) }
    }

    @Test
    fun twoAccountsOfOneKindCanBeToldApart() = runComposeUiTest {
        val handles = PaymentHandlesDomain(
            userId = "alex",
            options = listOf(
                PaymentOptionDomain(id = "own", kind = PaymentOptionKindDomain.REVOLUT, value = "alex.s"),
                PaymentOptionDomain(id = "shared", kind = PaymentOptionKindDomain.REVOLUT, value = "alexandsam"),
            ),
        )
        setContent {
            LoomTheme(ThemeMode.LIGHT) {
                PayWithSection(
                    options = PayOptionsUi(
                        recipientName = "Alex",
                        handles = handles,
                        amount = "12.50",
                        currency = "EUR",
                    ),
                )
            }
        }
        onNodeWithText("@alex.s", substring = true).assertIsDisplayed()
        onNodeWithText("@alexandsam", substring = true).assertIsDisplayed()
    }
}
