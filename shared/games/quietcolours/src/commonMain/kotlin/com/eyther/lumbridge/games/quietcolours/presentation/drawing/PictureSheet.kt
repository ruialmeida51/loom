package com.eyther.lumbridge.games.quietcolours.presentation.drawing

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import com.eyther.lumbridge.games.quietcolours.data.drawing.toPath
import com.eyther.lumbridge.games.quietcolours.domain.model.PaintingDomain
import com.eyther.lumbridge.games.quietcolours.domain.model.PieceSpotDomain

/** A picture ready to draw. Reading its outlines takes a moment, so keep it. */
internal class PictureSheet(private val painting: PaintingDomain) {
    val outlines: List<Path> = painting.picture.pieces.map { it.toPath() }
    val spots: List<PieceSpotDomain> = painting.map.spots
    val colourable: List<Int> = painting.map.colourable
    private val palette = painting.picture.palette.map(::Color)

    fun numberOf(piece: Int): Int = painting.colourOf(piece)

    fun colourOf(piece: Int): Color = palette[numberOf(piece) - 1]

    fun pieceAt(x: Float, y: Float): Int? = painting.map.pieceAt(x = x, y = y)
}

internal fun PieceSpotDomain.box(): Rect =
    Rect(left = left, top = top, right = right, bottom = bottom)
