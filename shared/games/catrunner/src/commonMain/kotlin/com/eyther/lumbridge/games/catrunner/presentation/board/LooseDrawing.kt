package com.eyther.lumbridge.games.catrunner.presentation.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.eyther.lumbridge.games.catrunner.domain.model.LooseDomain
import com.eyther.lumbridge.games.catrunner.domain.model.LooseThingDomain
import kotlin.math.sin

private const val MARGIN = 40f
private const val BOBS = 4f
private const val WAGS = 6f

/** What lies about: fish to take, things to break and powers in their bubbles. */
internal class LooseDrawing(private val pictures: RunPictures) {

    /** @param seconds makes it bob. */
    fun DrawScope.draw(
        thing: LooseThingDomain,
        camera: RunCamera,
        area: Rect,
        seconds: Float,
    ) = with(pictures) {
        val at = camera.spot(x = thing.x, y = thing.y)
        if (at.x !in area.left - MARGIN..area.right + MARGIN) return@with
        val bob = Offset(x = 0f, y = sin(seconds * BOBS + thing.x) * 3)
        when (val what = thing.what) {
            is LooseDomain.Fish -> {
                val wags = (seconds * WAGS + thing.x / MARGIN).toInt() % 2
                draw(name = if (wags == 0) "fish_0" else "fish_1", at = at)
            }
            is LooseDomain.GoldenFish -> draw(name = "golden", at = at + bob)
            is LooseDomain.Breakable -> draw(name = what.loot.spriteName, at = at)
            is LooseDomain.Power -> draw(name = what.power.spriteName, at = at + bob)
        }
    }
}
