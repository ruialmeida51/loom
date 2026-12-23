package com.eyther.lumbridge.games.shedwar.presentation.text

import com.eyther.lumbridge.games.shedwar.domain.model.SpecialDomain
import com.eyther.lumbridge.games.shedwar.generated.resources.Res
import com.eyther.lumbridge.games.shedwar.generated.resources.special_abduction
import com.eyther.lumbridge.games.shedwar.generated.resources.special_boulders
import com.eyther.lumbridge.games.shedwar.generated.resources.special_midnight
import com.eyther.lumbridge.games.shedwar.generated.resources.special_tea_break
import com.eyther.lumbridge.games.shedwar.generated.resources.special_turbo
import org.jetbrains.compose.resources.StringResource

internal val SpecialDomain.nameText: StringResource
    get() = when (this) {
        SpecialDomain.BOULDERS -> Res.string.special_boulders
        SpecialDomain.MIDNIGHT -> Res.string.special_midnight
        SpecialDomain.TEA_BREAK -> Res.string.special_tea_break
        SpecialDomain.TURBO -> Res.string.special_turbo
        SpecialDomain.ABDUCTION -> Res.string.special_abduction
    }
