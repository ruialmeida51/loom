package com.eyther.lumbridge.games.duststorm.presentation.text

import com.eyther.lumbridge.games.duststorm.domain.model.StormUpgradeDomain
import com.eyther.lumbridge.games.duststorm.generated.resources.Res
import com.eyther.lumbridge.games.duststorm.generated.resources.arms
import com.eyther.lumbridge.games.duststorm.generated.resources.arms_does
import com.eyther.lumbridge.games.duststorm.generated.resources.eyes
import com.eyther.lumbridge.games.duststorm.generated.resources.eyes_does
import com.eyther.lumbridge.games.duststorm.generated.resources.feet
import com.eyther.lumbridge.games.duststorm.generated.resources.feet_does
import com.eyther.lumbridge.games.duststorm.generated.resources.head_start
import com.eyther.lumbridge.games.duststorm.generated.resources.head_start_does
import com.eyther.lumbridge.games.duststorm.generated.resources.not_yet
import com.eyther.lumbridge.games.duststorm.generated.resources.not_yet_does
import com.eyther.lumbridge.games.duststorm.generated.resources.reach
import com.eyther.lumbridge.games.duststorm.generated.resources.reach_does
import com.eyther.lumbridge.games.duststorm.generated.resources.swaps
import com.eyther.lumbridge.games.duststorm.generated.resources.swaps_does
import com.eyther.lumbridge.games.duststorm.generated.resources.vest
import com.eyther.lumbridge.games.duststorm.generated.resources.vest_does
import com.eyther.lumbridge.games.duststorm.presentation.board.eyes
import org.jetbrains.compose.resources.StringResource

internal val StormUpgradeDomain.nameText: StringResource
    get() = when (this) {
        StormUpgradeDomain.ARMS -> Res.string.arms
        StormUpgradeDomain.VEST -> Res.string.vest
        StormUpgradeDomain.FEET -> Res.string.feet
        StormUpgradeDomain.EYES -> Res.string.eyes
        StormUpgradeDomain.REACH -> Res.string.reach
        StormUpgradeDomain.NOT_YET -> Res.string.not_yet
        StormUpgradeDomain.SWAPS -> Res.string.swaps
        StormUpgradeDomain.HEAD_START -> Res.string.head_start
    }

internal val StormUpgradeDomain.doesText: StringResource
    get() = when (this) {
        StormUpgradeDomain.ARMS -> Res.string.arms_does
        StormUpgradeDomain.VEST -> Res.string.vest_does
        StormUpgradeDomain.FEET -> Res.string.feet_does
        StormUpgradeDomain.EYES -> Res.string.eyes_does
        StormUpgradeDomain.REACH -> Res.string.reach_does
        StormUpgradeDomain.NOT_YET -> Res.string.not_yet_does
        StormUpgradeDomain.SWAPS -> Res.string.swaps_does
        StormUpgradeDomain.HEAD_START -> Res.string.head_start_does
    }
