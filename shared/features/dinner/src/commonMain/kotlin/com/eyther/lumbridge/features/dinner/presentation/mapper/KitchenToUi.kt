package com.eyther.lumbridge.features.dinner.presentation.mapper

import com.eyther.lumbridge.features.dinner.domain.model.IngredientDomain
import com.eyther.lumbridge.features.dinner.domain.model.KitchenDomain
import com.eyther.lumbridge.features.dinner.domain.model.MealDomain
import com.eyther.lumbridge.features.dinner.domain.model.merged
import com.eyther.lumbridge.features.dinner.presentation.model.IngredientStatusUi
import com.eyther.lumbridge.features.dinner.presentation.model.IngredientUi
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList

/** What [meal] takes for this many people, and whether each thing still has to be bought. */
internal fun KitchenDomain.toIngredients(
    meal: MealDomain,
    servings: Int,
): ImmutableList<IngredientUi> =
    meal.ingredients
        .map { ingredient ->
            IngredientUi(
                ingredient = ingredient.scaled(from = meal.serves, to = servings),
                status = when {
                    isOnList(ingredient = ingredient) -> IngredientStatusUi.ON_LIST
                    has(ingredient = ingredient) -> IngredientStatusUi.AT_HOME
                    else -> IngredientStatusUi.NEEDED
                },
            )
        }
        .toImmutableList()

internal fun KitchenDomain.toNeeds(
    meal: MealDomain,
    servings: Int,
): ImmutableList<IngredientDomain> =
    toIngredients(meal = meal, servings = servings)
        .filter { it.status == IngredientStatusUi.NEEDED }
        .map { it.ingredient }
        .merged()
        .toImmutableList()
