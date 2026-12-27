package com.eyther.lumbridge.games.duststorm.presentation.text

import com.eyther.lumbridge.games.duststorm.domain.model.StormRoomDomain
import com.eyther.lumbridge.games.duststorm.generated.resources.Res
import com.eyther.lumbridge.games.duststorm.generated.resources.room_attic
import com.eyther.lumbridge.games.duststorm.generated.resources.room_attic_text
import com.eyther.lumbridge.games.duststorm.generated.resources.room_garden
import com.eyther.lumbridge.games.duststorm.generated.resources.room_garden_text
import com.eyther.lumbridge.games.duststorm.generated.resources.room_kitchen
import com.eyther.lumbridge.games.duststorm.generated.resources.room_kitchen_text
import com.eyther.lumbridge.games.duststorm.generated.resources.room_living_room
import com.eyther.lumbridge.games.duststorm.generated.resources.room_living_room_text
import org.jetbrains.compose.resources.StringResource

internal val StormRoomDomain.nameText: StringResource
    get() = when (this) {
        StormRoomDomain.LIVING_ROOM -> Res.string.room_living_room
        StormRoomDomain.KITCHEN -> Res.string.room_kitchen
        StormRoomDomain.ATTIC -> Res.string.room_attic
        StormRoomDomain.GARDEN -> Res.string.room_garden
    }

internal val StormRoomDomain.aboutText: StringResource
    get() = when (this) {
        StormRoomDomain.LIVING_ROOM -> Res.string.room_living_room_text
        StormRoomDomain.KITCHEN -> Res.string.room_kitchen_text
        StormRoomDomain.ATTIC -> Res.string.room_attic_text
        StormRoomDomain.GARDEN -> Res.string.room_garden_text
    }
