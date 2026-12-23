package com.eyther.lumbridge.games.common.presentation.effects

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.rememberTextMeasurer

@Composable
fun rememberBoardLetters(): BoardLetters {
    val measurer = rememberTextMeasurer()
    val style = MaterialTheme.typography.titleLarge
    return remember(measurer, style) { BoardLetters(measurer = measurer, style = style) }
}
