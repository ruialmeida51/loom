package com.eyther.lumbridge.features.notes.domain.datasource

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.notes.domain.model.HouseActivityDomain
import kotlinx.coroutines.flow.Flow

interface HouseActivityDataSource {
    fun stream(): Flow<AppResult<List<HouseActivityDomain>>>
}
