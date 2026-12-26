package com.eyther.lumbridge.features.tasks.presentation.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.components.GroupHeading
import com.eyther.lumbridge.core.presentation.components.HeaderLink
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
    Row(
        modifier = modifier.fillMaxWidth().testTag("tasks_done"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        GroupHeading(
            modifier = Modifier.weight(1f),
            text = stringResource(Res.string.plan_done),
        )
        if (canClear)
            HeaderLink(
                modifier = Modifier.testTag("tasks_done_clear"),
                text = stringResource(Res.string.plan_done_clear),
                enabled = enabled,
                onClick = onClear,
            )
    }
}
