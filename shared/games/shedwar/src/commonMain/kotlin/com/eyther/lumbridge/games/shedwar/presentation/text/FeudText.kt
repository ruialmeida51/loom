package com.eyther.lumbridge.games.shedwar.presentation.text

import com.eyther.lumbridge.games.shedwar.domain.model.FeudDomain
import com.eyther.lumbridge.games.shedwar.generated.resources.Res
import com.eyther.lumbridge.games.shedwar.generated.resources.feud_feud
import com.eyther.lumbridge.games.shedwar.generated.resources.feud_feud_text
import com.eyther.lumbridge.games.shedwar.generated.resources.feud_squabble
import com.eyther.lumbridge.games.shedwar.generated.resources.feud_squabble_text
import com.eyther.lumbridge.games.shedwar.generated.resources.feud_war
import com.eyther.lumbridge.games.shedwar.generated.resources.feud_war_text
import org.jetbrains.compose.resources.StringResource

internal val FeudDomain.nameText: StringResource
    get() = when (this) {
        FeudDomain.SQUABBLE -> Res.string.feud_squabble
        FeudDomain.FEUD -> Res.string.feud_feud
        FeudDomain.WAR -> Res.string.feud_war
    }

internal val FeudDomain.text: StringResource
    get() = when (this) {
        FeudDomain.SQUABBLE -> Res.string.feud_squabble_text
        FeudDomain.FEUD -> Res.string.feud_feud_text
        FeudDomain.WAR -> Res.string.feud_war_text
    }
