package com.eyther.lumbridge.features.notes.data.fixtures

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.notes.domain.datasource.HouseNotesDataSource
import com.eyther.lumbridge.features.notes.domain.model.HouseNoteDomain
import kotlinx.coroutines.flow.flowOf

class HouseNotesFixture(private val notes: List<HouseNoteDomain>) : HouseNotesDataSource {
    var result: AppResult<Unit> = AppResult.Success(Unit)

    override fun stream() = flowOf(AppResult.Success(notes))

    override suspend fun save(note: HouseNoteDomain) = result

    override suspend fun delete(note: HouseNoteDomain) = result
}
