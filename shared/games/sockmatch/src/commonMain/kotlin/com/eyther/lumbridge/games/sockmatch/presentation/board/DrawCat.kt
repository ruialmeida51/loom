package com.eyther.lumbridge.games.sockmatch.presentation.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawSprite
import kotlin.math.sin

private const val CAT_SCALE = 1.15f
private const val HALF_TURN = 57.29578f

/** @param awake it looks at you, and does not like what it sees. */
internal fun DrawScope.drawCat(
    sprites: SpriteSheet,
    at: Offset,
    seconds: Float,
    awake: Boolean,
) = withTransform(
    transformBlock = {
        translate(left = at.x, top = at.y)
        scale(scaleX = CAT_SCALE, scaleY = CAT_SCALE, pivot = Offset.Zero)
    },
) {
    val tailRoot = Offset(x = 38f, y = 8f)
    withTransform({ rotate(degrees = sin(seconds * 2) * 0.16f * HALF_TURN, pivot = tailRoot) }) {
        drawSprite(sprite = sprites["cat_tail"], at = Offset.Zero)
    }
    withTransform(
        transformBlock = {
            // Breathing, from the belly up.
            scale(
                scaleX = 1f,
                scaleY = 1 + 0.03f * sin(seconds * 1.6f),
                pivot = Offset(x = 0f, y = 16f),
            )
        },
    ) {
        val cat = if (awake) "cat_cross" else "cat_asleep"
        drawSprite(sprite = sprites[cat], at = Offset.Zero)
    }
}
