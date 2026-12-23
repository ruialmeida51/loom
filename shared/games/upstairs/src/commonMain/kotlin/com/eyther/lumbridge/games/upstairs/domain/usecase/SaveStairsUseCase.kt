package com.eyther.lumbridge.games.upstairs.domain.usecase

import com.eyther.lumbridge.games.common.domain.model.GameDomain
import com.eyther.lumbridge.games.common.domain.usecase.KeepBestUseCase
import com.eyther.lumbridge.games.upstairs.domain.datasource.StairsSaveDataSource
import com.eyther.lumbridge.games.upstairs.domain.model.StairsSaveDomain

class SaveStairsUseCase(
    private val stairsSaveDataSource: StairsSaveDataSource,
    private val keepBestUseCase: KeepBestUseCase,
) {
    suspend operator fun invoke(save: StairsSaveDomain) {
        stairsSaveDataSource.save(save)
        keepBestUseCase(game = GameDomain.UP_THE_STAIRS, best = save.record.best)
    }
}
