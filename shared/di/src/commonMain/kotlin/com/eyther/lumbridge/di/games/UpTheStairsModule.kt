package com.eyther.lumbridge.di.games

import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.games.common.domain.datasource.GameSaveDataSource
import com.eyther.lumbridge.games.common.domain.usecase.KeepBestUseCase
import com.eyther.lumbridge.games.upstairs.data.local.LocalStairsSaveDataSource
import com.eyther.lumbridge.games.upstairs.domain.datasource.StairsSaveDataSource
import com.eyther.lumbridge.games.upstairs.domain.usecase.GetStairsSaveUseCase
import com.eyther.lumbridge.games.upstairs.domain.usecase.SaveStairsUseCase
import com.eyther.lumbridge.games.upstairs.domain.usecase.StartClimbUseCase
import com.eyther.lumbridge.games.upstairs.domain.usecase.StartDailyClimbUseCase
import com.eyther.lumbridge.games.upstairs.presentation.viewmodel.StairsScreenViewModel
import com.eyther.lumbridge.games.upstairs.presentation.viewmodel.contracts.StairsScreenViewModelContract
import org.koin.core.annotation.KoinViewModel
import org.koin.core.annotation.Module
import org.koin.core.annotation.Single

@Module
class UpTheStairsModule {
    @Single
    fun provideStairsSaveDataSource(gameSaveDataSource: GameSaveDataSource): StairsSaveDataSource =
        LocalStairsSaveDataSource(
            gameSaveDataSource = gameSaveDataSource,
        )

    @Single
    fun provideGetStairsSaveUseCase(
        stairsSaveDataSource: StairsSaveDataSource,
    ): GetStairsSaveUseCase =
        GetStairsSaveUseCase(
            stairsSaveDataSource = stairsSaveDataSource,
        )

    @Single
    fun provideSaveStairsUseCase(
        stairsSaveDataSource: StairsSaveDataSource,
        keepBestUseCase: KeepBestUseCase,
    ): SaveStairsUseCase =
        SaveStairsUseCase(
            stairsSaveDataSource = stairsSaveDataSource,
            keepBestUseCase = keepBestUseCase,
        )

    @Single
    fun provideStartClimbUseCase(): StartClimbUseCase =
        StartClimbUseCase()

    @Single
    fun provideStartDailyClimbUseCase(): StartDailyClimbUseCase =
        StartDailyClimbUseCase()

    @KoinViewModel(binds = [StairsScreenViewModelContract::class])
    fun provideStairsScreenViewModel(
        getStairsSaveUseCase: GetStairsSaveUseCase,
        saveStairsUseCase: SaveStairsUseCase,
        startClimbUseCase: StartClimbUseCase,
        startDailyClimbUseCase: StartDailyClimbUseCase,
        logManager: LogManager,
    ): StairsScreenViewModelContract =
        StairsScreenViewModel(
            getStairsSaveUseCase = getStairsSaveUseCase,
            saveStairsUseCase = saveStairsUseCase,
            startClimbUseCase = startClimbUseCase,
            startDailyClimbUseCase = startDailyClimbUseCase,
            logManager = logManager,
        )
}
