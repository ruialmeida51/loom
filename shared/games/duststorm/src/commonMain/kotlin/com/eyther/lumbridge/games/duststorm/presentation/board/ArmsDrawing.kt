package com.eyther.lumbridge.games.duststorm.presentation.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteStamps
import com.eyther.lumbridge.games.duststorm.domain.model.StormWeaponDomain
import com.eyther.lumbridge.games.duststorm.domain.night.StormNight
import com.eyther.lumbridge.games.duststorm.domain.night.StormPuff
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private const val DEGREES = 180 / PI.toFloat()
private val MarbleSprites = listOf("marble_sky", "marble_coral", "marble_leaf")
private val SweepGold = Color(0xFFFFE9A8)

internal fun DrawScope.drawArms(night: StormNight, view: StormView, stamps: SpriteStamps) {
    with(stamps) {
        for (duck in night.ducks) {
            stamp(name = "duck", at = view.place(duck.x, duck.y), flip = !duck.clockwise)
        }
        night.shots.forEachIndexed { index, shot ->
            val place = view.place(shot.x, shot.y)
            when (shot.weapon) {
                StormWeaponDomain.SPINES -> stamp(
                    name = "spine",
                    at = place,
                    turn = shot.turn * DEGREES,
                )
                StormWeaponDomain.MARBLES -> stamp(
                    name = MarbleSprites[index % MarbleSprites.size],
                    at = place,
                    scale = shot.radius / 9,
                )
                StormWeaponDomain.TOAST -> stamp(
                    name = "toast",
                    at = place,
                    scale = shot.radius / 13,
                    turn = shot.turn * DEGREES,
                )
                StormWeaponDomain.STEAM,
                StormWeaponDomain.LIGHT,
                StormWeaponDomain.BROOM,
                StormWeaponDomain.DUCKS -> Unit
            }
        }
    }
    for (puff in night.puffs) {
        val place = view.place(puff.x, puff.y)
        if (puff.weapon == StormWeaponDomain.STEAM) {
            drawSteam(puff, place)
        } else {
            drawSweep(puff, place)
        }
    }
}

private fun DrawScope.drawSteam(puff: StormPuff, at: Offset) = repeat(6) { index ->
    val out = puff.reach * 0.5f * (0.5f + puff.part)
    drawCircle(
        color = if (index % 2 == 0) Color(0xFF9FD9E0) else Color(0xFFE9FBFF),
        radius = puff.reach * 0.43f,
        center = at + Offset(x = cos(index + puff.x), y = sin(index * 1.1f + puff.x)) * out,
        alpha = (1 - puff.part) * 0.55f,
    )
}

private fun DrawScope.drawSweep(puff: StormPuff, at: Offset) {
    val part = puff.part
    val reach = puff.reach * if (puff.evolved) 0.4f + part * 0.6f else 0.8f
    val sweep = if (puff.evolved) 360f else (23 + part * 286).coerceAtMost(138f)
    drawArc(
        color = SweepGold,
        startAngle = (if (puff.side > 0) 0f else 180f) - 69 + part * 23,
        sweepAngle = sweep,
        useCenter = false,
        topLeft = at - Offset(x = reach, y = reach),
        size = Size(width = reach * 2, height = reach * 2),
        alpha = 1 - part,
        style = Stroke(
            width = (if (puff.evolved) 30 else 20) * (1 - part * 0.6f),
            cap = StrokeCap.Round,
        ),
    )
}
