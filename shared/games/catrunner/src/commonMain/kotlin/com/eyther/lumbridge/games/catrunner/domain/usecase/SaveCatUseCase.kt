package com.eyther.lumbridge.games.catrunner.domain.usecase

import com.eyther.lumbridge.games.catrunner.domain.datasource.CatSaveDataSource
import com.eyther.lumbridge.games.catrunner.domain.model.CatProgressDomain

class SaveCatUseCase(private val catSaveDataSource: CatSaveDataSource) {
    suspend operator fun invoke(progress: CatProgressDomain) = catSaveDataSource.save(progress)
}
