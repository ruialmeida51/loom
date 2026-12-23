package com.eyther.lumbridge.games.upstairs.presentation.text

import com.eyther.lumbridge.games.upstairs.domain.model.FightLineDomain
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.line_block_eaten
import com.eyther.lumbridge.games.upstairs.generated.resources.line_fluff_in_cards
import com.eyther.lumbridge.games.upstairs.generated.resources.line_has_friends
import com.eyther.lumbridge.games.upstairs.generated.resources.line_out_of_steam
import com.eyther.lumbridge.games.upstairs.generated.resources.line_out_of_the_photograph
import com.eyther.lumbridge.games.upstairs.generated.resources.line_too_big_for_the_rug
import com.eyther.lumbridge.games.upstairs.generated.resources.line_twice
import com.eyther.lumbridge.games.upstairs.generated.resources.line_watched
import com.eyther.lumbridge.games.upstairs.generated.resources.line_weak
import com.eyther.lumbridge.games.upstairs.generated.resources.line_wearing_your_face
import org.jetbrains.compose.resources.StringResource

internal val FightLineDomain.text: StringResource
    get() = when (this) {
        FightLineDomain.OUT_OF_STEAM -> Res.string.line_out_of_steam
        FightLineDomain.TOO_BIG_FOR_THE_RUG -> Res.string.line_too_big_for_the_rug
        FightLineDomain.TWICE -> Res.string.line_twice
        FightLineDomain.OUT_OF_THE_PHOTOGRAPH -> Res.string.line_out_of_the_photograph
        FightLineDomain.WEAK -> Res.string.line_weak
        FightLineDomain.WATCHED -> Res.string.line_watched
        FightLineDomain.FLUFF_IN_CARDS -> Res.string.line_fluff_in_cards
        FightLineDomain.BLOCK_EATEN -> Res.string.line_block_eaten
        FightLineDomain.WEARING_YOUR_FACE -> Res.string.line_wearing_your_face
        FightLineDomain.HAS_FRIENDS -> Res.string.line_has_friends
    }
