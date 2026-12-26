package com.eyther.lumbridge.features.tasks.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import com.eyther.lumbridge.core.presentation.components.DestructiveButton
import com.eyther.lumbridge.core.presentation.components.LoomSecondaryButton
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.tasks.generated.resources.Res
import com.eyther.lumbridge.features.tasks.generated.resources.task_delete_action
import com.eyther.lumbridge.features.tasks.generated.resources.tasks_delete_selected
import com.eyther.lumbridge.features.tasks.generated.resources.tasks_mark_done
import org.jetbrains.compose.resources.stringResource

/** What can be done with the chosen chores, side by side below the list. */
@Composable
internal fun TaskSelectionActions(
    count: Int,
    canComplete: Boolean,
    completing: Boolean,
    error: TextResource?,
    onComplete: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = LoomSpacing.content, vertical = LoomSpacing.medium),
        verticalArrangement = Arrangement.spacedBy(LoomSpacing.small),
    ) {
        error?.let { message ->
            Text(
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                text = message.getString(),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(LoomSpacing.small),
        ) {
            LoomSecondaryButton(
                modifier = Modifier.weight(1f).fillMaxHeight().testTag("tasks_mark_done"),
                text = stringResource(Res.string.tasks_mark_done),
                enabled = canComplete,
                loading = completing,
                onClick = onComplete,
            )
            DestructiveButton(
                modifier = Modifier.weight(1f).fillMaxHeight().testTag("tasks_delete_selected"),
                text = if (count == 0) {
                    stringResource(Res.string.task_delete_action)
                } else {
                    stringResource(Res.string.tasks_delete_selected, count)
                },
                enabled = count > 0 && !completing,
                filled = true,
                onClick = onRemove,
            )
        }
    }
}
