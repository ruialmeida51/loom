package com.eyther.lumbridge.games.nestguard.presentation.board

import com.eyther.lumbridge.games.nestguard.domain.model.DustDomain
import com.eyther.lumbridge.games.nestguard.domain.model.HelperDomain
import com.eyther.lumbridge.games.nestguard.domain.model.PowerDomain
import com.eyther.lumbridge.games.nestguard.domain.model.WayDomain

private const val PORTRAIT = "_full"

// What each thing is called in the sprite files.
internal val HelperDomain.sprite: String
    get() = when (this) {
        HelperDomain.PIP -> "pip"
        HelperDomain.MOSS -> "moss"
        HelperDomain.WICK -> "wick"
        HelperDomain.BRAM -> "bram"
    }

// From head to foot, for pages that have the room.
internal val HelperDomain.portrait: String get() = sprite + PORTRAIT

// Goes over the helper, so that everybody sees which way it went.
internal val WayDomain.sprite: String
    get() = when (this) {
        WayDomain.NEEDLE_STORM -> "way_needle_storm"
        WayDomain.BIG_THORN -> "way_big_thorn"
        WayDomain.PRESSURE -> "way_pressure"
        WayDomain.TEA_RAIN -> "way_tea_rain"
        WayDomain.LIGHTHOUSE -> "way_lighthouse"
        WayDomain.NIGHT_LIGHT -> "way_night_light"
        WayDomain.DOORSTOP -> "way_doorstop"
        WayDomain.WHIRL -> "way_whirl"
    }

internal val PowerDomain.sprite: String
    get() = when (this) {
        PowerDomain.STEAM -> "steam"
        PowerDomain.SCARE -> "ghost"
        PowerDomain.HONEY -> "item_honey"
    }

internal val DustDomain.sprite: String
    get() = when (this) {
        DustDomain.BUNNY -> "bunny"
        DustDomain.CRUMB -> "crumb"
        DustDomain.SOCK -> "sock"
        DustDomain.BUNDLE -> "bundle"
        DustDomain.CLUMP -> "clump"
        DustDomain.MOTH -> "moth"
        DustDomain.NURSE -> "nurse"
        DustDomain.SNEAK -> "sneak"
        DustDomain.BIG_BUN -> "big_bun"
        DustDomain.LEFT_SOCK -> "left_sock"
        DustDomain.DUKE -> "duke"
    }

internal val DukePortrait: String = DustDomain.DUKE.sprite + PORTRAIT

internal val DustDomain.calmSprite: String
    get() = when (this) {
        DustDomain.BIG_BUN -> "big_bun_calm"
        DustDomain.LEFT_SOCK -> "left_sock_calm"
        DustDomain.DUKE -> "duke_asleep"
        DustDomain.BUNNY, DustDomain.CRUMB, DustDomain.SOCK, DustDomain.BUNDLE, DustDomain.CLUMP,
        DustDomain.MOTH, DustDomain.NURSE, DustDomain.SNEAK -> sprite
    }
