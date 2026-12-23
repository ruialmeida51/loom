package com.eyther.lumbridge.games.nestguard.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.core.presentation.components.LoomSecondaryButton
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteImage
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawSprite
import com.eyther.lumbridge.games.nestguard.domain.model.GearDomain
import com.eyther.lumbridge.games.nestguard.domain.model.GearSlotDomain
import com.eyther.lumbridge.games.nestguard.domain.model.HeroDomain
import com.eyther.lumbridge.games.nestguard.generated.resources.Res
import com.eyther.lumbridge.games.nestguard.generated.resources.found_in
import com.eyther.lumbridge.games.nestguard.generated.resources.not_found
import com.eyther.lumbridge.games.nestguard.generated.resources.take_from
import com.eyther.lumbridge.games.nestguard.generated.resources.take_off
import com.eyther.lumbridge.games.nestguard.generated.resources.wear
import com.eyther.lumbridge.games.nestguard.presentation.board.sprite
import com.eyther.lumbridge.games.nestguard.presentation.text.doesText
import com.eyther.lumbridge.games.nestguard.presentation.text.nameText
import org.jetbrains.compose.resources.stringResource

private val PictureSize = 44.dp

/** Something the rooms gave back, or a shadow of it. */
@Composable
internal fun FindRow(
    gear: GearDomain,
    found: Boolean,
    wearer: HeroDomain?,
    hero: HeroDomain,
    sprites: SpriteSheet,
    onWear: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.padding(horizontal = LoomSpacing.medium, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        GearPicture(gear = gear, found = found, sprites = sprites)
        Column(Modifier.weight(1f)) {
            Text(
                text = stringResource(if (found) gear.nameText else Res.string.not_found),
                style = MaterialTheme.typography.titleSmall,
            )
            Text(
                text = if (found) {
                    stringResource(gear.doesText)
                } else {
                    stringResource(
                        Res.string.found_in,
                        stringResource(gear.room.nameText),
                        gear.wave,
                    )
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        when {
            !found -> Unit
            wearer == hero -> LoomSecondaryButton(
                modifier = Modifier,
                text = stringResource(Res.string.take_off),
                onClick = onWear,
                compact = true,
            )
            else -> LoomButton(
                modifier = Modifier.testTag("nest_wear_${gear.name.lowercase()}"),
                text = if (wearer == null) {
                    stringResource(Res.string.wear)
                } else {
                    stringResource(Res.string.take_from, stringResource(wearer.nameText))
                },
                onClick = onWear,
                compact = true,
            )
        }
    }
}

@Composable
private fun GearPicture(gear: GearDomain, found: Boolean, sprites: SpriteSheet) {
    val hat = gear.slot == GearSlotDomain.HEAD
    SpriteImage(modifier = Modifier.size(PictureSize), span = if (hat) 32f else 24f) { middle ->
        drawSprite(
            sprite = sprites[gear.sprite],
            at = middle + Offset(x = 0f, y = if (hat) 6f else 0f),
            alpha = if (found) 1f else 0.25f,
            tint = if (found) null else Color.Gray,
        )
    }
}
