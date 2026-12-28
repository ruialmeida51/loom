package com.eyther.lumbridge.games.buttonbox.data.local.mapper

import com.eyther.lumbridge.games.buttonbox.data.local.model.SavedBox
import com.eyther.lumbridge.games.buttonbox.data.local.model.SavedRound
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxPieceDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxRoundDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxSaveDomain

internal const val WRAP_MARK = "/"

// Goes up when the drawers are laid out differently.
internal const val EDITION = 2
internal const val TIN = "TIN"
internal const val KEY = "KEY"

internal fun BoxSaveDomain.toSaved(): SavedBox = SavedBox(
    drawer = drawer,
    spools = spools,
    best = best,
    round = round?.toSaved(),
    bottomless = bottomless?.toSaved(),
)

private fun BoxRoundDomain.toSaved() = SavedRound(
    edition = EDITION,
    drawer = drawer?.number,
    pieces = board.pieces.map { piece -> piece.toSaved() },
    patches = board.patches,
    left = left,
    luck = luck,
    swaps = swaps,
    points = points,
    buttons = buttons,
)

private fun BoxPieceDomain?.toSaved(): String = when (this) {
    is BoxPieceDomain.Button -> listOfNotNull(kind.name, wrap?.name).joinToString(WRAP_MARK)
    is BoxPieceDomain.Tool -> tool.name
    is BoxPieceDomain.Tin -> TIN + WRAP_MARK + lids
    is BoxPieceDomain.Key -> KEY
    is BoxPieceDomain.Boss -> boss.name + WRAP_MARK + part
    null -> ""
}
