package com.eyther.lumbridge.games.buttonbox.presentation.components

import com.eyther.lumbridge.games.buttonbox.domain.model.ShopPieceDomain

internal const val SHOP_SPRITES = "files/pixels/shop"
internal const val ROOM = "room"
internal const val GLOW = "glow"

// From the back of the room to the front.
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
    }

// What is in its place until it comes back, if anything is.
internal val ShopPieceDomain.oldSprite: String?
    get() = when (this) {
        ShopPieceDomain.WINDOW -> "old_window"
        ShopPieceDomain.LAMP -> "old_lamp"
        ShopPieceDomain.COUNTER -> "old_counter"
        ShopPieceDomain.FABRICS -> "old_fabrics"
        ShopPieceDomain.MANNEQUIN -> "old_mannequin"
        ShopPieceDomain.WALLPAPER,
        ShopPieceDomain.FLOOR,
        ShopPieceDomain.DRAWERS,
        ShopPieceDomain.CAT,
        ShopPieceDomain.MACHINE,
        ShopPieceDomain.PLANT,
        ShopPieceDomain.CUSTOMER,
        -> null
    }
