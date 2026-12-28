package com.eyther.lumbridge.games.catrunner.presentation.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.IntRect
import com.eyther.lumbridge.games.catrunner.domain.model.level.StandDomain
import com.eyther.lumbridge.games.catrunner.domain.model.level.StandKindDomain
import com.eyther.lumbridge.games.catrunner.domain.run.EscapeRun
import com.eyther.lumbridge.games.catrunner.domain.run.heightAt
import com.eyther.lumbridge.games.catrunner.presentation.theme.PaleColour
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSprite
import com.eyther.lumbridge.games.common.presentation.sprites.drawPixelPart
import kotlin.math.roundToInt
import kotlin.math.sin

private const val ROOFS = 3

// The part of a roof that sticks out over its wall, and how far.
private const val EAVES = 44
private const val INSET = 3

// A long roof is a row of houses.
private const val LONGEST = 420
private const val PART = 288
private const val GIVES_FOR = 0.22f
private const val POST = 3f
private const val DEEP = 400f
private const val AWNING_HIGH = 26
private const val BOARD_HIGH = 13
private const val PLANK = 13f
private const val PLANK_WIDE = 11f
private const val SHAKES = 26f
private const val GLOWS = 17f

private val PostColour = Color(0xFF4A3550)
private val DarkWood = Color(0xFF3A2230)
private val LightWood = Color(0xFFE8B06A)
private val Wood = Color(0xFFC97F4A)
private val UnderWood = Color(0xFF9C5A38)
private val LampColour = Color(0xFF2F2040)
private val LampOut = Color(0xFF6D5D86)
private val LampLit = Color(0xFFFFD34F)

/** What the cat runs on: houses, and all that is put up over and between them. */
internal class RoofDrawing(private val pictures: RunPictures) {
    private val roofs = List(ROOFS) { index -> pictures.place["roof_$index"] }
    private val awnings = List(2) { frame -> pictures.things["awning_$frame"] }
    private val board = pictures.things["lift"]
    private var gave: StandDomain? = null
    private var gaveAt = 0f

    /** This awning has just thrown the cat. */
    fun give(awning: StandDomain, seconds: Float) {
        gave = awning
        gaveAt = seconds
    }

    fun DrawScope.draw(run: EscapeRun, camera: RunCamera, area: Rect, seconds: Float) {
        for (house in run.level.houses) {
            when {
                camera.across(house.end) < area.left || camera.across(house.x) > area.right -> Unit
                house.kind == StandKindDomain.AWNING ->
                    drawAwning(house, camera, seconds, posts = DEEP)
                else -> drawRow(house, camera, area)
            }
        }
        for (ledge in run.level.ledges) {
            val isOut = camera.across(ledge.end) < area.left || camera.across(ledge.x) > area.right
            if (isOut || run.isBroken(ledge)) continue
            val below = run.level.heightAt(ledge.x + POST)
            when (ledge.kind) {
                StandKindDomain.AWNING ->
                    drawAwning(ledge, camera, seconds, posts = ledge.height - below)
                StandKindDomain.PLANKS -> drawPlanks(ledge, run, camera, seconds)
                else -> drawBoard(ledge = ledge, run = run, camera = camera)
            }
        }
        run.level.lanterns.forEachIndexed { index, x ->
            val at = camera.spot(x = x, height = run.level.heightAt(x))
            if (at.x in area.left - DEEP..area.right + DEEP) {
                drawLantern(at = at, isLit = index <= run.lantern, seconds = seconds)
            }
        }
    }

    private fun DrawScope.drawRow(house: StandDomain, camera: RunCamera, area: Rect) {
        val whole = house.width.roundToInt()
        var from = 0
        var look = house.look
        while (from < whole) {
            val left = whole - from
            val width = if (left < LONGEST) left else PART
            val at = camera.spot(x = house.x + from, height = house.height)
            drawHouse(roof = roofs[look % ROOFS], at = at, whole = width, area = area)
            from += width
            look++
        }
    }

    private fun DrawScope.drawHouse(roof: PixelSprite, at: Offset, whole: Int, area: Rect) {
        for (from in 0 until whole step roof.size.width) {
            val length = minOf(roof.size.width, whole - from)
            val x = at.x + from * PIXEL
            if (x > area.right || x + length * PIXEL < area.left) continue
            drawPart(
                sprite = roof,
                part = IntRect(left = 0, top = 0, right = length, bottom = EAVES),
                at = Offset(x = x, y = at.y),
            )
            val first = if (from == 0) INSET else 0
            val last = if (from + length == whole) length - INSET else length
            if (last <= first) continue
            // The wall goes on for as far down as there is to see.
            var y = at.y + EAVES * PIXEL
            while (y < area.bottom) {
                drawPart(
                    sprite = roof,
                    part = IntRect(
                        left = first,
                        top = EAVES,
                        right = last,
                        bottom = roof.size.height,
                    ),
                    at = Offset(x = x + first * PIXEL, y = y),
                )
                y += (roof.size.height - EAVES) * PIXEL
            }
        }
    }

