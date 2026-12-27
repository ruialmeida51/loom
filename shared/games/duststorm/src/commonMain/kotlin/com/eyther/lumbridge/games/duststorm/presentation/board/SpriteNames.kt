package com.eyther.lumbridge.games.duststorm.presentation.board

import com.eyther.lumbridge.games.duststorm.domain.model.StormBossDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormFindDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormHeroDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormIdeaDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormItemDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormLootDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormRoomDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormUpgradeDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormWeaponDomain

// What each thing is called on the sheet. PicturesTest looks for every one of them.
internal val StormHeroDomain.sprite: String get() = "hero_${name.lowercase()}_0"
internal val StormWeaponDomain.sprite: String get() = "weapon_${name.lowercase()}"
internal val StormItemDomain.sprite: String get() = "item_${name.lowercase()}"
internal val StormIdeaDomain.sprite: String get() = "idea_${name.lowercase()}"
internal val StormUpgradeDomain.sprite: String get() = "upgrade_${name.lowercase()}"
internal val StormLootDomain.sprite: String get() = "loot_${name.lowercase()}"
internal val StormBossDomain.sprite: String get() = "boss_${name.lowercase()}"
internal val StormRoomDomain.sprite: String get() = "card_${name.lowercase()}"

internal const val IDEAS_SPRITE = "idea_full_moon"
internal const val BUTTON_SPRITE = "loot_button"
internal const val POLISH_SPRITE = "polish"
internal const val CHEST_OPEN_SPRITE = "chest_open"
internal const val DAWN_SPRITE = "duke_asleep"

internal val StormFindDomain.sprite: String
    get() = when (this) {
        StormFindDomain.PIP -> StormHeroDomain.PIP.sprite
        StormFindDomain.WICK -> StormHeroDomain.WICK.sprite
        StormFindDomain.BRAM -> StormHeroDomain.BRAM.sprite
        StormFindDomain.FATIMA -> StormHeroDomain.FATIMA.sprite
        StormFindDomain.NUMBER_SIX -> StormHeroDomain.NUMBER_SIX.sprite
        StormFindDomain.DUKE -> StormHeroDomain.DUKE.sprite
        StormFindDomain.LANDLORD -> StormHeroDomain.LANDLORD.sprite
        StormFindDomain.DUCKS -> StormWeaponDomain.DUCKS.sprite
        StormFindDomain.MARBLES -> StormWeaponDomain.MARBLES.sprite
        StormFindDomain.HANGER -> StormWeaponDomain.HANGER.sprite
        StormFindDomain.TOAST -> StormWeaponDomain.TOAST.sprite
        StormFindDomain.ROBOT -> StormWeaponDomain.ROBOT.sprite
        StormFindDomain.ALARM -> StormWeaponDomain.ALARM.sprite
        StormFindDomain.CUSHION -> StormWeaponDomain.CUSHION.sprite
        StormFindDomain.KITCHEN -> StormRoomDomain.KITCHEN.sprite
        StormFindDomain.ATTIC -> StormRoomDomain.ATTIC.sprite
        StormFindDomain.GARDEN -> StormRoomDomain.GARDEN.sprite
        StormFindDomain.IDEAS -> IDEAS_SPRITE
    }
