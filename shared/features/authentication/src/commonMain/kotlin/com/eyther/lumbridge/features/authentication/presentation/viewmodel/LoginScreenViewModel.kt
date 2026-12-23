package com.eyther.lumbridge.features.authentication.presentation.viewmodel

import androidx.lifecycle.viewModelScope
import com.eyther.lumbridge.core.coroutines.stateflow.observeWith
import com.eyther.lumbridge.core.coroutines.stateflow.updateState
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.features.authentication.domain.model.EmailCodePurposeDomain
import com.eyther.lumbridge.features.authentication.domain.usecase.GetGoogleSignInResultsStreamUseCase
import com.eyther.lumbridge.features.authentication.domain.usecase.RequestEmailCodeUseCase
import com.eyther.lumbridge.features.authentication.domain.usecase.SignInWithGoogleUseCase
import com.eyther.lumbridge.features.authentication.presentation.mapper.toAuthenticationTextResource
import com.eyther.lumbridge.features.authentication.presentation.viewmodel.contracts.LoginScreenViewModelContract
import com.eyther.lumbridge.features.authentication.presentation.viewmodel.contracts.LoginState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

private const val TAG = "LoginScreenViewModel"

class LoginScreenViewModel(
    private val requestEmailCodeUseCase: RequestEmailCodeUseCase,
    private val signInWithGoogleUseCase: SignInWithGoogleUseCase,
    private val getGoogleSignInResultsStreamUseCase: GetGoogleSignInResultsStreamUseCase,
    private val logManager: LogManager,
) : LoginScreenViewModelContract() {

    private data class InnerInputState(val email: String = "")

    private val inputState = MutableStateFlow(InnerInputState())

    private val mutableState = MutableStateFlow(LoginState())
        .observeWith(viewModelScope) { state ->
            inputState.updateState(state) { input ->
                copy(
                    email = input.email,
                )
            }
        }
        .observeWith(viewModelScope) { state ->
            getGoogleSignInResultsStreamUseCase().updateState(state) { result ->
                when (result) {
                    is AppResult.Success -> copy(
                        googleError = null,
                    )
                    is AppResult.Failure -> copy(
                        googleError = result.error.toAuthenticationTextResource(),
                    )
                }
            }
        }

    override val state = mutableState.asStateFlow()

    override fun onEmailChanged(value: String) {
        logManager.debug(TAG, "📝 onEmailChanged()")

        inputState.update { oldState ->
            oldState.copy(
                email = value,
            )
        }
    }

    override fun onUsePassword() {
        logManager.debug(TAG, "📝 onUsePassword()")

        if (state.value.busy) return
        mutableState.update { oldState ->
            oldState.copy(
                error = null,
                googleError = null,
                redirectTo = RedirectTo.Password(email = oldState.email.trim()),
            )
        }
    }

    override fun onRequestEmailCode() {
        logManager.debug(TAG, "📝 onRequestEmailCode()")

        if (state.value.busy) return
        val email = inputState.value.email.trim()
        mutableState.update { oldState ->
            oldState.copy(
                requestingCode = true,
                error = null,
                googleError = null,
            )
        }

        launch {
            val result = requestEmailCodeUseCase(
                email = email,
                purpose = EmailCodePurposeDomain.SIGN_IN,
            )
            mutableState.update { oldState ->
                when (result) {
                    is AppResult.Success -> oldState.copy(
                        requestingCode = false,
                        redirectTo = RedirectTo.VerifyEmail(
                            email = email,
                            codeRequested = true,
                            purpose = EmailCodePurposeDomain.SIGN_IN,
                        ),
                    )
                    is AppResult.Failure -> oldState.copy(
                        requestingCode = false,
                        error = result.error.toAuthenticationTextResource(),
                    )
                }
            }
        }
    }

    override fun onGoogleSignIn() {
        logManager.debug(TAG, "📝 onGoogleSignIn()")

        if (state.value.busy) return
        mutableState.update { oldState ->
            oldState.copy(
                startingGoogle = true,
                error = null,
                googleError = null,
            )
        }

        launch {
            val result = signInWithGoogleUseCase()
            mutableState.update { oldState ->
                when (result) {
                    is AppResult.Success -> oldState.copy(
                        startingGoogle = false,
                    )
                    is AppResult.Failure -> oldState.copy(
                        startingGoogle = false,
                        googleError = result.error.toAuthenticationTextResource(),
                    )
                }
            }
        }
    }

    override fun onDismissError() {
        logManager.debug(TAG, "📝 onDismissError()")

        mutableState.update { oldState ->
            oldState.copy(
                error = null,
                googleError = null,
            )
        }
    }

    override fun onRedirectHandled() {
        logManager.debug(TAG, "📝 onRedirectHandled()")

        mutableState.update { oldState ->
            oldState.copy(
                redirectTo = null,
            )
        }
    }
}
