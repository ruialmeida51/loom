package com.eyther.lumbridge.features.savings.domain.datasource

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.savings.domain.model.SavingsEntryDomain
import com.eyther.lumbridge.features.savings.domain.model.SavingsGoalDomain
import kotlinx.coroutines.flow.Flow

interface SavingsDataSource {
    /** Every goal of the home, oldest first. */
    fun stream(): Flow<AppResult<List<SavingsGoalDomain>>>

    suspend fun saveGoal(goal: SavingsGoalDomain): AppResult<Unit>

    suspend fun deleteGoal(goal: SavingsGoalDomain): AppResult<Unit>

    /** With [monthly], the signed-in person also adds the same amount every month from now on. */
    suspend fun addEntry(entry: SavingsEntryDomain, monthly: Boolean): AppResult<Unit>

    suspend fun deleteEntry(entry: SavingsEntryDomain): AppResult<Unit>

    /** Sets what the signed-in person adds each month, or stops it with null. */
    suspend fun setSchedule(goalId: String, amountMinor: Long?): AppResult<Unit>
}
