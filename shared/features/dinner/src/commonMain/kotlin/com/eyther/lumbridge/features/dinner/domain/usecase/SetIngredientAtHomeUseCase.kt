package com.eyther.lumbridge.features.dinner.domain.usecase

import com.eyther.lumbridge.features.dinner.domain.datasource.AtHomeIngredientsDataSource
import com.eyther.lumbridge.features.dinner.domain.model.IngredientDomain

class SetIngredientAtHomeUseCase(
    private val atHomeIngredientsDataSource: AtHomeIngredientsDataSource,
) {
    operator fun invoke(ingredient: IngredientDomain, atHome: Boolean) {
        atHomeIngredientsDataSource.setAtHome(ingredientKey = ingredient.key, atHome = atHome)
    }
}
