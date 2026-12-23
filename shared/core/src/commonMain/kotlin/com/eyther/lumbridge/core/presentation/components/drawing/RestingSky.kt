package com.eyther.lumbridge.core.presentation.components.drawing

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.luminance

private const val DARK_LUMINANCE = 0.5f

/** The sky for a scene that says nothing about the time: warm in light mode and night in dark. */
@Composable
fun restingSky(): HouseSky {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < DARK_LUMINANCE
    return if (isDark) HouseSky.NIGHT else HouseSky.DUSK
}
