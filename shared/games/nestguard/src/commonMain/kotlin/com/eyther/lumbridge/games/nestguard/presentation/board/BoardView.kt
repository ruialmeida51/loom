package com.eyther.lumbridge.games.nestguard.presentation.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import com.eyther.lumbridge.games.common.presentation.board.PlayArea
import com.eyther.lumbridge.games.nestguard.domain.battle.BoardSpot
import com.eyther.lumbridge.games.nestguard.domain.battle.NestMap

private const val SHIFT = (NestMap.WIDTH - NestMap.HEIGHT) / 2

/**
 * How the room lies on the screen. A phone on its side sees it lying down as well: what comes in
 * from above then comes in from the left, and everybody still stands upright.
 */
internal data class BoardView(val sideways: Boolean) {
    val playArea: PlayArea = PlayArea(
        top = 0f,
        bottom = if (sideways) NestMap.WIDTH else NestMap.HEIGHT,
    )

    val room: Rect = if (sideways) {
        Rect(left = SHIFT, top = 0f, right = SHIFT + NestMap.HEIGHT, bottom = NestMap.WIDTH)
    } else {
        Rect(left = 0f, top = 0f, right = NestMap.WIDTH, bottom = NestMap.HEIGHT)
    }

    fun place(spot: BoardSpot): Offset = if (sideways) {
        Offset(x = spot.y + SHIFT, y = spot.x)
    } else {
        Offset(x = spot.x, y = spot.y)
    }

    fun spot(at: Offset): BoardSpot = if (sideways) {
        BoardSpot(x = at.y, y = at.x - SHIFT)
    } else {
        BoardSpot(x = at.x, y = at.y)
    }
}
