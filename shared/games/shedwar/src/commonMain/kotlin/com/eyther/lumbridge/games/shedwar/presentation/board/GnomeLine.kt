package com.eyther.lumbridge.games.shedwar.presentation.board

import com.eyther.lumbridge.games.shedwar.generated.resources.Res
import com.eyther.lumbridge.games.shedwar.generated.resources.line_crumbling
import com.eyther.lumbridge.games.shedwar.generated.resources.line_his_age
import com.eyther.lumbridge.games.shedwar.generated.resources.line_his_half
import com.eyther.lumbridge.games.shedwar.generated.resources.line_his_last
import com.eyther.lumbridge.games.shedwar.generated.resources.line_his_special
import com.eyther.lumbridge.games.shedwar.generated.resources.line_start
import com.eyther.lumbridge.games.shedwar.generated.resources.line_your_age
import com.eyther.lumbridge.games.shedwar.generated.resources.line_your_half
import com.eyther.lumbridge.games.shedwar.generated.resources.line_your_special
import org.jetbrains.compose.resources.StringResource

/** What the neighbour shouts over the fence. */
internal enum class GnomeLine(val text: StringResource) {
    START(Res.string.line_start),
    HIS_AGE(Res.string.line_his_age),
    YOUR_AGE(Res.string.line_your_age),
    HIS_HALF(Res.string.line_his_half),
    HIS_LAST(Res.string.line_his_last),
    YOUR_HALF(Res.string.line_your_half),
    HIS_SPECIAL(Res.string.line_his_special),
    YOUR_SPECIAL(Res.string.line_your_special),
    CRUMBLING(Res.string.line_crumbling),
}
