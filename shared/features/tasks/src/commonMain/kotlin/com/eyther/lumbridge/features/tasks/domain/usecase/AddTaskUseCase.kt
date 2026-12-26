package com.eyther.lumbridge.features.tasks.domain.usecase

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.domain.wrapper.andThen
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import com.eyther.lumbridge.features.tasks.domain.datasource.TaskDataSource
import com.eyther.lumbridge.features.tasks.domain.model.TaskDomain
import com.eyther.lumbridge.features.tasks.domain.model.TaskRecurrenceDomain
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

class AddTaskUseCase(
    private val taskDataSource: TaskDataSource,
    private val context: HouseholdContextDomain,
) {

    /** @param id Stays the same when trying again, so a lost answer never adds it twice. */
    suspend operator fun invoke(
        id: String,
        title: String,
        date: LocalDate?,
        time: LocalTime,
        recurrence: TaskRecurrenceDomain,
        notificationEnabled: Boolean = false,
        assigneeId: String? = null,
        takesTurns: Boolean = false,
        memberIds: List<String> = emptyList(),
    ): AppResult<TaskDomain> =
        taskFromInput(
                id = id,
                title = title,
                date = date,
                time = time,
                recurrence = recurrence,
                notificationEnabled = notificationEnabled,
                assigneeId = assigneeId,
                takesTurns = takesTurns,
                memberIds = memberIds,
                timeZone = context.timeZone,
            )
            .andThen { task ->
                when (val result = taskDataSource.addTask(task)) {
                    is AppResult.Success -> AppResult.Success(task)
                    is AppResult.Failure -> result
                }
            }
}
