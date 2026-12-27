package com.eyther.lumbridge.games.sockmatch.presentation.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawPixels
import com.eyther.lumbridge.games.sockmatch.domain.model.SockNewsDomain
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin

private const val PACE = 1.7f
private const val TOGETHER = 0.35f
private const val MIDDLE_X = 195f
private const val MIDDLE_Y = 640f

/** Three socks flying together, rolling up and leaving. */
internal class FoldDrawing(
    val fold: SockNewsDomain.Folded,
    private val from: List<Offset>,
) {
    private val kind = fold.socks.first().kind
    private var part = 0f

    val finished: Boolean get() = part >= 1

    /** True on the one frame when the three become a roll. */
    fun onFrame(seconds: Float): Boolean {
        val before = part
        part += seconds * PACE
        return before < TOGETHER && part >= TOGETHER
    }

    fun DrawScope.draw(sprites: PixelSheet) {
        if (part < TOGETHER) drawComing(sprites, part / TOGETHER) else drawRoll(sprites)
    }

    private fun DrawScope.drawComing(sprites: PixelSheet, way: Float) =
        from.forEachIndexed { index, start ->
            val pull = way * way
            drawSock(
                sprites = sprites,
                kind = kind,
                at = Offset(
                    x = start.x + (MIDDLE_X - start.x) * pull,
                    y = start.y + (MIDDLE_Y - start.y) * pull - sin(way * 3.14f) * 34,
                ),
                scale = 1.2f + way * 0.4f,
                turn = index * 34 * way,
                gold = fold.gold,
            )
        }

    private fun DrawScope.drawRoll(sprites: PixelSheet) {
        val way = (part - TOGETHER) / (1 - TOGETHER)
        val squash = exp(-way * 6) * cos(way * 26) * 0.5f
        val size = 1.9f * (1 - way * 0.6f)
        withTransform(
            transformBlock = {
                translate(
                    left = MIDDLE_X + way * way * 120,
                    top = MIDDLE_Y - way * 60 - way * way * 540,
                )
                scale(scaleX = 1 + squash, scaleY = 1 - squash, pivot = Offset.Zero)
            },
        ) {
            drawPixels(
                sheet = sprites,
                sprite = sprites[kind.roll],
                at = Offset.Zero,
                scale = size,
                turn = way * 170,
            )
        }
    }
}
