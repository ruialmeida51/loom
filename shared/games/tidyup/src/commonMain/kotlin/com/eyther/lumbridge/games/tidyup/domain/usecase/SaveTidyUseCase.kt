package com.eyther.lumbridge.games.tidyup.domain.usecase

import com.eyther.lumbridge.games.tidyup.domain.datasource.TidySaveDataSource
import com.eyther.lumbridge.games.tidyup.domain.model.TidyProgressDomain

class SaveTidyUseCase(private val tidySaveDataSource: TidySaveDataSource) {
    suspend operator fun invoke(progress: TidyProgressDomain) = tidySaveDataSource.save(progress)
}
