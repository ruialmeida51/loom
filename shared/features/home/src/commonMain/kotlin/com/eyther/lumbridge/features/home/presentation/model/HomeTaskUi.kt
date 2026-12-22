package com.eyther.lumbridge.features.home.presentation.model

import androidx.compose.runtime.Immutable
import com.eyther.lumbridge.features.tasks.domain.model.TaskRecurrenceDomain
import com.eyther.lumbridge.features.tasks.presentation.model.TaskDateUi

/** @param assignee Whose job it is; null when it is anyone's or they left the household. */
@Immutable
data class HomeTaskUi(
    val id: String,
    val title: String,
    val date: TaskDateUi?,
    val recurrence: TaskRecurrenceDomain = TaskRecurrenceDomain.NONE,
    val assignee: HomePersonUi? = null,
)
