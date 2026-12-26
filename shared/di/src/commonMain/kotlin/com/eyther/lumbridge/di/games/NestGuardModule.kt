package com.eyther.lumbridge.di.games

import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.games.common.domain.datasource.GameSaveDataSource
import com.eyther.lumbridge.games.common.domain.usecase.KeepBestUseCase
import com.eyther.lumbridge.games.nestguard.data.local.LocalNestSaveDataSource
import com.eyther.lumbridge.games.nestguard.domain.datasource.NestSaveDataSource
import com.eyther.lumbridge.games.nestguard.domain.usecase.GetNestSaveUseCase
import com.eyther.lumbridge.games.nestguard.domain.usecase.SaveNestUseCase
import com.eyther.lumbridge.games.nestguard.presentation.viewmodel.NestGuardHostViewModel
import com.eyther.lumbridge.games.nestguard.presentation.viewmodel.contracts.NestGuardHostViewModelContract
import org.koin.core.annotation.KoinViewModel
import org.koin.core.annotation.Module
import org.koin.core.annotation.Single

@Module
class NestGuardModule {
    @Single
    fun provideNestSaveDataSource(gameSaveDataSource: GameSaveDataSource): NestSaveDataSource =
        LocalNestSaveDataSource(
            gameSaveDataSource = gameSaveDataSource,
        )

    @Single
    fun provideGetNestSaveUseCase(nestSaveDataSource: NestSaveDataSource): GetNestSaveUseCase =
        GetNestSaveUseCase(
            nestSaveDataSource = nestSaveDataSource,
        )

    @Single
    fun provideSaveNestUseCase(
        nestSaveDataSource: NestSaveDataSource,
        keepBestUseCase: KeepBestUseCase,
    ): SaveNestUseCase =
        SaveNestUseCase(
            nestSaveDataSource = nestSaveDataSource,
            keepBestUseCase = keepBestUseCase,
        )

    @KoinViewModel(binds = [NestGuardHostViewModelContract::class])
    fun provideNestGuardHostViewModel(
        getNestSaveUseCase: GetNestSaveUseCase,
        saveNestUseCase: SaveNestUseCase,
        logManager: LogManager,
    ): NestGuardHostViewModelContract =
        NestGuardHostViewModel(
            getNestSaveUseCase = getNestSaveUseCase,
            saveNestUseCase = saveNestUseCase,
            logManager = logManager,
        )
}
