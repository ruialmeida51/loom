package com.eyther.lumbridge.games.duststorm.presentation.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.eyther.lumbridge.games.duststorm.domain.night.StormFoe

private const val FALLS_FOR = 0.26f
private const val FLASHES_FOR = 0.05f
private const val FLIES = 0.22f
private const val TIPS_OVER = 80f
private const val MOST = 40

/** Those who have just been beaten: they fly back a little and tip over. */
internal class StormFallen {
    private class Fallen(val foe: StormFoe, val looksLeft: Boolean, var age: Float = 0f)

    private val fallen = ArrayDeque<Fallen>()

    fun add(foe: StormFoe, looksLeft: Boolean) {
        if (fallen.size == MOST) fallen.removeAt(0)
        fallen.addLast(Fallen(foe = foe, looksLeft = looksLeft))
    }

    fun onFrame(seconds: Float) {
        for (one in fallen) one.age += seconds
        fallen.removeAll { it.age > FALLS_FOR }
    }

    fun DrawScope.draw(view: StormView, sprites: StormSprites) {
        for (one in fallen) {
            val foe = one.foe
            val part = one.age / FALLS_FOR
            val back = Offset(x = foe.pushX, y = foe.pushY) * (FLIES * part)
            val side = if (foe.pushX < 0) -1 else 1
            with(sprites) {
                draw(
                    sprite = foe.boss?.let(::boss) ?: foe(foe)[0],
                    at = view.place(foe.x, foe.y) + back,
                    scale = foe.size * (1 - part * part),
                    flip = one.looksLeft,
                    turn = side * part * TIPS_OVER,
                    tint = if (one.age < FLASHES_FOR) Color.White else null,
                )
            }
        }
    }
}
