package com.eyther.lumbridge.games.hub.presentation.mapper

import com.eyther.lumbridge.games.common.domain.model.GameDomain
import com.eyther.lumbridge.games.hub.generated.resources.Res
import com.eyther.lumbridge.games.hub.generated.resources.game_button_box
import com.eyther.lumbridge.games.hub.generated.resources.game_cat_runner
import com.eyther.lumbridge.games.hub.generated.resources.game_dust_storm
import com.eyther.lumbridge.games.hub.generated.resources.game_quiet_colours
import com.eyther.lumbridge.games.hub.generated.resources.game_sock_match
import com.eyther.lumbridge.games.hub.generated.resources.game_up_the_stairs
import org.jetbrains.compose.resources.StringResource

internal val GameDomain.titleText: StringResource
    get() = when (this) {
        GameDomain.QUIET_COLOURS -> Res.string.game_quiet_colours
        GameDomain.BUTTON_BOX -> Res.string.game_button_box
        GameDomain.DUST_STORM -> Res.string.game_dust_storm
        GameDomain.UP_THE_STAIRS -> Res.string.game_up_the_stairs
        GameDomain.SOCK_MATCH -> Res.string.game_sock_match
        GameDomain.CAT_RUNNER -> Res.string.game_cat_runner
    }
