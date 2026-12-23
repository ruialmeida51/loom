package com.eyther.lumbridge.features.notes.presentation

import com.eyther.lumbridge.features.notes.domain.model.HouseNoteDomain
import com.eyther.lumbridge.features.notes.domain.model.HouseNoteKindDomain
import com.eyther.lumbridge.features.notes.presentation.mapper.inCardRows
import com.eyther.lumbridge.features.notes.presentation.mapper.phoneLink
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.flow.map

class NotesCardRowsTest {
    @Test
    fun wifiAndLongNotesTakeALineAndShortOnesPairUp() {
        val rows = listOf(
            note(id = "key"),
            note(id = "long", body = "a".repeat(61)),
            note(id = "plumber", kind = HouseNoteKindDomain.CONTACT),
            note(id = "wifi", kind = HouseNoteKindDomain.WIFI),
            note(id = "bins", kind = HouseNoteKindDomain.BINS),
        )
            .inCardRows()

        assertEquals(
            listOf(listOf("wifi"), listOf("key", "plumber"), listOf("bins"), listOf("long")),
            rows.map { row -> row.map { it.id } },
        )
    }

    @Test
    fun aPhoneLinkKeepsOnlyWhatADiallerReads() {
        assertEquals("tel:+351912000000", phoneLink(phone = "+351 912-000 000"))
    }

    private fun note(
        id: String,
        kind: HouseNoteKindDomain = HouseNoteKindDomain.KEY,
        body: String = "",
    ) = HouseNoteDomain(id = id, kind = kind, title = id, body = body)
}
