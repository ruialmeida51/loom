package com.eyther.lumbridge.di.games

import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.games.catrunner.data.local.LocalCatSaveDataSource
import com.eyther.lumbridge.games.catrunner.domain.datasource.CatSaveDataSource
import com.eyther.lumbridge.games.catrunner.domain.usecase.GetCatSaveUseCase
import com.eyther.lumbridge.games.catrunner.domain.usecase.SaveCatUseCase
import com.eyther.lumbridge.games.catrunner.presentation.viewmodel.CatRunnerHostViewModel
import com.eyther.lumbridge.games.catrunner.presentation.viewmodel.contracts.CatRunnerHostViewModelContract
import com.eyther.lumbridge.games.common.domain.datasource.GameSaveDataSource
import com.eyther.lumbridge.games.common.domain.usecase.KeepBestUseCase
import org.koin.core.annotation.KoinViewModel
import org.koin.core.annotation.Module
import org.koin.core.annotation.Single

@Module
class CatRunnerModule {
    @Single
    fun provideCatSaveDataSource(gameSaveDataSource: GameSaveDataSource): CatSaveDataSource =
        LocalCatSaveDataSource(
            gameSaveDataSource = gameSaveDataSource,
        )

    @Single
    fun provideGetCatSaveUseCase(catSaveDataSource: CatSaveDataSource): GetCatSaveUseCase =
        GetCatSaveUseCase(
            catSaveDataSource = catSaveDataSource,
        )

    @Single
    fun provideSaveCatUseCase(
        catSaveDataSource: CatSaveDataSource,
        keepBestUseCase: KeepBestUseCase,
    ): SaveCatUseCase =
        SaveCatUseCase(
            catSaveDataSource = catSaveDataSource,
            keepBestUseCase = keepBestUseCase,
        )

    @KoinViewModel(binds = [CatRunnerHostViewModelContract::class])
    fun provideCatRunnerHostViewModel(
        getCatSaveUseCase: GetCatSaveUseCase,
        saveCatUseCase: SaveCatUseCase,
        logManager: LogManager,
    ): CatRunnerHostViewModelContract =
        CatRunnerHostViewModel(
            getCatSaveUseCase = getCatSaveUseCase,
            saveCatUseCase = saveCatUseCase,
            logManager = logManager,
        )
}
