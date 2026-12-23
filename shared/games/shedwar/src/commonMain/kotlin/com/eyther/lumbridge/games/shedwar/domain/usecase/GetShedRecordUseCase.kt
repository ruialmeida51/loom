package com.eyther.lumbridge.games.shedwar.domain.usecase

import com.eyther.lumbridge.games.shedwar.domain.datasource.ShedSaveDataSource
import com.eyther.lumbridge.games.shedwar.domain.model.ShedRecordDomain

class GetShedRecordUseCase(private val shedSaveDataSource: ShedSaveDataSource) {
    suspend operator fun invoke(): ShedRecordDomain =
        shedSaveDataSource.load() ?: ShedRecordDomain()
}
