package com.eyther.lumbridge.features.notes.domain.model

import com.eyther.lumbridge.core.domain.errors.requireDomain
import com.eyther.lumbridge.features.notes.domain.errors.NotesError

/**
 * Something the home looks up now and then.
 *
 * @param value What the note is copied or called for: the Wi-Fi password or a phone number.
 * @param version 0 until the server has it.
 */
data class HouseNoteDomain(
    val id: String,
    val kind: HouseNoteKindDomain,
    val title: String,
    val body: String = "",
    val value: String = "",
    val version: Long = 0,
) {
    val isNew: Boolean = version == 0L

    fun validated(): HouseNoteDomain {
        requireDomain(title.isNotBlank()) { NotesError.NameMissing() }
        return copy(title = title.trim(), body = body.trim(), value = value.trim())
    }

    companion object {
        const val MAX_TITLE_LENGTH = 80
        const val MAX_BODY_LENGTH = 1000
        const val MAX_VALUE_LENGTH = 120
    }
}
