package com.eyther.lumbridge.di.games

import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.games.buttonbox.data.local.LocalBoxSaveDataSource
import com.eyther.lumbridge.games.buttonbox.domain.datasource.BoxSaveDataSource
import com.eyther.lumbridge.games.buttonbox.domain.usecase.GetBoxSaveUseCase
import com.eyther.lumbridge.games.buttonbox.domain.usecase.SaveBoxUseCase
import com.eyther.lumbridge.games.buttonbox.presentation.viewmodel.ButtonBoxScreenViewModel
import com.eyther.lumbridge.games.buttonbox.presentation.viewmodel.contracts.ButtonBoxScreenViewModelContract
import com.eyther.lumbridge.games.common.domain.datasource.GameSaveDataSource
import com.eyther.lumbridge.games.common.domain.usecase.KeepBestUseCase
import org.koin.core.annotation.KoinViewModel
import org.koin.core.annotation.Module
import org.koin.core.annotation.Single

@Module
class ButtonBoxModule {
    @Single
    fun provideBoxSaveDataSource(gameSaveDataSource: GameSaveDataSource): BoxSaveDataSource =
        LocalBoxSaveDataSource(
            gameSaveDataSource = gameSaveDataSource,
        )

    @Single
    fun provideGetBoxSaveUseCase(boxSaveDataSource: BoxSaveDataSource): GetBoxSaveUseCase =
        GetBoxSaveUseCase(
            boxSaveDataSource = boxSaveDataSource,
        )

    @Single
    fun provideSaveBoxUseCase(
        boxSaveDataSource: BoxSaveDataSource,
        keepBestUseCase: KeepBestUseCase,
    ): SaveBoxUseCase =
        SaveBoxUseCase(
            boxSaveDataSource = boxSaveDataSource,
            keepBestUseCase = keepBestUseCase,
        )

    @KoinViewModel(binds = [ButtonBoxScreenViewModelContract::class])
    fun provideButtonBoxScreenViewModel(
        getBoxSaveUseCase: GetBoxSaveUseCase,
        saveBoxUseCase: SaveBoxUseCase,
        logManager: LogManager,
    ): ButtonBoxScreenViewModelContract =
        ButtonBoxScreenViewModel(
            getBoxSaveUseCase = getBoxSaveUseCase,
            saveBoxUseCase = saveBoxUseCase,
            logManager = logManager,
        )
}
