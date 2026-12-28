package com.eyther.lumbridge.features.expenses.presentation

import com.eyther.lumbridge.features.account.domain.model.PaymentHandlesDomain
import com.eyther.lumbridge.features.account.domain.model.PaymentOptionDomain
import com.eyther.lumbridge.features.account.domain.model.PaymentOptionKindDomain
import com.eyther.lumbridge.features.expenses.data.fixtures.PaymentWorkflowFixture
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.PaymentFormState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.collections.immutable.toImmutableList

class PayOptionsTest {
    private val fixture = PaymentWorkflowFixture()
    private val alex =
        PaymentHandlesDomain(
            userId = "alex",
            options =
                listOf(
                    PaymentOptionDomain(
                        id = "phone",
                        kind = PaymentOptionKindDomain.MB_WAY,
                        value = "+351912345678",
                    ),
                    PaymentOptionDomain(
                        id = "paypal",
                        kind = PaymentOptionKindDomain.PAYPAL,
                        value = "AlexS",
                    ),
                ),
        )
    private val state =
        PaymentFormState(
            userId = "you",
            account = fixture.references.account,
            members = fixture.references.members.toImmutableList(),
            from = "you",
            to = "alex",
            amount = "12,5",
            loading = false,
            paymentHandles = mapOf("alex" to alex),
        )

    @Test
    fun theRecipientsDetailsOfferWaysToPayWithTheAmountFilledIn() {
        val options = requireNotNull(state.payOptions)
        assertEquals("Alex", options.recipientName)
        assertEquals("12.50", options.amount)
        assertEquals("https://paypal.me/AlexS/12.50EUR", options.link(options.others.single()))
        assertEquals("+351912345678", options.favourite?.value)
    }

    @Test
    fun waysToPayOnlyShowWhenYouArePayingSomeoneWhoSharesThem() {
        assertNull(state.copy(from = "alex", to = "you").payOptions)
        assertNull(state.copy(paymentHandles = emptyMap()).payOptions)
        val withoutAmount = requireNotNull(state.copy(amount = "").payOptions)
        assertEquals("https://paypal.me/AlexS", withoutAmount.link(withoutAmount.others.single()))
    }
}
