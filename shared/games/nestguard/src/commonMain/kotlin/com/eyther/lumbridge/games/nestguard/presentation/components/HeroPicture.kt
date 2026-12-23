package com.eyther.lumbridge.games.nestguard.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteImage
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.nestguard.domain.model.GearDomain
import com.eyther.lumbridge.games.nestguard.domain.model.GearSlotDomain
import com.eyther.lumbridge.games.nestguard.domain.model.HeroDomain
import com.eyther.lumbridge.games.nestguard.presentation.board.drawHero

/** @param span the smaller, the closer the hero is. */
@Composable
internal fun HeroPicture(
    sprites: SpriteSheet,
    hero: HeroDomain,
    gear: Map<GearSlotDomain, GearDomain>,
    modifier: Modifier = Modifier,
    span: Float = 56f,
) {
    SpriteImage(modifier = modifier, span = span) { middle ->
        // Hats go up, so the hero stands a little lower.
        drawHero(
            sprites = sprites,
            hero = hero,
            at = middle + Offset(x = 0f, y = 5f),
            scale = 1f,
            gear = gear,
        )
    }
}
