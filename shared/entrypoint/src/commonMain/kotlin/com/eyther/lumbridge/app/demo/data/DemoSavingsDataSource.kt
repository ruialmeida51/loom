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

    override suspend fun addEntry(entry: SavingsEntryDomain) = safeCall {
        change(goalId = entry.goalId) { goal ->
            val entries = (goal.entries + entry).sortedByDescending { it.happenedOn }
            goal.copy(entries = entries)
        }
    }

    override suspend fun deleteEntry(entry: SavingsEntryDomain) = safeCall {
        change(goalId = entry.goalId) { goal ->
            goal.copy(entries = goal.entries.filterNot { it.id == entry.id })
        }
    }

    override suspend fun setSchedule(goalId: String, amountMinor: Long?) = safeCall {
        val userId = store.context.userId
        val today = today(store.context.timeZone)
        val own = amountMinor?.let {
            SavingsScheduleDomain(
                goalId = goalId,
                memberId = userId,
                amountMinor = it,
                nextOn = LocalDate(year = today.year, month = today.month, day = 1)
                    .plus(1, DateTimeUnit.MONTH),
            )
        }
        change(goalId = goalId) { goal ->
            val others = goal.schedules.filterNot { it.memberId == userId }
            goal.copy(schedules = others + listOfNotNull(own))
        }
    }

    private fun change(
        goalId: String,
        change: (goal: SavingsGoalDomain) -> SavingsGoalDomain,
    ) {
        store.savingsGoals.update { goals ->
            goals.map { if (it.id == goalId) change(it) else it }
        }
    }
}
