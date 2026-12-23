package com.eyther.lumbridge.games.duststorm.presentation.components

import androidx.compose.runtime.Composable
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.duststorm.domain.StormTuning
import com.eyther.lumbridge.games.duststorm.domain.model.StormNightDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormPickDomain
import com.eyther.lumbridge.games.duststorm.presentation.text.nameText
import org.jetbrains.compose.resources.stringResource

/** One of many things from a chest, without its story, so they all fit. */
@Composable
internal fun ShortPickRow(
    pick: StormPickDomain,
    tonight: StormNightDomain,
    sprites: SpriteSheet,
) {
    when (pick) {
        is StormPickDomain.Weapon -> StormRow(
            title = stringResource(pick.weapon.nameText),
            pips = (tonight.weapons[pick.weapon]?.level ?: 1) to StormTuning.LAST_LEVEL,
            picture = { WeaponPicture(sprites = sprites, weapon = pick.weapon) },
        )
        is StormPickDomain.Item -> StormRow(
            title = stringResource(pick.item.nameText),
            pips = tonight.item(pick.item) to pick.item.most,
            picture = { ItemPicture(sprites = sprites, item = pick.item) },
        )
        is StormPickDomain.Evolve,
        is StormPickDomain.Polish,
        is StormPickDomain.Biscuit,
        is StormPickDomain.Buttons -> PickRow(pick = pick, tonight = tonight, sprites = sprites)
    }
}
