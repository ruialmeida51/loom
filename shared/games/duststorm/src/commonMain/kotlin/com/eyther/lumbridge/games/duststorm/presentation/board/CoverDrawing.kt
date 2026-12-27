package com.eyther.lumbridge.games.duststorm.presentation.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawPixels
import com.eyther.lumbridge.games.duststorm.domain.model.StormHeroDomain
import kotlin.math.cos
import kotlin.math.sin

private const val COVER_PIXEL = 1.7f
private const val SOFA_PIXEL = 2.2f
private val SofaDark = Color(0xFF241B36)
private val SofaSeat = Color(0xFF6B3A7A)
private val SofaEdge = Color(0xFF8C5A9A)
private val CoverMiddle = Offset(x = 195f, y = 100f)
private val CoverEyes = listOf(
    NightGold,
    NightGold,
    Color(0xFFFF6B5B),
    Color(0xFFD9B8FF),
    Color(0xFFC6FF7A),
)
internal val CoverGuests = listOf(
    "foe_ghosts_slow_0" to Offset(x = 112f, y = 122f),
    "foe_visitors_slow_0" to Offset(x = 280f, y = 124f),
    "foe_leftovers_heavy_0" to Offset(x = 56f, y = 150f),
    "foe_crawlers_heavy_0" to Offset(x = 336f, y = 152f),
    "foe_dust_slow_0" to Offset(x = 84f, y = 66f),
    "foe_leftovers_slow_0" to Offset(x = 306f, y = 66f),
)
private val SofaEyes = listOf(72f to 100f, 120f to 118f, 282f to 98f, 326f to 120f)

/** Where a night ends: under the sofa, with everybody else. */
internal fun DrawScope.drawUnderTheSofa(
    area: Rect,
    hero: StormHeroDomain,
    sprites: PixelSheet,
) {
    drawRect(color = SofaDark, topLeft = area.topLeft, size = area.size)
    drawRect(
        color = NightInk,
        topLeft = Offset(x = 24f, y = 44f),
        size = Size(width = 342f, height = 106f),
    )
    drawRect(
        color = SofaSeat,
        topLeft = Offset(x = 10f, y = 12f),
        size = Size(width = 370f, height = 54f),
    )
    drawRect(
        color = SofaEdge,
        topLeft = Offset(x = 10f, y = 12f),
        size = Size(width = 370f, height = 6f),
    )
    SofaEyes.forEachIndexed { index, (x, y) ->
        drawEyePair(at = Offset(x = x, y = y), size = 1.5f, colour = CoverEyes[index + 1])
    }
    val sprite = sprites[hero.sprite]
    drawPixels(
        sheet = sprites,
        sprite = sprite,
        at = Offset(x = 195f, y = 150f),
        scale = minOf(SOFA_PIXEL, HERO_HEIGHT / sprite.size.height),
    )
}

/** A small light, and everybody who came to look at it. */
internal fun DrawScope.drawCover(area: Rect, hero: StormHeroDomain, sprites: PixelSheet) {
    val floor = sprites["floor_living_room_night"]
    val side = floor.size.width * COVER_PIXEL
    repeat(2) { index ->
        drawPixels(
            sheet = sprites,
            sprite = floor,
            at = area.topLeft + Offset(x = index * side, y = 0f),
            scale = COVER_PIXEL,
        )
    }
    drawRect(brush = CoverLight, topLeft = area.topLeft, size = area.size)
    repeat(44) { index ->
        val angle = index * 2.4f
        val away = 108f + index % 6 * 22
        val at = CoverMiddle + Offset(x = cos(angle) * away * 1.15f, y = sin(angle) * away * 0.55f)
        drawEyePair(
            at = at,
            size = 0.8f + index % 4 * 0.22f,
            colour = CoverEyes[index % CoverEyes.size],
            alpha = 0.5f + index % 3 * 0.25f,
        )
    }
    for ((name, place) in CoverGuests) {
        drawPixels(
            sheet = sprites,
            sprite = sprites[name],
            at = place,
            scale = COVER_PIXEL,
            flip = place.x > CoverMiddle.x,
        )
    }
    val sprite = sprites[hero.sprite]
    drawPixels(
        sheet = sprites,
        sprite = sprite,
        at = CoverMiddle + Offset(x = 0f, y = HERO_HEIGHT / 2),
        scale = minOf(COVER_HERO_PIXEL, HERO_HEIGHT / sprite.size.height),
    )
}

private const val HERO_HEIGHT = 100f
private const val COVER_HERO_PIXEL = 2.6f

// In steps, like everything else that is drawn here.
private val CoverLight = Brush.radialGradient(
    0f to Color(0x66FFC460),
    0.28f to Color(0x66FFC460),
    0.28f to Color(0x33FFA850),
    0.46f to Color(0x33FFA850),
    0.46f to Color(0x55120C1E),
    0.68f to Color(0x55120C1E),
    0.68f to Color(0xAA120C1E),
    1f to Color(0xAA120C1E),
    center = CoverMiddle,
    radius = 230f,
)

private fun DrawScope.drawEyePair(at: Offset, size: Float, colour: Color, alpha: Float = 1f) {
    for (side in listOf(-1, 1)) {
        drawRect(
            color = colour,
            topLeft = Offset(x = at.x + side * 4.5f * size - 2 * size, y = at.y - 3 * size),
            size = Size(width = 4f, height = 6f) * size,
            alpha = alpha,
        )
    }
}
