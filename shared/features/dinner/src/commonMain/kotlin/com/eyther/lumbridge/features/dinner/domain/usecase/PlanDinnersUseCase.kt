package com.eyther.lumbridge.features.dinner.domain.usecase

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.dinner.domain.datasource.DinnerDataSource
import com.eyther.lumbridge.features.dinner.domain.model.DinnerDayDomain

class PlanDinnersUseCase(private val dinnerDataSource: DinnerDataSource) {
    suspend operator fun invoke(
        days: List<DinnerDayDomain>,
        onlyIfEmpty: Boolean,
    ): AppResult<Unit> =
        dinnerDataSource.plan(days = days, onlyIfEmpty = onlyIfEmpty)
}
