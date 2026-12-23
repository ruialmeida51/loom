package com.eyther.lumbridge.features.authentication.domain.model

/** The emailed code. Its length matches `otp_length` in the backend's email settings. */
object VerificationCodeDomain {
    const val LENGTH = 6
}
