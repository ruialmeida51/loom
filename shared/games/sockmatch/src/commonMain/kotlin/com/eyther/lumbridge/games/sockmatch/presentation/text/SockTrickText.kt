package com.eyther.lumbridge.games.sockmatch.presentation.text

import com.eyther.lumbridge.games.sockmatch.domain.model.SockTrickDomain
import com.eyther.lumbridge.games.sockmatch.generated.resources.Res
import com.eyther.lumbridge.games.sockmatch.generated.resources.trick_frozen
import com.eyther.lumbridge.games.sockmatch.generated.resources.trick_inside_out
import com.eyther.lumbridge.games.sockmatch.generated.resources.trick_shy
import com.eyther.lumbridge.games.sockmatch.generated.resources.trick_tied
import org.jetbrains.compose.resources.StringResource

// Said once, in the first wash that has it.
internal val SockTrickDomain.introText: StringResource
    get() = when (this) {
        SockTrickDomain.INSIDE_OUT -> Res.string.trick_inside_out
        SockTrickDomain.TIED -> Res.string.trick_tied
        SockTrickDomain.FROZEN -> Res.string.trick_frozen
        SockTrickDomain.SHY -> Res.string.trick_shy
    }
