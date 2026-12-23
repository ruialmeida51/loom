package com.eyther.lumbridge.games.duststorm.presentation.board

import androidx.compose.foundation.layout.size
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteStamps
import com.eyther.lumbridge.games.duststorm.domain.StormTuning
import com.eyther.lumbridge.games.duststorm.domain.model.StormKindDomain
import com.eyther.lumbridge.games.duststorm.domain.night.StormFoe
import com.eyther.lumbridge.games.duststorm.domain.night.StormNight
import com.eyther.lumbridge.games.duststorm.domain.night.StormWay
import kotlin.math.abs
import kotlin.math.sin

private const val LIT = 90f
private const val BOSS_SIZE = 1.55f
private const val HERO_SIZE = 1.25f
private const val BLINK = 0.035f
private const val HERO_LEAN = 7f
private const val CHARGE_LENGTH = 215f

private class Eyes(val apart: Float, val up: Float, val size: Float)

private val StormKindDomain.eyes: Eyes
    get() = when (this) {
        StormKindDomain.SLOW -> Eyes(apart = 4f, up = 7f, size = 2.1f)
        StormKindDomain.QUICK -> Eyes(apart = 3.1f, up = 7f, size = 1.7f)
        StormKindDomain.HEAVY -> Eyes(apart = 4.2f, up = 6f, size = 2.2f)
        StormKindDomain.ZIGZAG -> Eyes(apart = 2.8f, up = 4f, size = 1.7f)
    }

private val StormFoe.hop: Float
    get() = abs(sin(age * if (kind == StormKindDomain.QUICK) 9 else 6)) * if (boss == null) 3 else 6

private val StormFoe.size: Float get() = if (crowned) StormTuning.CROWNED_SIZE else 1f

/** Everyone who walks, the furthest away first. */
internal fun DrawScope.drawCrowd(
    night: StormNight,
    view: StormView,
    stamps: SpriteStamps,
    seconds: Float,
) {
    val (behind, before) = night.foes
        .filter { foe -> view.shows(view.place(foe.x, foe.y)) }
        .sortedBy { foe -> foe.y }
        .partition { foe -> foe.y <= night.y }
    behind.forEach { foe -> drawFoe(foe, view.place(foe.x, foe.y), stamps) }
    drawHero(night = night, stamps = stamps, seconds = seconds)
    before.forEach { foe -> drawFoe(foe, view.place(foe.x, foe.y), stamps) }
}

private fun DrawScope.drawFoe(foe: StormFoe, at: Offset, stamps: SpriteStamps) {
    val name = foe.boss?.sprite ?: foe.company.sprite(foe.kind)
    val size = if (foe.boss == null) foe.size else BOSS_SIZE
    foe.aim?.let { aim ->
        if (foe.charging) {
            drawLine(
                color = LifeRed,
                start = at,
                end = at + Offset(x = aim.x, y = aim.y) * CHARGE_LENGTH,
                strokeWidth = 46f,
                cap = StrokeCap.Round,
                alpha = 0.4f,
            )
        }
    }
    if (foe.crowned) {
        drawOval(
            color = NightGold,
            topLeft = at - Offset(x = 30f, y = 26f),
            size = Size(width = 60f, height = 56f),
            alpha = 0.42f,
        )
    }
    with(stamps) {
        stamp(
            name = name,
            at = at - Offset(x = 0f, y = foe.hop),
            scale = size,
            tint = if (foe.hurt) Color.White else null,
        )
    }
}

private fun DrawScope.drawHero(night: StormNight, stamps: SpriteStamps, seconds: Float) {
    val way = night.walking
    val going = way != StormWay.Still
    val blinks = night.isSafe && sin(seconds * 40) > 0.3f
    with(stamps) {
        stamp(
            name = night.progress.hero.sprite,
            at = HeroPlace - Offset(x = 0f, y = if (going) abs(sin(seconds * 11)) * 4 else 0f),
            scale = HERO_SIZE,
            turn = if (going) sin(seconds * 11) * HERO_LEAN else 0f,
            alpha = if (blinks) 0.45f else 1f,
            flip = way.x < 0,
        )
    }
}

/** In the dark there is little more to see of them. */
internal fun DrawScope.drawEyes(night: StormNight, view: StormView) {
    for (foe in night.foes) {
        val place = view.place(foe.x, foe.y - foe.hop)
        val away = (place - HeroPlace).getDistance()
        val blinks = foe.age * 0.37f % 1 < BLINK
        if (foe.boss != null || foe.hurt || away < LIT || blinks || !view.shows(place)) continue
        val eyes = foe.kind.eyes
        val size = Size(width = eyes.size * 2, height = eyes.size * 2.5f) * foe.size
        val alpha = ((away - LIT) / LIT).coerceIn(0.2f, 1f) * foe.age.coerceAtMost(1f)
        for (side in listOf(-1, 1)) {
            drawOval(
                color = if (foe.crowned) NightGoldLight else foe.company.eyes,
                topLeft = Offset(
                    x = place.x + side * eyes.apart * foe.size - size.width / 2,
                    y = place.y - eyes.up * foe.size - size.height / 2,
                ),
                size = size,
                alpha = alpha,
            )
        }
    }
}

/** The big ones, who can be seen from anywhere. */
internal fun DrawScope.drawCrowns(night: StormNight, view: StormView, stamps: SpriteStamps) {
    for (foe in night.foes) {
        val place = view.place(foe.x, foe.y)
        if (!foe.crowned || !view.shows(place)) continue
        with(stamps) {
            stamp(name = "gear_crown", at = place - Offset(x = 0f, y = 27f + foe.hop), scale = 0.9f)
        }
        drawBar(
            corner = place + Offset(x = -22f, y = 26f),
            size = Size(width = 44f, height = 5f),
            part = foe.life / foe.mostLife,
            colour = NightGold,
        )
    }
}

internal fun DrawScope.drawLife(night: StormNight) {
    val part = night.progress.life / night.rules.mostLife
    drawBar(
        corner = HeroPlace + Offset(x = -30f, y = 27f),
        size = Size(width = 60f, height = 8f),
        part = part,
        colour = if (part > 0.35f) LifeGreen else LifeRed,
    )
}

private fun DrawScope.drawBar(corner: Offset, size: Size, part: Float, colour: Color) {
    val round = CornerRadius(size.height / 2)
    drawRoundRect(
        color = Color.Black,
        topLeft = corner,
        size = size,
        cornerRadius = round,
        alpha = 0.55f,
    )
    drawRoundRect(
        color = colour,
        topLeft = corner + Offset(x = 1f, y = 1f),
        size = Size(
            width = (size.width - 2) * part.coerceIn(0f, 1f),
            height = size.height - 2,
        ),
        cornerRadius = round,
    )
}
