package com.eyther.lumbridge.games.nestguard.presentation.board

import androidx.compose.ui.graphics.Color
import com.eyther.lumbridge.games.nestguard.domain.model.HelperDomain
import com.eyther.lumbridge.games.nestguard.domain.model.PowerDomain

internal val InkColour = Color(0xFF2B2723)
internal val LightColour = Color(0xFFFFD75E)
internal val StarColour = Color(0xFFF2B01E)
internal val HeartColour = Color(0xFFC2483E)

internal val HelperDomain.colour: Color
    get() = when (this) {
        HelperDomain.PIP -> Color(0xFF2F9B96)
        HelperDomain.MOSS -> Color(0xFF4C8F46)
        HelperDomain.WICK -> Color(0xFFD69A1C)
        HelperDomain.BRAM -> Color(0xFFB5483E)
    }

internal val PowerDomain.colour: Color
    get() = when (this) {
        PowerDomain.STEAM -> Color(0xFF3FA7A3)
        PowerDomain.SCARE -> Color(0xFF7E5BB5)
        PowerDomain.HONEY -> Color(0xFFE0A030)
    }
