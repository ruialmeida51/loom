package com.eyther.lumbridge.games.duststorm.presentation.board

import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.eyther.lumbridge.games.duststorm.domain.StormTuning
import com.eyther.lumbridge.games.duststorm.domain.model.StormHeroDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormKindDomain
import com.eyther.lumbridge.games.duststorm.domain.night.StormFoe
import com.eyther.lumbridge.games.duststorm.domain.night.StormNight
import com.eyther.lumbridge.games.duststorm.domain.night.StormWay
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

private const val LIT = 90f
private const val STEPS_A_SECOND = 6f
private const val HERO_STEPS_A_SECOND = 9f
private const val BLINK = 0.035f
private const val CHARGE_LENGTH = 215f
private const val FATIMA_PIXEL = 1f
private const val HERO_FEET = 24f
private val Frozen = Color(0xFF8FD0FF)

// Half of what is between their eyes. The place of the eyes is on the sheet.
private val StormKindDomain.eyesApart: Float
    get() = when (this) {
        StormKindDomain.SLOW, StormKindDomain.HEAVY, StormKindDomain.WALL -> 4.5f
        StormKindDomain.QUICK, StormKindDomain.RUNNER, StormKindDomain.ZIGZAG -> 3f
    }

private val StormFoe.hop: Float
    get() = when {
        boss == null -> 0f
        else -> abs(sin(age * STEPS_A_SECOND)) * 6
    }

private val StormFoe.size: Float
    get() = StormSprites.PIXEL * if (crowned) StormTuning.CROWNED_SIZE else 1f

private val StormFoe.frame: Int get() = (age * STEPS_A_SECOND).toInt() % 2

/** Everyone who walks, the furthest away first. */
internal fun DrawScope.drawCrowd(
    night: StormNight,
    view: StormView,
    sprites: StormSprites,
    seconds: Float,
) {
    val (behind, before) = night.foes
        .filter { foe -> view.shows(view.place(foe.x, foe.y)) }
        .sortedBy { foe -> foe.y }
        .partition { foe -> foe.y <= night.y }
    behind.forEach { foe -> drawFoe(foe, night, view.place(foe.x, foe.y), sprites) }
    drawHero(night = night, sprites = sprites, seconds = seconds)
    before.forEach { foe -> drawFoe(foe, night, view.place(foe.x, foe.y), sprites) }
}

private fun DrawScope.drawFoe(
    foe: StormFoe,
    night: StormNight,
    at: Offset,
    sprites: StormSprites,
) {
    if (foe.charging) drawCharge(foe, at)
    if (foe.crowned) {
        drawOval(
            color = NightGold,
            topLeft = at - Offset(x = 34f, y = 28f),
            size = Size(width = 68f, height = 60f),
            alpha = 0.42f,
        )
    }
    val sprite = foe.boss?.let(sprites::boss) ?: sprites.foe(foe)[foe.frame]
    val shadow = if (foe.boss == null) sprites.shadow else sprites.bigShadow
    val feet = Offset(x = 0f, y = (sprite.size.height - sprite.anchor.y) * foe.size)
    val place = at - Offset(x = 0f, y = foe.hop)
    val flip = foe.looksLeft(night)
    with(sprites) {
        draw(sprite = shadow, at = at + feet, scale = foe.size)
        draw(
            sprite = sprite,
            at = place,
            scale = foe.size,
            flip = flip,
            tint = if (foe.hurt) Color.White else null,
        )
        if (foe.stopped || night.isStopped) {
            draw(
                sprite = sprite,
                at = place,
                scale = foe.size,
                alpha = 0.5f,
                flip = flip,
                tint = Frozen,
            )
        }
    }
}

// Where a boss is about to run, before it does.
private fun DrawScope.drawCharge(foe: StormFoe, at: Offset) {
    val aim = foe.aim ?: return
    drawLine(
        color = LifeRed,
        start = at,
        end = at + Offset(x = aim.x, y = aim.y) * CHARGE_LENGTH,
        strokeWidth = 46f,
        alpha = 0.4f,
    )
}

