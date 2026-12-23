package com.eyther.lumbridge.games.shedwar.presentation.text

import com.eyther.lumbridge.games.shedwar.domain.model.RoleDomain
import com.eyther.lumbridge.games.shedwar.generated.resources.Res
import com.eyther.lumbridge.games.shedwar.generated.resources.role_big
import com.eyther.lumbridge.games.shedwar.generated.resources.role_far
import com.eyther.lumbridge.games.shedwar.generated.resources.role_quick
import org.jetbrains.compose.resources.StringResource

internal val RoleDomain.text: StringResource
    get() = when (this) {
        RoleDomain.QUICK -> Res.string.role_quick
        RoleDomain.FAR -> Res.string.role_far
        RoleDomain.BIG -> Res.string.role_big
    }
