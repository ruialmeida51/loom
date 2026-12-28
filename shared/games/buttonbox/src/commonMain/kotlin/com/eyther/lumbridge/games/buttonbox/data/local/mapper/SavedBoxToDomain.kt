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
    val tool = BoxToolDomain.entries.firstOrNull { it.name == name }
    if (tool != null) return BoxPieceDomain.Tool(id = id, tool = tool)
    val mark = name.substringAfter(WRAP_MARK)
    if (name == KEY) return BoxPieceDomain.Key(id = id)
    if (name.startsWith(TIN)) return BoxPieceDomain.Tin(id = id, lids = mark.toIntOrNull() ?: 1)
    val boss = BoxBossDomain.entries.firstOrNull { it.name == name.substringBefore(WRAP_MARK) }
    if (boss != null) {
        return BoxPieceDomain.Boss(id = id, boss = boss, part = mark.toIntOrNull() ?: 0)
    }
    val kind = ButtonKindDomain.entries.firstOrNull { it.name == name.substringBefore(WRAP_MARK) }
        ?: return null
    return BoxPieceDomain.Button(
        id = id,
        kind = kind,
        wrap = BoxWrapDomain.entries.firstOrNull { it.name == mark },
    )
}
