package com.eyther.lumbridge.games.nestguard.presentation.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawSprite
import com.eyther.lumbridge.games.nestguard.domain.model.RoomDomain
import kotlin.math.ceil

private const val JAR_BISCUITS = 9
private const val BISCUITS_PER_ROW = 3

/**
 * What the dust is after.
 *
 * @param left from 0 to 1. The jar shows how many biscuits that is.
 */
internal fun DrawScope.drawPrize(
    sprites: SpriteSheet,
    room: RoomDomain,
    at: Offset,
    scale: Float,
    left: Float = 1f,
) = withTransform(
    transformBlock = {
        translate(left = at.x, top = at.y)
        scale(scaleX = scale, scaleY = scale, pivot = Offset.Zero)
    },
) {
    when (room) {
        RoomDomain.KITCHEN, RoomDomain.STAIRS -> {
            drawSprite(sprite = sprites["jar"], at = Offset.Zero)
            repeat(ceil(left * JAR_BISCUITS).toInt()) { index ->
                val place = Offset(
                    x = -10f + index % BISCUITS_PER_ROW * 10,
                    y = 11f - index / BISCUITS_PER_ROW * 8,
                )
                drawSprite(sprite = sprites["jar_biscuit"], at = place)
            }
            drawSprite(sprite = sprites["jar_face"], at = Offset.Zero)
        }
        RoomDomain.LIVING_ROOM -> drawSprite(sprite = sprites["cushion"], at = Offset.Zero)
        RoomDomain.ATTIC -> drawSprite(sprite = sprites["photo_box"], at = Offset.Zero)
    }
}
