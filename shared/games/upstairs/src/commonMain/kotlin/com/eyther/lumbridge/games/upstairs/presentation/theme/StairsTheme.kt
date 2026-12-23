package com.eyther.lumbridge.games.upstairs.presentation.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.eyther.lumbridge.core.presentation.theme.DarkPage
import com.eyther.lumbridge.core.presentation.theme.DarkPalette
import com.eyther.lumbridge.games.upstairs.presentation.board.DarkPane
import com.eyther.lumbridge.games.upstairs.presentation.board.Gold
import com.eyther.lumbridge.games.upstairs.presentation.board.Night

private val NightHouse = DarkPalette(
    ground = Night,
    card = DarkPane,
    raised = Color(0xFF2A464A),
    accent = Gold,
    onAccent = Night,
    button = Color(0xFFE8674A),
    onButton = Color(0xFF1A0D0A),
)

/** The house is dark whatever the phone is set to. */
@Composable
internal fun StairsTheme(content: @Composable () -> Unit) =
    DarkPage(palette = NightHouse, content = content)
