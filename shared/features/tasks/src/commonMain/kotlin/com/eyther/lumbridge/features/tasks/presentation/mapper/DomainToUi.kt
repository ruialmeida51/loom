package com.eyther.lumbridge.features.tasks.presentation.mapper

import androidx.compose.runtime.Composable
import com.eyther.lumbridge.features.tasks.domain.model.TaskRecurrenceDomain
import com.eyther.lumbridge.features.tasks.generated.resources.Res
import com.eyther.lumbridge.features.tasks.generated.resources.task_every_day
import com.eyther.lumbridge.features.tasks.generated.resources.task_every_month
import com.eyther.lumbridge.features.tasks.generated.resources.task_every_week
import com.eyther.lumbridge.features.tasks.generated.resources.task_every_year
import com.eyther.lumbridge.features.tasks.generated.resources.task_never
import com.eyther.lumbridge.features.tasks.generated.resources.task_once
import org.jetbrains.compose.resources.stringResource

/** How often something repeats, as an answer: Never, or Every week. */
@Composable
internal fun taskRecurrenceLabel(value: TaskRecurrenceDomain): String =
    if (value == TaskRecurrenceDomain.NONE) stringResource(Res.string.task_never)
    else taskRepeatText(value).replaceFirstChar { it.uppercase() }

/** How often something repeats, to use inside a sentence. */
@Composable
internal fun taskRepeatText(value: TaskRecurrenceDomain): String =
    stringResource(
        when (value) {
            TaskRecurrenceDomain.NONE -> Res.string.task_once
            TaskRecurrenceDomain.DAILY -> Res.string.task_every_day
            TaskRecurrenceDomain.WEEKLY -> Res.string.task_every_week
            TaskRecurrenceDomain.MONTHLY -> Res.string.task_every_month
            TaskRecurrenceDomain.YEARLY -> Res.string.task_every_year
        },
    )
