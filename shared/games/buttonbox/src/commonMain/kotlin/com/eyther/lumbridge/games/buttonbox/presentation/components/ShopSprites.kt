package com.eyther.lumbridge.games.buttonbox.presentation.components

import com.eyther.lumbridge.games.buttonbox.domain.model.RoomDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.ShopPieceDomain

internal const val ROOM = "room"
internal const val GLOW = "glow"

// From the back of each room to the front.
internal val ShopOrder = listOf(
    ShopPieceDomain.WALLPAPER,
    ShopPieceDomain.FLOOR,
    ShopPieceDomain.WINDOW,
    ShopPieceDomain.DRAWERS,
    ShopPieceDomain.FABRICS,
    ShopPieceDomain.LAMP,
    ShopPieceDomain.COUNTER,
    ShopPieceDomain.MACHINE,
    ShopPieceDomain.CAT,
    ShopPieceDomain.PLANT,
    ShopPieceDomain.MANNEQUIN,
    ShopPieceDomain.CUSTOMER,
    ShopPieceDomain.WALLS,
    ShopPieceDomain.BOARDS,
    ShopPieceDomain.SKYLIGHT,
    ShopPieceDomain.THREADS,
    ShopPieceDomain.PATTERNS,
    ShopPieceDomain.WARDROBE,
    ShopPieceDomain.TENANT,
    ShopPieceDomain.RAIL,
    ShopPieceDomain.TABLE,
    ShopPieceDomain.IRON,
    ShopPieceDomain.RADIO,
    ShopPieceDomain.SWAN,
)

internal val ShopPieceDomain.sprite: String
    get() = when (this) {
        ShopPieceDomain.WINDOW -> "window"
        ShopPieceDomain.LAMP -> "lamp"
        ShopPieceDomain.WALLPAPER -> "wallpaper"
        ShopPieceDomain.FLOOR -> "floor"
        ShopPieceDomain.COUNTER -> "counter"
        ShopPieceDomain.DRAWERS -> "drawers"
        ShopPieceDomain.CAT -> "cat"
        ShopPieceDomain.FABRICS -> "fabrics"
        ShopPieceDomain.MACHINE -> "machine"
        ShopPieceDomain.PLANT -> "plant"
        ShopPieceDomain.MANNEQUIN -> "mannequin"
        ShopPieceDomain.CUSTOMER -> "customer"
        ShopPieceDomain.TABLE -> "table"
        ShopPieceDomain.SKYLIGHT -> "skylight"
        ShopPieceDomain.WALLS -> "walls"
        ShopPieceDomain.THREADS -> "threads"
        ShopPieceDomain.BOARDS -> "boards"
        ShopPieceDomain.RAIL -> "rail"
        ShopPieceDomain.IRON -> "iron"
        ShopPieceDomain.PATTERNS -> "patterns"
        ShopPieceDomain.RADIO -> "radio"
        ShopPieceDomain.SWAN -> "swan"
        ShopPieceDomain.WARDROBE -> "wardrobe"
        ShopPieceDomain.TENANT -> "tenant"
    }

// What is in its place until it comes back, if anything is.
internal val ShopPieceDomain.oldSprite: String?
    get() = when (this) {
        ShopPieceDomain.WINDOW -> "old_window"
        ShopPieceDomain.LAMP -> "old_lamp"
        ShopPieceDomain.COUNTER -> "old_counter"
        ShopPieceDomain.FABRICS -> "old_fabrics"
        ShopPieceDomain.MANNEQUIN -> "old_mannequin"
        ShopPieceDomain.TABLE -> "old_table"
        ShopPieceDomain.SKYLIGHT -> "old_skylight"
        ShopPieceDomain.THREADS -> "old_threads"
        ShopPieceDomain.SWAN -> "old_swan"
        ShopPieceDomain.WARDROBE -> "old_wardrobe"
        ShopPieceDomain.WALLPAPER,
        ShopPieceDomain.FLOOR,
        ShopPieceDomain.DRAWERS,
        ShopPieceDomain.CAT,
        ShopPieceDomain.MACHINE,
        ShopPieceDomain.PLANT,
        ShopPieceDomain.CUSTOMER,
        ShopPieceDomain.WALLS,
        ShopPieceDomain.BOARDS,
        ShopPieceDomain.RAIL,
        ShopPieceDomain.IRON,
        ShopPieceDomain.PATTERNS,
        ShopPieceDomain.RADIO,
        ShopPieceDomain.TENANT,
        -> null
    }

internal val RoomDomain.sheet: String
    get() = when (this) {
        RoomDomain.SHOP -> "files/pixels/shop"
        RoomDomain.WORKROOM -> "files/pixels/workroom"
    }

// What lights the room. It is dark until this is back.
internal val RoomDomain.light: ShopPieceDomain
    get() = when (this) {
        RoomDomain.SHOP -> ShopPieceDomain.LAMP
        RoomDomain.WORKROOM -> ShopPieceDomain.SKYLIGHT
    }
