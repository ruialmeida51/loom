package com.eyther.lumbridge.games.duststorm.presentation.text

import com.eyther.lumbridge.games.duststorm.domain.StormTuning
import com.eyther.lumbridge.games.duststorm.domain.model.StormWeaponDomain
import com.eyther.lumbridge.games.duststorm.generated.resources.Res
import com.eyther.lumbridge.games.duststorm.generated.resources.broom
import com.eyther.lumbridge.games.duststorm.generated.resources.broom_1
import com.eyther.lumbridge.games.duststorm.generated.resources.broom_2
import com.eyther.lumbridge.games.duststorm.generated.resources.broom_3
import com.eyther.lumbridge.games.duststorm.generated.resources.broom_4
import com.eyther.lumbridge.games.duststorm.generated.resources.broom_5
import com.eyther.lumbridge.games.duststorm.generated.resources.broom_evolved
import com.eyther.lumbridge.games.duststorm.generated.resources.broom_evolved_story
import com.eyther.lumbridge.games.duststorm.generated.resources.ducks
import com.eyther.lumbridge.games.duststorm.generated.resources.ducks_1
import com.eyther.lumbridge.games.duststorm.generated.resources.ducks_2
import com.eyther.lumbridge.games.duststorm.generated.resources.ducks_3
import com.eyther.lumbridge.games.duststorm.generated.resources.ducks_4
import com.eyther.lumbridge.games.duststorm.generated.resources.ducks_5
import com.eyther.lumbridge.games.duststorm.generated.resources.ducks_evolved
import com.eyther.lumbridge.games.duststorm.generated.resources.ducks_evolved_story
import com.eyther.lumbridge.games.duststorm.generated.resources.light
import com.eyther.lumbridge.games.duststorm.generated.resources.light_1
import com.eyther.lumbridge.games.duststorm.generated.resources.light_2
import com.eyther.lumbridge.games.duststorm.generated.resources.light_3
import com.eyther.lumbridge.games.duststorm.generated.resources.light_4
import com.eyther.lumbridge.games.duststorm.generated.resources.light_5
import com.eyther.lumbridge.games.duststorm.generated.resources.light_evolved
import com.eyther.lumbridge.games.duststorm.generated.resources.light_evolved_story
import com.eyther.lumbridge.games.duststorm.generated.resources.marbles
import com.eyther.lumbridge.games.duststorm.generated.resources.marbles_1
import com.eyther.lumbridge.games.duststorm.generated.resources.marbles_2
import com.eyther.lumbridge.games.duststorm.generated.resources.marbles_3
import com.eyther.lumbridge.games.duststorm.generated.resources.marbles_4
import com.eyther.lumbridge.games.duststorm.generated.resources.marbles_5
import com.eyther.lumbridge.games.duststorm.generated.resources.marbles_evolved
import com.eyther.lumbridge.games.duststorm.generated.resources.marbles_evolved_story
import com.eyther.lumbridge.games.duststorm.generated.resources.spines
import com.eyther.lumbridge.games.duststorm.generated.resources.spines_1
import com.eyther.lumbridge.games.duststorm.generated.resources.spines_2
import com.eyther.lumbridge.games.duststorm.generated.resources.spines_3
import com.eyther.lumbridge.games.duststorm.generated.resources.spines_4
import com.eyther.lumbridge.games.duststorm.generated.resources.spines_5
import com.eyther.lumbridge.games.duststorm.generated.resources.spines_evolved
import com.eyther.lumbridge.games.duststorm.generated.resources.spines_evolved_story
import com.eyther.lumbridge.games.duststorm.generated.resources.steam
import com.eyther.lumbridge.games.duststorm.generated.resources.steam_1
import com.eyther.lumbridge.games.duststorm.generated.resources.steam_2
import com.eyther.lumbridge.games.duststorm.generated.resources.steam_3
import com.eyther.lumbridge.games.duststorm.generated.resources.steam_4
import com.eyther.lumbridge.games.duststorm.generated.resources.steam_5
import com.eyther.lumbridge.games.duststorm.generated.resources.steam_evolved
import com.eyther.lumbridge.games.duststorm.generated.resources.steam_evolved_story
import com.eyther.lumbridge.games.duststorm.generated.resources.toast
import com.eyther.lumbridge.games.duststorm.generated.resources.toast_1
import com.eyther.lumbridge.games.duststorm.generated.resources.toast_2
import com.eyther.lumbridge.games.duststorm.generated.resources.toast_3
import com.eyther.lumbridge.games.duststorm.generated.resources.toast_4
import com.eyther.lumbridge.games.duststorm.generated.resources.toast_5
import com.eyther.lumbridge.games.duststorm.generated.resources.toast_evolved
import com.eyther.lumbridge.games.duststorm.generated.resources.toast_evolved_story
import org.jetbrains.compose.resources.StringResource

