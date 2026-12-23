package com.eyther.lumbridge.features.savings.domain.usecase

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.savings.domain.datasource.SavingsDataSource
import com.eyther.lumbridge.features.savings.domain.model.SavingsGoalDomain
import kotlinx.coroutines.flow.Flow

class GetSavingsGoalsStreamUseCase(private val savingsDataSource: SavingsDataSource) {
    operator fun invoke(): Flow<AppResult<List<SavingsGoalDomain>>> = savingsDataSource.stream()
}