private fun StormFoe.looksLeft(night: StormNight): Boolean =
    if (kind == StormKindDomain.RUNNER) way.x < 0 else x > night.x

private fun DrawScope.drawHero(night: StormNight, sprites: StormSprites, seconds: Float) {
    val going = night.walking != StormWay.Still
    val blinks = night.isSafe && sin(seconds * 40) > 0.3f
    val frame = if (going) (seconds * HERO_STEPS_A_SECOND).toInt() % 2 else 0
    val feet = HeroPlace + Offset(x = 0f, y = HERO_FEET)
    with(sprites) {
        draw(sprite = shadow, at = feet, scale = 2f)
        draw(
            sprite = hero[frame],
            at = feet,
            // She is drawn from the side and in full, so she needs more pixels than the others.
            scale = if (night.progress.hero == StormHeroDomain.FATIMA) {
                FATIMA_PIXEL
            } else {
                StormSprites.PIXEL
            },
            alpha = if (blinks) 0.45f else 1f,
            flip = cos(night.facing) < 0,
        )
    }
}

/** In the dark there is little more to see of them. */
internal fun DrawScope.drawEyes(night: StormNight, view: StormView, sprites: StormSprites) {
    for (foe in night.foes) {
        val at = view.place(foe.x, foe.y)
        val away = (at - HeroPlace).getDistance()
        val blinks = foe.age * 0.37f % 1 < BLINK
        if (foe.boss != null || foe.hurt || away < LIT || blinks || !view.shows(at)) continue
        val sprite = sprites.foe(foe)[foe.frame]
        val across = (sprite.mark.x - sprite.anchor.x) * foe.size
        val middle = at + Offset(
            x = if (foe.looksLeft(night)) -across else across,
            y = (sprite.mark.y - sprite.anchor.y) * foe.size,
        )
        val size = Size(width = 2f, height = 3f) * foe.size
        val alpha = ((away - LIT) / LIT).coerceIn(0.2f, 1f) * foe.age.coerceAtMost(1f)
        for (side in EyeSides) {
            val apart = side * foe.kind.eyesApart * foe.size / StormSprites.PIXEL
            drawRect(
                color = if (foe.crowned) NightGoldLight else foe.company.eyes,
                topLeft = middle + Offset(x = apart - size.width / 2, y = -size.height / 2),
                size = size,
                alpha = alpha,
            )
        }
    }
}

private val EyeSides = listOf(-1, 1)

/** The big ones, who can be seen from anywhere. */
internal fun DrawScope.drawCrowns(night: StormNight, view: StormView, sprites: StormSprites) {
    for (foe in night.foes) {
        val place = view.place(foe.x, foe.y)
        if (!foe.crowned || !view.shows(place)) continue
        with(sprites) { draw(sprite = crown, at = place - Offset(x = 0f, y = 30f)) }
        drawBar(
            corner = place + Offset(x = -22f, y = 34f),
            size = Size(width = 44f, height = 6f),
            part = foe.life / foe.mostLife,
            colour = NightGold,
        )
    }
}

internal fun DrawScope.drawLife(night: StormNight) {
    val part = night.progress.life / night.rules.mostLife
    drawBar(
        corner = HeroPlace + Offset(x = -30f, y = 31f),
        size = Size(width = 60f, height = 8f),
        part = part,
        colour = if (part > 0.35f) LifeGreen else LifeRed,
    )
}

private fun DrawScope.drawBar(corner: Offset, size: Size, part: Float, colour: Color) {
    drawRect(color = NightInk, topLeft = corner, size = size)
    drawRect(
        color = colour,
        topLeft = corner + Offset(x = 1.5f, y = 1.5f),
        size = Size(
            width = (size.width - 3) * part.coerceIn(0f, 1f),
            height = size.height - 3,
        ),
    )
}