internal val StormWeaponDomain.nameText: StringResource
    get() = when (this) {
        StormWeaponDomain.SPINES -> Res.string.spines
        StormWeaponDomain.STEAM -> Res.string.steam
        StormWeaponDomain.LIGHT -> Res.string.light
        StormWeaponDomain.BROOM -> Res.string.broom
        StormWeaponDomain.DUCKS -> Res.string.ducks
        StormWeaponDomain.MARBLES -> Res.string.marbles
        StormWeaponDomain.TOAST -> Res.string.toast
    }

internal val StormWeaponDomain.evolvedText: StringResource
    get() = when (this) {
        StormWeaponDomain.SPINES -> Res.string.spines_evolved
        StormWeaponDomain.STEAM -> Res.string.steam_evolved
        StormWeaponDomain.LIGHT -> Res.string.light_evolved
        StormWeaponDomain.BROOM -> Res.string.broom_evolved
        StormWeaponDomain.DUCKS -> Res.string.ducks_evolved
        StormWeaponDomain.MARBLES -> Res.string.marbles_evolved
        StormWeaponDomain.TOAST -> Res.string.toast_evolved
    }

internal val StormWeaponDomain.evolvedStory: StringResource
    get() = when (this) {
        StormWeaponDomain.SPINES -> Res.string.spines_evolved_story
        StormWeaponDomain.STEAM -> Res.string.steam_evolved_story
        StormWeaponDomain.LIGHT -> Res.string.light_evolved_story
        StormWeaponDomain.BROOM -> Res.string.broom_evolved_story
        StormWeaponDomain.DUCKS -> Res.string.ducks_evolved_story
        StormWeaponDomain.MARBLES -> Res.string.marbles_evolved_story
        StormWeaponDomain.TOAST -> Res.string.toast_evolved_story
    }

/** What the weapon gains at [level]. */
internal fun StormWeaponDomain.levelText(level: Int): StringResource = when (this) {
    StormWeaponDomain.SPINES -> listOf(
        Res.string.spines_1,
        Res.string.spines_2,
        Res.string.spines_3,
        Res.string.spines_4,
        Res.string.spines_5,
    )
    StormWeaponDomain.STEAM -> listOf(
        Res.string.steam_1,
        Res.string.steam_2,
        Res.string.steam_3,
        Res.string.steam_4,
        Res.string.steam_5,
    )
    StormWeaponDomain.LIGHT -> listOf(
        Res.string.light_1,
        Res.string.light_2,
        Res.string.light_3,
        Res.string.light_4,
        Res.string.light_5,
    )
    StormWeaponDomain.BROOM -> listOf(
        Res.string.broom_1,
        Res.string.broom_2,
        Res.string.broom_3,
        Res.string.broom_4,
        Res.string.broom_5,
    )
    StormWeaponDomain.DUCKS -> listOf(
        Res.string.ducks_1,
        Res.string.ducks_2,
        Res.string.ducks_3,
        Res.string.ducks_4,
        Res.string.ducks_5,
    )
    StormWeaponDomain.MARBLES -> listOf(
        Res.string.marbles_1,
        Res.string.marbles_2,
        Res.string.marbles_3,
        Res.string.marbles_4,
        Res.string.marbles_5,
    )
    StormWeaponDomain.TOAST -> listOf(
        Res.string.toast_1,
        Res.string.toast_2,
        Res.string.toast_3,
        Res.string.toast_4,
        Res.string.toast_5,
    )
}[level.coerceIn(1, StormTuning.LAST_LEVEL) - 1]
