package com.eyther.lumbridge.games.upstairs.presentation.text

import com.eyther.lumbridge.games.upstairs.domain.model.CardDomain
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.card_boil_over
import com.eyther.lumbridge.games.upstairs.generated.resources.card_boil_over_does
import com.eyther.lumbridge.games.upstairs.generated.resources.card_broomstick
import com.eyther.lumbridge.games.upstairs.generated.resources.card_broomstick_does
import com.eyther.lumbridge.games.upstairs.generated.resources.card_bulb
import com.eyther.lumbridge.games.upstairs.generated.resources.card_bulb_does
import com.eyther.lumbridge.games.upstairs.generated.resources.card_cactus_hug
import com.eyther.lumbridge.games.upstairs.generated.resources.card_cactus_hug_does
import com.eyther.lumbridge.games.upstairs.generated.resources.card_cleaning_spree
import com.eyther.lumbridge.games.upstairs.generated.resources.card_cleaning_spree_does
import com.eyther.lumbridge.games.upstairs.generated.resources.card_dazzle
import com.eyther.lumbridge.games.upstairs.generated.resources.card_dazzle_does
import com.eyther.lumbridge.games.upstairs.generated.resources.card_dustpan
import com.eyther.lumbridge.games.upstairs.generated.resources.card_dustpan_does
import com.eyther.lumbridge.games.upstairs.generated.resources.card_fluff
import com.eyther.lumbridge.games.upstairs.generated.resources.card_fluff_does
import com.eyther.lumbridge.games.upstairs.generated.resources.card_grow
import com.eyther.lumbridge.games.upstairs.generated.resources.card_grow_does
import com.eyther.lumbridge.games.upstairs.generated.resources.card_kettle_song
import com.eyther.lumbridge.games.upstairs.generated.resources.card_kettle_song_does
import com.eyther.lumbridge.games.upstairs.generated.resources.card_lid_on
import com.eyther.lumbridge.games.upstairs.generated.resources.card_lid_on_does
import com.eyther.lumbridge.games.upstairs.generated.resources.card_long_stare
import com.eyther.lumbridge.games.upstairs.generated.resources.card_long_stare_does
import com.eyther.lumbridge.games.upstairs.generated.resources.card_needles
import com.eyther.lumbridge.games.upstairs.generated.resources.card_needles_does
import com.eyther.lumbridge.games.upstairs.generated.resources.card_odd_pair
import com.eyther.lumbridge.games.upstairs.generated.resources.card_odd_pair_does
import com.eyther.lumbridge.games.upstairs.generated.resources.card_poke
import com.eyther.lumbridge.games.upstairs.generated.resources.card_poke_does
import com.eyther.lumbridge.games.upstairs.generated.resources.card_pour
import com.eyther.lumbridge.games.upstairs.generated.resources.card_pour_does
import com.eyther.lumbridge.games.upstairs.generated.resources.card_repot
import com.eyther.lumbridge.games.upstairs.generated.resources.card_repot_does
import com.eyther.lumbridge.games.upstairs.generated.resources.card_scald
import com.eyther.lumbridge.games.upstairs.generated.resources.card_scald_does
import com.eyther.lumbridge.games.upstairs.generated.resources.card_second_cup
import com.eyther.lumbridge.games.upstairs.generated.resources.card_second_cup_does
import com.eyther.lumbridge.games.upstairs.generated.resources.card_shade
import com.eyther.lumbridge.games.upstairs.generated.resources.card_shade_does
import com.eyther.lumbridge.games.upstairs.generated.resources.card_spotlight
import com.eyther.lumbridge.games.upstairs.generated.resources.card_spotlight_does
import com.eyther.lumbridge.games.upstairs.generated.resources.card_swish
import com.eyther.lumbridge.games.upstairs.generated.resources.card_swish_does
import com.eyther.lumbridge.games.upstairs.generated.resources.card_terrible_idea
import com.eyther.lumbridge.games.upstairs.generated.resources.card_terrible_idea_does
import com.eyther.lumbridge.games.upstairs.generated.resources.card_thorns
import com.eyther.lumbridge.games.upstairs.generated.resources.card_thorns_does
import com.eyther.lumbridge.games.upstairs.generated.resources.card_tidy_hand
import com.eyther.lumbridge.games.upstairs.generated.resources.card_tidy_hand_does
import com.eyther.lumbridge.games.upstairs.generated.resources.card_under_the_rug
import com.eyther.lumbridge.games.upstairs.generated.resources.card_under_the_rug_does
import com.eyther.lumbridge.games.upstairs.generated.resources.card_whistle
import com.eyther.lumbridge.games.upstairs.generated.resources.card_whistle_does
import org.jetbrains.compose.resources.StringResource

