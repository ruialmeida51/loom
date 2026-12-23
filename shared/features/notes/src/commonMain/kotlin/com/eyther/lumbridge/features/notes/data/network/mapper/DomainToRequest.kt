package com.eyther.lumbridge.features.notes.data.network.mapper

import com.eyther.lumbridge.features.notes.data.network.model.request.SaveHouseNoteRequest
import com.eyther.lumbridge.features.notes.domain.model.HouseNoteDomain
import com.eyther.lumbridge.features.notes.domain.model.HouseNoteKindDomain

internal fun HouseNoteDomain.toRequest(householdId: String): SaveHouseNoteRequest =
    SaveHouseNoteRequest(
        householdId = householdId,
        id = id,
        version = version,
        kind = when (kind) {
            HouseNoteKindDomain.WIFI -> "wifi"
            HouseNoteKindDomain.CONTACT -> "contact"
            HouseNoteKindDomain.KEY -> "key"
            HouseNoteKindDomain.BINS -> "bins"
            HouseNoteKindDomain.OTHER -> "other"
        },
        title = title,
        body = body,
        value = value,
    )
