package com.eyther.lumbridge.features.tasks.data.network.mapper

import com.eyther.lumbridge.features.tasks.data.network.model.request.CreateTaskRequest
import com.eyther.lumbridge.features.tasks.data.network.model.request.UpdateTaskRequest
import com.eyther.lumbridge.features.tasks.domain.model.TaskDomain
import com.eyther.lumbridge.features.tasks.domain.model.TaskRecurrenceDomain

internal fun TaskDomain.toRequest(
    householdId: String,
    userId: String,
): CreateTaskRequest =
    CreateTaskRequest(
        id = id,
        householdId = householdId,
        title = title,
        dueAt = dueAt?.toString(),
        recurrence = recurrence.toWire(),
        completed = completed,
        createdBy = userId,
        notificationEnabled = notificationEnabled,
        assigneeId = assigneeId,
        rotation = rotation,
        repeatMonths = recurrence.toMonths(),
        repeatDay = repeatDay,
    )

internal fun TaskDomain.toUpdateRequest(): UpdateTaskRequest =
    UpdateTaskRequest(
        title = title,
        dueAt = dueAt?.toString(),
        recurrence = recurrence.toWire(),
        notificationEnabled = notificationEnabled,
        assigneeId = assigneeId,
        rotation = rotation,
        repeatMonths = recurrence.toMonths(),
        repeatDay = repeatDay,
    )

// Installed apps from before monthly tasks only read these three, so a longer repeat is sent as
// weekly and repeat_months says what it really is.
private fun TaskRecurrenceDomain.toWire(): String =
    when (this) {
        TaskRecurrenceDomain.NONE -> "none"
        TaskRecurrenceDomain.DAILY -> "daily"
        TaskRecurrenceDomain.WEEKLY,
        TaskRecurrenceDomain.MONTHLY,
        TaskRecurrenceDomain.YEARLY -> "weekly"
    }

private fun TaskRecurrenceDomain.toMonths(): Int? =
    when (this) {
        TaskRecurrenceDomain.MONTHLY -> 1
        TaskRecurrenceDomain.YEARLY -> 12
        TaskRecurrenceDomain.NONE,
        TaskRecurrenceDomain.DAILY,
        TaskRecurrenceDomain.WEEKLY -> null
    }
