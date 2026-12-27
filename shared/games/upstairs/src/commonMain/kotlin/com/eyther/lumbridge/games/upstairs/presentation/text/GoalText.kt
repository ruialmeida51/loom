package com.eyther.lumbridge.games.upstairs.presentation.text

import com.eyther.lumbridge.games.upstairs.domain.model.GoalDomain
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.goal_alterations
import com.eyther.lumbridge.games.upstairs.generated.resources.goal_big_stairs
import com.eyther.lumbridge.games.upstairs.generated.resources.goal_charms_sold
import com.eyther.lumbridge.games.upstairs.generated.resources.goal_climbs
import com.eyther.lumbridge.games.upstairs.generated.resources.goal_climbs_won
import com.eyther.lumbridge.games.upstairs.generated.resources.goal_digits_in_one_hand
import com.eyther.lumbridge.games.upstairs.generated.resources.goal_flushes
import com.eyther.lumbridge.games.upstairs.generated.resources.goal_fours_alike
import com.eyther.lumbridge.games.upstairs.generated.resources.goal_full_houses
import com.eyther.lumbridge.games.upstairs.generated.resources.goal_ghost_notes
import com.eyther.lumbridge.games.upstairs.generated.resources.goal_hands
import com.eyther.lumbridge.games.upstairs.generated.resources.goal_parcels_opened
import com.eyther.lumbridge.games.upstairs.generated.resources.goal_secret_hands
import com.eyther.lumbridge.games.upstairs.generated.resources.goal_sneaks
import com.eyther.lumbridge.games.upstairs.generated.resources.goal_stairs_in_one_climb
import com.eyther.lumbridge.games.upstairs.generated.resources.goal_straights
import com.eyther.lumbridge.games.upstairs.generated.resources.goal_treats_used
import org.jetbrains.compose.resources.StringResource

internal val GoalDomain.nameText: StringResource
    get() = when (this) {
        GoalDomain.STAIRS_IN_ONE_CLIMB -> Res.string.goal_stairs_in_one_climb
        GoalDomain.CLIMBS -> Res.string.goal_climbs
        GoalDomain.CLIMBS_WON -> Res.string.goal_climbs_won
        GoalDomain.BIG_STAIRS -> Res.string.goal_big_stairs
        GoalDomain.HANDS -> Res.string.goal_hands
        GoalDomain.STRAIGHTS -> Res.string.goal_straights
        GoalDomain.FLUSHES -> Res.string.goal_flushes
        GoalDomain.FULL_HOUSES -> Res.string.goal_full_houses
        GoalDomain.FOURS_ALIKE -> Res.string.goal_fours_alike
        GoalDomain.SECRET_HANDS -> Res.string.goal_secret_hands
        GoalDomain.DIGITS_IN_ONE_HAND -> Res.string.goal_digits_in_one_hand
        GoalDomain.CHARMS_SOLD -> Res.string.goal_charms_sold
        GoalDomain.TREATS_USED -> Res.string.goal_treats_used
        GoalDomain.SNEAKS -> Res.string.goal_sneaks
        GoalDomain.PARCELS_OPENED -> Res.string.goal_parcels_opened
        GoalDomain.ALTERATIONS -> Res.string.goal_alterations
        GoalDomain.GHOST_NOTES -> Res.string.goal_ghost_notes
    }
