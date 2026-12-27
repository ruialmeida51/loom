package com.eyther.lumbridge.games.duststorm.presentation.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.games.common.presentation.sprites.PixelPicture
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import com.eyther.lumbridge.games.duststorm.domain.model.StormWeaponDomain
import com.eyther.lumbridge.games.duststorm.presentation.board.NightCream
import com.eyther.lumbridge.games.duststorm.presentation.board.NightGold
import com.eyther.lumbridge.games.duststorm.presentation.board.drawRays
import com.eyther.lumbridge.games.duststorm.presentation.board.sprite

private val PictureSize = 52.dp

@Composable
internal fun WeaponPicture(
    sprites: PixelSheet,
    weapon: StormWeaponDomain,
    modifier: Modifier = Modifier,
    evolved: Boolean = false,
    found: Boolean = true,
) = StormPicture(
    modifier = if (evolved) {
        modifier
            .size(PictureSize)
            .drawBehind {
                val reach = size.minDimension / 2
                drawRays(at = center, reach = reach, seconds = 0f, colour = NightGold)
                drawCircle(color = NightCream, radius = reach * 0.72f)
            }
            .padding(10.dp)
    } else {
        modifier
    },
    sprites = sprites,
    name = weapon.sprite,
    found = found,
)

/** @param found false leaves only its shadow. */
@Composable
internal fun StormPicture(
    sprites: PixelSheet,
    name: String,
    modifier: Modifier = Modifier,
    found: Boolean = true,
) = PixelPicture(
    modifier = modifier.size(PictureSize),
    name = name,
    sprites = sprites,
    hidden = !found,
)
