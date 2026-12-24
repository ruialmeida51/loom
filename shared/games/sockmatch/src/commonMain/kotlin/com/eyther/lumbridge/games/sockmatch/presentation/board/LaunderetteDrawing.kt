package com.eyther.lumbridge.games.sockmatch.presentation.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import com.eyther.lumbridge.games.common.presentation.board.StillPicture
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawSprite
import com.eyther.lumbridge.games.sockmatch.domain.model.LaunderetteThingDomain
import com.eyther.lumbridge.games.sockmatch.domain.model.SockKindDomain
import com.eyther.lumbridge.games.sockmatch.presentation.theme.WallBottom
import com.eyther.lumbridge.games.sockmatch.presentation.theme.WallTop
import com.eyther.lumbridge.games.sockmatch.presentation.theme.wool
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin

private const val MACHINES_BOTTOM = 160f
private const val WALL_BOTTOM = 844f
private const val COUNTER_TOP = 716f
private const val BRICK_WIDTH = 60f
private const val BRICK_HEIGHT = 38f
private const val BRICKS_TOP = 176f
private const val BRICK_ROWS = 12
private const val MACHINE_APART = 97f
private const val FIRST_MACHINE = 51f
private const val MACHINE_MIDDLE = 111f
private const val DRUM_MIDDLE = 119f
private const val SOCKS_PER_DRUM = 4
private const val LIGHTS = 12

private val Night = Color(0xFF1C1233)
private val Counter = Color(0xFF4A1F48)
private val Wall = arrayOf(
    0f to WallTop,
    0.24f to Color(0xFF5A2A66),
    0.74f to WallBottom,
    1f to Color(0xFF6A2A5C),
)
private val Lamps = listOf(
    Color(0xFFE0503F),
    Color(0xFFF2B632),
    Color(0xFF48A36B),
    Color(0xFF3F78C9),
)
private val PartyLights = listOf(Color(0x4DFFD65A), Color(0x4D7CF0DE), Color(0x4DFFB6D0))

