package com.eyther.lumbridge.features.savings.data.network.mapper

import com.eyther.lumbridge.core.data.network.mapper.toAppError
import com.eyther.lumbridge.core.domain.errors.AppError
import com.eyther.lumbridge.features.savings.domain.errors.SavingsError
import io.github.jan.supabase.postgrest.exception.PostgrestRestException

internal fun Exception.toSavingsError(): AppError {
    if (this !is PostgrestRestException || code != "P0001") return toAppError()
    return when (error) {
        "savings.not_enough" -> SavingsError.NotEnough(cause = this)
        "savings.changed" -> SavingsError.Changed(cause = this)
        "savings.not_found" -> SavingsError.NotFound(cause = this)
        "savings.too_many" -> SavingsError.TooMany(cause = this)
        "savings.not_a_member" -> SavingsError.NotAMember(cause = this)
        else -> toAppError()
    }
}
