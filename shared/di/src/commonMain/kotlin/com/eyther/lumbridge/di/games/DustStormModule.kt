package com.eyther.lumbridge.di.games

import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.games.common.domain.datasource.GameSaveDataSource
import com.eyther.lumbridge.games.common.domain.usecase.KeepBestUseCase
import com.eyther.lumbridge.games.duststorm.data.local.LocalStormSaveDataSource
import com.eyther.lumbridge.games.duststorm.domain.datasource.StormSaveDataSource
import com.eyther.lumbridge.games.duststorm.domain.usecase.GetStormSaveUseCase
import com.eyther.lumbridge.games.duststorm.domain.usecase.SaveStormUseCase
import com.eyther.lumbridge.games.duststorm.domain.usecase.StartNightUseCase
import com.eyther.lumbridge.games.duststorm.presentation.viewmodel.StormScreenViewModel
import com.eyther.lumbridge.games.duststorm.presentation.viewmodel.contracts.StormScreenViewModelContract
import org.koin.core.annotation.KoinViewModel
import org.koin.core.annotation.Module
import org.koin.core.annotation.Single

@Module
class DustStormModule {
    @Single
    fun provideStormSaveDataSource(gameSaveDataSource: GameSaveDataSource): StormSaveDataSource =
        LocalStormSaveDataSource(
            gameSaveDataSource = gameSaveDataSource,
        )

    @Single
    fun provideGetStormSaveUseCase(stormSaveDataSource: StormSaveDataSource): GetStormSaveUseCase =
        GetStormSaveUseCase(
            stormSaveDataSource = stormSaveDataSource,
        )

    @Single
    fun provideSaveStormUseCase(
        stormSaveDataSource: StormSaveDataSource,
        keepBestUseCase: KeepBestUseCase,
    ): SaveStormUseCase =
        SaveStormUseCase(
            stormSaveDataSource = stormSaveDataSource,
            keepBestUseCase = keepBestUseCase,
        )

    @Single
    fun provideStartNightUseCase(): StartNightUseCase = StartNightUseCase()

    @KoinViewModel(binds = [StormScreenViewModelContract::class])
    fun provideStormScreenViewModel(
        getStormSaveUseCase: GetStormSaveUseCase,
        saveStormUseCase: SaveStormUseCase,
        startNightUseCase: StartNightUseCase,
        logManager: LogManager,
    ): StormScreenViewModelContract =
        StormScreenViewModel(
            getStormSaveUseCase = getStormSaveUseCase,
            saveStormUseCase = saveStormUseCase,
            startNightUseCase = startNightUseCase,
            logManager = logManager,
        )
}
