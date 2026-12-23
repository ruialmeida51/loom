package com.eyther.lumbridge.features.wishlists.presentation.components.bottomsheet

import androidx.compose.runtime.Composable
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.core.presentation.resources.joinedText
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import com.eyther.lumbridge.features.wishlists.generated.resources.Res
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_show_idea
import com.eyther.lumbridge.features.wishlists.presentation.model.TickUi
import kotlinx.collections.immutable.ImmutableList
import org.jetbrains.compose.resources.stringResource

/** Which of your ideas the others giving to the same person may see. */
@Composable
fun SharedIdeasBottomSheet(
    ticks: ImmutableList<TickUi>,
    coGivers: ImmutableList<MemberDomain>,
    busy: Boolean,
    error: TextResource?,
    onTick: (id: String, ticked: Boolean) -> Unit,
    onClose: () -> Unit,
    onDismissError: () -> Unit,
) {
    TicksBottomSheet(
        title = stringResource(Res.string.wish_show_idea, joinedText(coGivers.map { it.name })),
        ticks = ticks,
        busy = busy,
        error = error,
        onTick = onTick,
        onClose = onClose,
        onDismissError = onDismissError,
    )
}
