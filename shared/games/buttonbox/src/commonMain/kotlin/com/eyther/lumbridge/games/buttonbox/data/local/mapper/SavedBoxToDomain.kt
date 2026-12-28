package com.eyther.lumbridge.games.buttonbox.data.local.mapper

import com.eyther.lumbridge.games.buttonbox.data.local.model.SavedBox
import com.eyther.lumbridge.games.buttonbox.data.local.model.SavedRound
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxBossDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxCellDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxPieceDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxRoundDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxSaveDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxShapeDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxToolDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxWrapDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.ButtonKindDomain
import com.eyther.lumbridge.games.buttonbox.domain.play.BoxBoard
import com.eyther.lumbridge.games.buttonbox.domain.play.BoxDrawers

internal fun SavedBox.toDomain(): BoxSaveDomain = BoxSaveDomain(
    drawer = drawer,
    spools = spools,
    best = best,
    round = round?.toDomain(),
    bottomless = bottomless?.toDomain(),
)

// Null when the drawer has changed since, so it opens afresh instead of half filled.
private fun SavedRound.toDomain(): BoxRoundDomain? {
    if (drawer != null && edition != EDITION) return null
    val opened = drawer?.let(BoxDrawers::drawer)
    val shape = opened?.shape ?: BoxShapeDomain.FULL
    val laid = pieces.mapIndexed { index, name -> piece(id = index, name = name) }
    val filled = BoxCellDomain.everyCell.indices.filter { laid.getOrNull(it) != null }
    val fits = filled == shape.cells.map(BoxBoard::index) &&
        patches.size == laid.size &&
        left.size == opened?.goals.orEmpty().size
    if (!fits) return null
    return BoxRoundDomain(
        drawer = opened,
        board = BoxBoard(shape = shape, pieces = laid, patches = patches),
        left = left,
        nextId = laid.size,
        luck = luck,
        swaps = swaps,
        points = points,
        buttons = buttons,
    )
}

private fun piece(id: Int, name: String): BoxPieceDomain? {
    val word = name.substringBefore(WRAP_MARK)
    val mark = name.substringAfter(delimiter = WRAP_MARK, missingDelimiterValue = "")
    val tool = BoxToolDomain.entries.firstOrNull { it.name == word }
    val boss = BoxBossDomain.entries.firstOrNull { it.name == word }
    val kind = ButtonKindDomain.entries.firstOrNull { it.name == word }
    return when {
        tool != null -> BoxPieceDomain.Tool(id = id, tool = tool)
        word == KEY -> BoxPieceDomain.Key(id = id)
        word == TIN -> BoxPieceDomain.Tin(id = id, lids = mark.toIntOrNull() ?: 1)
        boss != null -> BoxPieceDomain.Boss(id = id, boss = boss, part = mark.toIntOrNull() ?: 0)
        kind != null -> BoxPieceDomain.Button(
            id = id,
            kind = kind,
            wrap = BoxWrapDomain.entries.firstOrNull { it.name == mark },
        )
        else -> null
    }
}
