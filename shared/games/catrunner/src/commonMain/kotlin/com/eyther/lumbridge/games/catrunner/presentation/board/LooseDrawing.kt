package com.eyther.lumbridge.games.catrunner.presentation.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.eyther.lumbridge.games.catrunner.domain.model.LooseDomain
import com.eyther.lumbridge.games.catrunner.domain.model.LooseThingDomain
import com.eyther.lumbridge.games.catrunner.presentation.theme.GoldColour
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteStamps
import kotlin.math.sin

private const val GOLD_RAYS = 30f
private const val POWER_RAYS = 46f
private const val POWER_SIZE = 21f

/** Everything there is to run into on purpose. */
internal class LooseDrawing(
    sprites: SpriteSheet,
    private val sky: SkyDrawing,
    private val badges: PowerBadge,
) {
    private val stamps = SpriteStamps(sprites)

    fun DrawScope.draw(thing: LooseThingDomain, camera: Camera, area: Rect, seconds: Float) {
        val at = camera.spot(x = thing.x, y = thing.y)
        if (at.x < area.left - 40 || at.x > area.right + 40) return
        val zoom = camera.zoom
        val bob = sin(seconds * 5 + thing.x) * 2
        when (val what = thing.what) {
            is LooseDomain.Fish -> with(stamps) {
                stamp(name = "fish", at = at + Offset(x = 0f, y = bob), scale = zoom)
            }
            is LooseDomain.GoldenFish -> {
                with(sky) {
                    drawRays(at, seconds * 80, GOLD_RAYS * zoom, GoldColour.copy(alpha = 0.4f))
                }
                with(stamps) {
                    val swims = at + Offset(x = 0f, y = bob)
                    stamp(name = "fish_gold", at = swims, scale = zoom * 1.15f)
                }
            }
            is LooseDomain.Breakable -> with(stamps) {
                stamp(name = what.loot.spriteName, at = at, scale = zoom)
            }
            is LooseDomain.Power -> {
                with(sky) {
                    drawRays(at, seconds * 57, POWER_RAYS * zoom, GoldColour.copy(alpha = 0.5f))
                }
                with(badges) {
                    draw(
                        power = what.power,
                        at = at + Offset(x = 0f, y = bob * 1.5f),
                        radius = POWER_SIZE * zoom,
                    )
                }
            }
        }
    }
}
