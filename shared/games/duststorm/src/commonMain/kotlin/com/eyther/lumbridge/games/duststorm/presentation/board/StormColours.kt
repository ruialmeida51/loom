package com.eyther.lumbridge.games.duststorm.presentation.board

import androidx.compose.ui.graphics.Color
import com.eyther.lumbridge.games.duststorm.domain.model.StormCompanyDomain

internal val NightInk = Color(0xFF120C1E)
internal val NightGold = Color(0xFFF2B84B)
internal val NightGoldLight = Color(0xFFFFD65A)
internal val NightPaper = Color(0xFFF6F0E4)
internal val NightCream = Color(0xFFFFF1C9)
internal val LifeGreen = Color(0xFF7FD98B)
internal val LifeRed = Color(0xFFFF6257)
internal val PartyColours = listOf(
    Color(0xFFD9594C),
    Color(0xFFEDBB45),
    Color(0xFF6DAE7A),
    Color(0xFF5B86C4),
    Color(0xFF8C7BC0),
    Color(0xFFE790AA),
)

// How the eyes of each kind of company shine in the dark.
internal val StormCompanyDomain.eyes: Color
    get() = when (this) {
        StormCompanyDomain.DUST -> Color(0xFFFFC24D)
        StormCompanyDomain.GHOSTS -> Color(0xFFD9B8FF)
        StormCompanyDomain.ARCADE -> Color(0xFFFF7FAF)
        StormCompanyDomain.VISITORS -> Color(0xFFC6FF7A)
        StormCompanyDomain.LEFTOVERS -> Color(0xFFFFF0D2)
        StormCompanyDomain.CRAWLERS -> Color(0xFF8FF0C8)
    }

internal val StormCompanyDomain.scraps: List<Color>
    get() = when (this) {
        StormCompanyDomain.DUST ->
            listOf(Color(0xFF8D84A3), Color(0xFF5E5672), Color(0xFFC9C2D6))
        StormCompanyDomain.GHOSTS ->
            listOf(Color(0xFFDCD6F2), Color(0xFF8F69C0), Color(0xFFE3702F))
        StormCompanyDomain.ARCADE ->
            listOf(Color(0xFF4CC38A), Color(0xFFF0568C), Color(0xFF54B7F0))
        StormCompanyDomain.VISITORS ->
            listOf(Color(0xFFA6DE6B), Color(0xFF9AA3BD), Color(0xFFFF6B5B))
        StormCompanyDomain.LEFTOVERS ->
            listOf(Color(0xFFD9443C), Color(0xFFF0B848), Color(0xFF7FB548))
        StormCompanyDomain.CRAWLERS ->
            listOf(Color(0xFFC98FB2), Color(0xFF2F8F7A), Color(0xFFF2C14E))
    }
