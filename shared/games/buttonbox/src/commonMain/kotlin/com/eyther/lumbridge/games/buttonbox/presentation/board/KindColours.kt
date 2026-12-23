package com.eyther.lumbridge.games.buttonbox.presentation.board

import androidx.compose.ui.graphics.Color
import com.eyther.lumbridge.games.buttonbox.domain.model.ButtonKindDomain

internal val ButtonKindDomain.colours: List<Color>
    get() = when (this) {
        ButtonKindDomain.CORAL -> listOf(Color(0xFFE8705A), Color(0xFFF6B0A2))
        ButtonKindDomain.MUSTARD -> listOf(Color(0xFFF0BE45), Color(0xFFFFE3A0))
        ButtonKindDomain.SKY -> listOf(Color(0xFF5E9BDB), Color(0xFFB6D5F3))
        ButtonKindDomain.LEAF -> listOf(Color(0xFF6DB36B), Color(0xFFBFE0B4))
        ButtonKindDomain.PLUM -> listOf(Color(0xFFA277CC), Color(0xFFD9C4EC))
        ButtonKindDomain.CREAM -> listOf(Color(0xFFF2A7B8), Color(0xFFFFF6E4))
    }
