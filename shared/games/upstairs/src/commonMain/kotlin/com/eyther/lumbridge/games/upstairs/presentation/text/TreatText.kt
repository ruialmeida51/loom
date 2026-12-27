package com.eyther.lumbridge.games.upstairs.presentation.text

import com.eyther.lumbridge.games.upstairs.domain.model.TreatDomain
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.treat_blue_wax
import com.eyther.lumbridge.games.upstairs.generated.resources.treat_blue_wax_does
import com.eyther.lumbridge.games.upstairs.generated.resources.treat_bonfire
import com.eyther.lumbridge.games.upstairs.generated.resources.treat_bonfire_does
import com.eyther.lumbridge.games.upstairs.generated.resources.treat_cactus_juice
import com.eyther.lumbridge.games.upstairs.generated.resources.treat_cactus_juice_does
import com.eyther.lumbridge.games.upstairs.generated.resources.treat_carbon_paper
import com.eyther.lumbridge.games.upstairs.generated.resources.treat_carbon_paper_does
import com.eyther.lumbridge.games.upstairs.generated.resources.treat_cold_tea
import com.eyther.lumbridge.games.upstairs.generated.resources.treat_cold_tea_does
import com.eyther.lumbridge.games.upstairs.generated.resources.treat_echo
import com.eyther.lumbridge.games.upstairs.generated.resources.treat_echo_does
import com.eyther.lumbridge.games.upstairs.generated.resources.treat_evening_class
import com.eyther.lumbridge.games.upstairs.generated.resources.treat_evening_class_does
import com.eyther.lumbridge.games.upstairs.generated.resources.treat_fading_photo
import com.eyther.lumbridge.games.upstairs.generated.resources.treat_fading_photo_does
import com.eyther.lumbridge.games.upstairs.generated.resources.treat_family_reunion
import com.eyther.lumbridge.games.upstairs.generated.resources.treat_family_reunion_does
import com.eyther.lumbridge.games.upstairs.generated.resources.treat_floor_wax
import com.eyther.lumbridge.games.upstairs.generated.resources.treat_floor_wax_does
import com.eyther.lumbridge.games.upstairs.generated.resources.treat_glitter_pot
import com.eyther.lumbridge.games.upstairs.generated.resources.treat_glitter_pot_does
import com.eyther.lumbridge.games.upstairs.generated.resources.treat_gold_leaf
import com.eyther.lumbridge.games.upstairs.generated.resources.treat_gold_leaf_does
import com.eyther.lumbridge.games.upstairs.generated.resources.treat_gold_wax
import com.eyther.lumbridge.games.upstairs.generated.resources.treat_gold_wax_does
import com.eyther.lumbridge.games.upstairs.generated.resources.treat_good_varnish
import com.eyther.lumbridge.games.upstairs.generated.resources.treat_good_varnish_does
import com.eyther.lumbridge.games.upstairs.generated.resources.treat_hamper
import com.eyther.lumbridge.games.upstairs.generated.resources.treat_hamper_does
import com.eyther.lumbridge.games.upstairs.generated.resources.treat_hand_mirror
import com.eyther.lumbridge.games.upstairs.generated.resources.treat_hand_mirror_does
import com.eyther.lumbridge.games.upstairs.generated.resources.treat_hot_sauce
import com.eyther.lumbridge.games.upstairs.generated.resources.treat_hot_sauce_does
import com.eyther.lumbridge.games.upstairs.generated.resources.treat_lamp_oil
import com.eyther.lumbridge.games.upstairs.generated.resources.treat_lamp_oil_does
import com.eyther.lumbridge.games.upstairs.generated.resources.treat_last_will
import com.eyther.lumbridge.games.upstairs.generated.resources.treat_last_will_does
import com.eyther.lumbridge.games.upstairs.generated.resources.treat_long_night
import com.eyther.lumbridge.games.upstairs.generated.resources.treat_long_night_does
import com.eyther.lumbridge.games.upstairs.generated.resources.treat_masquerade
import com.eyther.lumbridge.games.upstairs.generated.resources.treat_masquerade_does
import com.eyther.lumbridge.games.upstairs.generated.resources.treat_matching_coats
import com.eyther.lumbridge.games.upstairs.generated.resources.treat_matching_coats_does
import com.eyther.lumbridge.games.upstairs.generated.resources.treat_mystery_parcel
import com.eyther.lumbridge.games.upstairs.generated.resources.treat_mystery_parcel_does
import com.eyther.lumbridge.games.upstairs.generated.resources.treat_needle_and_thread
import com.eyther.lumbridge.games.upstairs.generated.resources.treat_needle_and_thread_does
import com.eyther.lumbridge.games.upstairs.generated.resources.treat_ouija_board
import com.eyther.lumbridge.games.upstairs.generated.resources.treat_ouija_board_does
import com.eyther.lumbridge.games.upstairs.generated.resources.treat_pawn_ticket
import com.eyther.lumbridge.games.upstairs.generated.resources.treat_pawn_ticket_does
import com.eyther.lumbridge.games.upstairs.generated.resources.treat_pedal_bin
import com.eyther.lumbridge.games.upstairs.generated.resources.treat_pedal_bin_does
import com.eyther.lumbridge.games.upstairs.generated.resources.treat_penthouse_key
import com.eyther.lumbridge.games.upstairs.generated.resources.treat_penthouse_key_does
import com.eyther.lumbridge.games.upstairs.generated.resources.treat_piggy_bank
import com.eyther.lumbridge.games.upstairs.generated.resources.treat_piggy_bank_does
import com.eyther.lumbridge.games.upstairs.generated.resources.treat_porcelain_glaze
import com.eyther.lumbridge.games.upstairs.generated.resources.treat_porcelain_glaze_does
import com.eyther.lumbridge.games.upstairs.generated.resources.treat_possession
import com.eyther.lumbridge.games.upstairs.generated.resources.treat_possession_does
import com.eyther.lumbridge.games.upstairs.generated.resources.treat_purple_wax
import com.eyther.lumbridge.games.upstairs.generated.resources.treat_purple_wax_does
import com.eyther.lumbridge.games.upstairs.generated.resources.treat_red_wax
import com.eyther.lumbridge.games.upstairs.generated.resources.treat_red_wax_does
import com.eyther.lumbridge.games.upstairs.generated.resources.treat_seance
import com.eyther.lumbridge.games.upstairs.generated.resources.treat_seance_does
import com.eyther.lumbridge.games.upstairs.generated.resources.treat_second_wind
import com.eyther.lumbridge.games.upstairs.generated.resources.treat_second_wind_does
import com.eyther.lumbridge.games.upstairs.generated.resources.treat_starch
import com.eyther.lumbridge.games.upstairs.generated.resources.treat_starch_does
import com.eyther.lumbridge.games.upstairs.generated.resources.treat_woolly_jumper
import com.eyther.lumbridge.games.upstairs.generated.resources.treat_woolly_jumper_does
import com.eyther.lumbridge.games.upstairs.generated.resources.treat_yeast
import com.eyther.lumbridge.games.upstairs.generated.resources.treat_yeast_does

