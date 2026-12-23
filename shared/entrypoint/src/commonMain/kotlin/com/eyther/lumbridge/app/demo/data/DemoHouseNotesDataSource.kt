package com.eyther.lumbridge.app.demo.data

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.domain.wrapper.safeCall
import com.eyther.lumbridge.features.notes.domain.datasource.HouseNotesDataSource
import com.eyther.lumbridge.features.notes.domain.model.HouseNoteDomain
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class DemoHouseNotesDataSource(private val store: DemoHouseholdStore) : HouseNotesDataSource {
    override fun stream() = store.houseNotes.map { AppResult.Success(it) }

    override suspend fun save(note: HouseNoteDomain) = safeCall {
        val saved = note.copy(version = note.version + 1)
        store.houseNotes.update { notes -> notes.replacing(item = saved) { it.id == note.id } }
    }

    override suspend fun delete(note: HouseNoteDomain) = safeCall {
        store.houseNotes.update { notes -> notes.filterNot { it.id == note.id } }
    }
}
