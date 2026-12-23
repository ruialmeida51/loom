package com.eyther.lumbridge.games.duststorm.domain.usecase

import com.eyther.lumbridge.games.duststorm.domain.datasource.StormSaveDataSource
import com.eyther.lumbridge.games.duststorm.domain.model.StormSaveDomain

class SaveStormUseCase(
    private val stormSaveDataSource: StormSaveDataSource,
) {
    suspend operator fun invoke(save: StormSaveDomain) = stormSaveDataSource.save(save)
}
