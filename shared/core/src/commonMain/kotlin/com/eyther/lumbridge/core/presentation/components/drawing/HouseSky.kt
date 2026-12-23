package com.eyther.lumbridge.core.presentation.components.drawing

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/** The sky behind the little house. [ink] is readable on it. */
enum class HouseSky(internal val palette: HouseSkyPalette, val ink: Color) {
    DAY(
        palette = HouseSkyPalette(
            sky = listOf(Color(0xFF7FBCE0), Color(0xFFB5DCEB), Color(0xFFFBEBCF)),
            farHill = Color(0xFFA9D3B4),
            nearHill = Color(0xFF6FB089),
            tree = Color(0xFF4E9A72),
            light = Color(0xFFFFD36B),
        ),
        ink = Color(0xFF143349),
    ),
    DUSK(
        palette = HouseSkyPalette(
            sky = listOf(Color(0xFFFBEADB), Color(0xFFF9E3CD)),
            farHill = Color(0xFFBCD8C6),
            nearHill = Color(0xFF8FBFA6),
            tree = Color(0xFF5C9A7C),
            light = Color(0xFFF5B26B),
        ),
        ink = Color(0xFF1C1B17),
    ),
    NIGHT(
        palette = HouseSkyPalette(
            sky = listOf(Color(0xFF24476B), Color(0xFF4F5F8C), Color(0xFFC98F75)),
            farHill = Color(0xFF2F6B62),
            nearHill = Color(0xFF1E5447),
            tree = Color(0xFF2A7563),
            light = Color(0xFFFBE7B2),
        ),
        ink = Color.White,
    ),
}

/** @param light The sun or the moon. */
@Immutable
internal data class HouseSkyPalette(
    val sky: List<Color>,
    val farHill: Color,
    val nearHill: Color,
    val tree: Color,
    val light: Color,
)
