package com.eyther.lumbridge.games.upstairs.presentation.text

import com.eyther.lumbridge.games.upstairs.domain.model.GuardDomain
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.guard_clump
import com.eyther.lumbridge.games.upstairs.generated.resources.guard_dust
import com.eyther.lumbridge.games.upstairs.generated.resources.guard_moth
import com.eyther.lumbridge.games.upstairs.generated.resources.guard_sheet
import com.eyther.lumbridge.games.upstairs.generated.resources.guard_sock
import com.eyther.lumbridge.games.upstairs.generated.resources.guard_something_large
import org.jetbrains.compose.resources.StringResource

internal val GuardDomain.nameText: StringResource
    get() = when (this) {
        GuardDomain.DUST -> Res.string.guard_dust
        GuardDomain.SOCK -> Res.string.guard_sock
        GuardDomain.CLUMP -> Res.string.guard_clump
        GuardDomain.MOTH -> Res.string.guard_moth
        GuardDomain.SHEET -> Res.string.guard_sheet
        GuardDomain.SOMETHING_LARGE -> Res.string.guard_something_large
    }
