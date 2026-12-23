package com.eyther.lumbridge.di.application.viewmodel

import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.features.authentication.domain.usecase.GetGoogleSignInResultsStreamUseCase
import com.eyther.lumbridge.features.authentication.domain.usecase.GetSessionStreamUseCase
import com.eyther.lumbridge.features.authentication.domain.usecase.RecoverSessionUseCase
import com.eyther.lumbridge.features.authentication.domain.usecase.RegisterUseCase
import com.eyther.lumbridge.features.authentication.domain.usecase.RequestEmailCodeUseCase
import com.eyther.lumbridge.features.authentication.domain.usecase.SignInUseCase
import com.eyther.lumbridge.features.authentication.domain.usecase.SignInWithGoogleUseCase
import com.eyther.lumbridge.features.authentication.domain.usecase.SignOutUseCase
import com.eyther.lumbridge.features.authentication.domain.usecase.VerifyEmailUseCase
import com.eyther.lumbridge.features.authentication.presentation.viewmodel.EmailVerificationScreenViewModel
import com.eyther.lumbridge.features.authentication.presentation.viewmodel.LoginScreenViewModel
import com.eyther.lumbridge.features.authentication.presentation.viewmodel.PasswordScreenViewModel
import com.eyther.lumbridge.features.authentication.presentation.viewmodel.SessionScreenViewModel
import com.eyther.lumbridge.features.authentication.presentation.viewmodel.contracts.EmailVerificationScreenViewModelContract
import com.eyther.lumbridge.features.authentication.presentation.viewmodel.contracts.LoginScreenViewModelContract
import com.eyther.lumbridge.features.authentication.presentation.viewmodel.contracts.PasswordScreenViewModelContract
import com.eyther.lumbridge.features.authentication.presentation.viewmodel.contracts.SessionScreenViewModelContract
import com.eyther.lumbridge.features.household.domain.usecase.GetHouseholdsStreamUseCase
import com.eyther.lumbridge.features.household.domain.usecase.RememberHouseholdUseCase
import com.eyther.lumbridge.features.household.domain.usecase.RestoreHouseholdUseCase
import org.koin.core.annotation.InjectedParam
import org.koin.core.annotation.KoinViewModel
import org.koin.core.annotation.Module

@Module
class ApplicationViewModelModule {

    @KoinViewModel(binds = [LoginScreenViewModelContract::class])
    fun provideLoginScreenViewModel(
        requestEmailCodeUseCase: RequestEmailCodeUseCase,
        signInWithGoogleUseCase: SignInWithGoogleUseCase,
        getGoogleSignInResultsStreamUseCase: GetGoogleSignInResultsStreamUseCase,
        logManager: LogManager,
    ): LoginScreenViewModelContract =
        LoginScreenViewModel(
            requestEmailCodeUseCase = requestEmailCodeUseCase,
            signInWithGoogleUseCase = signInWithGoogleUseCase,
            getGoogleSignInResultsStreamUseCase = getGoogleSignInResultsStreamUseCase,
            logManager = logManager,
        )

    @KoinViewModel(binds = [PasswordScreenViewModelContract::class])
    fun providePasswordScreenViewModel(
        @InjectedParam params: PasswordScreenViewModelContract.Params,
        signInUseCase: SignInUseCase,
        registerUseCase: RegisterUseCase,
        logManager: LogManager,
    ): PasswordScreenViewModelContract =
        PasswordScreenViewModel(
            params = params,
            signInUseCase = signInUseCase,
            registerUseCase = registerUseCase,
            logManager = logManager,
        )

    @KoinViewModel(binds = [EmailVerificationScreenViewModelContract::class])
    fun provideEmailVerificationScreenViewModel(
        @InjectedParam params: EmailVerificationScreenViewModelContract.Params,
        verifyEmailUseCase: VerifyEmailUseCase,
        requestEmailCodeUseCase: RequestEmailCodeUseCase,
        logManager: LogManager,
    ): EmailVerificationScreenViewModelContract =
        EmailVerificationScreenViewModel(
            params = params,
            verifyEmailUseCase = verifyEmailUseCase,
            requestEmailCodeUseCase = requestEmailCodeUseCase,
            logManager = logManager,
        )

    @KoinViewModel(binds = [SessionScreenViewModelContract::class])
    fun provideSessionScreenViewModel(
        getSessionStreamUseCase: GetSessionStreamUseCase,
        recoverSessionUseCase: RecoverSessionUseCase,
        restoreHouseholdUseCase: RestoreHouseholdUseCase,
        getHouseholdsStreamUseCase: GetHouseholdsStreamUseCase,
        rememberHouseholdUseCase: RememberHouseholdUseCase,
        signOutUseCase: SignOutUseCase,
        logManager: LogManager,
    ): SessionScreenViewModelContract =
        SessionScreenViewModel(
            recoverSessionUseCase = recoverSessionUseCase,
            getSessionStreamUseCase = getSessionStreamUseCase,
            restoreHouseholdUseCase = restoreHouseholdUseCase,
            getHouseholdsStreamUseCase = getHouseholdsStreamUseCase,
            rememberHouseholdUseCase = rememberHouseholdUseCase,
            signOutUseCase = signOutUseCase,
            logManager = logManager,
        )
}
