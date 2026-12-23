package com.eyther.lumbridge.features.dinner.domain.usecase

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.domain.wrapper.getOrThrow
import com.eyther.lumbridge.core.domain.wrapper.safeCall
import com.eyther.lumbridge.features.dinner.domain.datasource.DinnerDataSource
import com.eyther.lumbridge.features.dinner.domain.model.MealDomain

class SaveMealUseCase(private val dinnerDataSource: DinnerDataSource) {
    suspend operator fun invoke(meal: MealDomain): AppResult<Unit> = safeCall {
        dinnerDataSource.saveMeal(meal = meal.validated()).getOrThrow()
    }
}
