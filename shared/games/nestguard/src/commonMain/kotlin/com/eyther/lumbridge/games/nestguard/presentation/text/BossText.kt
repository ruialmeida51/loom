package com.eyther.lumbridge.games.nestguard.presentation.text

import com.eyther.lumbridge.games.nestguard.domain.model.BossDomain
import com.eyther.lumbridge.games.nestguard.generated.resources.Res
import com.eyther.lumbridge.games.nestguard.generated.resources.boss_big_bun
import com.eyther.lumbridge.games.nestguard.generated.resources.boss_duke
import com.eyther.lumbridge.games.nestguard.generated.resources.boss_left_sock
import org.jetbrains.compose.resources.StringResource

internal val BossDomain.nameText: StringResource
    get() = when (this) {
        BossDomain.BIG_BUN -> Res.string.boss_big_bun
        BossDomain.LEFT_SOCK -> Res.string.boss_left_sock
        BossDomain.DUKE -> Res.string.boss_duke
    }
