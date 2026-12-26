package com.eyther.lumbridge.di.navigation

import com.eyther.lumbridge.navigation.push.data.CommonPendingPushDataSource
import com.eyther.lumbridge.navigation.push.domain.datasource.PendingPushDataSource
import com.eyther.lumbridge.navigation.push.domain.usecase.ClearPendingPushUseCase
import com.eyther.lumbridge.navigation.push.domain.usecase.GetPendingPushStreamUseCase
import org.koin.core.annotation.Module
import org.koin.core.annotation.Single

/** The tapped notification, which both the portal and the household in it follow. */
@Module
class PendingPushModule {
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
}
