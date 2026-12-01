package com.eyther.lumbridge.features.tasks.domain.usecase

import com.eyther.lumbridge.core.domain.newId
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

    suspend operator fun invoke(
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
                id = newId(),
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
