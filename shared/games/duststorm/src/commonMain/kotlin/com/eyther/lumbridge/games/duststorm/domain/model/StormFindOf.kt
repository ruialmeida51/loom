package com.eyther.lumbridge.games.duststorm.domain.model

// What has to be found before each of these can be used. Null for what is there from the start.
val StormHeroDomain.find: StormFindDomain?
    get() = when (this) {
        StormHeroDomain.MOSS -> null
        StormHeroDomain.PIP -> StormFindDomain.PIP
        StormHeroDomain.WICK -> StormFindDomain.WICK
        StormHeroDomain.BRAM -> StormFindDomain.BRAM
        StormHeroDomain.FATIMA -> StormFindDomain.FATIMA
        StormHeroDomain.NUMBER_SIX -> StormFindDomain.NUMBER_SIX
        StormHeroDomain.DUKE -> StormFindDomain.DUKE
        StormHeroDomain.LANDLORD -> StormFindDomain.LANDLORD
    }

val StormRoomDomain.find: StormFindDomain?
    get() = when (this) {
        StormRoomDomain.LIVING_ROOM -> null
        StormRoomDomain.KITCHEN -> StormFindDomain.KITCHEN
        StormRoomDomain.ATTIC -> StormFindDomain.ATTIC
        StormRoomDomain.GARDEN -> StormFindDomain.GARDEN
    }

internal val StormWeaponDomain.find: StormFindDomain?
    get() = when (this) {
        StormWeaponDomain.SPINES,
        StormWeaponDomain.STEAM,
        StormWeaponDomain.LIGHT,
        StormWeaponDomain.BROOM,
        StormWeaponDomain.FORKS,
        StormWeaponDomain.PUDDLE,
        StormWeaponDomain.TORCH -> null
        StormWeaponDomain.DUCKS -> StormFindDomain.DUCKS
        StormWeaponDomain.MARBLES -> StormFindDomain.MARBLES
        StormWeaponDomain.TOAST -> StormFindDomain.TOAST
        StormWeaponDomain.HANGER -> StormFindDomain.HANGER
        StormWeaponDomain.ROBOT -> StormFindDomain.ROBOT
        StormWeaponDomain.CUSHION -> StormFindDomain.CUSHION
        StormWeaponDomain.ALARM -> StormFindDomain.ALARM
    }
