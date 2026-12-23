package com.eyther.lumbridge.features.authentication.presentation.viewmodel.contracts

import androidx.compose.runtime.Stable
import com.eyther.lumbridge.core.viewmodel.LoomViewModel
import com.eyther.lumbridge.features.authentication.presentation.model.PasswordModeUi
import kotlinx.coroutines.flow.StateFlow

abstract class PasswordScreenViewModelContract : LoomViewModel() {

    @Stable
    sealed interface RedirectTo {
        @Stable
        data class VerifyEmail(val email: String, val codeRequested: Boolean) : RedirectTo
    }

    data class Params(val email: String)

    abstract val state: StateFlow<PasswordState>

    abstract fun onModeChanged(mode: PasswordModeUi)

    abstract fun onEmailChanged(value: String)

    abstract fun onPasswordChanged(value: String)

    abstract fun onTermsAcceptedChanged(accepted: Boolean)

    abstract fun onSubmit()

    abstract fun onDismissError()

    abstract fun onRedirectHandled()
}
