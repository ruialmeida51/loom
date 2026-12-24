package com.eyther.lumbridge.games.upstairs.presentation.text

import com.eyther.lumbridge.games.upstairs.domain.model.HeroDomain
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.hero_bram
import com.eyther.lumbridge.games.upstairs.generated.resources.hero_bram_plays
import com.eyther.lumbridge.games.upstairs.generated.resources.hero_moss
import com.eyther.lumbridge.games.upstairs.generated.resources.hero_moss_plays
import com.eyther.lumbridge.games.upstairs.generated.resources.hero_pip
import com.eyther.lumbridge.games.upstairs.generated.resources.hero_pip_plays
import com.eyther.lumbridge.games.upstairs.generated.resources.hero_wick
import com.eyther.lumbridge.games.upstairs.generated.resources.hero_wick_plays

// A hero, and what is different about a climb with them.
internal val HeroDomain.words: Words
    get() = when (this) {
        HeroDomain.MOSS -> Words(
            name = Res.string.hero_moss,
            does = Res.string.hero_moss_plays,
        )
        HeroDomain.PIP -> Words(
            name = Res.string.hero_pip,
            does = Res.string.hero_pip_plays,
        )
        HeroDomain.WICK -> Words(
            name = Res.string.hero_wick,
            does = Res.string.hero_wick_plays,
        )
        HeroDomain.BRAM -> Words(
            name = Res.string.hero_bram,
            does = Res.string.hero_bram_plays,
        )
    }
