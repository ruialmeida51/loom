package com.eyther.lumbridge.games.nestguard.domain.usecase

import com.eyther.lumbridge.games.common.domain.model.GameDomain
import com.eyther.lumbridge.games.common.domain.usecase.KeepBestUseCase
import com.eyther.lumbridge.games.nestguard.domain.datasource.NestSaveDataSource
import com.eyther.lumbridge.games.nestguard.domain.model.NestProgressDomain

/** The best at home is the most waves held in one go on the stairs. Levels do not count for it. */
class SaveNestUseCase(
    private val nestSaveDataSource: NestSaveDataSource,
    private val keepBestUseCase: KeepBestUseCase,
) {
    suspend operator fun invoke(progress: NestProgressDomain) {
        nestSaveDataSource.save(progress)
        keepBestUseCase(game = GameDomain.NEST_GUARD, best = progress.bestWaves)
    }
}
