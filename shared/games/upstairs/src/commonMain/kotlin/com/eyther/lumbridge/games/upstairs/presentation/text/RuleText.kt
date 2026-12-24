package com.eyther.lumbridge.games.upstairs.presentation.text

import com.eyther.lumbridge.games.upstairs.domain.model.RuleDomain
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_cards_taken
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_cards_taken_does
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_charm_naps
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_charm_naps_does
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_charms_nap
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_charms_nap_does
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_double_points
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_double_points_does
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_faces_hidden
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_faces_hidden_does
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_first_hand_halved
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_first_hand_halved_does
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_five_cards_only
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_five_cards_only_does
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_half_value
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_half_value_does
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_kinds_forgotten
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_kinds_forgotten_does
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_more_points
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_more_points_does
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_no_kind_twice
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_no_kind_twice_does
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_no_swaps
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_no_swaps_does
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_one_kind_only
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_one_kind_only_does
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_small_cards_asleep
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_small_cards_asleep_does
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_smaller_hand
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_smaller_hand_does
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_suit_changes
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_suit_changes_does
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_suit_ignored
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_suit_ignored_does
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_toll
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_toll_does
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_two_hands
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_two_hands_does

// Who guards a big stair, and how.
internal val RuleDomain.words: Words
    get() = when (this) {
        RuleDomain.SUIT_IGNORED -> Words(
            name = Res.string.rule_suit_ignored,
            does = Res.string.rule_suit_ignored_does,
        )
        RuleDomain.FIRST_HAND_HALVED -> Words(
            name = Res.string.rule_first_hand_halved,
            does = Res.string.rule_first_hand_halved_does,
        )
        RuleDomain.FACES_HIDDEN -> Words(
            name = Res.string.rule_faces_hidden,
            does = Res.string.rule_faces_hidden_does,
        )
        RuleDomain.NO_KIND_TWICE -> Words(
            name = Res.string.rule_no_kind_twice,
            does = Res.string.rule_no_kind_twice_does,
        )
        RuleDomain.ONE_KIND_ONLY -> Words(
            name = Res.string.rule_one_kind_only,
            does = Res.string.rule_one_kind_only_does,
        )
        RuleDomain.FIVE_CARDS_ONLY -> Words(
            name = Res.string.rule_five_cards_only,
            does = Res.string.rule_five_cards_only_does,
        )
        RuleDomain.NO_SWAPS -> Words(
            name = Res.string.rule_no_swaps,
            does = Res.string.rule_no_swaps_does,
        )
        RuleDomain.TWO_HANDS -> Words(
            name = Res.string.rule_two_hands,
            does = Res.string.rule_two_hands_does,
        )
        RuleDomain.SMALLER_HAND -> Words(
            name = Res.string.rule_smaller_hand,
            does = Res.string.rule_smaller_hand_does,
        )
        RuleDomain.TOLL -> Words(
            name = Res.string.rule_toll,
            does = Res.string.rule_toll_does,
        )
        RuleDomain.HALF_VALUE -> Words(
            name = Res.string.rule_half_value,
            does = Res.string.rule_half_value_does,
        )
        RuleDomain.CARDS_TAKEN -> Words(
            name = Res.string.rule_cards_taken,
            does = Res.string.rule_cards_taken_does,
        )
        RuleDomain.SMALL_CARDS_ASLEEP -> Words(
            name = Res.string.rule_small_cards_asleep,
            does = Res.string.rule_small_cards_asleep_does,
        )
        RuleDomain.KINDS_FORGOTTEN -> Words(
            name = Res.string.rule_kinds_forgotten,
            does = Res.string.rule_kinds_forgotten_does,
        )
        RuleDomain.MORE_POINTS -> Words(
            name = Res.string.rule_more_points,
            does = Res.string.rule_more_points_does,
        )
        RuleDomain.CHARM_NAPS -> Words(
            name = Res.string.rule_charm_naps,
            does = Res.string.rule_charm_naps_does,
        )
        RuleDomain.SUIT_CHANGES -> Words(
            name = Res.string.rule_suit_changes,
            does = Res.string.rule_suit_changes_does,
        )
        RuleDomain.CHARMS_NAP -> Words(
            name = Res.string.rule_charms_nap,
            does = Res.string.rule_charms_nap_does,
        )
        RuleDomain.DOUBLE_POINTS -> Words(
            name = Res.string.rule_double_points,
            does = Res.string.rule_double_points_does,
        )
    }
