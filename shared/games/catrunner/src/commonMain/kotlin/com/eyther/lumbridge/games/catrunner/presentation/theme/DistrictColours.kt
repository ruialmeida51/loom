package com.eyther.lumbridge.games.catrunner.presentation.theme

import androidx.compose.ui.graphics.Color
import com.eyther.lumbridge.games.catrunner.domain.model.DistrictDomain

// Colours a district brings along. Null leaves it to the hour.
internal val DistrictDomain.trim: Color?
    get() = when (this) {
        DistrictDomain.OLD_TOWN -> null
        DistrictDomain.HAUNTED -> Color(0xFF8CF25A)
        DistrictDomain.ARCADE -> Color(0xFFFF4FA0)
        DistrictDomain.SPACE -> Color(0xFF6FE3F2)
        DistrictDomain.FILM -> Color(0xFFFFE27A)
    }

internal val DistrictDomain.windows: List<Color>
    get() = when (this) {
        DistrictDomain.OLD_TOWN, DistrictDomain.FILM -> emptyList()
        DistrictDomain.HAUNTED -> listOf(Color(0xFFB9F28A), Color(0xFFC9A6FF))
        DistrictDomain.ARCADE ->
            listOf(Color(0xFFFF6FB5), Color(0xFF6FE3F2), Color(0xFFFFE05A))
        DistrictDomain.SPACE -> listOf(Color(0xFFA6F2FF))
    }
