package com.eyther.lumbridge.games.duststorm.presentation.board

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import com.eyther.lumbridge.games.common.domain.chance.Dice
import com.eyther.lumbridge.games.duststorm.domain.night.StormNight
import kotlin.math.floor

private const val PLANK_LONG = 120f
private const val PLANK_WIDE = 36f
private const val RUG_EVERY = 620f
private val RugSize = Size(width = 300f, height = 380f)
private val RugEdge = Size(width = 260f, height = 340f)
private val RugDiamonds = listOf(
    Offset(x = 150f, y = 95f),
    Offset(x = 150f, y = 285f),
    Offset(x = 80f, y = 190f),
    Offset(x = 220f, y = 190f),
)
private val Diamond = Path().apply {
    moveTo(0f, -30f)
    lineTo(25f, 0f)
    lineTo(0f, 30f)
    lineTo(-25f, 0f)
    close()
}

private class RugColours(val wool: Color, val pattern: Color)

private class RoomColours(
    val floor: Color,
    val gap: Color,
    val edge: Color,
    val rugs: List<RugColours>,
)

private val DarkRoom = RoomColours(
    floor = Color(0xFF3A3150),
    gap = Color(0xFF2B2340),
    edge = Color(0xFF1B1430),
    rugs = listOf(
        RugColours(wool = Color(0xFF6B2440), pattern = Color(0xFFA8506A)),
        RugColours(wool = Color(0xFF1F4A55), pattern = Color(0xFF3E7F88)),
        RugColours(wool = Color(0xFF4B2A6B), pattern = Color(0xFF7C54A6)),
    ),
)
private val BrightRoom = RoomColours(
    floor = Color(0xFFE6CFAE),
    gap = Color(0xFFD6B992),
    edge = Color(0xFF2A1B2E),
    rugs = listOf(
        RugColours(wool = Color(0xFFC9705C), pattern = Color(0xFFF0D3B6)),
        RugColours(wool = Color(0xFF6F9C94), pattern = Color(0xFFDCEBE4)),
        RugColours(wool = Color(0xFF8B7DB3), pattern = Color(0xFFE4DDF2)),
    ),
)

/** A living room without walls. The same rug always lies in the same place. */
internal fun DrawScope.drawRoom(night: StormNight, area: Rect, bright: Boolean) {
    val colours = if (bright) BrightRoom else DarkRoom
    val left = night.x - HeroPlace.x
    val top = night.y - HeroPlace.y
    drawRect(color = colours.floor, topLeft = area.topLeft, size = area.size)
    drawPlanks(area = area, left = left, top = top, colour = colours.gap)
    val firstColumn = floor((area.left + left - RugSize.width) / RUG_EVERY).toInt() - 1
    val lastColumn = floor((area.right + left) / RUG_EVERY).toInt()
    val firstRow = floor((area.top + top - RugSize.height) / RUG_EVERY).toInt() - 1
    val lastRow = floor((area.bottom + top) / RUG_EVERY).toInt()
    for (column in firstColumn..lastColumn) {
        for (row in firstRow..lastRow) {
            val chance = Dice(seed = column * 7919 + row).roll()
            val corner = Offset(
                x = column * RUG_EVERY + chance * 260 + 40 - left,
                y = row * RUG_EVERY + chance * 7 % 1 * 200 - 20 - top,
            )
            if (Rect(offset = corner, size = RugSize).overlaps(area)) {
                val rug = colours.rugs[(chance * colours.rugs.size).toInt()]
                drawRug(corner = corner, colours = rug, edge = colours.edge)
            }
        }
    }
}

private fun DrawScope.drawPlanks(area: Rect, left: Float, top: Float, colour: Color) {
    val firstRow = floor((area.top + top) / PLANK_WIDE).toInt()
    val lastRow = floor((area.bottom + top) / PLANK_WIDE).toInt()
    val firstPlank = floor((area.left + left) / PLANK_LONG).toInt()
    val lastPlank = floor((area.right + left) / PLANK_LONG).toInt()
    for (row in firstRow..lastRow) {
        val y = row * PLANK_WIDE - top
        drawLine(
            color = colour,
            start = Offset(x = area.left, y = y),
            end = Offset(x = area.right, y = y),
            strokeWidth = 2f,
        )
        for (plank in firstPlank..lastPlank) {
            val x = plank * PLANK_LONG + row.mod(2) * PLANK_LONG / 2 - left
            drawLine(
                color = colour,
                start = Offset(x = x, y = y),
                end = Offset(x = x, y = y + PLANK_WIDE),
                strokeWidth = 2f,
            )
        }
    }
}

private fun DrawScope.drawRug(corner: Offset, colours: RugColours, edge: Color) =
    translate(left = corner.x, top = corner.y) {
        val round = CornerRadius(26f)
        drawRoundRect(color = colours.wool, size = RugSize, cornerRadius = round)
        drawRoundRect(color = edge, size = RugSize, cornerRadius = round, style = Stroke(3f))
        drawRoundRect(
            color = colours.pattern,
            topLeft = Offset(x = 20f, y = 20f),
            size = RugEdge,
            cornerRadius = CornerRadius(18f),
            style = Stroke(6f),
        )
        for (place in RugDiamonds) {
            translate(left = place.x, top = place.y) {
                drawPath(path = Diamond, color = colours.pattern, style = Stroke(4f))
            }
        }
    }
