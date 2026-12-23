package com.eyther.lumbridge.games.duststorm.presentation.text

import com.eyther.lumbridge.games.duststorm.domain.model.StormBossDomain
import com.eyther.lumbridge.games.duststorm.generated.resources.Res
import com.eyther.lumbridge.games.duststorm.generated.resources.big_bun
import com.eyther.lumbridge.games.duststorm.generated.resources.big_bun_awake
import com.eyther.lumbridge.games.duststorm.generated.resources.duke
import com.eyther.lumbridge.games.duststorm.generated.resources.duke_awake
import com.eyther.lumbridge.games.duststorm.generated.resources.left_sock
import com.eyther.lumbridge.games.duststorm.generated.resources.left_sock_awake
import org.jetbrains.compose.resources.StringResource

internal val StormBossDomain.nameText: StringResource
    get() = when (this) {
        StormBossDomain.BIG_BUN -> Res.string.big_bun
        StormBossDomain.LEFT_SOCK -> Res.string.left_sock
        StormBossDomain.DUKE -> Res.string.duke
    }

internal val StormBossDomain.awakeText: StringResource
    get() = when (this) {
        StormBossDomain.BIG_BUN -> Res.string.big_bun_awake
        StormBossDomain.LEFT_SOCK -> Res.string.left_sock_awake
        StormBossDomain.DUKE -> Res.string.duke_awake
    }
