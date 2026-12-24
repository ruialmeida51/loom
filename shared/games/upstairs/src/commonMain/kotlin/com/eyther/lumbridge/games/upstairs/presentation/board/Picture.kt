package com.eyther.lumbridge.games.upstairs.presentation.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawSprite
import com.eyther.lumbridge.games.upstairs.domain.model.HeroDomain

/** One drawing and how large it is, so that different ones sit well side by side. */
internal data class Picture(val sprite: String, val scale: Float = 1f)

internal fun DrawScope.drawPicture(
    sprites: SpriteSheet,
    picture: Picture,
    at: Offset,
    scale: Float = 1f,
    alpha: Float = 1f,
    tint: Color? = null,
) = drawSprite(
    sprite = sprites[picture.sprite],
    at = at,
    scale = picture.scale * scale,
    alpha = alpha,
    tint = tint,
)

internal val HeroDomain.picture: Picture get() = Picture(sprite = name.lowercase())
