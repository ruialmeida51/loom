package com.eyther.lumbridge.games.sockmatch.presentation.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawPixels
import com.eyther.lumbridge.games.sockmatch.domain.model.SockKindDomain

private const val SHADED = 0.5f
private val Shade = Color(0xFF301A3C)

/**
 * A sock with its middle at [at].
 *
 * @param shaded something lies on top of it.
 */
internal fun DrawScope.drawSock(
    sprites: PixelSheet,
    kind: SockKindDomain,
    at: Offset,
    scale: Float,
    turn: Float = 0f,
    gold: Boolean = false,
    insideOut: Boolean = false,
    shaded: Boolean = false,
) {
    val pattern = if (insideOut) INSIDE_OUT else kind.sprite
    val sprite = sprites[if (gold) "$pattern$GOLD" else pattern]
    drawPixels(sheet = sprites, sprite = sprite, at = at, scale = scale, turn = turn)
    if (shaded) {
        drawPixels(
            sheet = sprites,
            sprite = sprite,
            at = at,
            scale = scale,
            turn = turn,
            alpha = SHADED,
            tint = Shade,
        )
    }
}

/** Only the outline of a sock nobody has met. */
internal fun DrawScope.drawUnknownSock(sprites: PixelSheet, at: Offset, colour: Color) =
    drawPixels(
        sheet = sprites,
        sprite = sprites[INSIDE_OUT],
        at = at,
        scale = 1f,
        alpha = colour.alpha,
        tint = colour.copy(alpha = 1f),
    )
