package com.eyther.lumbridge.games.duststorm.presentation.board

import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.eyther.lumbridge.games.duststorm.domain.StormTuning
import com.eyther.lumbridge.games.duststorm.domain.model.StormWeaponDomain
import com.eyther.lumbridge.games.duststorm.domain.night.StormNight
import kotlin.math.PI
import kotlin.math.sin

private const val DARK_FROM = 60f
private const val DARK_AT = 380f
private const val BEAM_LENGTH = 330f
private const val DEGREES = 180 / PI.toFloat()
private val LampGold = Color(0xFFFFDE78)

/** The dark comes closer as the night goes on, and breathes a little. */
internal fun DrawScope.drawDark(night: StormNight, area: Rect, seconds: Float) {
    val late = (night.progress.seconds / StormTuning.DAWN).coerceAtMost(1f)
    val reach = DARK_AT * (1 - late * 0.12f + sin(seconds * 7) * 0.006f)
    drawRect(
        brush = Brush.radialGradient(
            0f to Color(0x21FFC460),
            DARK_FROM / DARK_AT to Color(0x21FFC460),
            0.42f to Color(0x293C1850),
            0.68f to Color(0xBD0E0820),
            1f to Color(0xF2060310),
            center = HeroPlace,
            radius = reach,
        ),
        topLeft = area.topLeft,
        size = area.size,
    )
}

/** The ring of light, for whoever carries it. It lies on the floor. */
internal fun DrawScope.drawLamplight(night: StormNight) {
    val reach = night.lightReach ?: return
    drawCircle(color = LampGold, radius = reach, center = HeroPlace, alpha = 0.26f)
    drawCircle(
        color = Color(0xFFFFE8AA),
        radius = reach,
        center = HeroPlace,
        alpha = 0.85f,
        style = Stroke(2f),
    )
}

internal fun DrawScope.drawBeams(night: StormNight) {
    if (night.progress.weapons[StormWeaponDomain.LIGHT]?.evolved != true) return
    for (turn in listOf(0f, 180f)) {
        val middle = night.beam * DEGREES + turn
        drawBeam(middle = middle, wide = 11f, colour = LampGold, alpha = 0.3f)
        drawBeam(middle = middle, wide = 3.4f, colour = Color(0xFFFFF8D6), alpha = 0.5f)
    }
}

private fun DrawScope.drawBeam(middle: Float, wide: Float, colour: Color, alpha: Float) = drawArc(
    color = colour,
    startAngle = middle - wide / 2,
    sweepAngle = wide,
    useCenter = true,
    topLeft = HeroPlace - Offset(x = BEAM_LENGTH, y = BEAM_LENGTH),
    size = Size(width = BEAM_LENGTH * 2, height = BEAM_LENGTH * 2),
    alpha = alpha,
)

/** Light that turns around something worth having. */
internal fun DrawScope.drawRays(
    at: Offset,
    reach: Float,
    seconds: Float,
    colour: Color,
    count: Int = 12,
) {
    val every = 360f / count
    repeat(count) { index ->
        drawArc(
            color = colour,
            startAngle = seconds * 20 + index * every,
            sweepAngle = every / 2,
            useCenter = true,
            topLeft = at - Offset(x = reach, y = reach),
            size = Size(width = reach * 2, height = reach * 2),
        )
    }
}
