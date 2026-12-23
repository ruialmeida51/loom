package com.eyther.lumbridge.features.dinner.presentation.mapper

import com.eyther.lumbridge.features.dinner.domain.model.IngredientDomain
import com.eyther.lumbridge.features.dinner.domain.model.KitchenDomain
import com.eyther.lumbridge.features.dinner.domain.model.MealDomain
import com.eyther.lumbridge.features.dinner.domain.model.merged
import com.eyther.lumbridge.features.dinner.presentation.model.IngredientStatusUi
import com.eyther.lumbridge.features.dinner.presentation.model.IngredientUi
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList

/** What [meal] takes for everyone eating, and whether each thing still has to be bought. */
internal fun KitchenDomain.toIngredients(meal: MealDomain): ImmutableList<IngredientUi> =
    meal.ingredients
        .map { ingredient ->
            IngredientUi(
                ingredient = ingredient.scaled(from = meal.serves, to = servingsOf(meal = meal)),
                status = when {
                    isOnList(ingredient = ingredient) -> IngredientStatusUi.ON_LIST
                    isAtHome(ingredient = ingredient) -> IngredientStatusUi.AT_HOME
                    else -> IngredientStatusUi.NEEDED
                },
            )
        }
        .toImmutableList()

internal fun KitchenDomain.toNeeds(meal: MealDomain): ImmutableList<IngredientDomain> =
    toIngredients(meal = meal)
        .filter { it.status == IngredientStatusUi.NEEDED }
        .map { it.ingredient }
        .merged()
        .toImmutableList()
