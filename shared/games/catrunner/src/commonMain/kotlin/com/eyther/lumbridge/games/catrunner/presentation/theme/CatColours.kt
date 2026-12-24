package com.eyther.lumbridge.games.catrunner.presentation.theme

import androidx.compose.ui.graphics.Color
import com.eyther.lumbridge.games.catrunner.domain.model.PowerDomain
import com.eyther.lumbridge.games.common.presentation.theme.GameColours

// It is always night on these roofs, whatever the phone is set to.
internal val Noir = GameColours(
    paper = Color(0xFF14101F),
    card = Color(0xFF251E38),
    ink = Color(0xFFF7EFE0),
    soft = Color(0xFFB5A9CC),
    main = Color(0xFFFFC94A),
    onMain = Color(0xFF1A1228),
    quiet = Color(0xFF362C50),
    line = Color(0xFF463A66),
    veil = Color(0xC70C0816),
)

internal val ComboColour = Color(0xFFFFC94A)
internal val PraiseColour = Color(0xFF7FE3C4)
internal val SoreColour = Color(0xFFFF9A8A)
internal val OutlineColour = Color(0xFF2A1B2E)
internal val FurColour = Color(0xFF0B0813)
internal val EyeColour = Color(0xFFFFE05A)
internal val PaleColour = Color(0xFFFFF6DC)
internal val GoldColour = Color(0xFFFFD65A)
internal val IceColour = Color(0xFFBFE9FF)
internal val DangerColour = Color(0xFFFF5C4A)

// Each power has its own, on the way, over the board and in the shop.
internal val PowerDomain.colour: Color
    get() = when (this) {
        PowerDomain.MAGNET -> Color(0xFF5B8CFF)
        PowerDomain.SHIELD -> Color(0xFF3DB9E8)
        PowerDomain.SPRINGS -> Color(0xFF6ACB5A)
        PowerDomain.DASH -> Color(0xFFFF8A3C)
    }
