package com.eyther.lumbridge.games.catrunner.presentation.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.eyther.lumbridge.games.catrunner.domain.model.PowerDomain
import com.eyther.lumbridge.games.catrunner.domain.model.level.LevelThingDomain
import com.eyther.lumbridge.games.catrunner.domain.model.level.RunPhaseDomain
import com.eyther.lumbridge.games.catrunner.domain.model.level.ThingKindDomain
import com.eyther.lumbridge.games.catrunner.domain.run.EscapeRun
import com.eyther.lumbridge.games.catrunner.domain.run.EscapingCat
import com.eyther.lumbridge.games.catrunner.domain.run.crateFlown
import com.eyther.lumbridge.games.catrunner.domain.run.heightAt
import kotlin.math.sin

private const val OUTSIDE = 60f
private const val BLINKS = 9f
private const val LIT_WITHIN = 0.6f
private const val WARNS_WITHIN = 0.8f
private const val WARN_IN = 15f
private const val WASHING_UP = 76f
private const val CRATE_ARC = 300f
private const val HAND_UP = 60f
private const val DROPS_FROM = 12f
private const val MARK_UP = 34f
private const val PULLS_FROM = 120f
private const val PULLS_OVER = 60f
private const val MOST_PULL = 0.8f

/**
 * What is on the way. All that hurts has the same red line around it, which blinks when it is next,
 * and says so at the edge of the board before it comes into view.
 */
internal class ThingDrawing(private val run: EscapeRun, private val pictures: RunPictures) {

    fun DrawScope.draw(camera: RunCamera, area: Rect, seconds: Float) {
        val next = run.nextDanger()
        val near = next != null && next.x - run.cat.x < run.level.speed * LIT_WITHIN
        for (thing in run.level.things) {
            val across = camera.across(thing.x)
            if (across > area.right + OUTSIDE) break
            if (across < area.left - OUTSIDE || run.isGone(thing)) continue
            val lit = near && thing == next && (seconds * BLINKS).toInt() % 2 == 1
            drawThing(thing = thing, camera = camera, isLit = lit, seconds = seconds)
        }
        drawWarning(camera = camera, area = area)
    }

    private fun DrawScope.drawThing(
        thing: LevelThingDomain,
        camera: RunCamera,
        isLit: Boolean,
        seconds: Float,
    ) = with(pictures) {
        val at = camera.spot(x = thing.x, height = thing.height)
        val bob = Offset(x = 0f, y = sin(seconds * 4 + thing.x * 0.05f) * 1.5f * PIXEL)
        val lit = if (isLit) "_lit" else ""
        when (thing.kind) {
            ThingKindDomain.FISH -> draw(
                name = "fish_${(seconds * 4 + thing.index).toInt() % 2}",
                at = pulled(thing = thing, camera = camera) + bob,
            )
            ThingKindDomain.SECRET -> draw(name = "golden", at = at + bob)
            ThingKindDomain.POWER -> draw(name = run.level.power.spriteName, at = at + bob * 2f)
            ThingKindDomain.POT -> thing.loot?.let { draw(name = it.spriteName, at = at) }
            ThingKindDomain.PIGEON -> {
                val stands = run.level.heightAt(thing.x) == thing.height
                if (stands) {
                    draw(name = "pigeon_${(seconds * 2 + thing.index).toInt() % 2}", at = at)
                } else {
                    val frame = 2 + (seconds * 8 + thing.index).toInt() % 2
                    draw(name = "pigeon_$frame", at = at + bob)
                }
            }
            ThingKindDomain.CACTUS -> draw(name = "cactus$lit", at = at)
            ThingKindDomain.CHIMNEY -> draw(name = "chimney$lit", at = at)
            ThingKindDomain.WASHING -> {
                val sways = sin(seconds * 2 + thing.index)
                draw(name = "washing_posts", at = at)
                draw(name = "washing$lit", at = at + Offset(x = sways, y = -WASHING_UP) * PIXEL)
            }
            ThingKindDomain.CRATE -> drawCrate(thing, camera, lit, seconds)
        }
    }

    // With a magnet they come closer before they are caught.
    private fun pulled(thing: LevelThingDomain, camera: RunCamera): Offset {
        val at = Offset(x = thing.x, y = thing.height)
        if (run.cat.power != PowerDomain.MAGNET) return camera.spot(x = at.x, height = at.y)
        val cat = Offset(x = run.seen.x, y = run.seen.height + EscapingCat.MIDDLE)
        val away = (at - cat).getDistance()
        val part = ((PULLS_FROM - away) / PULLS_OVER).coerceIn(0f, MOST_PULL)
        val drawn = at + (cat - at) * part
        return camera.spot(x = drawn.x, height = drawn.y)
    }

    private fun DrawScope.drawCrate(
        crate: LevelThingDomain,
        camera: RunCamera,
        lit: String,
        seconds: Float,
    ) = with(pictures) {
        val part = run.crateFlown(crate) ?: return@with
        if (part == 1f) {
            draw(name = "crate$lit", at = camera.spot(x = crate.x, height = crate.height))
            return@with
        }
        if ((seconds * 12).toInt() % 2 == 0) {
            draw(
                name = "warn",
                at = camera.spot(x = crate.x, height = crate.height + MARK_UP),
                scale = ChaserDrawing.WARNS,
            )
        }
        val hand = run.chaser.height + HAND_UP
        val lands = crate.height + DROPS_FROM
        val height = hand + (lands - hand) * part + CRATE_ARC * part * (1 - part)
        val from = run.seen.chaserX
        draw(
            name = "crate",
            at = camera.spot(x = from + (crate.x - from) * part, height = height),
            turn = part * 360,
        )
    }

    private fun DrawScope.drawWarning(camera: RunCamera, area: Rect) {
        if (run.phase != RunPhaseDomain.RUNNING) return
        val coming = run.level.things.firstOrNull { thing ->
            thing.kind.hurts && thing.kind != ThingKindDomain.CRATE && !run.isGone(thing) &&
                camera.across(thing.x) > area.right
        } ?: return
        val outside = (camera.across(coming.x) - area.right) / PIXEL
        if (outside > run.level.speed * WARNS_WITHIN) return
        with(pictures) {
            draw(
                name = "warn",
                at = Offset(
                    x = area.right - WARN_IN * PIXEL,
                    y = camera.down(coming.height + MARK_UP),
                ),
                scale = ChaserDrawing.WARNS,
            )
        }
    }
}
