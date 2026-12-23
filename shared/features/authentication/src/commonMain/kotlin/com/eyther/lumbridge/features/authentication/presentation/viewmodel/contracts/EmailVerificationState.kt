package com.eyther.lumbridge.features.authentication.presentation.viewmodel.contracts

import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.authentication.domain.model.VerificationCodeDomain

/** @param codeRequested False when someone signs in to an address they never confirmed. */
data class EmailVerificationState(
    val email: String,
    val codeRequested: Boolean,
    val code: String = "",
    val verifying: Boolean = false,
    val resending: Boolean = false,
    val resendInSeconds: Int = 0,
    val error: TextResource? = null,
    val message: TextResource? = null,
) {

    val busy: Boolean = verifying || resending

    val canVerify: Boolean = code.length == VerificationCodeDomain.LENGTH && !busy

    val canResend: Boolean = resendInSeconds == 0 && !busy
}
