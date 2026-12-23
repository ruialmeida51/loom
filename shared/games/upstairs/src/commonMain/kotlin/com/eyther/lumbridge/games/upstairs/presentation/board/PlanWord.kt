package com.eyther.lumbridge.games.upstairs.presentation.board

import androidx.compose.ui.graphics.Color
import com.eyther.lumbridge.games.upstairs.domain.model.FoeMoveDomain
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.plan_anger
import com.eyther.lumbridge.games.upstairs.generated.resources.plan_block
import com.eyther.lumbridge.games.upstairs.generated.resources.plan_call
import com.eyther.lumbridge.games.upstairs.generated.resources.plan_copy
import com.eyther.lumbridge.games.upstairs.generated.resources.plan_fluff
import com.eyther.lumbridge.games.upstairs.generated.resources.plan_inhale
import com.eyther.lumbridge.games.upstairs.generated.resources.plan_stare
import com.eyther.lumbridge.games.upstairs.generated.resources.plan_weaken
import org.jetbrains.compose.resources.StringResource

/** A foe's plan in one word. Hits show their numbers instead. */
internal enum class PlanWord(val text: StringResource, val colour: Color) {
    BLOCK(text = Res.string.plan_block, colour = ShieldBlue),
    WEAKEN(text = Res.string.plan_weaken, colour = SpellLilac),
    STARE(text = Res.string.plan_stare, colour = SpellLilac),
    COPY(text = Res.string.plan_copy, colour = SpellLilac),
    FLUFF(text = Res.string.plan_fluff, colour = Color(0xFFD2CCDD)),
    ANGER(text = Res.string.plan_anger, colour = Color(0xFFFFB05A)),
    INHALE(text = Res.string.plan_inhale, colour = Color(0xFFFFB05A)),
    CALL(text = Res.string.plan_call, colour = Color(0xFFFFB05A)),
}

internal val FoeMoveDomain.word: PlanWord?
    get() = when (this) {
        is FoeMoveDomain.Hit -> null
        is FoeMoveDomain.Block -> PlanWord.BLOCK
        is FoeMoveDomain.GetAngry -> PlanWord.ANGER
        is FoeMoveDomain.Weaken -> PlanWord.WEAKEN
        is FoeMoveDomain.Stare -> PlanWord.STARE
        is FoeMoveDomain.ThrowFluff -> PlanWord.FLUFF
        is FoeMoveDomain.Call -> PlanWord.CALL
        is FoeMoveDomain.Inhale -> PlanWord.INHALE
        is FoeMoveDomain.CopyYou -> PlanWord.COPY
    }
