package com.eyther.lumbridge.features.savings.data.fixtures

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.savings.domain.datasource.SavingsDataSource
import com.eyther.lumbridge.features.savings.domain.model.SavingsEntryDomain
import com.eyther.lumbridge.features.savings.domain.model.SavingsGoalDomain
import kotlinx.coroutines.flow.flowOf

class SavingsFixture(var goals: List<SavingsGoalDomain>) : SavingsDataSource {
    /** Each entry that was saved, with whether it starts a monthly amount. */
    val added = mutableListOf<Pair<SavingsEntryDomain, Boolean>>()
    var sentGoal: SavingsGoalDomain? = null
        private set
    var result: AppResult<Unit> = AppResult.Success(Unit)

    override fun stream() = flowOf(AppResult.Success(goals))

    override suspend fun saveGoal(goal: SavingsGoalDomain): AppResult<Unit> {
        sentGoal = goal
        return result
    }

    override suspend fun deleteGoal(goal: SavingsGoalDomain) = result

    override suspend fun addEntry(entry: SavingsEntryDomain, monthly: Boolean): AppResult<Unit> {
        added += entry to monthly
        return result
    }

    override suspend fun deleteEntry(entry: SavingsEntryDomain) = result

    override suspend fun stopSchedule(goalId: String) = result
}
