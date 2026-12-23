package com.eyther.lumbridge.games.catrunner.presentation.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import com.eyther.lumbridge.games.catrunner.domain.model.DisguiseDomain
import com.eyther.lumbridge.games.catrunner.presentation.theme.EyeColour
import com.eyther.lumbridge.games.catrunner.presentation.theme.FurColour
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawSprite
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

private const val RIM = 2.6f
private const val LEG = 5f
private const val TAIL = 4.5f
private const val DEGREES = 57.3f

/** How the cat looks at one moment. */
internal data class CatPose(
    val stride: Float,
    val inAir: Boolean = false,
    val fall: Float = 0f,
    val worn: DisguiseDomain? = null,
    val rim: Color = Color(0xFFB9A4F0),
    val eyes: Color = EyeColour,
    val blinks: Boolean = false,
    val hasFish: Boolean = false,
)

/** The accused, with its feet at a point. It is drawn as it moves, so nothing is a picture. */
internal class CatDrawing(private val sprites: SpriteSheet) {
    private val limbs = Path()
    private val tail = Path()
    private val body = Path()
    private val head = Path().apply {
        moveTo(10f, -23f)
        lineTo(11f, -38f)
        lineTo(18f, -31f)
        lineTo(24f, -31f)
        lineTo(31f, -37f)
        lineTo(31f, -22f)
        quadraticTo(28f, -13f, 20f, -13f)
        quadraticTo(11f, -14f, 10f, -23f)
        close()
    }

    /** @param turn in degrees, for when it loses its footing. */
    fun DrawScope.draw(at: Offset, scale: Float, pose: CatPose, turn: Float = 0f) {
        val swing = sin(pose.stride)
        val step = cos(pose.stride)
        shape(pose = pose, swing = swing, step = step)
        val lean = if (pose.inAir) (-pose.fall / 700).coerceIn(-0.5f, 0.6f) else swing * 0.08f
        withTransform(
            transformBlock = {
                translate(left = at.x, top = at.y)
                scale(scaleX = scale, scaleY = scale, pivot = Offset.Zero)
                rotate(degrees = turn - lean * 0.7f * DEGREES, pivot = Offset(x = 0f, y = -20f))
                translate(left = 0f, top = if (pose.inAir) -3f else -abs(step) * 3)
            },
        ) {
            drawSilhouette(colour = pose.rim, wider = RIM)
            drawSilhouette(colour = FurColour, wider = 0f)
            drawEyes(pose)
            if (pose.hasFish) {
                drawSprite(
                    sprite = sprites["fish"],
                    at = Offset(x = 32f, y = -15f),
                    scale = 0.8f,
                )
            }
            pose.worn?.let { worn ->
                drawSprite(
                    sprite = sprites["disguise_${worn.name.lowercase()}"],
                    at = Offset(x = 21f, y = -33f),
                )
            }
        }
    }

    private fun shape(pose: CatPose, swing: Float, step: Float) {
        limbs.rewind()
        if (pose.inAir) {
            leg(x = -14f, bend = -1f, foot = -5f)
            leg(x = -10f, bend = -0.7f, foot = -1f)
            leg(x = 12f, bend = 1.1f, foot = -7f)
            leg(x = 8f, bend = 0.9f, foot = -2f)
        } else {
            leg(x = -14f, bend = swing)
            leg(x = -9f, bend = -step)
            leg(x = 13f, bend = -swing)
            leg(x = 8f, bend = step)
        }
        tail.rewind()
        tail.moveTo(-17f, -17f)
        tail.cubicTo(-30f, -18 - swing * 5, -30f, -34 + step * 5, -40f, -30 + swing * 7)
        body.rewind()
        body.moveTo(-19f, -15f)
        body.quadraticTo(-18f, -25f, 0f, -23 - swing)
        body.quadraticTo(15f, -25f, 18f, -17f)
        body.quadraticTo(16f, -8f, 0f, -10f)
        body.quadraticTo(-17f, -7f, -19f, -15f)
        body.close()
    }

    private fun leg(x: Float, bend: Float, foot: Float = 0f) {
        limbs.moveTo(x, -13f)
        limbs.quadraticTo(x + bend * 6, -6f, x + bend * 13, foot)
    }

    private fun DrawScope.drawSilhouette(colour: Color, wider: Float) {
        drawPath(path = limbs, color = colour, style = round(LEG + wider))
        drawPath(path = tail, color = colour, style = round(TAIL + wider))
        for (part in listOf(body, head)) {
            drawPath(path = part, color = colour)
            if (wider > 0) drawPath(path = part, color = colour, style = round(wider))
        }
    }

    private fun round(width: Float) =
        Stroke(width = width, cap = StrokeCap.Round, join = StrokeJoin.Round)

    private fun DrawScope.drawEyes(pose: CatPose) {
        for (x in listOf(18.5f, 26.5f)) {
            if (pose.blinks) {
                drawLine(
                    color = pose.eyes,
                    start = Offset(x = x - 1.5f, y = -23f),
                    end = Offset(x = x + 1.5f, y = -22f),
                    strokeWidth = 1.6f,
                )
            } else {
                // Rounder when there is nothing under its feet.
                val tall = if (pose.inAir) 4f else 3.2f
                drawEye(at = Offset(x = x, y = -23.5f), wide = 3.2f, tall, pose.eyes)
                drawEye(at = Offset(x = x + 0.9f, y = -23.5f), wide = 1f, 2.6f, FurColour)
            }
        }
    }

    private fun DrawScope.drawEye(at: Offset, wide: Float, tall: Float, colour: Color) =
        drawOval(
            color = colour,
            topLeft = at - Offset(x = wide, y = tall),
            size = Size(width = wide * 2, height = tall * 2),
        )
}
