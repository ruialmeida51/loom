package com.eyther.lumbridge.games.duststorm.presentation.board

import com.eyther.lumbridge.games.duststorm.domain.model.StormBossDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormCompanyDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormFindDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormHeroDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormItemDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormKindDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormLootDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormWeaponDomain

// What each thing is called in the sprite files.
internal val StormHeroDomain.sprite: String
    get() = when (this) {
        StormHeroDomain.MOSS -> "moss"
        StormHeroDomain.PIP -> "pip"
        StormHeroDomain.WICK -> "wick"
        StormHeroDomain.BRAM -> "bram"
    }

internal val StormWeaponDomain.sprite: String
    get() = when (this) {
        StormWeaponDomain.SPINES -> "moss"
        StormWeaponDomain.STEAM -> "pip"
        StormWeaponDomain.LIGHT -> "wick"
        StormWeaponDomain.BROOM -> "bram"
        StormWeaponDomain.DUCKS -> "duck"
        StormWeaponDomain.MARBLES -> "marble_sky"
        StormWeaponDomain.TOAST -> "toast"
    }

internal val StormItemDomain.sprite: String
    get() = when (this) {
        StormItemDomain.MITTENS -> "item_hands"
        StormItemDomain.FAIRY_LIGHTS -> "item_lights"
        StormItemDomain.SPRING -> "item_spring"
        StormItemDomain.SPOON -> "item_spoon"
        StormItemDomain.SLIPPERS -> "item_slippers"
        StormItemDomain.LUCKY_BUTTON -> "button"
        StormItemDomain.HONEY -> "item_honey"
        StormItemDomain.POCKETS -> "item_pocket"
    }

internal val StormLootDomain.sprite: String
    get() = when (this) {
        StormLootDomain.BUTTON -> "button"
        StormLootDomain.BISCUIT -> "item_biscuit"
        StormLootDomain.MAGNET -> "item_magnet"
        StormLootDomain.DUSTER -> "item_duster"
        StormLootDomain.CHEST -> "chest"
    }

internal val StormBossDomain.sprite: String
    get() = when (this) {
        StormBossDomain.BIG_BUN -> "big_bun"
        StormBossDomain.LEFT_SOCK -> "left_sock"
        StormBossDomain.DUKE -> "duke"
    }

internal val StormFindDomain.sprite: String
    get() = when (this) {
        StormFindDomain.PIP -> "pip"
        StormFindDomain.DUCKS -> "duck"
        StormFindDomain.MARBLES -> "marble_sky"
        StormFindDomain.WICK -> "wick"
        StormFindDomain.TOAST -> "toast"
        StormFindDomain.BRAM -> "bram"
    }

internal fun StormCompanyDomain.sprite(kind: StormKindDomain): String {
    val shape = when (kind) {
        StormKindDomain.SLOW -> "slow"
        StormKindDomain.QUICK -> "quick"
        StormKindDomain.HEAVY -> "heavy"
        StormKindDomain.ZIGZAG -> "zigzag"
    }
    return when (this) {
        StormCompanyDomain.DUST -> kind.dust
        StormCompanyDomain.GHOSTS -> "ghosts_$shape"
        StormCompanyDomain.ARCADE -> "arcade_$shape"
        StormCompanyDomain.VISITORS -> "visitors_$shape"
    }
}

private val StormKindDomain.dust: String
    get() = when (this) {
        StormKindDomain.SLOW -> "bunny"
        StormKindDomain.QUICK -> "sock"
        StormKindDomain.HEAVY -> "clump"
        StormKindDomain.ZIGZAG -> "moth"
    }
