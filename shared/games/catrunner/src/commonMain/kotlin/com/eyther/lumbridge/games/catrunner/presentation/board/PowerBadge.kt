package com.eyther.lumbridge.games.catrunner.presentation.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import com.eyther.lumbridge.games.catrunner.domain.model.PowerDomain
import com.eyther.lumbridge.games.catrunner.presentation.theme.OutlineColour
import com.eyther.lumbridge.games.catrunner.presentation.theme.colour
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawSprite

private const val ICON_HALF = 18f
private const val RING = 0.2f

/** A power as a round badge in its own colour, the same wherever it is shown. */
internal class PowerBadge(private val sprites: SpriteSheet) {

    /** @param left how much of it there still is, from 0 to 1, as a ring around it. */
    fun DrawScope.draw(power: PowerDomain, at: Offset, radius: Float, left: Float = 1f) {
        val ring = radius * RING
        drawCircle(color = OutlineColour, radius = radius + ring, center = at)
        drawCircle(color = lerp(power.colour, OutlineColour, 0.35f), radius = radius, at)
        drawCircle(color = power.colour, radius = radius * 0.8f, center = at)
        drawArc(
            color = Color.White,
            startAngle = -90f,
            sweepAngle = 360 * left,
            useCenter = false,
            topLeft = at - Offset(x = radius, y = radius),
            size = Size(width = radius * 2, height = radius * 2),
            style = Stroke(width = ring, cap = StrokeCap.Round),
        )
        drawSprite(
            sprite = sprites[power.spriteName],
            at = at,
            scale = radius * 0.72f / ICON_HALF,
        )
    }
}
