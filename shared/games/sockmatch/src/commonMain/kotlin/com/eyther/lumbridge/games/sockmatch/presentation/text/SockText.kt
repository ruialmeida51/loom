package com.eyther.lumbridge.games.sockmatch.presentation.text

import com.eyther.lumbridge.games.sockmatch.domain.model.LaunderetteThingDomain
import com.eyther.lumbridge.games.sockmatch.domain.model.SockHelperDomain
import com.eyther.lumbridge.games.sockmatch.domain.model.SockKindDomain
import com.eyther.lumbridge.games.sockmatch.generated.resources.Res
import com.eyther.lumbridge.games.sockmatch.generated.resources.helper_any
import com.eyther.lumbridge.games.sockmatch.generated.resources.helper_ball
import com.eyther.lumbridge.games.sockmatch.generated.resources.helper_tumble
import com.eyther.lumbridge.games.sockmatch.generated.resources.kind_aliens
import com.eyther.lumbridge.games.sockmatch.generated.resources.kind_bats
import com.eyther.lumbridge.games.sockmatch.generated.resources.kind_cats
import com.eyther.lumbridge.games.sockmatch.generated.resources.kind_ducks
import com.eyther.lumbridge.games.sockmatch.generated.resources.kind_eggs
import com.eyther.lumbridge.games.sockmatch.generated.resources.kind_fish
import com.eyther.lumbridge.games.sockmatch.generated.resources.kind_frogs
import com.eyther.lumbridge.games.sockmatch.generated.resources.kind_ghosts
import com.eyther.lumbridge.games.sockmatch.generated.resources.kind_hearts
import com.eyther.lumbridge.games.sockmatch.generated.resources.kind_pirate
import com.eyther.lumbridge.games.sockmatch.generated.resources.kind_popcorn
import com.eyther.lumbridge.games.sockmatch.generated.resources.kind_pumpkins
import com.eyther.lumbridge.games.sockmatch.generated.resources.kind_saucers
import com.eyther.lumbridge.games.sockmatch.generated.resources.kind_stripes
import com.eyther.lumbridge.games.sockmatch.generated.resources.thing_ball
import com.eyther.lumbridge.games.sockmatch.generated.resources.thing_ball_text
import com.eyther.lumbridge.games.sockmatch.generated.resources.thing_fern
import com.eyther.lumbridge.games.sockmatch.generated.resources.thing_fern_text
import com.eyther.lumbridge.games.sockmatch.generated.resources.thing_moon
import com.eyther.lumbridge.games.sockmatch.generated.resources.thing_moon_text
import com.eyther.lumbridge.games.sockmatch.generated.resources.thing_neon
import com.eyther.lumbridge.games.sockmatch.generated.resources.thing_neon_text
import com.eyther.lumbridge.games.sockmatch.generated.resources.thing_radio
import com.eyther.lumbridge.games.sockmatch.generated.resources.thing_radio_text
import org.jetbrains.compose.resources.StringResource

internal val SockKindDomain.nameText: StringResource
    get() = when (this) {
        SockKindDomain.STRIPES -> Res.string.kind_stripes
        SockKindDomain.GHOSTS -> Res.string.kind_ghosts
        SockKindDomain.BATS -> Res.string.kind_bats
        SockKindDomain.PUMPKINS -> Res.string.kind_pumpkins
        SockKindDomain.CATS -> Res.string.kind_cats
        SockKindDomain.FROGS -> Res.string.kind_frogs
        SockKindDomain.DUCKS -> Res.string.kind_ducks
        SockKindDomain.HEARTS -> Res.string.kind_hearts
        SockKindDomain.ALIENS -> Res.string.kind_aliens
        SockKindDomain.SAUCERS -> Res.string.kind_saucers
        SockKindDomain.PIRATE -> Res.string.kind_pirate
        SockKindDomain.FISH -> Res.string.kind_fish
        SockKindDomain.EGGS -> Res.string.kind_eggs
        SockKindDomain.POPCORN -> Res.string.kind_popcorn
    }

// The name of a helper and how many are left.
internal val SockHelperDomain.buttonText: StringResource
    get() = when (this) {
        SockHelperDomain.ANY_SOCK -> Res.string.helper_any
        SockHelperDomain.TUMBLE -> Res.string.helper_tumble
        SockHelperDomain.DRUM_BALL -> Res.string.helper_ball
    }

internal val LaunderetteThingDomain.nameText: StringResource
    get() = when (this) {
        LaunderetteThingDomain.FERN -> Res.string.thing_fern
        LaunderetteThingDomain.RADIO -> Res.string.thing_radio
        LaunderetteThingDomain.NEON_SIGN -> Res.string.thing_neon
        LaunderetteThingDomain.MIRROR_BALL -> Res.string.thing_ball
        LaunderetteThingDomain.MOON -> Res.string.thing_moon
    }

internal val LaunderetteThingDomain.isText: StringResource
    get() = when (this) {
        LaunderetteThingDomain.FERN -> Res.string.thing_fern_text
        LaunderetteThingDomain.RADIO -> Res.string.thing_radio_text
        LaunderetteThingDomain.NEON_SIGN -> Res.string.thing_neon_text
        LaunderetteThingDomain.MIRROR_BALL -> Res.string.thing_ball_text
        LaunderetteThingDomain.MOON -> Res.string.thing_moon_text
    }
