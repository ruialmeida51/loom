package com.eyther.lumbridge.games.shedwar.domain.usecase

import com.eyther.lumbridge.games.common.domain.model.GameDomain
import com.eyther.lumbridge.games.common.domain.usecase.KeepBestUseCase
import com.eyther.lumbridge.games.shedwar.domain.datasource.ShedSaveDataSource
import com.eyther.lumbridge.games.shedwar.domain.model.ShedRecordDomain

class SaveShedRecordUseCase(
    private val shedSaveDataSource: ShedSaveDataSource,
    private val keepBestUseCase: KeepBestUseCase,
) {
    suspend operator fun invoke(record: ShedRecordDomain) {
        shedSaveDataSource.save(record)
        keepBestUseCase(game = GameDomain.WAR_OF_THE_SHEDS, best = record.bestStreet)
    }
}
