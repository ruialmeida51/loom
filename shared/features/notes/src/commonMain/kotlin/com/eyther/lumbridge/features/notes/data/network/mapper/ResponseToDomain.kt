package com.eyther.lumbridge.features.notes.data.network.mapper

import com.eyther.lumbridge.features.expenses.domain.model.MoneyDomain
import com.eyther.lumbridge.features.notes.data.network.model.response.HouseActivityResponse
import com.eyther.lumbridge.features.notes.data.network.model.response.HouseNoteResponse
import com.eyther.lumbridge.features.notes.domain.model.HouseActivityDomain
import com.eyther.lumbridge.features.notes.domain.model.HouseActivityKindDomain
import com.eyther.lumbridge.features.notes.domain.model.HouseNoteDomain
import com.eyther.lumbridge.features.notes.domain.model.HouseNoteKindDomain
import kotlin.time.Instant

internal fun HouseNoteResponse.toDomain(): HouseNoteDomain =
    HouseNoteDomain(
        id = id,
        kind = when (kind) {
            "wifi" -> HouseNoteKindDomain.WIFI
            "contact" -> HouseNoteKindDomain.CONTACT
            "key" -> HouseNoteKindDomain.KEY
            "bins" -> HouseNoteKindDomain.BINS
            else -> HouseNoteKindDomain.OTHER
        },
        title = title,
        body = body,
        value = value,
        version = version,
    )

/** Null for a kind this version of the app has no words for. */
internal fun HouseActivityResponse.toDomainOrNull(): HouseActivityDomain? {
    val activityKind = when (kind) {
        "expense" -> HouseActivityKindDomain.EXPENSE
        "payment" -> HouseActivityKindDomain.PAYMENT
        "chore" -> HouseActivityKindDomain.CHORE
        "shopping" -> HouseActivityKindDomain.SHOPPING
        "savings" -> HouseActivityKindDomain.SAVINGS
        "joined" -> HouseActivityKindDomain.JOINED
        else -> return null
    }
    return HouseActivityDomain(
        kind = activityKind,
        actorId = actorId,
        targetId = targetId,
        subject = subject,
        amount = amountMinor?.let { minor ->
            currency?.let { MoneyDomain(minorUnits = minor, currency = it) }
        },
        count = count,
        happenedAt = Instant.parse(happenedAt),
    )
}
