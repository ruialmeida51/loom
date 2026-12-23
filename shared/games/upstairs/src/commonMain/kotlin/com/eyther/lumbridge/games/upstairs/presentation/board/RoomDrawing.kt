package com.eyther.lumbridge.games.upstairs.presentation.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawSprite

internal const val SKIRTING = 392f
private const val COLUMN = 48f
private const val LINE = 52f
private const val SHADES = 7
private const val SHADE_HEIGHT = 60f

/** The wall and the floor of one storey, with the moon coming in through the window. */
internal class RoomDrawing(private val floor: Int, private val sprites: SpriteSheet) {
    private val colours = wallColours(floor)
    private val moonlight = Path().apply {
        moveTo(x = 230f, y = -400f)
        lineTo(x = 540f, y = -400f)
        lineTo(x = 230f, y = SKIRTING)
        lineTo(x = 60f, y = SKIRTING)
        close()
    }

    fun DrawScope.draw(area: Rect) {
        drawRect(color = colours.wall, topLeft = area.topLeft, size = area.size)
        drawWallpaper(area)
        drawPath(path = moonlight, color = Moonlight)
        drawLine(
            color = colours.wall,
            start = Offset(x = 476f, y = -400f),
            end = Offset(x = 145f, y = SKIRTING),
            strokeWidth = 7f,
        )
        drawLine(
            color = colours.wall,
            start = Offset(x = 140f, y = 200f),
            end = Offset(x = 330f, y = 200f),
            strokeWidth = 7f,
        )
        drawFloor(area)
        drawSprite(sprite = sprites["picture"], at = LeftFace)
        drawSprite(sprite = sprites["picture"], at = RightFace, scale = 1.1f)
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(Color.Transparent, Darkness),
                center = Offset(x = 200f, y = 350f),
                radius = 540f,
            ),
            topLeft = area.topLeft,
            size = area.size,
        )
    }

    /** The people in the pictures follow whatever moves at [watched]. */
    fun DrawScope.drawEyes(watched: Float, seconds: Float) {
        for (face in listOf(LeftFace, RightFace)) {
            if ((seconds * 0.23f + face.x) % 1 < 0.04f) continue
            val look = ((watched - face.x) * 0.012f).coerceIn(-1.6f, 1.6f)
            for (side in listOf(-4.5f, 4.5f)) {
                val eye = face + Offset(x = side, y = -2f)
                drawCircle(color = Paper, radius = 2.8f, center = eye)
                drawCircle(
                    color = Color(0xFFA3263C),
                    radius = 1.4f,
                    center = eye + Offset(x = look, y = 0.6f),
                )
            }
        }
    }

    private fun DrawScope.drawWallpaper(area: Rect) {
        var line = (area.top / LINE).toInt() - 1
        while (line * LINE < SKIRTING) {
            val shift = if (line % 2 == 0) 0f else COLUMN / 2
            var column = (area.left / COLUMN).toInt() - 1
            while (column * COLUMN < area.right) {
                val leaf = Path().apply {
                    val x = column * COLUMN + shift
                    val y = line * LINE
                    moveTo(x = x, y = y - 14)
                    quadraticTo(x1 = x + 13, y1 = y, x2 = x, y2 = y + 14)
                    quadraticTo(x1 = x - 13, y1 = y, x2 = x, y2 = y - 14)
                }
                drawPath(path = leaf, color = colours.pattern)
                column++
            }
            line++
        }
    }

    private fun DrawScope.drawFloor(area: Rect) {
        drawRect(
            color = colours.floor,
            topLeft = Offset(x = area.left, y = SKIRTING),
            size = Size(width = area.width, height = area.bottom - SKIRTING),
        )
        drawRect(
            color = Color.Black.copy(alpha = 0.28f),
            topLeft = Offset(x = area.left, y = SKIRTING),
            size = Size(width = area.width, height = 6f),
        )
        for (shade in 0 until SHADES) {
            val top = 440f + shade * SHADE_HEIGHT
            val last = shade == SHADES - 1
            drawRect(
                color = Color.Black.copy(alpha = 0.1f + shade * 0.07f),
                topLeft = Offset(x = area.left, y = top),
                size = Size(
                    width = area.width,
                    height = if (last) area.bottom - top else SHADE_HEIGHT,
                ),
            )
        }
    }

    private companion object {
        val Moonlight = Color(0x21BEE2E0)
        val Darkness = Color(0xD1000000)
        val LeftFace = Offset(x = 63f, y = 148f)
        val RightFace = Offset(x = 330f, y = 137f)
    }
}
