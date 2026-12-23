package com.eyther.lumbridge.games.upstairs.domain.usecase

import com.eyther.lumbridge.games.upstairs.domain.datasource.StairsSaveDataSource
import com.eyther.lumbridge.games.upstairs.domain.model.StairsSaveDomain

class GetStairsSaveUseCase(private val stairsSaveDataSource: StairsSaveDataSource) {
    suspend operator fun invoke(): StairsSaveDomain =
        stairsSaveDataSource.getSave() ?: StairsSaveDomain()
}
