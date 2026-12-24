package com.eyther.lumbridge.games.nestguard.presentation.text

import com.eyther.lumbridge.games.nestguard.domain.model.RoomDomain
import com.eyther.lumbridge.games.nestguard.generated.resources.Res
import com.eyther.lumbridge.games.nestguard.generated.resources.room_attic
import com.eyther.lumbridge.games.nestguard.generated.resources.room_kitchen
import com.eyther.lumbridge.games.nestguard.generated.resources.room_living_room
import com.eyther.lumbridge.games.nestguard.generated.resources.stairs
import org.jetbrains.compose.resources.StringResource

internal val RoomDomain.nameText: StringResource
    get() = when (this) {
        RoomDomain.KITCHEN -> Res.string.room_kitchen
        RoomDomain.LIVING_ROOM -> Res.string.room_living_room
        RoomDomain.ATTIC -> Res.string.room_attic
        RoomDomain.STAIRS -> Res.string.stairs
    }
