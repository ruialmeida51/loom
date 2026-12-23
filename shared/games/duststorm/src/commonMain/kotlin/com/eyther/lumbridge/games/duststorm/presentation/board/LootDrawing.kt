package com.eyther.lumbridge.games.duststorm.presentation.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteStamps
import com.eyther.lumbridge.games.duststorm.domain.model.StormLootDomain
import com.eyther.lumbridge.games.duststorm.domain.night.StormNight
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.sin

private const val CRUMB_BIG = 11
private const val CRUMB_SMALL = 2

internal fun DrawScope.drawLoot(
    night: StormNight,
    view: StormView,
    area: Rect,
    stamps: SpriteStamps,
    seconds: Float,
) {
    with(stamps) {
        for (crumb in night.crumbs) {
            val place = view.place(crumb.x, crumb.y)
            if (!view.shows(place, around = 12f)) continue
            val name = when {
                crumb.worth > CRUMB_BIG -> "crumb_big"
                crumb.worth > CRUMB_SMALL -> "crumb"
                else -> "crumb_small"
            }
            stamp(name = name, at = place)
        }
    }
    for (loot in night.loot) {
        val place = view.place(loot.x, loot.y)
        val chest = loot.loot == StormLootDomain.CHEST
        if (!view.shows(place, around = 40f)) {
            if (chest) drawPointer(place, area)
            continue
        }
        if (chest) {
            drawRays(
                at = place,
                reach = 42f,
                seconds = seconds,
                colour = NightGold.copy(alpha = 0.4f),
            )
        } else {
            drawCircle(color = NightGold, radius = 18f, center = place, alpha = 0.25f)
        }
        with(stamps) {
            stamp(
                name = loot.loot.sprite,
                at = place + Offset(x = 0f, y = sin(seconds * 4 + loot.x) * 2.5f),
            )
        }
    }
}

// An arrow at the edge, towards a chest that is out of sight.
private fun DrawScope.drawPointer(place: Offset, area: Rect) {
    val away = place - HeroPlace
    val inside = area.deflate(24f)
    val at = Offset(
        x = place.x.coerceIn(inside.left, inside.right),
        y = place.y.coerceIn(inside.top + 90, inside.bottom - 20),
    )
    withTransform(
        transformBlock = {
            translate(left = at.x, top = at.y)
            rotate(degrees = atan2(away.y, away.x) * 180 / PI.toFloat(), pivot = Offset.Zero)
        },
    ) {
        drawPath(path = Arrow, color = NightGold)
        drawPath(path = Arrow, color = NightInk, style = Stroke(2f))
    }
}

private val Arrow = Path().apply {
    moveTo(14f, 0f)
    lineTo(-8f, -9f)
    lineTo(-8f, 9f)
    close()
}
