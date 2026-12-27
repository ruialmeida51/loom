package com.eyther.lumbridge.games.duststorm.presentation.text

import com.eyther.lumbridge.games.duststorm.domain.model.StormIdeaDomain
import com.eyther.lumbridge.games.duststorm.generated.resources.Res
import com.eyther.lumbridge.games.duststorm.generated.resources.idea_big_hands
import com.eyther.lumbridge.games.duststorm.generated.resources.idea_big_hands_does
import com.eyther.lumbridge.games.duststorm.generated.resources.idea_deep_breath
import com.eyther.lumbridge.games.duststorm.generated.resources.idea_deep_breath_does
import com.eyther.lumbridge.games.duststorm.generated.resources.idea_early_bird
import com.eyther.lumbridge.games.duststorm.generated.resources.idea_early_bird_does
import com.eyther.lumbridge.games.duststorm.generated.resources.idea_full_moon
import com.eyther.lumbridge.games.duststorm.generated.resources.idea_full_moon_does
import com.eyther.lumbridge.games.duststorm.generated.resources.idea_hoarder
import com.eyther.lumbridge.games.duststorm.generated.resources.idea_hoarder_does
import com.eyther.lumbridge.games.duststorm.generated.resources.idea_leftovers
import com.eyther.lumbridge.games.duststorm.generated.resources.idea_leftovers_does
import com.eyther.lumbridge.games.duststorm.generated.resources.idea_magnetic
import com.eyther.lumbridge.games.duststorm.generated.resources.idea_magnetic_does
import com.eyther.lumbridge.games.duststorm.generated.resources.idea_petty
import com.eyther.lumbridge.games.duststorm.generated.resources.idea_petty_does
import com.eyther.lumbridge.games.duststorm.generated.resources.idea_restless
import com.eyther.lumbridge.games.duststorm.generated.resources.idea_restless_does
import com.eyther.lumbridge.games.duststorm.generated.resources.idea_slow_cooking
import com.eyther.lumbridge.games.duststorm.generated.resources.idea_slow_cooking_does
import com.eyther.lumbridge.games.duststorm.generated.resources.idea_thin_skin
import com.eyther.lumbridge.games.duststorm.generated.resources.idea_thin_skin_does
import com.eyther.lumbridge.games.duststorm.generated.resources.idea_wide_load
import com.eyther.lumbridge.games.duststorm.generated.resources.idea_wide_load_does
import org.jetbrains.compose.resources.StringResource

internal val StormIdeaDomain.nameText: StringResource
    get() = when (this) {
        StormIdeaDomain.LEFTOVERS -> Res.string.idea_leftovers
        StormIdeaDomain.FULL_MOON -> Res.string.idea_full_moon
        StormIdeaDomain.BIG_HANDS -> Res.string.idea_big_hands
        StormIdeaDomain.SLOW_COOKING -> Res.string.idea_slow_cooking
        StormIdeaDomain.DEEP_BREATH -> Res.string.idea_deep_breath
        StormIdeaDomain.RESTLESS -> Res.string.idea_restless
        StormIdeaDomain.MAGNETIC -> Res.string.idea_magnetic
        StormIdeaDomain.THIN_SKIN -> Res.string.idea_thin_skin
        StormIdeaDomain.PETTY -> Res.string.idea_petty
        StormIdeaDomain.HOARDER -> Res.string.idea_hoarder
        StormIdeaDomain.WIDE_LOAD -> Res.string.idea_wide_load
        StormIdeaDomain.EARLY_BIRD -> Res.string.idea_early_bird
    }

internal val StormIdeaDomain.doesText: StringResource
    get() = when (this) {
        StormIdeaDomain.LEFTOVERS -> Res.string.idea_leftovers_does
        StormIdeaDomain.FULL_MOON -> Res.string.idea_full_moon_does
        StormIdeaDomain.BIG_HANDS -> Res.string.idea_big_hands_does
        StormIdeaDomain.SLOW_COOKING -> Res.string.idea_slow_cooking_does
        StormIdeaDomain.DEEP_BREATH -> Res.string.idea_deep_breath_does
        StormIdeaDomain.RESTLESS -> Res.string.idea_restless_does
        StormIdeaDomain.MAGNETIC -> Res.string.idea_magnetic_does
        StormIdeaDomain.THIN_SKIN -> Res.string.idea_thin_skin_does
        StormIdeaDomain.PETTY -> Res.string.idea_petty_does
        StormIdeaDomain.HOARDER -> Res.string.idea_hoarder_does
        StormIdeaDomain.WIDE_LOAD -> Res.string.idea_wide_load_does
        StormIdeaDomain.EARLY_BIRD -> Res.string.idea_early_bird_does
    }
