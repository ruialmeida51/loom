package com.eyther.lumbridge.features.authentication.presentation.viewmodel

import androidx.lifecycle.viewModelScope
import com.eyther.lumbridge.core.coroutines.stateflow.observeWith
import com.eyther.lumbridge.core.coroutines.stateflow.updateState
import com.eyther.lumbridge.core.domain.errors.AppError
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.features.authentication.domain.errors.AuthenticationError
import com.eyther.lumbridge.features.authentication.domain.usecase.RegisterUseCase
import com.eyther.lumbridge.features.authentication.domain.usecase.SignInUseCase
import com.eyther.lumbridge.features.authentication.presentation.mapper.toAuthenticationTextResource
import com.eyther.lumbridge.features.authentication.presentation.model.PasswordModeUi
import com.eyther.lumbridge.features.authentication.presentation.viewmodel.contracts.PasswordScreenViewModelContract
import com.eyther.lumbridge.features.authentication.presentation.viewmodel.contracts.PasswordState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

private const val TAG = "PasswordScreenViewModel"

class PasswordScreenViewModel(
    params: Params,
    private val signInUseCase: SignInUseCase,
    private val registerUseCase: RegisterUseCase,
    private val logManager: LogManager,
) : PasswordScreenViewModelContract() {

    private data class InnerInputState(
        val mode: PasswordModeUi = PasswordModeUi.SIGN_IN,
        val email: String,
        val password: String = "",
        val acceptedTerms: Boolean = false,
    )

    private val inputState = MutableStateFlow(InnerInputState(email = params.email))

    private val mutableState = MutableStateFlow(PasswordState(email = params.email))
        .observeWith(viewModelScope) { state ->
            inputState.updateState(state) { input ->
                copy(
                    mode = input.mode,
                    email = input.email,
                    password = input.password,
                    acceptedTerms = input.acceptedTerms,
                )
            }
        }

    override val state = mutableState.asStateFlow()

    override fun onModeChanged(mode: PasswordModeUi) {
        logManager.debug(TAG, "📝 onModeChanged(mode($mode))")

        if (state.value.busy) return
        inputState.update { oldState ->
            oldState.copy(
                mode = mode,
            )
        }
        clearError()
    }

    override fun onEmailChanged(value: String) {
        logManager.debug(TAG, "📝 onEmailChanged()")

        inputState.update { oldState ->
            oldState.copy(
                email = value,
            )
        }
    }

    override fun onPasswordChanged(value: String) {
        logManager.debug(TAG, "📝 onPasswordChanged()")

        inputState.update { oldState ->
            oldState.copy(
                password = value,
            )
        }
    }

    override fun onTermsAcceptedChanged(accepted: Boolean) {
        logManager.debug(TAG, "📝 onTermsAcceptedChanged(accepted($accepted))")

        inputState.update { oldState ->
            oldState.copy(
                acceptedTerms = accepted,
            )
        }
    }

    override fun onSubmit() {
        logManager.debug(TAG, "📝 onSubmit()")

        if (state.value.busy) return
        val input = inputState.value
        mutableState.update { oldState ->
            oldState.copy(
                busy = true,
                error = null,
            )
        }

        launch {
            when (input.mode) {
                PasswordModeUi.SIGN_IN -> signIn(input = input)
                PasswordModeUi.NEW_ACCOUNT -> register(input = input)
            }
        }
    }

    override fun onDismissError() {
        logManager.debug(TAG, "📝 onDismissError()")

        clearError()
    }

    private fun clearError() {
        mutableState.update { oldState ->
            oldState.copy(
                error = null,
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

    private suspend fun signIn(input: InnerInputState) {
        when (val result = signInUseCase(email = input.email, password = input.password)) {
            is AppResult.Success -> finish()
            is AppResult.Failure -> {
                if (result.error is AuthenticationError.EmailNotConfirmed) {
                    finish(
                        redirectTo = RedirectTo.VerifyEmail(
                            email = input.email.trim(),
                            codeRequested = false,
                        ),
                    )
                } else {
                    fail(error = result.error)
                }
            }
        }
    }

    private suspend fun register(input: InnerInputState) {
        val result = registerUseCase(
            email = input.email,
            password = input.password,
            acceptedTerms = input.acceptedTerms,
        )
        when (result) {
            is AppResult.Success ->
                finish(
                    redirectTo = RedirectTo.VerifyEmail(
                        email = input.email.trim(),
                        codeRequested = true,
                    ),
                )
            is AppResult.Failure -> fail(error = result.error)
        }
    }

    /** The password is forgotten as soon as it has been used. */
    private fun finish(redirectTo: RedirectTo? = null) {
        inputState.update { oldState ->
            oldState.copy(
                password = "",
            )
        }
        mutableState.update { oldState ->
            oldState.copy(
                busy = false,
                password = "",
                redirectTo = redirectTo,
            )
        }
    }

    private fun fail(error: AppError) {
        mutableState.update { oldState ->
            oldState.copy(
                busy = false,
                error = error.toAuthenticationTextResource(),
            )
        }
    }
}
