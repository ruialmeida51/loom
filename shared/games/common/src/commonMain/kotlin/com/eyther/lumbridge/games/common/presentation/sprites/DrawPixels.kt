package com.eyther.lumbridge.games.common.presentation.sprites

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect

/**
 * Draws [sprite] with its anchor at [at], which can be between two pixels, so that it moves
 * smoothly however large its own pixels are.
 *
 * @param scale how large one of its pixels gets.
 * @param turn in degrees, clockwise and around its anchor.
 * @param flip mirrors it, to face the other way.
 * @param tint takes the place of every colour, for a flash or a shadow.
 */
fun DrawScope.drawPixels(
    sheet: PixelSheet,
    sprite: PixelSprite,
    at: Offset,
    scale: Float,
    turn: Float = 0f,
    alpha: Float = 1f,
    flip: Boolean = false,
    tint: Color? = null,
) = withTransform(
    transformBlock = {
        translate(left = at.x, top = at.y)
        if (turn != 0f) rotate(degrees = turn, pivot = Offset.Zero)
        scale(scaleX = if (flip) -scale else scale, scaleY = scale, pivot = Offset.Zero)
    },
) {
    copyPixels(
        sheet = sheet,
        from = IntRect(offset = sprite.corner, size = sprite.size),
        to = -sprite.anchor,
        paint = if (alpha == 1f && tint == null) {
            PlainPixels
        } else {
            Paint().asPixels().also {
                it.alpha = alpha
                it.colorFilter = tint?.let(ColorFilter::tint)
            }
        },
    )
}

/**
 * Draws only a [part] of [sprite], with the corner of that part at [at]. For what is as long as it
 * has to be, such as a wall.
 */
fun DrawScope.drawPixelPart(
    sheet: PixelSheet,
    sprite: PixelSprite,
    part: IntRect,
    at: Offset,
    scale: Float,
) = withTransform(
    transformBlock = {
        translate(left = at.x, top = at.y)
        scale(scaleX = scale, scaleY = scale, pivot = Offset.Zero)
    },
) {
    copyPixels(
        sheet = sheet,
        from = part.translate(sprite.corner),
        to = IntOffset.Zero,
        paint = PlainPixels,
    )
}

private val PlainPixels = Paint().asPixels()

// Soft edges would let the background through where two pieces of a wall or a sky meet.
private fun Paint.asPixels(): Paint = apply {
    isAntiAlias = false
    filterQuality = FilterQuality.None
}

private fun DrawScope.copyPixels(sheet: PixelSheet, from: IntRect, to: IntOffset, paint: Paint) =
    drawContext.canvas.drawImageRect(
        image = sheet.image,
        srcOffset = from.topLeft,
        srcSize = from.size,
        dstOffset = to,
        dstSize = from.size,
        paint = paint,
    )
