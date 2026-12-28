package com.eyther.lumbridge.features.account.data.network.mapper

import com.eyther.lumbridge.features.account.data.network.model.response.PaymentHandlesResponse
import com.eyther.lumbridge.features.account.data.network.model.response.PaymentOptionResponse
import com.eyther.lumbridge.features.account.data.network.model.response.ProfileResponse
import com.eyther.lumbridge.features.account.domain.model.PaymentHandlesDomain
import com.eyther.lumbridge.features.account.domain.model.PaymentOptionDomain
import com.eyther.lumbridge.features.account.domain.model.ProfileDomain

internal fun ProfileResponse.toDomain(): ProfileDomain =
    ProfileDomain(id = id, nickname = displayName, avatarPath = avatarPath)

internal fun PaymentHandlesResponse.toDomain(): PaymentHandlesDomain =
    PaymentHandlesDomain(
        userId = userId,
        options = options.mapNotNull { it.toDomain() },
    )

/** Null for a kind that a newer app added. */
private fun PaymentOptionResponse.toDomain(): PaymentOptionDomain? =
    WireKinds.entries.firstOrNull { (_, wire) -> wire == kind }?.let { (domain, _) ->
        PaymentOptionDomain(id = id, kind = domain, value = value, name = name)
    }
