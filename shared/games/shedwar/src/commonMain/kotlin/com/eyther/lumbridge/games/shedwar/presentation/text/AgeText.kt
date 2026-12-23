package com.eyther.lumbridge.games.shedwar.presentation.text

import com.eyther.lumbridge.games.shedwar.domain.model.AgeDomain
import com.eyther.lumbridge.games.shedwar.generated.resources.Res
import com.eyther.lumbridge.games.shedwar.generated.resources.age_arcade
import com.eyther.lumbridge.games.shedwar.generated.resources.age_haunt
import com.eyther.lumbridge.games.shedwar.generated.resources.age_paws
import com.eyther.lumbridge.games.shedwar.generated.resources.age_stars
import com.eyther.lumbridge.games.shedwar.generated.resources.age_stone
import org.jetbrains.compose.resources.StringResource

internal val AgeDomain.nameText: StringResource
    get() = when (this) {
        AgeDomain.STONE -> Res.string.age_stone
        AgeDomain.HAUNT -> Res.string.age_haunt
        AgeDomain.PAWS -> Res.string.age_paws
        AgeDomain.ARCADE -> Res.string.age_arcade
        AgeDomain.STARS -> Res.string.age_stars
    }
