package com.eyther.lumbridge.di.navigation

import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import com.eyther.lumbridge.navigation.presentation.viewmodel.HouseholdHostViewModel
import com.eyther.lumbridge.navigation.presentation.viewmodel.contracts.HouseholdHostViewModelContract
import com.eyther.lumbridge.navigation.push.domain.usecase.ClearPendingPushUseCase
import com.eyther.lumbridge.navigation.push.domain.usecase.GetPendingPushStreamUseCase
import org.koin.core.annotation.KoinViewModel
import org.koin.core.annotation.Module

@Module(includes = [PendingPushModule::class])
class NavigationModule {
    @KoinViewModel(binds = [HouseholdHostViewModelContract::class])
    fun provideHouseholdHostViewModel(
        getPendingPushStreamUseCase: GetPendingPushStreamUseCase,
        clearPendingPushUseCase: ClearPendingPushUseCase,
        context: HouseholdContextDomain,
        logManager: LogManager,
    ): HouseholdHostViewModelContract =
        HouseholdHostViewModel(
            getPendingPushStreamUseCase = getPendingPushStreamUseCase,
            clearPendingPushUseCase = clearPendingPushUseCase,
            context = context,
            logManager = logManager,
        )
}
