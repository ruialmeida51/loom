package com.eyther.lumbridge.games.duststorm.presentation.text

import com.eyther.lumbridge.games.duststorm.domain.model.StormUpgradeDomain
import com.eyther.lumbridge.games.duststorm.generated.resources.Res
import com.eyther.lumbridge.games.duststorm.generated.resources.arms
import com.eyther.lumbridge.games.duststorm.generated.resources.arms_does
import com.eyther.lumbridge.games.duststorm.generated.resources.door
import com.eyther.lumbridge.games.duststorm.generated.resources.door_does
import com.eyther.lumbridge.games.duststorm.generated.resources.eyes
import com.eyther.lumbridge.games.duststorm.generated.resources.eyes_does
import com.eyther.lumbridge.games.duststorm.generated.resources.feet
import com.eyther.lumbridge.games.duststorm.generated.resources.feet_does
import com.eyther.lumbridge.games.duststorm.generated.resources.greed
import com.eyther.lumbridge.games.duststorm.generated.resources.greed_does
import com.eyther.lumbridge.games.duststorm.generated.resources.haste
import com.eyther.lumbridge.games.duststorm.generated.resources.haste_does
import com.eyther.lumbridge.games.duststorm.generated.resources.head_start
import com.eyther.lumbridge.games.duststorm.generated.resources.head_start_does
import com.eyther.lumbridge.games.duststorm.generated.resources.luck
import com.eyther.lumbridge.games.duststorm.generated.resources.luck_does
import com.eyther.lumbridge.games.duststorm.generated.resources.never
import com.eyther.lumbridge.games.duststorm.generated.resources.never_does
import com.eyther.lumbridge.games.duststorm.generated.resources.not_yet
import com.eyther.lumbridge.games.duststorm.generated.resources.not_yet_does
import com.eyther.lumbridge.games.duststorm.generated.resources.one_more
import com.eyther.lumbridge.games.duststorm.generated.resources.one_more_does
import com.eyther.lumbridge.games.duststorm.generated.resources.reach
import com.eyther.lumbridge.games.duststorm.generated.resources.reach_does
import com.eyther.lumbridge.games.duststorm.generated.resources.skin
import com.eyther.lumbridge.games.duststorm.generated.resources.skin_does
import com.eyther.lumbridge.games.duststorm.generated.resources.swaps
import com.eyther.lumbridge.games.duststorm.generated.resources.swaps_does
import com.eyther.lumbridge.games.duststorm.generated.resources.vest
import com.eyther.lumbridge.games.duststorm.generated.resources.vest_does
import org.jetbrains.compose.resources.StringResource

internal val StormUpgradeDomain.nameText: StringResource
    get() = when (this) {
        StormUpgradeDomain.ARMS -> Res.string.arms
        StormUpgradeDomain.VEST -> Res.string.vest
        StormUpgradeDomain.SKIN -> Res.string.skin
        StormUpgradeDomain.FEET -> Res.string.feet
        StormUpgradeDomain.HASTE -> Res.string.haste
        StormUpgradeDomain.EYES -> Res.string.eyes
        StormUpgradeDomain.REACH -> Res.string.reach
        StormUpgradeDomain.LUCK -> Res.string.luck
        StormUpgradeDomain.GREED -> Res.string.greed
        StormUpgradeDomain.NOT_YET -> Res.string.not_yet
        StormUpgradeDomain.SWAPS -> Res.string.swaps
        StormUpgradeDomain.NEVER -> Res.string.never
        StormUpgradeDomain.HEAD_START -> Res.string.head_start
        StormUpgradeDomain.ONE_MORE -> Res.string.one_more
        StormUpgradeDomain.DOOR -> Res.string.door
    }

internal val StormUpgradeDomain.doesText: StringResource
    get() = when (this) {
        StormUpgradeDomain.ARMS -> Res.string.arms_does
        StormUpgradeDomain.VEST -> Res.string.vest_does
        StormUpgradeDomain.SKIN -> Res.string.skin_does
        StormUpgradeDomain.FEET -> Res.string.feet_does
        StormUpgradeDomain.HASTE -> Res.string.haste_does
        StormUpgradeDomain.EYES -> Res.string.eyes_does
        StormUpgradeDomain.REACH -> Res.string.reach_does
        StormUpgradeDomain.LUCK -> Res.string.luck_does
        StormUpgradeDomain.GREED -> Res.string.greed_does
        StormUpgradeDomain.NOT_YET -> Res.string.not_yet_does
        StormUpgradeDomain.SWAPS -> Res.string.swaps_does
        StormUpgradeDomain.NEVER -> Res.string.never_does
        StormUpgradeDomain.HEAD_START -> Res.string.head_start_does
        StormUpgradeDomain.ONE_MORE -> Res.string.one_more_does
        StormUpgradeDomain.DOOR -> Res.string.door_does
    }
