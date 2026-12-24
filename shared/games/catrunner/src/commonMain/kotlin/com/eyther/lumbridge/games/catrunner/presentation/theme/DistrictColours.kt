package com.eyther.lumbridge.games.catrunner.presentation.theme

import androidx.compose.ui.graphics.Color
import com.eyther.lumbridge.games.catrunner.domain.model.DistrictDomain

// What shines in the windows. Empty leaves it to the light.
internal val DistrictDomain.windows: List<Color>
    get() = when (this) {
        DistrictDomain.HAUNTED -> listOf(Color(0xFFB9F28A), Color(0xFFC9A6FF))
        DistrictDomain.ARCADE, DistrictDomain.MARKET ->
            listOf(Color(0xFFFF6FB5), Color(0xFF6FE3F2), Color(0xFFFFE05A))
        DistrictDomain.SPACE -> listOf(Color(0xFFA6F2FF))
        DistrictDomain.OLD_TOWN, DistrictDomain.FILM, DistrictDomain.GARDENS,
        DistrictDomain.HARBOUR, DistrictDomain.SNOW,
        -> emptyList()
    }
