package com.eyther.lumbridge.games.duststorm.presentation.text

import com.eyther.lumbridge.games.duststorm.domain.model.StormFindDomain
import com.eyther.lumbridge.games.duststorm.generated.resources.Res
import com.eyther.lumbridge.games.duststorm.generated.resources.alarm
import com.eyther.lumbridge.games.duststorm.generated.resources.bram
import com.eyther.lumbridge.games.duststorm.generated.resources.cushion
import com.eyther.lumbridge.games.duststorm.generated.resources.ducks
import com.eyther.lumbridge.games.duststorm.generated.resources.duke
import com.eyther.lumbridge.games.duststorm.generated.resources.fatima
import com.eyther.lumbridge.games.duststorm.generated.resources.find_alarm
import com.eyther.lumbridge.games.duststorm.generated.resources.find_cushion
import com.eyther.lumbridge.games.duststorm.generated.resources.find_dawn
import com.eyther.lumbridge.games.duststorm.generated.resources.find_ducks
import com.eyther.lumbridge.games.duststorm.generated.resources.find_duke
import com.eyther.lumbridge.games.duststorm.generated.resources.find_fatima
import com.eyther.lumbridge.games.duststorm.generated.resources.find_garden
import com.eyther.lumbridge.games.duststorm.generated.resources.find_hanger
import com.eyther.lumbridge.games.duststorm.generated.resources.find_ideas
import com.eyther.lumbridge.games.duststorm.generated.resources.find_kitchen
import com.eyther.lumbridge.games.duststorm.generated.resources.find_landlord
import com.eyther.lumbridge.games.duststorm.generated.resources.find_marbles
import com.eyther.lumbridge.games.duststorm.generated.resources.find_number_six
import com.eyther.lumbridge.games.duststorm.generated.resources.find_pip
import com.eyther.lumbridge.games.duststorm.generated.resources.find_robot
import com.eyther.lumbridge.games.duststorm.generated.resources.find_toast
import com.eyther.lumbridge.games.duststorm.generated.resources.find_wick
import com.eyther.lumbridge.games.duststorm.generated.resources.hanger
import com.eyther.lumbridge.games.duststorm.generated.resources.ideas
import com.eyther.lumbridge.games.duststorm.generated.resources.landlord
import com.eyther.lumbridge.games.duststorm.generated.resources.marbles
import com.eyther.lumbridge.games.duststorm.generated.resources.number_six
import com.eyther.lumbridge.games.duststorm.generated.resources.pip
import com.eyther.lumbridge.games.duststorm.generated.resources.robot
import com.eyther.lumbridge.games.duststorm.generated.resources.room_attic
import com.eyther.lumbridge.games.duststorm.generated.resources.room_garden
import com.eyther.lumbridge.games.duststorm.generated.resources.room_kitchen
import com.eyther.lumbridge.games.duststorm.generated.resources.toast
import com.eyther.lumbridge.games.duststorm.generated.resources.wick
import org.jetbrains.compose.resources.StringResource

internal val StormFindDomain.nameText: StringResource
    get() = when (this) {
        StormFindDomain.PIP -> Res.string.pip
        StormFindDomain.DUCKS -> Res.string.ducks
        StormFindDomain.MARBLES -> Res.string.marbles
        StormFindDomain.KITCHEN -> Res.string.room_kitchen
        StormFindDomain.IDEAS -> Res.string.ideas
        StormFindDomain.WICK -> Res.string.wick
        StormFindDomain.HANGER -> Res.string.hanger
        StormFindDomain.TOAST -> Res.string.toast
        StormFindDomain.BRAM -> Res.string.bram
        StormFindDomain.ATTIC -> Res.string.room_attic
        StormFindDomain.ROBOT -> Res.string.robot
        StormFindDomain.ALARM -> Res.string.alarm
        StormFindDomain.FATIMA -> Res.string.fatima
        StormFindDomain.CUSHION -> Res.string.cushion
        StormFindDomain.NUMBER_SIX -> Res.string.number_six
        StormFindDomain.GARDEN -> Res.string.room_garden
        StormFindDomain.DUKE -> Res.string.duke
        StormFindDomain.LANDLORD -> Res.string.landlord
    }

// What has to be done for it.
internal val StormFindDomain.deedText: StringResource
    get() = when (this) {
        StormFindDomain.PIP -> Res.string.find_pip
        StormFindDomain.DUCKS -> Res.string.find_ducks
        StormFindDomain.MARBLES -> Res.string.find_marbles
        StormFindDomain.KITCHEN -> Res.string.find_kitchen
        StormFindDomain.IDEAS -> Res.string.find_ideas
        StormFindDomain.WICK -> Res.string.find_wick
        StormFindDomain.HANGER -> Res.string.find_hanger
        StormFindDomain.TOAST -> Res.string.find_toast
        StormFindDomain.BRAM -> Res.string.find_dawn
        StormFindDomain.ATTIC -> Res.string.find_dawn
        StormFindDomain.ROBOT -> Res.string.find_robot
        StormFindDomain.ALARM -> Res.string.find_alarm
        StormFindDomain.FATIMA -> Res.string.find_fatima
        StormFindDomain.CUSHION -> Res.string.find_cushion
        StormFindDomain.NUMBER_SIX -> Res.string.find_number_six
        StormFindDomain.GARDEN -> Res.string.find_garden
        StormFindDomain.DUKE -> Res.string.find_duke
        StormFindDomain.LANDLORD -> Res.string.find_landlord
    }
