package com.eyther.lumbridge.games.upstairs.presentation.text

import com.eyther.lumbridge.games.upstairs.domain.model.TrimDomain
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.trim_cosy
import com.eyther.lumbridge.games.upstairs.generated.resources.trim_cosy_does
import com.eyther.lumbridge.games.upstairs.generated.resources.trim_gilded
import com.eyther.lumbridge.games.upstairs.generated.resources.trim_gilded_does
import com.eyther.lumbridge.games.upstairs.generated.resources.trim_haunted
import com.eyther.lumbridge.games.upstairs.generated.resources.trim_haunted_does
import com.eyther.lumbridge.games.upstairs.generated.resources.trim_patchwork
import com.eyther.lumbridge.games.upstairs.generated.resources.trim_patchwork_does
import com.eyther.lumbridge.games.upstairs.generated.resources.trim_porcelain
import com.eyther.lumbridge.games.upstairs.generated.resources.trim_porcelain_does
import com.eyther.lumbridge.games.upstairs.generated.resources.trim_spiced
import com.eyther.lumbridge.games.upstairs.generated.resources.trim_spiced_does
import com.eyther.lumbridge.games.upstairs.generated.resources.trim_starched
import com.eyther.lumbridge.games.upstairs.generated.resources.trim_starched_does

// What has been done to a card.
internal val TrimDomain.words: Words
    get() = when (this) {
        TrimDomain.STARCHED -> Words(
            name = Res.string.trim_starched,
            does = Res.string.trim_starched_does,
        )
        TrimDomain.SPICED -> Words(
            name = Res.string.trim_spiced,
            does = Res.string.trim_spiced_does,
        )
        TrimDomain.PATCHWORK -> Words(
            name = Res.string.trim_patchwork,
            does = Res.string.trim_patchwork_does,
        )
        TrimDomain.PORCELAIN -> Words(
            name = Res.string.trim_porcelain,
            does = Res.string.trim_porcelain_does,
        )
        TrimDomain.HAUNTED -> Words(
            name = Res.string.trim_haunted,
            does = Res.string.trim_haunted_does,
        )
        TrimDomain.GILDED -> Words(
            name = Res.string.trim_gilded,
            does = Res.string.trim_gilded_does,
        )
        TrimDomain.COSY -> Words(
            name = Res.string.trim_cosy,
            does = Res.string.trim_cosy_does,
        )
    }
