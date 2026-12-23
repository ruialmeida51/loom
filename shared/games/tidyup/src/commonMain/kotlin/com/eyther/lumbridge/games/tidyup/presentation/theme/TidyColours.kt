package com.eyther.lumbridge.games.tidyup.presentation.theme

import androidx.compose.ui.graphics.Color
import com.eyther.lumbridge.games.common.presentation.theme.GameColours
import com.eyther.lumbridge.games.tidyup.domain.model.RoomDomain

// Aunt Odile's parlour, by day and by candlelight.
internal val ParlourDay = GameColours(
    paper = Color(0xFFF3EBD8),
    card = Color(0xFFFFFBF0),
    ink = Color(0xFF22302A),
    soft = Color(0xFF5D665A),
    main = Color(0xFF2F6B4F),
    onMain = Color(0xFFFFFFFF),
    quiet = Color(0xFFE3DAC2),
    line = Color(0xFFD3CAB1),
    veil = Color(0xBD121E18),
)

internal val ParlourNight = GameColours(
    paper = Color(0xFF14201B),
    card = Color(0xFF22342C),
    ink = Color(0xFFF7EFDC),
    soft = Color(0xFFB4C2B4),
    main = Color(0xFF3E8A66),
    onMain = Color(0xFFFFFFFF),
    quiet = Color(0xFF31483D),
    line = Color(0xFF41594D),
    veil = Color(0xCC0A120E),
)

internal val InkColour = Color(0xFF2B2723)
internal val DeepWood = Color(0xFF14231E)
internal val CandleGlow = Color(0xD9FFD682)
internal val ChainColour = Color(0xFFFFE9A0)

// In the order of the rainbow, which is what tidy means on a shelf by colour.
internal val Rainbow = listOf(
    Color(0xFFC8402F),
    Color(0xFFDE7430),
    Color(0xFFE8A62C),
    Color(0xFFC9C04A),
    Color(0xFF7FA84A),
    Color(0xFF3E8F63),
    Color(0xFF2F8C97),
    Color(0xFF3F6FB5),
    Color(0xFF6A56A8),
    Color(0xFFA14C8E),
)

internal val OldPaint = listOf(
    Color(0xFF8E3B2E),
    Color(0xFF3E6B5A),
    Color(0xFFC08A35),
    Color(0xFF3D5A80),
    Color(0xFF7A4A6B),
    Color(0xFF5B6B3A),
    Color(0xFFA65E3A),
    Color(0xFF4A4458),
)

internal val ToyPaint = listOf(
    Color(0xFFFFD447),
    Color(0xFFF08DB0),
    Color(0xFF7CC9C0),
    Color(0xFF9BD65A),
    Color(0xFFB79BEA),
    Color(0xFFF79A5B),
)

/**
 * @param wall behind the cupboard, with [pattern] on it.
 * @param inside the dark at the back, and the floor.
 */
internal data class RoomColours(
    val wall: Color,
    val pattern: Color,
    val wood: Color,
    val inside: Color,
    val edge: Color,
)

internal val RoomDomain.colours: RoomColours
    get() = when (this) {
        RoomDomain.KITCHEN -> Kitchen
        RoomDomain.TOY_SHOP -> ToyShop
        RoomDomain.ODILE -> Odile
        RoomDomain.WITCH -> Witch
        RoomDomain.ARCADE -> Arcade
        RoomDomain.STUDY -> Study
        RoomDomain.SPARE_ROOM -> SpareRoom
    }

private val Kitchen = RoomColours(
    wall = Color(0xFFD9E4D2),
    pattern = Color(0xFFC4D4BE),
    wood = Color(0xFF7C5234),
    inside = Color(0xFF4A2E1E),
    edge = Color(0xFF93653F),
)
private val ToyShop = RoomColours(
    wall = Color(0xFFF7D9DF),
    pattern = Color(0xFFF0C6D0),
    wood = Color(0xFFC25B6A),
    inside = Color(0xFF5B2536),
    edge = Color(0xFFDB7D88),
)
private val Odile = RoomColours(
    wall = Color(0xFF3B2A4A),
    pattern = Color(0xFF332442),
    wood = Color(0xFF2F4A3E),
    inside = DeepWood,
    edge = Color(0xFF3F6353),
)
private val Witch = RoomColours(
    wall = Color(0xFF26352A),
    pattern = Color(0xFF1F2C23),
    wood = Color(0xFF4B3566),
    inside = Color(0xFF1E1430),
    edge = Color(0xFF694C8C),
)
private val Arcade = RoomColours(
    wall = Color(0xFF1C1F3F),
    pattern = Color(0xFF2A2F63),
    wood = Color(0xFF20707E),
    inside = Color(0xFF0E2230),
    edge = Color(0xFF39A0A8),
)
private val Study = RoomColours(
    wall = Color(0xFF3E5A52),
    pattern = Color(0xFF36504A),
    wood = Color(0xFF6E3B26),
    inside = Color(0xFF371C14),
    edge = Color(0xFF8A4D31),
)
private val SpareRoom = RoomColours(
    wall = Color(0xFFE9C9A9),
    pattern = Color(0xFFDDB994),
    wood = Color(0xFF4E6E8E),
    inside = Color(0xFF23384E),
    edge = Color(0xFF6388AB),
)
