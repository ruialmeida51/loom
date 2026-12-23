package com.eyther.lumbridge.features.notes.domain.datasource

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.notes.domain.model.HouseNoteDomain
import kotlinx.coroutines.flow.Flow

interface HouseNotesDataSource {
    fun stream(): Flow<AppResult<List<HouseNoteDomain>>>

    suspend fun save(note: HouseNoteDomain): AppResult<Unit>

    suspend fun delete(note: HouseNoteDomain): AppResult<Unit>
}
