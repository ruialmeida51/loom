package com.eyther.lumbridge.games.common.presentation.board

import androidx.compose.ui.geometry.Offset

/** One finger on a [GameBoard], in board units. A second finger is left out. */
interface BoardTouch {
    fun onDown(at: Offset)

    fun onMove(at: Offset) = Unit

    fun onUp(at: Offset) = Unit

    /** The phone took the finger away, for a call or a gesture of its own. */
    fun onCancel() = Unit
}
