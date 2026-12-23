package com.eyther.lumbridge.di.household

import com.eyther.lumbridge.di.common.CommonModule
import com.eyther.lumbridge.di.games.GamesModule
import com.eyther.lumbridge.di.household.usecase.HouseholdUseCaseModule
import com.eyther.lumbridge.di.household.viewmodel.HouseholdViewModelModule
import com.eyther.lumbridge.di.navigation.NavigationModule
import com.eyther.lumbridge.di.notifications.NotificationsModule
import org.koin.core.annotation.Module

@Module(
    includes = [
        CommonModule::class,
        NavigationModule::class,
        NotificationsModule::class,
        HouseholdUseCaseModule::class,
        GamesModule::class,
        HouseholdViewModelModule::class,
    ],
)
class HouseholdModule
