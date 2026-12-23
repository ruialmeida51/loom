package com.eyther.lumbridge.games.sockmatch.domain.usecase

import com.eyther.lumbridge.games.sockmatch.domain.datasource.SockSaveDataSource
import com.eyther.lumbridge.games.sockmatch.domain.model.SockProgressDomain

class SaveSocksUseCase(private val sockSaveDataSource: SockSaveDataSource) {
    suspend operator fun invoke(progress: SockProgressDomain) = sockSaveDataSource.save(progress)
}
