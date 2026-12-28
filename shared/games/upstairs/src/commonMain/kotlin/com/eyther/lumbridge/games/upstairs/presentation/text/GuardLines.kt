package com.eyther.lumbridge.games.upstairs.presentation.text

import com.eyther.lumbridge.games.upstairs.domain.model.GuardDomain
import com.eyther.lumbridge.games.upstairs.domain.model.RuleDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairDomain
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.guard_clump_bye
import com.eyther.lumbridge.games.upstairs.generated.resources.guard_clump_hello
import com.eyther.lumbridge.games.upstairs.generated.resources.guard_clump_hurt
import com.eyther.lumbridge.games.upstairs.generated.resources.guard_dust_bye
import com.eyther.lumbridge.games.upstairs.generated.resources.guard_dust_hello
import com.eyther.lumbridge.games.upstairs.generated.resources.guard_dust_hurt
import com.eyther.lumbridge.games.upstairs.generated.resources.guard_moth_bye
import com.eyther.lumbridge.games.upstairs.generated.resources.guard_moth_hello
import com.eyther.lumbridge.games.upstairs.generated.resources.guard_moth_hurt
import com.eyther.lumbridge.games.upstairs.generated.resources.guard_sheet_bye
import com.eyther.lumbridge.games.upstairs.generated.resources.guard_sheet_hello
import com.eyther.lumbridge.games.upstairs.generated.resources.guard_sheet_hurt
import com.eyther.lumbridge.games.upstairs.generated.resources.guard_sock_bye
import com.eyther.lumbridge.games.upstairs.generated.resources.guard_sock_hello
import com.eyther.lumbridge.games.upstairs.generated.resources.guard_sock_hurt
import com.eyther.lumbridge.games.upstairs.generated.resources.guard_something_large_bye
import com.eyther.lumbridge.games.upstairs.generated.resources.guard_something_large_hello
import com.eyther.lumbridge.games.upstairs.generated.resources.guard_something_large_hurt
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_cards_taken_bye
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_cards_taken_hello
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_cards_taken_hurt
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_charm_naps_bye
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_charm_naps_hello
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_charm_naps_hurt
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_charms_nap_bye
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_charms_nap_hello
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_charms_nap_hurt
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_double_points_bye
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_double_points_hello
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_double_points_hurt
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_faces_hidden_bye
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_faces_hidden_hello
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_faces_hidden_hurt
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_first_hand_halved_bye
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_first_hand_halved_hello
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_first_hand_halved_hurt
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_five_cards_only_bye
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_five_cards_only_hello
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_five_cards_only_hurt
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_half_value_bye
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_half_value_hello
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_half_value_hurt
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_kinds_forgotten_bye
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_kinds_forgotten_hello
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_kinds_forgotten_hurt
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_more_points_bye
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_more_points_hello
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_more_points_hurt
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_no_kind_twice_bye
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_no_kind_twice_hello
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_no_kind_twice_hurt
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_no_swaps_bye
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_no_swaps_hello
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_no_swaps_hurt
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_one_kind_only_bye
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_one_kind_only_hello
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_one_kind_only_hurt
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_small_cards_asleep_bye
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_small_cards_asleep_hello
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_small_cards_asleep_hurt
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_smaller_hand_bye
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_smaller_hand_hello
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_smaller_hand_hurt
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_suit_changes_bye
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_suit_changes_hello
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_suit_changes_hurt
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_suit_ignored_bye
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_suit_ignored_hello
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_suit_ignored_hurt
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_toll_bye
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_toll_hello
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_toll_hurt
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_two_hands_bye
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_two_hands_hello
import com.eyther.lumbridge.games.upstairs.generated.resources.rule_two_hands_hurt
import org.jetbrains.compose.resources.StringResource

/**
 * What whoever guards a stair has to say.
 *
 * @param bye when somebody gets past.
 */
internal data class GuardLines(
    val hello: StringResource,
    val hurt: StringResource,
    val bye: StringResource,
)

internal val StairDomain.lines: GuardLines get() = rule?.lines ?: guard.lines

private val GuardDomain.lines: GuardLines
    get() = when (this) {
        GuardDomain.DUST -> GuardLines(
            hello = Res.string.guard_dust_hello,
            hurt = Res.string.guard_dust_hurt,
            bye = Res.string.guard_dust_bye,
        )
        GuardDomain.SOCK -> GuardLines(
            hello = Res.string.guard_sock_hello,
            hurt = Res.string.guard_sock_hurt,
            bye = Res.string.guard_sock_bye,
        )
        GuardDomain.CLUMP -> GuardLines(
            hello = Res.string.guard_clump_hello,
            hurt = Res.string.guard_clump_hurt,
            bye = Res.string.guard_clump_bye,
        )
        GuardDomain.MOTH -> GuardLines(
            hello = Res.string.guard_moth_hello,
            hurt = Res.string.guard_moth_hurt,
            bye = Res.string.guard_moth_bye,
        )
        GuardDomain.SHEET -> GuardLines(
            hello = Res.string.guard_sheet_hello,
            hurt = Res.string.guard_sheet_hurt,
            bye = Res.string.guard_sheet_bye,
        )
        GuardDomain.SOMETHING_LARGE -> GuardLines(
            hello = Res.string.guard_something_large_hello,
            hurt = Res.string.guard_something_large_hurt,
            bye = Res.string.guard_something_large_bye,
        )
    }

