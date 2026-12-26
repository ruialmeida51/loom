package com.eyther.lumbridge.features.dinner.domain.datasource

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.dinner.domain.model.DinnerBookDomain
import com.eyther.lumbridge.features.dinner.domain.model.DinnerDayDomain
import com.eyther.lumbridge.features.dinner.domain.model.MealDomain
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate

interface DinnerDataSource {
    /**
     * The home's own meals and the planned days, only those within [dates] when given. Starting
     * meals are not in here.
     */
    fun stream(dates: ClosedRange<LocalDate>? = null): Flow<AppResult<DinnerBookDomain>>

    suspend fun saveMeal(meal: MealDomain): AppResult<Unit>

    suspend fun deleteMeal(meal: MealDomain): AppResult<Unit>

    /** With [onlyIfEmpty], days somebody else planned in the meantime stay as they are. */
    suspend fun plan(days: List<DinnerDayDomain>, onlyIfEmpty: Boolean): AppResult<Unit>
}
