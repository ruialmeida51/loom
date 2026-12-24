package com.eyther.lumbridge.games.shedwar.presentation.board

import androidx.compose.ui.graphics.Color
import com.eyther.lumbridge.games.shedwar.domain.model.SideDomain

internal val Ink = Color(0xFF2A1B2E)
internal val YourColour = Color(0xFF2F8F8C)
internal val HisColour = Color(0xFFD9573F)
internal val Coin = Color(0xFFE0A92E)
internal val Healed = Color(0xFF4F9A4C)
internal val Smoke = listOf(Color(0xFFE9E1D2), Color(0xFFC9BFAE), Color(0xFFA79C8B))
internal val Sparks = listOf(Color.White, Color(0xFFFFE08A), Color(0xFFFFB44A))
internal val Party = listOf(
    Color(0xFFEBC25A),
    Color(0xFFEB6BA8),
    Color(0xFF4CC9D9),
    Color(0xFF7CC97B),
    Color(0xFFE8674A),
)

internal val SideDomain.colour: Color
    get() = if (this == SideDomain.YOU) YourColour else HisColour
