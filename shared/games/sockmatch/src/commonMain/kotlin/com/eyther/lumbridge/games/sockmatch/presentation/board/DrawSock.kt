package com.eyther.lumbridge.games.sockmatch.presentation.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawSprite
import com.eyther.lumbridge.games.sockmatch.domain.model.SockKindDomain

private val Shade = Color(0x80301A3C)
private val ShadeCorner = Offset(x = -30f, y = -30f)
private val ShadeSize = Size(width = 60f, height = 60f)

/**
 * A sock with its middle at [at]. The pattern is cut to the shape of the sock.
 *
 * @param shaded something lies on top of it.
 */
internal fun DrawScope.drawSock(
    sprites: SpriteSheet,
    kind: SockKindDomain,
    at: Offset,
    scale: Float,
    turn: Float = 0f,
    gold: Boolean = false,
    insideOut: Boolean = false,
    shaded: Boolean = false,
) = withTransform(
    transformBlock = {
        translate(left = at.x, top = at.y)
        rotate(degrees = turn, pivot = Offset.Zero)
        scale(scaleX = scale, scaleY = scale, pivot = Offset.Zero)
    },
) {
    val edge = sprites[if (gold) "sock_edge_gold" else "sock_edge"]
    clipPath(edge.parts.first().path) {
        val pattern = if (insideOut) "sock_inside_out" else "sock_${kind.name.lowercase()}"
        drawSprite(sprite = sprites[pattern], at = Offset.Zero)
        if (shaded) drawRect(color = Shade, topLeft = ShadeCorner, size = ShadeSize)
    }
    drawSprite(sprite = edge, at = Offset.Zero)
}

/** Only the outline of a sock nobody has met. */
internal fun DrawScope.drawUnknownSock(sprites: SpriteSheet, at: Offset, colour: Color) =
    translate(left = at.x, top = at.y) {
        drawPath(path = sprites["sock_edge"].parts.first().path, color = colour)
    }
