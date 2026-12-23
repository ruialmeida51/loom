package com.eyther.lumbridge.di.admin

import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.features.admin.domain.datasource.AdminDataSource
import com.eyther.lumbridge.features.admin.domain.usecase.GetAdminAccessUseCase
import com.eyther.lumbridge.features.admin.domain.usecase.GetAdminHealthUseCase
import com.eyther.lumbridge.features.admin.domain.usecase.GetAdminStatisticsUseCase
import com.eyther.lumbridge.features.admin.presentation.viewmodel.AdminScreenViewModel
import com.eyther.lumbridge.features.admin.presentation.viewmodel.contracts.AdminScreenViewModelContract
import org.koin.core.annotation.KoinViewModel
import org.koin.core.annotation.Module
import org.koin.core.annotation.Single

@Module
class AdminModule {
    @Single
    fun provideGetAdminAccessUseCase(adminDataSource: AdminDataSource): GetAdminAccessUseCase =
        GetAdminAccessUseCase(adminDataSource = adminDataSource)

    @Single
    fun provideGetAdminStatisticsUseCase(
        adminDataSource: AdminDataSource,
    ): GetAdminStatisticsUseCase =
        GetAdminStatisticsUseCase(adminDataSource = adminDataSource)

    @Single
    fun provideGetAdminHealthUseCase(adminDataSource: AdminDataSource): GetAdminHealthUseCase =
        GetAdminHealthUseCase(adminDataSource = adminDataSource)

    @KoinViewModel(binds = [AdminScreenViewModelContract::class])
    fun provideAdminScreenViewModel(
        getAdminStatisticsUseCase: GetAdminStatisticsUseCase,
        getAdminHealthUseCase: GetAdminHealthUseCase,
        logManager: LogManager,
    ): AdminScreenViewModelContract =
        AdminScreenViewModel(
            getAdminStatisticsUseCase = getAdminStatisticsUseCase,
            getAdminHealthUseCase = getAdminHealthUseCase,
            logManager = logManager,
        )
}
