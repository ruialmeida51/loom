package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import com.eyther.lumbridge.games.common.presentation.board.BoardPicture
import com.eyther.lumbridge.games.common.presentation.board.PlayArea
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.upstairs.domain.model.CardDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HeroDomain
import com.eyther.lumbridge.games.upstairs.domain.model.RankDomain
import com.eyther.lumbridge.games.upstairs.presentation.board.Gold
import com.eyther.lumbridge.games.upstairs.presentation.board.Paper
import com.eyther.lumbridge.games.upstairs.presentation.board.WallMiddle
import com.eyther.lumbridge.games.upstairs.presentation.board.WallTop
import com.eyther.lumbridge.games.upstairs.presentation.board.drawCard
import com.eyther.lumbridge.games.upstairs.presentation.board.drawPicture
import com.eyther.lumbridge.games.upstairs.presentation.board.picture

private val StairsArea = PlayArea(top = 0f, bottom = 170f)
private const val STEPS = 10

/** The hero at the bottom of the stairs, and something waiting further up. */
@Composable
internal fun StaircasePicture(
    hero: HeroDomain,
    sprites: SpriteSheet?,
    modifier: Modifier = Modifier,
) = BoardPicture(modifier = modifier, playArea = StairsArea) { area ->
    drawRect(
        brush = Brush.verticalGradient(listOf(WallTop, WallMiddle)),
        topLeft = area.topLeft,
        size = area.size,
    )
    drawSteps(area)
    drawWatcher(Offset(x = 352f, y = 22f))
    if (sprites != null) {
        drawPicture(
            sprites = sprites,
            picture = hero.picture,
            at = Offset(x = 78f, y = 116f),
            scale = 1.6f,
        )
        drawThrownCards(sprites)
    }
}

private fun DrawScope.drawSteps(area: Rect) {
    for (step in 0 until STEPS) {
        val corner = Offset(x = 128f + step * 27, y = 152f - step * 14)
        val size = Size(width = area.right - corner.x, height = area.bottom - corner.y)
        drawRect(
            color = if (step % 2 == 0) Color(0xFF3A2220) else Color(0xFF4A2A25),
            topLeft = corner,
            size = size,
        )
        drawRect(
            color = Paper.copy(alpha = 0.16f),
            topLeft = corner,
            size = size.copy(height = 3f),
        )
    }
}

private fun DrawScope.drawWatcher(at: Offset) {
    drawOval(
        color = Color(0xB3040A0C),
        topLeft = at - Offset(x = 30f, y = 44f),
        size = Size(width = 60f, height = 76f),
    )
    for (side in listOf(-9f, 9f)) {
        drawOval(
            color = Gold,
            topLeft = at + Offset(x = side - 5, y = -9f),
            size = Size(width = 10f, height = 14f),
        )
    }
}

// A good hand on its way up.
private fun DrawScope.drawThrownCards(sprites: SpriteSheet) {
    HeroDomain.entries.forEachIndexed { index, suit ->
        withTransform(
            transformBlock = {
                translate(left = 132f + index * 40, top = 62f - index * 9)
                rotate(degrees = -14f + index * 10, pivot = Offset.Zero)
                scale(scale = 0.62f, pivot = Offset.Zero)
            },
        ) {
            drawCard(
                card = CardDomain(id = index, rank = RankDomain.SEVEN, suit = suit),
                sprites = sprites,
            )
        }
    }
}
