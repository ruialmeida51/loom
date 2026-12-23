package com.eyther.lumbridge.games.upstairs.presentation.text

import com.eyther.lumbridge.games.upstairs.domain.model.OddRoomDomain
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.odd_bath
import com.eyther.lumbridge.games.upstairs.generated.resources.odd_bath_text
import com.eyther.lumbridge.games.upstairs.generated.resources.odd_portrait
import com.eyther.lumbridge.games.upstairs.generated.resources.odd_portrait_text
import com.eyther.lumbridge.games.upstairs.generated.resources.odd_sleeper
import com.eyther.lumbridge.games.upstairs.generated.resources.odd_sleeper_text
import com.eyther.lumbridge.games.upstairs.generated.resources.odd_stairs_down
import com.eyther.lumbridge.games.upstairs.generated.resources.odd_stairs_down_text
import com.eyther.lumbridge.games.upstairs.generated.resources.odd_telephone
import com.eyther.lumbridge.games.upstairs.generated.resources.odd_telephone_text
import org.jetbrains.compose.resources.StringResource

internal val OddRoomDomain.titleText: StringResource
    get() = when (this) {
        OddRoomDomain.SLEEPER -> Res.string.odd_sleeper
        OddRoomDomain.PORTRAIT -> Res.string.odd_portrait
        OddRoomDomain.BATH -> Res.string.odd_bath
        OddRoomDomain.STAIRS_DOWN -> Res.string.odd_stairs_down
        OddRoomDomain.TELEPHONE -> Res.string.odd_telephone
    }

internal val OddRoomDomain.text: StringResource
    get() = when (this) {
        OddRoomDomain.SLEEPER -> Res.string.odd_sleeper_text
        OddRoomDomain.PORTRAIT -> Res.string.odd_portrait_text
        OddRoomDomain.BATH -> Res.string.odd_bath_text
        OddRoomDomain.STAIRS_DOWN -> Res.string.odd_stairs_down_text
        OddRoomDomain.TELEPHONE -> Res.string.odd_telephone_text
    }
