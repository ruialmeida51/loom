package com.eyther.lumbridge.games.catrunner.presentation.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.eyther.lumbridge.games.common.domain.chance.Dice
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawSprite

private const val MOST = 24
private const val FALL = 1_500f
private const val LIFE = 1.1f

/** Whatever a dash runs into goes over the houses, turning. */
internal class FlungThings(private val sprites: SpriteSheet) {
    private val things = mutableListOf<Flung>()
    private val dice = Dice(seed = 2)

    fun fling(sprite: String, at: Offset, scale: Float) {
        if (things.size == MOST) things.removeAt(0)
        things += Flung(
            sprite = sprite,
            at = at,
            across = dice.between(from = 240f, to = 520f),
            down = dice.between(from = -780f, to = -520f),
            spin = dice.between(from = 300f, to = 800f),
            scale = scale,
        )
    }

    fun onFrame(seconds: Float) {
        for (thing in things) thing.move(seconds)
        things.removeAll { it.life <= 0 }
    }

    fun DrawScope.draw() {
        for (thing in things) {
            drawSprite(
                sprite = sprites[thing.sprite],
                at = thing.at,
                scale = thing.scale,
                turn = thing.turn,
            )
        }
    }

    private class Flung(
        val sprite: String,
        var at: Offset,
        val across: Float,
        var down: Float,
        val spin: Float,
        val scale: Float,
        var turn: Float = 0f,
        var life: Float = LIFE,
    ) {
        fun move(seconds: Float) {
            at += Offset(x = across * seconds, y = down * seconds)
            down += FALL * seconds
            turn += spin * seconds
            life -= seconds
        }
    }
}
