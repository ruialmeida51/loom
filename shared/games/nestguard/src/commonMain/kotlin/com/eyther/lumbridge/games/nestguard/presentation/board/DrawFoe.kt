package com.eyther.lumbridge.games.nestguard.presentation.board

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawSprite
import com.eyther.lumbridge.games.nestguard.domain.battle.NestFoe
import com.eyther.lumbridge.games.nestguard.domain.model.BossDomain
import com.eyther.lumbridge.games.nestguard.domain.model.FoeKindDomain
import kotlin.math.abs
import kotlin.math.sin

private const val HOP = 3f
private const val BOSS_SCALE = 1.15f
private const val BAR_HEIGHT = 4f

internal fun DrawScope.drawFoe(
    sprites: SpriteSheet,
    foe: NestFoe,
    boss: BossDomain,
    at: Offset,
    seconds: Float,
) {
    val quickness = if (foe.kind == FoeKindDomain.SOCK) 9 else 5
    val hop = abs(sin(seconds * quickness + foe.step)) * HOP
    if (foe.slowed > 0) drawGlow(at = at, scale = if (foe.isBoss) 1.75f else 1f)
    drawSprite(
        sprite = sprites[foe.kind.sprite(boss)],
        at = at - Offset(x = 0f, y = hop),
        scale = if (foe.isBoss) BOSS_SCALE else 1f,
        tint = if (foe.flash > 0) Color.White else null,
    )
    if (foe.health < foe.fullHealth) drawHealth(foe = foe, at = at)
}

private fun DrawScope.drawGlow(at: Offset, scale: Float) = drawOval(
    color = LightColour,
    topLeft = Offset(x = at.x - 9 * scale, y = at.y + 8.5f * scale),
    size = Size(width = 18 * scale, height = 5 * scale),
    alpha = 0.6f,
)

private fun DrawScope.drawHealth(foe: NestFoe, at: Offset) {
    val width = if (foe.isBoss) 50f else 24f
    val corner = Offset(x = at.x - width / 2, y = at.y - if (foe.isBoss) 48 else 27)
    val left = (foe.health / foe.fullHealth).toFloat().coerceAtLeast(0f)
    val round = CornerRadius(BAR_HEIGHT / 2)
    drawRoundRect(
        color = InkColour,
        topLeft = corner,
        size = Size(width = width, height = BAR_HEIGHT),
        cornerRadius = round,
        alpha = 0.3f,
    )
    drawRoundRect(
        color = if (foe.isBoss) Color(0xFFC2483E) else Color(0xFF1E6B57),
        topLeft = corner,
        size = Size(width = width * left, height = BAR_HEIGHT),
        cornerRadius = round,
    )
}
