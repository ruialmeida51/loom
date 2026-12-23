package com.eyther.lumbridge.games.nestguard.presentation.text

import com.eyther.lumbridge.games.nestguard.domain.model.RoomDomain
import com.eyther.lumbridge.games.nestguard.generated.resources.Res
import com.eyther.lumbridge.games.nestguard.generated.resources.room_attic
import com.eyther.lumbridge.games.nestguard.generated.resources.room_attic_clean
import com.eyther.lumbridge.games.nestguard.generated.resources.room_attic_wave
import com.eyther.lumbridge.games.nestguard.generated.resources.room_kitchen
import com.eyther.lumbridge.games.nestguard.generated.resources.room_kitchen_clean
import com.eyther.lumbridge.games.nestguard.generated.resources.room_kitchen_wave
import com.eyther.lumbridge.games.nestguard.generated.resources.room_living_room
import com.eyther.lumbridge.games.nestguard.generated.resources.room_living_room_clean
import com.eyther.lumbridge.games.nestguard.generated.resources.room_living_room_wave
import org.jetbrains.compose.resources.StringResource

internal val RoomDomain.nameText: StringResource
    get() = when (this) {
        RoomDomain.KITCHEN -> Res.string.room_kitchen
        RoomDomain.LIVING_ROOM -> Res.string.room_living_room
        RoomDomain.ATTIC -> Res.string.room_attic
    }

internal val RoomDomain.waveText: StringResource
    get() = when (this) {
        RoomDomain.KITCHEN -> Res.string.room_kitchen_wave
        RoomDomain.LIVING_ROOM -> Res.string.room_living_room_wave
        RoomDomain.ATTIC -> Res.string.room_attic_wave
    }

internal val RoomDomain.cleanText: StringResource
    get() = when (this) {
        RoomDomain.KITCHEN -> Res.string.room_kitchen_clean
        RoomDomain.LIVING_ROOM -> Res.string.room_living_room_clean
        RoomDomain.ATTIC -> Res.string.room_attic_clean
    }
