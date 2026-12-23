package com.eyther.lumbridge.games.nestguard.presentation.text

import com.eyther.lumbridge.games.nestguard.domain.model.GearDomain
import com.eyther.lumbridge.games.nestguard.generated.resources.Res
import com.eyther.lumbridge.games.nestguard.generated.resources.gear_bell
import com.eyther.lumbridge.games.nestguard.generated.resources.gear_bell_does
import com.eyther.lumbridge.games.nestguard.generated.resources.gear_bow
import com.eyther.lumbridge.games.nestguard.generated.resources.gear_bow_does
import com.eyther.lumbridge.games.nestguard.generated.resources.gear_cosy
import com.eyther.lumbridge.games.nestguard.generated.resources.gear_cosy_does
import com.eyther.lumbridge.games.nestguard.generated.resources.gear_crown
import com.eyther.lumbridge.games.nestguard.generated.resources.gear_crown_does
import com.eyther.lumbridge.games.nestguard.generated.resources.gear_nightcap
import com.eyther.lumbridge.games.nestguard.generated.resources.gear_nightcap_does
import com.eyther.lumbridge.games.nestguard.generated.resources.gear_sock
import com.eyther.lumbridge.games.nestguard.generated.resources.gear_sock_does
import com.eyther.lumbridge.games.nestguard.generated.resources.gear_thimble
import com.eyther.lumbridge.games.nestguard.generated.resources.gear_thimble_does
import org.jetbrains.compose.resources.StringResource

internal val GearDomain.nameText: StringResource
    get() = when (this) {
        GearDomain.THIMBLE -> Res.string.gear_thimble
        GearDomain.COSY -> Res.string.gear_cosy
        GearDomain.BELL -> Res.string.gear_bell
        GearDomain.BOW -> Res.string.gear_bow
        GearDomain.CROWN -> Res.string.gear_crown
        GearDomain.SOCK -> Res.string.gear_sock
        GearDomain.NIGHTCAP -> Res.string.gear_nightcap
    }

internal val GearDomain.doesText: StringResource
    get() = when (this) {
        GearDomain.THIMBLE -> Res.string.gear_thimble_does
        GearDomain.COSY -> Res.string.gear_cosy_does
        GearDomain.BELL -> Res.string.gear_bell_does
        GearDomain.BOW -> Res.string.gear_bow_does
        GearDomain.CROWN -> Res.string.gear_crown_does
        GearDomain.SOCK -> Res.string.gear_sock_does
        GearDomain.NIGHTCAP -> Res.string.gear_nightcap_does
    }
