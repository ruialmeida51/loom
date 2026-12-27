package com.eyther.lumbridge.features.tasks.presentation.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.components.HeaderLink
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.layout.HeadingAction
import com.eyther.lumbridge.core.presentation.components.layout.RootHeading
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.tasks.generated.resources.Res
import com.eyther.lumbridge.features.tasks.generated.resources.task_select_action
import com.eyther.lumbridge.features.tasks.generated.resources.tasks_select_all
import com.eyther.lumbridge.features.tasks.generated.resources.tasks_select_none
import com.eyther.lumbridge.features.tasks.generated.resources.tasks_select_stop
import com.eyther.lumbridge.features.tasks.generated.resources.tasks_selected
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/** Takes the place of the Plan title while chores are being chosen; it does not scroll away. */
@Composable
internal fun TaskSelectionHeading(
    count: Int,
    allSelected: Boolean,
    enabled: Boolean,
    onClose: () -> Unit,
    onSelectAll: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            // The icon has its own padding, so it lines up with the content below.
            .padding(
                start = LoomSpacing.extraSmall,
                top = LoomSpacing.content,
                end = LoomSpacing.content,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        HeadingAction(
            modifier = Modifier.testTag("tasks_selection_close"),
            glyph = Glyph.CLOSE,
            label = stringResource(Res.string.tasks_select_stop),
            enabled = enabled,
            onClick = onClose,
        )
        RootHeading(
            modifier = Modifier.weight(1f),
            title = if (count == 0) {
                stringResource(Res.string.task_select_action)
            } else {
                pluralStringResource(Res.plurals.tasks_selected, count, count)
            },
        ) {
            HeaderLink(
                modifier = Modifier.testTag("tasks_select_all"),
                text = stringResource(
                    if (allSelected) Res.string.tasks_select_none else Res.string.tasks_select_all,
                ),
                enabled = enabled,
                onClick = onSelectAll,
            )
        }
    }
}
