package com.eyther.lumbridge.games.nestguard.presentation.text

import com.eyther.lumbridge.games.nestguard.domain.model.PowerDomain
import com.eyther.lumbridge.games.nestguard.generated.resources.Res
import com.eyther.lumbridge.games.nestguard.generated.resources.power_honey
import com.eyther.lumbridge.games.nestguard.generated.resources.power_honey_does
import com.eyther.lumbridge.games.nestguard.generated.resources.power_scare
import com.eyther.lumbridge.games.nestguard.generated.resources.power_scare_does
import com.eyther.lumbridge.games.nestguard.generated.resources.power_steam
import com.eyther.lumbridge.games.nestguard.generated.resources.power_steam_does
import org.jetbrains.compose.resources.StringResource

internal val PowerDomain.nameText: StringResource
    get() = when (this) {
        PowerDomain.STEAM -> Res.string.power_steam
        PowerDomain.SCARE -> Res.string.power_scare
        PowerDomain.HONEY -> Res.string.power_honey
    }

internal val PowerDomain.doesText: StringResource
    get() = when (this) {
        PowerDomain.STEAM -> Res.string.power_steam_does
        PowerDomain.SCARE -> Res.string.power_scare_does
        PowerDomain.HONEY -> Res.string.power_honey_does
    }
