package com.eyther.lumbridge.games.duststorm.domain.usecase

import com.eyther.lumbridge.games.duststorm.domain.datasource.StormSaveDataSource
import com.eyther.lumbridge.games.duststorm.domain.model.StormSaveDomain

class GetStormSaveUseCase(
    private val stormSaveDataSource: StormSaveDataSource,
) {
    suspend operator fun invoke(): StormSaveDomain =
        stormSaveDataSource.getSave() ?: StormSaveDomain()
}
