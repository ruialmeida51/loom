package com.eyther.lumbridge.di.games

import com.eyther.lumbridge.games.common.data.sound.CommonGameMusicDataSource
import com.eyther.lumbridge.games.common.data.sound.CommonGameSoundsDataSource
import com.eyther.lumbridge.games.common.domain.datasource.GameMusicDataSource
import com.eyther.lumbridge.games.common.domain.datasource.GameSaveDataSource
import com.eyther.lumbridge.games.common.domain.datasource.GameSoundsDataSource
import com.eyther.lumbridge.games.common.domain.usecase.GetMusicOnStreamUseCase
import com.eyther.lumbridge.games.common.domain.usecase.GetSoundOnStreamUseCase
import com.eyther.lumbridge.games.common.domain.usecase.PlayMusicUseCase
import com.eyther.lumbridge.games.common.domain.usecase.PlaySoundUseCase
import com.eyther.lumbridge.games.common.domain.usecase.RunSoundsUseCase
import com.eyther.lumbridge.games.common.domain.usecase.TurnAllSoundUseCase
import com.eyther.lumbridge.games.common.domain.usecase.TurnMusicUseCase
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
    fun provideGameMusicDataSource(
        gameSaveDataSource: GameSaveDataSource,
    ): GameMusicDataSource =
        CommonGameMusicDataSource(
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
        gameMusicDataSource: GameMusicDataSource,
    ): PlaySoundUseCase =
        PlaySoundUseCase(
            gameSoundsDataSource = gameSoundsDataSource,
            gameMusicDataSource = gameMusicDataSource,
        )

    @Single
    fun provideRunSoundsUseCase(
        gameSoundsDataSource: GameSoundsDataSource,
        gameMusicDataSource: GameMusicDataSource,
    ): RunSoundsUseCase =
        RunSoundsUseCase(
            gameSoundsDataSource = gameSoundsDataSource,
            gameMusicDataSource = gameMusicDataSource,
        )

    @Single
    fun provideGetMusicOnStreamUseCase(
        gameMusicDataSource: GameMusicDataSource,
    ): GetMusicOnStreamUseCase =
        GetMusicOnStreamUseCase(
            gameMusicDataSource = gameMusicDataSource,
        )

    @Single
    fun provideTurnMusicUseCase(
        gameMusicDataSource: GameMusicDataSource,
    ): TurnMusicUseCase =
        TurnMusicUseCase(
            gameMusicDataSource = gameMusicDataSource,
        )

    @Single
    fun provideTurnAllSoundUseCase(
        gameSoundsDataSource: GameSoundsDataSource,
        gameMusicDataSource: GameMusicDataSource,
    ): TurnAllSoundUseCase =
        TurnAllSoundUseCase(
            gameSoundsDataSource = gameSoundsDataSource,
            gameMusicDataSource = gameMusicDataSource,
        )

    @Single
    fun providePlayMusicUseCase(
        gameMusicDataSource: GameMusicDataSource,
    ): PlayMusicUseCase =
        PlayMusicUseCase(
            gameMusicDataSource = gameMusicDataSource,
        )
}
