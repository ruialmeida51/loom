package com.eyther.lumbridge.games.tidyup.presentation.board

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.eyther.lumbridge.games.common.presentation.board.StillPicture
import com.eyther.lumbridge.games.tidyup.presentation.theme.InkColour
import com.eyther.lumbridge.games.tidyup.presentation.theme.RoomColours

private const val LEFT = 27f
private const val INSIDE_WIDTH = 336f
private const val FLOOR_LINE = 768f
private const val MOTIF_APART = 50f

/** The empty cupboard, and the wall it stands against. */
internal class CaseDrawing(
    private val colours: RoomColours,
    private val places: ShelfPlaces,
    private val shelves: Int,
) {
    private val picture = StillPicture()

    fun DrawScope.draw(area: Rect) = with(picture) {
        draw(area = area, key = null) { paint(area) }
    }

    /** Draws it afresh, for a cupboard that is on its way in. */
    fun DrawScope.paint(area: Rect) {
        drawRect(color = colours.wall, topLeft = area.topLeft, size = area.size)
        drawPath(path = wallpaper(area), color = colours.pattern)
        drawRect(
            color = colours.inside,
            topLeft = Offset(x = area.left, y = FLOOR_LINE),
            size = Size(width = area.width, height = area.bottom - FLOOR_LINE),
        )
        for (leg in listOf(30f, 336f)) {
            drawWood(colours.wood, Rect(left = leg, top = 744f, right = leg + 24, bottom = 778f))
        }
        drawWood(colours.edge, Rect(left = 10f, top = 66f, right = 380f, bottom = 86f))
        drawWood(colours.wood, Rect(left = 16f, top = 76f, right = 374f, bottom = 752f))
        drawWood(
            colour = colours.inside,
            box = Rect(
                left = LEFT,
                top = 88f,
                right = LEFT + INSIDE_WIDTH,
                bottom = 88 + places.apart * shelves,
            ),
            corner = 0f,
        )
        repeat(shelves) { shelf -> drawShelf(shelf) }
    }

    /** Both doors, from 0 for open to 1 for shut. */
    fun DrawScope.drawDoors(shut: Float) {
        val width = INSIDE_WIDTH / 2 * shut * shut
        for (right in listOf(false, true)) {
            val left = if (right) LEFT + INSIDE_WIDTH - width else LEFT
            val door = Rect(left = left, top = 88f, right = left + width, bottom = 728f)
            drawWood(colour = colours.wood, box = door, corner = 0f)
            if (width < 50) continue
            drawWood(colour = colours.edge, box = door.deflate(14 * shut), corner = 0f)
            drawWood(colour = colours.wood, box = door.deflate(24 * shut), corner = 0f)
            val knob = Offset(x = if (right) left + 8 else left + width - 8, y = 410f)
            drawCircle(color = InkColour, radius = 7f, center = knob)
            drawCircle(color = Color(0xFFE8C15A), radius = 5.5f, center = knob)
        }
    }

    private fun DrawScope.drawShelf(shelf: Int) {
        val floor = places.floor(shelf)
        drawRect(
            color = Color.Black,
            topLeft = Offset(x = LEFT + 1, y = floor - places.apart + 13),
            size = Size(width = INSIDE_WIDTH - 2, height = 14f),
            alpha = 0.26f,
        )
        drawWood(
            colour = colours.edge,
            box = Rect(left = 26f, top = floor, right = 364f, bottom = floor + 11),
            corner = 0f,
        )
        drawRect(
            color = Color.White,
            topLeft = Offset(x = LEFT, y = floor + 1),
            size = Size(width = INSIDE_WIDTH, height = 2.5f),
            alpha = 0.18f,
        )
    }

    private fun DrawScope.drawWood(colour: Color, box: Rect, corner: Float = 8f) {
        drawRoundRect(
            color = colour,
            topLeft = box.topLeft,
            size = box.size,
            cornerRadius = CornerRadius(corner),
        )
        drawRoundRect(
            color = InkColour,
            topLeft = box.topLeft,
            size = box.size,
            cornerRadius = CornerRadius(corner),
            style = Stroke(width = 2.4f),
        )
    }

    private fun wallpaper(area: Rect) = Path().apply {
        val rows = (area.top / MOTIF_APART).toInt() - 1..(area.bottom / MOTIF_APART).toInt() + 1
        val columns = (area.left / MOTIF_APART).toInt() - 1..(area.right / MOTIF_APART).toInt() + 1
        for (row in rows) for (column in columns) {
            val at = Offset(
                x = (column + row.mod(2) / 2f) * MOTIF_APART,
                y = row * MOTIF_APART,
            )
            addOval(leaf(at + Offset(x = 0f, y = -7f), width = 5f, height = 9f))
            addOval(leaf(at + Offset(x = -8f, y = 3f), width = 6f, height = 5f))
            addOval(leaf(at + Offset(x = 8f, y = 3f), width = 6f, height = 5f))
        }
    }

    private fun leaf(at: Offset, width: Float, height: Float) = Rect(
        left = at.x - width,
        top = at.y - height,
        right = at.x + width,
        bottom = at.y + height,
    )
}
