package com.eyther.lumbridge.games.sockmatch.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.eyther.lumbridge.games.common.presentation.board.BoardPicture
import com.eyther.lumbridge.games.common.presentation.board.PlayArea
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawSprite
import com.eyther.lumbridge.games.sockmatch.domain.model.SockKindDomain
import com.eyther.lumbridge.games.sockmatch.presentation.board.drawCat
import com.eyther.lumbridge.games.sockmatch.presentation.board.drawSock
import com.eyther.lumbridge.games.sockmatch.presentation.theme.RopeColour
import com.eyther.lumbridge.games.sockmatch.presentation.theme.WallBottom
import com.eyther.lumbridge.games.sockmatch.presentation.theme.WallTop
import kotlin.math.sin

private val PictureArea = PlayArea(top = 0f, bottom = 180f)
private const val HALF_TURN = 57.29578f
private val Hanging = listOf(
    SockKindDomain.GHOSTS,
    SockKindDomain.ALIENS,
    SockKindDomain.DUCKS,
    SockKindDomain.PUMPKINS,
    SockKindDomain.CATS,
)

/** Five socks on a line and the cat below, at night. */
@Composable
internal fun LaunderettePicture(sprites: SpriteSheet?, modifier: Modifier = Modifier) {
    BoardPicture(modifier = modifier, playArea = PictureArea) { area ->
        drawRect(
            brush = Brush.verticalGradient(listOf(WallTop, WallBottom)),
            topLeft = area.topLeft,
            size = area.size,
        )
        if (sprites != null) drawWashing(sprites = sprites, area = area)
    }
}

private fun DrawScope.drawWashing(sprites: SpriteSheet, area: Rect) {
    val rope = Path().apply {
        moveTo(area.left, 34f)
        lineTo(-4f, 34f)
        quadraticTo(195f, 58f, 394f, 34f)
        lineTo(area.right, 34f)
    }
    drawPath(path = rope, color = RopeColour, style = Stroke(width = 3f))
    Hanging.forEachIndexed { index, kind ->
        val x = 55f + index * 70
        val sag = sin((index + 0.6f) * 0.6f) * 9
        drawSprite(sprite = sprites["peg"], at = Offset(x = x - 5, y = 40 + sag))
        drawSock(
            sprites = sprites,
            kind = kind,
            at = Offset(x = x, y = 74 + sag),
            scale = 1.15f,
            turn = 0.05f * HALF_TURN * if (index % 2 == 0) -1 else 1,
        )
    }
    drawCat(sprites = sprites, at = Offset(x = 215f, y = 152f), seconds = 0f, awake = false)
}
