package com.eyther.lumbridge.games.catrunner.presentation.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

/**
 * The light at one time of day.
 *
 * @param top the sky above, with [bottom] at the roofs.
 * @param trim the edge of a roof, which the light catches.
 */
internal data class HourColours(
    val top: Color,
    val bottom: Color,
    val farTown: Color,
    val nearTown: Color,
    val roof: Color,
    val trim: Color,
    val window: Color,
) {
    fun towards(next: HourColours, part: Float) = HourColours(
        top = lerp(top, next.top, part),
        bottom = lerp(bottom, next.bottom, part),
        farTown = lerp(farTown, next.farTown, part),
        nearTown = lerp(nearTown, next.nearTown, part),
        roof = lerp(roof, next.roof, part),
        trim = lerp(trim, next.trim, part),
        window = lerp(window, next.window, part),
    )
}
