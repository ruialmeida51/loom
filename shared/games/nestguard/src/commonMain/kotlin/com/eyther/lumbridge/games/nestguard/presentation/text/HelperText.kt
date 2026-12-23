package com.eyther.lumbridge.games.nestguard.presentation.text

import com.eyther.lumbridge.games.nestguard.domain.model.HelperDomain
import com.eyther.lumbridge.games.nestguard.generated.resources.Res
import com.eyther.lumbridge.games.nestguard.generated.resources.helper_glow
import com.eyther.lumbridge.games.nestguard.generated.resources.helper_glow_does
import com.eyther.lumbridge.games.nestguard.generated.resources.helper_lunch
import com.eyther.lumbridge.games.nestguard.generated.resources.helper_lunch_does
import com.eyther.lumbridge.games.nestguard.generated.resources.helper_mat
import com.eyther.lumbridge.games.nestguard.generated.resources.helper_mat_does
import com.eyther.lumbridge.games.nestguard.generated.resources.helper_music
import com.eyther.lumbridge.games.nestguard.generated.resources.helper_music_does
import com.eyther.lumbridge.games.nestguard.generated.resources.helper_plan
import com.eyther.lumbridge.games.nestguard.generated.resources.helper_plan_does
import com.eyther.lumbridge.games.nestguard.generated.resources.helper_pocket
import com.eyther.lumbridge.games.nestguard.generated.resources.helper_pocket_does
import com.eyther.lumbridge.games.nestguard.generated.resources.helper_push
import com.eyther.lumbridge.games.nestguard.generated.resources.helper_push_does
import com.eyther.lumbridge.games.nestguard.generated.resources.helper_spine
import com.eyther.lumbridge.games.nestguard.generated.resources.helper_spine_does
import com.eyther.lumbridge.games.nestguard.generated.resources.helper_steam
import com.eyther.lumbridge.games.nestguard.generated.resources.helper_steam_does
import com.eyther.lumbridge.games.nestguard.generated.resources.helper_wind
import com.eyther.lumbridge.games.nestguard.generated.resources.helper_wind_does
import org.jetbrains.compose.resources.StringResource

internal val HelperDomain.nameText: StringResource
    get() = when (this) {
        HelperDomain.STEAM -> Res.string.helper_steam
        HelperDomain.SPINE -> Res.string.helper_spine
        HelperDomain.GLOW -> Res.string.helper_glow
        HelperDomain.PUSH -> Res.string.helper_push
        HelperDomain.LUNCH -> Res.string.helper_lunch
        HelperDomain.MUSIC -> Res.string.helper_music
        HelperDomain.POCKET -> Res.string.helper_pocket
        HelperDomain.WIND -> Res.string.helper_wind
        HelperDomain.MAT -> Res.string.helper_mat
        HelperDomain.PLAN -> Res.string.helper_plan
    }

internal val HelperDomain.doesText: StringResource
    get() = when (this) {
        HelperDomain.STEAM -> Res.string.helper_steam_does
        HelperDomain.SPINE -> Res.string.helper_spine_does
        HelperDomain.GLOW -> Res.string.helper_glow_does
        HelperDomain.PUSH -> Res.string.helper_push_does
        HelperDomain.LUNCH -> Res.string.helper_lunch_does
        HelperDomain.MUSIC -> Res.string.helper_music_does
        HelperDomain.POCKET -> Res.string.helper_pocket_does
        HelperDomain.WIND -> Res.string.helper_wind_does
        HelperDomain.MAT -> Res.string.helper_mat_does
        HelperDomain.PLAN -> Res.string.helper_plan_does
    }
