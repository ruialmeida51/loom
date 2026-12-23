package com.eyther.lumbridge.games.nestguard.presentation.board

import com.eyther.lumbridge.games.nestguard.domain.model.BossDomain
import com.eyther.lumbridge.games.nestguard.domain.model.FoeKindDomain
import com.eyther.lumbridge.games.nestguard.domain.model.GearDomain
import com.eyther.lumbridge.games.nestguard.domain.model.HeroDomain
import com.eyther.lumbridge.games.nestguard.domain.model.HouseFixDomain

// What each thing is called in the sprite files.
internal val HeroDomain.sprite: String
    get() = when (this) {
        HeroDomain.PIP -> "pip"
        HeroDomain.MOSS -> "moss"
        HeroDomain.WICK -> "wick"
        HeroDomain.BRAM -> "bram"
    }

internal val GearDomain.sprite: String
    get() = when (this) {
        GearDomain.THIMBLE -> "gear_thimble"
        GearDomain.COSY -> "gear_cosy"
        GearDomain.BELL -> "gear_bell"
        GearDomain.BOW -> "gear_bow"
        GearDomain.CROWN -> "gear_crown"
        GearDomain.SOCK -> "gear_sock"
        GearDomain.NIGHTCAP -> "gear_nightcap"
    }

internal val HouseFixDomain.sprite: String
    get() = when (this) {
        HouseFixDomain.JAR -> "fix_jar"
        HouseFixDomain.FLOOR -> "fix_floor"
        HouseFixDomain.RADIATOR -> "fix_radiator"
        HouseFixDomain.CUSHION -> "fix_cushion"
        HouseFixDomain.WINDOW -> "fix_window"
        HouseFixDomain.PHOTOS -> "fix_photos"
    }

internal fun FoeKindDomain.sprite(boss: BossDomain): String = when (this) {
    FoeKindDomain.BUNNY -> "bunny"
    FoeKindDomain.SOCK -> "sock"
    FoeKindDomain.CLUMP -> "clump"
    FoeKindDomain.BOSS -> boss.sprite()
}

internal fun BossDomain.sprite(calm: Boolean = false): String = when (this) {
    BossDomain.BIG_BUN -> if (calm) "big_bun_calm" else "big_bun"
    BossDomain.LEFT_SOCK -> if (calm) "left_sock_calm" else "left_sock"
    BossDomain.DUKE -> if (calm) "duke_asleep" else "duke"
}
