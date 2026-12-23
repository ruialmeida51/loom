package com.eyther.lumbridge.di.games

import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import com.eyther.lumbridge.games.common.data.local.LocalGameSaveDataSource
import com.eyther.lumbridge.games.common.domain.datasource.GameSaveDataSource
import org.koin.core.annotation.Module
import org.koin.core.annotation.Single

@Module(
    includes = [
        ButtonBoxModule::class,
        DustStormModule::class,
        NestGuardModule::class,
        QuietColoursModule::class,
        UpTheStairsModule::class,
        WarOfTheShedsModule::class,
    ],
)
class GamesModule {
    @Single
    fun provideGameSaveDataSource(context: HouseholdContextDomain): GameSaveDataSource =
        LocalGameSaveDataSource(userId = context.userId)
}
