package com.eyther.lumbridge.games.duststorm.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import com.eyther.lumbridge.games.duststorm.domain.StormTuning
import com.eyther.lumbridge.games.duststorm.domain.model.StormItemDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormLootDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormNightDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormPickDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormWeaponDomain
import com.eyther.lumbridge.games.duststorm.generated.resources.Res
import com.eyther.lumbridge.games.duststorm.generated.resources.biscuit
import com.eyther.lumbridge.games.duststorm.generated.resources.biscuit_does
import com.eyther.lumbridge.games.duststorm.generated.resources.evolved_tag
import com.eyther.lumbridge.games.duststorm.generated.resources.evolves_tag
import com.eyther.lumbridge.games.duststorm.generated.resources.new_tag
import com.eyther.lumbridge.games.duststorm.generated.resources.polish
import com.eyther.lumbridge.games.duststorm.generated.resources.polish_does
import com.eyther.lumbridge.games.duststorm.generated.resources.ripe_tag
import com.eyther.lumbridge.games.duststorm.generated.resources.ten_buttons
import com.eyther.lumbridge.games.duststorm.generated.resources.ten_buttons_does
import com.eyther.lumbridge.games.duststorm.generated.resources.wants_tag
import com.eyther.lumbridge.games.duststorm.presentation.board.BUTTON_SPRITE
import com.eyther.lumbridge.games.duststorm.presentation.board.POLISH_SPRITE
import com.eyther.lumbridge.games.duststorm.presentation.board.sprite
import com.eyther.lumbridge.games.duststorm.presentation.text.doesText
import com.eyther.lumbridge.games.duststorm.presentation.text.evolvedStory
import com.eyther.lumbridge.games.duststorm.presentation.text.evolvedText
import com.eyther.lumbridge.games.duststorm.presentation.text.levelText
import com.eyther.lumbridge.games.duststorm.presentation.text.nameText
import org.jetbrains.compose.resources.stringResource

/**
 * Something to choose, or something a chest held.
 *
 * @param offered false once it is in the bag already.
 */
@Composable
internal fun PickRow(
    pick: StormPickDomain,
    tonight: StormNightDomain,
    sprites: PixelSheet,
    modifier: Modifier = Modifier,
    offered: Boolean = true,
    onClick: (() -> Unit)? = null,
) {
    when (pick) {
        is StormPickDomain.Weapon -> WeaponRow(
            modifier = modifier,
            weapon = pick.weapon,
            tonight = tonight,
            sprites = sprites,
            offered = offered,
            onClick = onClick,
        )
        is StormPickDomain.Item -> ItemRow(
            modifier = modifier,
            item = pick.item,
            tonight = tonight,
            sprites = sprites,
            offered = offered,
            onClick = onClick,
        )
        is StormPickDomain.Evolve -> StormRow(
            modifier = modifier,
            title = stringResource(pick.weapon.evolvedText),
            text = stringResource(pick.weapon.evolvedStory),
            tag = stringResource(Res.string.evolved_tag, stringResource(pick.weapon.nameText)),
            marked = true,
            onClick = onClick,
            picture = { WeaponPicture(sprites = sprites, weapon = pick.weapon, evolved = true) },
        )
        is StormPickDomain.Polish -> StormRow(
            modifier = modifier,
            title = stringResource(Res.string.polish),
            text = stringResource(Res.string.polish_does),
            onClick = onClick,
            picture = { StormPicture(sprites = sprites, name = POLISH_SPRITE) },
        )
        is StormPickDomain.Biscuit -> StormRow(
            modifier = modifier,
            title = stringResource(Res.string.biscuit),
            text = stringResource(Res.string.biscuit_does),
            onClick = onClick,
            picture = { StormPicture(sprites = sprites, name = StormLootDomain.BISCUIT.sprite) },
        )
        is StormPickDomain.Buttons -> StormRow(
            modifier = modifier,
            title = stringResource(Res.string.ten_buttons),
            text = stringResource(Res.string.ten_buttons_does),
            onClick = onClick,
            picture = { StormPicture(sprites = sprites, name = BUTTON_SPRITE) },
        )
    }
}

@Composable
private fun WeaponRow(
    weapon: StormWeaponDomain,
    tonight: StormNightDomain,
    sprites: PixelSheet,
    offered: Boolean,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val level = tonight.weapons[weapon]?.level ?: 0
    val next = if (offered) level + 1 else level
    val mate = stringResource(weapon.mate.nameText)
    StormRow(
        modifier = modifier,
        title = stringResource(weapon.nameText),
        text = stringResource(weapon.levelText(next)),
        tag = when {
            level == 0 -> stringResource(Res.string.new_tag)
            tonight.item(weapon.mate) > 0 -> stringResource(Res.string.ripe_tag)
            else -> stringResource(Res.string.wants_tag, mate)
        },
        pips = next to StormTuning.LAST_LEVEL,
        onClick = onClick,
        picture = { WeaponPicture(sprites = sprites, weapon = weapon) },
    )
}

@Composable
private fun ItemRow(
    item: StormItemDomain,
    tonight: StormNightDomain,
    sprites: PixelSheet,
    offered: Boolean,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val count = tonight.item(item)
    val mate = tonight.weapons.keys.firstOrNull { it.mate == item }
    StormRow(
        modifier = modifier,
        title = stringResource(item.nameText),
        text = stringResource(item.doesText),
        tag = when {
            mate != null -> stringResource(Res.string.evolves_tag, stringResource(mate.nameText))
            count == 0 -> stringResource(Res.string.new_tag)
            else -> null
        },
        pips = (if (offered) count + 1 else count) to item.most,
        onClick = onClick,
        picture = { StormPicture(sprites = sprites, name = item.sprite) },
    )
}
