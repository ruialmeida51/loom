package com.eyther.lumbridge.games.catrunner.presentation.board

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp
import com.eyther.lumbridge.games.catrunner.presentation.theme.DistrictLook
import com.eyther.lumbridge.games.catrunner.presentation.theme.Light
import kotlin.math.abs

private const val CHANGE_SECONDS = 1.6f
private const val SINKS = 330f

/**
 * Sky and town behind the roofs. For another place the town sinks away and another comes up, like
 * the scenery on a stage.
 */
internal class Backdrop(private val sky: SkyDrawing) {
    private val farTown = TownLayer(apart = 62f, lowest = 60f, varies = 150f, seed = 5)
    private val nearTown = TownLayer(apart = 96f, lowest = 50f, varies = 130f, seed = 9)
    private var shown = DistrictLook.OLD_TOWN.skyline
    private var next = shown
    private var changing = 0f

    fun onFrame(look: DistrictLook, seconds: Float) {
        if (changing == 0f) {
            if (look.skyline == shown) return
            next = look.skyline
        }
        changing += seconds / CHANGE_SECONDS
        // Halfway there is nothing to see of either.
        if (changing >= 0.5f) shown = next
        if (changing >= 1f) changing = 0f
    }

    fun DrawScope.draw(area: Rect, camera: Camera, light: Light, seconds: Float) {
        val colours = light.colours
        val sunk = (1 - abs(changing - 0.5f) * 2) * SINKS * (if (changing == 0f) 0f else 1f)
        with(sky) { draw(area = area, light = light, seconds = seconds) }
        with(farTown) {
            draw(
                area = area,
                skyline = shown,
                ground = 575 - camera.down * 0.08f + sunk,
                gone = camera.across * 0.1f,
                colour = colours.farTown,
                lit = lerp(colours.farTown, colours.window, 0.45f),
            )
        }
        with(sky) { drawFog(area = area, light = light) }
        with(nearTown) {
            draw(
                area = area,
                skyline = shown,
                ground = 700 - camera.down * 0.2f + sunk,
                gone = camera.across * 0.26f,
                colour = colours.nearTown,
                lit = lerp(colours.nearTown, colours.window, 0.6f),
            )
        }
    }
}
