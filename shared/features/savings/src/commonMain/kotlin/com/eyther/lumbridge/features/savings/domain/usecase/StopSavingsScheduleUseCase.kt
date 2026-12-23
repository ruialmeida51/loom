package com.eyther.lumbridge.features.savings.domain.usecase

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.savings.domain.datasource.SavingsDataSource

class StopSavingsScheduleUseCase(private val savingsDataSource: SavingsDataSource) {
    suspend operator fun invoke(goalId: String): AppResult<Unit> =
        savingsDataSource.stopSchedule(goalId = goalId)
}
