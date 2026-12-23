package com.eyther.lumbridge.games.shedwar.presentation.board

import androidx.compose.ui.graphics.Color
import com.eyther.lumbridge.games.shedwar.domain.model.AgeDomain

/** The world behind the sheds in one age. */
internal class AgeColours(
    val skyTop: Color,
    val skyBottom: Color,
    val far: Color,
    val near: Color,
    val grass: Color,
    val soil: Color,
)

internal val AgeDomain.colours: AgeColours
    get() = when (this) {
        AgeDomain.STONE -> StoneColours
        AgeDomain.HAUNT -> HauntColours
        AgeDomain.PAWS -> PawsColours
        AgeDomain.ARCADE -> ArcadeColours
        AgeDomain.STARS -> StarsColours
    }

private val StoneColours = AgeColours(
    skyTop = Color(0xFFF6B77A),
    skyBottom = Color(0xFFFBE3B6),
    far = Color(0xFFC98B66),
    near = Color(0xFF9DAE62),
    grass = Color(0xFFB7C46E),
    soil = Color(0xFF9A6B45),
)
private val HauntColours = AgeColours(
    skyTop = Color(0xFF272349),
    skyBottom = Color(0xFF6B4A7E),
    far = Color(0xFF3B3160),
    near = Color(0xFF2E3448),
    grass = Color(0xFF4C5F52),
    soil = Color(0xFF3A3138),
)
private val PawsColours = AgeColours(
    skyTop = Color(0xFFA9DBF0),
    skyBottom = Color(0xFFE9F6E4),
    far = Color(0xFFA9D3A0),
    near = Color(0xFF7FBE78),
    grass = Color(0xFF8CC96E),
    soil = Color(0xFF8E6244),
)
private val ArcadeColours = AgeColours(
    skyTop = Color(0xFF150F38),
    skyBottom = Color(0xFF5B2478),
    far = Color(0xFF2C1F63),
    near = Color(0xFF3A2A80),
    grass = Color(0xFF4CC9D9),
    soil = Color(0xFF221A4C),
)
private val StarsColours = AgeColours(
    skyTop = Color(0xFF0B1430),
    skyBottom = Color(0xFF274C73),
    far = Color(0xFF1B3350),
    near = Color(0xFF7A8A3C),
    grass = Color(0xFF6E9A54),
    soil = Color(0xFF4A3A33),
)
