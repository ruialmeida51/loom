package com.eyther.lumbridge.games.duststorm.presentation.text

import com.eyther.lumbridge.games.duststorm.domain.model.StormItemDomain
import com.eyther.lumbridge.games.duststorm.generated.resources.Res
import com.eyther.lumbridge.games.duststorm.generated.resources.fairy_lights
import com.eyther.lumbridge.games.duststorm.generated.resources.fairy_lights_does
import com.eyther.lumbridge.games.duststorm.generated.resources.honey
import com.eyther.lumbridge.games.duststorm.generated.resources.honey_does
import com.eyther.lumbridge.games.duststorm.generated.resources.lucky_button
import com.eyther.lumbridge.games.duststorm.generated.resources.lucky_button_does
import com.eyther.lumbridge.games.duststorm.generated.resources.mittens
import com.eyther.lumbridge.games.duststorm.generated.resources.mittens_does
import com.eyther.lumbridge.games.duststorm.generated.resources.pockets
import com.eyther.lumbridge.games.duststorm.generated.resources.pockets_does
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
    }
