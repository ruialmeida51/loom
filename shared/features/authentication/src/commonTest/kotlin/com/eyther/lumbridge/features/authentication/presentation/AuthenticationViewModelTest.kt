package com.eyther.lumbridge.features.authentication.presentation

import androidx.lifecycle.viewModelScope
import com.eyther.lumbridge.core.domain.errors.CommonError
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.features.authentication.data.FakeAuthenticationDataSource
import com.eyther.lumbridge.features.authentication.domain.errors.AuthenticationError
import com.eyther.lumbridge.features.authentication.domain.model.AuthenticationStateDomain
import com.eyther.lumbridge.features.authentication.domain.model.EmailCodePurposeDomain
import com.eyther.lumbridge.features.authentication.domain.usecase.GetGoogleSignInResultsStreamUseCase
import com.eyther.lumbridge.features.authentication.domain.usecase.RegisterUseCase
import com.eyther.lumbridge.features.authentication.domain.usecase.RequestEmailCodeUseCase
import com.eyther.lumbridge.features.authentication.domain.usecase.SignInUseCase
import com.eyther.lumbridge.features.authentication.domain.usecase.SignInWithGoogleUseCase
import com.eyther.lumbridge.features.authentication.domain.usecase.VerifyEmailUseCase
import com.eyther.lumbridge.features.authentication.presentation.model.PasswordModeUi
import com.eyther.lumbridge.features.authentication.presentation.viewmodel.EmailVerificationScreenViewModel
import com.eyther.lumbridge.features.authentication.presentation.viewmodel.LoginScreenViewModel
import com.eyther.lumbridge.features.authentication.presentation.viewmodel.PasswordScreenViewModel
import com.eyther.lumbridge.features.authentication.presentation.viewmodel.contracts.EmailVerificationScreenViewModelContract
import com.eyther.lumbridge.features.authentication.presentation.viewmodel.contracts.PasswordScreenViewModelContract
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class AuthenticationViewModelTest {

    private fun passwordViewModel(source: FakeAuthenticationDataSource) =
        PasswordScreenViewModel(
            params = PasswordScreenViewModelContract.Params(email = " member@example.com "),
            signInUseCase = SignInUseCase(authenticationDataSource = source),
            registerUseCase = RegisterUseCase(authenticationDataSource = source),
            logManager = LogManager(),
        )

    @Test
    fun googleSignInNeedsNoEmailInputAndCallbackFailuresStayTypedInTheViewModel() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val source = FakeAuthenticationDataSource()
        val viewModel =
            LoginScreenViewModel(
                requestEmailCodeUseCase =
                    RequestEmailCodeUseCase(authenticationDataSource = source),
                signInWithGoogleUseCase =
                    SignInWithGoogleUseCase(authenticationDataSource = source),
                getGoogleSignInResultsStreamUseCase =
                    GetGoogleSignInResultsStreamUseCase(authenticationDataSource = source),
                logManager = LogManager(),
            )
        try {
            backgroundScope.launch { viewModel.state.collect() }
            runCurrent()
            viewModel.onGoogleSignIn()
            runCurrent()
            assertEquals(1, source.googleSignInCount)
            assertEquals(0, source.signInCodeCount)
            assertFalse(viewModel.state.value.busy)
            assertEquals(AuthenticationStateDomain.SignedOut, source.stream().value)

            source.googleResults.emit(
                AppResult.Failure(AuthenticationError.GoogleSignInCancelled()),
            )
            runCurrent()
            assertNotNull(viewModel.state.value.displayError)
        } finally {
            viewModel.viewModelScope.cancel()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun unconfirmedSignInOpensVerificationAndClearsThePassword() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val source =
            FakeAuthenticationDataSource().apply {
                signInResult = AppResult.Failure(AuthenticationError.EmailNotConfirmed())
            }
        val viewModel = passwordViewModel(source = source)
        try {
            backgroundScope.launch { viewModel.state.collect() }
            viewModel.onPasswordChanged(value = "private password")
            runCurrent()
            viewModel.onSubmit()
            runCurrent()

            val redirect =
                assertIs<PasswordScreenViewModelContract.RedirectTo.VerifyEmail>(
                    viewModel.state.value.redirectTo,
                )
            assertEquals("member@example.com", redirect.email)
            assertFalse(redirect.codeRequested)
            assertEquals("", viewModel.state.value.password)
            assertNull(viewModel.state.value.error)
        } finally {
            viewModel.viewModelScope.cancel()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun invalidCredentialsStayOnTheFormAndSwitchingViewClearsTheError() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val source =
            FakeAuthenticationDataSource().apply {
                signInResult = AppResult.Failure(AuthenticationError.InvalidCredentials())
            }
        val viewModel = passwordViewModel(source = source)
        try {
            backgroundScope.launch { viewModel.state.collect() }
            viewModel.onPasswordChanged(value = "incorrect password")
            runCurrent()
            assertTrue(viewModel.state.value.canSubmit)
            viewModel.onSubmit()
            runCurrent()

            assertNotNull(viewModel.state.value.error)
            assertNull(viewModel.state.value.redirectTo)
            assertFalse(viewModel.state.value.busy)
            assertEquals(0, source.signInCodeCount)

            viewModel.onModeChanged(mode = PasswordModeUi.NEW_ACCOUNT)
            runCurrent()
            assertNull(viewModel.state.value.error)
            assertEquals("incorrect password", viewModel.state.value.password)
            assertFalse(viewModel.state.value.canSubmit)
        } finally {
            viewModel.viewModelScope.cancel()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun registrationOpensVerificationWithOnlyTheEmail() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val viewModel = passwordViewModel(source = FakeAuthenticationDataSource())
        try {
            backgroundScope.launch { viewModel.state.collect() }
            viewModel.onModeChanged(mode = PasswordModeUi.NEW_ACCOUNT)
            viewModel.onPasswordChanged(value = "private password")
            viewModel.onTermsAcceptedChanged(accepted = true)
            runCurrent()
            viewModel.onSubmit()
            runCurrent()

            val redirect =
                assertIs<PasswordScreenViewModelContract.RedirectTo.VerifyEmail>(
                    viewModel.state.value.redirectTo,
                )
            assertEquals("member@example.com", redirect.email)
            assertTrue(redirect.codeRequested)
            assertEquals("", viewModel.state.value.password)
        } finally {
            viewModel.viewModelScope.cancel()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun resendIsRateLimitedInTheViewModelAndVerificationPublishesASession() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val source = FakeAuthenticationDataSource()
        val viewModel =
            EmailVerificationScreenViewModel(
                params =
                    EmailVerificationScreenViewModelContract.Params(
                        email = "member@example.com",
                        codeRequested = false,
                    ),
                verifyEmailUseCase = VerifyEmailUseCase(authenticationDataSource = source),
                requestEmailCodeUseCase =
                    RequestEmailCodeUseCase(authenticationDataSource = source),
                logManager = LogManager(),
            )
        try {
            backgroundScope.launch { viewModel.state.collect() }
            runCurrent()
            assertFalse(viewModel.state.value.codeRequested)
            viewModel.onResendCode()
            viewModel.onResendCode()
            runCurrent()
            assertEquals(1, source.resendCount)
            assertTrue(viewModel.state.value.codeRequested)
            assertFalse(viewModel.state.value.canResend)
            viewModel.onResendCode()
            runCurrent()
            assertEquals(1, source.resendCount)

            advanceTimeBy(60_000)
            runCurrent()
            assertTrue(viewModel.state.value.canResend)
            viewModel.onCodeChanged(value = "00123")
            runCurrent()
            assertNull(source.verifiedCode)
            // The last digit sends the code by itself.
            viewModel.onCodeChanged(value = "001234")
            runCurrent()
            assertEquals("001234", source.verifiedCode)
            assertEquals("member@example.com", source.verifiedEmail)
            assertIs<AuthenticationStateDomain.Authenticated>(source.stream().value)
            assertEquals("", viewModel.state.value.code)
        } finally {
            viewModel.viewModelScope.cancel()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun signInVerificationResendsALoginCodeRatherThanASignupConfirmation() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val source = FakeAuthenticationDataSource()
        val viewModel =
            EmailVerificationScreenViewModel(
                params =
                    EmailVerificationScreenViewModelContract.Params(
                        email = "member@example.com",
                        codeRequested = false,
                        purpose = EmailCodePurposeDomain.SIGN_IN,
                    ),
                verifyEmailUseCase = VerifyEmailUseCase(authenticationDataSource = source),
                requestEmailCodeUseCase =
                    RequestEmailCodeUseCase(authenticationDataSource = source),
                logManager = LogManager(),
            )
        try {
            viewModel.onResendCode()
            runCurrent()
            assertEquals(1, source.signInCodeCount)
            assertEquals(0, source.resendCount)
        } finally {
            viewModel.viewModelScope.cancel()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun aCodeNobodyCheckedStaysAndARefusedOneIsCleared() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val source = FakeAuthenticationDataSource().apply {
            verifyError = CommonError.NoConnection()
        }
        val viewModel = EmailVerificationScreenViewModel(
            params = EmailVerificationScreenViewModelContract.Params(
                email = "member@example.com",
                codeRequested = false,
            ),
            verifyEmailUseCase = VerifyEmailUseCase(authenticationDataSource = source),
            requestEmailCodeUseCase = RequestEmailCodeUseCase(authenticationDataSource = source),
            logManager = LogManager(),
        )
        try {
            backgroundScope.launch { viewModel.state.collect() }
            runCurrent()
            viewModel.onCodeChanged(value = "001234")
            runCurrent()
            assertNotNull(viewModel.state.value.error)
            assertTrue(viewModel.state.value.canVerify)

            source.verifyError = AuthenticationError.InvalidVerificationCode()
            viewModel.onVerify()
            runCurrent()
            assertEquals("", viewModel.state.value.code)
        } finally {
            viewModel.viewModelScope.cancel()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun resendFailureDoesNotShowASuccessMessage() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val source =
            FakeAuthenticationDataSource().apply {
                resendResult = AppResult.Failure(AuthenticationError.EmailDeliveryUnavailable())
            }
        val viewModel =
            EmailVerificationScreenViewModel(
                params =
                    EmailVerificationScreenViewModelContract.Params(
                        email = "member@example.com",
                        codeRequested = false,
                    ),
                verifyEmailUseCase = VerifyEmailUseCase(authenticationDataSource = source),
                requestEmailCodeUseCase =
                    RequestEmailCodeUseCase(authenticationDataSource = source),
                logManager = LogManager(),
            )
        try {
            viewModel.onResendCode()
            runCurrent()
            assertNotNull(viewModel.state.value.error)
            assertNull(viewModel.state.value.message)
            assertTrue(viewModel.state.value.canResend)
        } finally {
            viewModel.viewModelScope.cancel()
            Dispatchers.resetMain()
        }
    }
}
