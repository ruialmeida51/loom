package com.eyther.lumbridge.games.shedwar.presentation.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawSprite
import com.eyther.lumbridge.games.shedwar.domain.model.AgeDomain
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.sqrt

private const val GROUND = Garden.GROUND
private const val FAR = 0.75f
private const val NEAR = 0.5f
private const val STARS = 46
private const val SUN = 62f

/** Paints one age: its sky, what is far away and the ground with what lies under it. */
internal class BackdropDrawing(private val sprites: SpriteSheet) {
    // Skies and hills are kept, because making them again for every frame is slow.
    private val skies = mutableMapOf<Pair<AgeDomain, Float>, Brush>()
    private val hills = mutableMapOf<Float, Path>()

    /** @param look what is in the middle of the board. Things far away move with it. */
    fun DrawScope.draw(age: AgeDomain, area: Rect, look: Float, seconds: Float) {
        val colours = age.colours
        drawRect(
            brush = skies.getOrPut(age to area.top) {
                Brush.verticalGradient(
                    colors = listOf(colours.skyTop, colours.skyBottom),
                    startY = area.top.coerceAtMost(0f),
                    endY = GROUND,
                )
            },
            topLeft = area.topLeft,
            size = area.size,
        )
        val away = Offset(x = (look - Garden.WIDTH / 2) * FAR, y = 0f)
        val closer = Offset(x = (look - Garden.WIDTH / 2) * NEAR, y = 0f)
        when (age) {
            AgeDomain.STONE -> drawVolcano(at = away, colours = colours, seconds = seconds)
            AgeDomain.HAUNT -> drawCastle(at = away, colours = colours)
            AgeDomain.PAWS -> drawTents(at = away, colours = colours, seconds = seconds)
            AgeDomain.ARCADE -> drawPixelSun(at = away, colours = colours)
            AgeDomain.STARS -> drawNight(at = away, colours = colours, seconds = seconds)
        }
        drawHills(at = closer, colour = colours.near)
        drawGround(area = area, colours = colours)
    }

    private fun DrawScope.drawVolcano(at: Offset, colours: AgeColours, seconds: Float) {
        drawCircle(color = Color(0xFFFFF0C4), radius = 34f, center = at + Offset(x = 130f, y = 96f))
        val top = at + Offset(x = 330f, y = 128f)
        drawPath(
            path = shape(
                listOf(
                    top + Offset(x = -26f, y = 0f),
                    top + Offset(x = 26f, y = 0f),
                    Offset(x = top.x + 170, y = GROUND),
                    Offset(x = top.x - 170, y = GROUND),
                ),
            ),
            color = colours.far,
        )
        drawPath(
            path = shape(
                listOf(
                    top + Offset(x = -26f, y = 0f),
                    top + Offset(x = 26f, y = 0f),
                    top + Offset(x = 34f, y = 34f),
                    top + Offset(x = 14f, y = 20f),
                    top + Offset(x = 2f, y = 62f),
                    top + Offset(x = -12f, y = 22f),
                    top + Offset(x = -34f, y = 30f),
                ),
            ),
            color = Color(0xFFE8674A),
        )
        for (puff in 0 until 4) {
            val part = (seconds * 0.12f + puff / 4f) % 1
            drawCircle(
                color = Color(0xFF8E7464),
                radius = 12f + part * 26,
                center = top + Offset(x = part * 60, y = -10 - part * 100),
                alpha = 0.5f * (1 - part),
            )
        }
    }

