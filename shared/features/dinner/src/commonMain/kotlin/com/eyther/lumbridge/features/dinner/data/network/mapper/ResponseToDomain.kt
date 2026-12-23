package com.eyther.lumbridge.features.dinner.data.network.mapper

import com.eyther.lumbridge.features.dinner.data.network.model.response.DinnerDayResponse
import com.eyther.lumbridge.features.dinner.data.network.model.response.MealResponse
import com.eyther.lumbridge.features.dinner.data.network.model.response.StarterMealResponse
import com.eyther.lumbridge.features.dinner.domain.model.DinnerDayDomain
import com.eyther.lumbridge.features.dinner.domain.model.DinnerKindDomain
import com.eyther.lumbridge.features.dinner.domain.model.IngredientDomain
import com.eyther.lumbridge.features.dinner.domain.model.MealDomain
import com.eyther.lumbridge.features.dinner.domain.model.MealTagDomain
import kotlinx.datetime.LocalDate

internal fun MealResponse.toDomain(): MealDomain =
    MealDomain(
        id = id,
        starterKey = starterKey,
        name = name,
        minutes = minutes,
        serves = serves,
        ingredients = ingredients.map { IngredientDomain(name = it.name, amount = it.amount) },
        notes = notes,
        lovedBy = lovedBy.toSet(),
        version = version,
    )

internal fun StarterMealResponse.toDomain(): MealDomain =
    MealDomain(
        id = key,
        starterKey = key,
        name = name,
        minutes = minutes,
        ingredients = ingredients.map { IngredientDomain(name = it.name, amount = it.amount) },
        notes = notes,
        // A tag this version of the app does not know yet is left out.
        tags = tags.mapNotNull { tag ->
            when (tag) {
                "vegetarian" -> MealTagDomain.VEGETARIAN
                "freezes" -> MealTagDomain.FREEZES
                else -> null
            }
        },
    )

internal fun DinnerDayResponse.toDomain(): DinnerDayDomain =
    DinnerDayDomain(
        day = LocalDate.parse(day),
        kind = when (kind) {
            "leftovers" -> DinnerKindDomain.LEFTOVERS
            "away" -> DinnerKindDomain.AWAY
            else -> DinnerKindDomain.MEAL
        },
        mealId = mealId,
        starterKey = starterKey,
        title = title,
        cookId = cookId,
    )
