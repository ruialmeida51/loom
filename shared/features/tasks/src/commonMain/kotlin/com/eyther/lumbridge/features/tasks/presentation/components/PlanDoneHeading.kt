package com.eyther.lumbridge.features.tasks.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.components.GroupHeading
import com.eyther.lumbridge.features.tasks.generated.resources.Res
import com.eyther.lumbridge.features.tasks.generated.resources.plan_done
import com.eyther.lumbridge.features.tasks.generated.resources.plan_done_clear
import org.jetbrains.compose.resources.stringResource

/** Heads the finished chores, with the way to be rid of them all when it [canClear]. */
@Composable
internal fun PlanDoneHeading(
    canClear: Boolean,
    enabled: Boolean,
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
) {
    GroupHeading(
        modifier = modifier.testTag("tasks_done"),
        text = stringResource(Res.string.plan_done),
        action = if (canClear) stringResource(Res.string.plan_done_clear) else null,
        actionEnabled = enabled,
        actionTag = "tasks_done_clear",
        onAction = onClear,
    )
}
