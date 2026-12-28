package com.eyther.lumbridge.games.buttonbox.presentation.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxCellDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxThemeDomain
import com.eyther.lumbridge.games.buttonbox.domain.play.BoxBoard
import com.eyther.lumbridge.games.common.presentation.board.StillPicture
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawPixelTiles
import com.eyther.lumbridge.games.common.presentation.sprites.drawPixels

private const val FRAME = 7 * PIXEL
private const val SHELF_BELOW = 66f

/** The open box: its lining, the drawer with a place for each button, and a shelf below. */
internal class BoxDrawing(private val sprites: PixelSheet) {
    private val picture = StillPicture()
    private var shown: BoxBoard? = null
    private var patches = emptyMap<BoxCellDomain, Int>()

    fun DrawScope.drawBox(area: Rect, board: BoxBoard, theme: BoxThemeDomain) {
        // Buttons move all the time, and the box only changes when a patch comes off.
        if (board !== shown) {
            shown = board
            patches = board.shape.cells.associateWith(board::patch)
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
        patches: Map<BoxCellDomain, Int>,
        theme: BoxThemeDomain,
    ) {
        drawPixelTiles(
            sheet = sprites,
            sprite = sprites[theme.lining],
            area = area,
            corner = Offset(x = BoxPlaces.LEFT, y = 0f),
            scale = PIXEL,
        )
        drawShelf(area)
        put(name = "frame", at = Offset(x = BoxPlaces.LEFT - FRAME, y = -FRAME))
        for (cell in cells) {
            val corner = Offset(
                x = BoxPlaces.LEFT + cell.column * BoxPlaces.TILE,
                y = cell.row * BoxPlaces.TILE,
            )
            put(name = "place_${(cell.column + cell.row) % 2}", at = corner)
            when (patches[cell]) {
                1 -> put(name = PATCH, at = BoxPlaces.middle(cell))
                2 -> put(name = DOUBLE_PATCH, at = BoxPlaces.middle(cell))
            }
        }
    }

    private fun DrawScope.drawShelf(area: Rect) {
        val top = BoxPlaces.BOTTOM + SHELF_BELOW
        drawPixelTiles(
            sheet = sprites,
            sprite = sprites["shelf"],
            area = area.copy(top = top),
            corner = Offset(x = 0f, y = top),
            scale = PIXEL,
        )
        ShelfSprites.forEachIndexed { index, name ->
            put(name = name, at = Offset(x = 45f + index * 60, y = top - 21))
        }
    }

    private fun DrawScope.put(name: String, at: Offset) =
        drawPixels(sheet = sprites, sprite = sprites[name], at = at, scale = PIXEL)
}
