package com.eyther.lumbridge.games.buttonbox.presentation.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.eyther.lumbridge.games.buttonbox.presentation.board.PIXEL
import com.eyther.lumbridge.games.buttonbox.presentation.board.sprite
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawPixelTiles
import com.eyther.lumbridge.games.common.presentation.sprites.drawPixels

/** Aunt Odile's sewing box, open, with everything spilling out of it. */
internal fun DrawScope.drawSewingBox(area: Rect, sprites: PixelSheet) {
    drawPixelTiles(
        sheet = sprites,
        sprite = sprites["cover_side"],
        area = area,
        corner = Offset.Zero,
        scale = PIXEL,
    )
    drawPixels(sheet = sprites, sprite = sprites["cover"], at = Offset.Zero, scale = PIXEL)
}
