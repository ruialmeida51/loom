package com.eyther.lumbridge.games.catrunner.domain.usecase

import com.eyther.lumbridge.games.catrunner.domain.datasource.CatSaveDataSource
import com.eyther.lumbridge.games.catrunner.domain.model.CatProgressDomain
import com.eyther.lumbridge.games.common.domain.model.GameDomain
import com.eyther.lumbridge.games.common.domain.usecase.KeepBestUseCase

class SaveCatUseCase(
    private val catSaveDataSource: CatSaveDataSource,
    private val keepBestUseCase: KeepBestUseCase,
) {
    suspend operator fun invoke(progress: CatProgressDomain) {
        catSaveDataSource.save(progress)
        keepBestUseCase(game = GameDomain.CAT_RUNNER, best = progress.finished)
    }
}
