package com.eyther.lumbridge.features.notes.domain.usecase

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.notes.domain.datasource.HouseActivityDataSource
import com.eyther.lumbridge.features.notes.domain.model.HouseActivityDomain
import kotlinx.coroutines.flow.Flow

class GetHouseActivityStreamUseCase(private val houseActivityDataSource: HouseActivityDataSource) {
    operator fun invoke(): Flow<AppResult<List<HouseActivityDomain>>> =
        houseActivityDataSource.stream()
}
