package com.eyther.lumbridge.games.buttonbox.presentation.board

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxCellDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxThemeDomain
import com.eyther.lumbridge.games.buttonbox.domain.play.BoxBoard
import com.eyther.lumbridge.games.buttonbox.presentation.components.drawPatch
import com.eyther.lumbridge.games.common.presentation.board.StillPicture
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawSprite
import kotlin.math.ceil
import kotlin.math.floor
import kotlinx.coroutines.flow.first

private val Stud = Color(0xFFE7C070)
private val Wood = Color(0xFFB9773F)
private val WoodEdge = Color(0xFF2A1B2E)
private val Shelf = Color(0xFF8E5A2E)
private val Tray = Color(0xFFF7EBD8)
private val TrayDark = Color(0xFFF0DFC5)
private const val DIAMOND = 56f
private const val FRAME = 9f
private const val SHELF_BELOW = 66f

private val BoxThemeDomain.lining: Color
    get() = when (this) {
        BoxThemeDomain.SEWING -> Color(0xFF5C4B70)
        BoxThemeDomain.BOO -> Color(0xFF33304F)
        BoxThemeDomain.ZOO -> Color(0xFF3F7A66)
        BoxThemeDomain.ARCADE -> Color(0xFF23395D)
        BoxThemeDomain.UNEXPLAINED -> Color(0xFF2F4A45)
    }

/** The open box: its lining, the drawer with a place for each button, and a shelf below. */
internal class BoxDrawing(private val sprites: SpriteSheet) {
    private val picture = StillPicture()
    private var shown: BoxBoard? = null
    private var patches = emptySet<BoxCellDomain>()

    fun DrawScope.drawBox(area: Rect, board: BoxBoard, theme: BoxThemeDomain) {
        // Buttons move all the time, and the box only changes when a patch comes off.
        if (board !== shown) {
            shown = board
            patches = board.shape.cells.filter { board.patch(it) > 0 }.toSet()
        }
        val look = Triple(theme, board.shape, patches)
        with(picture) {
            draw(area = area, key = look) {
                paintBox(
                    area = area,
                    cells = board.shape.cells,
                    patches = patches,
                    theme = theme,
                )
            }
        }
    }

    private fun DrawScope.paintBox(
        area: Rect,
        cells: Collection<BoxCellDomain>,
        patches: Set<BoxCellDomain>,
        theme: BoxThemeDomain,
    ) {
        drawLining(area = area, theme = theme)
        drawShelf(area)
        drawRoundRect(
            color = Wood,
            topLeft = Offset(x = BoxPlaces.LEFT - FRAME, y = -FRAME),
            size = Size(
                width = BoxPlaces.TILE * BoxBoard.COLUMNS + FRAME * 2,
                height = BoxPlaces.BOTTOM + FRAME * 2,
            ),
            cornerRadius = CornerRadius(16f),
        )
        drawRoundRect(
            color = WoodEdge,
            topLeft = Offset(x = BoxPlaces.LEFT - FRAME, y = -FRAME),
            size = Size(
                width = BoxPlaces.TILE * BoxBoard.COLUMNS + FRAME * 2,
                height = BoxPlaces.BOTTOM + FRAME * 2,
            ),
            cornerRadius = CornerRadius(16f),
            style = Stroke(width = 2.4f),
        )
        for (cell in cells) drawPlace(cell = cell, patched = cell in patches)
    }

    private fun DrawScope.drawPlace(cell: BoxCellDomain, patched: Boolean) {
        val corner = Offset(
            x = BoxPlaces.LEFT + cell.column * BoxPlaces.TILE,
            y = cell.row * BoxPlaces.TILE,
        )
        drawRect(
            color = if ((cell.column + cell.row) % 2 == 0) Tray else TrayDark,
            topLeft = corner,
            size = Size(width = BoxPlaces.TILE, height = BoxPlaces.TILE),
        )
        if (patched) drawPatch(BoxPlaces.middle(cell))
    }

    private fun DrawScope.drawLining(area: Rect, theme: BoxThemeDomain) {
        drawRect(color = theme.lining, topLeft = area.topLeft, size = area.size)
        val first = floor((area.left - area.height) / DIAMOND).toInt()
        val last = ceil((area.right + area.height) / DIAMOND).toInt()
        for (line in first..last) {
            for (slant in listOf(-1, 1)) {
                val top = line * DIAMOND
                drawLine(
                    color = Color.White,
                    alpha = 0.09f,
                    start = Offset(x = top + slant * area.top, y = area.top),
                    end = Offset(x = top + slant * area.bottom, y = area.bottom),
                    strokeWidth = 2.5f,
                )
            }
        }
        for (column in floor(area.left / DIAMOND).toInt()..ceil(area.right / DIAMOND).toInt()) {
            for (row in floor(area.top / DIAMOND).toInt()..ceil(area.bottom / DIAMOND).toInt()) {
                drawCircle(
                    color = Stud,
                    radius = 2.4f,
                    center = Offset(x = column * DIAMOND, y = row * DIAMOND),
                )
            }
        }
    }

    private fun DrawScope.drawShelf(area: Rect) {
        val top = BoxPlaces.BOTTOM + SHELF_BELOW
        drawRect(
            color = Shelf,
            topLeft = Offset(x = area.left, y = top),
            size = Size(width = area.width, height = area.bottom - top),
        )
        drawRect(
            color = Wood,
            topLeft = Offset(x = area.left, y = top),
            size = Size(width = area.width, height = 12f),
        )
        val things = listOf("spool", "spool_sky", "jar", "cushion", "spool_mustard", "spool_leaf")
        things.forEachIndexed { index, name ->
            drawSprite(
                sprite = sprites[name],
                at = Offset(x = 45f + index * 60, y = top - 21),
                scale = 1.05f,
            )
        }
    }
}
