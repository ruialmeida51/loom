package com.eyther.lumbridge.app.navigation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.layout.HeadingAction
import com.eyther.lumbridge.shared.entrypoint.generated.resources.Res
import com.eyther.lumbridge.shared.entrypoint.generated.resources.toolbar_delete
import com.eyther.lumbridge.shared.entrypoint.generated.resources.toolbar_edit
import org.jetbrains.compose.resources.stringResource

/** The two things a details page offers in its toolbar. */
@Composable
internal fun EditAndDelete(
    enabled: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    canDelete: Boolean = true,
) {
    HeadingAction(
        modifier = Modifier.testTag("edit_record"),
        glyph = Glyph.EDIT,
        label = stringResource(Res.string.toolbar_edit),
        enabled = enabled,
        onClick = onEdit,
    )
    if (canDelete)
        HeadingAction(
            modifier = Modifier.testTag("delete_record"),
            glyph = Glyph.DELETE,
            label = stringResource(Res.string.toolbar_delete),
            enabled = enabled,
            onClick = onDelete,
        )
}
