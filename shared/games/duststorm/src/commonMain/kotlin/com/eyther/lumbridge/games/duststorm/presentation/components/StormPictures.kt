package com.eyther.lumbridge.games.duststorm.presentation.components

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteImage
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawSprite
import com.eyther.lumbridge.games.duststorm.domain.model.StormHeroDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormItemDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormWeaponDomain
import com.eyther.lumbridge.games.duststorm.presentation.board.NightCream
import com.eyther.lumbridge.games.duststorm.presentation.board.NightGold
import com.eyther.lumbridge.games.duststorm.presentation.board.drawRays
import com.eyther.lumbridge.games.duststorm.presentation.board.sprite

private val PictureSize = 52.dp
private const val SPAN = 52f

@Composable
internal fun HeroPicture(
    sprites: SpriteSheet,
    hero: StormHeroDomain,
    modifier: Modifier = Modifier,
    found: Boolean = true,
) = StormPicture(modifier = modifier, sprites = sprites, name = hero.sprite, found = found)

@Composable
internal fun WeaponPicture(
    sprites: SpriteSheet,
    weapon: StormWeaponDomain,
    modifier: Modifier = Modifier,
    evolved: Boolean = false,
    found: Boolean = true,
) {
    SpriteImage(modifier = modifier.size(PictureSize), span = SPAN) { middle ->
        if (evolved) {
            drawRays(at = middle, reach = 26f, seconds = 0f, colour = NightGold)
            drawCircle(color = NightCream, radius = 18f, center = middle)
        }
        drawPicture(
            sprites = sprites,
            name = weapon.sprite,
            at = middle,
            scale = if (evolved) 0.75f else 1f,
            found = found,
        )
    }
}

@Composable
internal fun ItemPicture(
    sprites: SpriteSheet,
    item: StormItemDomain,
    modifier: Modifier = Modifier,
) = StormPicture(modifier = modifier, sprites = sprites, name = item.sprite)

/** @param found false leaves only its shadow. */
@Composable
internal fun StormPicture(
    sprites: SpriteSheet,
    name: String,
    modifier: Modifier = Modifier,
    found: Boolean = true,
) {
    SpriteImage(modifier = modifier.size(PictureSize), span = SPAN) { middle ->
        drawPicture(sprites = sprites, name = name, at = middle, scale = 1f, found = found)
    }
}

private fun DrawScope.drawPicture(
    sprites: SpriteSheet,
    name: String,
    at: Offset,
    scale: Float,
    found: Boolean,
) = drawSprite(
    sprite = sprites[name],
    at = at,
    scale = scale * if (name == "button") 2 else 1,
    alpha = if (found) 1f else 0.25f,
    tint = if (found) null else Color.Gray,
)
