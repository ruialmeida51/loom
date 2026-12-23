package com.eyther.lumbridge.games.duststorm.presentation.text

import com.eyther.lumbridge.games.duststorm.domain.model.StormHeroDomain
import com.eyther.lumbridge.games.duststorm.generated.resources.Res
import com.eyther.lumbridge.games.duststorm.generated.resources.bram
import com.eyther.lumbridge.games.duststorm.generated.resources.bram_does
import com.eyther.lumbridge.games.duststorm.generated.resources.moss
import com.eyther.lumbridge.games.duststorm.generated.resources.moss_does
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
    }

internal val StormHeroDomain.doesText: StringResource
    get() = when (this) {
        StormHeroDomain.MOSS -> Res.string.moss_does
        StormHeroDomain.PIP -> Res.string.pip_does
        StormHeroDomain.WICK -> Res.string.wick_does
        StormHeroDomain.BRAM -> Res.string.bram_does
    }
