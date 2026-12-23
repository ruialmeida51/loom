package com.eyther.lumbridge.games.tidyup.domain.usecase

import com.eyther.lumbridge.games.common.domain.model.GameDomain
import com.eyther.lumbridge.games.common.domain.usecase.KeepBestUseCase
import com.eyther.lumbridge.games.tidyup.domain.datasource.TidySaveDataSource
import com.eyther.lumbridge.games.tidyup.domain.model.TidyProgressDomain

class SaveTidyUseCase(
    private val tidySaveDataSource: TidySaveDataSource,
    private val keepBestUseCase: KeepBestUseCase,
) {
    suspend operator fun invoke(progress: TidyProgressDomain) {
        tidySaveDataSource.save(progress)
        keepBestUseCase(game = GameDomain.TIDY_UP, best = progress.thingsPutRight)
    }
}
