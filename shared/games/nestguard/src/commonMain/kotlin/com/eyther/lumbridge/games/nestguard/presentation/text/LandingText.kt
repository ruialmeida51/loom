package com.eyther.lumbridge.games.nestguard.presentation.text

import com.eyther.lumbridge.games.nestguard.domain.model.LandingDomain
import com.eyther.lumbridge.games.nestguard.generated.resources.Res
import com.eyther.lumbridge.games.nestguard.generated.resources.landing_bedroom
import com.eyther.lumbridge.games.nestguard.generated.resources.landing_bedroom_is
import com.eyther.lumbridge.games.nestguard.generated.resources.landing_coats
import com.eyther.lumbridge.games.nestguard.generated.resources.landing_coats_is
import com.eyther.lumbridge.games.nestguard.generated.resources.landing_crowd
import com.eyther.lumbridge.games.nestguard.generated.resources.landing_crowd_is
import com.eyther.lumbridge.games.nestguard.generated.resources.landing_echo
import com.eyther.lumbridge.games.nestguard.generated.resources.landing_echo_is
import com.eyther.lumbridge.games.nestguard.generated.resources.landing_heavy
import com.eyther.lumbridge.games.nestguard.generated.resources.landing_heavy_is
import com.eyther.lumbridge.games.nestguard.generated.resources.landing_lamps
import com.eyther.lumbridge.games.nestguard.generated.resources.landing_lamps_is
import com.eyther.lumbridge.games.nestguard.generated.resources.landing_wet
import com.eyther.lumbridge.games.nestguard.generated.resources.landing_wet_is
import org.jetbrains.compose.resources.StringResource

internal val LandingDomain.nameText: StringResource
    get() = when (this) {
        LandingDomain.COATS -> Res.string.landing_coats
        LandingDomain.WET -> Res.string.landing_wet
        LandingDomain.LAMPS -> Res.string.landing_lamps
        LandingDomain.HEAVY -> Res.string.landing_heavy
        LandingDomain.BEDROOM -> Res.string.landing_bedroom
        LandingDomain.CROWD -> Res.string.landing_crowd
        LandingDomain.ECHO -> Res.string.landing_echo
    }

internal val LandingDomain.isText: StringResource
    get() = when (this) {
        LandingDomain.COATS -> Res.string.landing_coats_is
        LandingDomain.WET -> Res.string.landing_wet_is
        LandingDomain.LAMPS -> Res.string.landing_lamps_is
        LandingDomain.HEAVY -> Res.string.landing_heavy_is
        LandingDomain.BEDROOM -> Res.string.landing_bedroom_is
        LandingDomain.CROWD -> Res.string.landing_crowd_is
        LandingDomain.ECHO -> Res.string.landing_echo_is
    }
