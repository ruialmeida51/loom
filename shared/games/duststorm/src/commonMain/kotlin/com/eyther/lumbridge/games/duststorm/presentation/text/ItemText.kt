package com.eyther.lumbridge.games.duststorm.presentation.text

import com.eyther.lumbridge.games.duststorm.domain.model.StormItemDomain
import com.eyther.lumbridge.games.duststorm.generated.resources.Res
import com.eyther.lumbridge.games.duststorm.generated.resources.battery
import com.eyther.lumbridge.games.duststorm.generated.resources.battery_does
import com.eyther.lumbridge.games.duststorm.generated.resources.cardigan
import com.eyther.lumbridge.games.duststorm.generated.resources.cardigan_does
import com.eyther.lumbridge.games.duststorm.generated.resources.coffee
import com.eyther.lumbridge.games.duststorm.generated.resources.coffee_does
import com.eyther.lumbridge.games.duststorm.generated.resources.doorbell
import com.eyther.lumbridge.games.duststorm.generated.resources.doorbell_does
import com.eyther.lumbridge.games.duststorm.generated.resources.fairy_lights
import com.eyther.lumbridge.games.duststorm.generated.resources.fairy_lights_does
import com.eyther.lumbridge.games.duststorm.generated.resources.honey
import com.eyther.lumbridge.games.duststorm.generated.resources.honey_does
import com.eyther.lumbridge.games.duststorm.generated.resources.lucky_button
import com.eyther.lumbridge.games.duststorm.generated.resources.lucky_button_does
import com.eyther.lumbridge.games.duststorm.generated.resources.mittens
import com.eyther.lumbridge.games.duststorm.generated.resources.mittens_does
import com.eyther.lumbridge.games.duststorm.generated.resources.piggy_bank
import com.eyther.lumbridge.games.duststorm.generated.resources.piggy_bank_does
import com.eyther.lumbridge.games.duststorm.generated.resources.pockets
import com.eyther.lumbridge.games.duststorm.generated.resources.pockets_does
import com.eyther.lumbridge.games.duststorm.generated.resources.rubber_band
import com.eyther.lumbridge.games.duststorm.generated.resources.rubber_band_does
import com.eyther.lumbridge.games.duststorm.generated.resources.slippers
import com.eyther.lumbridge.games.duststorm.generated.resources.slippers_does
import com.eyther.lumbridge.games.duststorm.generated.resources.spoon
import com.eyther.lumbridge.games.duststorm.generated.resources.spoon_does
import com.eyther.lumbridge.games.duststorm.generated.resources.spring
import com.eyther.lumbridge.games.duststorm.generated.resources.spring_does
import org.jetbrains.compose.resources.StringResource

internal val StormItemDomain.nameText: StringResource
    get() = when (this) {
        StormItemDomain.MITTENS -> Res.string.mittens
        StormItemDomain.FAIRY_LIGHTS -> Res.string.fairy_lights
        StormItemDomain.SPRING -> Res.string.spring
        StormItemDomain.SPOON -> Res.string.spoon
        StormItemDomain.SLIPPERS -> Res.string.slippers
        StormItemDomain.LUCKY_BUTTON -> Res.string.lucky_button
        StormItemDomain.HONEY -> Res.string.honey
        StormItemDomain.POCKETS -> Res.string.pockets
        StormItemDomain.RUBBER_BAND -> Res.string.rubber_band
        StormItemDomain.COFFEE -> Res.string.coffee
        StormItemDomain.PIGGY_BANK -> Res.string.piggy_bank
        StormItemDomain.CARDIGAN -> Res.string.cardigan
        StormItemDomain.DOORBELL -> Res.string.doorbell
        StormItemDomain.BATTERY -> Res.string.battery
    }

internal val StormItemDomain.doesText: StringResource
    get() = when (this) {
        StormItemDomain.MITTENS -> Res.string.mittens_does
        StormItemDomain.FAIRY_LIGHTS -> Res.string.fairy_lights_does
        StormItemDomain.SPRING -> Res.string.spring_does
        StormItemDomain.SPOON -> Res.string.spoon_does
        StormItemDomain.SLIPPERS -> Res.string.slippers_does
        StormItemDomain.LUCKY_BUTTON -> Res.string.lucky_button_does
        StormItemDomain.HONEY -> Res.string.honey_does
        StormItemDomain.POCKETS -> Res.string.pockets_does
        StormItemDomain.RUBBER_BAND -> Res.string.rubber_band_does
        StormItemDomain.COFFEE -> Res.string.coffee_does
        StormItemDomain.PIGGY_BANK -> Res.string.piggy_bank_does
        StormItemDomain.CARDIGAN -> Res.string.cardigan_does
        StormItemDomain.DOORBELL -> Res.string.doorbell_does
        StormItemDomain.BATTERY -> Res.string.battery_does
    }
