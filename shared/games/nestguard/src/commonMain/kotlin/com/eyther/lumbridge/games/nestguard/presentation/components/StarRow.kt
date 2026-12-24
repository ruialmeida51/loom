package com.eyther.lumbridge.games.nestguard.presentation.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteImage
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawSprite
import com.eyther.lumbridge.games.nestguard.domain.NestTuning

/** Up to three stars. What they mean is said by whatever they belong to. */
@Composable
internal fun StarRow(
    stars: Int,
    sprites: SpriteSheet,
    modifier: Modifier = Modifier,
    size: Dp = 18.dp,
) {
    Row(modifier) {
        repeat(NestTuning.MOST_STARS) { index ->
            SpriteImage(modifier = Modifier.size(size), span = STAR_SPAN) { middle ->
                val sprite = if (index < stars) "star" else "star_empty"
                drawSprite(sprite = sprites[sprite], at = middle)
            }
        }
    }
}

internal const val STAR_SPAN = 24f
