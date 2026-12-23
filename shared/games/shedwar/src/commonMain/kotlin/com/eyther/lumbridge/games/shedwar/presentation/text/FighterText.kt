package com.eyther.lumbridge.games.shedwar.presentation.text

import com.eyther.lumbridge.games.shedwar.domain.model.FighterDomain
import com.eyther.lumbridge.games.shedwar.generated.resources.Res
import com.eyther.lumbridge.games.shedwar.generated.resources.fighter_agent_nobody
import com.eyther.lumbridge.games.shedwar.generated.resources.fighter_angry_cabinet
import com.eyther.lumbridge.games.shedwar.generated.resources.fighter_carrot_archer
import com.eyther.lumbridge.games.shedwar.generated.resources.fighter_cold_skeleton
import com.eyther.lumbridge.games.shedwar.generated.resources.fighter_damp_newt
import com.eyther.lumbridge.games.shedwar.generated.resources.fighter_eight_bit_hen
import com.eyther.lumbridge.games.shedwar.generated.resources.fighter_empty_armour
import com.eyther.lumbridge.games.shedwar.generated.resources.fighter_hedge_squire
import com.eyther.lumbridge.games.shedwar.generated.resources.fighter_long_legs
import com.eyther.lumbridge.games.shedwar.generated.resources.fighter_new_ghost
import com.eyther.lumbridge.games.shedwar.generated.resources.fighter_player_two
import com.eyther.lumbridge.games.shedwar.generated.resources.fighter_sir_badger
import com.eyther.lumbridge.games.shedwar.generated.resources.fighter_sling_frog
import com.eyther.lumbridge.games.shedwar.generated.resources.fighter_spoon_visitor
import com.eyther.lumbridge.games.shedwar.generated.resources.fighter_woolly_aunt
import org.jetbrains.compose.resources.StringResource

internal val FighterDomain.nameText: StringResource
    get() = when (this) {
        FighterDomain.DAMP_NEWT -> Res.string.fighter_damp_newt
        FighterDomain.SLING_FROG -> Res.string.fighter_sling_frog
        FighterDomain.WOOLLY_AUNT -> Res.string.fighter_woolly_aunt
        FighterDomain.NEW_GHOST -> Res.string.fighter_new_ghost
        FighterDomain.COLD_SKELETON -> Res.string.fighter_cold_skeleton
        FighterDomain.EMPTY_ARMOUR -> Res.string.fighter_empty_armour
        FighterDomain.HEDGE_SQUIRE -> Res.string.fighter_hedge_squire
        FighterDomain.CARROT_ARCHER -> Res.string.fighter_carrot_archer
        FighterDomain.SIR_BADGER -> Res.string.fighter_sir_badger
        FighterDomain.EIGHT_BIT_HEN -> Res.string.fighter_eight_bit_hen
        FighterDomain.PLAYER_TWO -> Res.string.fighter_player_two
        FighterDomain.ANGRY_CABINET -> Res.string.fighter_angry_cabinet
        FighterDomain.SPOON_VISITOR -> Res.string.fighter_spoon_visitor
        FighterDomain.AGENT_NOBODY -> Res.string.fighter_agent_nobody
        FighterDomain.LONG_LEGS -> Res.string.fighter_long_legs
    }
