package com.eyther.lumbridge.games.catrunner.presentation.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

/**
 * What one part of the way is painted with.
 *
 * @param top the sky above, with [bottom] at the roofs.
 * @param trim the edge of a roof, which the light catches.
 */
internal data class LookColours(
    val top: Color,
    val bottom: Color,
    val farTown: Color,
    val nearTown: Color,
    val roof: Color,
    val trim: Color,
    val window: Color,
) {
    fun towards(next: LookColours, part: Float) = LookColours(
        top = lerp(top, next.top, part),
        bottom = lerp(bottom, next.bottom, part),
        farTown = lerp(farTown, next.farTown, part),
        nearTown = lerp(nearTown, next.nearTown, part),
        roof = lerp(roof, next.roof, part),
        trim = lerp(trim, next.trim, part),
        window = lerp(window, next.window, part),
    )
}