/** The launderette behind the pile, with whatever was bought for it. */
internal class LaunderetteDrawing(
    private val sprites: SpriteSheet,
    private val things: Set<LaunderetteThingDomain>,
) {
    private val room = StillPicture()
    private val porthole = Path().apply {
        addOval(Rect(center = Offset.Zero, radius = 26f))
    }

    /** @param margin how far the board can shake. */
    fun DrawScope.draw(area: Rect, margin: Float, seconds: Float) {
        val wide = area.inflate(margin)
        with(room) { draw(area = area, key = null, margin = margin) { drawRoom(wide) } }
        drawWashing(area = wide, seconds = seconds)
        for (thing in things) drawThing(thing = thing, seconds = seconds)
        drawCounter(wide)
    }

    private fun DrawScope.drawRoom(area: Rect) {
        drawRect(
            brush = Brush.verticalGradient(*Wall, startY = 0f, endY = WALL_BOTTOM),
            topLeft = area.topLeft,
            size = area.size,
        )
        drawBricks(area)
        drawRect(
            color = Night,
            topLeft = area.topLeft,
            size = Size(width = area.width, height = MACHINES_BOTTOM + 8 - area.top),
        )
        forEachMachine(area) { index, middle ->
            drawSprite(sprite = sprites["machine"], at = Offset(x = middle, y = MACHINE_MIDDLE))
            drawCircle(
                color = Lamps[index.mod(Lamps.size)],
                radius = 4f,
                center = Offset(x = middle - 31, y = 72f),
            )
        }
    }

    private fun DrawScope.drawCounter(area: Rect) {
        drawRect(
            color = Counter,
            topLeft = Offset(x = area.left, y = COUNTER_TOP),
            size = Size(width = area.width, height = area.bottom - COUNTER_TOP),
        )
        drawRect(
            color = Color.Black,
            topLeft = Offset(x = area.left, y = COUNTER_TOP),
            size = Size(width = area.width, height = 5f),
            alpha = 0.2f,
        )
    }

    private fun DrawScope.drawBricks(area: Rect) = repeat(BRICK_ROWS) { row ->
        val top = BRICKS_TOP + row * BRICK_HEIGHT
        var left = floor(area.left / BRICK_WIDTH) * BRICK_WIDTH - row % 2 * BRICK_WIDTH / 2
        while (left < area.right) {
            drawRect(
                color = Color.White,
                topLeft = Offset(x = left, y = top),
                size = Size(width = BRICK_WIDTH, height = BRICK_HEIGHT),
                alpha = 0.05f,
                style = Stroke(width = 2f),
            )
            left += BRICK_WIDTH
        }
    }

    private inline fun forEachMachine(area: Rect, act: (index: Int, middle: Float) -> Unit) {
        val first = floor((area.left - FIRST_MACHINE) / MACHINE_APART).toInt()
        val last = ceil((area.right - FIRST_MACHINE) / MACHINE_APART).toInt()
        for (index in first..last) act(index, FIRST_MACHINE + index * MACHINE_APART)
    }

    private fun DrawScope.drawWashing(area: Rect, seconds: Float) =
        forEachMachine(area) { index, middle ->
            translate(left = middle, top = DRUM_MIDDLE) {
                clipPath(porthole) { drawDrum(index = index, seconds = seconds) }
            }
            drawSprite(
                sprite = sprites["machine_glass"],
                at = Offset(x = middle, y = MACHINE_MIDDLE),
            )
        }

    private fun DrawScope.drawDrum(index: Int, seconds: Float) {
        val pace = (1.6f + index.mod(Lamps.size) * 0.3f) * if (index % 2 == 0) 1 else -1
        repeat(SOCKS_PER_DRUM) { sock ->
            val angle = seconds * pace + sock * 1.6f
            val kind = SockKindDomain.entries[(index * 3 + sock).mod(SockKindDomain.entries.size)]
            val at = Offset(x = cos(angle) * 13, y = 2 + sin(angle) * 12)
            withTransform({ rotate(degrees = angle * 180 / PI.toFloat(), pivot = at) }) {
                drawOval(
                    color = kind.wool.first(),
                    topLeft = at - Offset(x = 10f, y = 6f),
                    size = Size(width = 20f, height = 12f),
                )
            }
        }
        drawRect(
            color = Color(0x408CDCF0),
            topLeft = Offset(x = -30f, y = sin(seconds * 3 + index) * 3 - 1),
            size = Size(width = 60f, height = 40f),
        )
    }

    private fun DrawScope.drawThing(thing: LaunderetteThingDomain, seconds: Float) {
        when (thing) {
            LaunderetteThingDomain.MOON -> {
                drawCircle(
                    color = Color(0x29FFF0C8),
                    radius = 60f,
                    center = Offset(x = 330f, y = 230f),
                )
                drawSprite(sprite = sprites["thing_moon"], at = Offset(x = 330f, y = 230f))
            }
            LaunderetteThingDomain.NEON_SIGN -> drawSprite(
                sprite = sprites["thing_neon_sign"],
                at = Offset(x = 42f, y = 216f),
                turn = -8f,
                alpha = if (isLit(seconds + 3)) 1f else 0.35f,
            )
            LaunderetteThingDomain.FERN ->
                drawSprite(sprite = sprites["thing_fern"], at = Offset(x = 364f, y = 606f))
            LaunderetteThingDomain.RADIO ->
                drawSprite(sprite = sprites["thing_radio"], at = Offset(x = 33f, y = 617f))
            LaunderetteThingDomain.MIRROR_BALL -> drawMirrorBall(seconds)
        }
    }

    private fun DrawScope.drawMirrorBall(seconds: Float) {
        repeat(LIGHTS) { index ->
            val angle = seconds * 0.5f + index * 0.52f
            val middle = Offset(
                x = 195 + cos(angle) * (90 + index % 3 * 50),
                y = 400 + sin(angle * 1.3f) * 200,
            )
            drawOval(
                color = PartyLights[index % PartyLights.size],
                topLeft = middle - Offset(x = 7f, y = 5f),
                size = Size(width = 14f, height = 10f),
            )
        }
        drawLine(
            color = Color(0xFF120A22),
            start = Offset(x = 195f, y = MACHINES_BOTTOM),
            end = Offset(x = 195f, y = 178f),
            strokeWidth = 2f,
        )
        drawSprite(sprite = sprites["thing_mirror_ball"], at = Offset(x = 195f, y = 192f))
    }
}

// Old neon. It flickers now and then.
internal fun isLit(seconds: Float): Boolean = sin(seconds * 23) + sin(seconds * 7.3f) > -1.75f
