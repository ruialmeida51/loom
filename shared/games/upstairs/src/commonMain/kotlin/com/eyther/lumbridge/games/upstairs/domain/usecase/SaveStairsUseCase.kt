package com.eyther.lumbridge.games.upstairs.domain.usecase

import com.eyther.lumbridge.games.upstairs.domain.datasource.StairsSaveDataSource
import com.eyther.lumbridge.games.upstairs.domain.model.StairsSaveDomain

class SaveStairsUseCase(private val stairsSaveDataSource: StairsSaveDataSource) {
    suspend operator fun invoke(save: StairsSaveDomain) = stairsSaveDataSource.save(save)
}