internal val CardDomain.nameText: StringResource
    get() = when (this) {
        CardDomain.LID_ON -> Res.string.card_lid_on
        CardDomain.POUR -> Res.string.card_pour
        CardDomain.BOIL_OVER -> Res.string.card_boil_over
        CardDomain.WHISTLE -> Res.string.card_whistle
        CardDomain.SECOND_CUP -> Res.string.card_second_cup
        CardDomain.SCALD -> Res.string.card_scald
        CardDomain.KETTLE_SONG -> Res.string.card_kettle_song
        CardDomain.POKE -> Res.string.card_poke
        CardDomain.NEEDLES -> Res.string.card_needles
        CardDomain.THORNS -> Res.string.card_thorns
        CardDomain.CACTUS_HUG -> Res.string.card_cactus_hug
        CardDomain.REPOT -> Res.string.card_repot
        CardDomain.GROW -> Res.string.card_grow
        CardDomain.BULB -> Res.string.card_bulb
        CardDomain.DAZZLE -> Res.string.card_dazzle
        CardDomain.SPOTLIGHT -> Res.string.card_spotlight
        CardDomain.TERRIBLE_IDEA -> Res.string.card_terrible_idea
        CardDomain.LONG_STARE -> Res.string.card_long_stare
        CardDomain.SHADE -> Res.string.card_shade
        CardDomain.SWISH -> Res.string.card_swish
        CardDomain.DUSTPAN -> Res.string.card_dustpan
        CardDomain.BROOMSTICK -> Res.string.card_broomstick
        CardDomain.UNDER_THE_RUG -> Res.string.card_under_the_rug
        CardDomain.CLEANING_SPREE -> Res.string.card_cleaning_spree
        CardDomain.TIDY_HAND -> Res.string.card_tidy_hand
        CardDomain.ODD_PAIR -> Res.string.card_odd_pair
        CardDomain.FLUFF -> Res.string.card_fluff
    }

internal val CardDomain.doesText: StringResource
    get() = when (this) {
        CardDomain.LID_ON -> Res.string.card_lid_on_does
        CardDomain.POUR -> Res.string.card_pour_does
        CardDomain.BOIL_OVER -> Res.string.card_boil_over_does
        CardDomain.WHISTLE -> Res.string.card_whistle_does
        CardDomain.SECOND_CUP -> Res.string.card_second_cup_does
        CardDomain.SCALD -> Res.string.card_scald_does
        CardDomain.KETTLE_SONG -> Res.string.card_kettle_song_does
        CardDomain.POKE -> Res.string.card_poke_does
        CardDomain.NEEDLES -> Res.string.card_needles_does
        CardDomain.THORNS -> Res.string.card_thorns_does
        CardDomain.CACTUS_HUG -> Res.string.card_cactus_hug_does
        CardDomain.REPOT -> Res.string.card_repot_does
        CardDomain.GROW -> Res.string.card_grow_does
        CardDomain.BULB -> Res.string.card_bulb_does
        CardDomain.DAZZLE -> Res.string.card_dazzle_does
        CardDomain.SPOTLIGHT -> Res.string.card_spotlight_does
        CardDomain.TERRIBLE_IDEA -> Res.string.card_terrible_idea_does
        CardDomain.LONG_STARE -> Res.string.card_long_stare_does
        CardDomain.SHADE -> Res.string.card_shade_does
        CardDomain.SWISH -> Res.string.card_swish_does
        CardDomain.DUSTPAN -> Res.string.card_dustpan_does
        CardDomain.BROOMSTICK -> Res.string.card_broomstick_does
        CardDomain.UNDER_THE_RUG -> Res.string.card_under_the_rug_does
        CardDomain.CLEANING_SPREE -> Res.string.card_cleaning_spree_does
        CardDomain.TIDY_HAND -> Res.string.card_tidy_hand_does
        CardDomain.ODD_PAIR -> Res.string.card_odd_pair_does
        CardDomain.FLUFF -> Res.string.card_fluff_does
    }
