package com.eyther.lumbridge.di.games

import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.games.common.domain.datasource.GameSaveDataSource
import com.eyther.lumbridge.games.tidyup.data.local.LocalTidySaveDataSource
import com.eyther.lumbridge.games.tidyup.domain.datasource.TidySaveDataSource
import com.eyther.lumbridge.games.tidyup.domain.usecase.GetTidySaveUseCase
import com.eyther.lumbridge.games.tidyup.domain.usecase.SaveTidyUseCase
import com.eyther.lumbridge.games.tidyup.presentation.viewmodel.TidyUpScreenViewModel
import com.eyther.lumbridge.games.tidyup.presentation.viewmodel.contracts.TidyUpScreenViewModelContract
import org.koin.core.annotation.KoinViewModel
import org.koin.core.annotation.Module
import org.koin.core.annotation.Single

@Module
class TidyUpModule {
    @Single
    fun provideTidySaveDataSource(gameSaveDataSource: GameSaveDataSource): TidySaveDataSource =
        LocalTidySaveDataSource(
            gameSaveDataSource = gameSaveDataSource,
        )

    @Single
    fun provideGetTidySaveUseCase(tidySaveDataSource: TidySaveDataSource): GetTidySaveUseCase =
        GetTidySaveUseCase(
            tidySaveDataSource = tidySaveDataSource,
        )

    @Single
    fun provideSaveTidyUseCase(tidySaveDataSource: TidySaveDataSource): SaveTidyUseCase =
        SaveTidyUseCase(
            tidySaveDataSource = tidySaveDataSource,
        )

    @KoinViewModel(binds = [TidyUpScreenViewModelContract::class])
    fun provideTidyUpScreenViewModel(
        getTidySaveUseCase: GetTidySaveUseCase,
        saveTidyUseCase: SaveTidyUseCase,
        logManager: LogManager,
    ): TidyUpScreenViewModelContract =
        TidyUpScreenViewModel(
            getTidySaveUseCase = getTidySaveUseCase,
            saveTidyUseCase = saveTidyUseCase,
            logManager = logManager,
        )
}
