package com.eyther.lumbridge.games.nestguard.presentation.text

import com.eyther.lumbridge.games.nestguard.domain.model.TrickDomain
import com.eyther.lumbridge.games.nestguard.generated.resources.Res
import com.eyther.lumbridge.games.nestguard.generated.resources.trick_bright_spark
import com.eyther.lumbridge.games.nestguard.generated.resources.trick_bright_spark_does
import com.eyther.lumbridge.games.nestguard.generated.resources.trick_clean_sweep
import com.eyther.lumbridge.games.nestguard.generated.resources.trick_clean_sweep_does
import com.eyther.lumbridge.games.nestguard.generated.resources.trick_double_spout
import com.eyther.lumbridge.games.nestguard.generated.resources.trick_double_spout_does
import com.eyther.lumbridge.games.nestguard.generated.resources.trick_dustpan
import com.eyther.lumbridge.games.nestguard.generated.resources.trick_dustpan_does
import com.eyther.lumbridge.games.nestguard.generated.resources.trick_fairy_lights
import com.eyther.lumbridge.games.nestguard.generated.resources.trick_fairy_lights_does
import com.eyther.lumbridge.games.nestguard.generated.resources.trick_full_kettle
import com.eyther.lumbridge.games.nestguard.generated.resources.trick_full_kettle_does
import com.eyther.lumbridge.games.nestguard.generated.resources.trick_growth_spurt
import com.eyther.lumbridge.games.nestguard.generated.resources.trick_growth_spurt_does
import com.eyther.lumbridge.games.nestguard.generated.resources.trick_in_bloom
import com.eyther.lumbridge.games.nestguard.generated.resources.trick_in_bloom_does
import com.eyther.lumbridge.games.nestguard.generated.resources.trick_long_spines
import com.eyther.lumbridge.games.nestguard.generated.resources.trick_long_spines_does
import com.eyther.lumbridge.games.nestguard.generated.resources.trick_long_sweep
import com.eyther.lumbridge.games.nestguard.generated.resources.trick_long_sweep_does
import com.eyther.lumbridge.games.nestguard.generated.resources.trick_night_light
import com.eyther.lumbridge.games.nestguard.generated.resources.trick_night_light_does
import com.eyther.lumbridge.games.nestguard.generated.resources.trick_prickly
import com.eyther.lumbridge.games.nestguard.generated.resources.trick_prickly_does
import com.eyther.lumbridge.games.nestguard.generated.resources.trick_quick_feet
import com.eyther.lumbridge.games.nestguard.generated.resources.trick_quick_feet_does
import com.eyther.lumbridge.games.nestguard.generated.resources.trick_rolling_boil
import com.eyther.lumbridge.games.nestguard.generated.resources.trick_rolling_boil_does
import com.eyther.lumbridge.games.nestguard.generated.resources.trick_scalding
import com.eyther.lumbridge.games.nestguard.generated.resources.trick_scalding_does
import com.eyther.lumbridge.games.nestguard.generated.resources.trick_sharp_eye
import com.eyther.lumbridge.games.nestguard.generated.resources.trick_sharp_eye_does
import com.eyther.lumbridge.games.nestguard.generated.resources.trick_spotlight
import com.eyther.lumbridge.games.nestguard.generated.resources.trick_spotlight_does
import com.eyther.lumbridge.games.nestguard.generated.resources.trick_stiff_bristles
import com.eyther.lumbridge.games.nestguard.generated.resources.trick_stiff_bristles_does
import com.eyther.lumbridge.games.nestguard.generated.resources.trick_tea_for_everyone
import com.eyther.lumbridge.games.nestguard.generated.resources.trick_tea_for_everyone_does
import com.eyther.lumbridge.games.nestguard.generated.resources.trick_team_player
import com.eyther.lumbridge.games.nestguard.generated.resources.trick_team_player_does
import com.eyther.lumbridge.games.nestguard.generated.resources.trick_two_spines
import com.eyther.lumbridge.games.nestguard.generated.resources.trick_two_spines_does
import com.eyther.lumbridge.games.nestguard.generated.resources.trick_warm_glow
import com.eyther.lumbridge.games.nestguard.generated.resources.trick_warm_glow_does
import com.eyther.lumbridge.games.nestguard.generated.resources.trick_whistle
import com.eyther.lumbridge.games.nestguard.generated.resources.trick_whistle_does
import com.eyther.lumbridge.games.nestguard.generated.resources.trick_wide_shade
import com.eyther.lumbridge.games.nestguard.generated.resources.trick_wide_shade_does
import org.jetbrains.compose.resources.StringResource

