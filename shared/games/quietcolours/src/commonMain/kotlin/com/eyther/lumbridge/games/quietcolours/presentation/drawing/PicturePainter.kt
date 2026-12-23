package com.eyther.lumbridge.games.quietcolours.presentation.drawing

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.PaintingStyle
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TileMode
import kotlin.math.min

/**
 * Draws a picture as far as it has been coloured. It keeps its brushes between calls, so one
 * painter belongs to one thread.
 *
 * @param density Pixels for each dp, so lines and checks look the same on every phone.
 */
internal class PicturePainter(private val sheet: PictureSheet, private val density: Float) {
    private val fill = Paint()
    private val line = Paint().apply {
        style = PaintingStyle.Stroke
        strokeJoin = StrokeJoin.Round
    }
    private val checks = Paint().apply {
        shader = ImageShader(
            image = checkTile((CHECK_DP * density).toInt()),
            tileModeX = TileMode.Repeated,
            tileModeY = TileMode.Repeated,
        )
    }

    /**
     * @param chosen The number whose empty pieces carry checks, or null for none.
     * @param scale The scale [canvas] already has, in pixels for each picture unit.
     * @param within Only the pieces that reach into this box, or all of them.
     */
    fun draw(
        canvas: Canvas,
        painted: BooleanArray,
        chosen: Int?,
        scale: Float,
        within: Rect? = null,
    ) {
        line.strokeWidth = min(THICKEST_LINE, LINE_DP * density / scale + LEAST_LINE)
        sheet.spots.forEachIndexed { piece, spot ->
            val hidden = spot.radius == 0f || within != null && !spot.box().overlaps(within)
            if (hidden) return@forEachIndexed
            val done = painted[piece] || !spot.colourable
            val outline = sheet.outlines[piece]
            if (!done && chosen == sheet.numberOf(piece)) {
                drawChecks(canvas = canvas, outline = outline, scale = scale)
            } else {
                fill.color = if (done) sheet.colourOf(piece) else Color.White
                canvas.drawPath(outline, fill)
            }
            line.color = if (done) PaintedLine else EmptyLine
            canvas.drawPath(outline, line)
        }
    }

    /** One finished [piece] and whatever overlaps it, without touching anything around them. */
    fun drawPiece(
        canvas: Canvas,
        piece: Int,
        painted: BooleanArray,
        chosen: Int?,
        scale: Float,
    ) {
        val box = sheet.spots[piece].box()
        canvas.save()
        canvas.clipRect(box)
        draw(canvas = canvas, painted = painted, chosen = chosen, scale = scale, within = box)
        canvas.restore()
    }

    // The checks keep their size on screen, so they are drawn at the canvas's own size.
    private fun drawChecks(canvas: Canvas, outline: Path, scale: Float) {
        val enlarged = Path().apply {
            addPath(outline)
            transform(Matrix().apply { scale(scale, scale) })
        }
        canvas.save()
        canvas.scale(1 / scale, 1 / scale)
        canvas.drawPath(enlarged, checks)
        canvas.restore()
    }

    private companion object {
        const val CHECK_DP = 8f
        const val THICKEST_LINE = 1f
        const val LEAST_LINE = 0.12f
        const val LINE_DP = 0.85f
        val PaintedLine = Color(0x402B2723)
        val EmptyLine = Color(0xFFA19B8D)
    }
}

private val CheckLight = Color(0xFFEFEBE2)
private val CheckDark = Color(0xFFBDB6A6)

private fun checkTile(size: Int): ImageBitmap {
    val side = size.toFloat()
    val half = side / 2
    val image = ImageBitmap(width = size, height = size)
    val canvas = Canvas(image)
    val paint = Paint().apply { color = CheckLight }
    canvas.drawRect(Rect(left = 0f, top = 0f, right = side, bottom = side), paint)
    paint.color = CheckDark
    canvas.drawRect(Rect(left = 0f, top = 0f, right = half, bottom = half), paint)
    canvas.drawRect(Rect(left = half, top = half, right = side, bottom = side), paint)

    return image
}
