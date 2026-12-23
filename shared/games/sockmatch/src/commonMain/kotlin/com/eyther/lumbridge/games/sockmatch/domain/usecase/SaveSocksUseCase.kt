package com.eyther.lumbridge.games.sockmatch.domain.usecase

import com.eyther.lumbridge.games.common.domain.model.GameDomain
import com.eyther.lumbridge.games.common.domain.usecase.KeepBestUseCase
import com.eyther.lumbridge.games.sockmatch.domain.datasource.SockSaveDataSource
import com.eyther.lumbridge.games.sockmatch.domain.model.SockProgressDomain

class SaveSocksUseCase(
    private val sockSaveDataSource: SockSaveDataSource,
    private val keepBestUseCase: KeepBestUseCase,
) {
    suspend operator fun invoke(progress: SockProgressDomain) {
        sockSaveDataSource.save(progress)
        keepBestUseCase(game = GameDomain.SOCK_MATCH, best = progress.mostFolds)
    }
}
