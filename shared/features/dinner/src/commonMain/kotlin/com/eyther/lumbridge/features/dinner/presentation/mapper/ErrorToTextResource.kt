package com.eyther.lumbridge.features.dinner.presentation.mapper

import com.eyther.lumbridge.core.domain.errors.AppError
import com.eyther.lumbridge.core.presentation.mapper.toTextResource
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.dinner.domain.errors.DinnerError
import com.eyther.lumbridge.features.dinner.generated.resources.Res
import com.eyther.lumbridge.features.dinner.generated.resources.error_changed
import com.eyther.lumbridge.features.dinner.generated.resources.error_invalid_ingredient
import com.eyther.lumbridge.features.dinner.generated.resources.error_invalid_plan
import com.eyther.lumbridge.features.dinner.generated.resources.error_name_missing
import com.eyther.lumbridge.features.dinner.generated.resources.error_not_a_member
import com.eyther.lumbridge.features.dinner.generated.resources.error_not_found
import com.eyther.lumbridge.features.dinner.generated.resources.error_too_many

fun AppError.toDinnerTextResource(): TextResource =
    when (this) {
        is DinnerError.NameMissing ->
            TextResource.Resource(Res.string.error_name_missing)
        is DinnerError.InvalidIngredient ->
            TextResource.Resource(Res.string.error_invalid_ingredient)
        is DinnerError.InvalidPlan ->
            TextResource.Resource(Res.string.error_invalid_plan)
        is DinnerError.Changed ->
            TextResource.Resource(Res.string.error_changed)
        is DinnerError.NotFound ->
            TextResource.Resource(Res.string.error_not_found)
        is DinnerError.TooMany ->
            TextResource.Resource(Res.string.error_too_many)
        is DinnerError.NotAMember ->
            TextResource.Resource(Res.string.error_not_a_member)
        else -> toTextResource()
    }
