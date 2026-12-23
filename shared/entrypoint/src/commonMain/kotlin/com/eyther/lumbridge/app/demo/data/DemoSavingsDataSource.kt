package com.eyther.lumbridge.app.demo.data

import com.eyther.lumbridge.core.domain.today
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.domain.wrapper.safeCall
import com.eyther.lumbridge.features.savings.domain.datasource.SavingsDataSource
import com.eyther.lumbridge.features.savings.domain.model.SavingsEntryDomain
import com.eyther.lumbridge.features.savings.domain.model.SavingsGoalDomain
import com.eyther.lumbridge.features.savings.domain.model.SavingsScheduleDomain
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus

class DemoSavingsDataSource(private val store: DemoHouseholdStore) : SavingsDataSource {
    override fun stream() = store.savingsGoals.map { AppResult.Success(it) }

    override suspend fun saveGoal(goal: SavingsGoalDomain) = safeCall {
        val saved = goal.copy(version = goal.version + 1)
        store.savingsGoals.update { goals -> goals.replacing(item = saved) { it.id == goal.id } }
    }

    override suspend fun deleteGoal(goal: SavingsGoalDomain) = safeCall {
        store.savingsGoals.update { goals -> goals.filterNot { it.id == goal.id } }
    }

    override suspend fun addEntry(entry: SavingsEntryDomain, monthly: Boolean) = safeCall {
        changeGoal(goalId = entry.goalId) { goal ->
            val entries = (listOf(entry) + goal.entries).sortedByDescending { it.happenedOn }
            val added = goal.copy(entries = entries)
            if (monthly) added.withSchedule(amountMinor = entry.amountMinor) else added
        }
    }

    override suspend fun deleteEntry(entry: SavingsEntryDomain) = safeCall {
        changeGoal(goalId = entry.goalId) { goal ->
            goal.copy(entries = goal.entries.filterNot { it.id == entry.id })
        }
    }

    override suspend fun setSchedule(goalId: String, amountMinor: Long?) = safeCall {
        changeGoal(goalId = goalId) { goal -> goal.withSchedule(amountMinor = amountMinor) }
    }

    private fun SavingsGoalDomain.withSchedule(amountMinor: Long?): SavingsGoalDomain {
        val userId = store.context.userId
        val today = today(store.context.timeZone)
        val own = amountMinor?.let {
            SavingsScheduleDomain(
                goalId = id,
                memberId = userId,
                amountMinor = it,
                nextOn = LocalDate(year = today.year, month = today.month, day = 1)
                    .plus(1, DateTimeUnit.MONTH),
            )
        }
        return copy(
            schedules = schedules.filterNot { it.memberId == userId } + listOfNotNull(own),
        )
    }

    private fun changeGoal(
        goalId: String,
        change: (goal: SavingsGoalDomain) -> SavingsGoalDomain,
    ) {
        store.savingsGoals.update { goals ->
            goals.map { if (it.id == goalId) change(it) else it }
        }
    }
}
