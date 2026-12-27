package com.eyther.lumbridge.games.duststorm.presentation.text

import com.eyther.lumbridge.games.duststorm.domain.model.StormHeroDomain
import com.eyther.lumbridge.games.duststorm.generated.resources.Res
import com.eyther.lumbridge.games.duststorm.generated.resources.bram
import com.eyther.lumbridge.games.duststorm.generated.resources.bram_does
import com.eyther.lumbridge.games.duststorm.generated.resources.duke
import com.eyther.lumbridge.games.duststorm.generated.resources.duke_does
import com.eyther.lumbridge.games.duststorm.generated.resources.fatima
import com.eyther.lumbridge.games.duststorm.generated.resources.fatima_does
import com.eyther.lumbridge.games.duststorm.generated.resources.landlord
import com.eyther.lumbridge.games.duststorm.generated.resources.landlord_does
import com.eyther.lumbridge.games.duststorm.generated.resources.moss
import com.eyther.lumbridge.games.duststorm.generated.resources.moss_does
import com.eyther.lumbridge.games.duststorm.generated.resources.number_six
import com.eyther.lumbridge.games.duststorm.generated.resources.number_six_does
import com.eyther.lumbridge.games.duststorm.generated.resources.pip
import com.eyther.lumbridge.games.duststorm.generated.resources.pip_does
import com.eyther.lumbridge.games.duststorm.generated.resources.wick
import com.eyther.lumbridge.games.duststorm.generated.resources.wick_does
import org.jetbrains.compose.resources.StringResource

internal val StormHeroDomain.nameText: StringResource
    get() = when (this) {
        StormHeroDomain.MOSS -> Res.string.moss
        StormHeroDomain.PIP -> Res.string.pip
        StormHeroDomain.WICK -> Res.string.wick
        StormHeroDomain.BRAM -> Res.string.bram
        StormHeroDomain.FATIMA -> Res.string.fatima
        StormHeroDomain.NUMBER_SIX -> Res.string.number_six
        StormHeroDomain.DUKE -> Res.string.duke
        StormHeroDomain.LANDLORD -> Res.string.landlord
    }

internal val StormHeroDomain.doesText: StringResource
    get() = when (this) {
        StormHeroDomain.MOSS -> Res.string.moss_does
        StormHeroDomain.PIP -> Res.string.pip_does
        StormHeroDomain.WICK -> Res.string.wick_does
        StormHeroDomain.BRAM -> Res.string.bram_does
        StormHeroDomain.FATIMA -> Res.string.fatima_does
        StormHeroDomain.NUMBER_SIX -> Res.string.number_six_does
        StormHeroDomain.DUKE -> Res.string.duke_does
        StormHeroDomain.LANDLORD -> Res.string.landlord_does
    }
