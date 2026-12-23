package com.eyther.lumbridge.features.dinner.domain.datasource

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.dinner.domain.model.MealDomain
import kotlinx.coroutines.flow.Flow

/** The meals every home starts with, in the language of the phone. */
interface StarterMealsDataSource {
    fun stream(): Flow<AppResult<List<MealDomain>>>
}
