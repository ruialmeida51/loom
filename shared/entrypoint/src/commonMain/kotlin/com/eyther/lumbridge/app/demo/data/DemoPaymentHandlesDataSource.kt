package com.eyther.lumbridge.app.demo.data

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.domain.wrapper.safeCall
import com.eyther.lumbridge.features.account.domain.datasource.PaymentHandlesDataSource
import com.eyther.lumbridge.features.account.domain.model.PaymentHandlesDomain
import com.eyther.lumbridge.features.account.domain.model.PaymentOptionDomain
import com.eyther.lumbridge.features.account.domain.model.PaymentOptionKindDomain
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

/**
 * Payment details for the preview: Alex can be paid with MB Way, Revolut, PayPal and the published
 * example of a Portuguese IBAN.
 */
class DemoPaymentHandlesDataSource : PaymentHandlesDataSource {
    private val handles = MutableStateFlow(
        mapOf(
            DemoHouseholdStore.ALEX to
                PaymentHandlesDomain(
                    userId = DemoHouseholdStore.ALEX,
                    options = listOf(
                        PaymentOptionDomain(
                            id = "alex-mbway",
                            kind = PaymentOptionKindDomain.MB_WAY,
                            value = "+351912345678",
                        ),
                        PaymentOptionDomain(
                            id = "alex-iban",
                            kind = PaymentOptionKindDomain.IBAN,
                            value = "PT50000201231234567890154",
                            name = "Joint account",
                        ),
                        PaymentOptionDomain(
                            id = "alex-revolut",
                            kind = PaymentOptionKindDomain.REVOLUT,
                            value = "alexsample",
                        ),
                        PaymentOptionDomain(
                            id = "alex-paypal",
                            kind = PaymentOptionKindDomain.PAYPAL,
                            value = "AlexSample",
                        ),
                    ),
                ),
        ),
    )

    override suspend fun get(userIds: Collection<String>): AppResult<List<PaymentHandlesDomain>> =
        safeCall { userIds.mapNotNull { handles.value[it] } }

    override suspend fun save(handles: PaymentHandlesDomain) = safeCall {
        val saved = handles.copy(userId = DemoHouseholdStore.USER)
        this.handles.update { current ->
            if (saved.isEmpty) current - saved.userId else current + (saved.userId to saved)
        }
        saved
    }
}
