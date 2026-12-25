package com.eyther.lumbridge.di.navigation

import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.navigation.presentation.viewmodel.PortalHostViewModel
import com.eyther.lumbridge.navigation.presentation.viewmodel.contracts.PortalHostViewModelContract
import com.eyther.lumbridge.navigation.push.domain.usecase.GetPendingPushStreamUseCase
import org.koin.core.annotation.KoinViewModel
import org.koin.core.annotation.Module

@Module(includes = [PendingPushModule::class])
class PortalModule {
    @KoinViewModel(binds = [PortalHostViewModelContract::class])
    fun providePortalHostViewModel(
        getPendingPushStreamUseCase: GetPendingPushStreamUseCase,
        logManager: LogManager,
    ): PortalHostViewModelContract =
        PortalHostViewModel(
            getPendingPushStreamUseCase = getPendingPushStreamUseCase,
            logManager = logManager,
        )
}
