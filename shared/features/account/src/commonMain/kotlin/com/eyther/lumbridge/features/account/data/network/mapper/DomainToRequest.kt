package com.eyther.lumbridge.features.account.data.network.mapper

import com.eyther.lumbridge.features.account.data.network.model.request.PaymentOptionRequest
import com.eyther.lumbridge.features.account.domain.model.PaymentOptionDomain

internal fun PaymentOptionDomain.toRequest(): PaymentOptionRequest =
    PaymentOptionRequest(id = id, kind = kind.toWire(), value = value, name = name)
