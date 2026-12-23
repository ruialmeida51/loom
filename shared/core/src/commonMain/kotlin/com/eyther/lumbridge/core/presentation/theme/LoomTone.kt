package com.eyther.lumbridge.core.presentation.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/** The soft colours that tell one kind of thing from another at a glance. */
enum class LoomTone {
    MINT,
    PEACH,
    SKY,
    LILAC,
    ROSE,
    SAGE,
    BUTTER,
}

/** @param content Icons and figures drawn on [container]; body text keeps the theme's own ink. */
@Immutable
data class ToneColors(val container: Color, val content: Color)
