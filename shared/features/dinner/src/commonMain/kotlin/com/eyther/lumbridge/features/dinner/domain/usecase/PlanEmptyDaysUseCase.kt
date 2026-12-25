package com.eyther.lumbridge.features.dinner.domain.usecase

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.domain.wrapper.getOrNull
import com.eyther.lumbridge.features.dinner.domain.datasource.DinnerDataSource
import com.eyther.lumbridge.features.dinner.domain.model.DinnerBookDomain
import com.eyther.lumbridge.features.dinner.domain.model.DinnerDayDomain
import kotlinx.coroutines.flow.first

/** Plans the days nobody else planned in the meantime. */
class PlanEmptyDaysUseCase(private val dinnerDataSource: DinnerDataSource) {
    /** False when somebody else was first on every one of the [days]. */
    suspend operator fun invoke(days: List<DinnerDayDomain>): AppResult<Boolean> =
        when (val planned = dinnerDataSource.plan(days = days, onlyIfEmpty = true)) {
            is AppResult.Failure -> planned
            is AppResult.Success -> {
                val book = dinnerDataSource.stream().first().getOrNull()
                AppResult.Success(book == null || days.any { book.has(day = it) })
            }
        }

    private fun DinnerBookDomain.has(day: DinnerDayDomain): Boolean {
        val found = day(date = day.day) ?: return false
        return found.kind == day.kind &&
            found.cookId == day.cookId &&
            found.title == day.title.trim()
    }
}
