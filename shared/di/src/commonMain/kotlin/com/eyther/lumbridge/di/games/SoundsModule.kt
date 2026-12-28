package com.eyther.lumbridge.di.games

import com.eyther.lumbridge.games.common.data.local.LocalGameVolumesDataSource
import com.eyther.lumbridge.games.common.data.sound.CommonGameMusicDataSource
import com.eyther.lumbridge.games.common.data.sound.CommonGameSoundsDataSource
import com.eyther.lumbridge.games.common.domain.datasource.GameMusicDataSource
import com.eyther.lumbridge.games.common.domain.datasource.GameSaveDataSource
import com.eyther.lumbridge.games.common.domain.datasource.GameSoundsDataSource
import com.eyther.lumbridge.games.common.domain.datasource.GameVolumesDataSource
import com.eyther.lumbridge.games.common.domain.usecase.ChangeGameVolumesUseCase
import com.eyther.lumbridge.games.common.domain.usecase.ChangeMusicIntensityUseCase
import com.eyther.lumbridge.games.common.domain.usecase.GetGameVolumesStreamUseCase
import com.eyther.lumbridge.games.common.domain.usecase.PlayMusicUseCase
import com.eyther.lumbridge.games.common.domain.usecase.PlaySoundUseCase
import com.eyther.lumbridge.games.common.domain.usecase.RunSoundsUseCase
import org.koin.core.annotation.Module
import org.koin.core.annotation.Single

@Module
class SoundsModule {
    @Single
    fun provideGameVolumesDataSource(
        gameSaveDataSource: GameSaveDataSource,
    ): GameVolumesDataSource =
        LocalGameVolumesDataSource(
            gameSaveDataSource = gameSaveDataSource,
        )

    @Single
    fun provideGameSoundsDataSource(): GameSoundsDataSource = CommonGameSoundsDataSource()

    @Single
    fun provideGameMusicDataSource(
        gameVolumesDataSource: GameVolumesDataSource,
    ): GameMusicDataSource =
        CommonGameMusicDataSource(
            gameVolumesDataSource = gameVolumesDataSource,
        )

    @Single
    fun providePlaySoundUseCase(
        gameVolumesDataSource: GameVolumesDataSource,
        gameSoundsDataSource: GameSoundsDataSource,
        gameMusicDataSource: GameMusicDataSource,
    ): PlaySoundUseCase =
        PlaySoundUseCase(
            gameVolumesDataSource = gameVolumesDataSource,
            gameSoundsDataSource = gameSoundsDataSource,
            gameMusicDataSource = gameMusicDataSource,
        )

    @Single
    fun provideRunSoundsUseCase(
        gameVolumesDataSource: GameVolumesDataSource,
        gameSoundsDataSource: GameSoundsDataSource,
        gameMusicDataSource: GameMusicDataSource,
    ): RunSoundsUseCase =
        RunSoundsUseCase(
            gameVolumesDataSource = gameVolumesDataSource,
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

    @Single
    fun provideChangeMusicIntensityUseCase(
        gameMusicDataSource: GameMusicDataSource,
    ): ChangeMusicIntensityUseCase =
        ChangeMusicIntensityUseCase(
            gameMusicDataSource = gameMusicDataSource,
        )

    @Single
    fun provideGetGameVolumesStreamUseCase(
        gameVolumesDataSource: GameVolumesDataSource,
    ): GetGameVolumesStreamUseCase =
        GetGameVolumesStreamUseCase(
            gameVolumesDataSource = gameVolumesDataSource,
        )

    @Single
    fun provideChangeGameVolumesUseCase(
        gameVolumesDataSource: GameVolumesDataSource,
    ): ChangeGameVolumesUseCase =
        ChangeGameVolumesUseCase(
            gameVolumesDataSource = gameVolumesDataSource,
        )
}
