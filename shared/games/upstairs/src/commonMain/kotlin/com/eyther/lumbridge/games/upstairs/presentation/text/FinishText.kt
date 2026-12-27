package com.eyther.lumbridge.games.upstairs.presentation.text

import com.eyther.lumbridge.games.upstairs.domain.model.FinishDomain
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.finish_glitter
import com.eyther.lumbridge.games.upstairs.generated.resources.finish_glitter_does
import com.eyther.lumbridge.games.upstairs.generated.resources.finish_lacquered
import com.eyther.lumbridge.games.upstairs.generated.resources.finish_lacquered_does
import com.eyther.lumbridge.games.upstairs.generated.resources.finish_rainbow
import com.eyther.lumbridge.games.upstairs.generated.resources.finish_rainbow_does
import com.eyther.lumbridge.games.upstairs.generated.resources.finish_see_through
import com.eyther.lumbridge.games.upstairs.generated.resources.finish_see_through_does

// How a charm or a card is finished.
internal val FinishDomain.words: Words
    get() = when (this) {
        FinishDomain.LACQUERED -> Words(
            name = Res.string.finish_lacquered,
            does = Res.string.finish_lacquered_does,
        )
        FinishDomain.GLITTER -> Words(
            name = Res.string.finish_glitter,
            does = Res.string.finish_glitter_does,
        )
        FinishDomain.RAINBOW -> Words(
            name = Res.string.finish_rainbow,
            does = Res.string.finish_rainbow_does,
        )
        FinishDomain.SEE_THROUGH -> Words(
            name = Res.string.finish_see_through,
            does = Res.string.finish_see_through_does,
        )
    }
