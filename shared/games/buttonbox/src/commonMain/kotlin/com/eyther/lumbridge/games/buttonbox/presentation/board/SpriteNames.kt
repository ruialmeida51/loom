package com.eyther.lumbridge.games.buttonbox.presentation.board

import com.eyther.lumbridge.games.buttonbox.domain.model.BoxThemeDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxToolDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.ButtonKindDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.KeepsakeDomain

/** The drawing of this kind in a drawer of [theme]. */
internal fun ButtonKindDomain.sprite(theme: BoxThemeDomain): String =
    "${theme.prefix}_$suffix"

private val BoxThemeDomain.prefix: String
    get() = when (this) {
        BoxThemeDomain.SEWING -> "button"
        BoxThemeDomain.BOO -> "boo"
        BoxThemeDomain.ZOO -> "zoo"
        BoxThemeDomain.ARCADE -> "arc"
        BoxThemeDomain.UNEXPLAINED -> "odd"
    }

private val ButtonKindDomain.suffix: String
    get() = when (this) {
        ButtonKindDomain.CORAL -> "coral"
        ButtonKindDomain.MUSTARD -> "mustard"
        ButtonKindDomain.SKY -> "sky"
        ButtonKindDomain.LEAF -> "leaf"
        ButtonKindDomain.PLUM -> "plum"
        ButtonKindDomain.CREAM -> "cream"
    }

internal val BoxToolDomain.sprite: String
    get() = when (this) {
        BoxToolDomain.SCISSORS_ACROSS, BoxToolDomain.SCISSORS_DOWN -> "scissors"
        BoxToolDomain.PINCUSHION -> "cushion"
        BoxToolDomain.THIMBLE -> "thimble"
        BoxToolDomain.NEEDLE -> "needle"
    }

// Scissors point the way they will cut.
internal val BoxToolDomain.turn: Float
    get() = when (this) {
        BoxToolDomain.SCISSORS_ACROSS -> 45f
        BoxToolDomain.SCISSORS_DOWN -> 135f
        BoxToolDomain.PINCUSHION, BoxToolDomain.THIMBLE, BoxToolDomain.NEEDLE -> 0f
    }

internal val KeepsakeDomain.sprite: String
    get() = when (this) {
        KeepsakeDomain.SAILOR -> "keep_sailor"
        KeepsakeDomain.MOON -> "keep_moon"
        KeepsakeDomain.TOOTH -> "keep_tooth"
        KeepsakeDomain.CAT -> "keep_cat"
        KeepsakeDomain.KEY -> "keep_key"
        KeepsakeDomain.TOFFEE -> "keep_toffee"
        KeepsakeDomain.GHOST -> "keep_ghost"
        KeepsakeDomain.GENERAL -> "keep_general"
        KeepsakeDomain.PEA -> "keep_pea"
        KeepsakeDomain.ACORN -> "keep_acorn"
        KeepsakeDomain.EYE -> "keep_eye"
        KeepsakeDomain.LAST -> "keep_last"
    }
