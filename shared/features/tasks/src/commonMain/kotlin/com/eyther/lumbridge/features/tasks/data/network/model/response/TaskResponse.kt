package com.eyther.lumbridge.features.tasks.data.network.model.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class TaskResponse(
    @SerialName("id") val id: String,
    @SerialName("household_id") val householdId: String,
    @SerialName("title") val title: String,
    @SerialName("due_at") val dueAt: String?,
    @SerialName("recurrence") val recurrence: String,
    @SerialName("completed") val completed: Boolean,
    @SerialName("created_by") val createdBy: String,
    @SerialName("notification_enabled") val notificationEnabled: Boolean = true,
    @SerialName("assignee_id") val assigneeId: String? = null,
    @SerialName("rotation") val rotation: List<String> = emptyList(),
    @SerialName("repeat_months") val repeatMonths: Int? = null,
    @SerialName("repeat_day") val repeatDay: Int? = null,
)
