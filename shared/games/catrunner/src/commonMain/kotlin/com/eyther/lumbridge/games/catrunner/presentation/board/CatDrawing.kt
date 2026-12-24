package com.eyther.lumbridge.games.catrunner.presentation.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.lerp
import com.eyther.lumbridge.games.catrunner.presentation.theme.FurColour
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawSprite
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

private const val RIM = 2.6f
private const val LEG = 5f
private const val DEGREES = 57.3f
private const val STRIPE = 2.6f
private const val STRAIGHT_DOWN = 90f
private val StripesAt = listOf(-11f, -4f, 3f)
private val EyesAt = listOf(18.5f, 26.5f)

/** The accused, with its feet at a point. It is drawn as it moves, so nothing is a picture. */
internal class CatDrawing(private val sprites: SpriteSheet) {
    private val limbs = Path()
    private val tail = Path()
    private val body = Path()
    private val catHead = Path().apply {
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
    private val dogHead = Path().apply {
        moveTo(10f, -23f)
        quadraticTo(11f, -33f, 21f, -33f)
        quadraticTo(30f, -33f, 32f, -25f)
        lineTo(41f, -21f)
        quadraticTo(43f, -15f, 34f, -14f)
        lineTo(20f, -13f)
        quadraticTo(11f, -14f, 10f, -23f)
        close()
    }
    private val dogEar = Path().apply {
        moveTo(11f, -30f)
        quadraticTo(5f, -26f, 5f, -14f)
        quadraticTo(9f, -8f, 14f, -13f)
        quadraticTo(15f, -22f, 15f, -29f)
        close()
    }
    private val mask = Path().apply {
        moveTo(9.5f, -29f)
        quadraticTo(21f, -31.5f, 31.5f, -28f)
        lineTo(31.5f, -20f)
        quadraticTo(27f, -17f, 22.5f, -20f)
        quadraticTo(16f, -16.5f, 9.8f, -20f)
        lineTo(3f, -18f)
        lineTo(6f, -24f)
        lineTo(2f, -28f)
        close()
    }
    private val stripes = Path()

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
            val look = pose.look
            val alpha = pose.alpha * look.alpha
            drawSilhouette(look, colour = look.rim ?: pose.rim, wider = RIM, alpha = alpha)
            drawSilhouette(look, colour = look.fur, wider = 0f, alpha = alpha)
            look.jumper?.let { drawPath(path = body, color = it, alpha = alpha) }
            look.stripes?.let { colour ->
                drawPath(path = stripes, color = colour, alpha = alpha, style = round(STRIPE))
            }
            translate(left = look.longer / 2, top = 0f) { drawFace(pose = pose, alpha = alpha) }
        }
    }

    private fun DrawScope.drawFace(pose: CatPose, alpha: Float) {
        val look = pose.look
        if (look.floppy) {
            drawPath(path = dogEar, color = lerp(look.fur, Color.Black, 0.35f), alpha = alpha)
        }
        look.mask?.let { drawPath(path = mask, color = it, alpha = alpha) }
        drawEyes(pose = pose, colour = pose.eyes ?: look.eyes, alpha = alpha)
        look.wears?.let { worn ->
            drawSprite(sprite = sprites[worn], at = Offset.Zero, alpha = pose.alpha)
        }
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
                alpha = pose.alpha,
            )
        }
    }

    private fun shape(pose: CatPose, swing: Float, step: Float) {
        val back = -pose.look.longer / 2
        val front = -back
        limbs.rewind()
        if (pose.inAir) {
            leg(x = back - 14, bend = -1f, foot = -5f)
            leg(x = back - 10, bend = -0.7f, foot = -1f)
            leg(x = front + 12, bend = 1.1f, foot = -7f)
            leg(x = front + 8, bend = 0.9f, foot = -2f)
        } else {
            leg(x = back - 14, bend = swing)
            leg(x = back - 9, bend = -step)
            leg(x = front + 13, bend = -swing)
            leg(x = front + 8, bend = step)
        }
        tail.rewind()
        tail.moveTo(back - 17, -17f)
        tail.cubicTo(
            x1 = back - 30,
            y1 = -18 - swing * 5,
            x2 = back - 30,
            y2 = -34 + step * 5,
            x3 = back - 40,
            y3 = -30 + swing * 7,
        )
        body.rewind()
        body.moveTo(back - 19, -15f)
        body.quadraticTo(back - 18, -25f, 0f, -23 - swing)
        body.quadraticTo(front + 15, -25f, front + 18, -17f)
        body.quadraticTo(front + 16, -8f, 0f, -10f)
        body.quadraticTo(back - 17, -7f, back - 19, -15f)
        body.close()
        stripes.rewind()
        for (x in StripesAt) {
            stripes.moveTo(x, -23f)
            stripes.lineTo(x - 2, if (pose.look.jumper == null) -15f else -11f)
        }
        if (pose.look.jumper != null) return
        stripes.moveTo(21f, -31f)
        stripes.lineTo(21f, -28f)
    }

    private fun leg(x: Float, bend: Float, foot: Float = 0f) {
        limbs.moveTo(x, -13f)
        limbs.quadraticTo(x + bend * 6, -6f, x + bend * 13, foot)
    }

    private fun DrawScope.drawSilhouette(
        look: CatLook,
        colour: Color,
        wider: Float,
        alpha: Float,
    ) {
        drawPath(path = limbs, color = colour, alpha = alpha, style = round(LEG + wider))
        drawPath(path = tail, color = colour, alpha = alpha, style = round(look.tail + wider))
        drawPart(part = body, colour = colour, wider = wider, alpha = alpha)
        val head = if (look.floppy) dogHead else catHead
        translate(left = look.longer / 2, top = 0f) {
            drawPart(part = head, colour = colour, wider = wider, alpha = alpha)
        }
    }

    private fun DrawScope.drawPart(part: Path, colour: Color, wider: Float, alpha: Float) {
        drawPath(path = part, color = colour, alpha = alpha)
        if (wider == 0f) return
        drawPath(path = part, color = colour, alpha = alpha, style = round(wider))
    }

    private fun round(width: Float) =
        Stroke(width = width, cap = StrokeCap.Round, join = StrokeJoin.Round)

    private fun DrawScope.drawEyes(pose: CatPose, colour: Color, alpha: Float) {
        val tall = if (pose.inAir) 4f else 3.6f
        // Wide open when there is nothing under its feet, and unimpressed when there is.
        val openDegrees = if (pose.inAir) 300f else 205f
        for (x in EyesAt) {
            if (pose.blinks) {
                drawLine(
                    color = colour,
                    start = Offset(x = x - 1.5f, y = -23f),
                    end = Offset(x = x + 1.5f, y = -22f),
                    strokeWidth = 1.6f,
                )
            } else {
                val at = Offset(x = x, y = -23.5f)
                drawEye(
                    at = at,
                    wide = 3.6f,
                    tall = tall,
                    openDegrees = openDegrees,
                    colour = colour,
                    alpha = alpha,
                )
                drawEye(
                    at = at.copy(x = x + 1),
                    wide = 1f,
                    tall = 2.8f,
                    openDegrees = openDegrees,
                    colour = FurColour,
                    alpha = alpha,
                )
            }
        }
    }

    private fun DrawScope.drawEye(
        at: Offset,
        wide: Float,
        tall: Float,
        openDegrees: Float,
        colour: Color,
        alpha: Float,
    ) = drawArc(
        color = colour,
        startAngle = STRAIGHT_DOWN - openDegrees / 2,
        sweepAngle = openDegrees,
        useCenter = false,
        topLeft = at - Offset(x = wide, y = tall),
        size = Size(width = wide * 2, height = tall * 2),
        alpha = alpha,
    )
}
