package com.eyther.lumbridge.games.duststorm.presentation.text

import com.eyther.lumbridge.games.duststorm.domain.model.StormBossDomain
import com.eyther.lumbridge.games.duststorm.generated.resources.Res
import com.eyther.lumbridge.games.duststorm.generated.resources.big_bun
import com.eyther.lumbridge.games.duststorm.generated.resources.big_bun_awake
import com.eyther.lumbridge.games.duststorm.generated.resources.duke
import com.eyther.lumbridge.games.duststorm.generated.resources.duke_awake
import com.eyther.lumbridge.games.duststorm.generated.resources.fridge
import com.eyther.lumbridge.games.duststorm.generated.resources.fridge_awake
import com.eyther.lumbridge.games.duststorm.generated.resources.gnome
import com.eyther.lumbridge.games.duststorm.generated.resources.gnome_awake
import com.eyther.lumbridge.games.duststorm.generated.resources.left_sock
import com.eyther.lumbridge.games.duststorm.generated.resources.left_sock_awake
import com.eyther.lumbridge.games.duststorm.generated.resources.wardrobe
import com.eyther.lumbridge.games.duststorm.generated.resources.wardrobe_awake
import org.jetbrains.compose.resources.StringResource

internal val StormBossDomain.nameText: StringResource
    get() = when (this) {
        StormBossDomain.BIG_BUN -> Res.string.big_bun
        StormBossDomain.LEFT_SOCK -> Res.string.left_sock
        StormBossDomain.DUKE -> Res.string.duke
        StormBossDomain.FRIDGE -> Res.string.fridge
        StormBossDomain.WARDROBE -> Res.string.wardrobe
        StormBossDomain.GNOME -> Res.string.gnome
    }

internal val StormBossDomain.awakeText: StringResource
    get() = when (this) {
        StormBossDomain.BIG_BUN -> Res.string.big_bun_awake
        StormBossDomain.LEFT_SOCK -> Res.string.left_sock_awake
        StormBossDomain.DUKE -> Res.string.duke_awake
        StormBossDomain.FRIDGE -> Res.string.fridge_awake
        StormBossDomain.WARDROBE -> Res.string.wardrobe_awake
        StormBossDomain.GNOME -> Res.string.gnome_awake
    }
