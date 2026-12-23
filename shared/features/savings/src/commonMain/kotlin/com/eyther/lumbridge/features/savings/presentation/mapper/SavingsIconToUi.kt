package com.eyther.lumbridge.features.savings.presentation.mapper

import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.theme.LoomTone
import com.eyther.lumbridge.features.savings.domain.model.SavingsIconDomain
import com.eyther.lumbridge.features.savings.generated.resources.Res
import com.eyther.lumbridge.features.savings.generated.resources.savings_icon_gift
import com.eyther.lumbridge.features.savings.generated.resources.savings_icon_home
import com.eyther.lumbridge.features.savings.generated.resources.savings_icon_repair
import com.eyther.lumbridge.features.savings.generated.resources.savings_icon_shopping
import com.eyther.lumbridge.features.savings.generated.resources.savings_icon_trip
import org.jetbrains.compose.resources.StringResource

fun SavingsIconDomain.glyph(): Glyph =
    when (this) {
        SavingsIconDomain.TRIP -> Glyph.PLANE
        SavingsIconDomain.HOME -> Glyph.HOME
        SavingsIconDomain.GIFT -> Glyph.GIFT
        SavingsIconDomain.SHOPPING -> Glyph.CART
        SavingsIconDomain.REPAIR -> Glyph.WRENCH
    }

fun SavingsIconDomain.tone(): LoomTone =
    when (this) {
        SavingsIconDomain.TRIP -> LoomTone.LILAC
        SavingsIconDomain.HOME -> LoomTone.PEACH
        SavingsIconDomain.GIFT -> LoomTone.ROSE
        SavingsIconDomain.SHOPPING -> LoomTone.MINT
        SavingsIconDomain.REPAIR -> LoomTone.SKY
    }

internal fun SavingsIconDomain.label(): StringResource =
    when (this) {
        SavingsIconDomain.TRIP -> Res.string.savings_icon_trip
        SavingsIconDomain.HOME -> Res.string.savings_icon_home
        SavingsIconDomain.GIFT -> Res.string.savings_icon_gift
        SavingsIconDomain.SHOPPING -> Res.string.savings_icon_shopping
        SavingsIconDomain.REPAIR -> Res.string.savings_icon_repair
    }
