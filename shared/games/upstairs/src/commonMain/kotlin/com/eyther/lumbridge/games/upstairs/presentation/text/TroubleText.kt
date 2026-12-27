package com.eyther.lumbridge.games.upstairs.presentation.text

import com.eyther.lumbridge.games.upstairs.domain.model.TroubleDomain
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.trouble_fading
import com.eyther.lumbridge.games.upstairs.generated.resources.trouble_fading_does
import com.eyther.lumbridge.games.upstairs.generated.resources.trouble_none
import com.eyther.lumbridge.games.upstairs.generated.resources.trouble_none_does
import com.eyther.lumbridge.games.upstairs.generated.resources.trouble_rent
import com.eyther.lumbridge.games.upstairs.generated.resources.trouble_rent_does
import com.eyther.lumbridge.games.upstairs.generated.resources.trouble_steep
import com.eyther.lumbridge.games.upstairs.generated.resources.trouble_steep_does
import com.eyther.lumbridge.games.upstairs.generated.resources.trouble_steeper
import com.eyther.lumbridge.games.upstairs.generated.resources.trouble_steeper_does
import com.eyther.lumbridge.games.upstairs.generated.resources.trouble_sticky
import com.eyther.lumbridge.games.upstairs.generated.resources.trouble_sticky_does
import com.eyther.lumbridge.games.upstairs.generated.resources.trouble_stingy
import com.eyther.lumbridge.games.upstairs.generated.resources.trouble_stingy_does
import com.eyther.lumbridge.games.upstairs.generated.resources.trouble_tired
import com.eyther.lumbridge.games.upstairs.generated.resources.trouble_tired_does

// How much trouble the house makes, and what comes on top.
internal val TroubleDomain.words: Words
    get() = when (this) {
        TroubleDomain.NONE -> Words(
            name = Res.string.trouble_none,
            does = Res.string.trouble_none_does,
        )
        TroubleDomain.STINGY -> Words(
            name = Res.string.trouble_stingy,
            does = Res.string.trouble_stingy_does,
        )
        TroubleDomain.STEEP -> Words(
            name = Res.string.trouble_steep,
            does = Res.string.trouble_steep_does,
        )
        TroubleDomain.STICKY -> Words(
            name = Res.string.trouble_sticky,
            does = Res.string.trouble_sticky_does,
        )
        TroubleDomain.TIRED -> Words(
            name = Res.string.trouble_tired,
            does = Res.string.trouble_tired_does,
        )
        TroubleDomain.STEEPER -> Words(
            name = Res.string.trouble_steeper,
            does = Res.string.trouble_steeper_does,
        )
        TroubleDomain.FADING -> Words(
            name = Res.string.trouble_fading,
            does = Res.string.trouble_fading_does,
        )
        TroubleDomain.RENT -> Words(
            name = Res.string.trouble_rent,
            does = Res.string.trouble_rent_does,
        )
    }
