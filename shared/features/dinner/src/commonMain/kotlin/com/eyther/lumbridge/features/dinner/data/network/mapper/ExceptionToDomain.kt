package com.eyther.lumbridge.features.dinner.data.network.mapper

import com.eyther.lumbridge.core.data.network.mapper.toAppError
import com.eyther.lumbridge.core.domain.errors.AppError
import com.eyther.lumbridge.features.dinner.domain.errors.DinnerError
import io.github.jan.supabase.postgrest.exception.PostgrestRestException

internal fun Exception.toDinnerError(): AppError {
    if (this !is PostgrestRestException || code != "P0001") return toAppError()
    return when (error) {
        "dinner.invalid_ingredient" -> DinnerError.InvalidIngredient(cause = this)
        "dinner.invalid_plan" -> DinnerError.InvalidPlan(cause = this)
        "dinner.changed" -> DinnerError.Changed(cause = this)
        "dinner.not_found" -> DinnerError.NotFound(cause = this)
        "dinner.too_many" -> DinnerError.TooMany(cause = this)
        "dinner.not_a_member" -> DinnerError.NotAMember(cause = this)
        else -> toAppError()
    }
}
