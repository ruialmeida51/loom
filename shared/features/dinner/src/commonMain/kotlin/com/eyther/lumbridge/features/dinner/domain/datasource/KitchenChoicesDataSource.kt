package com.eyther.lumbridge.features.dinner.domain.datasource

import com.eyther.lumbridge.features.dinner.domain.model.KitchenChoicesDomain
import kotlinx.coroutines.flow.Flow

/** Every page of Dinner agrees on these for the day. */
interface KitchenChoicesDataSource {
    fun stream(): Flow<KitchenChoicesDomain>

    fun setAtHome(ingredientKey: String, atHome: Boolean)

    fun setServings(mealKey: String, servings: Int)
}
