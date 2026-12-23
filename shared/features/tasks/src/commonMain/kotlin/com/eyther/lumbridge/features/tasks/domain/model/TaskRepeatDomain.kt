package com.eyther.lumbridge.features.tasks.domain.model

import kotlinx.datetime.LocalDate

/** A day a chore comes back on, and whose turn it is by then; null means anyone. */
data class TaskRepeatDomain(val date: LocalDate, val assigneeId: String?)
