package com.eyther.lumbridge.features.savings.domain.usecase

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.savings.domain.datasource.SavingsDataSource
import com.eyther.lumbridge.features.savings.domain.model.SavingsGoalDomain

class DeleteSavingsGoalUseCase(private val savingsDataSource: SavingsDataSource) {
    suspend operator fun invoke(goal: SavingsGoalDomain): AppResult<Unit> =
        savingsDataSource.deleteGoal(goal = goal)
}
