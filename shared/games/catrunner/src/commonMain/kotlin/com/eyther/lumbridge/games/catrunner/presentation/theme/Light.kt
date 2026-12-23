package com.eyther.lumbridge.games.catrunner.presentation.theme

private const val HOUR_METRES = 250f
private const val STARTS_CHANGING = 0.78f

/** The light at one moment, on its way from one [hour] to the next. */
internal data class Light(
    val hour: Hour,
    val colours: HourColours,
    val sun: Float,
    val rain: Float,
    val fog: Float,
    val wayThrough: Float,
)

internal fun lightAt(metres: Float): Light {
    val hours = metres / HOUR_METRES
    val now = Hour.entries[hours.toInt() % Hour.entries.size]
    val next = Hour.entries[(now.ordinal + 1) % Hour.entries.size]
    val way = hours - hours.toInt()
    val part = ((way - STARTS_CHANGING) / (1 - STARTS_CHANGING)).coerceIn(0f, 1f)
    return Light(
        hour = if (part > 0.5f) next else now,
        colours = if (part == 0f) now.colours else now.colours.towards(next.colours, part),
        sun = now.sun + (next.sun - now.sun) * part,
        rain = now.rain + (next.rain - now.rain) * part,
        fog = now.fog + (next.fog - now.fog) * part,
        wayThrough = way,
    )
}
