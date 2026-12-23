package com.eyther.lumbridge.games.buttonbox.presentation.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.scale
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxPieceDomain

/** A piece as it is drawn at one moment of a step. */
internal data class PlacedPiece(
    val piece: BoxPieceDomain,
    val at: Offset,
    val scale: Float = 1f,
    val turn: Float = 0f,
)
