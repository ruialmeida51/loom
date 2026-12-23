package com.eyther.lumbridge.features.dinner.domain.usecase

import com.eyther.lumbridge.features.dinner.domain.datasource.KitchenChoicesDataSource
import com.eyther.lumbridge.features.dinner.domain.model.IngredientDomain

class SetIngredientAtHomeUseCase(
    private val kitchenChoicesDataSource: KitchenChoicesDataSource,
) {
    operator fun invoke(ingredient: IngredientDomain, atHome: Boolean) {
        kitchenChoicesDataSource.setAtHome(ingredientKey = ingredient.key, atHome = atHome)
    }
}
