package com.eyther.lumbridge.games.common.presentation.sprites

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import com.eyther.lumbridge.games.common.presentation.board.finish
import kotlin.math.ceil

private const val SHARPNESS = 3f

/**
 * Draws a crowd. Each sprite is turned into a small picture the first time it is asked for, and
 * that is far quicker to repeat hundreds of times a frame than its shapes are.
 */
class SpriteStamps(private val sprites: SpriteSheet) {
    private val stamps = mutableMapOf<String, Stamp>()

    /** Like [drawSprite], for the sprite called [name]. */
    fun DrawScope.stamp(
        name: String,
        at: Offset,
        scale: Float = 1f,
        turn: Float = 0f,
        alpha: Float = 1f,
        flip: Boolean = false,
        tint: Color? = null,
    ) {
        val stamp = stamps.getOrPut(name) { press(sprites[name]) }
        val shrink = scale / SHARPNESS
        withTransform(
            transformBlock = {
                translate(left = at.x, top = at.y)
                if (turn != 0f) rotate(degrees = turn, pivot = Offset.Zero)
                scale(
                    scaleX = if (flip) -shrink else shrink,
                    scaleY = shrink,
                    pivot = Offset.Zero,
                )
            },
        ) {
            drawImage(
                image = stamp.image,
                topLeft = stamp.corner,
                alpha = alpha,
                colorFilter = tint?.let(ColorFilter::tint),
            )
        }
    }

    private fun press(sprite: Sprite): Stamp {
        val bounds = sprite.bounds()
        val image = ImageBitmap(
            width = ceil(bounds.width * SHARPNESS).toInt(),
            height = ceil(bounds.height * SHARPNESS).toInt(),
        )
        CanvasDrawScope().draw(
            density = Density(1f),
            layoutDirection = LayoutDirection.Ltr,
            canvas = Canvas(image),
            size = Size(width = image.width.toFloat(), height = image.height.toFloat()),
        ) {
            scale(scale = SHARPNESS, pivot = Offset.Zero) {
                translate(left = -bounds.left, top = -bounds.top) {
                    drawSprite(sprite = sprite, at = Offset.Zero)
                }
            }
        }
        image.finish()
        return Stamp(image = image, corner = bounds.topLeft * SHARPNESS)
    }

    private fun Sprite.bounds(): Rect = parts
        .map { part -> part.path.getBounds().inflate((part.stroke?.width ?: 0f) / 2 + 1) }
        .reduce { all, one ->
            Rect(
                left = minOf(all.left, one.left),
                top = minOf(all.top, one.top),
                right = maxOf(all.right, one.right),
                bottom = maxOf(all.bottom, one.bottom),
            )
        }

    private class Stamp(val image: ImageBitmap, val corner: Offset)
}
