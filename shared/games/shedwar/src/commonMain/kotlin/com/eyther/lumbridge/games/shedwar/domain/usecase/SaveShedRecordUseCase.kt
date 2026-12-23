package com.eyther.lumbridge.games.shedwar.domain.usecase

import com.eyther.lumbridge.games.shedwar.domain.datasource.ShedSaveDataSource
import com.eyther.lumbridge.games.shedwar.domain.model.ShedRecordDomain

class SaveShedRecordUseCase(private val shedSaveDataSource: ShedSaveDataSource) {
    suspend operator fun invoke(record: ShedRecordDomain) = shedSaveDataSource.save(record)
}
