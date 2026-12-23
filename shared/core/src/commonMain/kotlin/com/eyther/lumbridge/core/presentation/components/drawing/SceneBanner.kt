package com.eyther.lumbridge.core.presentation.components.drawing

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

private val BannerHeight = 220.dp

/** The little house across the top of a screen that welcomes someone, warm by day and night. */
@Composable
fun SceneBanner(modifier: Modifier = Modifier) {
    HouseScene(
        modifier = modifier.fillMaxWidth().height(BannerHeight),
        sky = restingSky(),
        centered = true,
    )
}
