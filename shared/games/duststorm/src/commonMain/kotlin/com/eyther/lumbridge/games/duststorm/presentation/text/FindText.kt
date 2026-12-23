package com.eyther.lumbridge.games.duststorm.presentation.text

import com.eyther.lumbridge.games.duststorm.domain.model.StormFindDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormHeroDomain
import com.eyther.lumbridge.games.duststorm.generated.resources.Res
import com.eyther.lumbridge.games.duststorm.generated.resources.bram
import com.eyther.lumbridge.games.duststorm.generated.resources.ducks
import com.eyther.lumbridge.games.duststorm.generated.resources.find_bram
import com.eyther.lumbridge.games.duststorm.generated.resources.find_ducks
import com.eyther.lumbridge.games.duststorm.generated.resources.find_marbles
import com.eyther.lumbridge.games.duststorm.generated.resources.find_pip
import com.eyther.lumbridge.games.duststorm.generated.resources.find_toast
import com.eyther.lumbridge.games.duststorm.generated.resources.find_wick
import com.eyther.lumbridge.games.duststorm.generated.resources.marbles
import com.eyther.lumbridge.games.duststorm.generated.resources.pip
import com.eyther.lumbridge.games.duststorm.generated.resources.toast
import com.eyther.lumbridge.games.duststorm.generated.resources.wick
import org.jetbrains.compose.resources.StringResource

internal val StormFindDomain.nameText: StringResource
    get() = when (this) {
        StormFindDomain.PIP -> Res.string.pip
        StormFindDomain.DUCKS -> Res.string.ducks
        StormFindDomain.MARBLES -> Res.string.marbles
        StormFindDomain.WICK -> Res.string.wick
        StormFindDomain.TOAST -> Res.string.toast
        StormFindDomain.BRAM -> Res.string.bram
    }

// What has to be done for it.
internal val StormFindDomain.deedText: StringResource
    get() = when (this) {
        StormFindDomain.PIP -> Res.string.find_pip
        StormFindDomain.DUCKS -> Res.string.find_ducks
        StormFindDomain.MARBLES -> Res.string.find_marbles
        StormFindDomain.WICK -> Res.string.find_wick
        StormFindDomain.TOAST -> Res.string.find_toast
        StormFindDomain.BRAM -> Res.string.find_bram
    }

// Null for the one who was there from the start.
internal val StormHeroDomain.deedText: StringResource?
    get() = when (this) {
        StormHeroDomain.MOSS -> null
        StormHeroDomain.PIP -> Res.string.find_pip
        StormHeroDomain.WICK -> Res.string.find_wick
        StormHeroDomain.BRAM -> Res.string.find_bram
    }
