package com.eyther.lumbridge.features.savings.domain.usecase

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.savings.domain.datasource.SavingsDataSource

class SetSavingsScheduleUseCase(private val savingsDataSource: SavingsDataSource) {
    suspend operator fun invoke(goalId: String, amountMinor: Long?): AppResult<Unit> =
        savingsDataSource.setSchedule(goalId = goalId, amountMinor = amountMinor)
}