internal val TrickDomain.nameText: StringResource
    get() = when (this) {
        TrickDomain.ROLLING_BOIL -> Res.string.trick_rolling_boil
        TrickDomain.WHISTLE -> Res.string.trick_whistle
        TrickDomain.DOUBLE_SPOUT -> Res.string.trick_double_spout
        TrickDomain.SCALDING -> Res.string.trick_scalding
        TrickDomain.TEA_FOR_EVERYONE -> Res.string.trick_tea_for_everyone
        TrickDomain.FULL_KETTLE -> Res.string.trick_full_kettle
        TrickDomain.TWO_SPINES -> Res.string.trick_two_spines
        TrickDomain.LONG_SPINES -> Res.string.trick_long_spines
        TrickDomain.PRICKLY -> Res.string.trick_prickly
        TrickDomain.GROWTH_SPURT -> Res.string.trick_growth_spurt
        TrickDomain.SHARP_EYE -> Res.string.trick_sharp_eye
        TrickDomain.IN_BLOOM -> Res.string.trick_in_bloom
        TrickDomain.WARM_GLOW -> Res.string.trick_warm_glow
        TrickDomain.WIDE_SHADE -> Res.string.trick_wide_shade
        TrickDomain.NIGHT_LIGHT -> Res.string.trick_night_light
        TrickDomain.BRIGHT_SPARK -> Res.string.trick_bright_spark
        TrickDomain.FAIRY_LIGHTS -> Res.string.trick_fairy_lights
        TrickDomain.SPOTLIGHT -> Res.string.trick_spotlight
        TrickDomain.LONG_SWEEP -> Res.string.trick_long_sweep
        TrickDomain.STIFF_BRISTLES -> Res.string.trick_stiff_bristles
        TrickDomain.DUSTPAN -> Res.string.trick_dustpan
        TrickDomain.QUICK_FEET -> Res.string.trick_quick_feet
        TrickDomain.CLEAN_SWEEP -> Res.string.trick_clean_sweep
        TrickDomain.TEAM_PLAYER -> Res.string.trick_team_player
    }

internal val TrickDomain.doesText: StringResource
    get() = when (this) {
        TrickDomain.ROLLING_BOIL -> Res.string.trick_rolling_boil_does
        TrickDomain.WHISTLE -> Res.string.trick_whistle_does
        TrickDomain.DOUBLE_SPOUT -> Res.string.trick_double_spout_does
        TrickDomain.SCALDING -> Res.string.trick_scalding_does
        TrickDomain.TEA_FOR_EVERYONE -> Res.string.trick_tea_for_everyone_does
        TrickDomain.FULL_KETTLE -> Res.string.trick_full_kettle_does
        TrickDomain.TWO_SPINES -> Res.string.trick_two_spines_does
        TrickDomain.LONG_SPINES -> Res.string.trick_long_spines_does
        TrickDomain.PRICKLY -> Res.string.trick_prickly_does
        TrickDomain.GROWTH_SPURT -> Res.string.trick_growth_spurt_does
        TrickDomain.SHARP_EYE -> Res.string.trick_sharp_eye_does
        TrickDomain.IN_BLOOM -> Res.string.trick_in_bloom_does
        TrickDomain.WARM_GLOW -> Res.string.trick_warm_glow_does
        TrickDomain.WIDE_SHADE -> Res.string.trick_wide_shade_does
        TrickDomain.NIGHT_LIGHT -> Res.string.trick_night_light_does
        TrickDomain.BRIGHT_SPARK -> Res.string.trick_bright_spark_does
        TrickDomain.FAIRY_LIGHTS -> Res.string.trick_fairy_lights_does
        TrickDomain.SPOTLIGHT -> Res.string.trick_spotlight_does
        TrickDomain.LONG_SWEEP -> Res.string.trick_long_sweep_does
        TrickDomain.STIFF_BRISTLES -> Res.string.trick_stiff_bristles_does
        TrickDomain.DUSTPAN -> Res.string.trick_dustpan_does
        TrickDomain.QUICK_FEET -> Res.string.trick_quick_feet_does
        TrickDomain.CLEAN_SWEEP -> Res.string.trick_clean_sweep_does
        TrickDomain.TEAM_PLAYER -> Res.string.trick_team_player_does
    }
