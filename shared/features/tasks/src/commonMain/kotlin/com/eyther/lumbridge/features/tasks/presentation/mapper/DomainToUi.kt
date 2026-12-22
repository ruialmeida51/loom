package com.eyther.lumbridge.features.tasks.presentation.mapper

import androidx.compose.runtime.Composable
import com.eyther.lumbridge.features.tasks.domain.model.TaskRecurrenceDomain
import com.eyther.lumbridge.features.tasks.generated.resources.Res
import com.eyther.lumbridge.features.tasks.generated.resources.task_every_day
import com.eyther.lumbridge.features.tasks.generated.resources.task_every_month
import com.eyther.lumbridge.features.tasks.generated.resources.task_every_week
import com.eyther.lumbridge.features.tasks.generated.resources.task_every_year
import com.eyther.lumbridge.features.tasks.generated.resources.token_daily
import com.eyther.lumbridge.features.tasks.generated.resources.token_monthly
import com.eyther.lumbridge.features.tasks.generated.resources.token_no_repeat
import com.eyther.lumbridge.features.tasks.generated.resources.token_weekly
import com.eyther.lumbridge.features.tasks.generated.resources.token_yearly
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun taskRecurrenceLabel(value: TaskRecurrenceDomain): String =
    stringResource(
        when (value) {
            TaskRecurrenceDomain.NONE -> Res.string.token_no_repeat
            TaskRecurrenceDomain.DAILY -> Res.string.token_daily
            TaskRecurrenceDomain.WEEKLY -> Res.string.token_weekly
            TaskRecurrenceDomain.MONTHLY -> Res.string.token_monthly
            TaskRecurrenceDomain.YEARLY -> Res.string.token_yearly
        },
    )

/** How often something repeats, to use inside a sentence; null when it does not. */
@Composable
internal fun taskRepeatText(value: TaskRecurrenceDomain): String? =
    when (value) {
        TaskRecurrenceDomain.NONE -> null
        TaskRecurrenceDomain.DAILY -> stringResource(Res.string.task_every_day)
        TaskRecurrenceDomain.WEEKLY -> stringResource(Res.string.task_every_week)
        TaskRecurrenceDomain.MONTHLY -> stringResource(Res.string.task_every_month)
        TaskRecurrenceDomain.YEARLY -> stringResource(Res.string.task_every_year)
    }
