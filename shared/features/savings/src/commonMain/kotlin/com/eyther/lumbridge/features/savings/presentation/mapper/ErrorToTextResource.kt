package com.eyther.lumbridge.features.savings.presentation.mapper

import com.eyther.lumbridge.core.domain.errors.AppError
import com.eyther.lumbridge.core.presentation.mapper.toTextResource
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.savings.domain.errors.SavingsError
import com.eyther.lumbridge.features.savings.generated.resources.Res
import com.eyther.lumbridge.features.savings.generated.resources.error_changed
import com.eyther.lumbridge.features.savings.generated.resources.error_future_date
import com.eyther.lumbridge.features.savings.generated.resources.error_invalid_amount
import com.eyther.lumbridge.features.savings.generated.resources.error_name_missing
import com.eyther.lumbridge.features.savings.generated.resources.error_not_a_member
import com.eyther.lumbridge.features.savings.generated.resources.error_not_enough
import com.eyther.lumbridge.features.savings.generated.resources.error_not_found
import com.eyther.lumbridge.features.savings.generated.resources.error_too_many

fun AppError.toSavingsTextResource(): TextResource =
    when (this) {
        is SavingsError.NameMissing ->
            TextResource.Resource(Res.string.error_name_missing)
        is SavingsError.InvalidAmount ->
            TextResource.Resource(Res.string.error_invalid_amount)
        is SavingsError.FutureDate ->
            TextResource.Resource(Res.string.error_future_date)
        is SavingsError.NotEnough ->
            TextResource.Resource(Res.string.error_not_enough)
        is SavingsError.Changed ->
            TextResource.Resource(Res.string.error_changed)
        is SavingsError.NotFound ->
            TextResource.Resource(Res.string.error_not_found)
        is SavingsError.TooMany ->
            TextResource.Resource(Res.string.error_too_many)
        is SavingsError.NotAMember ->
            TextResource.Resource(Res.string.error_not_a_member)
        else -> toTextResource()
    }
