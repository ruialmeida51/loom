package com.eyther.lumbridge.features.expenses.presentation.mapper

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.theme.LoomColors
import com.eyther.lumbridge.core.presentation.theme.LoomTone
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseCategoryDomain

/** The icon a category wears in the ledger, the picker and the details. */
internal fun ExpenseCategoryDomain.toGlyph(): Glyph =
    when (this) {
        ExpenseCategoryDomain.GROCERIES -> Glyph.CART
        ExpenseCategoryDomain.FOOD_DRINK -> Glyph.CUP
        ExpenseCategoryDomain.BILLS -> Glyph.BOLT
        ExpenseCategoryDomain.HOME -> Glyph.HOME
        ExpenseCategoryDomain.TRAVEL -> Glyph.PLANE
        ExpenseCategoryDomain.HEALTH -> Glyph.HEART
        ExpenseCategoryDomain.PETS -> Glyph.PAW
        ExpenseCategoryDomain.GIFTS -> Glyph.GIFT
        ExpenseCategoryDomain.OTHER -> Glyph.MONEY
    }

/** The category's colour; Other keeps the app's own primary so it stays quiet. */
@Composable
internal fun ExpenseCategoryDomain.toTint(): Color? =
    when (this) {
        ExpenseCategoryDomain.GROCERIES -> LoomColors.accent(0)
        ExpenseCategoryDomain.FOOD_DRINK -> LoomColors.accent(1)
        ExpenseCategoryDomain.BILLS -> LoomColors.accent(3)
        ExpenseCategoryDomain.HOME -> LoomColors.accent(5)
        ExpenseCategoryDomain.TRAVEL -> LoomColors.accent(2)
        ExpenseCategoryDomain.HEALTH -> LoomColors.accent(4)
        ExpenseCategoryDomain.PETS -> LoomColors.accent(1)
        ExpenseCategoryDomain.GIFTS -> LoomColors.accent(4)
        ExpenseCategoryDomain.OTHER -> null
    }

/** The soft card colour behind a category, on its icon and on the amount being entered. */
internal fun ExpenseCategoryDomain.toTone(): LoomTone =
    when (this) {
        ExpenseCategoryDomain.GROCERIES -> LoomTone.MINT
        ExpenseCategoryDomain.FOOD_DRINK -> LoomTone.PEACH
        ExpenseCategoryDomain.BILLS -> LoomTone.SKY
        ExpenseCategoryDomain.HOME -> LoomTone.SAGE
        ExpenseCategoryDomain.TRAVEL -> LoomTone.LILAC
        ExpenseCategoryDomain.HEALTH -> LoomTone.ROSE
        ExpenseCategoryDomain.PETS -> LoomTone.BUTTER
        ExpenseCategoryDomain.GIFTS -> LoomTone.ROSE
        ExpenseCategoryDomain.OTHER -> LoomTone.MINT
    }
