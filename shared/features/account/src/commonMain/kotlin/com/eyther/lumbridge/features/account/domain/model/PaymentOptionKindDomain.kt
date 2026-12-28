package com.eyther.lumbridge.features.account.domain.model

/** Where the money can go. [OTHER] is whatever the person writes. */
enum class PaymentOptionKindDomain {
    MB_WAY,
    IBAN,
    REVOLUT,
    PAYPAL,
    OTHER,
}
