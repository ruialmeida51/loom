package com.eyther.lumbridge.games.upstairs.presentation.text

import com.eyther.lumbridge.games.upstairs.domain.model.WaxDomain
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.wax_blue
import com.eyther.lumbridge.games.upstairs.generated.resources.wax_blue_does
import com.eyther.lumbridge.games.upstairs.generated.resources.wax_gold
import com.eyther.lumbridge.games.upstairs.generated.resources.wax_gold_does
import com.eyther.lumbridge.games.upstairs.generated.resources.wax_purple
import com.eyther.lumbridge.games.upstairs.generated.resources.wax_purple_does
import com.eyther.lumbridge.games.upstairs.generated.resources.wax_red
import com.eyther.lumbridge.games.upstairs.generated.resources.wax_red_does

// The seal on a card.
internal val WaxDomain.words: Words
    get() = when (this) {
        WaxDomain.GOLD -> Words(
            name = Res.string.wax_gold,
            does = Res.string.wax_gold_does,
        )
        WaxDomain.RED -> Words(
            name = Res.string.wax_red,
            does = Res.string.wax_red_does,
        )
        WaxDomain.BLUE -> Words(
            name = Res.string.wax_blue,
            does = Res.string.wax_blue_does,
        )
        WaxDomain.PURPLE -> Words(
            name = Res.string.wax_purple,
            does = Res.string.wax_purple_does,
        )
    }
