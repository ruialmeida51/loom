package com.eyther.lumbridge.games.sockmatch.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.eyther.lumbridge.games.common.presentation.board.BoardPicture
import com.eyther.lumbridge.games.common.presentation.board.PlayArea
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawPixels
import com.eyther.lumbridge.games.sockmatch.domain.model.SockKindDomain
import com.eyther.lumbridge.games.sockmatch.presentation.board.PIXEL
import com.eyther.lumbridge.games.sockmatch.presentation.board.drawCat
import com.eyther.lumbridge.games.sockmatch.presentation.board.drawCounter
import com.eyther.lumbridge.games.sockmatch.presentation.board.drawRope
import com.eyther.lumbridge.games.sockmatch.presentation.board.drawSock
import com.eyther.lumbridge.games.sockmatch.presentation.board.drawWall
import com.eyther.lumbridge.games.sockmatch.presentation.board.sprite
import kotlin.math.sin

private val PictureArea = PlayArea(top = 0f, bottom = 180f)
private const val WALL_TOP = -220f
private const val COUNTER_TOP = 160f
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
internal fun LaunderettePicture(sprites: PixelSheet?, modifier: Modifier = Modifier) {
    BoardPicture(modifier = modifier, playArea = PictureArea) { area ->
        if (sprites != null) drawWashing(sprites = sprites, area = area)
    }
}

private fun DrawScope.drawWashing(sprites: PixelSheet, area: Rect) {
    drawWall(sprites = sprites, area = area, top = WALL_TOP)
    drawCounter(sprites = sprites, area = area, top = COUNTER_TOP)
    drawRope(sprites = sprites, area = area, top = 24f)
    Hanging.forEachIndexed { index, kind ->
        val x = 55f + index * 70
        val sag = sin((index + 0.6f) * 0.6f) * 9
        drawPixels(
            sheet = sprites,
            sprite = sprites["peg"],
            at = Offset(x = x - 5, y = 30 + sag),
            scale = PIXEL,
        )
        drawSock(
            sprites = sprites,
            kind = kind,
            at = Offset(x = x, y = 62 + sag),
            scale = PIXEL,
            turn = 0.05f * HALF_TURN * if (index % 2 == 0) -1 else 1,
        )
    }
    drawCat(sprites = sprites, at = Offset(x = 215f, y = 134f), seconds = 0f, awake = false)
}
