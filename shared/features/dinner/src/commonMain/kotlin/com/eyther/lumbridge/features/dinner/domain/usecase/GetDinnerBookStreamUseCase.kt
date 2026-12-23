package com.eyther.lumbridge.features.dinner.domain.usecase

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.domain.wrapper.getOrThrow
import com.eyther.lumbridge.core.domain.wrapper.safeCall
import com.eyther.lumbridge.features.dinner.domain.datasource.DinnerDataSource
import com.eyther.lumbridge.features.dinner.domain.datasource.StarterMealsDataSource
import com.eyther.lumbridge.features.dinner.domain.model.DinnerBookDomain
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class GetDinnerBookStreamUseCase(
    private val dinnerDataSource: DinnerDataSource,
    private val starterMealsDataSource: StarterMealsDataSource,
) {
    operator fun invoke(): Flow<AppResult<DinnerBookDomain>> =
        dinnerDataSource.stream().map { result ->
            safeCall {
                val own = result.getOrThrow()
                val changed = own.meals.mapNotNull { it.starterKey }.toSet()
                val starters = starterMealsDataSource
                    .getMeals()
                    .getOrThrow()
                    .filterNot { it.starterKey in changed }
                own.copy(meals = (own.meals + starters).sortedBy { it.name.lowercase() })
            }
        }
}
