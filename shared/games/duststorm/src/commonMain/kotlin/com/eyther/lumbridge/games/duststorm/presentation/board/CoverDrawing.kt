package com.eyther.lumbridge.games.duststorm.presentation.board

import androidx.compose.foundation.layout.size
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawSprite
import com.eyther.lumbridge.games.duststorm.domain.model.StormHeroDomain
import kotlin.math.cos
import kotlin.math.sin

private val SofaDark = Color(0xFF241B36)
private val SofaSeat = Color(0xFF4B2A6B)
private val CoverMiddle = Offset(x = 195f, y = 100f)
private val CoverEyes = listOf(
    NightGold,
    NightGold,
    Color(0xFFFF6B5B),
    Color(0xFFD9B8FF),
    Color(0xFFC6FF7A),
)

/** Where a night ends: under the sofa, with everybody else. */
internal fun DrawScope.drawUnderTheSofa(
    area: Rect,
    hero: StormHeroDomain,
    sprites: SpriteSheet,
) {
    drawRect(color = SofaDark, topLeft = area.topLeft, size = area.size)
    drawRoundRect(
        color = NightInk,
        topLeft = Offset(x = 24f, y = 44f),
        size = Size(width = 342f, height = 106f),
        cornerRadius = CornerRadius(20f),
    )
    drawRoundRect(
        color = SofaSeat,
        topLeft = Offset(x = 10f, y = 12f),
        size = Size(width = 370f, height = 54f),
        cornerRadius = CornerRadius(18f),
    )
    listOf(72f to 100f, 120f to 118f, 282f to 98f, 326f to 120f).forEachIndexed { index, place ->
        val (x, y) = place
        drawEyePair(at = Offset(x = x, y = y), size = 1.5f, colour = CoverEyes[index + 1])
    }
    drawSprite(sprite = sprites[hero.sprite], at = Offset(x = 195f, y = 108f), scale = 1.7f)
}

/** A small light, and everybody who came to look at it. */
internal fun DrawScope.drawCover(area: Rect, hero: StormHeroDomain, sprites: SpriteSheet) {
    drawRect(
        brush = Brush.radialGradient(
            0f to Color(0xFF7A4B3A),
            0.35f to Color(0xFF432A50),
            1f to NightInk,
            center = CoverMiddle,
            radius = 200f,
        ),
        topLeft = area.topLeft,
        size = area.size,
    )
    repeat(44) { index ->
        val angle = index * 2.4f
        val away = 88f + index % 6 * 25
        val at = CoverMiddle + Offset(x = cos(angle) * away * 1.15f, y = sin(angle) * away * 0.55f)
        drawEyePair(
            at = at,
            size = 0.8f + index % 4 * 0.22f,
            colour = CoverEyes[index % CoverEyes.size],
            alpha = 0.5f + index % 3 * 0.25f,
        )
    }
    val guests = listOf("ghosts_slow", "visitors_slow", "arcade_slow", "bunny")
    guests.forEachIndexed { index, name ->
        val side = if (index % 2 == 0) -1 else 1
        drawSprite(
            sprite = sprites[name],
            at = CoverMiddle + Offset(x = side * (72f + index / 2 * 62), y = 34f - index / 2 * 14),
            scale = 1.3f,
        )
    }
    drawSprite(sprite = sprites[hero.sprite], at = CoverMiddle, scale = 2f)
}

private fun DrawScope.drawEyePair(at: Offset, size: Float, colour: Color, alpha: Float = 1f) {
    for (side in listOf(-1, 1)) {
        drawOval(
            color = colour,
            topLeft = Offset(x = at.x + side * 4.5f * size - 2.3f * size, y = at.y - 3 * size),
            size = Size(width = 4.6f, height = 6f) * size,
            alpha = alpha,
        )
    }
}
