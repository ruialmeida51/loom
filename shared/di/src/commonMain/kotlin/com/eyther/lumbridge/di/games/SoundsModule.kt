package com.eyther.lumbridge.di.games

import com.eyther.lumbridge.games.common.data.sound.CommonGameSoundsDataSource
import com.eyther.lumbridge.games.common.domain.datasource.GameSaveDataSource
import com.eyther.lumbridge.games.common.domain.datasource.GameSoundsDataSource
import com.eyther.lumbridge.games.common.domain.usecase.GetSoundOnStreamUseCase
import com.eyther.lumbridge.games.common.domain.usecase.PlaySoundUseCase
import com.eyther.lumbridge.games.common.domain.usecase.RunSoundsUseCase
import com.eyther.lumbridge.games.common.domain.usecase.TurnSoundUseCase
import org.koin.core.annotation.Module
import org.koin.core.annotation.Single

@Module
class SoundsModule {
    @Single
    fun provideGameSoundsDataSource(
        gameSaveDataSource: GameSaveDataSource,
    ): GameSoundsDataSource =
        CommonGameSoundsDataSource(
            gameSaveDataSource = gameSaveDataSource,
        )

    @Single
    fun provideGetSoundOnStreamUseCase(
        gameSoundsDataSource: GameSoundsDataSource,
    ): GetSoundOnStreamUseCase =
        GetSoundOnStreamUseCase(
            gameSoundsDataSource = gameSoundsDataSource,
        )

    @Single
    fun provideTurnSoundUseCase(
        gameSoundsDataSource: GameSoundsDataSource,
    ): TurnSoundUseCase =
        TurnSoundUseCase(
            gameSoundsDataSource = gameSoundsDataSource,
        )

    @Single
    fun providePlaySoundUseCase(
        gameSoundsDataSource: GameSoundsDataSource,
    ): PlaySoundUseCase =
        PlaySoundUseCase(
            gameSoundsDataSource = gameSoundsDataSource,
        )

    @Single
    fun provideRunSoundsUseCase(
        gameSoundsDataSource: GameSoundsDataSource,
    ): RunSoundsUseCase =
        RunSoundsUseCase(
            gameSoundsDataSource = gameSoundsDataSource,
        )
}
