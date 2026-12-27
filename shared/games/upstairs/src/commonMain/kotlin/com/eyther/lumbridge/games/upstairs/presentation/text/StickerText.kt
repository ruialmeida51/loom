package com.eyther.lumbridge.games.upstairs.presentation.text

import com.eyther.lumbridge.games.upstairs.domain.model.StickerDomain
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.sticker_fading
import com.eyther.lumbridge.games.upstairs.generated.resources.sticker_fading_does
import com.eyther.lumbridge.games.upstairs.generated.resources.sticker_rented
import com.eyther.lumbridge.games.upstairs.generated.resources.sticker_rented_does
import com.eyther.lumbridge.games.upstairs.generated.resources.sticker_stuck
import com.eyther.lumbridge.games.upstairs.generated.resources.sticker_stuck_does

// What is wrong with a charm.
internal val StickerDomain.words: Words
    get() = when (this) {
        StickerDomain.STUCK -> Words(
            name = Res.string.sticker_stuck,
            does = Res.string.sticker_stuck_does,
        )
        StickerDomain.FADING -> Words(
            name = Res.string.sticker_fading,
            does = Res.string.sticker_fading_does,
        )
        StickerDomain.RENTED -> Words(
            name = Res.string.sticker_rented,
            does = Res.string.sticker_rented_does,
        )
    }
