package com.eyther.lumbridge.features.authentication.presentation.viewmodel.contracts

import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.authentication.presentation.model.PasswordModeUi

data class PasswordState(
    val mode: PasswordModeUi = PasswordModeUi.SIGN_IN,
    val email: String = "",
    val password: String = "",
    val acceptedTerms: Boolean = false,
    val busy: Boolean = false,
    val error: TextResource? = null,
    val redirectTo: PasswordScreenViewModelContract.RedirectTo? = null,
) {

    val isNewAccount: Boolean = mode == PasswordModeUi.NEW_ACCOUNT

    private val termsAnswered: Boolean = acceptedTerms || !isNewAccount

    val canSubmit: Boolean = email.isNotBlank() && password.isNotBlank() && termsAnswered
}
