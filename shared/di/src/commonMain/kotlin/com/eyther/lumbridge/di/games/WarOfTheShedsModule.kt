package com.eyther.lumbridge.di.games

import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.games.common.domain.datasource.GameSaveDataSource
import com.eyther.lumbridge.games.common.domain.usecase.KeepBestUseCase
import com.eyther.lumbridge.games.shedwar.data.local.LocalShedSaveDataSource
import com.eyther.lumbridge.games.shedwar.domain.datasource.ShedSaveDataSource
import com.eyther.lumbridge.games.shedwar.domain.usecase.FinishWarUseCase
import com.eyther.lumbridge.games.shedwar.domain.usecase.GetShedRecordUseCase
import com.eyther.lumbridge.games.shedwar.domain.usecase.SaveShedRecordUseCase
import com.eyther.lumbridge.games.shedwar.domain.usecase.StartWarUseCase
import com.eyther.lumbridge.games.shedwar.presentation.viewmodel.ShedScreenViewModel
import com.eyther.lumbridge.games.shedwar.presentation.viewmodel.contracts.ShedScreenViewModelContract
import org.koin.core.annotation.KoinViewModel
import org.koin.core.annotation.Module
import org.koin.core.annotation.Single

@Module
class WarOfTheShedsModule {
    @Single
    fun provideShedSaveDataSource(gameSaveDataSource: GameSaveDataSource): ShedSaveDataSource =
        LocalShedSaveDataSource(
            gameSaveDataSource = gameSaveDataSource,
        )

    @Single
    fun provideGetShedRecordUseCase(shedSaveDataSource: ShedSaveDataSource): GetShedRecordUseCase =
        GetShedRecordUseCase(
            shedSaveDataSource = shedSaveDataSource,
        )

    @Single
    fun provideSaveShedRecordUseCase(
        shedSaveDataSource: ShedSaveDataSource,
        keepBestUseCase: KeepBestUseCase,
    ): SaveShedRecordUseCase =
        SaveShedRecordUseCase(
            shedSaveDataSource = shedSaveDataSource,
            keepBestUseCase = keepBestUseCase,
        )

    @Single
    fun provideStartWarUseCase(): StartWarUseCase =
        StartWarUseCase()

    @Single
    fun provideFinishWarUseCase(): FinishWarUseCase =
        FinishWarUseCase()

    @KoinViewModel(binds = [ShedScreenViewModelContract::class])
    fun provideShedScreenViewModel(
        getShedRecordUseCase: GetShedRecordUseCase,
        saveShedRecordUseCase: SaveShedRecordUseCase,
        startWarUseCase: StartWarUseCase,
        finishWarUseCase: FinishWarUseCase,
        logManager: LogManager,
    ): ShedScreenViewModelContract =
        ShedScreenViewModel(
            getShedRecordUseCase = getShedRecordUseCase,
            saveShedRecordUseCase = saveShedRecordUseCase,
            startWarUseCase = startWarUseCase,
            finishWarUseCase = finishWarUseCase,
            logManager = logManager,
        )
}
