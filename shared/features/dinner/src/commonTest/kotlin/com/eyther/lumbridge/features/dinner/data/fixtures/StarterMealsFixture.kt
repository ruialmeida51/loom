package com.eyther.lumbridge.features.dinner.data.fixtures

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.dinner.domain.datasource.StarterMealsDataSource
import com.eyther.lumbridge.features.dinner.domain.model.MealDomain
import kotlinx.coroutines.flow.flowOf

class StarterMealsFixture : StarterMealsDataSource {
    override fun stream() = flowOf(AppResult.Success(emptyList<MealDomain>()))
}
