package com.eyther.lumbridge.games.upstairs.presentation.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.eyther.lumbridge.core.presentation.theme.LoomActionTheme
import com.eyther.lumbridge.games.upstairs.presentation.board.DarkPane
import com.eyther.lumbridge.games.upstairs.presentation.board.Gold
import com.eyther.lumbridge.games.upstairs.presentation.board.HurtRed
import com.eyther.lumbridge.games.upstairs.presentation.board.Night
import com.eyther.lumbridge.games.upstairs.presentation.board.Paper

/** The house is dark whatever the phone is set to. */
@Composable
internal fun StairsTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = NightHouse) {
        LoomActionTheme(action = Color(0xFFE8674A), onAction = Color(0xFF1A0D0A), content = content)
    }
}

private val NightHouse = darkColorScheme(
    primary = Gold,
    onPrimary = Night,
    primaryContainer = Color(0xFF2A464A),
    onPrimaryContainer = Paper,
    secondaryContainer = Color(0xFF2A464A),
    onSecondaryContainer = Paper,
    background = Night,
    onBackground = Paper,
    surface = Night,
    onSurface = Paper,
    surfaceVariant = Color(0xFF2A464A),
    onSurfaceVariant = Color(0xFFA9BDB9),
    surfaceContainerLowest = Night,
    surfaceContainerLow = DarkPane,
    surfaceContainer = DarkPane,
    surfaceContainerHigh = DarkPane,
    surfaceContainerHighest = Color(0xFF2A464A),
    outline = Color(0xFF6F8B8D),
    outlineVariant = Color(0xFF3B5B5F),
    error = HurtRed,
    onError = Night,
)
