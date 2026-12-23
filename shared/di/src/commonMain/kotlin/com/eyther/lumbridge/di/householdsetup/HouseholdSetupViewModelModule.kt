package com.eyther.lumbridge.di.householdsetup

import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.features.household.domain.usecase.CreateHouseholdUseCase
import com.eyther.lumbridge.features.household.domain.usecase.GetHouseholdPeopleUseCase
import com.eyther.lumbridge.features.household.domain.usecase.GetHouseholdsStreamUseCase
import com.eyther.lumbridge.features.household.domain.usecase.GetHouseholdsUseCase
import com.eyther.lumbridge.features.household.domain.usecase.JoinHouseholdUseCase
import com.eyther.lumbridge.features.household.presentation.viewmodel.CreateHouseholdScreenViewModel
import com.eyther.lumbridge.features.household.presentation.viewmodel.HouseholdScreenViewModel
import com.eyther.lumbridge.features.household.presentation.viewmodel.JoinHouseholdScreenViewModel
import com.eyther.lumbridge.features.household.presentation.viewmodel.contracts.CreateHouseholdScreenViewModelContract
import com.eyther.lumbridge.features.household.presentation.viewmodel.contracts.HouseholdScreenViewModelContract
import com.eyther.lumbridge.features.household.presentation.viewmodel.contracts.JoinHouseholdScreenViewModelContract
import org.koin.core.annotation.InjectedParam
import org.koin.core.annotation.KoinViewModel
import org.koin.core.annotation.Module

@Module
class HouseholdSetupViewModelModule {
    @KoinViewModel(binds = [HouseholdScreenViewModelContract::class])
    fun provideHouseholdScreenViewModel(
        @InjectedParam params: HouseholdScreenViewModelContract.Params,
        getHouseholdsUseCase: GetHouseholdsUseCase,
        getHouseholdsStreamUseCase: GetHouseholdsStreamUseCase,
        getHouseholdPeopleUseCase: GetHouseholdPeopleUseCase,
        logManager: LogManager,
    ): HouseholdScreenViewModelContract =
        HouseholdScreenViewModel(
            params = params,
            getHouseholdsUseCase = getHouseholdsUseCase,
            getHouseholdsStreamUseCase = getHouseholdsStreamUseCase,
            getHouseholdPeopleUseCase = getHouseholdPeopleUseCase,
            logManager = logManager,
        )

    @KoinViewModel(binds = [CreateHouseholdScreenViewModelContract::class])
    fun provideCreateHouseholdScreenViewModel(
        createHouseholdUseCase: CreateHouseholdUseCase,
        logManager: LogManager,
    ): CreateHouseholdScreenViewModelContract =
        CreateHouseholdScreenViewModel(
            createHouseholdUseCase = createHouseholdUseCase,
            logManager = logManager,
        )

    @KoinViewModel(binds = [JoinHouseholdScreenViewModelContract::class])
    fun provideJoinHouseholdScreenViewModel(
        joinHouseholdUseCase: JoinHouseholdUseCase,
        logManager: LogManager,
    ): JoinHouseholdScreenViewModelContract =
        JoinHouseholdScreenViewModel(
            joinHouseholdUseCase = joinHouseholdUseCase,
            logManager = logManager,
        )
}
