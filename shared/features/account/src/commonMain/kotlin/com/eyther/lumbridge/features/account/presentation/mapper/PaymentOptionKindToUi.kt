package com.eyther.lumbridge.features.account.presentation.mapper

import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.features.account.domain.model.PaymentOptionKindDomain
import com.eyther.lumbridge.features.account.generated.resources.Res
import com.eyther.lumbridge.features.account.generated.resources.payment_kind_iban
import com.eyther.lumbridge.features.account.generated.resources.payment_kind_mbway
import com.eyther.lumbridge.features.account.generated.resources.payment_kind_other
import com.eyther.lumbridge.features.account.generated.resources.payment_kind_paypal
import com.eyther.lumbridge.features.account.generated.resources.payment_kind_revolut
import org.jetbrains.compose.resources.StringResource

fun PaymentOptionKindDomain.label(): StringResource =
    when (this) {
        PaymentOptionKindDomain.MB_WAY -> Res.string.payment_kind_mbway
        PaymentOptionKindDomain.IBAN -> Res.string.payment_kind_iban
        PaymentOptionKindDomain.REVOLUT -> Res.string.payment_kind_revolut
        PaymentOptionKindDomain.PAYPAL -> Res.string.payment_kind_paypal
        PaymentOptionKindDomain.OTHER -> Res.string.payment_kind_other
    }

fun PaymentOptionKindDomain.glyph(): Glyph =
    when (this) {
        PaymentOptionKindDomain.MB_WAY -> Glyph.PHONE
        PaymentOptionKindDomain.IBAN -> Glyph.MONEY
        PaymentOptionKindDomain.REVOLUT,
        PaymentOptionKindDomain.PAYPAL,
        -> Glyph.GLOBE
        PaymentOptionKindDomain.OTHER -> Glyph.DOCUMENT
    }
