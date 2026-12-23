package com.eyther.lumbridge.games.nestguard.presentation.board

import androidx.compose.ui.graphics.Color
import com.eyther.lumbridge.games.nestguard.domain.NestTuning
import com.eyther.lumbridge.games.nestguard.domain.model.HeroDomain
import com.eyther.lumbridge.games.nestguard.domain.model.RoomDomain

/** The colours of one room. */
internal data class RoomColours(
    val floor: Color,
    val pattern: Color,
    val road: Color,
    val edge: Color,
    val wall: Color,
    val skirting: Color,
)

internal val RoomDomain.colours: RoomColours
    get() = when (this) {
        RoomDomain.KITCHEN -> Kitchen
        RoomDomain.LIVING_ROOM -> LivingRoom
        RoomDomain.ATTIC -> Attic
    }

// The stairs at night. A new colour of dark every ten floors.
internal fun nightColours(floor: Int): RoomColours =
    Nights[(floor - 1) / NestTuning.FLOORS_PER_LANDING % Nights.size]

internal val HeroDomain.colour: Color
    get() = when (this) {
        HeroDomain.PIP -> Color(0xFF2A7C7C)
        HeroDomain.MOSS -> Color(0xFF3B7737)
        HeroDomain.WICK -> Color(0xFF8A6210)
        HeroDomain.BRAM -> Color(0xFF9A3A31)
    }

internal val InkColour = Color(0xFF2B2723)
internal val ReadyColour = Color(0xFFF2B01E)
internal val LightColour = Color(0xFFFFD75E)

private val Kitchen = RoomColours(
    floor = Color(0xFFF3E3CC),
    pattern = Color(0xFFEAD6BA),
    road = Color(0xFFFFF8EA),
    edge = Color(0xFFCDB48F),
    wall = Color(0xFF8FB7B0),
    skirting = Color(0xFFF7F1E4),
)
private val LivingRoom = RoomColours(
    floor = Color(0xFFD9C1A0),
    pattern = Color(0xFFCFB48F),
    road = Color(0xFFF6F3E8),
    edge = Color(0xFF8FA895),
    wall = Color(0xFFB9CBBE),
    skirting = Color(0xFFF7F3E8),
)
private val Attic = RoomColours(
    floor = Color(0xFFD6D0E4),
    pattern = Color(0xFFC9C1DB),
    road = Color(0xFFF5F1FB),
    edge = Color(0xFFA296C2),
    wall = Color(0xFF8E83AE),
    skirting = Color(0xFFEDE9F5),
)
private val Nights = listOf(
    RoomColours(
        floor = Color(0xFF3A2F5E),
        pattern = Color(0xFF332954),
        road = Color(0xFF8D7FC0),
        edge = Color(0xFF5B4C93),
        wall = Color(0xFF241A42),
        skirting = Color(0xFF4B3D7C),
    ),
    RoomColours(
        floor = Color(0xFF1F4A50),
        pattern = Color(0xFF1A4147),
        road = Color(0xFF6FB3AE),
        edge = Color(0xFF34767A),
        wall = Color(0xFF122E36),
        skirting = Color(0xFF2C666B),
    ),
    RoomColours(
        floor = Color(0xFF5A2A44),
        pattern = Color(0xFF50243C),
        road = Color(0xFFD08AA4),
        edge = Color(0xFF8C4767),
        wall = Color(0xFF351629),
        skirting = Color(0xFF75395A),
    ),
    RoomColours(
        floor = Color(0xFF4A3A22),
        pattern = Color(0xFF41321D),
        road = Color(0xFFC9A66A),
        edge = Color(0xFF7F6433),
        wall = Color(0xFF2B2012),
        skirting = Color(0xFF6A5229),
    ),
)
