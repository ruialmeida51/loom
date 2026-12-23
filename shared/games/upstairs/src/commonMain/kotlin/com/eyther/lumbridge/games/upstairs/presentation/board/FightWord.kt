package com.eyther.lumbridge.games.upstairs.presentation.board

import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.again_for_more
import com.eyther.lumbridge.games.upstairs.generated.resources.mark_angry
import com.eyther.lumbridge.games.upstairs.generated.resources.mark_block
import com.eyther.lumbridge.games.upstairs.generated.resources.mark_burn
import com.eyther.lumbridge.games.upstairs.generated.resources.mark_exposed
import com.eyther.lumbridge.games.upstairs.generated.resources.mark_harder
import com.eyther.lumbridge.games.upstairs.generated.resources.mark_thorns
import com.eyther.lumbridge.games.upstairs.generated.resources.mark_twice
import com.eyther.lumbridge.games.upstairs.generated.resources.mark_weak
import com.eyther.lumbridge.games.upstairs.generated.resources.word_angrier
import com.eyther.lumbridge.games.upstairs.generated.resources.word_blocked
import com.eyther.lumbridge.games.upstairs.generated.resources.word_match
import com.eyther.lumbridge.games.upstairs.generated.resources.word_steam
import com.eyther.lumbridge.games.upstairs.generated.resources.word_what_foe
import org.jetbrains.compose.resources.StringResource

/** Every word a fight writes on the board. Those with a number in them are filled in there. */
internal enum class FightWord(val text: StringResource) {
    MATCH(Res.string.word_match),
    BLOCKED(Res.string.word_blocked),
    WHAT_FOE(Res.string.word_what_foe),
    ANGRIER(Res.string.word_angrier),
    STEAM(Res.string.word_steam),
    AGAIN_FOR_MORE(Res.string.again_for_more),
    BURN(Res.string.mark_burn),
    WEAK(Res.string.mark_weak),
    EXPOSED(Res.string.mark_exposed),
    ANGRY(Res.string.mark_angry),
    BLOCK(Res.string.mark_block),
    THORNS(Res.string.mark_thorns),
    HARDER(Res.string.mark_harder),
    TWICE(Res.string.mark_twice),
}
