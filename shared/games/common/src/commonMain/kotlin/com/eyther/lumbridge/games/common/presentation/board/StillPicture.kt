package com.eyther.lumbridge.games.common.presentation.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.IntOffset
import kotlin.math.ceil

/**
 * The part of a board that stays as it is, such as a room behind the game. It is painted once, as
 * sharp as the screen is, and every frame then only copies it instead of drawing all its shapes.
 * It has to cover the whole area, because nothing behind it shines through.
 */
class StillPicture {
    private var painted: Painted? = null

    /**
     * Draws what [paint] draws on [area], which is the area a scene is given.
     *
     * @param key what the picture depends on besides the area. A new one is painted for a new key.
     * @param margin how much more to paint on every side, for a board that shakes.
     */
    fun DrawScope.draw(area: Rect, key: Any?, margin: Float = 0f, paint: DrawScope.() -> Unit) {
        val screen = size
        val kept = painted
        val current = if (kept != null && kept.fits(area = area, key = key, screen = screen)) {
            kept
        } else {
            paintOnce(area = area, key = key, margin = margin, paint = paint)
                .also { painted = it }
        }
        withTransform(
            transformBlock = {
                translate(left = area.left, top = area.top)
                val unitsPerPixel = 1 / current.pixelsPerUnit
                scale(scaleX = unitsPerPixel, scaleY = unitsPerPixel, pivot = Offset.Zero)
            },
        ) {
            // Pixel on pixel, so there is nothing to smooth out.
            drawImage(
                image = current.image,
                dstOffset = IntOffset(x = -current.edge, y = -current.edge),
                filterQuality = FilterQuality.None,
            )
        }
    }

    private fun DrawScope.paintOnce(
        area: Rect,
        key: Any?,
        margin: Float,
        paint: DrawScope.() -> Unit,
    ): Painted {
        val pixelsPerUnit = size.width / area.width
        val edge = ceil(margin * pixelsPerUnit).toInt()
        val image = ImageBitmap(
            width = ceil(size.width).toInt() + edge * 2,
            height = ceil(size.height).toInt() + edge * 2,
            hasAlpha = false,
        )
        CanvasDrawScope().draw(
            density = this,
            layoutDirection = layoutDirection,
            canvas = Canvas(image),
            size = Size(width = image.width.toFloat(), height = image.height.toFloat()),
        ) {
            withTransform(
                transformBlock = {
                    translate(
                        left = edge - area.left * pixelsPerUnit,
                        top = edge - area.top * pixelsPerUnit,
                    )
                    scale(scaleX = pixelsPerUnit, scaleY = pixelsPerUnit, pivot = Offset.Zero)
                },
                drawBlock = paint,
            )
        }
        image.finish()
        return Painted(
            image = image,
            pixelsPerUnit = pixelsPerUnit,
            edge = edge,
            area = area,
            key = key,
            screen = size,
        )
    }

    /** @param edge the margin in pixels. */
    private class Painted(
        val image: ImageBitmap,
        val pixelsPerUnit: Float,
        val edge: Int,
        private val area: Rect,
        private val key: Any?,
        private val screen: Size,
    ) {
        fun fits(area: Rect, key: Any?, screen: Size): Boolean =
            this.area == area && this.key == key && this.screen == screen
    }
}
