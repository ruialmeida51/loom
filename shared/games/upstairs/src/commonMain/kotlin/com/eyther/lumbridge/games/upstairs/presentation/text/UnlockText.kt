package com.eyther.lumbridge.games.upstairs.presentation.text

import com.eyther.lumbridge.games.upstairs.domain.model.UnlockDomain
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.unlock_bram
import com.eyther.lumbridge.games.upstairs.generated.resources.unlock_music_box
import com.eyther.lumbridge.games.upstairs.generated.resources.unlock_paper_clip
import com.eyther.lumbridge.games.upstairs.generated.resources.unlock_pip
import com.eyther.lumbridge.games.upstairs.generated.resources.unlock_rubber_band
import com.eyther.lumbridge.games.upstairs.generated.resources.unlock_somebodys_tooth
import com.eyther.lumbridge.games.upstairs.generated.resources.unlock_wick
import org.jetbrains.compose.resources.StringResource

internal val UnlockDomain.goalText: StringResource
    get() = when (this) {
        UnlockDomain.PIP -> Res.string.unlock_pip
        UnlockDomain.WICK -> Res.string.unlock_wick
        UnlockDomain.BRAM -> Res.string.unlock_bram
        UnlockDomain.PAPER_CLIP -> Res.string.unlock_paper_clip
        UnlockDomain.MUSIC_BOX -> Res.string.unlock_music_box
        UnlockDomain.RUBBER_BAND -> Res.string.unlock_rubber_band
        UnlockDomain.SOMEBODYS_TOOTH -> Res.string.unlock_somebodys_tooth
    }
