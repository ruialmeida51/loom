package com.eyther.lumbridge.games.common.presentation.sprites

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform

/**
 * Draws [sprite] with its middle at [at].
 *
 * @param turn in degrees, clockwise.
 * @param flip mirrors it, to face the other way.
 * @param tint takes the place of every filling, for a flash or a shadow.
 */
fun DrawScope.drawSprite(
    sprite: Sprite,
    at: Offset,
    scale: Float = 1f,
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
    for (part in sprite.parts) {
        part.fill?.let { fill ->
            drawPath(path = part.path, color = tint ?: fill, alpha = alpha)
        }
        part.stroke?.let { stroke ->
            drawPath(
                path = part.path,
                color = part.line ?: Color.Unspecified,
                alpha = alpha,
                style = stroke,
            )
        }
    }
}
