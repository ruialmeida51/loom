package com.eyther.lumbridge.features.notes.presentation.mapper

import com.eyther.lumbridge.features.notes.domain.model.HouseNoteDomain
import com.eyther.lumbridge.features.notes.domain.model.HouseNoteKindDomain
import kotlinx.coroutines.flow.map

// A note longer than this takes the whole width instead of sharing a line with another.
private const val SHORT_NOTE_LENGTH = 60

/** Wi-Fi and long notes get a line of their own; short ones share it two by two. */
internal fun List<HouseNoteDomain>.inCardRows(): List<List<HouseNoteDomain>> {
    val (wide, short) = partition { note ->
        note.kind == HouseNoteKindDomain.WIFI || note.body.length > SHORT_NOTE_LENGTH
    }
    val (wifi, long) = wide.partition { it.kind == HouseNoteKindDomain.WIFI }
    return wifi.map(::listOf) + short.chunked(2) + long.map(::listOf)
}
