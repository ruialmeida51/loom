package com.eyther.lumbridge.games.buttonbox.presentation.components

import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.eyther.lumbridge.games.buttonbox.presentation.board.sprite
import com.eyther.lumbridge.games.buttonbox.presentation.board.turn
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawSprite

private val Wall = Color(0xFFE9D3DC)
private val Table = Color(0xFFC98A4B)
private val Wood = Color(0xFFB9773F)
private val WoodLight = Color(0xFFD29A5F)
private val Lining = Color(0xFF5C4B70)
private val Ink = Color(0xFF2A1B2E)
private const val LEFT = 95f
private const val WIDTH = 200f

/** Aunt Odile's sewing box, open, with everything spilling out of it. */
internal fun DrawScope.drawSewingBox(area: Rect, sprites: SpriteSheet) {
    drawRect(color = Wall, topLeft = area.topLeft, size = area.size)
    drawRect(
        color = Table,
        topLeft = Offset(x = area.left, y = 150f),
        size = Size(width = area.width, height = area.bottom - 150),
    )
    drawPanel(color = Wood, top = 14f, height = 66f)
    drawPanel(color = Lining, top = 21f, height = 52f, inset = 8f)
    listOf("spool", "spool_sky", "spool_mustard").forEachIndexed { index, name ->
        drawSprite(
            sprite = sprites[name],
            at = Offset(x = LEFT + 50 + index * 50, y = 57f),
            scale = 1.1f,
        )
    }
    listOf("button_plum", "scissors", "cushion", "button_cream", "thimble")
        .forEachIndexed { index, name ->
            drawSprite(
                sprite = sprites[name],
                at = Offset(x = LEFT + 24 + index * 38, y = 86f - index % 2 * 5),
                scale = 1.05f,
            )
        }
    drawPanel(color = WoodLight, top = 98f, height = 36f)
    drawPanel(color = Wood, top = 132f, height = 40f)
    for (top in listOf(116f, 152f)) {
        drawSprite(
            sprite = sprites["button_coral"],
            at = Offset(x = LEFT + WIDTH / 2, y = top),
            scale = 0.55f,
        )
    }
    val loose = listOf(
        "boo_cream" to Offset(x = 52f, y = 172f),
        "button_mustard" to Offset(x = 18f, y = 158f),
        "zoo_coral" to Offset(x = 332f, y = 164f),
        "odd_leaf" to Offset(x = 368f, y = 178f),
    )
    for ((name, at) in loose) drawSprite(sprite = sprites[name], at = at, scale = 0.9f)
    drawSprite(sprite = sprites["moth"], at = Offset(x = 338f, y = 52f), scale = 1.5f, turn = 15f)
}

private fun DrawScope.drawPanel(color: Color, top: Float, height: Float, inset: Float = 0f) {
    val corner = Offset(x = LEFT + inset, y = top)
    val size = Size(width = WIDTH - inset * 2, height = height)
    drawRoundRect(color = color, topLeft = corner, size = size, cornerRadius = CornerRadius(8f))
    drawRoundRect(
        color = Ink,
        topLeft = corner,
        size = size,
        cornerRadius = CornerRadius(8f),
        style = Stroke(width = 2.4f),
    )
}
