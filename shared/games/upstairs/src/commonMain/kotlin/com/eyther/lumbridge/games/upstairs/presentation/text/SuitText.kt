package com.eyther.lumbridge.games.upstairs.presentation.text

import com.eyther.lumbridge.games.upstairs.domain.model.SuitDomain
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.suit_fluff
import com.eyther.lumbridge.games.upstairs.generated.resources.suit_light
import com.eyther.lumbridge.games.upstairs.generated.resources.suit_prickle
import com.eyther.lumbridge.games.upstairs.generated.resources.suit_sweep
import com.eyther.lumbridge.games.upstairs.generated.resources.suit_tea
import org.jetbrains.compose.resources.StringResource

internal val SuitDomain.nameText: StringResource
    get() = when (this) {
        SuitDomain.TEA -> Res.string.suit_tea
        SuitDomain.PRICKLE -> Res.string.suit_prickle
        SuitDomain.LIGHT -> Res.string.suit_light
        SuitDomain.SWEEP -> Res.string.suit_sweep
        SuitDomain.FLUFF -> Res.string.suit_fluff
    }
