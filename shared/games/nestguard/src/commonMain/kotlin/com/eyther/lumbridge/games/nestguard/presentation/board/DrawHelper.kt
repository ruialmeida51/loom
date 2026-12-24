package com.eyther.lumbridge.games.nestguard.presentation.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawSprite
import com.eyther.lumbridge.games.nestguard.domain.model.HelperDomain
import com.eyther.lumbridge.games.nestguard.domain.model.WayDomain

private const val LEAN = -7f
private const val SWING = 34f
private const val BOUNCE = 0.16f

/**
 * A helper with whatever its way adds.
 *
 * @param kick from 1, just after a go, down to 0.
 */
internal fun DrawScope.drawHelper(
    sprites: SpriteSheet,
    helper: HelperDomain,
    at: Offset,
    scale: Float,
    way: WayDomain? = null,
    kick: Float = 0f,
    turn: Float = 0f,
) = withTransform(
    transformBlock = {
        translate(left = at.x, top = at.y)
        scale(
            scaleX = scale * (1 + kick * BOUNCE / 2),
            scaleY = scale * (1 - kick * BOUNCE / 2),
            pivot = Offset.Zero,
        )
        rotate(
            degrees = turn + kick * if (helper == HelperDomain.BRAM) SWING else LEAN,
            pivot = Offset.Zero,
        )
    },
) {
    drawSprite(sprite = sprites[helper.sprite], at = Offset.Zero)
    way?.let { drawSprite(sprite = sprites[it.sprite], at = Offset.Zero) }
}
