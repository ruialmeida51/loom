package com.eyther.lumbridge.games.catrunner.presentation.board

import androidx.compose.runtime.getValue
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp
import com.eyther.lumbridge.games.catrunner.domain.model.DistrictDomain
import com.eyther.lumbridge.games.catrunner.domain.model.ObstacleDomain
import com.eyther.lumbridge.games.catrunner.domain.model.ObstacleKindDomain
import com.eyther.lumbridge.games.catrunner.domain.model.RoofDomain
import com.eyther.lumbridge.games.catrunner.presentation.theme.Light
import com.eyther.lumbridge.games.catrunner.presentation.theme.trim
import com.eyther.lumbridge.games.catrunner.presentation.theme.windows
import com.eyther.lumbridge.games.common.domain.chance.Dice
import com.eyther.lumbridge.games.common.presentation.effects.BoardLetters
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawSprite
import kotlin.math.abs
import kotlin.math.sin

private const val WINDOW_APART = 92f
private const val FLOOR_APART = 104f
private const val WAKES = 1.6f
private const val WAKES_NEAR = 120f
private const val SMOKE = 3

/**
 * The roofs the cat runs on, what stands on them and what hangs under them.
 *
 * @param signs what is written on the houses of each district.
 */
internal class RoofDrawing(
    private val sprites: SpriteSheet,
    private val letters: BoardLetters,
    private val signs: () -> Map<DistrictDomain, List<String>>,
) {
    private var wokenRoof: RoofDomain? = null
    private var wokenAt = 0f

    /** Something was smashed on [roof], and somebody comes to the window. */
    fun wake(roof: RoofDomain?, seconds: Float) {
        wokenRoof = roof
        wokenAt = seconds
    }

    fun DrawScope.draw(
        roof: RoofDomain,
        camera: Camera,
        area: Rect,
        light: Light,
        seconds: Float,
    ) {
        val corner = camera.spot(x = roof.x, y = roof.y)
        val zoom = camera.zoom
        val width = roof.width * zoom
        if (corner.x > area.right + 60 || corner.x + width < area.left - 60) return
        val colours = light.colours
        val trim = roof.district.trim ?: colours.trim
        drawRect(
            color = colours.roof,
            topLeft = corner,
            size = Size(width = width, height = (area.bottom - corner.y).coerceAtLeast(0f)),
        )
        drawRect(
            color = trim,
            topLeft = corner - Offset(x = 5 * zoom, y = 0f),
            size = Size(width = width + 10 * zoom, height = 6 * zoom),
        )
        drawRect(
            color = lerp(colours.roof, trim, 0.25f),
            topLeft = corner + Offset(x = -2 * zoom, y = 6 * zoom),
            size = Size(width = width + 4 * zoom, height = 7 * zoom),
        )
        drawWindows(roof = roof, camera = camera, area = area, light = light, seconds = seconds)
        for (obstacle in roof.obstacles) {
            drawObstacle(obstacle = obstacle, roof = roof, camera = camera, seconds = seconds)
        }
    }

    private fun DrawScope.drawWindows(
        roof: RoofDomain,
        camera: Camera,
        area: Rect,
        light: Light,
        seconds: Float,
    ) {
        val dice = Dice(roof.seed)
        val zoom = camera.zoom
        val colours = light.colours
        val own = roof.district.windows
        val dark = lerp(colours.roof, colours.trim, 0.14f)
        val top = camera.down(roof.y) + 42 * zoom
        val woken = roof === wokenRoof && seconds - wokenAt < WAKES
        val floors = ((area.bottom - top) / (FLOOR_APART * zoom)).toInt() + 1
        repeat((roof.width / WINDOW_APART).toInt()) { column ->
            val x = camera.across(roof.x + 34 + column * WINDOW_APART)
            repeat(floors) { floor ->
                val lit = dice.chance(if (floor == 0) 0.3f else 0.22f)
                val colour = if (own.isEmpty()) colours.window else dice.pick(own)
                val awake = woken && floor == 0 && abs(x - CAT_AT) < WAKES_NEAR
                val corner = Offset(x = x, y = top + floor * FLOOR_APART * zoom)
                drawRect(
                    color = if (lit || awake) colour else dark,
                    topLeft = corner,
                    size = Size(width = 34 * zoom, height = 44 * zoom),
                )
                when {
                    awake -> drawNeighbour(corner, zoom, colours.roof, seconds)
                    lit -> drawLitWindow(roof.district, corner, zoom, colours.roof)
                }
            }
        }
        drawSign(roof = roof, dice = dice, camera = camera, light = light)
    }

    // Not everybody at a haunted window is a neighbour.
    private fun DrawScope.drawLitWindow(
        district: DistrictDomain,
        corner: Offset,
        zoom: Float,
        colour: Color,
    ) {
        if (district == DistrictDomain.HAUNTED) {
            for (x in listOf(12f, 22f)) {
                drawOval(
                    color = colour,
                    topLeft = corner + Offset(x = (x - 2.5f) * zoom, y = 15 * zoom),
                    size = Size(width = 5 * zoom, height = 9 * zoom),
                )
            }
            return
        }
        drawRect(
            color = colour,
            topLeft = corner + Offset(x = 16 * zoom, y = 0f),
            size = Size(width = 2 * zoom, height = 44 * zoom),
        )
    }

    private fun DrawScope.drawNeighbour(
        corner: Offset,
        zoom: Float,
        colour: Color,
        seconds: Float,
    ) {
        drawCircle(
            color = colour,
            radius = 8 * zoom,
            center = corner + Offset(x = 17 * zoom, y = 24 * zoom),
        )
        drawRect(
            color = colour,
            topLeft = corner + Offset(x = 7 * zoom, y = 32 * zoom),
            size = Size(width = 20 * zoom, height = 12 * zoom),
        )
        // A fist, shaken.
        drawRect(
            color = colour,
            topLeft = corner +
                Offset(x = 26 * zoom, y = 10 * zoom + sin(seconds * 22) * 4),
            size = Size(width = 4 * zoom, height = 26 * zoom),
        )
    }

    private fun DrawScope.drawSign(
        roof: RoofDomain,
        dice: Dice,
        camera: Camera,
        light: Light,
    ) {
        if (!dice.chance(0.6f)) return
        val text = dice.pick(signs().getValue(roof.district))
        val zoom = camera.zoom
        val at = Offset(
            x = camera.across(roof.x + roof.width * 0.45f),
            y = camera.down(roof.y) + 117 * zoom,
        )
        val width = text.length * 9 * zoom + 20
        drawRoundRect(
            color = roof.district.trim ?: light.colours.trim,
            topLeft = at - Offset(x = width / 2, y = 13 * zoom),
            size = Size(width = width, height = 26 * zoom),
            cornerRadius = CornerRadius(5f),
        )
        with(letters) {
            write(text = text, at = at, size = 15 * zoom, colour = light.colours.roof)
        }
    }

    private fun DrawScope.drawObstacle(
        obstacle: ObstacleDomain,
        roof: RoofDomain,
        camera: Camera,
        seconds: Float,
    ) {
        val at = camera.spot(x = obstacle.x, y = roof.y)
        val zoom = camera.zoom
        if (obstacle.kind == ObstacleKindDomain.PIGEON) {
            if (obstacle.gone) return
            val nod = sin(seconds * 5 + obstacle.x) * 1.5f
            drawSprite(sprite = sprites["pigeon_body"], at = at, scale = zoom)
            drawSprite(
                sprite = sprites["pigeon_head"],
                at = at + Offset(x = 0f, y = nod * zoom),
                scale = zoom,
            )
            return
        }
        val district = roof.district.name.lowercase()
        drawSprite(
            sprite = sprites["${district}_${obstacle.kind.name.lowercase()}"],
            at = at,
            scale = zoom,
            alpha = if (obstacle.gone) 0.35f else 1f,
        )
        val smokes = roof.district == DistrictDomain.OLD_TOWN &&
            obstacle.kind == ObstacleKindDomain.BLOCK && !obstacle.gone
        if (smokes) drawSmoke(at = at, zoom = zoom, seconds = seconds)
    }

    private fun DrawScope.drawSmoke(at: Offset, zoom: Float, seconds: Float) =
        repeat(SMOKE) { index ->
            val way = (seconds * 0.5f + index / SMOKE.toFloat()) % 1
            drawCircle(
                color = Color.White,
                radius = (6 + way * 9) * zoom,
                center = at + Offset(x = 14 + way * 20, y = -48 - way * 46) * zoom,
                alpha = (1 - way) * 0.35f,
            )
        }
}
