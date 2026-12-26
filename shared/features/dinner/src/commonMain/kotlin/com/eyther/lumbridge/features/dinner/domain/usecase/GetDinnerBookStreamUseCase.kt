package com.eyther.lumbridge.features.dinner.domain.usecase

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.domain.wrapper.getOrThrow
import com.eyther.lumbridge.core.domain.wrapper.safeCall
import com.eyther.lumbridge.features.dinner.domain.datasource.DinnerDataSource
import com.eyther.lumbridge.features.dinner.domain.datasource.StarterMealsDataSource
import com.eyther.lumbridge.features.dinner.domain.model.DinnerBookDomain
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.datetime.LocalDate

class GetDinnerBookStreamUseCase(
    private val dinnerDataSource: DinnerDataSource,
    private val starterMealsDataSource: StarterMealsDataSource,
) {
    /** Every planned day, or only those within [dates]. */
    operator fun invoke(
        dates: ClosedRange<LocalDate>? = null,
    ): Flow<AppResult<DinnerBookDomain>> =
        combine(
            dinnerDataSource.stream(dates = dates),
            starterMealsDataSource.stream(),
        ) { book, starterMeals ->
            safeCall {
                val own = book.getOrThrow()
                val changed = own.meals.mapNotNull { it.starterKey }.toSet()
                val starters = starterMeals.getOrThrow().filterNot { it.starterKey in changed }
                own.copy(meals = (own.meals + starters).sortedBy { it.name.lowercase() })
            }
        }
}