    private fun DrawScope.drawCastle(at: Offset, colours: AgeColours) {
        val moon = at + Offset(x = 160f, y = 100f)
        drawCircle(color = Color(0x33F6EFC8), radius = 66f, center = moon)
        drawCircle(color = Color(0xFFF6EFC8), radius = 48f, center = moon)
        for ((spot, radius) in Craters) {
            drawCircle(color = Color(0xFFE2D9AC), radius = radius, center = moon + spot)
        }
        val castle = at + Offset(x = 380f, y = 0f)
        for ((x, top, width) in Towers) {
            drawRect(
                color = colours.far,
                topLeft = castle + Offset(x = x, y = top),
                size = Size(width = width, height = GROUND - top),
            )
            drawPath(
                path = shape(
                    listOf(
                        castle + Offset(x = x - 6, y = top),
                        castle + Offset(x = x + width / 2, y = top - width * 1.2f),
                        castle + Offset(x = x + width + 6, y = top),
                    ),
                ),
                color = colours.far,
            )
            drawRect(
                color = Color(0xFFFFB05A),
                topLeft = castle + Offset(x = x + width / 2 - 3, y = top + 14),
                size = Size(width = 6f, height = 10f),
            )
        }
    }

    private fun DrawScope.drawTents(at: Offset, colours: AgeColours, seconds: Float) {
        for (cloud in 0 until 4) {
            val x = at.x + (cloud * 230 + seconds * 5) % 920 - 160
            for ((shift, radius) in listOf(-20f to 15f, 0f to 22f, 22f to 16f)) {
                drawCircle(
                    color = Color.White,
                    radius = radius,
                    center = Offset(x = x + shift, y = 70f + cloud % 2 * 46),
                    alpha = 0.85f,
                )
            }
        }
        drawHills(at = at + Offset(x = 60f, y = -34f), colour = colours.far)
        for ((x, colour) in Tents) {
            val top = at + Offset(x = x, y = 214f)
            drawPath(
                path = shape(
                    listOf(
                        top,
                        Offset(x = top.x + 42, y = GROUND),
                        Offset(x = top.x - 42, y = GROUND),
                    ),
                ),
                color = colour,
            )
            drawPath(
                path = shape(
                    listOf(
                        top,
                        Offset(x = top.x + 14, y = GROUND),
                        Offset(x = top.x - 14, y = GROUND),
                    ),
                ),
                color = Color(0xFFFFF7E6),
            )
            drawPath(
                path = shape(
                    listOf(
                        top + Offset(x = 0f, y = -20f),
                        top + Offset(x = 18f, y = -14f + sin(seconds * 3 + x) * 2),
                        top + Offset(x = 0f, y = -8f),
                    ),
                ),
                color = colour,
            )
        }
    }

    private fun DrawScope.drawPixelSun(at: Offset, colours: AgeColours) {
        val sun = at + Offset(x = 280f, y = 190f)
        var y = -SUN
        while (y < SUN) {
            val half = floor(sqrt(SUN * SUN - y * y) / 6) * 6
            val cut = y > 0 && (y / 8).toInt() % 2 == 1
            if (!cut) {
                drawRect(
                    color = if (y < 0) Color(0xFFFFD45A) else Color(0xFFFF6FA0),
                    topLeft = sun + Offset(x = -half, y = y),
                    size = Size(width = half * 2, height = 8.2f),
                )
            }
            y += 8
        }
        for (block in 0 until 22) {
            val height = 40f + (block * 37 % 60)
            drawRect(
                color = colours.far,
                topLeft = Offset(x = at.x - 200 + block * 44, y = GROUND - 30 - height),
                size = Size(width = 40f, height = height + 30),
            )
        }
    }

    private fun DrawScope.drawNight(at: Offset, colours: AgeColours, seconds: Float) {
        for (star in 0 until STARS) {
            drawCircle(
                color = Color.White,
                radius = 0.8f + star % 3 * 0.5f,
                center = at + Offset(x = star * 97 % 900 - 170f, y = star * 53 % 210 - 30f),
                alpha = 0.4f + 0.5f * abs(sin(seconds + star)),
            )
        }
        val planet = at + Offset(x = 140f, y = 92f)
        drawCircle(color = Color(0xFFE8A46A), radius = 28f, center = planet)
        drawOval(
            color = Color(0xFFF6D9A8),
            topLeft = planet + Offset(x = -48f, y = -9f),
            size = Size(width = 96f, height = 18f),
            style = Stroke(width = 4f),
        )
        drawHills(at = at + Offset(x = 40f, y = -30f), colour = colours.far)
        val saucer = at + Offset(x = 400f + sin(seconds * 0.4f) * 50, y = 116f + sin(seconds) * 6)
        drawPath(
            path = shape(
                listOf(
                    saucer,
                    Offset(x = saucer.x + 40, y = GROUND),
                    Offset(x = saucer.x - 40, y = GROUND),
                ),
            ),
            color = Color(0x33D8FFE0),
        )
        drawSprite(sprite = sprites["stars_big"], at = saucer, scale = 0.8f)
    }

