package com.eyther.lumbridge.features.shopping.presentation.mapper

import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.theme.LoomTone
import com.eyther.lumbridge.features.shopping.domain.model.ShoppingListIconDomain

internal fun ShoppingListIconDomain.toGlyph(): Glyph =
    when (this) {
        ShoppingListIconDomain.BAG -> Glyph.SHOPPING
        ShoppingListIconDomain.CART -> Glyph.CART
        ShoppingListIconDomain.PRODUCE -> Glyph.LEAF
        ShoppingListIconDomain.HOME -> Glyph.HOME
        ShoppingListIconDomain.GIFT -> Glyph.GIFT
        ShoppingListIconDomain.TRAVEL -> Glyph.PLANE
        ShoppingListIconDomain.PETS -> Glyph.PAW
        ShoppingListIconDomain.HEALTH -> Glyph.HEART
    }

/** The colour of a list's tile, so lists are told apart by more than their picture. */
internal fun ShoppingListIconDomain.toTone(): LoomTone =
    when (this) {
        ShoppingListIconDomain.BAG,
        ShoppingListIconDomain.CART -> LoomTone.PEACH
        ShoppingListIconDomain.PRODUCE -> LoomTone.SAGE
        ShoppingListIconDomain.HOME -> LoomTone.MINT
        ShoppingListIconDomain.GIFT -> LoomTone.LILAC
        ShoppingListIconDomain.TRAVEL -> LoomTone.SKY
        ShoppingListIconDomain.PETS -> LoomTone.BUTTER
        ShoppingListIconDomain.HEALTH -> LoomTone.ROSE
    }
