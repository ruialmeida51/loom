package com.eyther.lumbridge.games.upstairs.presentation.text

import com.eyther.lumbridge.games.upstairs.domain.model.FoeDomain
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.foe_big_bun
import com.eyther.lumbridge.games.upstairs.generated.resources.foe_duke_dustin
import com.eyther.lumbridge.games.upstairs.generated.resources.foe_haunted_cabinet
import com.eyther.lumbridge.games.upstairs.generated.resources.foe_left_sock
import com.eyther.lumbridge.games.upstairs.generated.resources.foe_old_lights
import com.eyther.lumbridge.games.upstairs.generated.resources.foe_polite_ghost
import com.eyther.lumbridge.games.upstairs.generated.resources.foe_suspicious_plush
import com.eyther.lumbridge.games.upstairs.generated.resources.foe_toothed_sock
import com.eyther.lumbridge.games.upstairs.generated.resources.foe_under_bed_thing
import org.jetbrains.compose.resources.StringResource

internal val FoeDomain.nameText: StringResource
    get() = when (this) {
        FoeDomain.UNDER_BED_THING -> Res.string.foe_under_bed_thing
        FoeDomain.TOOTHED_SOCK -> Res.string.foe_toothed_sock
        FoeDomain.SUSPICIOUS_PLUSH -> Res.string.foe_suspicious_plush
        FoeDomain.POLITE_GHOST -> Res.string.foe_polite_ghost
        FoeDomain.HAUNTED_CABINET -> Res.string.foe_haunted_cabinet
        FoeDomain.OLD_LIGHTS -> Res.string.foe_old_lights
        FoeDomain.BIG_BUN -> Res.string.foe_big_bun
        FoeDomain.LEFT_SOCK -> Res.string.foe_left_sock
        FoeDomain.DUKE_DUSTIN -> Res.string.foe_duke_dustin
    }
