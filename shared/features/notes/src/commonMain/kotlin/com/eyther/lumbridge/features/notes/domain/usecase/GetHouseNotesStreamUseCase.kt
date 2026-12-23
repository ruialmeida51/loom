package com.eyther.lumbridge.features.notes.domain.usecase

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.notes.domain.datasource.HouseNotesDataSource
import com.eyther.lumbridge.features.notes.domain.model.HouseNoteDomain
import kotlinx.coroutines.flow.Flow

class GetHouseNotesStreamUseCase(private val houseNotesDataSource: HouseNotesDataSource) {
    operator fun invoke(): Flow<AppResult<List<HouseNoteDomain>>> = houseNotesDataSource.stream()
}
