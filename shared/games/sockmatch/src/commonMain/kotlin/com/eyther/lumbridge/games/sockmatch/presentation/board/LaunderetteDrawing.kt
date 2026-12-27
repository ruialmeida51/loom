package com.eyther.lumbridge.games.sockmatch.presentation.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.eyther.lumbridge.games.common.presentation.board.StillPicture
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawPixelTiles
import com.eyther.lumbridge.games.common.presentation.sprites.drawPixels
import com.eyther.lumbridge.games.sockmatch.domain.model.LaunderetteThingDomain
import com.eyther.lumbridge.games.sockmatch.presentation.theme.RopeColour
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin

private const val MACHINES_BOTTOM = 160f
private const val WALL_TOP = 168f
private const val COUNTER_TOP = 716f
private const val MACHINE_APART = 97f
private const val FIRST_MACHINE = 51f
private const val MACHINE_MIDDLE = 111f
private const val DRUM_MIDDLE = 119f
private const val MACHINES = 4
private const val DRUM_FRAMES = 16
private const val LIGHTS = 12

private val MoonPlace = Offset(x = 330f, y = 230f)
private val SignPlace = Offset(x = 42f, y = 216f)
private val FernPlace = Offset(x = 350f, y = 584f)
private val RadioPlace = Offset(x = 44f, y = 608f)
private val BallPlace = Offset(x = 195f, y = 196f)
private val PartyLights = listOf(Color(0x4DFFD65A), Color(0x4D7CF0DE), Color(0x4DFFB6D0))

// How large a pixel of the pictures is on the board.
internal const val PIXEL = 1.3f

/** The launderette behind the pile, with whatever was bought for it. */
internal class LaunderetteDrawing(
    private val sprites: PixelSheet,
    private val things: Set<LaunderetteThingDomain>,
) {
    private val room = StillPicture()

    /** @param margin how far the board can shake. */
    fun DrawScope.draw(area: Rect, margin: Float, seconds: Float) {
        val wide = area.inflate(margin)
        with(room) { draw(area = area, key = null, margin = margin) { drawRoom(wide) } }
        forEachMachine(area) { index, middle ->
            put(
                name = "drum_${drumFrame(index = index, seconds = seconds)}",
                at = Offset(x = middle, y = DRUM_MIDDLE),
            )
        }
        for (thing in things) drawThing(thing = thing, seconds = seconds)
    }

    private fun DrawScope.drawRoom(area: Rect) {
        drawWall(sprites = sprites, area = area, top = WALL_TOP)
        drawCounter(sprites = sprites, area = area, top = COUNTER_TOP)
        forEachMachine(area) { index, middle ->
            put(
                name = "machine_${index.mod(MACHINES)}",
                at = Offset(x = middle, y = MACHINE_MIDDLE),
            )
        }
    }

    private inline fun forEachMachine(area: Rect, act: (index: Int, middle: Float) -> Unit) {
        val first = floor((area.left - FIRST_MACHINE) / MACHINE_APART).toInt()
        val last = ceil((area.right - FIRST_MACHINE) / MACHINE_APART).toInt()
        for (index in first..last) act(index, FIRST_MACHINE + index * MACHINE_APART)
    }

    // Each has its own pace, and every other one goes the other way round.
    private fun drumFrame(index: Int, seconds: Float): Int {
        val pace = (1.6f + index.mod(MACHINES) * 0.3f) * if (index % 2 == 0) 1 else -1
        val turns = seconds * pace / (2 * PI.toFloat()) + index * 0.4f
        return floor(turns * DRUM_FRAMES).toInt().mod(DRUM_FRAMES)
    }

    private fun DrawScope.drawThing(thing: LaunderetteThingDomain, seconds: Float) {
        when (thing) {
            LaunderetteThingDomain.MOON -> put(name = thing.sprite, at = MoonPlace)
            LaunderetteThingDomain.NEON_SIGN -> put(
                name = thing.sprite,
                at = SignPlace,
                alpha = if (isLit(seconds + 3)) 1f else 0.35f,
            )
            LaunderetteThingDomain.FERN -> put(name = thing.sprite, at = FernPlace)
            LaunderetteThingDomain.RADIO -> put(name = thing.sprite, at = RadioPlace)
            LaunderetteThingDomain.MIRROR_BALL -> drawMirrorBall(seconds)
        }
    }

    private fun DrawScope.drawMirrorBall(seconds: Float) {
        repeat(LIGHTS) { index ->
            val angle = seconds * 0.5f + index * 0.52f
            drawRect(
                color = PartyLights[index % PartyLights.size],
                topLeft = Offset(
                    x = 195 + cos(angle) * (90 + index % 3 * 50),
                    y = 400 + sin(angle * 1.3f) * 200,
                ),
                size = Size(width = PIXEL * 9, height = PIXEL * 6),
            )
        }
        drawRect(
            color = Color(0xFF120A22),
            topLeft = Offset(x = BallPlace.x - PIXEL / 2, y = MACHINES_BOTTOM),
            size = Size(width = PIXEL, height = BallPlace.y - MACHINES_BOTTOM),
        )
        put(name = LaunderetteThingDomain.MIRROR_BALL.sprite, at = BallPlace)
    }

    private fun DrawScope.put(name: String, at: Offset, alpha: Float = 1f) = drawPixels(
        sheet = sprites,
        sprite = sprites[name],
        at = at,
        scale = PIXEL,
        alpha = alpha,
    )
}

/** Bricks everywhere, dark above [top] and in the light of the sign below it. */
internal fun DrawScope.drawWall(sprites: PixelSheet, area: Rect, top: Float) {
    if (area.top < top) {
        drawPixelTiles(
            sheet = sprites,
            sprite = sprites["wall_top"],
            area = area.copy(bottom = top),
            corner = Offset(x = 0f, y = top),
            scale = PIXEL,
        )
    }
    drawPixelTiles(
        sheet = sprites,
        sprite = sprites["wall"],
        area = area.copy(top = maxOf(top, area.top)),
        corner = Offset(x = 0f, y = top),
        scale = PIXEL,
    )
}

/** The table where the washing gets folded, from [top] down. */
internal fun DrawScope.drawCounter(sprites: PixelSheet, area: Rect, top: Float) = drawPixelTiles(
    sheet = sprites,
    sprite = sprites["counter"],
    area = area.copy(top = top),
    corner = Offset(x = 0f, y = top),
    scale = PIXEL,
)

/** The washing line, which goes on beyond a screen that is wider than the board. */
internal fun DrawScope.drawRope(sprites: PixelSheet, area: Rect, top: Float) {
    val rope = sprites["rope"]
    drawPixels(sheet = sprites, sprite = rope, at = Offset(x = 0f, y = top), scale = PIXEL)
    for (side in listOf(area.copy(right = 0f), area.copy(left = rope.size.width * PIXEL))) {
        if (side.width > 0) {
            drawRect(
                color = RopeColour,
                topLeft = Offset(x = side.left, y = top + PIXEL),
                size = Size(width = side.width, height = PIXEL * 2),
            )
        }
    }
}

// Old neon. It flickers now and then.
internal fun isLit(seconds: Float): Boolean = sin(seconds * 23) + sin(seconds * 7.3f) > -1.75f
