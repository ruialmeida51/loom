package com.eyther.lumbridge.features.dinner.domain.usecase

import com.eyther.lumbridge.features.dinner.domain.datasource.KitchenChoicesDataSource

class SetMealServingsUseCase(
    private val kitchenChoicesDataSource: KitchenChoicesDataSource,
) {
    operator fun invoke(mealKey: String, servings: Int) {
        kitchenChoicesDataSource.setServings(mealKey = mealKey, servings = servings)
    }
}
