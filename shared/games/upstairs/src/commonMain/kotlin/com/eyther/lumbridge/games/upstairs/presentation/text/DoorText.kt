package com.eyther.lumbridge.games.upstairs.presentation.text

import com.eyther.lumbridge.games.upstairs.domain.model.DoorDomain
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.door_ajar
import com.eyther.lumbridge.games.upstairs.generated.resources.door_boss
import com.eyther.lumbridge.games.upstairs.generated.resources.door_breathing
import com.eyther.lumbridge.games.upstairs.generated.resources.door_coffin
import com.eyther.lumbridge.games.upstairs.generated.resources.door_plain
import com.eyther.lumbridge.games.upstairs.generated.resources.door_swap_table
import com.eyther.lumbridge.games.upstairs.generated.resources.door_tea
import com.eyther.lumbridge.games.upstairs.generated.resources.door_workbench
import org.jetbrains.compose.resources.StringResource

internal val DoorDomain.nameText: StringResource
    get() = when (this) {
        DoorDomain.PLAIN -> Res.string.door_plain
        DoorDomain.BREATHING -> Res.string.door_breathing
        DoorDomain.TEA -> Res.string.door_tea
        DoorDomain.COFFIN -> Res.string.door_coffin
        DoorDomain.WORKBENCH -> Res.string.door_workbench
        DoorDomain.SWAP_TABLE -> Res.string.door_swap_table
        DoorDomain.AJAR -> Res.string.door_ajar
        DoorDomain.BOSS -> Res.string.door_boss
    }
