package com.eyther.lumbridge.games.nestguard.domain.usecase

import com.eyther.lumbridge.games.common.domain.model.GameDomain
import com.eyther.lumbridge.games.common.domain.usecase.KeepBestUseCase
import com.eyther.lumbridge.games.nestguard.domain.datasource.NestSaveDataSource
import com.eyther.lumbridge.games.nestguard.domain.model.NestSaveDomain

class SaveNestUseCase(
    private val nestSaveDataSource: NestSaveDataSource,
    private val keepBestUseCase: KeepBestUseCase,
) {
    suspend operator fun invoke(save: NestSaveDomain) {
        nestSaveDataSource.save(save)
        keepBestUseCase(game = GameDomain.NEST_GUARD, best = save.progress.wavesHeld)
    }
}
