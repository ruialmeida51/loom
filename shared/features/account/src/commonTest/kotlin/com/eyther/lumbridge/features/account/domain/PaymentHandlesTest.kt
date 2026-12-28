package com.eyther.lumbridge.features.account.domain

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.account.data.fixtures.FakePaymentHandlesDataSource
import com.eyther.lumbridge.features.account.domain.errors.AccountError
import com.eyther.lumbridge.features.account.domain.model.PaymentHandlesDomain
import com.eyther.lumbridge.features.account.domain.model.PaymentOptionDomain
import com.eyther.lumbridge.features.account.domain.model.PaymentOptionKindDomain
import com.eyther.lumbridge.features.account.domain.usecase.SavePaymentHandlesUseCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest

class PaymentHandlesTest {
    @Test
    fun whatPeopleTypeOrPasteIsCleanedUp() {
        assertEquals("+351912345678", clean(PaymentOptionKindDomain.MB_WAY, "912 345-678"))
        assertEquals("+447700900123", clean(PaymentOptionKindDomain.MB_WAY, "0044 7700 900123"))
        assertEquals("alex.s", clean(PaymentOptionKindDomain.REVOLUT, " https://revolut.me/@Alex.S/ "))
        assertEquals("AlexS", clean(PaymentOptionKindDomain.PAYPAL, "paypal.me/AlexS/10EUR"))
        assertEquals("Cash, please", clean(PaymentOptionKindDomain.OTHER, " Cash, please "))
        assertNull(option(PaymentOptionKindDomain.OTHER, "Cash", name = "  ").normalized().name)
        assertEquals(
            "Joint account",
            option(PaymentOptionKindDomain.OTHER, "Cash", name = " Joint account ").normalized().name,
        )
    }

    @Test
    fun anIbanIsReadHoweverItIsPasted() {
        val portuguese = option(PaymentOptionKindDomain.IBAN, " pt50 0002-0123 1234\u00A05678 9015 4 ").normalized()
        assertEquals("PT50000201231234567890154", portuguese.value)
        assertTrue(portuguese.isValid())
        assertEquals("PT50 0002 0123 1234 5678 9015 4", portuguese.formatted())
        assertEquals(
            "PT50000201231234567890154",
            clean(PaymentOptionKindDomain.IBAN, "IBAN: PT50 0002 0123 1234 5678 9015 4"),
        )
        assertTrue(option(PaymentOptionKindDomain.IBAN, "GB29NWBK60161331926819").isValid())
        assertTrue(option(PaymentOptionKindDomain.IBAN, "DE89370400440532013000").isValid())
    }

    @Test
    fun aMistypedIbanIsRefused() {
        val wrongCheckDigits = "PT51000201231234567890154"
        val swappedDigits = "PT50000201231234567890145"
        val cutShort = "PT5000020123"
        val withoutCountry = "000201231234567890154"

        listOf(wrongCheckDigits, swappedDigits, cutShort, withoutCountry, "").forEach { iban ->
            assertFalse(option(PaymentOptionKindDomain.IBAN, iban).isValid(), iban)
        }
    }

    @Test
    fun theyAreShownTheWayTheyAreReadAloud() {
        assertEquals("+351 912 345 678", option(PaymentOptionKindDomain.MB_WAY, "+351912345678").formatted())
        assertEquals("+447700900123", option(PaymentOptionKindDomain.MB_WAY, "+447700900123").formatted())
        assertEquals("@alex.s", option(PaymentOptionKindDomain.REVOLUT, "alex.s").formatted())
    }

    @Test
    fun linksCarryTheAmountWherePossible() {
        val paypal = option(PaymentOptionKindDomain.PAYPAL, "AlexS")
        assertEquals("https://paypal.me/AlexS/12.50EUR", paypal.link(amount = "12.50", currency = "EUR"))
        assertEquals("https://paypal.me/AlexS", paypal.link(amount = null, currency = "EUR"))
        assertEquals("https://paypal.me/AlexS", paypal.page())
        assertEquals(
            "https://revolut.me/alex.s",
            option(PaymentOptionKindDomain.REVOLUT, "alex.s").link(amount = "1.00", currency = "EUR"),
        )
        assertNull(option(PaymentOptionKindDomain.OTHER, "Cash").link(amount = "1.00", currency = "EUR"))
    }

    @Test
    fun malformedDetailsNeverReachTheServer() = runTest {
        val source = FakePaymentHandlesDataSource(stored = null)
        val save = SavePaymentHandlesUseCase(source)
        suspend fun errorOf(option: PaymentOptionDomain) =
            assertIs<AppResult.Failure>(save(PaymentHandlesDomain("you", listOf(option)))).error

        assertIs<AccountError.InvalidPhone>(errorOf(option(PaymentOptionKindDomain.MB_WAY, "12345")))
        assertIs<AccountError.InvalidPaymentHandle>(errorOf(option(PaymentOptionKindDomain.REVOLUT, "has space")))
        assertIs<AccountError.InvalidIban>(
            errorOf(option(PaymentOptionKindDomain.IBAN, "PT51000201231234567890154")),
        )
        assertIs<AccountError.InvalidPaymentHandle>(errorOf(option(PaymentOptionKindDomain.OTHER, "  ")))
        assertEquals(0, source.saveCalls)

        assertIs<AppResult.Success<PaymentHandlesDomain>>(
            save(PaymentHandlesDomain("you", listOf(option(PaymentOptionKindDomain.MB_WAY, "912345678")))),
        )
        assertEquals("+351912345678", source.stored?.options?.single()?.value)
    }

    private fun option(kind: PaymentOptionKindDomain, value: String, name: String? = null) =
        PaymentOptionDomain(id = "a", kind = kind, value = value, name = name)

    private fun clean(kind: PaymentOptionKindDomain, value: String): String {
        val clean = option(kind = kind, value = value).normalized()
        assertTrue(clean.isValid(), clean.value)
        return clean.value
    }
}
