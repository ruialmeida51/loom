package com.eyther.lumbridge.games.catrunner.presentation.theme

import androidx.compose.ui.util.lerp
import com.eyther.lumbridge.games.catrunner.domain.model.StretchDomain
import com.eyther.lumbridge.games.catrunner.domain.run.stretchAt

private const val CHANGES_OVER = 700f

/** The light at one moment, on its way from one look to the next. */
internal data class Light(
    val look: DistrictLook,
    val colours: LookColours,
    val sun: Float,
    val rain: Float,
    val fog: Float,
    val snow: Float,
    val wayThrough: Float,
)

/** @param x how far along the way, in the units of the run. */
internal fun lightAt(stretch: StretchDomain, x: Float): Light {
    val now = stretch.district.look
    val next = stretchAt(stretch.end).district.look
    val part = ((x - stretch.end + CHANGES_OVER) / CHANGES_OVER).coerceIn(0f, 1f)
    return Light(
        look = if (part > 0.5f) next else now,
        colours = if (part == 0f) now.colours else now.colours.towards(next.colours, part),
        sun = lerp(now.sun, next.sun, part),
        rain = lerp(now.rain, next.rain, part),
        fog = lerp(now.fog, next.fog, part),
        snow = lerp(now.snow, next.snow, part),
        wayThrough = ((x - stretch.start) / (stretch.end - stretch.start)).coerceIn(0f, 1f),
    )
}
