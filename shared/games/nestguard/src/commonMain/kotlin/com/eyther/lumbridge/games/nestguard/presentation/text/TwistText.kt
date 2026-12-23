package com.eyther.lumbridge.games.nestguard.presentation.text

import com.eyther.lumbridge.games.nestguard.domain.model.TwistDomain
import com.eyther.lumbridge.games.nestguard.generated.resources.Res
import com.eyther.lumbridge.games.nestguard.generated.resources.twist_heavy
import com.eyther.lumbridge.games.nestguard.generated.resources.twist_heavy_is
import com.eyther.lumbridge.games.nestguard.generated.resources.twist_windy
import com.eyther.lumbridge.games.nestguard.generated.resources.twist_windy_is
import org.jetbrains.compose.resources.StringResource

internal val TwistDomain.nameText: StringResource
    get() = when (this) {
        TwistDomain.WINDY -> Res.string.twist_windy
        TwistDomain.HEAVY -> Res.string.twist_heavy
    }

internal val TwistDomain.isText: StringResource
    get() = when (this) {
        TwistDomain.WINDY -> Res.string.twist_windy_is
        TwistDomain.HEAVY -> Res.string.twist_heavy_is
    }
