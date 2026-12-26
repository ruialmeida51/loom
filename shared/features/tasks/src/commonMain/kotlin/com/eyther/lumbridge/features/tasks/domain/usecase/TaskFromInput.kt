package com.eyther.lumbridge.features.tasks.domain.usecase

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.tasks.domain.errors.TaskError
import com.eyther.lumbridge.features.tasks.domain.model.TaskDomain
import com.eyther.lumbridge.features.tasks.domain.model.TaskRecurrenceDomain
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime

private const val MAX_TITLE_LENGTH = 160

/**
 * The task the form describes, checked the same way whether it is new or edited: a title of
 * 1–160 characters, a date for anything that repeats or reminds, and people who can take it.
 * [previous] is the task being edited.
 */
internal fun taskFromInput(
    id: String,
    title: String,
    date: LocalDate?,
    time: LocalTime,
    recurrence: TaskRecurrenceDomain,
    notificationEnabled: Boolean,
    assigneeId: String?,
    takesTurns: Boolean,
    memberIds: List<String>,
    timeZone: String,
    completed: Boolean = false,
    previous: TaskDomain? = null,
): AppResult<TaskDomain> {
    if (title.trim().length !in 1..MAX_TITLE_LENGTH) {
        return AppResult.Failure(TaskError.InvalidTitle())
    }
    if (date == null && (recurrence != TaskRecurrenceDomain.NONE || notificationEnabled))
        return AppResult.Failure(TaskError.DateRequired())
    val instant = try {
        date?.let { LocalDateTime(date = it, time = time).toInstant(TimeZone.of(timeZone)) }
    } catch (_: IllegalArgumentException) {
        return AppResult.Failure(TaskError.InvalidDateTime())
    }
    // Saving other changes in a short month must not forget that this one belongs to the 31st.
    val previousDate = previous?.dueAt?.toLocalDateTime(TimeZone.of(timeZone))?.date
    val keepsDay = previousDate == date && previous?.recurrence == recurrence
    val task = TaskDomain(
        id = id,
        title = title.trim(),
        dueAt = instant,
        recurrence = recurrence,
        completed = completed,
        notificationEnabled = notificationEnabled,
        assigneeId = assigneeId,
        rotation = TaskDomain.rotationFor(
            assigneeId = assigneeId,
            takesTurns = takesTurns,
            memberIds = memberIds,
            current = previous?.rotation.orEmpty(),
        ),
        repeatDay = when {
            !recurrence.followsTheMonth -> null
            keepsDay -> previous?.repeatDay
            else -> date?.day
        },
    )
    if (!task.hasValidPeople()) return AppResult.Failure(TaskError.InvalidAssignee())
    return AppResult.Success(task)
}
