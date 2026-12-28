package com.eyther.lumbridge.di.games

import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import com.eyther.lumbridge.games.common.data.local.LocalGameSaveDataSource
import com.eyther.lumbridge.games.common.domain.datasource.GameSaveDataSource
import com.eyther.lumbridge.games.common.domain.usecase.ChangeGameVolumesUseCase
import com.eyther.lumbridge.games.common.domain.usecase.ChangeMusicIntensityUseCase
import com.eyther.lumbridge.games.common.domain.usecase.GetGameVolumesStreamUseCase
import com.eyther.lumbridge.games.common.domain.usecase.PlayMusicUseCase
import com.eyther.lumbridge.games.common.domain.usecase.PlaySoundUseCase
import com.eyther.lumbridge.games.common.domain.usecase.RunSoundsUseCase
import com.eyther.lumbridge.games.common.domain.usecase.SendBestsUseCase
import com.eyther.lumbridge.games.hub.domain.usecase.GetHighScoresStreamUseCase
import com.eyther.lumbridge.games.hub.presentation.viewmodel.GamesHostViewModel
import com.eyther.lumbridge.games.hub.presentation.viewmodel.GamesOverviewHostViewModel
import com.eyther.lumbridge.games.hub.presentation.viewmodel.contracts.GamesHostViewModelContract
import com.eyther.lumbridge.games.hub.presentation.viewmodel.contracts.GamesOverviewHostViewModelContract
import org.koin.core.annotation.KoinViewModel
import org.koin.core.annotation.Module
import org.koin.core.annotation.Single

@Module(
    includes = [
        ButtonBoxModule::class,
        CatRunnerModule::class,
        DustStormModule::class,
        QuietColoursModule::class,
        ScoresModule::class,
        SockMatchModule::class,
        SoundsModule::class,
        UpTheStairsModule::class,
    ],
)
class GamesModule {
    @Single
    fun provideGameSaveDataSource(context: HouseholdContextDomain): GameSaveDataSource =
        LocalGameSaveDataSource(userId = context.userId)

    @KoinViewModel(binds = [GamesHostViewModelContract::class])
    fun provideGamesHostViewModel(
        getGameVolumesStreamUseCase: GetGameVolumesStreamUseCase,
        changeGameVolumesUseCase: ChangeGameVolumesUseCase,
        playSoundUseCase: PlaySoundUseCase,
        playMusicUseCase: PlayMusicUseCase,
        changeMusicIntensityUseCase: ChangeMusicIntensityUseCase,
        runSoundsUseCase: RunSoundsUseCase,
        sendBestsUseCase: SendBestsUseCase,
        logManager: LogManager,
    ): GamesHostViewModelContract =
        GamesHostViewModel(
            getGameVolumesStreamUseCase = getGameVolumesStreamUseCase,
            changeGameVolumesUseCase = changeGameVolumesUseCase,
            playSoundUseCase = playSoundUseCase,
            playMusicUseCase = playMusicUseCase,
            changeMusicIntensityUseCase = changeMusicIntensityUseCase,
            runSoundsUseCase = runSoundsUseCase,
            sendBestsUseCase = sendBestsUseCase,
            logManager = logManager,
        )

    @KoinViewModel(binds = [GamesOverviewHostViewModelContract::class])
    fun provideGamesOverviewHostViewModel(
        getHighScoresStreamUseCase: GetHighScoresStreamUseCase,
        logManager: LogManager,
    ): GamesOverviewHostViewModelContract =
        GamesOverviewHostViewModel(
            getHighScoresStreamUseCase = getHighScoresStreamUseCase,
            logManager = logManager,
        )
}
