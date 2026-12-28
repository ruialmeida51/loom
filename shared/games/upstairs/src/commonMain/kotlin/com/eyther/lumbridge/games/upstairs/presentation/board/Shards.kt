package com.eyther.lumbridge.games.upstairs.presentation.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import com.eyther.lumbridge.games.common.domain.chance.Dice
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSprite
import com.eyther.lumbridge.games.common.presentation.sprites.drawPixelPart

private const val FALL = 700f
private const val UP = 170f
private const val OUT = 5f
private const val ANYWHERE = 130f

/** Pieces of a drawing that fly apart. */
internal class Shards(private val sprites: PixelSheet) {
    private val shards = mutableListOf<Shard>()
    private val dice = Dice(seed = 2)

    val settled: Boolean get() = shards.isEmpty()

    /**
     * @param area where the drawing is, as large as it fits.
     * @param share how much of it comes off.
     * @param piece how many pixels of the drawing each piece is wide.
     */
    fun burst(name: String, area: Rect, share: Float, piece: Int) {
        val sprite = sprites[name]
        val scale = minOf(area.width / sprite.size.width, area.height / sprite.size.height)
        val left = area.center.x - sprite.size.width * scale / 2
        val top = area.center.y - sprite.size.height * scale / 2
        for (x in 0..<sprite.size.width step piece) for (y in 0..<sprite.size.height step piece) {
            if (!dice.chance(share)) continue
            val at = Offset(x = left + x * scale, y = top + y * scale)
            val part = IntSize(
                width = minOf(piece, sprite.size.width - x),
                height = minOf(piece, sprite.size.height - y),
            )
            shards += Shard(
                sprite = sprite,
                part = IntRect(offset = IntOffset(x = x, y = y), size = part),
                scale = scale,
                at = at,
                speed = (at - area.center) * OUT * dice.roll() + Offset(
                    x = dice.between(from = -ANYWHERE, to = ANYWHERE),
                    y = dice.between(from = -ANYWHERE, to = ANYWHERE) - UP,
                ),
                life = dice.between(from = 0.5f, to = 1.3f),
            )
        }
    }

    fun onFrame(seconds: Float) {
        for (shard in shards) shard.move(seconds)
        shards.removeAll { it.life <= 0 }
    }

    fun DrawScope.draw() {
        for (shard in shards) {
            drawPixelPart(
                sheet = sprites,
                sprite = shard.sprite,
                part = shard.part,
                at = shard.at,
                scale = shard.scale * (shard.life * 2).coerceAtMost(1f),
            )
        }
    }

    private class Shard(
        val sprite: PixelSprite,
        val part: IntRect,
        val scale: Float,
        var at: Offset,
        var speed: Offset,
        var life: Float,
    ) {
        fun move(seconds: Float) {
            at += speed * seconds
            speed += Offset(x = 0f, y = FALL * seconds)
            life -= seconds
        }
    }
}
