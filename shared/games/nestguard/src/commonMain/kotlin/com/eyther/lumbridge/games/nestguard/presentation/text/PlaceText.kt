package com.eyther.lumbridge.games.nestguard.presentation.text

import com.eyther.lumbridge.games.nestguard.domain.model.PlaceDomain
import com.eyther.lumbridge.games.nestguard.generated.resources.Res
import com.eyther.lumbridge.games.nestguard.generated.resources.stairs
import org.jetbrains.compose.resources.StringResource

internal val PlaceDomain.nameText: StringResource
    get() = when (this) {
        is PlaceDomain.Level -> level.nameText
        is PlaceDomain.Stairs -> Res.string.stairs
    }
