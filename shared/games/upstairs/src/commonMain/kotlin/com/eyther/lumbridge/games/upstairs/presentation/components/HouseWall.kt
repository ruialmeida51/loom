package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawPixels
import com.eyther.lumbridge.games.upstairs.presentation.board.WallBottom
import com.eyther.lumbridge.games.upstairs.presentation.board.WallTop

private const val DOT = 2f
private const val SHADE = 0.62f
private val WallShade = Brush.verticalGradient(
    colors = listOf(Color.Transparent, WallBottom.copy(alpha = SHADE)),
)

/** The wall behind every page but the played one: papered, and darker the further down it goes. */
@Composable
internal fun Modifier.houseWall(sprites: PixelSheet): Modifier = background(WallTop).drawBehind {
    val sprite = sprites["wall"]
    val dot = DOT * density
    val across = sprite.size.width * dot
    val down = sprite.size.height * dot
    clipRect {
        for (row in 0..(size.height / down).toInt()) {
            for (column in 0..(size.width / across).toInt()) {
                drawPixels(
                    sheet = sprites,
                    sprite = sprite,
                    at = Offset(x = column * across, y = row * down),
                    scale = dot,
                )
            }
        }
    }
    drawRect(WallShade)
}
