package com.eyther.lumbridge.games.upstairs.presentation.text

import com.eyther.lumbridge.games.upstairs.domain.model.HandKindDomain
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.kind_five_alike
import com.eyther.lumbridge.games.upstairs.generated.resources.kind_five_the_same
import com.eyther.lumbridge.games.upstairs.generated.resources.kind_flush
import com.eyther.lumbridge.games.upstairs.generated.resources.kind_four_alike
import com.eyther.lumbridge.games.upstairs.generated.resources.kind_full_flush
import com.eyther.lumbridge.games.upstairs.generated.resources.kind_full_house
import com.eyther.lumbridge.games.upstairs.generated.resources.kind_high_card
import com.eyther.lumbridge.games.upstairs.generated.resources.kind_pair
import com.eyther.lumbridge.games.upstairs.generated.resources.kind_straight
import com.eyther.lumbridge.games.upstairs.generated.resources.kind_straight_flush
import com.eyther.lumbridge.games.upstairs.generated.resources.kind_three_alike
import com.eyther.lumbridge.games.upstairs.generated.resources.kind_two_pair
import org.jetbrains.compose.resources.StringResource

internal val HandKindDomain.nameText: StringResource
    get() = when (this) {
        HandKindDomain.HIGH_CARD -> Res.string.kind_high_card
        HandKindDomain.PAIR -> Res.string.kind_pair
        HandKindDomain.TWO_PAIR -> Res.string.kind_two_pair
        HandKindDomain.THREE_ALIKE -> Res.string.kind_three_alike
        HandKindDomain.STRAIGHT -> Res.string.kind_straight
        HandKindDomain.FLUSH -> Res.string.kind_flush
        HandKindDomain.FULL_HOUSE -> Res.string.kind_full_house
        HandKindDomain.FOUR_ALIKE -> Res.string.kind_four_alike
        HandKindDomain.STRAIGHT_FLUSH -> Res.string.kind_straight_flush
        HandKindDomain.FIVE_ALIKE -> Res.string.kind_five_alike
        HandKindDomain.FULL_FLUSH -> Res.string.kind_full_flush
        HandKindDomain.FIVE_THE_SAME -> Res.string.kind_five_the_same
    }
