package com.eyther.lumbridge.games.nestguard.presentation.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawSprite
import com.eyther.lumbridge.games.nestguard.domain.battle.BoardSpot
import com.eyther.lumbridge.games.nestguard.domain.battle.HoneyPuddle
import com.eyther.lumbridge.games.nestguard.domain.battle.NestBattle
import com.eyther.lumbridge.games.nestguard.domain.battle.NestDoorstop
import com.eyther.lumbridge.games.nestguard.domain.battle.NestHelper
import com.eyther.lumbridge.games.nestguard.domain.model.WayDomain
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

private const val BEAM_WIDTH = 34f
private const val DROPS = 9

/** What helpers and honey do to the floor for as long as it lasts. */
internal class GroundDrawing(private val sprites: SpriteSheet, private val view: BoardView) {

    fun DrawScope.drawUnder(battle: NestBattle, seconds: Float) {
        for (puddle in battle.puddles) drawHoney(puddle)
        for (helper in battle.helpers) {
            if (helper.way == WayDomain.NIGHT_LIGHT && !helper.asleep) {
                drawNightLight(helper = helper, seconds = seconds)
            }
            helper.doorstop?.let { doorstop -> drawDoorstop(doorstop) }
        }
    }

    fun DrawScope.drawOver(battle: NestBattle, seconds: Float) {
        for (helper in battle.helpers) {
            if (helper.asleep) continue
            if (helper.way == WayDomain.LIGHTHOUSE) drawBeam(helper)
            if (helper.way == WayDomain.WHIRL && helper.kick > 0) drawWhirl(helper, seconds)
            helper.rain?.let { at -> drawRain(at = view.place(at), seconds = seconds) }
        }
    }

    private fun DrawScope.drawHoney(puddle: HoneyPuddle) {
        val middle = view.place(puddle.at)
        val alpha = puddle.left.coerceIn(0f, 1f)
        for ((x, y, part) in listOf(
            Triple(0f, 0f, 0.86f),
            Triple(-0.5f, 0.28f, 0.5f),
            Triple(0.52f, -0.24f, 0.46f),
            Triple(0.34f, 0.5f, 0.38f),
        )) {
            drawCircle(
                color = Color(0xFFE9A92C),
                radius = puddle.radius * part,
                center = middle + Offset(x = x, y = y) * puddle.radius,
                alpha = 0.85f * alpha,
            )
        }
        drawCircle(
            color = Color(0xFFFFDF8A),
            radius = puddle.radius * 0.2f,
            center = middle - Offset(x = 0.3f, y = 0.34f) * puddle.radius,
            alpha = alpha,
        )
    }

    private fun DrawScope.drawNightLight(helper: NestHelper, seconds: Float) {
        val middle = view.place(helper.at)
        val radius = helper.stats.reach * (1 + 0.015f * sin(seconds * 2))
        drawCircle(
            brush = Brush.radialGradient(
                0f to LightColour.copy(alpha = 0.5f),
                1f to LightColour.copy(alpha = 0.12f),
                center = middle,
                radius = radius,
            ),
            radius = radius,
            center = middle,
        )
        drawCircle(
            color = LightColour,
            radius = radius,
            center = middle,
            alpha = 0.6f,
            style = Stroke(width = 2f),
        )
    }

    private fun DrawScope.drawDoorstop(doorstop: NestDoorstop) {
        if (!doorstop.up) return
        val (route, along) = doorstop.along.entries.first()
        val way = view.place(route.at(along + 4)) - view.place(route.at(along - 4))
        drawSprite(
            sprite = sprites["bristles"],
            at = view.place(doorstop.at),
            turn = atan2(way.y, way.x) * 180 / PI.toFloat(),
            alpha = 0.45f + 0.55f * doorstop.strength / doorstop.fullStrength,
        )
    }

    private fun DrawScope.drawBeam(helper: NestHelper) {
        val reach = helper.stats.reach
        val ahead = BoardSpot(x = cos(helper.angle), y = sin(helper.angle))
        fun at(far: Float, side: Float) = view.place(
            BoardSpot(
                x = helper.at.x + ahead.x * far - ahead.y * side,
                y = helper.at.y + ahead.y * far + ahead.x * side,
            ),
        )
        val left = at(far = reach, side = -BEAM_WIDTH)
        val right = at(far = reach, side = BEAM_WIDTH)
        val lamp = view.place(helper.at) - Offset(x = 0f, y = 10f)
        val beam = Path().apply {
            moveTo(x = lamp.x, y = lamp.y)
            lineTo(x = left.x, y = left.y)
            lineTo(x = right.x, y = right.y)
            close()
        }
        drawPath(
            path = beam,
            brush = Brush.radialGradient(
                0f to LightColour.copy(alpha = 0.95f),
                1f to LightColour.copy(alpha = 0.12f),
                center = lamp,
                radius = reach,
            ),
        )
    }

    private fun DrawScope.drawWhirl(helper: NestHelper, seconds: Float) {
        val middle = view.place(helper.at)
        repeat(3) { index ->
            val radius = helper.stats.reach * (0.45f + index * 0.24f)
            drawArc(
                color = Color(0xFFB98F35),
                startAngle = -seconds * 900 + index * 130,
                sweepAngle = 110f,
                useCenter = false,
                topLeft = middle - Offset(x = radius, y = radius),
                size = Size(width = radius * 2, height = radius * 2),
                alpha = 0.7f,
                style = Stroke(width = 5f, cap = StrokeCap.Round),
            )
        }
    }

    private fun DrawScope.drawRain(at: Offset, seconds: Float) {
        val cloud = at - Offset(x = 0f, y = 58f)
        drawOval(
            color = Color(0xFF9A5B2C),
            topLeft = at - Offset(x = 44f, y = 20f),
            size = Size(width = 88f, height = 44f),
            alpha = 0.28f,
        )
        repeat(DROPS) { index ->
            val fall = (seconds * 2.4f + index * 0.37f).mod(1f)
            val drop = cloud + Offset(x = -32f + index * 8, y = 8 + fall * 52)
            drawLine(
                color = Color(0xFF9A5B2C),
                start = drop,
                end = drop + Offset(x = 0f, y = 9f),
                strokeWidth = 3f,
                cap = StrokeCap.Round,
            )
        }
        drawSprite(sprite = sprites["steam"], at = cloud, scale = 1.25f)
    }
}
