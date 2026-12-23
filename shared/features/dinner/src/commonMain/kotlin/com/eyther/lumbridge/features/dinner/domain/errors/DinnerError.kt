package com.eyther.lumbridge.features.dinner.domain.errors

import com.eyther.lumbridge.core.domain.errors.AppError

sealed class DinnerError(cause: Throwable? = null) : AppError(cause) {
    class NameMissing(cause: Throwable? = null) : DinnerError(cause)

    class InvalidIngredient(cause: Throwable? = null) : DinnerError(cause)

    class InvalidPlan(cause: Throwable? = null) : DinnerError(cause)

    class Changed(cause: Throwable? = null) : DinnerError(cause)

    class NotFound(cause: Throwable? = null) : DinnerError(cause)

    class TooMany(cause: Throwable? = null) : DinnerError(cause)

    class NotAMember(cause: Throwable? = null) : DinnerError(cause)
}
