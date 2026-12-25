package com.eyther.lumbridge.features.tasks.domain.usecase

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.domain.wrapper.andThen
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import com.eyther.lumbridge.features.tasks.domain.datasource.TaskDataSource
import com.eyther.lumbridge.features.tasks.domain.model.TaskDomain
import com.eyther.lumbridge.features.tasks.domain.model.TaskRecurrenceDomain
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

/** Changes what [task] is and when it is due, keeping whether it is done. */
class UpdateTaskUseCase(
    private val taskDataSource: TaskDataSource,
    private val context: HouseholdContextDomain,
) {

    suspend operator fun invoke(
        task: TaskDomain,
        title: String,
        date: LocalDate?,
        time: LocalTime,
        recurrence: TaskRecurrenceDomain,
        notificationEnabled: Boolean,
        assigneeId: String?,
        takesTurns: Boolean,
        memberIds: List<String>,
    ): AppResult<TaskDomain> =
        taskFromInput(
                id = task.id,
                title = title,
                date = date,
                time = time,
                recurrence = recurrence,
                notificationEnabled = notificationEnabled,
                assigneeId = assigneeId,
                takesTurns = takesTurns,
                memberIds = memberIds,
                timeZone = context.timeZone,
                completed = task.completed,
                previous = task,
            )
            .andThen { updated ->
                when (val result = taskDataSource.updateTask(updated, previous = task)) {
                    is AppResult.Success -> AppResult.Success(updated)
                    is AppResult.Failure -> result
                }
            }
}
