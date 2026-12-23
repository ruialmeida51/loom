package com.eyther.lumbridge.features.wishlists.presentation.components.bottomsheet

import androidx.compose.runtime.Composable
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.wishlists.generated.resources.Res
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_received_title
import com.eyther.lumbridge.features.wishlists.presentation.model.TickUi
import kotlinx.collections.immutable.ImmutableList
import org.jetbrains.compose.resources.stringResource

/** What you got already, so nobody gets it for you again. */
@Composable
fun ReceivedBottomSheet(
    ticks: ImmutableList<TickUi>,
    busy: Boolean,
    error: TextResource?,
    onTick: (id: String, ticked: Boolean) -> Unit,
    onClose: () -> Unit,
    onDismissError: () -> Unit,
) {
    TicksBottomSheet(
        title = stringResource(Res.string.wish_received_title),
        ticks = ticks,
        busy = busy,
        error = error,
        onTick = onTick,
        onClose = onClose,
        onDismissError = onDismissError,
    )
}
