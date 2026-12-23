package com.eyther.lumbridge.games.catrunner.presentation.theme

import androidx.compose.ui.graphics.Color

/**
 * Time passes with distance, in this order and round again.
 *
 * @param sun how much of it there is, from 0 to 1.
 */
internal enum class Hour(
    val colours: HourColours,
    val sun: Float = 0f,
    val rain: Float = 0f,
    val fog: Float = 0f,
) {
    MIDNIGHT(
        HourColours(
            top = Color(0xFF0E0A26),
            bottom = Color(0xFF4A2A6B),
            farTown = Color(0xFF2A1D4E),
            nearTown = Color(0xFF1C1338),
            roof = Color(0xFF120C24),
            trim = Color(0xFF6E4FA8),
            window = Color(0xFFFFCB57),
        ),
    ),
    RAIN(
        HourColours(
            top = Color(0xFF0B1A26),
            bottom = Color(0xFF2C5A66),
            farTown = Color(0xFF17333F),
            nearTown = Color(0xFF0F232E),
            roof = Color(0xFF0A161E),
            trim = Color(0xFF4F93A0),
            window = Color(0xFFFFE08A),
        ),
        rain = 1f,
    ),
    FOG(
        HourColours(
            top = Color(0xFF3A3550),
            bottom = Color(0xFF9C8FA8),
            farTown = Color(0xFF6E6484),
            nearTown = Color(0xFF4A4260),
            roof = Color(0xFF241D36),
            trim = Color(0xFFB9A9CF),
            window = Color(0xFFFFE9B0),
        ),
        fog = 1f,
    ),
    DAWN(
        HourColours(
            top = Color(0xFF3B2A6B),
            bottom = Color(0xFFFF8A5C),
            farTown = Color(0xFF8A3F6B),
            nearTown = Color(0xFF56285A),
            roof = Color(0xFF2B1536),
            trim = Color(0xFFFFB27A),
            window = Color(0xFFFFE3A8),
        ),
    ),
    NOON(
        HourColours(
            top = Color(0xFF5FC2D9),
            bottom = Color(0xFFFFF0B8),
            farTown = Color(0xFF8FC7B5),
            nearTown = Color(0xFF4F9A94),
            roof = Color(0xFF1F4550),
            trim = Color(0xFFFFE27A),
            window = Color(0xFFD9F4F2),
        ),
        sun = 1f,
    ),
    GOLDEN(
        HourColours(
            top = Color(0xFFD9563B),
            bottom = Color(0xFFFFD36B),
            farTown = Color(0xFFA33E3E),
            nearTown = Color(0xFF6B2437),
            roof = Color(0xFF341226),
            trim = Color(0xFFFFC45A),
            window = Color(0xFFFFF0B0),
        ),
        sun = 0.7f,
    ),
    DUSK(
        HourColours(
            top = Color(0xFF1D1B52),
            bottom = Color(0xFFD9518A),
            farTown = Color(0xFF4F2A78),
            nearTown = Color(0xFF33195A),
            roof = Color(0xFF1A0D33),
            trim = Color(0xFFF27BB0),
            window = Color(0xFFFFD36B),
        ),
    ),
}
