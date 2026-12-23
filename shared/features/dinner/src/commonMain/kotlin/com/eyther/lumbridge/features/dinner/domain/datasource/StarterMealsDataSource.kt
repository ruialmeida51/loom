package com.eyther.lumbridge.features.dinner.domain.datasource

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.dinner.domain.model.MealDomain

/** The meals every home starts with, in the language of the phone. */
interface StarterMealsDataSource {
    suspend fun getMeals(): AppResult<List<MealDomain>>
}
