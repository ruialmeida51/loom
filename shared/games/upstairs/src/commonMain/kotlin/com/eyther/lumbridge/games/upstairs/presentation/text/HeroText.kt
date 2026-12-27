package com.eyther.lumbridge.games.upstairs.presentation.text

import com.eyther.lumbridge.games.upstairs.domain.model.HeroDomain
import com.eyther.lumbridge.games.upstairs.domain.model.SuitDomain
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.hero_bram
import com.eyther.lumbridge.games.upstairs.generated.resources.hero_bram_plays
import com.eyther.lumbridge.games.upstairs.generated.resources.hero_duke
import com.eyther.lumbridge.games.upstairs.generated.resources.hero_duke_plays
import com.eyther.lumbridge.games.upstairs.generated.resources.hero_ghost
import com.eyther.lumbridge.games.upstairs.generated.resources.hero_ghost_plays
import com.eyther.lumbridge.games.upstairs.generated.resources.hero_landlord
import com.eyther.lumbridge.games.upstairs.generated.resources.hero_landlord_plays
import com.eyther.lumbridge.games.upstairs.generated.resources.hero_moss
import com.eyther.lumbridge.games.upstairs.generated.resources.hero_moss_plays
import com.eyther.lumbridge.games.upstairs.generated.resources.hero_pip
import com.eyther.lumbridge.games.upstairs.generated.resources.hero_pip_plays
import com.eyther.lumbridge.games.upstairs.generated.resources.hero_sock
import com.eyther.lumbridge.games.upstairs.generated.resources.hero_sock_plays
import com.eyther.lumbridge.games.upstairs.generated.resources.hero_wick
import com.eyther.lumbridge.games.upstairs.generated.resources.hero_wick_plays
import org.jetbrains.compose.resources.StringResource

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
        HeroDomain.DUKE -> Words(
            name = Res.string.hero_duke,
            does = Res.string.hero_duke_plays,
        )
        HeroDomain.GHOST -> Words(
            name = Res.string.hero_ghost,
            does = Res.string.hero_ghost_plays,
        )
        HeroDomain.SOCK -> Words(
            name = Res.string.hero_sock,
            does = Res.string.hero_sock_plays,
        )
        HeroDomain.LANDLORD -> Words(
            name = Res.string.hero_landlord,
            does = Res.string.hero_landlord_plays,
        )
    }

// The suit on a card, which has the name of the one it belongs to.
internal val SuitDomain.nameText: StringResource
    get() = when (this) {
        SuitDomain.MOSS -> Res.string.hero_moss
        SuitDomain.PIP -> Res.string.hero_pip
        SuitDomain.WICK -> Res.string.hero_wick
        SuitDomain.BRAM -> Res.string.hero_bram
    }
