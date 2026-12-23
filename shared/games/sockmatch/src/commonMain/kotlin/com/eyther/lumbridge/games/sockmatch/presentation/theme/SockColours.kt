package com.eyther.lumbridge.games.sockmatch.presentation.theme

import androidx.compose.ui.graphics.Color
import com.eyther.lumbridge.games.common.presentation.theme.GameColours
import com.eyther.lumbridge.games.sockmatch.domain.model.SockKindDomain

// The launderette at night, and its pages in washed cotton.
internal val SockDay = GameColours(
    paper = Color(0xFFFBF1E6),
    card = Color(0xFFFFFFFF),
    ink = Color(0xFF2A1B33),
    soft = Color(0xFF6B5A70),
    main = Color(0xFFC2365C),
    onMain = Color(0xFFFFFFFF),
    quiet = Color(0xFFF0E0DA),
    line = Color(0xFFE2D0CF),
    veil = Color(0xBD1E102C),
)

internal val SockNight = GameColours(
    paper = Color(0xFF1D1226),
    card = Color(0xFF312040),
    ink = Color(0xFFFBF1E6),
    soft = Color(0xFFCDB9D2),
    main = Color(0xFFC2365C),
    onMain = Color(0xFFFFFFFF),
    quiet = Color(0xFF463054),
    line = Color(0xFF5A4468),
    veil = Color(0xCC120A1C),
)

internal val InkColour = Color(0xFF2B2723)
internal val GoldColour = Color(0xFFFFD65A)
internal val PinkColour = Color(0xFFFFD3E1)
internal val NeonColour = Color(0xFFFF5C93)
internal val RaspberryColour = Color(0xFFC2365C)
internal val RopeColour = Color(0xFFF4E2C6)
internal val WallTop = Color(0xFF2C1B49)
internal val WallBottom = Color(0xFFB8496E)

// The two wool colours of each kind, for scraps and for the drums.
internal val SockKindDomain.wool: List<Color>
    get() = when (this) {
        SockKindDomain.STRIPES -> listOf(Color(0xFFE0503F), Color(0xFFFFF1DE))
        SockKindDomain.GHOSTS -> listOf(Color(0xFF8A63C2), Color(0xFFFFFFFF))
        SockKindDomain.BATS -> listOf(Color(0xFFF2B632), Color(0xFF2B2340))
        SockKindDomain.PUMPKINS -> listOf(Color(0xFF2F6B4F), Color(0xFFF47B3C))
        SockKindDomain.CATS -> listOf(Color(0xFFF08DB0), Color(0xFF2B2340))
        SockKindDomain.FROGS -> listOf(Color(0xFFB9DB6B), Color(0xFF3E8E41))
        SockKindDomain.DUCKS -> listOf(Color(0xFF9BD1F2), Color(0xFFFFD447))
        SockKindDomain.HEARTS -> listOf(Color(0xFF3F78C9), Color(0xFFFF6F91))
        SockKindDomain.ALIENS -> listOf(Color(0xFF1F2233), Color(0xFF8CF25A))
        SockKindDomain.SAUCERS -> listOf(Color(0xFF1E9AA0), Color(0xFFE6EEF5))
        SockKindDomain.PIRATE -> listOf(Color(0xFF7A2238), Color(0xFFF4EBDD))
        SockKindDomain.FISH -> listOf(Color(0xFFF47B3C), Color(0xFFFFF1DE))
        SockKindDomain.EGGS -> listOf(Color(0xFF6B4430), Color(0xFFFFD9A0))
        SockKindDomain.POPCORN -> listOf(Color(0xFFF4EBDD), Color(0xFFE0503F))
    }
