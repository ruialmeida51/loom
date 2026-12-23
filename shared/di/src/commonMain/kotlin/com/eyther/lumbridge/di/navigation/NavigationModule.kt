package com.eyther.lumbridge.di.navigation

import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import com.eyther.lumbridge.navigation.host.household.viewmodel.HouseholdHostViewModel
import com.eyther.lumbridge.navigation.host.household.viewmodel.contracts.HouseholdHostViewModelContract
import com.eyther.lumbridge.navigation.push.data.CommonPendingPushDataSource
import com.eyther.lumbridge.navigation.push.domain.datasource.PendingPushDataSource
import com.eyther.lumbridge.navigation.push.domain.usecase.ClearPendingPushUseCase
import com.eyther.lumbridge.navigation.push.domain.usecase.GetPendingPushStreamUseCase
import org.koin.core.annotation.KoinViewModel
import org.koin.core.annotation.Module
import org.koin.core.annotation.Single

@Module
class NavigationModule {
    @Single
    fun providePendingPushDataSource(): PendingPushDataSource = CommonPendingPushDataSource()

    @Single
    fun provideGetPendingPushStreamUseCase(
        pendingPushDataSource: PendingPushDataSource,
    ): GetPendingPushStreamUseCase =
        GetPendingPushStreamUseCase(pendingPushDataSource = pendingPushDataSource)

    @Single
    fun provideClearPendingPushUseCase(
        pendingPushDataSource: PendingPushDataSource,
    ): ClearPendingPushUseCase =
        ClearPendingPushUseCase(pendingPushDataSource = pendingPushDataSource)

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
