package com.eyther.lumbridge.games.upstairs.presentation.board

import androidx.compose.ui.graphics.Color
import com.eyther.lumbridge.games.upstairs.domain.model.HeroDomain
import com.eyther.lumbridge.games.upstairs.domain.model.RarityDomain

internal val Night = Color(0xFF0E1B1E)
internal val Ink = Color(0xFF14191B)
internal val Paper = Color(0xFFFBF3E1)
internal val Gold = Color(0xFFFFCF5C)
internal val DarkPane = Color(0xFF1F464B)
internal val Track = Color(0xFF0B1A1C)
internal val Raised = Color(0xFF26474C)
internal val Lifted = Color(0xFFE8674A)
internal val WallTop = Color(0xFF12343A)
internal val WallMiddle = Color(0xFF1F2328)
internal val WallBottom = Color(0xFF331A1B)
internal val PointsBlue = Color(0xFF2F6DB3)
internal val TimesRed = Color(0xFFC2503B)
internal val PointsBright = Color(0xFF95CBFF)
internal val TimesBright = Color(0xFFFFA08A)

// What a card of this suit is painted with.
internal val HeroDomain.colour: Color
    get() = when (this) {
        HeroDomain.MOSS -> Color(0xFF4F9145)
        HeroDomain.PIP -> Color(0xFF2B8C94)
        HeroDomain.WICK -> Color(0xFFC98716)
        HeroDomain.BRAM -> Color(0xFFC2503B)
    }

// The same, for letters on paper.
internal val HeroDomain.ink: Color
    get() = when (this) {
        HeroDomain.MOSS -> Color(0xFF2F6B2B)
        HeroDomain.PIP -> Color(0xFF17666D)
        HeroDomain.WICK -> Color(0xFF8E5B00)
        HeroDomain.BRAM -> Color(0xFFA33A28)
    }

internal val RarityDomain.colour: Color
    get() = when (this) {
        RarityDomain.COMMON -> Color(0xFF9FC4C6)
        RarityDomain.UNCOMMON -> Color(0xFF9BD67E)
        RarityDomain.RARE -> Color(0xFFFF9A86)
        RarityDomain.ODD -> Color(0xFFD3ADF2)
    }
