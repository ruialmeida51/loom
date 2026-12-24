package com.eyther.lumbridge.games.catrunner.presentation.board

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp
import com.eyther.lumbridge.games.catrunner.domain.model.DistrictDomain
import com.eyther.lumbridge.games.catrunner.domain.model.RoofDomain
import com.eyther.lumbridge.games.catrunner.domain.model.RoofKindDomain
import com.eyther.lumbridge.games.catrunner.presentation.theme.IceColour
import com.eyther.lumbridge.games.catrunner.presentation.theme.look
import com.eyther.lumbridge.games.catrunner.presentation.theme.windows
import com.eyther.lumbridge.games.common.domain.chance.Dice
import com.eyther.lumbridge.games.common.presentation.effects.BoardLetters
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import kotlin.math.abs
import kotlin.math.sin

private const val WINDOW_APART = 92f
private const val FLOOR_APART = 104f
private const val WAKES = 1.6f
private const val WAKES_NEAR = 120f
private const val FRINGE_APART = 22f
private val Ivy = Color(0xFF4FA867)

/**
 * The roofs the cat runs on, what stands on them and what hangs under them.
 *
 * @param signs what is written on the houses of each district.
 */
internal class RoofDrawing(
    sprites: SpriteSheet,
    private val letters: BoardLetters,
    private val signs: () -> Map<DistrictDomain, List<String>>,
) {
    private val steps = StepDrawing()
    private val obstacles = ObstacleDrawing(sprites)
    private val icicle = Path()
    private var wokenRoof: RoofDomain? = null
    private var wokenAt = 0f

    /** Something was smashed on [roof], and somebody comes to the window. */
    fun wake(roof: RoofDomain?, seconds: Float) {
        wokenRoof = roof
        wokenAt = seconds
    }

    /** Somebody just landed on an awning. */
    fun give(seconds: Float) = steps.give(seconds)

    fun DrawScope.draw(
        roof: RoofDomain,
        camera: Camera,
        area: Rect,
        seconds: Float,
    ) {
        val left = camera.across(roof.x)
        if (left > area.right + 60 || left + roof.width * camera.zoom < area.left - 60) return
        when (roof.kind) {
            RoofKindDomain.AWNING -> with(steps) { drawAwning(roof, camera, area, seconds) }
            RoofKindDomain.CRATE -> with(steps) { drawCrate(roof, camera, area, seconds) }
            RoofKindDomain.ROOF, RoofKindDomain.ICE ->
                drawHouse(roof = roof, camera = camera, area = area, seconds = seconds)
        }
    }

    private fun DrawScope.drawHouse(
        roof: RoofDomain,
        camera: Camera,
        area: Rect,
        seconds: Float,
    ) {
        val corner = camera.spot(x = roof.x, y = roof.y)
        val zoom = camera.zoom
        val width = roof.width * zoom
        val colours = roof.district.look.colours
        drawRect(
            color = colours.roof,
            topLeft = corner,
            size = Size(width = width, height = (area.bottom - corner.y).coerceAtLeast(0f)),
        )
        drawRect(
            color = colours.trim,
            topLeft = corner - Offset(x = 5 * zoom, y = 0f),
            size = Size(width = width + 10 * zoom, height = 6 * zoom),
        )
        drawRect(
            color = lerp(colours.roof, colours.trim, 0.25f),
            topLeft = corner + Offset(x = -2 * zoom, y = 6 * zoom),
            size = Size(width = width + 4 * zoom, height = 7 * zoom),
        )
        when {
            roof.kind == RoofKindDomain.ICE -> drawIce(corner, width, zoom, area)
            roof.district == DistrictDomain.SNOW ->
                drawFringe(corner, width, zoom, area, Color.White)
            roof.district == DistrictDomain.GARDENS ->
                drawFringe(corner, width, zoom, area, Ivy)
        }
        drawWindows(roof = roof, camera = camera, area = area, seconds = seconds)
        for (obstacle in roof.obstacles) {
            with(obstacles) { draw(obstacle, roof, camera, seconds) }
        }
    }

    // Snow that has slid over the edge, or something green that grows there.
    private fun DrawScope.drawFringe(
        corner: Offset,
        width: Float,
        zoom: Float,
        area: Rect,
        colour: Color,
    ) {
        val apart = FRINGE_APART * zoom
        val first = ((area.left - corner.x) / apart).toInt().coerceAtLeast(0)
        val last = minOf((width / apart).toInt(), ((area.right - corner.x) / apart).toInt() + 1)
        for (index in first..last) {
            drawCircle(
                color = colour,
                radius = (9 + index * 7 % 5) * zoom,
                center = corner + Offset(x = index * apart, y = 5 * zoom),
            )
        }
    }

    // Blue, with a shine on it and icicles below.
    private fun DrawScope.drawIce(corner: Offset, width: Float, zoom: Float, area: Rect) {
        drawRect(
            color = IceColour,
            topLeft = corner - Offset(x = 5 * zoom, y = 0f),
            size = Size(width = width + 10 * zoom, height = 15 * zoom),
        )
        val apart = FRINGE_APART * zoom
        val first = ((area.left - corner.x) / apart).toInt().coerceAtLeast(0)
        val last = minOf((width / apart).toInt(), ((area.right - corner.x) / apart).toInt() + 1)
        for (index in first..last) {
            val x = corner.x + index * apart
            icicle.rewind()
            icicle.moveTo(x - 5 * zoom, corner.y + 14 * zoom)
            icicle.lineTo(x, corner.y + (24 + index * 11 % 17) * zoom)
            icicle.lineTo(x + 5 * zoom, corner.y + 14 * zoom)
            icicle.close()
            drawPath(path = icicle, color = IceColour)
            if (index % 2 == 0) continue
            drawLine(
                color = Color.White,
                start = Offset(x = x, y = corner.y + 10 * zoom),
                end = Offset(x = x + 16 * zoom, y = corner.y + 4 * zoom),
                strokeWidth = 2.6f * zoom,
            )
        }
    }

    private fun DrawScope.drawWindows(
        roof: RoofDomain,
        camera: Camera,
        area: Rect,
        seconds: Float,
    ) {
        val dice = Dice(roof.seed)
        val zoom = camera.zoom
        val colours = roof.district.look.colours
        val own = roof.district.windows
        val dark = lerp(colours.roof, colours.trim, 0.14f)
        val top = camera.down(roof.y) + 42 * zoom
        val woken = roof === wokenRoof && seconds - wokenAt < WAKES
        val floors = ((area.bottom - top) / (FLOOR_APART * zoom)).toInt() + 1
        repeat((roof.width / WINDOW_APART).toInt()) { column ->
            val x = camera.across(roof.x + 34 + column * WINDOW_APART)
            val isShown = x > area.left - 50 && x < area.right + 10
            repeat(floors) { floor ->
                val lit = dice.chance(if (floor == 0) 0.3f else 0.22f)
                val colour = if (own.isEmpty()) colours.window else dice.pick(own)
                // The dice are rolled all the same, or the windows would change on the way.
                if (!isShown) return@repeat
                val awake = woken && floor == 0 && abs(x - camera.catAt) < WAKES_NEAR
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
        drawSign(roof = roof, dice = dice, camera = camera)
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
            color = roof.district.look.colours.trim,
            topLeft = at - Offset(x = width / 2, y = 13 * zoom),
            size = Size(width = width, height = 26 * zoom),
            cornerRadius = CornerRadius(5f),
        )
        with(letters) {
            write(text = text, at = at, size = 15 * zoom, colour = roof.district.look.colours.roof)
        }
    }
}
