package com.eyther.lumbridge.games.nestguard.domain.usecase

import com.eyther.lumbridge.games.nestguard.domain.datasource.NestSaveDataSource
import com.eyther.lumbridge.games.nestguard.domain.model.NestProgressDomain

class GetNestSaveUseCase(private val nestSaveDataSource: NestSaveDataSource) {
    suspend operator fun invoke(): NestProgressDomain =
        nestSaveDataSource.getSave() ?: NestProgressDomain()
}
