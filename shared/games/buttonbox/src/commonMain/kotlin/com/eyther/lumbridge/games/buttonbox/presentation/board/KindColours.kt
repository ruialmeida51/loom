package com.eyther.lumbridge.games.buttonbox.presentation.board

import androidx.compose.ui.graphics.Color
import com.eyther.lumbridge.games.buttonbox.domain.model.ButtonKindDomain

internal val ButtonKindDomain.colours: List<Color>
    get() = when (this) {
        ButtonKindDomain.CORAL -> listOf(Color(0xFFE53A45), Color(0xFFF6B0A2))
        ButtonKindDomain.MUSTARD -> listOf(Color(0xFFF3B32A), Color(0xFFFFE3A0))
        ButtonKindDomain.SKY -> listOf(Color(0xFF35A3EE), Color(0xFFB6D5F3))
        ButtonKindDomain.LEAF -> listOf(Color(0xFF37B45C), Color(0xFFBFE0B4))
        ButtonKindDomain.PLUM -> listOf(Color(0xFF8A4CC0), Color(0xFFD9C4EC))
        ButtonKindDomain.CREAM -> listOf(Color(0xFFF98FC0), Color(0xFFFFD6EA))
    }
