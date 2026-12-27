package com.eyther.lumbridge.games.duststorm.presentation.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSprite
import com.eyther.lumbridge.games.duststorm.domain.model.StormWeaponDomain
import com.eyther.lumbridge.games.duststorm.domain.night.StormNight
import com.eyther.lumbridge.games.duststorm.domain.night.StormPuff
import com.eyther.lumbridge.games.duststorm.domain.night.StormShot
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private const val DEGREES = 180 / PI.toFloat()
private const val CUSHION_AWAY = 34f
private const val TORCH_DEGREES = 58f
private const val FADES_LAST = 0.25f
private const val FLAMES_A_SECOND = 12
private val SweepGold = Color(0xFFFFE9A8)
private val TorchGold = Color(0xFFFFF0A8)
private val CushionPurple = Color(0xFFB48AE0)
private val AlarmPink = Color(0xFFFF8FB0)
private val BurstOrange = Color(0xFFFFB45A)

/** What lies on the floor under everybody. */
internal fun DrawScope.drawPools(night: StormNight, view: StormView, sprites: StormSprites) {
    for (pool in night.pools) {
        val place = view.place(pool.x, pool.y)
        if (!view.shows(place)) continue
        val sprite = if (pool.evolved) sprites.evolvedPool else sprites.pool
        with(sprites) {
            draw(
                sprite = sprite,
                at = place,
                scale = pool.reach * 2 / sprite.size.width * (pool.age * 6).coerceAtMost(1f),
                alpha = ((1 - pool.part) / FADES_LAST).coerceAtMost(1f),
            )
        }
    }
}

internal fun DrawScope.drawArms(
    night: StormNight,
    view: StormView,
    sprites: StormSprites,
    seconds: Float,
) {
    for (puff in night.puffs) drawPuff(puff, view.place(puff.x, puff.y), sprites)
    with(sprites) {
        for (robot in night.robots) {
            draw(sprite = this.robot, at = view.place(robot.x, robot.y), flip = robot.turnsLeft)
        }
        for (duck in night.ducks) {
            draw(sprite = this.duck, at = view.place(duck.x, duck.y), flip = !duck.clockwise)
        }
        repeat(night.cushions) { index ->
            val angle = seconds * 1.5f + index * 2 * PI.toFloat() / night.cushions
            draw(
                sprite = cushion,
                at = HeroPlace + Offset(x = cos(angle), y = sin(angle)) * CUSHION_AWAY,
                scale = 0.8f,
            )
        }
    }
    night.shots.forEachIndexed { index, shot ->
        drawShot(
            shot = shot,
            at = view.place(shot.x, shot.y),
            look = index + if (shot.weapon == null) (seconds * FLAMES_A_SECOND).toInt() else 0,
            sprites = sprites,
        )
    }
}

private fun DrawScope.drawShot(shot: StormShot, at: Offset, look: Int, sprites: StormSprites) =
    with(sprites) {
        when (shot.weapon) {
            StormWeaponDomain.SPINES -> draw(sprite = spines, at = at, turn = shot.turn * DEGREES)
            StormWeaponDomain.FORKS -> draw(sprite = forks, at = at, turn = shot.turn * DEGREES)
            StormWeaponDomain.MARBLES -> draw(
                sprite = marbles[look % marbles.size],
                at = at,
                scale = marbles.first().across(shot.radius * 2),
            )
            StormWeaponDomain.TOAST -> draw(
                sprite = toast,
                at = at,
                scale = toast.across(shot.radius * 2),
                turn = shot.turn * DEGREES,
            )
            StormWeaponDomain.HANGER -> draw(
                sprite = hanger,
                at = at,
                scale = hanger.across(shot.radius * 2.4f),
                turn = shot.turn * DEGREES,
            )
            null -> draw(
                sprite = flames[look % flames.size],
                at = at,
                scale = flames.first().across(shot.radius * 2.4f),
            )
            StormWeaponDomain.STEAM,
            StormWeaponDomain.LIGHT,
            StormWeaponDomain.BROOM,
            StormWeaponDomain.DUCKS,
            StormWeaponDomain.PUDDLE,
            StormWeaponDomain.ROBOT,
            StormWeaponDomain.CUSHION,
            StormWeaponDomain.ALARM,
            StormWeaponDomain.TORCH -> Unit
        }
    }

private fun PixelSprite.across(width: Float): Float = width / size.width

private fun DrawScope.drawPuff(puff: StormPuff, at: Offset, sprites: StormSprites) =
    when (puff.weapon) {
        StormWeaponDomain.STEAM -> drawSteam(puff = puff, at = at, sprites = sprites)
        StormWeaponDomain.BROOM -> drawSweep(puff, at)
        StormWeaponDomain.TORCH -> drawTorch(puff, at)
        StormWeaponDomain.CUSHION -> drawRing(puff = puff, at = at, colour = CushionPurple)
        StormWeaponDomain.ALARM -> drawRing(puff = puff, at = at, colour = AlarmPink)
        else -> drawRing(puff = puff, at = at, colour = BurstOrange)
    }

private fun DrawScope.drawSteam(puff: StormPuff, at: Offset, sprites: StormSprites) {
    val cloud = if (puff.evolved) sprites.evolvedCloud else sprites.cloud
    with(sprites) {
        draw(
            sprite = cloud,
            at = at - Offset(x = 0f, y = puff.part * 14),
            scale = cloud.across(puff.reach * 2) * (0.7f + puff.part * 0.4f),
            alpha = (1 - puff.part) * 0.85f,
        )
    }
}

// It opens quickly and gets thinner, and what is inside of it stays to be seen.
private fun DrawScope.drawRing(puff: StormPuff, at: Offset, colour: Color) {
    val left = 1 - puff.part
    val reach = puff.reach * (1 - left * left)
    drawCircle(color = colour, radius = reach, center = at, alpha = left * 0.22f)
    drawCircle(
        color = colour,
        radius = reach,
        center = at,
        alpha = left,
        style = Stroke(width = 3 + left * 9),
    )
}

private fun DrawScope.drawTorch(puff: StormPuff, at: Offset) {
    val steps = listOf(1f to 0.16f, 0.72f to 0.2f, 0.4f to 0.24f)
    for ((part, alpha) in steps) {
        val reach = puff.reach * part
        drawArc(
            color = TorchGold,
            startAngle = puff.facing * DEGREES - TORCH_DEGREES / 2,
            sweepAngle = TORCH_DEGREES,
            useCenter = true,
            topLeft = at - Offset(x = reach, y = reach),
            size = Size(width = reach * 2, height = reach * 2),
            alpha = alpha * (1 - puff.part),
        )
    }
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
        style = Stroke(width = (if (puff.evolved) 30 else 20) * (1 - part * 0.6f)),
    )
}
