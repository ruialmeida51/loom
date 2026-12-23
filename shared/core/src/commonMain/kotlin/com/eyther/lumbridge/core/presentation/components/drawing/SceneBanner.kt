package com.eyther.lumbridge.core.presentation.components.drawing

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp

private val BannerHeight = 220.dp
private const val DARK_LUMINANCE = 0.5f

/** The little house across the top of a screen that welcomes someone, warm by day and night. */
@Composable
fun SceneBanner(modifier: Modifier = Modifier) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < DARK_LUMINANCE
    HouseScene(
        modifier = modifier.fillMaxWidth().height(BannerHeight),
        sky = if (isDark) HouseSky.NIGHT else HouseSky.DUSK,
        centered = true,
    )
}
