package com.eyther.lumbridge.features.admin.domain.errors

import com.eyther.lumbridge.core.domain.errors.AppError

sealed class AdminError(cause: Throwable? = null) : AppError(cause) {
    /** The server keeps the list of administrators; this account is not on it. */
    class AccessDenied(cause: Throwable? = null) : AdminError(cause)
}
