package com.eyther.lumbridge.games.upstairs.presentation.board

import androidx.compose.ui.graphics.Color
import com.eyther.lumbridge.games.upstairs.domain.model.DoorDomain
import com.eyther.lumbridge.games.upstairs.domain.model.SuitDomain

internal val Night = Color(0xFF0E1B1E)
internal val Ink = Color(0xFF0A1113)
internal val Paper = Color(0xFFF3EBDC)
internal val Gold = Color(0xFFEBC25A)
internal val DarkPane = Color(0xFF1D3236)
internal val ShieldBlue = Color(0xFF9FD8FF)
internal val HurtRed = Color(0xFFFF7A66)
internal val GrowGreen = Color(0xFFB4E07A)
internal val SpellLilac = Color(0xFFC7A6E8)
internal val BurnOrange = Color(0xFFFF9A4D)

/** @param bright is the one that can be read on the dark. */
internal data class SuitColours(val card: Color, val bright: Color)

internal val SuitDomain.colours: SuitColours
    get() = when (this) {
        SuitDomain.TEA -> Tea
        SuitDomain.PRICKLE -> Prickle
        SuitDomain.LIGHT -> Light
        SuitDomain.SWEEP -> Sweep
        SuitDomain.FLUFF -> Fluff
    }

private val Tea = SuitColours(card = Color(0xFF2F8F8C), bright = Color(0xFF62C9C4))
private val Prickle = SuitColours(card = Color(0xFF6C9E3F), bright = Color(0xFFA6D66A))
private val Light = SuitColours(card = Color(0xFFD79B2C), bright = Color(0xFFEBC25A))
private val Sweep = SuitColours(card = Color(0xFFC2523A), bright = Color(0xFFF08A6E))
private val Fluff = SuitColours(card = Color(0xFF5D5868), bright = Color(0xFFB8B2C4))

internal data class WallColours(val wall: Color, val pattern: Color, val floor: Color)

/** Every floor has its own wallpaper. After the attic they come round again. */
internal fun wallColours(floor: Int): WallColours = Walls[floor % Walls.size]

private val Walls = listOf(
    WallColours(
        wall = Color(0xFF17383B),
        pattern = Color(0xFF1D4447),
        floor = Color(0xFF4A2A25),
    ),
    WallColours(
        wall = Color(0xFF3A1D30),
        pattern = Color(0xFF47253B),
        floor = Color(0xFF33201F),
    ),
    WallColours(
        wall = Color(0xFF1C2342),
        pattern = Color(0xFF252D52),
        floor = Color(0xFF2D2230),
    ),
    WallColours(
        wall = Color(0xFF0E1512),
        pattern = Color(0xFF17221C),
        floor = Color(0xFF1F1A1E),
    ),
)

internal val DoorDomain.colour: Color
    get() = when (this) {
        DoorDomain.PLAIN -> Color(0xFF8A5A44)
        DoorDomain.BREATHING -> Color(0xFFA33A34)
        DoorDomain.TEA -> Color(0xFF3E8E8A)
        DoorDomain.COFFIN -> Color(0xFFC99A35)
        DoorDomain.WORKBENCH -> Color(0xFF7A6AA0)
        DoorDomain.SWAP_TABLE -> Color(0xFF5B7FA8)
        DoorDomain.AJAR -> Color(0xFF4C5A60)
        DoorDomain.BOSS -> Color(0xFFE8674A)
    }
