package com.eyther.lumbridge.games.nestguard.presentation.text

import com.eyther.lumbridge.games.nestguard.domain.model.LevelDomain
import com.eyther.lumbridge.games.nestguard.generated.resources.Res
import com.eyther.lumbridge.games.nestguard.generated.resources.level_behind_the_fridge
import com.eyther.lumbridge.games.nestguard.generated.resources.level_both_ends_of_the_rug
import com.eyther.lumbridge.games.nestguard.generated.resources.level_no_bulb
import com.eyther.lumbridge.games.nestguard.generated.resources.level_round_the_drain
import com.eyther.lumbridge.games.nestguard.generated.resources.level_round_the_lamp
import com.eyther.lumbridge.games.nestguard.generated.resources.level_round_the_trunk
import com.eyther.lumbridge.games.nestguard.generated.resources.level_the_photo_box
import com.eyther.lumbridge.games.nestguard.generated.resources.level_the_pillow
import com.eyther.lumbridge.games.nestguard.generated.resources.level_the_radiator
import com.eyther.lumbridge.games.nestguard.generated.resources.level_two_ways_up
import com.eyther.lumbridge.games.nestguard.generated.resources.level_under_the_sofa
import com.eyther.lumbridge.games.nestguard.generated.resources.level_under_the_table
import org.jetbrains.compose.resources.StringResource

internal val LevelDomain.nameText: StringResource
    get() = when (this) {
        LevelDomain.UNDER_THE_TABLE -> Res.string.level_under_the_table
        LevelDomain.BEHIND_THE_FRIDGE -> Res.string.level_behind_the_fridge
        LevelDomain.ROUND_THE_DRAIN -> Res.string.level_round_the_drain
        LevelDomain.THE_PILLOW -> Res.string.level_the_pillow
        LevelDomain.UNDER_THE_SOFA -> Res.string.level_under_the_sofa
        LevelDomain.BOTH_ENDS_OF_THE_RUG -> Res.string.level_both_ends_of_the_rug
        LevelDomain.ROUND_THE_LAMP -> Res.string.level_round_the_lamp
        LevelDomain.THE_RADIATOR -> Res.string.level_the_radiator
        LevelDomain.NO_BULB -> Res.string.level_no_bulb
        LevelDomain.TWO_WAYS_UP -> Res.string.level_two_ways_up
        LevelDomain.ROUND_THE_TRUNK -> Res.string.level_round_the_trunk
        LevelDomain.THE_PHOTO_BOX -> Res.string.level_the_photo_box
    }
