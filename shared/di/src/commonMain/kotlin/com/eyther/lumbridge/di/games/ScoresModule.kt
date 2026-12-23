package com.eyther.lumbridge.di.games

import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import com.eyther.lumbridge.features.household.domain.usecase.GetMembersStreamUseCase
import com.eyther.lumbridge.games.common.data.local.LocalOwnBestsDataSource
import com.eyther.lumbridge.games.common.domain.datasource.GameSaveDataSource
import com.eyther.lumbridge.games.common.domain.datasource.GameScoresDataSource
import com.eyther.lumbridge.games.common.domain.datasource.OwnBestsDataSource
import com.eyther.lumbridge.games.common.domain.usecase.KeepBestUseCase
import com.eyther.lumbridge.games.common.domain.usecase.SendBestsUseCase
import com.eyther.lumbridge.games.hub.domain.usecase.GetHighScoresStreamUseCase
import org.koin.core.annotation.Module
import org.koin.core.annotation.Single

@Module
class ScoresModule {
    @Single
    fun provideOwnBestsDataSource(
        context: HouseholdContextDomain,
        gameSaveDataSource: GameSaveDataSource,
    ): OwnBestsDataSource =
        LocalOwnBestsDataSource(
            householdId = context.id,
            gameSaveDataSource = gameSaveDataSource,
        )

    @Single
    fun provideKeepBestUseCase(
        ownBestsDataSource: OwnBestsDataSource,
    ): KeepBestUseCase =
        KeepBestUseCase(
            ownBestsDataSource = ownBestsDataSource,
        )

    @Single
    fun provideSendBestsUseCase(
        ownBestsDataSource: OwnBestsDataSource,
        gameScoresDataSource: GameScoresDataSource,
    ): SendBestsUseCase =
        SendBestsUseCase(
            ownBestsDataSource = ownBestsDataSource,
            gameScoresDataSource = gameScoresDataSource,
        )

    @Single
    fun provideGetHighScoresStreamUseCase(
        context: HouseholdContextDomain,
        gameScoresDataSource: GameScoresDataSource,
        ownBestsDataSource: OwnBestsDataSource,
        getMembersStreamUseCase: GetMembersStreamUseCase,
    ): GetHighScoresStreamUseCase =
        GetHighScoresStreamUseCase(
            context = context,
            gameScoresDataSource = gameScoresDataSource,
            ownBestsDataSource = ownBestsDataSource,
            getMembersStreamUseCase = getMembersStreamUseCase,
        )
}
