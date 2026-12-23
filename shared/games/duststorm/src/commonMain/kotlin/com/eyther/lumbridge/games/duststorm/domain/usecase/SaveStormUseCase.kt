package com.eyther.lumbridge.games.duststorm.domain.usecase

import com.eyther.lumbridge.games.common.domain.model.GameDomain
import com.eyther.lumbridge.games.common.domain.usecase.KeepBestUseCase
import com.eyther.lumbridge.games.duststorm.domain.datasource.StormSaveDataSource
import com.eyther.lumbridge.games.duststorm.domain.model.StormSaveDomain

class SaveStormUseCase(
    private val stormSaveDataSource: StormSaveDataSource,
    private val keepBestUseCase: KeepBestUseCase,
) {
    suspend operator fun invoke(save: StormSaveDomain) {
        stormSaveDataSource.save(save)
        keepBestUseCase(game = GameDomain.DUST_STORM, best = save.longest.toInt())
    }
}
