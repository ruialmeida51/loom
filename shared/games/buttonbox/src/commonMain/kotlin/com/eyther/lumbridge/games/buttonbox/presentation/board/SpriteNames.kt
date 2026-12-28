package com.eyther.lumbridge.games.buttonbox.presentation.board

import com.eyther.lumbridge.games.buttonbox.domain.model.BoxBossDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxThemeDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxToolDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.ButtonKindDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.KeepsakeDomain

internal const val KNOT = "knot"
internal const val MOTH = "moth"
internal const val PATCH = "patch"
internal const val DOUBLE_PATCH = "patch_double"
internal const val GIANT_KNOT = "giant_knot"
internal const val MOTH_QUEEN = "moth_queen"
internal const val TIN = "tin"
internal const val DOUBLE_TIN = "tin_double"
internal const val KEY = "key"

// What stands on the shelf under the drawer.
internal val ShelfSprites = listOf(
    "spool",
    "spool_sky",
    "jar",
    "cushion",
    "spool_mustard",
    "spool_leaf",
)

internal val BoxThemeDomain.lining: String get() = "lining_${name.lowercase()}"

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
        BoxToolDomain.SCISSORS_ACROSS -> "scissors_across"
        BoxToolDomain.SCISSORS_DOWN -> "scissors_down"
        BoxToolDomain.PINCUSHION -> "cushion"
        BoxToolDomain.THIMBLE -> "thimble"
        BoxToolDomain.NEEDLE -> "needle"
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

internal val BoxBossDomain.sprite: String
    get() = when (this) {
        BoxBossDomain.GIANT_KNOT -> GIANT_KNOT
        BoxBossDomain.MOTH_QUEEN -> MOTH_QUEEN
    }
