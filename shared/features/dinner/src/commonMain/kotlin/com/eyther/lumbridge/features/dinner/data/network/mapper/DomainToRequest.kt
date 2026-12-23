package com.eyther.lumbridge.features.dinner.data.network.mapper

import com.eyther.lumbridge.features.dinner.data.network.model.request.DinnerDayRequest
import com.eyther.lumbridge.features.dinner.data.network.model.request.IngredientRequest
import com.eyther.lumbridge.features.dinner.data.network.model.request.SaveMealRequest
import com.eyther.lumbridge.features.dinner.domain.model.DinnerDayDomain
import com.eyther.lumbridge.features.dinner.domain.model.DinnerKindDomain
import com.eyther.lumbridge.features.dinner.domain.model.MealDomain

internal fun MealDomain.toRequest(householdId: String): SaveMealRequest =
    SaveMealRequest(
        householdId = householdId,
        id = id,
        version = version,
        starterKey = starterKey,
        name = name,
        minutes = minutes,
        serves = serves,
        ingredients = ingredients.map { IngredientRequest(name = it.name, amount = it.amount) },
        notes = notes,
        lovedBy = lovedBy.toList(),
    )

internal fun DinnerDayDomain.toRequest(onlyIfEmpty: Boolean): DinnerDayRequest =
    DinnerDayRequest(
        day = day.toString(),
        kind = when (kind) {
            DinnerKindDomain.MEAL -> "meal"
            DinnerKindDomain.LEFTOVERS -> "leftovers"
            DinnerKindDomain.AWAY -> "away"
            null -> null
        },
        mealId = mealId,
        starterKey = starterKey,
        title = title,
        cookId = cookId,
        onlyIfEmpty = onlyIfEmpty,
    )
