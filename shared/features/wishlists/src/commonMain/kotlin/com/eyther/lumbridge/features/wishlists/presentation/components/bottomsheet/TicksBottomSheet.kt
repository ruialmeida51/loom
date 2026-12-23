package com.eyther.lumbridge.features.wishlists.presentation.components.bottomsheet

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import com.eyther.lumbridge.core.presentation.components.CheckCircle
import com.eyther.lumbridge.core.presentation.components.ErrorNotice
import com.eyther.lumbridge.core.presentation.components.GroupedSurface
import com.eyther.lumbridge.core.presentation.components.LoomDivider
import com.eyther.lumbridge.core.presentation.components.bottomsheet.FormBottomSheet
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.wishlists.generated.resources.Res
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_close
import com.eyther.lumbridge.features.wishlists.presentation.model.TickUi
import kotlinx.collections.immutable.ImmutableList
import org.jetbrains.compose.resources.stringResource

/** A list where every tick is saved right away, so there is nothing to confirm at the end. */
@Composable
internal fun TicksBottomSheet(
    title: String,
    ticks: ImmutableList<TickUi>,
    busy: Boolean,
    error: TextResource?,
    onTick: (id: String, ticked: Boolean) -> Unit,
    onClose: () -> Unit,
    onDismissError: () -> Unit,
) {
    FormBottomSheet(
        title = title,
        onDismiss = onClose,
        dismissLabel = stringResource(Res.string.wish_close),
        busy = busy,
    ) {
        GroupedSurface {
            ticks.forEachIndexed { index, tick ->
                if (index > 0) LoomDivider()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .toggleable(
                            value = tick.ticked,
                            enabled = !busy,
                            role = Role.Checkbox,
                            onValueChange = { onTick(tick.id, it) },
                        )
                        .testTag("tick_${tick.title}")
                        .padding(end = LoomSpacing.content),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CheckCircle(checked = tick.ticked, onCheckedChange = null, muted = false)
                    Text(text = tick.title, style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
        error?.let { ErrorNotice(message = it, onDismiss = onDismissError) }
    }
}