// What a treat is called and does.
internal val TreatDomain.words: Words
    get() = when (this) {
        TreatDomain.CARBON_PAPER -> Words(
            name = Res.string.treat_carbon_paper,
            does = Res.string.treat_carbon_paper_does,
        )
        TreatDomain.PEDAL_BIN -> Words(
            name = Res.string.treat_pedal_bin,
            does = Res.string.treat_pedal_bin_does,
        )
        TreatDomain.CACTUS_JUICE -> Words(
            name = Res.string.treat_cactus_juice,
            does = Res.string.treat_cactus_juice_does,
        )
        TreatDomain.COLD_TEA -> Words(
            name = Res.string.treat_cold_tea,
            does = Res.string.treat_cold_tea_does,
        )
        TreatDomain.LAMP_OIL -> Words(
            name = Res.string.treat_lamp_oil,
            does = Res.string.treat_lamp_oil_does,
        )
        TreatDomain.FLOOR_WAX -> Words(
            name = Res.string.treat_floor_wax,
            does = Res.string.treat_floor_wax_does,
        )
        TreatDomain.YEAST -> Words(
            name = Res.string.treat_yeast,
            does = Res.string.treat_yeast_does,
        )
        TreatDomain.HAND_MIRROR -> Words(
            name = Res.string.treat_hand_mirror,
            does = Res.string.treat_hand_mirror_does,
        )
        TreatDomain.STARCH -> Words(
            name = Res.string.treat_starch,
            does = Res.string.treat_starch_does,
        )
        TreatDomain.HOT_SAUCE -> Words(
            name = Res.string.treat_hot_sauce,
            does = Res.string.treat_hot_sauce_does,
        )
        TreatDomain.NEEDLE_AND_THREAD -> Words(
            name = Res.string.treat_needle_and_thread,
            does = Res.string.treat_needle_and_thread_does,
        )
        TreatDomain.PORCELAIN_GLAZE -> Words(
            name = Res.string.treat_porcelain_glaze,
            does = Res.string.treat_porcelain_glaze_does,
        )
        TreatDomain.OUIJA_BOARD -> Words(
            name = Res.string.treat_ouija_board,
            does = Res.string.treat_ouija_board_does,
        )
        TreatDomain.GOLD_LEAF -> Words(
            name = Res.string.treat_gold_leaf,
            does = Res.string.treat_gold_leaf_does,
        )
        TreatDomain.WOOLLY_JUMPER -> Words(
            name = Res.string.treat_woolly_jumper,
            does = Res.string.treat_woolly_jumper_does,
        )
        TreatDomain.PIGGY_BANK -> Words(
            name = Res.string.treat_piggy_bank,
            does = Res.string.treat_piggy_bank_does,
        )
        TreatDomain.MYSTERY_PARCEL -> Words(
            name = Res.string.treat_mystery_parcel,
            does = Res.string.treat_mystery_parcel_does,
        )
        TreatDomain.SECOND_WIND -> Words(
            name = Res.string.treat_second_wind,
            does = Res.string.treat_second_wind_does,
        )
        TreatDomain.ECHO -> Words(
            name = Res.string.treat_echo,
            does = Res.string.treat_echo_does,
        )
        TreatDomain.PAWN_TICKET -> Words(
            name = Res.string.treat_pawn_ticket,
            does = Res.string.treat_pawn_ticket_does,
        )
        TreatDomain.GLITTER_POT -> Words(
            name = Res.string.treat_glitter_pot,
            does = Res.string.treat_glitter_pot_does,
        )
        TreatDomain.HAMPER -> Words(
            name = Res.string.treat_hamper,
            does = Res.string.treat_hamper_does,
        )
        TreatDomain.EVENING_CLASS -> Words(
            name = Res.string.treat_evening_class,
            does = Res.string.treat_evening_class_does,
        )
        TreatDomain.SEANCE -> Words(
            name = Res.string.treat_seance,
            does = Res.string.treat_seance_does,
        )
        TreatDomain.GOLD_WAX -> Words(
            name = Res.string.treat_gold_wax,
            does = Res.string.treat_gold_wax_does,
        )
        TreatDomain.RED_WAX -> Words(
            name = Res.string.treat_red_wax,
            does = Res.string.treat_red_wax_does,
        )
        TreatDomain.BLUE_WAX -> Words(
            name = Res.string.treat_blue_wax,
            does = Res.string.treat_blue_wax_does,
        )
        TreatDomain.PURPLE_WAX -> Words(
            name = Res.string.treat_purple_wax,
            does = Res.string.treat_purple_wax_does,
        )
        TreatDomain.GOOD_VARNISH -> Words(
            name = Res.string.treat_good_varnish,
            does = Res.string.treat_good_varnish_does,
        )
        TreatDomain.POSSESSION -> Words(
            name = Res.string.treat_possession,
            does = Res.string.treat_possession_does,
        )
        TreatDomain.FADING_PHOTO -> Words(
            name = Res.string.treat_fading_photo,
            does = Res.string.treat_fading_photo_does,
        )
        TreatDomain.BONFIRE -> Words(
            name = Res.string.treat_bonfire,
            does = Res.string.treat_bonfire_does,
        )
        TreatDomain.MASQUERADE -> Words(
            name = Res.string.treat_masquerade,
            does = Res.string.treat_masquerade_does,
        )
        TreatDomain.FAMILY_REUNION -> Words(
            name = Res.string.treat_family_reunion,
            does = Res.string.treat_family_reunion_does,
        )
        TreatDomain.MATCHING_COATS -> Words(
            name = Res.string.treat_matching_coats,
            does = Res.string.treat_matching_coats_does,
        )
        TreatDomain.LAST_WILL -> Words(
            name = Res.string.treat_last_will,
            does = Res.string.treat_last_will_does,
        )
        TreatDomain.PENTHOUSE_KEY -> Words(
            name = Res.string.treat_penthouse_key,
            does = Res.string.treat_penthouse_key_does,
        )
        TreatDomain.LONG_NIGHT -> Words(
            name = Res.string.treat_long_night,
            does = Res.string.treat_long_night_does,
        )
    }
