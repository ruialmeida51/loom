package com.eyther.lumbridge.di.games

import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.games.common.domain.datasource.GameSaveDataSource
import com.eyther.lumbridge.games.common.domain.usecase.KeepBestUseCase
import com.eyther.lumbridge.games.sockmatch.data.local.LocalSockSaveDataSource
import com.eyther.lumbridge.games.sockmatch.domain.datasource.SockSaveDataSource
import com.eyther.lumbridge.games.sockmatch.domain.usecase.GetSockSaveUseCase
import com.eyther.lumbridge.games.sockmatch.domain.usecase.SaveSocksUseCase
import com.eyther.lumbridge.games.sockmatch.presentation.viewmodel.SockMatchScreenViewModel
import com.eyther.lumbridge.games.sockmatch.presentation.viewmodel.contracts.SockMatchScreenViewModelContract
import org.koin.core.annotation.KoinViewModel
import org.koin.core.annotation.Module
import org.koin.core.annotation.Single

@Module
class SockMatchModule {
    @Single
    fun provideSockSaveDataSource(gameSaveDataSource: GameSaveDataSource): SockSaveDataSource =
        LocalSockSaveDataSource(
            gameSaveDataSource = gameSaveDataSource,
        )

    @Single
    fun provideGetSockSaveUseCase(sockSaveDataSource: SockSaveDataSource): GetSockSaveUseCase =
        GetSockSaveUseCase(
            sockSaveDataSource = sockSaveDataSource,
        )

    @Single
    fun provideSaveSocksUseCase(
        sockSaveDataSource: SockSaveDataSource,
        keepBestUseCase: KeepBestUseCase,
    ): SaveSocksUseCase =
        SaveSocksUseCase(
            sockSaveDataSource = sockSaveDataSource,
            keepBestUseCase = keepBestUseCase,
        )

    @KoinViewModel(binds = [SockMatchScreenViewModelContract::class])
    fun provideSockMatchScreenViewModel(
        getSockSaveUseCase: GetSockSaveUseCase,
        saveSocksUseCase: SaveSocksUseCase,
        logManager: LogManager,
    ): SockMatchScreenViewModelContract =
        SockMatchScreenViewModel(
            getSockSaveUseCase = getSockSaveUseCase,
            saveSocksUseCase = saveSocksUseCase,
            logManager = logManager,
        )
}
