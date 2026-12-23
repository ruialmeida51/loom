package com.eyther.lumbridge.games.catrunner.domain.usecase

import com.eyther.lumbridge.games.catrunner.domain.datasource.CatSaveDataSource
import com.eyther.lumbridge.games.catrunner.domain.model.CatProgressDomain

class GetCatSaveUseCase(private val catSaveDataSource: CatSaveDataSource) {
    suspend operator fun invoke(): CatProgressDomain =
        catSaveDataSource.getSave() ?: CatProgressDomain()
}
