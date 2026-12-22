package com.eyther.lumbridge.features.tasks.data.network.model.request

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Every field the task form edits; a null due date clears it. */
@Serializable
internal data class UpdateTaskRequest(
    @SerialName("title") val title: String,
    @SerialName("due_at") val dueAt: String?,
    @SerialName("recurrence") val recurrence: String,
    @SerialName("notification_enabled") val notificationEnabled: Boolean,
    @SerialName("assignee_id") val assigneeId: String?,
    @SerialName("rotation") val rotation: List<String>,
    @SerialName("repeat_months") val repeatMonths: Int?,
    @SerialName("repeat_day") val repeatDay: Int?,
)
