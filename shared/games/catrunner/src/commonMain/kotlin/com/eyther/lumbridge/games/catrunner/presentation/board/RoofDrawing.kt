package com.eyther.lumbridge.games.catrunner.presentation.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import com.eyther.lumbridge.games.catrunner.domain.model.RoofDomain
import com.eyther.lumbridge.games.catrunner.domain.model.RoofKindDomain
import com.eyther.lumbridge.games.common.presentation.effects.BoardLetters
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSprite
import com.eyther.lumbridge.games.common.presentation.sprites.drawPixelPart
import kotlin.math.ceil
import kotlin.math.roundToInt

private const val ROOFS = 3

// The part of a roof that sticks out over its wall, and how far.
private const val EAVES = 44
private const val INSET = 3
private const val SIGN_BELOW = 76f
private const val SIGN_FROM = 260f
private const val GIVES_FOR = 0.22f
private const val POST = 3 * PIXEL
private const val ROPE = PIXEL

private val PostColour = Color(0xFF4A3550)
private val RopeColour = Color(0xFF3C2F48)
private val SignInk = Color(0xFF4A2F38)

/** What the cat runs on, in as many pieces as it is long. */
internal class RoofDrawing(
    private val pictures: RunPictures,
    private val letters: BoardLetters,
    private val signs: () -> List<String>,
) {
    private val roofs = List(ROOFS) { index -> pictures.place["roof_$index"] }
    private val ice = if (ICE in pictures.place.names) pictures.place[ICE] else roofs.first()
    private val awnings = List(2) { frame -> pictures.things["awning_$frame"] }
    private val lift = pictures.things["lift"]
    private var gave: RoofDomain? = null
    private var gaveAt = 0f

    /** This awning has just thrown the cat. */
    fun give(awning: RoofDomain?, seconds: Float) {
        gave = awning
        gaveAt = seconds
    }

    /** @param seconds how long the run has lasted. */
    fun DrawScope.draw(roof: RoofDomain, camera: RunCamera, area: Rect, seconds: Float) {
        val left = camera.across(roof.x)
        val right = camera.across(roof.end)
        if (right < area.left || left > area.right) return
        val at = Offset(x = left, y = camera.down(roof.heightAt(seconds)))
        when (roof.kind) {
            RoofKindDomain.ROOF -> {
                drawHouse(roofs[roof.seed % ROOFS], at, roof.width, area)
                drawSign(roof = roof, at = at)
            }
            RoofKindDomain.ICE -> drawHouse(ice, at, roof.width, area)
            RoofKindDomain.AWNING -> drawAwning(roof = roof, at = at, area = area, seconds)
            RoofKindDomain.LIFT -> drawLift(roof = roof, at = at, area = area)
        }
    }

    private fun DrawScope.drawHouse(house: PixelSprite, at: Offset, width: Float, area: Rect) {
        val whole = (width / PIXEL).roundToInt()
        val piece = house.size.width
        val end = house.size.height
        for (from in 0 until whole step piece) {
            val length = minOf(piece, whole - from)
            val x = at.x + from * PIXEL
            if (x > area.right || x + length * PIXEL < area.left) continue
            val first = if (from == 0) INSET else 0
            val last = if (from + length == whole) length - INSET else length
            drawPart(
                sheet = pictures.place,
                sprite = house,
                part = IntRect(left = 0, top = 0, right = length, bottom = EAVES),
                at = Offset(x = x, y = at.y),
            )
            if (last <= first) continue
            drawPart(
                sheet = pictures.place,
                sprite = house,
                part = IntRect(left = first, top = EAVES, right = last, bottom = end),
                at = Offset(x = x + first * PIXEL, y = at.y + EAVES * PIXEL),
            )
        }
    }

    // On some of the longer ones.
    private fun DrawScope.drawSign(roof: RoofDomain, at: Offset) {
        if (roof.width < SIGN_FROM || roof.seed % 2 == 0) return
        val all = signs()
        val middle = at + Offset(x = roof.width * SIGN_ALONG, y = SIGN_BELOW)
        with(pictures) { draw(name = "sign", at = middle) }
        with(letters) {
            write(
                text = all[roof.seed / 2 % all.size],
                at = middle + Offset(x = 0f, y = SIGN_HALF),
                size = SIGN_LETTERS,
                colour = SignInk,
                width = SIGN_WIDTH,
            )
        }
    }

    private fun DrawScope.drawAwning(roof: RoofDomain, at: Offset, area: Rect, seconds: Float) {
        for (x in listOf(at.x + POST * 2, at.x + roof.width - POST * 3)) {
            drawRect(
                color = PostColour,
                topLeft = Offset(x = x, y = at.y + 8),
                size = Size(width = POST, height = (area.bottom - at.y).coerceAtLeast(0f)),
            )
        }
        val gives = roof == gave && seconds - gaveAt < GIVES_FOR
        val awning = awnings[if (gives) 1 else 0]
        drawTiles(sprite = awning, at = at, width = roof.width)
    }

    private fun DrawScope.drawLift(roof: RoofDomain, at: Offset, area: Rect) {
        for (x in listOf(at.x + POST, at.x + roof.width - POST - ROPE)) {
            drawRect(
                color = RopeColour,
                topLeft = Offset(x = x, y = area.top),
                size = Size(width = ROPE, height = at.y - area.top),
            )
        }
        drawTiles(sprite = lift, at = at, width = roof.width)
    }

    private fun DrawScope.drawTiles(sprite: PixelSprite, at: Offset, width: Float) {
        val whole = ceil(width / PIXEL).toInt()
        val corner = at - Offset(x = 0f, y = sprite.anchor.y * PIXEL)
        for (from in 0 until whole step sprite.size.width) {
            drawPart(
                sheet = pictures.things,
                sprite = sprite,
                part = IntRect(
                    offset = IntOffset.Zero,
                    size = IntSize(
                        width = minOf(sprite.size.width, whole - from),
                        height = sprite.size.height,
                    ),
                ),
                at = corner + Offset(x = from * PIXEL, y = 0f),
            )
        }
    }

    private fun DrawScope.drawPart(
        sheet: PixelSheet,
        sprite: PixelSprite,
        part: IntRect,
        at: Offset,
    ) = drawPixelPart(sheet = sheet, sprite = sprite, part = part, at = at, scale = PIXEL)

    private companion object {
        const val ICE = "roof_3"
        const val SIGN_ALONG = 0.45f
        const val SIGN_HALF = 19f
        const val SIGN_LETTERS = 11f
        const val SIGN_WIDTH = 128f
    }
}
