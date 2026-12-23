package com.eyther.lumbridge.games.upstairs.presentation.text

import com.eyther.lumbridge.games.upstairs.domain.model.HeroDomain
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.hero_bram
import com.eyther.lumbridge.games.upstairs.generated.resources.hero_bram_plays
import com.eyther.lumbridge.games.upstairs.generated.resources.hero_moss
import com.eyther.lumbridge.games.upstairs.generated.resources.hero_moss_plays
import com.eyther.lumbridge.games.upstairs.generated.resources.hero_pip
import com.eyther.lumbridge.games.upstairs.generated.resources.hero_pip_plays
import com.eyther.lumbridge.games.upstairs.generated.resources.hero_wick
import com.eyther.lumbridge.games.upstairs.generated.resources.hero_wick_plays
import org.jetbrains.compose.resources.StringResource

internal val HeroDomain.nameText: StringResource
    get() = when (this) {
        HeroDomain.MOSS -> Res.string.hero_moss
        HeroDomain.PIP -> Res.string.hero_pip
        HeroDomain.WICK -> Res.string.hero_wick
        HeroDomain.BRAM -> Res.string.hero_bram
    }

internal val HeroDomain.playsText: StringResource
    get() = when (this) {
        HeroDomain.MOSS -> Res.string.hero_moss_plays
        HeroDomain.PIP -> Res.string.hero_pip_plays
        HeroDomain.WICK -> Res.string.hero_wick_plays
        HeroDomain.BRAM -> Res.string.hero_bram_plays
    }
