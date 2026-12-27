package com.eyther.lumbridge.games.duststorm.presentation.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSprite
import com.eyther.lumbridge.games.duststorm.domain.model.StormLootDomain
import com.eyther.lumbridge.games.duststorm.domain.night.StormNight
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.sin

private const val CRUMB_BIG = 11
private const val CRUMB_SMALL = 2
private const val DEGREES = 180 / PI.toFloat()
private const val BOB = 2.5f

internal fun DrawScope.drawLoot(
    night: StormNight,
    view: StormView,
    area: Rect,
    sprites: StormSprites,
    seconds: Float,
) {
    for (crumb in night.crumbs) {
        val place = view.place(crumb.x, crumb.y)
        if (!view.shows(place, around = 12f)) continue
        val sprite = when {
            crumb.worth > CRUMB_BIG -> sprites.bigCrumb
            crumb.worth > CRUMB_SMALL -> sprites.crumb
            else -> sprites.smallCrumb
        }
        with(sprites) { draw(sprite = sprite, at = place) }
    }
    for (box in night.boxes) {
        val place = view.place(box.x, box.y)
        if (view.shows(place)) with(sprites) { draw(sprite = boxes[box.look], at = place) }
    }
    for (thing in night.lying) {
        drawTreasure(
            sprite = sprites.item(thing.item),
            place = view.place(thing.x, thing.y),
            view = view,
            area = area,
            sprites = sprites,
            seconds = seconds,
        )
    }
    for (loot in night.loot) {
        val place = view.place(loot.x, loot.y)
        val sprite = sprites.loot(loot.loot)
        when {
            loot.loot == StormLootDomain.CHEST -> drawTreasure(
                sprite = sprite,
                place = place,
                view = view,
                area = area,
                sprites = sprites,
                seconds = seconds,
            )
            view.shows(place) -> {
                drawCircle(color = NightGold, radius = 18f, center = place, alpha = 0.25f)
                val bob = Offset(x = 0f, y = sin(seconds * 4 + loot.x) * BOB)
                with(sprites) { draw(sprite = sprite, at = place + bob) }
            }
        }
    }
}

// Something worth a walk. While it is out of sight, an arrow at the edge knows where it is.
private fun DrawScope.drawTreasure(
    sprite: PixelSprite,
    place: Offset,
    view: StormView,
    area: Rect,
    sprites: StormSprites,
    seconds: Float,
) {
    if (view.shows(place, around = 40f)) {
        drawRays(
            at = place,
            reach = 42f,
            seconds = seconds,
            colour = NightGold.copy(alpha = 0.4f),
        )
        val bob = Offset(x = 0f, y = sin(seconds * 4 + place.x) * BOB)
        with(sprites) { draw(sprite = sprite, at = place + bob) }
        return
    }
    val away = place - HeroPlace
    val inside = area.deflate(34f)
    val at = Offset(
        x = place.x.coerceIn(inside.left, inside.right),
        y = place.y.coerceIn(inside.top + 90, inside.bottom - 20),
    )
    with(sprites) {
        draw(sprite = sprite, at = at, scale = 0.8f, alpha = 0.85f)
        draw(
            sprite = pointer,
            at = at + away / away.getDistance() * 22f,
            scale = 1.2f,
            turn = atan2(away.y, away.x) * DEGREES,
        )
    }
}

/** What comes flying at the hero. It is always red. */
internal fun DrawScope.drawSpits(
    night: StormNight,
    view: StormView,
    sprites: StormSprites,
    seconds: Float,
) {
    val size = StormSprites.PIXEL * (1 + sin(seconds * 14) * 0.12f)
    for (spit in night.spits) {
        with(sprites) { draw(sprite = this.spit, at = view.place(spit.x, spit.y), scale = size) }
    }
}
