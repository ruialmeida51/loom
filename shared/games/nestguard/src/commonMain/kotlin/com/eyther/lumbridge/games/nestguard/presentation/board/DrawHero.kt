package com.eyther.lumbridge.games.nestguard.presentation.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawSprite
import com.eyther.lumbridge.games.nestguard.domain.model.GearDomain
import com.eyther.lumbridge.games.nestguard.domain.model.GearSlotDomain
import com.eyther.lumbridge.games.nestguard.domain.model.HeroDomain

private const val LEAN = -6f
private const val SWING = 29f
private const val CHARM_SCALE = 0.8f

/**
 * A hero and everything they wear.
 *
 * @param kick from 1, just after a go, down to 0.
 */
internal fun DrawScope.drawHero(
    sprites: SpriteSheet,
    hero: HeroDomain,
    at: Offset,
    scale: Float,
    gear: Map<GearSlotDomain, GearDomain> = emptyMap(),
    kick: Float = 0f,
) = withTransform(
    transformBlock = {
        translate(left = at.x, top = at.y)
        scale(scaleX = scale, scaleY = scale, pivot = Offset.Zero)
        rotate(
            degrees = kick * if (hero == HeroDomain.BRAM) SWING else LEAN,
            pivot = Offset.Zero,
        )
    },
) {
    drawSprite(sprite = sprites[hero.sprite], at = Offset.Zero)
    gear[GearSlotDomain.HEAD]?.let { hat ->
        drawSprite(sprite = sprites[hat.sprite], at = hero.hatPlace)
    }
    gear[GearSlotDomain.CHARM]?.let { charm ->
        drawSprite(sprite = sprites[charm.sprite], at = hero.charmPlace, scale = CHARM_SCALE)
    }
}

private val HeroDomain.hatPlace: Offset
    get() = when (this) {
        HeroDomain.PIP -> Offset(x = 0f, y = -13f)
        HeroDomain.MOSS -> Offset(x = 0f, y = -20f)
        HeroDomain.WICK -> Offset(x = 0f, y = -18f)
        HeroDomain.BRAM -> Offset(x = 0f, y = -26f)
    }

private val HeroDomain.charmPlace: Offset
    get() = when (this) {
        HeroDomain.PIP -> Offset(x = 0f, y = 13f)
        HeroDomain.MOSS -> Offset(x = 0f, y = 4f)
        HeroDomain.WICK -> Offset(x = 0f, y = 8f)
        HeroDomain.BRAM -> Offset(x = 0f, y = -6f)
    }
