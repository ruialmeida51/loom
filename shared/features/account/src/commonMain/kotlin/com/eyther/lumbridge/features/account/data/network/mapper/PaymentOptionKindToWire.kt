package com.eyther.lumbridge.features.account.data.network.mapper

import com.eyther.lumbridge.features.account.domain.model.PaymentOptionKindDomain

/** What the server calls it. */
internal fun PaymentOptionKindDomain.toWire(): String =
    when (this) {
        PaymentOptionKindDomain.MB_WAY -> "mbway"
        PaymentOptionKindDomain.IBAN -> "iban"
        PaymentOptionKindDomain.REVOLUT -> "revolut"
        PaymentOptionKindDomain.PAYPAL -> "paypal"
        PaymentOptionKindDomain.OTHER -> "other"
    }