    private fun DrawScope.drawHills(at: Offset, colour: Color) =
        translate(left = at.x, top = 0f) {
            drawPath(path = hills.getOrPut(at.y) { hillShape(at.y) }, color = colour)
        }

    private fun hillShape(y: Float) = Path().apply {
        moveTo(x = -320f, y = GROUND)
        for (hill in 0 until 8) {
            val x = -320f + hill * 150
            quadraticTo(
                x1 = x + 75,
                y1 = GROUND + y - 70 - hill * 31 % 40,
                x2 = x + 150,
                y2 = GROUND + y.coerceAtMost(0f) * 0.3f,
            )
        }
        lineTo(x = 880f, y = GROUND + 4)
        lineTo(x = -320f, y = GROUND + 4)
        close()
    }

    private fun DrawScope.drawGround(area: Rect, colours: AgeColours) {
        drawRect(
            color = colours.soil,
            topLeft = Offset(x = area.left, y = GROUND),
            size = Size(width = area.width, height = (area.bottom - GROUND).coerceAtLeast(0f)),
        )
        drawRect(
            color = colours.grass,
            topLeft = Offset(x = area.left, y = GROUND - 6),
            size = Size(width = area.width, height = 20f),
        )
        drawRect(
            color = Color.Black.copy(alpha = 0.12f),
            topLeft = Offset(x = area.left, y = GROUND + 14),
            size = Size(width = area.width, height = 5f),
        )
        for ((name, x, depth, turn) in Buried) {
            drawSprite(
                sprite = sprites[name],
                at = Offset(x = x, y = GROUND + depth),
                turn = turn,
                alpha = 0.85f,
            )
        }
    }

    private data class Tower(val x: Float, val top: Float, val width: Float)

    private data class Find(val name: String, val x: Float, val depth: Float, val turn: Float)

    private companion object {
        val Towers = listOf(
            Tower(x = -60f, top = 190f, width = 30f),
            Tower(x = -30f, top = 230f, width = 90f),
            Tower(x = 4f, top = 160f, width = 26f),
            Tower(x = 60f, top = 204f, width = 34f),
        )
        val Craters = listOf(Offset(x = -14f, y = -10f) to 9f, Offset(x = 16f, y = 14f) to 6f)
        val Tents = listOf(
            90f to Color(0xFFE06A5A),
            210f to Color(0xFF5B8FC8),
            470f to Color(0xFFE0A92E),
        )
        val Buried = listOf(
            Find(name = "buried_bone", x = 34f, depth = 58f, turn = -18f),
            Find(name = "buried_worm", x = 128f, depth = 96f, turn = 0f),
            Find(name = "buried_boot", x = 226f, depth = 62f, turn = 24f),
            Find(name = "buried_skull", x = 338f, depth = 92f, turn = -10f),
            Find(name = "buried_chest", x = 440f, depth = 64f, turn = 6f),
            Find(name = "buried_bone", x = 530f, depth = 100f, turn = 40f),
        )
    }
}

private fun shape(corners: List<Offset>): Path = Path().apply {
    corners.forEachIndexed { index, corner ->
        if (index == 0) moveTo(x = corner.x, y = corner.y) else lineTo(x = corner.x, y = corner.y)
    }
    close()
}
