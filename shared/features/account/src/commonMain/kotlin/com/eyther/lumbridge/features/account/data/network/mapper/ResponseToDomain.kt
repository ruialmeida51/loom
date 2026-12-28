package com.eyther.lumbridge.features.account.data.network.mapper

import com.eyther.lumbridge.features.account.data.network.model.response.PaymentHandlesResponse
import com.eyther.lumbridge.features.account.data.network.model.response.PaymentOptionResponse
import com.eyther.lumbridge.features.account.data.network.model.response.ProfileResponse
import com.eyther.lumbridge.features.account.domain.model.PaymentHandlesDomain
import com.eyther.lumbridge.features.account.domain.model.PaymentOptionDomain
import com.eyther.lumbridge.features.account.domain.model.PaymentOptionKindDomain
import com.eyther.lumbridge.features.account.domain.model.ProfileDomain

internal fun ProfileResponse.toDomain(): ProfileDomain =
    ProfileDomain(id = id, nickname = displayName, avatarPath = avatarPath)

internal fun PaymentHandlesResponse.toDomain(): PaymentHandlesDomain =
    PaymentHandlesDomain(
        userId = userId,
        options = options.mapNotNull { it.toDomain() },
    )

/**
 * Null for a kind that a newer app added. The next save then drops it, so a new kind needs a plan
 * for the apps that don't know it.
 */
private fun PaymentOptionResponse.toDomain(): PaymentOptionDomain? =
    PaymentOptionKindDomain.entries.firstOrNull { it.toWire() == kind }?.let { domain ->
        PaymentOptionDomain(id = id, kind = domain, value = value, name = name)
    }
