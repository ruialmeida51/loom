package com.eyther.lumbridge.games.upstairs.presentation.board

import androidx.compose.ui.geometry.Offset

/** A finger on the card at [index]. It is only played once it has moved, or on a second tap. */
internal data class HeldCard(
    val index: Int,
    val from: Offset,
    val at: Offset,
    val wasLifted: Boolean,
) {
    val moved: Boolean get() = (at - from).getDistance() > DRAG_STARTS

    private companion object {
        const val DRAG_STARTS = 14f
    }
}
