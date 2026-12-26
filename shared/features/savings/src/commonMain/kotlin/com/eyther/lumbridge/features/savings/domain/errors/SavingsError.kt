package com.eyther.lumbridge.features.savings.domain.errors

import com.eyther.lumbridge.core.domain.errors.AppError

sealed class SavingsError(cause: Throwable? = null) : AppError(cause) {
    class NameMissing(cause: Throwable? = null) : SavingsError(cause)

    class InvalidAmount(cause: Throwable? = null) : SavingsError(cause)

    class FutureDate(cause: Throwable? = null) : SavingsError(cause)

    class NotEnough(cause: Throwable? = null) : SavingsError(cause)

    class Changed(cause: Throwable? = null) : SavingsError(cause)

    class NotFound(cause: Throwable? = null) : SavingsError(cause)

    class TooMany(cause: Throwable? = null) : SavingsError(cause)

    class NotAMember(cause: Throwable? = null) : SavingsError(cause)
}
