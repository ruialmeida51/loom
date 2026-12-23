package com.eyther.lumbridge.games.nestguard.domain.usecase

import com.eyther.lumbridge.games.nestguard.domain.datasource.NestSaveDataSource
import com.eyther.lumbridge.games.nestguard.domain.model.NestProgressDomain
import com.eyther.lumbridge.games.nestguard.domain.model.NestSaveDomain
import kotlin.time.Clock

class GetNestSaveUseCase(private val nestSaveDataSource: NestSaveDataSource) {
    suspend operator fun invoke(): NestSaveDomain =
        nestSaveDataSource.getSave() ?: NestSaveDomain(
            progress = NestProgressDomain(),
            earnedUntil = Clock.System.now(),
        )
}
