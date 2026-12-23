package com.eyther.lumbridge.games.duststorm.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.eyther.lumbridge.core.presentation.theme.DarkPage
import com.eyther.lumbridge.core.presentation.theme.DarkPalette
import com.eyther.lumbridge.games.duststorm.presentation.board.NightGold

private val NightPalette = DarkPalette(
    ground = Color(0xFF17131F),
    card = Color(0xFF282135),
    raised = Color(0xFF3A3150),
    accent = NightGold,
    onAccent = Color(0xFF1B1424),
)

/** It is always night here, unless somebody turned the lights on. */
@Composable
internal fun StormTheme(bright: Boolean, content: @Composable () -> Unit) {
    if (bright) content() else DarkPage(palette = NightPalette, content = content)
}
