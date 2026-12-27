package com.eyther.lumbridge.app.navigation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.components.menu.ActionMenu
import com.eyther.lumbridge.core.presentation.components.menu.model.ActionMenuItem
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.shared.entrypoint.generated.resources.Res
import com.eyther.lumbridge.shared.entrypoint.generated.resources.toolbar_delete
import com.eyther.lumbridge.shared.entrypoint.generated.resources.toolbar_edit

/**
 * The dots of a page about one thing: Edit first, then what else [others] can be done to it, and
 * Delete last. Leave out [onEdit] or [onDelete] for whoever may not. Nothing to do shows no dots.
 */
@Composable
internal fun RecordMenu(
    enabled: Boolean,
    onEdit: (() -> Unit)?,
    onDelete: (() -> Unit)?,
    modifier: Modifier = Modifier,
    others: List<ActionMenuItem> = emptyList(),
) {
    val items = buildList {
        onEdit?.let { edit ->
            add(
                ActionMenuItem(
                    text = TextResource.Resource(Res.string.toolbar_edit),
                    onClick = edit,
                    enabled = enabled,
                ),
            )
        }
        addAll(others)
        onDelete?.let { delete ->
            add(
                ActionMenuItem(
                    text = TextResource.Resource(Res.string.toolbar_delete),
                    onClick = delete,
                    enabled = enabled,
                    destructive = true,
                ),
            )
        }
    }
    if (items.isNotEmpty())
        ActionMenu(modifier = modifier.testTag("record_menu"), heading = true, items = items)
}