    private fun DrawScope.drawAwning(
        awning: StandDomain,
        camera: RunCamera,
        seconds: Float,
        posts: Float,
    ) {
        val at = camera.spot(x = awning.x, height = awning.height)
        for (across in listOf(POST + 1, awning.width - POST * 2)) {
            drawBlock(at = at, across = across, down = 4f, wide = POST, high = posts - 4, PostColour)
        }
        val gives = awning == gave && seconds - gaveAt < GIVES_FOR
        val sprite = awnings[if (gives) 1 else 0]
        // One cloth, however wide it is.
        val wide = awning.width / sprite.size.width
        val corner = at - Offset(x = 0f, y = sprite.anchor.y * PIXEL)
        withTransform({ scale(scaleX = wide, scaleY = 1f, pivot = corner) }) {
            drawPixelPart(
                sheet = pictures.things,
                sprite = sprite,
                part = IntRect(0, 0, sprite.size.width, minOf(AWNING_HIGH, sprite.size.height)),
                at = corner,
                scale = PIXEL,
            )
        }
    }

    private fun DrawScope.drawBoard(ledge: StandDomain, run: EscapeRun, camera: RunCamera) {
        val at = camera.spot(x = ledge.x, height = ledge.height)
        for (across in listOf(5f, ledge.width - 8)) {
            val below = run.level.houses.firstOrNull { it.isUnder(ledge.x + across) }?.height
            val high = ledge.height - (below ?: -DEEP) - 6
            if (high > 0) {
                drawBlock(at, across = across, down = 6f, wide = POST, high = high, PostColour)
            }
        }
        val whole = ledge.width.roundToInt()
        for (from in 0 until whole step board.size.width) {
            drawPixelPart(
                sheet = pictures.things,
                sprite = board,
                part = IntRect(
                    left = 0,
                    top = 0,
                    right = minOf(board.size.width, whole - from),
                    bottom = BOARD_HIGH,
                ),
                at = at + Offset(x = from * PIXEL, y = 0f),
                scale = PIXEL,
            )
        }
    }

    // Loose, with gaps between them, and they rattle when the cat is near.
    private fun DrawScope.drawPlanks(
        planks: StandDomain,
        run: EscapeRun,
        camera: RunCamera,
        seconds: Float,
    ) {
        val at = camera.spot(x = planks.x, height = planks.height)
        val isNear = run.cat.x > planks.x - 40 && run.cat.x < planks.end + 40
        val rattles = if (isNear) sin(seconds * SHAKES).roundToInt().toFloat() else 0f
        repeat((planks.width / PLANK).toInt()) { index ->
            val across = index * PLANK
            val down = if (index % 3 == 1) 1f + rattles else 0f
            drawBlock(at, across, down, wide = PLANK_WIDE, high = 11f, DarkWood)
            val wood = if (index % 2 == 0) Wood else LightWood
            drawBlock(at, across + 1, down + 1, wide = PLANK_WIDE - 2, high = 6f, wood)
            drawBlock(at, across + 1, down + 7, wide = PLANK_WIDE - 2, high = 3f, UnderWood)
            drawBlock(at, across + 3 + index % 3, down + 2, wide = 1f, high = 6f, DarkWood)
        }
    }

    private fun DrawScope.drawLantern(at: Offset, isLit: Boolean, seconds: Float) {
        if (isLit) {
            drawCircle(
                color = LampLit,
                radius = GLOWS * PIXEL,
                center = at - Offset(x = 0f, y = 38 * PIXEL),
                alpha = 0.28f + sin(seconds * 5) * 0.04f,
            )
        }
        drawBlock(at, across = -1f, down = -31f, wide = POST, high = 31f, PostColour)
        drawBlock(at, across = -4f, down = -3f, wide = 9f, high = POST, PostColour)
        drawBlock(at, across = -5f, down = -45f, wide = 11f, high = 14f, LampColour)
        val glass = if (isLit) LampLit else LampOut
        drawBlock(at, across = -3f, down = -43f, wide = 7f, high = 10f, glass)
        if (isLit) drawBlock(at, across = -1f, down = -41f, wide = POST, high = 6f, PaleColour)
    }

    private fun DrawScope.drawPart(sprite: PixelSprite, part: IntRect, at: Offset) =
        drawPixelPart(sheet = pictures.place, sprite = sprite, part = part, at = at, scale = PIXEL)
}

/** A plain block, measured in the pixels of the drawings from [at]. */
internal fun DrawScope.drawBlock(
    at: Offset,
    across: Float,
    down: Float,
    wide: Float,
    high: Float,
    colour: Color,
) = drawRect(
    color = colour,
    topLeft = at + Offset(x = across, y = down) * PIXEL,
    size = Size(width = wide, height = high.coerceAtLeast(0f)) * PIXEL,
)
