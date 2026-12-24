package com.eyther.lumbridge.games.nestguard.presentation.text

import com.eyther.lumbridge.games.nestguard.domain.model.WayDomain
import com.eyther.lumbridge.games.nestguard.generated.resources.Res
import com.eyther.lumbridge.games.nestguard.generated.resources.way_big_thorn
import com.eyther.lumbridge.games.nestguard.generated.resources.way_big_thorn_does
import com.eyther.lumbridge.games.nestguard.generated.resources.way_doorstop
import com.eyther.lumbridge.games.nestguard.generated.resources.way_doorstop_does
import com.eyther.lumbridge.games.nestguard.generated.resources.way_lighthouse
import com.eyther.lumbridge.games.nestguard.generated.resources.way_lighthouse_does
import com.eyther.lumbridge.games.nestguard.generated.resources.way_needle_storm
import com.eyther.lumbridge.games.nestguard.generated.resources.way_needle_storm_does
import com.eyther.lumbridge.games.nestguard.generated.resources.way_night_light
import com.eyther.lumbridge.games.nestguard.generated.resources.way_night_light_does
import com.eyther.lumbridge.games.nestguard.generated.resources.way_pressure
import com.eyther.lumbridge.games.nestguard.generated.resources.way_pressure_does
import com.eyther.lumbridge.games.nestguard.generated.resources.way_tea_rain
import com.eyther.lumbridge.games.nestguard.generated.resources.way_tea_rain_does
import com.eyther.lumbridge.games.nestguard.generated.resources.way_whirl
import com.eyther.lumbridge.games.nestguard.generated.resources.way_whirl_does
import org.jetbrains.compose.resources.StringResource

internal val WayDomain.nameText: StringResource
    get() = when (this) {
        WayDomain.NEEDLE_STORM -> Res.string.way_needle_storm
        WayDomain.BIG_THORN -> Res.string.way_big_thorn
        WayDomain.PRESSURE -> Res.string.way_pressure
        WayDomain.TEA_RAIN -> Res.string.way_tea_rain
        WayDomain.LIGHTHOUSE -> Res.string.way_lighthouse
        WayDomain.NIGHT_LIGHT -> Res.string.way_night_light
        WayDomain.DOORSTOP -> Res.string.way_doorstop
        WayDomain.WHIRL -> Res.string.way_whirl
    }

internal val WayDomain.doesText: StringResource
    get() = when (this) {
        WayDomain.NEEDLE_STORM -> Res.string.way_needle_storm_does
        WayDomain.BIG_THORN -> Res.string.way_big_thorn_does
        WayDomain.PRESSURE -> Res.string.way_pressure_does
        WayDomain.TEA_RAIN -> Res.string.way_tea_rain_does
        WayDomain.LIGHTHOUSE -> Res.string.way_lighthouse_does
        WayDomain.NIGHT_LIGHT -> Res.string.way_night_light_does
        WayDomain.DOORSTOP -> Res.string.way_doorstop_does
        WayDomain.WHIRL -> Res.string.way_whirl_does
    }
