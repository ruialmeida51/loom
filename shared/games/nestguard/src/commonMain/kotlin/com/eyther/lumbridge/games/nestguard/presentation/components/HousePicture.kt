package com.eyther.lumbridge.games.nestguard.presentation.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.withTransform
import com.eyther.lumbridge.games.common.presentation.board.BoardPicture
import com.eyther.lumbridge.games.common.presentation.board.PlayArea
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.nestguard.domain.model.NestProgressDomain
import com.eyther.lumbridge.games.nestguard.presentation.board.HouseDrawing

private val HouseArea = PlayArea(top = 0f, bottom = 336f)
private const val HOUSE_WIDTH = 358f
private const val BOARD_WIDTH = 390f

// Every movement in the house comes round again after this long, so it never jumps.
private const val ROUND_SECONDS = 62.831852f

@Composable
internal fun HousePicture(
    progress: NestProgressDomain,
    sprites: SpriteSheet,
    modifier: Modifier = Modifier,
) {
    val drawing = remember(progress, sprites) {
        HouseDrawing(progress = progress, sprites = sprites)
    }
    val seconds by rememberInfiniteTransition().animateFloat(
        initialValue = 0f,
        targetValue = ROUND_SECONDS,
        animationSpec = infiniteRepeatable(
            tween(durationMillis = (ROUND_SECONDS * 1000).toInt(), easing = LinearEasing),
        ),
    )
    BoardPicture(
        modifier = modifier.fillMaxWidth().aspectRatio(HOUSE_WIDTH / HouseArea.height),
        playArea = HouseArea,
    ) {
        withTransform(
            transformBlock = {
                scale(
                    scaleX = BOARD_WIDTH / HOUSE_WIDTH,
                    scaleY = BOARD_WIDTH / HOUSE_WIDTH,
                    pivot = Offset(x = 0f, y = HouseArea.height / 2),
                )
            },
        ) {
            with(drawing) { draw(seconds) }
        }
    }
}
