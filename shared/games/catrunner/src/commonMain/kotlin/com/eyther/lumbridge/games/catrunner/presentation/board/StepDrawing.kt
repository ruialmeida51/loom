package com.eyther.lumbridge.games.catrunner.presentation.board

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp
import com.eyther.lumbridge.games.catrunner.domain.model.RoofDomain
import com.eyther.lumbridge.games.catrunner.presentation.theme.OutlineColour
import com.eyther.lumbridge.games.catrunner.presentation.theme.look
import kotlin.math.abs

private const val STRIPES = 6
private const val CLOTH = 26f
private const val GIVES_FOR = 0.35f
private const val GIVES = 16f
private const val CRATE_TALL = 74f
private const val RIBS = 9
private const val ABOVE_CRATE = 46f
private val Cloth = Color(0xFFFFF3E0)
private val Containers = listOf(Color(0xFFD2543F), Color(0xFF3F86B5), Color(0xFFE0A33A))

/** What there is to land on that is no roof: awnings, and crates on cranes. */
internal class StepDrawing {
    private var gaveAt = -1f

    /** Somebody just landed on an awning. */
    fun give(seconds: Float) {
        gaveAt = seconds
    }

    fun DrawScope.drawAwning(roof: RoofDomain, camera: Camera, area: Rect, seconds: Float) {
        val zoom = camera.zoom
        val corner = camera.spot(x = roof.x, y = roof.y)
        val width = roof.width * zoom
        val isNear = corner.x < camera.catAt + 20 && corner.x + width > camera.catAt - 60 * zoom
        val given = if (isNear) (1 - (seconds - gaveAt) / GIVES_FOR).coerceIn(0f, 1f) else 0f
        val sag = given * GIVES * zoom
        val colours = roof.district.look.colours
        for (x in listOf(corner.x + 4 * zoom, corner.x + width - 8 * zoom)) {
            drawRect(
                color = colours.nearTown,
                topLeft = Offset(x = x, y = corner.y),
                size = Size(width = 5 * zoom, height = (area.bottom - corner.y).coerceAtLeast(0f)),
            )
        }
        val stripe = width / STRIPES
        repeat(STRIPES) { index ->
            // The middle gives way the most.
            val middle = 1 - abs(index - (STRIPES - 1) / 2f) / (STRIPES / 2f)
            val colour = if (index % 2 == 0) colours.trim else Cloth
            val at = corner + Offset(x = index * stripe, y = sag * middle)
            drawRect(
                color = colour,
                topLeft = at,
                size = Size(width = stripe + 0.5f, height = CLOTH * zoom),
            )
            drawCircle(
                color = colour,
                radius = stripe / 2,
                center = at + Offset(x = stripe / 2, y = CLOTH * zoom),
            )
            drawRect(
                color = Color.White,
                topLeft = at,
                size = Size(width = stripe + 0.5f, height = 4 * zoom),
                alpha = 0.7f,
            )
        }
    }

    fun DrawScope.drawCrate(roof: RoofDomain, camera: Camera, area: Rect, seconds: Float) {
        val zoom = camera.zoom
        val corner = camera.spot(x = roof.x, y = roof.heightAt(seconds))
        val size = Size(width = roof.width * zoom, height = CRATE_TALL * zoom)
        val colour = Containers[roof.seed % Containers.size]
        val hook = corner + Offset(x = size.width / 2, y = -ABOVE_CRATE * zoom)
        drawLine(
            color = OutlineColour,
            start = Offset(x = hook.x, y = area.top),
            end = hook,
            strokeWidth = 3 * zoom,
        )
        for (end in listOf(corner, corner + Offset(x = size.width, y = 0f))) {
            drawLine(color = OutlineColour, start = hook, end = end, strokeWidth = 2 * zoom)
        }
        drawCircle(color = Color(0xFFFFC94A), radius = 5 * zoom, center = hook)
        drawRoundRect(
            color = OutlineColour,
            topLeft = corner - Offset(x = 2 * zoom, y = 0f),
            size = Size(width = size.width + 4 * zoom, height = size.height + 3 * zoom),
            cornerRadius = CornerRadius(5 * zoom),
        )
        drawRoundRect(
            color = colour,
            topLeft = corner,
            size = size,
            cornerRadius = CornerRadius(4 * zoom),
        )
        val rib = size.width / RIBS
        repeat(RIBS) { index ->
            drawRect(
                color = lerp(colour, OutlineColour, 0.28f),
                topLeft = corner + Offset(x = rib * (index + 0.35f), y = 12 * zoom),
                size = Size(width = rib * 0.3f, height = size.height - 22 * zoom),
            )
        }
        drawRect(
            color = lerp(colour, Color.White, 0.55f),
            topLeft = corner,
            size = Size(width = size.width, height = 6 * zoom),
        )
    }
}
