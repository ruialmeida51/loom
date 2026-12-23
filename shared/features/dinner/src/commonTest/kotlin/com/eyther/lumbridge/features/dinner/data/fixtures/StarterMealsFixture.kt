package com.eyther.lumbridge.features.dinner.data.fixtures

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.dinner.domain.datasource.StarterMealsDataSource
import com.eyther.lumbridge.features.dinner.domain.model.MealDomain

class StarterMealsFixture : StarterMealsDataSource {
    override suspend fun getMeals() = AppResult.Success(emptyList<MealDomain>())
}
