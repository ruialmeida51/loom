package com.eyther.lumbridge.games.tidyup.domain.usecase

import com.eyther.lumbridge.games.tidyup.domain.datasource.TidySaveDataSource
import com.eyther.lumbridge.games.tidyup.domain.model.TidyProgressDomain

class GetTidySaveUseCase(private val tidySaveDataSource: TidySaveDataSource) {
    suspend operator fun invoke(): TidyProgressDomain =
        tidySaveDataSource.getSave() ?: TidyProgressDomain()
}
