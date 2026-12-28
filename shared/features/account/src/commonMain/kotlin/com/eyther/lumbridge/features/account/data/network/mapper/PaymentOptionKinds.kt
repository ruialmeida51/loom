package com.eyther.lumbridge.features.account.data.network.mapper

import com.eyther.lumbridge.features.account.domain.model.PaymentOptionKindDomain

// What the server calls each kind.
internal val WireKinds: Map<PaymentOptionKindDomain, String> = mapOf(
    PaymentOptionKindDomain.MB_WAY to "mbway",
    PaymentOptionKindDomain.IBAN to "iban",
    PaymentOptionKindDomain.REVOLUT to "revolut",
    PaymentOptionKindDomain.PAYPAL to "paypal",
    PaymentOptionKindDomain.OTHER to "other",
)
