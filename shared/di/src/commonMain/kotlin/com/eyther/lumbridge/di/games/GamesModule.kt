package com.eyther.lumbridge.di.games

import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import com.eyther.lumbridge.games.common.data.local.LocalGameSaveDataSource
import com.eyther.lumbridge.games.common.domain.datasource.GameSaveDataSource
import com.eyther.lumbridge.games.common.domain.usecase.GetMusicOnStreamUseCase
import com.eyther.lumbridge.games.common.domain.usecase.GetSoundOnStreamUseCase
import com.eyther.lumbridge.games.common.domain.usecase.PlayMusicUseCase
import com.eyther.lumbridge.games.common.domain.usecase.PlaySoundUseCase
import com.eyther.lumbridge.games.common.domain.usecase.RunSoundsUseCase
import com.eyther.lumbridge.games.common.domain.usecase.SendBestsUseCase
import com.eyther.lumbridge.games.common.domain.usecase.TurnAllSoundUseCase
import com.eyther.lumbridge.games.common.domain.usecase.TurnMusicUseCase
import com.eyther.lumbridge.games.common.domain.usecase.TurnSoundUseCase
import com.eyther.lumbridge.games.hub.domain.usecase.GetHighScoresStreamUseCase
import com.eyther.lumbridge.games.hub.presentation.viewmodel.GamesScreenViewModel
import com.eyther.lumbridge.games.hub.presentation.viewmodel.contracts.GamesScreenViewModelContract
import org.koin.core.annotation.KoinViewModel
import org.koin.core.annotation.Module
import org.koin.core.annotation.Single

@Module(
    includes = [
        ButtonBoxModule::class,
        CatRunnerModule::class,
        DustStormModule::class,
        NestGuardModule::class,
        QuietColoursModule::class,
        ScoresModule::class,
        SockMatchModule::class,
        SoundsModule::class,
        TidyUpModule::class,
        UpTheStairsModule::class,
        WarOfTheShedsModule::class,
    ],
)
class GamesModule {
    @Single
    fun provideGameSaveDataSource(context: HouseholdContextDomain): GameSaveDataSource =
        LocalGameSaveDataSource(userId = context.userId)

    @KoinViewModel(binds = [GamesScreenViewModelContract::class])
    fun provideGamesScreenViewModel(
        getHighScoresStreamUseCase: GetHighScoresStreamUseCase,
        getSoundOnStreamUseCase: GetSoundOnStreamUseCase,
        turnSoundUseCase: TurnSoundUseCase,
        playSoundUseCase: PlaySoundUseCase,
        getMusicOnStreamUseCase: GetMusicOnStreamUseCase,
        turnMusicUseCase: TurnMusicUseCase,
        turnAllSoundUseCase: TurnAllSoundUseCase,
        playMusicUseCase: PlayMusicUseCase,
        runSoundsUseCase: RunSoundsUseCase,
        sendBestsUseCase: SendBestsUseCase,
        logManager: LogManager,
    ): GamesScreenViewModelContract =
        GamesScreenViewModel(
            getHighScoresStreamUseCase = getHighScoresStreamUseCase,
            getSoundOnStreamUseCase = getSoundOnStreamUseCase,
            turnSoundUseCase = turnSoundUseCase,
            playSoundUseCase = playSoundUseCase,
            getMusicOnStreamUseCase = getMusicOnStreamUseCase,
            turnMusicUseCase = turnMusicUseCase,
            turnAllSoundUseCase = turnAllSoundUseCase,
            playMusicUseCase = playMusicUseCase,
            runSoundsUseCase = runSoundsUseCase,
            sendBestsUseCase = sendBestsUseCase,
            logManager = logManager,
        )
}
