package com.eyther.lumbridge.games.nestguard.presentation.board

import androidx.compose.ui.graphics.Color
import com.eyther.lumbridge.games.nestguard.domain.model.RoomDomain

/** The colours of one room. */
internal data class RoomColours(
    val floor: Color,
    val pattern: Color,
    val road: Color,
    val edge: Color,
    val wall: Color,
    val spot: Color,
)

internal val RoomDomain.colours: RoomColours
    get() = when (this) {
        RoomDomain.KITCHEN -> Kitchen
        RoomDomain.LIVING_ROOM -> LivingRoom
        RoomDomain.ATTIC -> Attic
        RoomDomain.STAIRS -> Stairs
    }

private val Kitchen = RoomColours(
    floor = Color(0xFFF0DCC0),
    pattern = Color(0xFFE8CFAD),
    road = Color(0xFFFFF6E3),
    edge = Color(0xFFC6A477),
    wall = Color(0xFFCDE3DD),
    spot = Color(0xFF9A6A36),
)
private val LivingRoom = RoomColours(
    floor = Color(0xFFC9D8C5),
    pattern = Color(0xFFB9CBB5),
    road = Color(0xFFF7F4E8),
    edge = Color(0xFF7F9C84),
    wall = Color(0xFFDDE8D9),
    spot = Color(0xFF4E7256),
)
private val Attic = RoomColours(
    floor = Color(0xFFCFC7E2),
    pattern = Color(0xFFC1B7D8),
    road = Color(0xFFF6F2FC),
    edge = Color(0xFF9184B8),
    wall = Color(0xFFE2DCF0),
    spot = Color(0xFF66578F),
)
private val Stairs = RoomColours(
    floor = Color(0xFF3B3160),
    pattern = Color(0xFF332955),
    road = Color(0xFF9C8FCB),
    edge = Color(0xFF241A42),
    wall = Color(0xFF4A3E75),
    spot = Color(0xFFD9CFF5),
)