private val RuleDomain.lines: GuardLines
    get() = when (this) {
        RuleDomain.SUIT_IGNORED -> GuardLines(
            hello = Res.string.rule_suit_ignored_hello,
            hurt = Res.string.rule_suit_ignored_hurt,
            bye = Res.string.rule_suit_ignored_bye,
        )
        RuleDomain.FIRST_HAND_HALVED -> GuardLines(
            hello = Res.string.rule_first_hand_halved_hello,
            hurt = Res.string.rule_first_hand_halved_hurt,
            bye = Res.string.rule_first_hand_halved_bye,
        )
        RuleDomain.FACES_HIDDEN -> GuardLines(
            hello = Res.string.rule_faces_hidden_hello,
            hurt = Res.string.rule_faces_hidden_hurt,
            bye = Res.string.rule_faces_hidden_bye,
        )
        RuleDomain.NO_KIND_TWICE -> GuardLines(
            hello = Res.string.rule_no_kind_twice_hello,
            hurt = Res.string.rule_no_kind_twice_hurt,
            bye = Res.string.rule_no_kind_twice_bye,
        )
        RuleDomain.ONE_KIND_ONLY -> GuardLines(
            hello = Res.string.rule_one_kind_only_hello,
            hurt = Res.string.rule_one_kind_only_hurt,
            bye = Res.string.rule_one_kind_only_bye,
        )
        RuleDomain.FIVE_CARDS_ONLY -> GuardLines(
            hello = Res.string.rule_five_cards_only_hello,
            hurt = Res.string.rule_five_cards_only_hurt,
            bye = Res.string.rule_five_cards_only_bye,
        )
        RuleDomain.NO_SWAPS -> GuardLines(
            hello = Res.string.rule_no_swaps_hello,
            hurt = Res.string.rule_no_swaps_hurt,
            bye = Res.string.rule_no_swaps_bye,
        )
        RuleDomain.TWO_HANDS -> GuardLines(
            hello = Res.string.rule_two_hands_hello,
            hurt = Res.string.rule_two_hands_hurt,
            bye = Res.string.rule_two_hands_bye,
        )
        RuleDomain.SMALLER_HAND -> GuardLines(
            hello = Res.string.rule_smaller_hand_hello,
            hurt = Res.string.rule_smaller_hand_hurt,
            bye = Res.string.rule_smaller_hand_bye,
        )
        RuleDomain.TOLL -> GuardLines(
            hello = Res.string.rule_toll_hello,
            hurt = Res.string.rule_toll_hurt,
            bye = Res.string.rule_toll_bye,
        )
        RuleDomain.HALF_VALUE -> GuardLines(
            hello = Res.string.rule_half_value_hello,
            hurt = Res.string.rule_half_value_hurt,
            bye = Res.string.rule_half_value_bye,
        )
        RuleDomain.CARDS_TAKEN -> GuardLines(
            hello = Res.string.rule_cards_taken_hello,
            hurt = Res.string.rule_cards_taken_hurt,
            bye = Res.string.rule_cards_taken_bye,
        )
        RuleDomain.SMALL_CARDS_ASLEEP -> GuardLines(
            hello = Res.string.rule_small_cards_asleep_hello,
            hurt = Res.string.rule_small_cards_asleep_hurt,
            bye = Res.string.rule_small_cards_asleep_bye,
        )
        RuleDomain.KINDS_FORGOTTEN -> GuardLines(
            hello = Res.string.rule_kinds_forgotten_hello,
            hurt = Res.string.rule_kinds_forgotten_hurt,
            bye = Res.string.rule_kinds_forgotten_bye,
        )
        RuleDomain.MORE_POINTS -> GuardLines(
            hello = Res.string.rule_more_points_hello,
            hurt = Res.string.rule_more_points_hurt,
            bye = Res.string.rule_more_points_bye,
        )
        RuleDomain.CHARM_NAPS -> GuardLines(
            hello = Res.string.rule_charm_naps_hello,
            hurt = Res.string.rule_charm_naps_hurt,
            bye = Res.string.rule_charm_naps_bye,
        )
        RuleDomain.SUIT_CHANGES -> GuardLines(
            hello = Res.string.rule_suit_changes_hello,
            hurt = Res.string.rule_suit_changes_hurt,
            bye = Res.string.rule_suit_changes_bye,
        )
        RuleDomain.CHARMS_NAP -> GuardLines(
            hello = Res.string.rule_charms_nap_hello,
            hurt = Res.string.rule_charms_nap_hurt,
            bye = Res.string.rule_charms_nap_bye,
        )
        RuleDomain.DOUBLE_POINTS -> GuardLines(
            hello = Res.string.rule_double_points_hello,
            hurt = Res.string.rule_double_points_hurt,
            bye = Res.string.rule_double_points_bye,
        )
    }
