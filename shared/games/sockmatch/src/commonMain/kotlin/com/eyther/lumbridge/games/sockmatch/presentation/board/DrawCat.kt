package com.eyther.lumbridge.games.sockmatch.presentation.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawPixels
import kotlin.math.sin

private const val CAT_PIXEL = 1.45f
private const val BREATHS = 0.5f
private const val HALF_TURN = 57.29578f
private val TailRoot = Offset(x = 44f, y = 14f)

/** @param awake it looks at you, and does not like what it sees. */
internal fun DrawScope.drawCat(
    sprites: PixelSheet,
    at: Offset,
    seconds: Float,
    awake: Boolean,
) {
    drawPixels(
        sheet = sprites,
        sprite = sprites["cat_tail"],
        at = at + TailRoot,
        scale = CAT_PIXEL,
        turn = sin(seconds * 2) * 0.16f * HALF_TURN,
    )
    val breath = (seconds * BREATHS).toInt() % 2
    drawPixels(
        sheet = sprites,
        sprite = sprites[if (awake) "cat_cross" else "cat_asleep_$breath"],
        at = at,
        scale = CAT_PIXEL,
    )
}
