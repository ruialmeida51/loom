package com.eyther.lumbridge.games.quietcolours.presentation.board

import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.ImageBitmap
import com.eyther.lumbridge.games.quietcolours.presentation.drawing.PicturePainter

/**
 * The picture drawn once and kept, so a frame only has to copy it.
 *
 * @param view How the picture sat on the screen when it was drawn.
 * @param scale Pixels for each picture unit.
 */
internal class BoardPicture(
    val image: ImageBitmap,
    val view: Viewport,
    private val scale: Float,
) {
    private val canvas = Canvas(image).apply {
        translate(view.x, view.y)
        scale(scale, scale)
    }

    fun draw(painter: PicturePainter, painted: BooleanArray, chosen: Int?) =
        painter.draw(canvas = canvas, painted = painted, chosen = chosen, scale = scale)

    fun drawPiece(painter: PicturePainter, piece: Int, painted: BooleanArray, chosen: Int?) =
        painter.drawPiece(
            canvas = canvas,
            piece = piece,
            painted = painted,
            chosen = chosen,
            scale = scale,
        )
}
